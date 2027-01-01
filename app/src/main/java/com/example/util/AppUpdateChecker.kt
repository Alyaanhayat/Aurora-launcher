package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URI
import java.util.concurrent.TimeUnit

sealed class UpdateCheckResult {
    data class UpToDate(
        val currentVersion: String,
        val latestVersion: String?
    ) : UpdateCheckResult()

    data class UpdateAvailable(
        val currentVersion: String,
        val latestVersion: String,
        val downloadUrl: String
    ) : UpdateCheckResult()

    data class Error(
        val message: String
    ) : UpdateCheckResult()
}

object AppUpdateChecker {
    const val UPDATE_SITE_URL = "https://alyaanhayat.github.io/Twilight/"
    private const val VERSION_JSON_URL = "https://alyaanhayat.github.io/Twilight/version.json"
    private const val MAX_RESPONSE_BYTES = 256 * 1024
    private const val MAX_REDIRECTS = 2

    private val ALLOWED_HOSTS = setOf(
        "alyaanhayat.github.io",
        "github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com"
    )

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    private val anchorRegex = Regex(
        """<a\b[^>]*\bhref\s*=\s*["']([^"'#]+)["'][^>]*>(.*?)</a>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val metaVersionRegex = Regex(
        """<meta\b[^>]*\bname\s*=\s*["'](?:app-version|version|latest-version)["'][^>]*\bcontent\s*=\s*["']([^"']+)["']""",
        RegexOption.IGNORE_CASE
    )
    private val dataVersionRegex = Regex(
        """\bdata-(?:app-)?version\s*=\s*["']([^"']+)["']""",
        RegexOption.IGNORE_CASE
    )
    private val scriptStyleRegex = Regex(
        """<(script|style)\b[^>]*>.*?</\1>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val htmlTagRegex = Regex("""<[^>]+>""")
    private val contextualVersionRegex = Regex(
        """(?i)(?:aurora|launcher|twilight|version|ver|release|latest|update)[^0-9]{0,24}\bv?(\d{1,3}\.\d{1,3}(?:\.\d{1,3})?)\b"""
    )
    private val prefixedVersionRegex = Regex(
        """(?i)\bv(\d{1,3}\.\d{1,3}(?:\.\d{1,3})?)\b"""
    )
    private val numericSegmentsRegex = Regex("""(\d+(?:\.\d+)*)""")

    fun isSafeUpdateUrl(rawUrl: String): Boolean {
        val parsed = runCatching { URI(rawUrl.trim()) }.getOrNull() ?: return false
        if (!parsed.scheme.equals("https", ignoreCase = true)) return false
        if (parsed.rawUserInfo != null) return false
        val host = parsed.host?.lowercase() ?: return false
        return host in ALLOWED_HOSTS
    }

    fun resolveSafeDownloadUrl(candidate: String?, baseUrl: String = UPDATE_SITE_URL): String {
        if (candidate.isNullOrBlank()) return UPDATE_SITE_URL
        val resolved = runCatching {
            URI(baseUrl).resolve(candidate.trim()).toString()
        }.getOrNull() ?: return UPDATE_SITE_URL
        return if (isSafeUpdateUrl(resolved)) resolved else UPDATE_SITE_URL
    }

    fun compareVersions(remote: String, current: String): Int {
        val remoteParts = parseVersionSegments(remote) ?: return 0
        val currentParts = parseVersionSegments(current) ?: return 1
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r.compareTo(c)
        }
        return 0
    }

    internal fun parseVersionSegments(raw: String): List<Int>? {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        val match = numericSegmentsRegex.find(cleaned) ?: return null
        val parts = match.groupValues[1].split('.').mapNotNull { it.toIntOrNull() }
        if (parts.isEmpty() || parts.any { it > 999 }) return null
        return parts
    }

    private fun extractHighestVersion(versions: Collection<String>): String? {
        var best: String? = null
        for (candidate in versions) {
            val parsed = parseVersionSegments(candidate) ?: continue
            val normalized = parsed.joinToString(".")
            if (best == null || compareVersions(normalized, best) > 0) {
                best = normalized
            }
        }
        return best
    }

    internal fun parseUpdateFromJson(jsonText: String, currentVersion: String): UpdateCheckResult? {
        val obj = runCatching { JSONObject(jsonText) }.getOrNull() ?: return null
        val rawVersion = listOf("version", "latestVersion", "versionName", "tag_name")
            .firstNotNullOfOrNull { key ->
                obj.optString(key, "").trim().takeIf { it.isNotEmpty() }
            } ?: return null

        val parsed = parseVersionSegments(rawVersion) ?: return null
        val normalized = parsed.joinToString(".")
        val rawUrl = listOf("downloadUrl", "apkUrl", "url", "browser_download_url")
            .firstNotNullOfOrNull { key ->
                obj.optString(key, "").trim().takeIf { it.isNotEmpty() }
            }
        val safeUrl = resolveSafeDownloadUrl(rawUrl, VERSION_JSON_URL)

        return if (compareVersions(normalized, currentVersion) > 0) {
            UpdateCheckResult.UpdateAvailable(
                currentVersion = currentVersion,
                latestVersion = normalized,
                downloadUrl = safeUrl
            )
        } else {
            UpdateCheckResult.UpToDate(
                currentVersion = currentVersion,
                latestVersion = normalized
            )
        }
    }

    internal fun parseUpdateFromHtml(html: String, currentVersion: String): UpdateCheckResult {
        val versionCandidates = mutableListOf<String>()
        var bestDownloadHref: String? = null
        var bestDownloadVersion: String? = null

        metaVersionRegex.findAll(html).forEach { match ->
            versionCandidates.add(match.groupValues[1])
        }
        dataVersionRegex.findAll(html).forEach { match ->
            versionCandidates.add(match.groupValues[1])
        }

        anchorRegex.findAll(html).forEach { match ->
            val href = match.groupValues[1].trim()
            val innerText = htmlTagRegex.replace(match.groupValues[2], " ").trim()
            val hrefLower = href.lowercase()
            val textLower = innerText.lowercase()
            val looksLikeDownload = hrefLower.endsWith(".apk") ||
                hrefLower.contains(".apk?") ||
                hrefLower.contains("/releases/download/") ||
                hrefLower.contains("/releases/latest") ||
                textLower.contains("download")

            if (looksLikeDownload) {
                val safeHref = resolveSafeDownloadUrl(href, UPDATE_SITE_URL)
                val linkVersion = extractHighestVersion(
                    buildList {
                        prefixedVersionRegex.findAll(href).forEach { add(it.groupValues[1]) }
                        contextualVersionRegex.findAll(href).forEach { add(it.groupValues[1]) }
                        prefixedVersionRegex.findAll(innerText).forEach { add(it.groupValues[1]) }
                        contextualVersionRegex.findAll(innerText).forEach { add(it.groupValues[1]) }
                    }
                )
                if (linkVersion != null) {
                    versionCandidates.add(linkVersion)
                    if (bestDownloadVersion == null || compareVersions(linkVersion, bestDownloadVersion!!) > 0) {
                        bestDownloadVersion = linkVersion
                        bestDownloadHref = safeHref
                    }
                } else if (bestDownloadHref == null && safeHref != UPDATE_SITE_URL) {
                    bestDownloadHref = safeHref
                }
            }
        }

        val plainText = htmlTagRegex.replace(scriptStyleRegex.replace(html, " "), " ")
        contextualVersionRegex.findAll(plainText).forEach { match ->
            versionCandidates.add(match.groupValues[1])
        }
        prefixedVersionRegex.findAll(plainText).forEach { match ->
            versionCandidates.add(match.groupValues[1])
        }

        val latestVersion = extractHighestVersion(versionCandidates)
        return if (latestVersion != null && compareVersions(latestVersion, currentVersion) > 0) {
            UpdateCheckResult.UpdateAvailable(
                currentVersion = currentVersion,
                latestVersion = latestVersion,
                downloadUrl = bestDownloadHref ?: UPDATE_SITE_URL
            )
        } else {
            UpdateCheckResult.UpToDate(
                currentVersion = currentVersion,
                latestVersion = latestVersion
            )
        }
    }

    suspend fun checkForUpdate(
        currentVersion: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            // Prefer structured version.json if published on the site
            val jsonResponse = fetchBounded(VERSION_JSON_URL)
            if (jsonResponse != null) {
                parseUpdateFromJson(jsonResponse, currentVersion)?.let { return@withContext it }
            }

            // Fall back to parsing the website HTML
            val htmlResponse = fetchBounded(UPDATE_SITE_URL)
                ?: return@withContext UpdateCheckResult.Error(
                    "Unable to reach the update website right now."
                )

            parseUpdateFromHtml(htmlResponse, currentVersion)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: IOException) {
            UpdateCheckResult.Error("Couldn't check for updates. Check your internet connection.")
        } catch (e: Exception) {
            UpdateCheckResult.Error("Couldn't check for updates right now.")
        }
    }

    private fun fetchBounded(startUrl: String): String? {
        var currentUrl = startUrl
        repeat(MAX_REDIRECTS + 1) {
            if (!isSafeUpdateUrl(currentUrl)) return null
            val request = Request.Builder()
                .url(currentUrl)
                .header("Accept", "application/json,text/html;q=0.9")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isRedirect) {
                    val location = response.header("Location") ?: return null
                    val nextUrl = runCatching {
                        URI(currentUrl).resolve(location).toString()
                    }.getOrNull() ?: return null
                    if (!isSafeUpdateUrl(nextUrl)) return null
                    currentUrl = nextUrl
                    return@repeat
                }
                if (!response.isSuccessful) return null
                val body = response.body ?: return null
                val stream = body.byteStream()
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                var total = 0
                while (total < MAX_RESPONSE_BYTES) {
                    val read = stream.read(buffer, 0, minOf(buffer.size, MAX_RESPONSE_BYTES - total))
                    if (read == -1) break
                    output.write(buffer, 0, read)
                    total += read
                }
                return output.toString(Charsets.UTF_8.name())
            }
        }
        return null
    }

    fun openDownloadUrl(context: Context, url: String) {
        val safeUrl = if (isSafeUpdateUrl(url)) url else UPDATE_SITE_URL
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "No browser available to open the update link.", Toast.LENGTH_SHORT).show()
        }
    }
}
