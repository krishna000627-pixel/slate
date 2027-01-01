package com.slate.widgets.data

import com.slate.widgets.config.BrandConfig
import com.slate.widgets.model.InputType
import com.slate.widgets.model.SlateInputsSchema
import com.slate.widgets.model.SlateManifest
import com.slate.widgets.model.SlateWidgetPackage
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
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
        ZipInputStream(input.buffered()).use { zis ->
            var entry: ZipEntry? = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val safeName = entry.name.replace('\\', '/').trimStart('/')
                    if (!safeName.contains("..")) {
                        entries[safeName] = zis.readBytes()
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
            json.decodeFromString<SlateInputsSchema>(inputsRaw)
        } else SlateInputsSchema()

        val assets = entries
            .filterKeys { it.startsWith("${BrandConfig.ASSETS_DIR}/") }
            .mapKeys { it.key.removePrefix("${BrandConfig.ASSETS_DIR}/") }

        val defaultValues = inputsSchema.inputs.associate { it.key to it.defaultValue }

        SlateWidgetPackage(
            manifest = manifest,
            html = html,
            css = css,
            js = js,
            inputsSchema = inputsSchema,
            inputValues = defaultValues,
            assets = assets,
            previewPng = entries[BrandConfig.PREVIEW_FILE]
        )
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
}
