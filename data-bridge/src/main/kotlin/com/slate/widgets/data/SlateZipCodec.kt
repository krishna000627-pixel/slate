package com.slate.widgets.data

import com.slate.widgets.config.BrandConfig
import com.slate.widgets.model.InputType
import com.slate.widgets.model.SlateInputsSchema
import com.slate.widgets.model.SlateManifest
import com.slate.widgets.model.SlateWidgetPackage
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Packages and unpacks `.slate` widget ZIP archives (at root, no wrapper folder)
 * and `.slate-backup.zip` workspace backups. Secret inputs are never exported.
 */
object SlateZipCodec {

    val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun exportWidget(pkg: SlateWidgetPackage, output: OutputStream) {
        val secretKeys = pkg.inputsSchema.inputs
            .filter { it.type == InputType.secret }
            .map { it.key }
            .toSet()

        val sanitizedSchema = pkg.inputsSchema.copy(
            inputs = pkg.inputsSchema.inputs.map {
                if (it.key in secretKeys) it.copy(defaultValue = "") else it
            }
        )

        ZipOutputStream(output.buffered()).use { zos ->
            writeEntry(zos, BrandConfig.MANIFEST_FILE, json.encodeToString(pkg.manifest))
            writeEntry(zos, BrandConfig.HTML_FILE, pkg.html)
            writeEntry(zos, BrandConfig.CSS_FILE, pkg.css)
            writeEntry(zos, BrandConfig.JS_FILE, pkg.js)
            writeEntry(zos, BrandConfig.INPUTS_FILE, json.encodeToString(sanitizedSchema))
            pkg.previewPng?.let { writeBytes(zos, BrandConfig.PREVIEW_FILE, it) }
            pkg.assets.forEach { (name, bytes) ->
                val cleanName = name.removePrefix("/").removePrefix("${BrandConfig.ASSETS_DIR}/")
                writeBytes(zos, "${BrandConfig.ASSETS_DIR}/$cleanName", bytes)
            }
        }
    }

    fun exportWidgetToBytes(pkg: SlateWidgetPackage): ByteArray {
        val baos = ByteArrayOutputStream()
        exportWidget(pkg, baos)
        return baos.toByteArray()
    }

    fun importWidget(input: InputStream): Result<SlateWidgetPackage> = runCatching {
        val entries = mutableMapOf<String, ByteArray>()
        val maxEntries = 64
        val maxCodeBytes = 512 * 1024
        val maxAssetBytes = 5 * 1024 * 1024
        ZipInputStream(input.buffered()).use { zis ->
            var entry: ZipEntry? = zis.nextEntry
            var count = 0
            while (entry != null && count < maxEntries) {
                if (!entry.isDirectory) {
                    val safeName = entry.name.replace('\\', '/').trimStart('/')
                    if (!safeName.contains("..")) {
                        val isAsset = safeName.startsWith("${BrandConfig.ASSETS_DIR}/") || safeName == BrandConfig.PREVIEW_FILE
                        val cap = if (isAsset) maxAssetBytes else maxCodeBytes
                        entries[safeName] = readBounded(zis, cap, safeName)
                        count++
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val manifestRaw = entries[BrandConfig.MANIFEST_FILE]?.decodeToString()
            ?: error("Missing ${BrandConfig.MANIFEST_FILE} at archive root.")
        val html = entries[BrandConfig.HTML_FILE]?.decodeToString()
            ?: error("Missing ${BrandConfig.HTML_FILE} at archive root.")
        val css = entries[BrandConfig.CSS_FILE]?.decodeToString().orEmpty()
        val js = entries[BrandConfig.JS_FILE]?.decodeToString().orEmpty()
        val inputsRaw = entries[BrandConfig.INPUTS_FILE]?.decodeToString()

        val manifest = json.decodeFromString<SlateManifest>(manifestRaw)
        val inputsSchema = if (!inputsRaw.isNullOrBlank()) {
            when (val el = json.parseToJsonElement(inputsRaw)) {
                is JsonArray -> SlateInputsSchema(
                    inputs = json.decodeFromJsonElement(el)
                )
                is JsonObject -> {
                    val arr = el["inputs"]
                    if (arr is JsonArray) {
                        SlateInputsSchema(inputs = json.decodeFromJsonElement(arr))
                    } else {
                        json.decodeFromJsonElement<SlateInputsSchema>(el)
                    }
                }
                else -> SlateInputsSchema()
            }
        } else SlateInputsSchema()

        val assets = entries
            .filterKeys { it.startsWith("${BrandConfig.ASSETS_DIR}/") }
            .mapKeys { it.key.removePrefix("${BrandConfig.ASSETS_DIR}/") }

        // Auto-inline assets/* into html/css as base64 data URIs so imported artwork
        // survives Room persistence (Room DraftEntity does not store raw asset blobs).
        val inlinedHtml = inlineAssetsToDataUris(html, assets)
        val inlinedCss = inlineAssetsToDataUris(css, assets)

        val defaultValues = inputsSchema.inputs.associate { it.key to it.defaultValue }

        SlateWidgetPackage(
            manifest = manifest,
            html = inlinedHtml,
            css = inlinedCss,
            js = js,
            inputsSchema = inputsSchema,
            inputValues = defaultValues,
            assets = assets,
            previewPng = entries[BrandConfig.PREVIEW_FILE]
        )
    }

    private fun inlineAssetsToDataUris(source: String, assets: Map<String, ByteArray>): String {
        if (assets.isEmpty() || source.isBlank()) return source
        var out = source
        assets.forEach { (rawName, bytes) ->
            if (bytes.isEmpty()) return@forEach
            val lower = rawName.lowercase()
            val mime = when {
                lower.endsWith(".svg") -> "image/svg+xml"
                lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
                lower.endsWith(".webp") -> "image/webp"
                lower.endsWith(".gif") -> "image/gif"
                else -> "image/png"
            }
            val b64 = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
            val dataUri = "data:$mime;base64,$b64"
            val clean = rawName.removePrefix("/")
            val base = clean.substringAfterLast('/')
            out = out.replace("${BrandConfig.ASSETS_DIR}/$clean", dataUri)
            out = out.replace("./${BrandConfig.ASSETS_DIR}/$clean", dataUri)
            if (base != clean && base.length >= 4) {
                out = out.replace("${BrandConfig.ASSETS_DIR}/$base", dataUri)
            }
        }
        return out
    }

    /** Exports all drafts (non-secret) into a `.slate-backup.zip`. */
    fun exportBackup(widgets: List<SlateWidgetPackage>, output: OutputStream) {
        ZipOutputStream(output.buffered()).use { zos ->
            widgets.forEach { pkg ->
                val bytes = exportWidgetToBytes(pkg)
                val safeId = pkg.manifest.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                writeBytes(zos, "widgets/$safeId${BrandConfig.FILE_EXT}", bytes)
            }
        }
    }

    fun importBackup(input: InputStream): Result<List<SlateWidgetPackage>> = runCatching {
        val widgets = mutableListOf<SlateWidgetPackage>()
        ZipInputStream(input.buffered()).use { zis ->
            var entry: ZipEntry? = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && entry.name.endsWith(BrandConfig.FILE_EXT)) {
                    val data = zis.readBytes()
                    importWidget(data.inputStream()).getOrNull()?.let { widgets += it }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        widgets
    }

    private fun writeEntry(zos: ZipOutputStream, name: String, content: String) {
        writeBytes(zos, name, content.toByteArray(Charsets.UTF_8))
    }

    private fun writeBytes(zos: ZipOutputStream, name: String, bytes: ByteArray) {
        zos.putNextEntry(ZipEntry(name))
        zos.write(bytes)
        zos.closeEntry()
    }

    private fun readBounded(input: InputStream, maxBytes: Int, entryName: String): ByteArray {
        val baos = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read <= 0) break
            total += read
            if (total > maxBytes) {
                error("ZIP entry '$entryName' exceeds safety limit (${maxBytes / 1024} KB).")
            }
            baos.write(buf, 0, read)
        }
        return baos.toByteArray()
    }
}
