package com.slate.widgets.databridge

import android.content.Context
import android.net.Uri
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import com.slate.widgets.coreconfig.BrandConfig
import com.slate.widgets.coremodel.AssetEntry
import com.slate.widgets.coremodel.WidgetInputDef
import com.slate.widgets.coremodel.WidgetManifest
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class SlateZipCodec(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    /** Unpack a .slate file (content:// or file:// Uri) into a SlateWidgetBundle. */
    fun unpack(uri: Uri): SlateWidgetBundle {
        val input: InputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open URI: $uri")
        return unpackStream(input)
    }

    /** Unpack a .slate File into a SlateWidgetBundle. */
    fun unpack(file: File): SlateWidgetBundle {
        return unpackStream(FileInputStream(file))
    }

    private fun unpackStream(input: InputStream): SlateWidgetBundle {
        val manifest = mutableMapOf<String, String>()
        val assets = mutableMapOf<String, ByteArray>()

        ZipInputStream(input).use { zis ->
            var entry: ZipEntry? = zis.nextEntry
            while (entry != null) {
                val name = entry.name
                val bytes = zis.readAllBytes()
                when {
                    name == BrandConfig.ENTRY_MANIFEST -> manifest[BrandConfig.ENTRY_MANIFEST] = String(bytes)
                    name == BrandConfig.ENTRY_HTML -> manifest[BrandConfig.ENTRY_HTML] = String(bytes)
                    name == BrandConfig.ENTRY_CSS -> manifest[BrandConfig.ENTRY_CSS] = String(bytes)
                    name == BrandConfig.ENTRY_JS -> manifest[BrandConfig.ENTRY_JS] = String(bytes)
                    name == BrandConfig.ENTRY_INPUTS -> manifest[BrandConfig.ENTRY_INPUTS] = String(bytes)
                    name == BrandConfig.ENTRY_PREVIEW -> assets[BrandConfig.ENTRY_PREVIEW] = bytes
                    name.startsWith("${BrandConfig.ENTRY_ASSETS_DIR}/") -> assets[name] = bytes
                }
                entry = zis.nextEntry
            }
        }

        val manifestJson = manifest[BrandConfig.ENTRY_MANIFEST] ?: throw IllegalArgumentException("manifest.json missing in .slate archive")
        val widgetManifest = json.decodeFromString<WidgetManifest>(manifestJson)

        val html = manifest[BrandConfig.ENTRY_HTML] ?: ""
        val css = manifest[BrandConfig.ENTRY_CSS] ?: ""
        val js = manifest[BrandConfig.ENTRY_JS] ?: ""
        val inputsJson = manifest[BrandConfig.ENTRY_INPUTS] ?: "[]"
        val inputs = json.decodeFromString<List<WidgetInputDef>>(inputsJson)
        val previewBytes = assets[BrandConfig.ENTRY_PREVIEW]

        val assetEntries = assets.entries
            .filter { it.key.startsWith("${BrandConfig.ENTRY_ASSETS_DIR}/") }
            .map { AssetEntry(it.key.removePrefix("${BrandConfig.ENTRY_ASSETS_DIR}/"), Base64Encoder.encode(it.value)) }
            .toList()

        return SlateWidgetBundle(
            manifest = widgetManifest,
            html = html,
            css = css,
            js = js,
            inputs = inputs,
            previewPng = previewBytes,
            assets = assetEntries
        )
    }

    /** Pack a SlateWidgetBundle into a .slate File at dest. */
    fun pack(bundle: SlateWidgetBundle, dest: File): File {
        dest.parentFile.mkdirs()
        ZipOutputStream(FileOutputStream(dest)).use { zos ->
            writeEntry(zos, BrandConfig.ENTRY_MANIFEST, json.encodeToString(bundle.manifest).toByteArray())
            writeEntry(zos, BrandConfig.ENTRY_HTML, bundle.html.toByteArray())
            writeEntry(zos, BrandConfig.ENTRY_CSS, bundle.css.toByteArray())
            writeEntry(zos, BrandConfig.ENTRY_JS, bundle.js.toByteArray())
            writeEntry(zos, BrandConfig.ENTRY_INPUTS, json.encodeToString(bundle.inputs).toByteArray())
            bundle.previewPng?.let { writeEntry(zos, BrandConfig.ENTRY_PREVIEW, it) }
            bundle.assets.forEach { asset ->
                writeEntry(zos, "${BrandConfig.ENTRY_ASSETS_DIR}/${asset.name}", Base64Encoder.decode(asset.base64))
            }
        }
        return dest
    }

    private fun writeEntry(zos: ZipOutputStream, name: String, bytes: ByteArray) {
        zos.putNextEntry(ZipEntry(name))
        zos.write(bytes)
        zos.closeEntry()
    }
}

object Base64Encoder {
    fun encode(bytes: ByteArray): String = java.util.Base64.getEncoder().encodeToString(bytes)
    fun decode(base64: String): ByteArray = java.util.Base64.getDecoder().decode(base64)
}

data class SlateWidgetBundle(
    val manifest: WidgetManifest,
    val html: String,
    val css: String,
    val js: String,
    val inputs: List<WidgetInputDef>,
    val previewPng: ByteArray?,
    val assets: List<AssetEntry>
)

/** Full-workspace backup (.slate-backup.zip) packager/unpackager. */
class SlateBackupCodec(private val context: Context) {
    private val zipCodec = SlateZipCodec(context)

    fun backupTo(dest: File, widgets: List<com.slate.widgets.coremodel.Widget>) {
        dest.parentFile.mkdirs()
        ZipOutputStream(FileOutputStream(dest)).use { zos ->
            widgets.forEachIndexed { index, widget ->
                val prefix = "widget_$index/"
                writeEntry(zos, "${prefix}${BrandConfig.ENTRY_MANIFEST}", widget.manifestJson.toByteArray())
                writeEntry(zos, "${prefix}${BrandConfig.ENTRY_HTML}", widget.widgetHtml.toByteArray())
                writeEntry(zos, "${prefix}${BrandConfig.ENTRY_CSS}", widget.widgetCss.toByteArray())
                writeEntry(zos, "${prefix}${BrandConfig.ENTRY_JS}", widget.widgetJs.toByteArray())
                writeEntry(zos, "${prefix}${BrandConfig.ENTRY_INPUTS}", widget.inputsJson.toByteArray())
                widget.previewPng.takeIf { it.isNotEmpty() }?.let {
                    writeEntry(zos, "${prefix}${BrandConfig.ENTRY_PREVIEW}", it.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    private fun writeEntry(zos: ZipOutputStream, name: String, bytes: ByteArray) {
        zos.putNextEntry(ZipEntry(name))
        zos.write(bytes)
        zos.closeEntry()
    }
}

/**
 * Keystore-backed secret vault.
 * Secrets never leave the device: they are excluded from .slate exports and .slate-backup.zip.
 */
class SecretVault(private val context: Context) {
    private val prefs: android.content.SharedPreferences by lazy {
        val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
        EncryptedSharedPreferences.create(
            "slate_secret_vault",
            masterKeyAlias,
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun put(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun get(key: String): String? = prefs.getString(key, null)

    fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    /** Return all keys (not values) so callers can list but not dump secrets. */
    fun keys(): Set<String> = prefs.all.keys
}
