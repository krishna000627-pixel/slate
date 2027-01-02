package com.slate.widgets.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.slate.widgets.config.BrandConfig
import com.slate.widgets.engine.SlateStarterCatalog
import com.slate.widgets.model.WidgetSize
import com.slate.widgets.ui.components.BottomNavTab
import com.slate.widgets.ui.components.SlateBottomBar
import com.slate.widgets.ui.onboarding.OnboardingFlow
import com.slate.widgets.ui.screens.CodeEditorScreen
import com.slate.widgets.ui.screens.CollectionDetailScreen
import com.slate.widgets.ui.screens.CollectionsScreen
import com.slate.widgets.ui.screens.ExploreScreen
import com.slate.widgets.ui.screens.HomeScreen
import com.slate.widgets.ui.screens.ProfileScreen
import com.slate.widgets.ui.screens.SettingsScreen
import com.slate.widgets.ui.screens.VisualEditorScreen
import com.slate.widgets.ui.screens.WidgetDetailScreen
import com.slate.widgets.ui.sheets.CodeReferenceSheet
import com.slate.widgets.ui.sheets.NewWidgetSheet
import com.slate.widgets.ui.sheets.PermissionsReviewSheet
import com.slate.widgets.ui.sheets.PresetPickerSheet
import com.slate.widgets.ui.sheets.QrScannerDialog
import com.slate.widgets.ui.sheets.RemixStudioSheet
import com.slate.widgets.ui.sheets.SendToAiSheet
import com.slate.widgets.ui.sheets.WidgetSetupSheet
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateTheme

class MainActivity : ComponentActivity() {

    private var pendingImportUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        val app = application as SlateApplication
        setContent {
            val vm: SlateMainViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        SlateMainViewModel(app) as T
                }
            )
            SlateAppRoot(
                vm = vm,
                pendingImportUri = pendingImportUri,
                onConsumeImportUri = { pendingImportUri = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            intent.data?.let { uri -> pendingImportUri = uri }
        }
    }
}

@Composable
private fun SlateAppRoot(
    vm: SlateMainViewModel,
    pendingImportUri: Uri?,
    onConsumeImportUri: () -> Unit
) {
    val context = LocalContext.current
    val loadedPrefs by vm.preferencesLoaded.collectAsState()
    if (loadedPrefs == null) {
        SlateTheme(darkTheme = true) {
            Box(modifier = Modifier.fillMaxSize().background(SlateColors.BgCanvas))
        }
        return
    }
    val prefs = loadedPrefs!!
    val widgets by vm.allWidgets.collectAsState()
    val collections by vm.collections.collectAsState()
    val snapshot by vm.snapshot.collectAsState()
    val liveCount by vm.liveWidgetCount.collectAsState()
    val isGenerating by vm.isGenerating.collectAsState()
    val toast by vm.toastMessage.collectAsState()
    val importedPreview by vm.importedPreview.collectAsState()

    var route by remember(prefs.onboardingCompleted) {
        mutableStateOf<MainRoute>(if (prefs.onboardingCompleted) MainRoute.Home else MainRoute.Onboarding)
    }
    var backStack by remember { mutableStateOf(listOf<MainRoute>()) }
    var selectedTab by remember { mutableStateOf(BottomNavTab.HOME) }
    var promptText by remember { mutableStateOf(prefs.draftHomePrompt) }

    // Persist Home prompt text locally so background app kills never lose typed prompts
    LaunchedEffect(promptText) {
        kotlinx.coroutines.delay(500L)
        vm.persistDraftHomePrompt(promptText)
    }

    fun navigateTo(next: MainRoute) {
        if (next != route) {
            backStack = (backStack + route).takeLast(12)
            route = next
        }
        when (next) {
            is MainRoute.VisualEditor -> vm.rememberLastEditedWidget(next.widgetId)
            is MainRoute.CodeEditor -> vm.rememberLastEditedWidget(next.widgetId)
            else -> Unit
        }
    }

    fun switchTab(tab: BottomNavTab, target: MainRoute) {
        selectedTab = tab
        backStack = emptyList()
        route = target
    }

    fun popBack() {
        val prev = backStack.lastOrNull()
        if (prev != null) {
            backStack = backStack.dropLast(1)
            route = prev
            selectedTab = when (prev) {
                MainRoute.Explore -> BottomNavTab.EXPLORE
                MainRoute.Collections, is MainRoute.CollectionDetail -> BottomNavTab.COLLECTIONS
                MainRoute.Profile, MainRoute.Settings -> BottomNavTab.PROFILE
                else -> BottomNavTab.HOME
            }
        } else if (route !is MainRoute.Home) {
            selectedTab = BottomNavTab.HOME
            route = MainRoute.Home
        }
    }

    var showNewWidgetSheet by remember { mutableStateOf(false) }
    var showSendToAiSheet by remember { mutableStateOf(false) }
    var showPresetPicker by remember { mutableStateOf(false) }
    var showCodeRef by remember { mutableStateOf(false) }
    var showQrScanner by remember { mutableStateOf(false) }
    var exploredCollectionsDone by remember { mutableStateOf(false) }
    var triedMakerDone by remember { mutableStateOf(false) }
    var pendingPermissionReview by remember { mutableStateOf<Pair<com.slate.widgets.model.SlateWidgetPackage, String>?>(null) }
    var pendingSetupWidget by remember { mutableStateOf<Pair<com.slate.widgets.model.SlateWidgetPackage, String>?>(null) }
    var remixTargetWidget by remember { mutableStateOf<com.slate.widgets.model.SlateWidgetPackage?>(null) }
    var sendToAiOverridePrompt by remember { mutableStateOf<String?>(null) }

    val anyOverlayOpen = showNewWidgetSheet || showSendToAiSheet || showPresetPicker ||
        showCodeRef || showQrScanner || pendingPermissionReview != null ||
        pendingSetupWidget != null || remixTargetWidget != null

    // Real system Back button handling across all screens & modal sheets
    BackHandler(enabled = anyOverlayOpen || (route !is MainRoute.Home && route !is MainRoute.Onboarding)) {
        when {
            pendingPermissionReview != null -> pendingPermissionReview = null
            pendingSetupWidget != null -> pendingSetupWidget = null
            remixTargetWidget != null -> remixTargetWidget = null
            showSendToAiSheet -> { showSendToAiSheet = false; sendToAiOverridePrompt = null }
            showPresetPicker -> showPresetPicker = false
            showCodeRef -> showCodeRef = false
            showQrScanner -> showQrScanner = false
            showNewWidgetSheet -> showNewWidgetSheet = false
            else -> popBack()
        }
    }

    val snackbarHost = remember { SnackbarHostState() }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importSlateUri(context, uri)
    }

    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use { out -> vm.exportBackup(out) }
        }
    }

    LaunchedEffect(pendingImportUri) {
        pendingImportUri?.let { uri ->
            vm.importSlateUri(context, uri)
            onConsumeImportUri()
        }
    }

    LaunchedEffect(toast) {
        toast?.let {
            snackbarHost.showSnackbar(it)
            vm.clearToast()
        }
    }

    SlateTheme(darkTheme = prefs.darkMode) {
        if (route is MainRoute.Onboarding) {
            OnboardingFlow(
                initialPrefs = prefs,
                onSaveInterests = vm::updateInterests,
                onSaveUnits = vm::updateUnits,
                onFinish = {
                    vm.completeOnboarding()
                    route = MainRoute.Home
                }
            )
            return@SlateTheme
        }

        val showBottomBar = route is MainRoute.Home ||
            route is MainRoute.Explore ||
            route is MainRoute.Collections ||
            route is MainRoute.Profile

        Scaffold(
            containerColor = SlateColors.BgCanvas,
            snackbarHost = { SnackbarHost(snackbarHost) },
            bottomBar = {
                if (showBottomBar) {
                    SlateBottomBar(
                        selectedTab = selectedTab,
                        onSelectTab = { tab ->
                            when (tab) {
                                BottomNavTab.CREATE -> showNewWidgetSheet = true
                                BottomNavTab.HOME -> switchTab(tab, MainRoute.Home)
                                BottomNavTab.EXPLORE -> switchTab(tab, MainRoute.Explore)
                                BottomNavTab.COLLECTIONS -> switchTab(tab, MainRoute.Collections)
                                BottomNavTab.PROFILE -> switchTab(tab, MainRoute.Profile)
                            }
                        },
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = route,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(160))
                },
                label = "route_transition",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { r ->
                when (r) {
                    MainRoute.Home -> HomeScreen(
                        widgets = widgets,
                        snapshot = snapshot,
                        liveCount = liveCount,
                        isGenerating = isGenerating,
                        promptText = promptText,
                        onPromptChange = { promptText = it },
                        onSubmitPrompt = { p ->
                            if (vm.hasApiKey(prefs.aiProvider) || prefs.aiProvider == "ollama") {
                                vm.generateWithAi(p, WidgetSize.S_4X2) { built ->
                                    promptText = ""
                                    route = MainRoute.WidgetDetail(built.manifest.id)
                                }
                            } else {
                                // No API key yet: open Send to your AI prefilled with the user's prompt in 1 tap!
                                showSendToAiSheet = true
                            }
                        },
                        exploredCollectionsDone = exploredCollectionsDone,
                        triedMakerDone = triedMakerDone,
                        onOpenSendToAi = { showSendToAiSheet = true },
                        onOpenQr = { showQrScanner = true },
                        onOpenExplore = { selectedTab = BottomNavTab.EXPLORE; route = MainRoute.Explore },
                        onOpenCollections = {
                            exploredCollectionsDone = true
                            selectedTab = BottomNavTab.COLLECTIONS
                            route = MainRoute.Collections
                        },
                        onOpenCreate = {
                            triedMakerDone = true
                            showNewWidgetSheet = true
                        },
                        onOpenWidget = { id -> navigateTo(MainRoute.WidgetDetail(id)) },
                        onQuickAdd = { w -> pendingPermissionReview = w to w.manifest.defaultSize },
                        onToggleFavorite = vm::toggleFavorite,
                        resumeWidget = prefs.lastEditedWidgetId.takeIf { it.isNotBlank() }?.let { vm.getWidget(it) },
                        onResumeDraft = { id -> navigateTo(MainRoute.VisualEditor(id)) }
                    )

                    MainRoute.Explore -> ExploreScreen(
                        widgets = widgets,
                        snapshot = snapshot,
                        onOpenWidget = { id -> navigateTo(MainRoute.WidgetDetail(id)) },
                        onQuickAdd = { w -> pendingPermissionReview = w to w.manifest.defaultSize },
                        onToggleFavorite = vm::toggleFavorite,
                        onOpenQr = { showQrScanner = true }
                    )

                    MainRoute.Collections -> CollectionsScreen(
                        collections = collections,
                        widgets = widgets,
                        snapshot = snapshot,
                        onOpenCollection = { id -> navigateTo(MainRoute.CollectionDetail(id)) },
                        onCreateCollection = vm::createCollection
                    )

                    MainRoute.Profile -> ProfileScreen(
                        displayName = prefs.displayName,
                        userHandle = prefs.userHandle,
                        creatorBio = prefs.creatorBio,
                        widgetCount = widgets.size,
                        collectionCount = collections.size,
                        remixCount = widgets.count { it.manifest.name.contains("Remix", ignoreCase = true) },
                        liveCount = liveCount,
                        onOpenSettings = { navigateTo(MainRoute.Settings) }
                    )

                    is MainRoute.CollectionDetail -> {
                        val col = if (r.collectionId == "col-your-created") {
                            val mine = widgets.filter { it.manifest.id !in SlateStarterCatalog.builtInIds }
                            com.slate.widgets.model.SlateCollection(
                                id = "col-your-created",
                                title = "Your Created",
                                description = "All widgets you built, imported, or remixed in Slate.",
                                creatorName = prefs.displayName,
                                creatorHandle = prefs.userHandle,
                                accentHex = "#C4F169",
                                backdropStartHex = "#2A3622",
                                backdropMidHex = "#1B232B",
                                backdropEndHex = "#2B324C",
                                tags = listOf("Mine", "Custom"),
                                featuredHeroIds = mine.take(3).map { it.manifest.id },
                                widgetIds = mine.map { it.manifest.id },
                                isUserCreated = false
                            )
                        } else {
                            vm.getCollection(r.collectionId) ?: collections.first()
                        }
                        CollectionDetailScreen(
                            collection = col,
                            widgets = widgets,
                            snapshot = snapshot,
                            onBack = { popBack() },
                            onShare = { vm.showMessage("Copied share link for ${col.title}") },
                            onOpenWidget = { id -> navigateTo(MainRoute.WidgetDetail(id)) },
                            onUpdateWidgets = vm::updateCollectionWidgets,
                            onDeleteCollection = { id ->
                                vm.deleteCollection(id)
                                popBack()
                            }
                        )
                    }

                    is MainRoute.WidgetDetail -> {
                        val w = vm.getWidget(r.widgetId) ?: widgets.first()
                        WidgetDetailScreen(
                            widget = w,
                            snapshot = snapshot,
                            onBack = { popBack() },
                            onToggleFavorite = { vm.toggleFavorite(w.manifest.id) },
                            onShare = { vm.showMessage("Export ${w.manifest.name}${BrandConfig.FILE_EXT} from editor") },
                            onRemix = { remixTargetWidget = w },
                            onAddToHome = { sizeKey -> pendingPermissionReview = w to sizeKey },
                            onInputChanged = { k, v -> vm.updateWidgetInput(w.manifest.id, k, v) },
                            onActionTriggered = { act -> vm.showMessage("Action: $act") }
                        )
                    }

                    is MainRoute.VisualEditor -> {
                        val w = vm.getWidget(r.widgetId) ?: widgets.first()
                        val versions by remember(w.manifest.id) { vm.observeVersions(w.manifest.id) }
                            .collectAsState(initial = emptyList())
                        VisualEditorScreen(
                            widget = w,
                            snapshot = snapshot,
                            versions = versions,
                            presets = SlateStarterCatalog.presets,
                            onBack = { popBack() },
                            onSwitchToCode = { updated ->
                                vm.saveDraft(updated, recordVersion = true, versionLabel = "Switched to Code")
                                route = MainRoute.CodeEditor(updated.manifest.id)
                            },
                            onSave = { updated ->
                                vm.saveDraft(updated, recordVersion = true, versionLabel = "Visual save")
                                vm.rememberLastEditedWidget(updated.manifest.id)
                                vm.showMessage("Saved ${updated.manifest.name}")
                            },
                            onAutoSave = { updated ->
                                vm.saveDraft(updated, recordVersion = false)
                                vm.rememberLastEditedWidget(updated.manifest.id)
                            },
                            onPin = { updated, sizeKey ->
                                vm.saveDraft(updated, recordVersion = true, versionLabel = "Pinned")
                                pendingPermissionReview = updated to sizeKey
                            },
                            onPreviewAction = { act -> vm.showMessage("Preview tap: $act") }
                        )
                    }

                    is MainRoute.CodeEditor -> {
                        val w = vm.getWidget(r.widgetId) ?: widgets.first()
                        CodeEditorScreen(
                            widget = w,
                            snapshot = snapshot,
                            onBack = { popBack() },
                            onSwitchToVisual = { updated ->
                                vm.saveDraft(updated, recordVersion = true, versionLabel = "Switched to Visual")
                                route = MainRoute.VisualEditor(updated.manifest.id)
                            },
                            onOpenReference = { showCodeRef = true },
                            onSave = { updated ->
                                vm.saveDraft(updated, recordVersion = true, versionLabel = "Code save")
                                vm.rememberLastEditedWidget(updated.manifest.id)
                                vm.showMessage("Saved ${updated.manifest.name}")
                            },
                            onAutoSave = { updated ->
                                vm.saveDraft(updated, recordVersion = false)
                                vm.rememberLastEditedWidget(updated.manifest.id)
                            },
                            onPin = { updated, sizeKey ->
                                vm.saveDraft(updated, recordVersion = true, versionLabel = "Pinned")
                                pendingPermissionReview = updated to sizeKey
                            },
                            onPreviewAction = { act -> vm.showMessage("Preview tap: $act") }
                        )
                    }

                    MainRoute.Settings -> SettingsScreen(
                        prefs = prefs,
                        hasKey = vm.hasApiKey(prefs.aiProvider),
                        onBack = { popBack() },
                        onUpdateProfile = vm::updateProfile,
                        onExportBackup = { backupLauncher.launch("workspace${BrandConfig.BACKUP_EXT}") },
                        onImportBackup = { importLauncher.launch(arrayOf("*/*")) },
                        onToggleDarkMode = vm::setDarkMode,
                        onUpdateUnits = vm::updateUnits,
                        onSaveAi = vm::saveAiSettings
                    )

                    MainRoute.Onboarding -> Unit
                }
            }
        }

        // Modal Bottom Sheets
        if (showNewWidgetSheet) {
            NewWidgetSheet(
                onDismiss = { showNewWidgetSheet = false },
                onDescribeIt = { showSendToAiSheet = true },
                onCodeEditor = {
                    val blank = vm.createBlankDraft()
                    route = MainRoute.CodeEditor(blank.manifest.id)
                },
                onVisualBlocks = {
                    val blank = vm.createBlankDraft()
                    route = MainRoute.VisualEditor(blank.manifest.id)
                },
                onStarters = { showPresetPicker = true },
                onImportFile = { importLauncher.launch(arrayOf("*/*")) },
                onScanQr = { showQrScanner = true }
            )
        }

        if (showQrScanner) {
            QrScannerDialog(
                onDismiss = { showQrScanner = false },
                onResult = { raw ->
                    showQrScanner = false
                    vm.handleQrPayload(raw)
                }
            )
        }

        if (showSendToAiSheet) {
            SendToAiSheet(
                userPrompt = sendToAiOverridePrompt ?: promptText,
                onDismiss = {
                    showSendToAiSheet = false
                    sendToAiOverridePrompt = null
                },
                onImportTap = { importLauncher.launch(arrayOf("*/*")) },
                onCopied = vm::showMessage
            )
        }

        remixTargetWidget?.let { target ->
            RemixStudioSheet(
                source = target,
                snapshot = snapshot,
                onDismiss = { remixTargetWidget = null },
                onCreateRemix = { mutated ->
                    val created = vm.createMutatedRemix(target, mutated)
                    remixTargetWidget = null
                    navigateTo(MainRoute.VisualEditor(created.manifest.id))
                },
                onSaveOnly = { mutated ->
                    val created = vm.createMutatedRemix(target, mutated)
                    remixTargetWidget = null
                    navigateTo(MainRoute.WidgetDetail(created.manifest.id))
                },
                onSendToAi = { remixPrompt ->
                    remixTargetWidget = null
                    sendToAiOverridePrompt = remixPrompt
                    showSendToAiSheet = true
                },
                onCopied = vm::showMessage
            )
        }

        if (showPresetPicker) {
            PresetPickerSheet(
                presets = SlateStarterCatalog.presets,
                snapshot = snapshot,
                onDismiss = { showPresetPicker = false },
                onPick = { preset ->
                    val copy = vm.remixWidget(preset)
                    navigateTo(MainRoute.VisualEditor(copy.manifest.id))
                }
            )
        }

        if (showCodeRef) {
            CodeReferenceSheet(
                onDismiss = { showCodeRef = false },
                onInsertSnippet = { snippet -> vm.showMessage("Copied: $snippet") },
                onDontShowAgain = vm::setHideCodeReference
            )
        }

        pendingPermissionReview?.let { (reviewPkg, reviewSize) ->
            PermissionsReviewSheet(
                widget = reviewPkg,
                onDismiss = { pendingPermissionReview = null },
                onContinue = {
                    pendingPermissionReview = null
                    pendingSetupWidget = reviewPkg to reviewSize
                }
            )
        }

        pendingSetupWidget?.let { (setupPkg, setupSize) ->
            WidgetSetupSheet(
                widget = setupPkg,
                sizeKey = setupSize,
                onDismiss = { pendingSetupWidget = null },
                onAddToHome = { configuredPkg, chosenSize ->
                    vm.saveDraft(configuredPkg, recordVersion = true, versionLabel = "Configured")
                    vm.pinToHomeScreen(context, configuredPkg, chosenSize)
                }
            )
        }

        importedPreview?.let { pkg ->
            AlertDialog(
                onDismissRequest = vm::dismissImportPreview,
                containerColor = SlateColors.SurfaceSheet,
                title = { Text("Import ${pkg.manifest.name}${BrandConfig.FILE_EXT}?", color = SlateColors.TextPrimary) },
                text = {
                    val issues = vm.lintWidget(pkg)
                    Text(
                        "${pkg.manifest.description.ifBlank { "Custom Slate widget" }}\nPermissions: ${pkg.manifest.permissions.joinToString(", ").ifBlank { "none" }}\nLint notes: ${issues.size}",
                        color = SlateColors.TextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val id = pkg.manifest.id
                            vm.confirmImportPreview()
                            route = MainRoute.WidgetDetail(id)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SlateColors.AccentLavender, contentColor = SlateColors.OnLavender)
                    ) { Text("Import") }
                },
                dismissButton = { TextButton(onClick = vm::dismissImportPreview) { Text("Cancel") } }
            )
        }
    }
}
