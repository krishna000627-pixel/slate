package com.slate.widgets.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.slate.widgets.data.CollectionEntity
import com.slate.widgets.data.DraftEntity
import com.slate.widgets.data.SlateDeviceDataCollector
import com.slate.widgets.data.SlateLiveProviders
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.data.SlateZipCodec
import com.slate.widgets.data.VersionEntity
import com.slate.widgets.data.WidgetInstanceEntity
import com.slate.widgets.engine.SlateStarterCatalog
import com.slate.widgets.linter.SlateLinter
import com.slate.widgets.model.SlateCollection
import com.slate.widgets.model.SlateInputsSchema
import com.slate.widgets.model.SlateLintIssue
import com.slate.widgets.model.SlateManifest
import com.slate.widgets.model.SlateVersionSnapshot
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.model.UserPreferences
import com.slate.widgets.model.WidgetSize
import com.slate.widgets.services.SlateWidgetProvider2x2
import com.slate.widgets.services.SlateWidgetProvider4x2
import com.slate.widgets.services.SlateWidgetProvider4x4
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import java.io.OutputStream
import java.util.UUID

sealed interface MainRoute {
    data object Onboarding : MainRoute
    data object Home : MainRoute
    data object Explore : MainRoute
    data object Collections : MainRoute
    data object Profile : MainRoute
    data class CollectionDetail(val collectionId: String) : MainRoute
    data class WidgetDetail(val widgetId: String) : MainRoute
    data class VisualEditor(val widgetId: String) : MainRoute
    data class CodeEditor(val widgetId: String) : MainRoute
    data object Settings : MainRoute
}

class SlateMainViewModel(app: SlateApplication) : AndroidViewModel(app) {

    private val db = app.database
    private val prefsStore = app.preferencesStore
    private val vault = app.secretVault
    private val aiClient = app.aiClient

    val preferencesLoaded: StateFlow<UserPreferences?> = prefsStore.preferences
        .map<UserPreferences, UserPreferences?> { it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val preferences: StateFlow<UserPreferences> = prefsStore.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val drafts: StateFlow<List<SlateWidgetPackage>> = db.draftDao().observeAll()
        .map { entities -> entities.map { it.toPackage() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val collections: StateFlow<List<SlateCollection>> = db.collectionDao().observeAll()
        .map { entities ->
            val saved = entities.mapNotNull {
                runCatching { SlateZipCodec.json.decodeFromString<SlateCollection>(it.collectionJson) }.getOrNull()
            }
            if (saved.isEmpty()) SlateStarterCatalog.curatedCollections else saved
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SlateStarterCatalog.curatedCollections)

    val allWidgets: StateFlow<List<SlateWidgetPackage>> = combine(drafts) { arr ->
        val list = arr[0]
        if (list.isEmpty()) SlateStarterCatalog.starters else list
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SlateStarterCatalog.starters)

    val liveWidgetCount: StateFlow<Int> = db.widgetInstanceDao().observeAll()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _snapshot = MutableStateFlow(SlateDeviceDataCollector.collect(app))
    val snapshot: StateFlow<SlateTokenEngine.Snapshot> = _snapshot.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _importedPreview = MutableStateFlow<SlateWidgetPackage?>(null)
    val importedPreview: StateFlow<SlateWidgetPackage?> = _importedPreview.asStateFlow()

    // Immediate in-memory cache so newly created drafts/remixes/restores load instantaneously
    // before Room finishes its async upsert/Flow emission (fixes Remix opening widgets.first()).
    private val pendingDraftCache = java.util.concurrent.ConcurrentHashMap<String, SlateWidgetPackage>()

    init {
        viewModelScope.launch {
            val existingById = db.draftDao().getAll().associateBy { it.id }
            val flagshipRefreshIds = setOf(
                "starter-clock-progress",
                "starter-battery-ring",
                "starter-weather-aqi",
                "starter-now-playing",
                "starter-habit-counter",
                "starter-daily-checklist",
                "starter-nothing-dot",
                "starter-material-vitals",
                "starter-finance-tracker",
                "starter-retro-crt",
                "starter-quick-note",
                "starter-connectivity-hub",
                "starter-quote-clock",
                "starter-m3-temp-pill",
                "starter-thermostat-arc",
                "starter-editorial-clock",
                "starter-nothing-weather",
                "starter-bento-command"
            )
            SlateStarterCatalog.starters.forEach { starter ->
                val existing = existingById[starter.manifest.id]
                if (existing == null) {
                    saveDraft(starter, recordVersion = false)
                } else if (starter.manifest.id in flagshipRefreshIds) {
                    val savedPkg = existing.toPackage()
                    val mergedInputs = starter.inputValues.toMutableMap().apply {
                        putAll(savedPkg.inputValues)
                    }
                    val merged = starter.copy(
                        inputValues = mergedInputs,
                        isFavorite = savedPkg.isFavorite,
                        isPinned = savedPkg.isPinned
                    )
                    saveDraft(merged, recordVersion = false)
                }
            }
            val existingCols = db.collectionDao().getAll().associateBy { it.id }
            SlateStarterCatalog.curatedCollections.forEach { col ->
                val saved = existingCols[col.id]?.let {
                    runCatching { SlateZipCodec.json.decodeFromString<SlateCollection>(it.collectionJson) }.getOrNull()
                }
                if (saved == null || !saved.isUserCreated) {
                    saveCollection(col)
                }
            }
            // Fetch live Open-Meteo HTTPS weather (zero API key) on launch
            SlateLiveProviders.refreshWeather(getApplication())
            refreshSnapshot()
        }
    }

    fun refreshSnapshot() {
        _snapshot.value = SlateDeviceDataCollector.collect(getApplication(), preferences.value)
        viewModelScope.launch {
            SlateLiveProviders.refreshWeather(getApplication())
            _snapshot.value = SlateDeviceDataCollector.collect(getApplication(), preferences.value)
        }
    }

    fun handleQrPayload(raw: String) {
        val trimmed = raw.trim()
        runCatching {
            val payload = when {
                trimmed.startsWith("slate://import?payload=") ->
                    trimmed.removePrefix("slate://import?payload=")
                else -> trimmed
            }
            val decodedBytes = runCatching {
                android.util.Base64.decode(payload, android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP)
            }.getOrNull()
            if (decodedBytes != null) {
                val asZip = SlateZipCodec.importWidget(decodedBytes.inputStream()).getOrNull()
                if (asZip != null) {
                    _importedPreview.value = asZip
                    return
                }
                val text = decodedBytes.decodeToString()
                if (text.trimStart().startsWith("{")) {
                    val pkg = SlateZipCodec.json.decodeFromString<SlateWidgetPackage>(text)
                    _importedPreview.value = pkg
                    return
                }
            }
            if (trimmed.startsWith("{")) {
                val pkg = SlateZipCodec.json.decodeFromString<SlateWidgetPackage>(trimmed)
                _importedPreview.value = pkg
                return
            }
            showMessage("Scanned QR: ${trimmed.take(48)}")
        }.onFailure {
            showMessage("Could not parse Slate QR payload")
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun getWidget(id: String): SlateWidgetPackage? =
        pendingDraftCache[id]
            ?: allWidgets.value.find { it.manifest.id == id }
            ?: SlateStarterCatalog.starters.find { it.manifest.id == id }

    fun getCollection(id: String): SlateCollection? =
        collections.value.find { it.id == id }
            ?: SlateStarterCatalog.curatedCollections.find { it.id == id }

    fun lintWidget(pkg: SlateWidgetPackage): List<SlateLintIssue> = SlateLinter.lint(pkg)

    fun saveDraft(pkg: SlateWidgetPackage, recordVersion: Boolean = true, versionLabel: String = "Saved") {
        val now = System.currentTimeMillis()
        val stamped = pkg.copy(updatedAtMillis = now)
        pendingDraftCache[stamped.manifest.id] = stamped
        viewModelScope.launch {
            val entity = DraftEntity(
                id = stamped.manifest.id,
                name = stamped.manifest.name,
                manifestJson = SlateZipCodec.json.encodeToString(stamped.manifest),
                html = stamped.html,
                css = stamped.css,
                js = stamped.js,
                inputsJson = SlateZipCodec.json.encodeToString(stamped.inputsSchema),
                inputValuesJson = SlateZipCodec.json.encodeToString(stamped.inputValues),
                isPinned = stamped.isPinned,
                isFavorite = stamped.isFavorite,
                updatedAtMillis = now
            )
            db.draftDao().upsert(entity)
            if (recordVersion) {
                db.versionDao().insert(
                    VersionEntity(
                        widgetId = stamped.manifest.id,
                        label = versionLabel,
                        html = stamped.html,
                        css = stamped.css,
                        js = stamped.js,
                        inputsJson = entity.inputsJson,
                        createdAtMillis = now
                    )
                )
            }
            // Invalidate headless WebView cache & refresh any pinned Home screen instances immediately
            runCatching {
                val appCtx = getApplication<SlateApplication>()
                val instances = db.widgetInstanceDao().getAllForDraft(stamped.manifest.id)
                val mgr = AppWidgetManager.getInstance(appCtx)
                instances.forEach { inst ->
                    com.slate.widgets.engine.SlateWebViewSnapshotter.invalidate("w-${inst.appWidgetId}")
                    com.slate.widgets.services.BaseSlateWidgetProvider.renderWebViewAsync(
                        appCtx,
                        mgr,
                        inst.appWidgetId,
                        inst.sizeKey
                    )
                }
            }
        }
    }

    fun observeVersions(widgetId: String) = db.versionDao().observeForWidget(widgetId).map { list ->
        list.map {
            SlateVersionSnapshot(
                id = it.id,
                widgetId = it.widgetId,
                label = it.label,
                html = it.html,
                css = it.css,
                js = it.js,
                inputsJson = it.inputsJson,
                createdAtMillis = it.createdAtMillis
            )
        }
    }

    fun createBlankDraft(name: String = "New draft", defaultSize: WidgetSize = WidgetSize.S_2X2): SlateWidgetPackage {
        val defaultStyle = com.slate.widgets.editor.CanvasStyle()
        val blocks = listOf(
            com.slate.widgets.editor.VisualBlock("blk-hdr", com.slate.widgets.editor.SlateBlockType.TEXT, "{{date}}"),
            com.slate.widgets.editor.VisualBlock("blk-title", com.slate.widgets.editor.SlateBlockType.METRIC, "{{time}}"),
            com.slate.widgets.editor.VisualBlock("blk-sub", com.slate.widgets.editor.SlateBlockType.LIST, "Battery {{battery-pct}} · {{temp}}"),
            com.slate.widgets.editor.VisualBlock("blk-bar", com.slate.widgets.editor.SlateBlockType.BAR, "{{day-progress-pct}}")
        )
        val pkg = SlateWidgetPackage(
            manifest = SlateManifest(
                id = UUID.randomUUID().toString(),
                name = name,
                author = "You",
                authorHandle = "",
                defaultSize = defaultSize.key,
                permissions = listOf("time", "battery", "weather", "local-state"),
                description = "Custom Slate widget",
                widgetInfo = "Built locally in Slate."
            ),
            html = com.slate.widgets.editor.SlateVisualBlocksEngine.generateHtml(blocks),
            css = com.slate.widgets.editor.SlateVisualBlocksEngine.generateCss(defaultStyle)
        )
        saveDraft(pkg, recordVersion = true, versionLabel = "Created")
        return pkg
    }

    fun remixWidget(source: SlateWidgetPackage): SlateWidgetPackage {
        val copy = source.copy(
            manifest = source.manifest.copy(
                id = UUID.randomUUID().toString(),
                name = "${source.manifest.name} Remix",
                author = preferences.value.displayName.ifBlank { "You" },
                authorHandle = preferences.value.userHandle
            ),
            isFavorite = false,
            isPinned = false
        )
        saveDraft(copy, recordVersion = true, versionLabel = "Remixed from ${source.manifest.name}")
        showMessage("Created remix draft")
        return copy
    }

    fun createMutatedRemix(
        source: SlateWidgetPackage,
        mutated: SlateWidgetPackage
    ): SlateWidgetPackage {
        val copy = mutated.copy(
            manifest = mutated.manifest.copy(
                id = UUID.randomUUID().toString(),
                author = preferences.value.displayName.ifBlank { "You" },
                authorHandle = preferences.value.userHandle
            ),
            isFavorite = false,
            isPinned = false
        )
        saveDraft(copy, recordVersion = true, versionLabel = "Remixed from ${source.manifest.name}")
        showMessage("Saved ${copy.manifest.name}")
        return copy
    }

    fun toggleFavorite(widgetId: String) {
        val w = getWidget(widgetId) ?: return
        viewModelScope.launch {
            db.draftDao().setFavorite(widgetId, !w.isFavorite)
        }
    }

    fun saveCollection(collection: SlateCollection) {
        viewModelScope.launch {
            db.collectionDao().upsert(
                CollectionEntity(
                    id = collection.id,
                    collectionJson = SlateZipCodec.json.encodeToString(collection),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun createCollection(title: String, description: String, selectedWidgetIds: List<String> = emptyList()) {
        val cleanTitle = title.trim().ifBlank { "My Collection" }
        val chosen = selectedWidgetIds.distinct().ifEmpty { allWidgets.value.take(3).map { it.manifest.id } }
        val col = SlateCollection(
            id = "col-${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            description = description.trim().ifBlank { "Personal widget set curated in Slate." },
            creatorName = preferences.value.displayName.ifBlank { "You" },
            creatorHandle = preferences.value.userHandle,
            visibility = "private",
            featuredHeroIds = chosen.take(3),
            widgetIds = chosen,
            isUserCreated = true
        )
        saveCollection(col)
        showMessage("Created \"$cleanTitle\" (${chosen.size} widgets)")
    }

    fun updateCollectionWidgets(collectionId: String, widgetIds: List<String>) {
        val current = getCollection(collectionId) ?: return
        val clean = widgetIds.distinct()
        val updated = current.copy(
            widgetIds = clean,
            featuredHeroIds = clean.take(3)
        )
        saveCollection(updated)
        showMessage("Updated \"${updated.title}\" (${clean.size} widgets)")
    }

    fun deleteCollection(collectionId: String) {
        viewModelScope.launch {
            db.collectionDao().deleteById(collectionId)
            showMessage("Deleted collection")
        }
    }

    fun generateWithAi(prompt: String, size: WidgetSize, onReady: (SlateWidgetPackage) -> Unit) {
        val p = preferences.value
        val key = vault.getAiApiKey(p.aiProvider)
        if (key.isBlank() && p.aiProvider != "ollama") {
            showMessage("No API key set — use Free → Send to your AI or add a key in Settings.")
            return
        }
        viewModelScope.launch {
            _isGenerating.value = true
            val result = aiClient.generateWidget(
                provider = p.aiProvider,
                apiKey = key,
                model = p.aiModel,
                baseUrl = p.aiBaseUrl,
                userPrompt = prompt,
                size = size
            )
            _isGenerating.value = false
            result.onSuccess { widget ->
                val fixed = SlateLinter.autoFix(widget)
                saveDraft(fixed, recordVersion = true, versionLabel = "AI generated")
                onReady(fixed)
            }.onFailure { err ->
                showMessage(err.message ?: "AI generation failed")
            }
        }
    }

    fun pinToHomeScreen(context: Context, widget: SlateWidgetPackage, sizeKey: String) {
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) {
            showMessage("Launcher doesn't support automatic pinning — add Slate from your home screen.")
            return
        }
        val providerClass = when (sizeKey) {
            "4x4" -> SlateWidgetProvider4x4::class.java
            "2x2", "1x1" -> SlateWidgetProvider2x2::class.java
            else -> SlateWidgetProvider4x2::class.java
        }
        val provider = ComponentName(context, providerClass)
        val pinIntent = Intent(context, com.slate.widgets.services.SlateActionReceiver::class.java).apply {
            action = com.slate.widgets.services.SlateActionReceiver.ACTION_PIN_SUCCESS
            putExtra(com.slate.widgets.services.SlateActionReceiver.EXTRA_WIDGET_ID, widget.manifest.id)
            putExtra(com.slate.widgets.services.SlateActionReceiver.EXTRA_SIZE_KEY, sizeKey)
        }
        val callbackFlags = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val callback = PendingIntent.getBroadcast(
            context,
            widget.manifest.id.hashCode(),
            pinIntent,
            callbackFlags
        )
        manager.requestPinAppWidget(provider, null, callback)
        showMessage("Choose where to place ${widget.manifest.name} ($sizeKey)")
    }

    fun updateWidgetInput(widgetId: String, key: String, value: String) {
        val current = getWidget(widgetId) ?: return
        val nextInputs = current.inputValues.toMutableMap().apply { put(key, value) }
        saveDraft(current.copy(inputValues = nextInputs), recordVersion = false)
    }

    fun importSlateUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    if (uri.toString().endsWith(".slate-backup.zip")) {
                        val list = SlateZipCodec.importBackup(stream).getOrThrow()
                        list.forEach { saveDraft(it, recordVersion = true, versionLabel = "Restored backup") }
                        showMessage("Restored ${list.size} widgets from backup")
                    } else {
                        val pkg = SlateZipCodec.importWidget(stream).getOrThrow()
                        _importedPreview.value = pkg
                    }
                }
            }.onFailure { err ->
                showMessage("Import failed: ${err.message}")
            }
        }
    }

    fun confirmImportPreview() {
        val pkg = _importedPreview.value ?: return
        val fixed = SlateLinter.autoFix(pkg)
        saveDraft(fixed, recordVersion = true, versionLabel = "Imported .slate")
        _importedPreview.value = null
        showMessage("Imported \"${fixed.manifest.name}\"")
    }

    fun dismissImportPreview() {
        _importedPreview.value = null
    }

    fun exportWidget(pkg: SlateWidgetPackage, out: OutputStream) {
        runCatching { SlateZipCodec.exportWidget(pkg, out) }
            .onSuccess { showMessage("Exported ${pkg.manifest.name}.slate") }
            .onFailure { showMessage("Export failed: ${it.message}") }
    }

    fun exportBackup(out: OutputStream) {
        runCatching { SlateZipCodec.exportBackup(allWidgets.value, out) }
            .onSuccess { showMessage("Saved workspace .slate-backup.zip") }
            .onFailure { showMessage("Backup failed: ${it.message}") }
    }

    fun completeOnboarding() {
        viewModelScope.launch { prefsStore.setOnboardingCompleted(true) }
    }

    fun updateInterests(interests: Set<String>) {
        viewModelScope.launch { prefsStore.updateInterests(interests) }
    }

    fun updateUnits(temp: String, time: String, weekStarts: String, distance: String) {
        viewModelScope.launch {
            prefsStore.updateUnits(temp, time, weekStarts, distance)
            refreshSnapshot()
        }
    }

    fun setDarkMode(dark: Boolean) {
        viewModelScope.launch { prefsStore.setDarkMode(dark) }
    }

    fun updateProfile(name: String, handle: String, bio: String = "") {
        viewModelScope.launch {
            prefsStore.updateProfile(name, handle, bio)
            showMessage("Profile saved locally")
        }
    }

    fun persistDraftHomePrompt(prompt: String) {
        viewModelScope.launch { prefsStore.saveDraftHomePrompt(prompt) }
    }

    fun rememberLastEditedWidget(widgetId: String) {
        viewModelScope.launch { prefsStore.setLastEditedWidgetId(widgetId) }
    }

    fun setHideCodeReference(hide: Boolean) {
        viewModelScope.launch { prefsStore.setHideCodeReference(hide) }
    }

    fun saveAiSettings(provider: String, model: String, baseUrl: String, apiKey: String) {
        viewModelScope.launch {
            prefsStore.updateAiConfig(provider, model, baseUrl)
            if (apiKey.isNotBlank()) vault.setAiApiKey(provider, apiKey)
            showMessage("AI settings saved securely in Keystore")
        }
    }

    fun hasApiKey(provider: String): Boolean = vault.hasSecret("ai_key_$provider")

    private fun DraftEntity.toPackage(): SlateWidgetPackage {
        val manifest = runCatching {
            SlateZipCodec.json.decodeFromString<SlateManifest>(manifestJson)
        }.getOrElse {
            SlateManifest(id = id, name = name)
        }
        val schema = runCatching {
            SlateZipCodec.json.decodeFromString<SlateInputsSchema>(inputsJson)
        }.getOrDefault(SlateInputsSchema())
        val values = runCatching {
            SlateZipCodec.json.decodeFromString<Map<String, String>>(inputValuesJson)
        }.getOrDefault(emptyMap())
        return SlateWidgetPackage(
            manifest = manifest,
            html = html,
            css = css,
            js = js,
            inputsSchema = schema,
            inputValues = values,
            updatedAtMillis = updatedAtMillis,
            isPinned = isPinned,
            isFavorite = isFavorite
        )
    }
}
