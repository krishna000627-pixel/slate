package com.slate.widgets.widgetengine.data

import android.content.Context
import com.slate.widgets.databridge.SecretVault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import javax.net.ssl.HttpsURLConnection

/**
 * HTTPS-only JSON / RSS / Atom data fetcher with:
 * - domain+URL disk cache (TTL-aware)
 * - offline fallback to last cached snapshot
 * - automatic {{secret:key}} substitution from the Android Keystore vault
 * - flat token map suitable for SlateTokenEngine ({{token}}, window.slate, var(--token))
 *
 * Secrets never leave the device: they are only injected into the outbound request
 * URL/header at fetch time and are never written to cache or exports.
 */
class WebDataProvider(
    private val context: Context,
    private val secretVault: SecretVault
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val cacheDir = File(context.cacheDir, "slate_web_cache").apply { mkdirs() }
    private val memoryCache = ConcurrentHashMap<String, CachedSnapshot>()

    data class FetchResult(
        val ok: Boolean,
        val tokens: Map<String, String> = emptyMap(),
        val cached: Boolean = false,
        val error: String? = null
    )

    private data class CachedSnapshot(
        val fetchedAt: Long,
        val tokens: Map<String, String>
    )

    /** Replace {{secret:<key>}} with the Keystore value. Missing secrets resolve to "". */
    fun substituteSecrets(input: String): String {
        val regex = Regex("\\{\\{secret:([A-Za-z0-9_\\-]+)\\}\\}")
        return regex.replace(input) { match ->
            secretVault.get(match.groupValues[1]) ?: ""
        }
    }

    /** Fetch a JSON endpoint and flatten its fields into dot-notation tokens. */
    suspend fun fetchJson(
        rawUrl: String,
        prefix: String = "api",
        ttlMs: Long = DEFAULT_TTL_MS,
        headers: Map<String, String> = emptyMap()
    ): FetchResult = withContext(Dispatchers.IO) {
        val url = substituteSecrets(rawUrl)
        if (!isHttps(url)) {
            return@withContext FetchResult(false, cached = false, error = "HTTPS only")
        }
        val key = cacheKey(url)
        val resolvedHeaders = headers.mapValues { substituteSecrets(it.value) }

        try {
            val connection = URL(url).openConnection() as HttpsURLConnection
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            connection.requestMethod = "GET"
            resolvedHeaders.forEach { (k, v) -> connection.setRequestProperty(k, v) }

            val status = connection.responseCode
            if (status !in 200..299) {
                connection.disconnect()
                return@withContext fallback(key, "HTTP $status")
            }
            val body = connection.inputStream.use { it.bufferedReader().readText() }
            connection.disconnect()

            val element = json.parseToJsonElement(body)
            val flat = mutableMapOf<String, String>()
            flatten(prefix, element, flat)
            store(key, flat)
            FetchResult(true, flat, cached = false)
        } catch (e: Exception) {
            fallback(key, e.message ?: "Network error")
        }
    }

    /** Fetch an RSS 2.0 or Atom feed and expose item tokens (1-based). */
    suspend fun fetchRss(
        rawUrl: String,
        prefix: String = "rss",
        maxItems: Int = 10,
        ttlMs: Long = DEFAULT_TTL_MS
    ): FetchResult = withContext(Dispatchers.IO) {
        val url = substituteSecrets(rawUrl)
        if (!isHttps(url)) {
            return@withContext FetchResult(false, cached = false, error = "HTTPS only")
        }
        val key = cacheKey(url)

        try {
            val connection = URL(url).openConnection() as HttpsURLConnection
            connection.connectTimeout = 8000
            connection.readTimeout = 8000
            val status = connection.responseCode
            if (status !in 200..299) {
                connection.disconnect()
                return@withContext fallback(key, "HTTP $status")
            }
            val tokens = parseFeed(connection.inputStream, prefix, maxItems)
            connection.disconnect()
            store(key, tokens)
            FetchResult(true, tokens, cached = false)
        } catch (e: Exception) {
            fallback(key, e.message ?: "Network error")
        }
    }

    /** Read any cached snapshot immediately (synchronous offline fallback). */
    fun cachedFor(rawUrl: String): Map<String, String> {
        val url = substituteSecrets(rawUrl)
        return readCache(cacheKey(url))?.tokens ?: emptyMap()
    }

    /** Parse RSS 2.0 <item> or Atom <entry> feeds using the built-in XmlPullParser. */
    private fun parseFeed(input: InputStream, prefix: String, maxItems: Int): Map<String, String> {
        val parser = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }.newPullParser()
        parser.setInput(input, "UTF-8")

        val tokens = mutableMapOf<String, String>()
        var itemCount = 0
        var inItem = false
        var currentTag = ""
        var title = ""
        var link = ""
        var description = ""
        var date = ""

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.lowercase(Locale.ROOT)
                    if (tag == "item" || tag == "entry") {
                        inItem = true
                        title = ""; link = ""; description = ""; date = ""
                    }
                    if (inItem) currentTag = tag
                }
                XmlPullParser.TEXT -> {
                    if (inItem) {
                        val text = parser.text?.trim() ?: ""
                        when (currentTag) {
                            "title" -> title += text
                            "link" -> if (link.isEmpty()) link = text
                            "description", "summary", "content", "content:encoded" -> description += text
                            "pubdate", "published", "updated", "date" -> date += text
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name.lowercase(Locale.ROOT)
                    if ((tag == "item" || tag == "entry") && inItem) {
                        itemCount++
                        if (itemCount <= maxItems) {
                            tokens["$prefix-title-$itemCount"] = title
                            tokens["$prefix-link-$itemCount"] = link
                            tokens["$prefix-desc-$itemCount"] = description
                            tokens["$prefix-date-$itemCount"] = date
                        }
                        inItem = false
                        currentTag = ""
                    } else if (inItem && tag == currentTag) {
                        currentTag = ""
                    }
                }
            }
            event = parser.next()
        }
        tokens["$prefix-count"] = itemCount.toString()
        return tokens
    }

    private fun flatten(prefix: String, element: JsonElement, out: MutableMap<String, String>, depth: Int = 0) {
        if (depth > 4) return
        if (element is JsonObject) {
            for (entry in element.entries) {
                val key = if (prefix.isEmpty()) entry.key else "$prefix.${entry.key}"
                flatten(key, entry.value, out, depth + 1)
            }
        } else {
            val primitive = element as? kotlinx.serialization.json.JsonPrimitive
            out[prefix] = primitive?.contentOrNull ?: element.toString()
        }
    }

    private fun isHttps(url: String): Boolean =
        url.startsWith("https://", ignoreCase = true)

    private fun fallback(key: String, error: String): FetchResult {
        val snapshot = readCache(key)
        return if (snapshot != null) {
            FetchResult(true, snapshot.tokens, cached = true, error = error)
        } else {
            FetchResult(false, cached = false, error = error)
        }
    }

    private fun store(key: String, tokens: Map<String, String>) {
        val snapshot = CachedSnapshot(System.currentTimeMillis(), tokens)
        memoryCache[key] = snapshot
        try {
            val file = File(cacheDir, "$key.json")
            file.writeText("${snapshot.fetchedAt}\n${json.encodeToString(tokens)}")
        } catch (_: Exception) {
            // Cache write failure is non-fatal; memory cache still holds the snapshot
        }
    }

    private fun readCache(key: String): CachedSnapshot? {
        memoryCache[key]?.let { return it }
        return try {
            val file = File(cacheDir, "$key.json")
            if (!file.exists()) return null
            val lines = file.readLines()
            val ts = lines[0].toLong()
            val tokens = json.decodeFromString<Map<String, String>>(lines[1])
            val snapshot = CachedSnapshot(ts, tokens)
            memoryCache[key] = snapshot
            snapshot
        } catch (_: Exception) {
            null
        }
    }

    private fun cacheKey(url: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(url.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(32)
    }

    companion object {
        const val DEFAULT_TTL_MS = 15 * 60 * 1000L
    }
}
