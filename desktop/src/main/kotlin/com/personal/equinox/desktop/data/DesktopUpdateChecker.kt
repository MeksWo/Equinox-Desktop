package com.personal.equinox.desktop.data

import com.personal.equinox.data.Http
import com.personal.equinox.desktop.DesktopBuildInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.Request
import java.awt.Desktop
import java.net.URI
import java.util.Locale

data class DesktopReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long,
)

data class DesktopUpdateInfo(
    val version: String,
    val tagName: String,
    val buildStamp: String,
    val notes: String,
    val htmlUrl: String,
    val downloadUrl: String?,
    val assetName: String?,
    val assetSizeBytes: Long,
)

sealed interface DesktopUpdateState {
    data object Idle : DesktopUpdateState
    data object Checking : DesktopUpdateState
    data class UpToDate(val currentBuild: String) : DesktopUpdateState
    data class Available(val info: DesktopUpdateInfo) : DesktopUpdateState
    data class Error(val message: String) : DesktopUpdateState
}

/**
 * Checks the dedicated `MeksWo/Equinox-Desktop` GitHub Releases for newer Windows Alpha builds
 * without depending on Android's semver release tags.
 */
object DesktopUpdateChecker {
    const val ALPHA_RELEASE_API = "https://api.github.com/repos/MeksWo/Equinox-Desktop/releases/tags/alpha"
    const val RELEASES_LIST_API = "https://api.github.com/repos/MeksWo/Equinox-Desktop/releases?per_page=5"
    const val RELEASES_PAGE_URL = "https://github.com/MeksWo/Equinox-Desktop/releases"

    private val json = Json { ignoreUnknownKeys = true }

    private val _state = MutableStateFlow<DesktopUpdateState>(DesktopUpdateState.Idle)
    val state: StateFlow<DesktopUpdateState> = _state.asStateFlow()

    private val _available = MutableStateFlow<DesktopUpdateInfo?>(null)
    val available: StateFlow<DesktopUpdateInfo?> = _available.asStateFlow()

    suspend fun check(manual: Boolean = false): DesktopUpdateInfo? = withContext(Dispatchers.IO) {
        if (manual) _state.value = DesktopUpdateState.Checking

        val releaseJson = fetchReleaseJson(ALPHA_RELEASE_API)
            ?: fetchFirstNonDraftFromList()
        if (releaseJson == null) {
            if (manual) _state.value = DesktopUpdateState.Error("Could not reach MeksWo/Equinox-Desktop releases")
            return@withContext null
        }

        val parsed = parseReleaseJson(releaseJson, DesktopBuildInfo.BUILD_STAMP)
        _available.value = parsed
        if (parsed == null) {
            if (manual) _state.value = DesktopUpdateState.UpToDate("Alpha (${DesktopBuildInfo.BUILD_STAMP})")
            return@withContext null
        }
        if (manual || parsed.buildStamp != DesktopSettings.skippedUpdateVersion.value) {
            _state.value = DesktopUpdateState.Available(parsed)
        }
        parsed
    }

    private fun fetchReleaseJson(url: String): String? = runCatching {
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "Equinox-Desktop/Alpha-${DesktopBuildInfo.BUILD_STAMP}")
            .build()
        Http.client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) null else resp.body.string()
        }
    }.getOrNull()

    private fun fetchFirstNonDraftFromList(): String? = runCatching {
        val raw = fetchReleaseJson(RELEASES_LIST_API) ?: return null
        val arr = json.parseToJsonElement(raw).jsonArray
        arr.firstOrNull { el ->
            el.jsonObject["draft"]?.jsonPrimitive?.booleanOrNull != true
        }?.toString()
    }.getOrNull()

    fun openDownload(info: DesktopUpdateInfo, preferReleasePage: Boolean = false) {
        val raw = if (preferReleasePage) info.htmlUrl else (info.downloadUrl ?: info.htmlUrl)
        val safe = raw.takeIf(::isTrustedGitHubUrl) ?: RELEASES_PAGE_URL
        openExternalUrl(safe)
    }

    fun openExternalUrl(url: String) {
        if (!isTrustedGitHubUrl(url)) return
        runCatching {
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(URI(url))
        }
    }

    fun dismiss() {
        _state.value = DesktopUpdateState.Idle
    }

    internal fun isTrustedGitHubUrl(url: String): Boolean {
        val l = url.trim().lowercase(Locale.US)
        return l.startsWith("https://github.com/") ||
            l.startsWith("https://objects.githubusercontent.com/") ||
            l.startsWith("https://release-assets.githubusercontent.com/")
    }

    internal fun compareBuildStamps(remote: String, local: String): Int {
        val ra = remote.filter { it.isDigit() }
        val la = local.filter { it.isDigit() }
        if (ra.isEmpty() || la.isEmpty()) return 0
        val padLen = maxOf(ra.length, la.length)
        return ra.padEnd(padLen, '0').compareTo(la.padEnd(padLen, '0'))
    }

    internal fun extractBuildStamp(title: String, publishedAt: String, body: String): String {
        val regex = Regex("""\b(20\d{2}\.\d{2}\.\d{2})\b""")
        regex.find(title)?.groupValues?.getOrNull(1)?.let { return it }
        regex.find(body)?.groupValues?.getOrNull(1)?.let { return it }
        val isoDate = publishedAt.take(10)
        if (isoDate.length == 10 && isoDate[4] == '-' && isoDate[7] == '-') {
            return isoDate.replace('-', '.')
        }
        return ""
    }

    internal fun selectWindowsAsset(assets: List<DesktopReleaseAsset>): DesktopReleaseAsset? {
        val win = assets.filter {
            val l = it.name.lowercase(Locale.US)
            ("windows" in l || "win" in l || "equinox" in l) &&
                (l.endsWith(".msi") || l.endsWith(".exe") || l.endsWith(".zip"))
        }
        return win.firstOrNull { it.name.endsWith(".msi", ignoreCase = true) }
            ?: win.firstOrNull { it.name.endsWith(".exe", ignoreCase = true) }
            ?: win.firstOrNull { it.name.endsWith(".zip", ignoreCase = true) }
    }

    internal fun parseReleaseJson(raw: String, currentBuildStamp: String): DesktopUpdateInfo? {
        val root = runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull() ?: return null
        if (root["draft"]?.jsonPrimitive?.booleanOrNull == true) return null
        val tag = root["tag_name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val title = root["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val publishedAt = root["published_at"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val htmlUrl = root["html_url"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() } ?: RELEASES_PAGE_URL
        val notes = root["body"]?.jsonPrimitive?.contentOrNull.orEmpty().trim()
        val remoteStamp = extractBuildStamp(title, publishedAt, notes)
        if (remoteStamp.isBlank() || compareBuildStamps(remoteStamp, currentBuildStamp) <= 0) return null

        val assets = root["assets"]?.jsonArray?.mapNotNull { el ->
            val o = runCatching { el.jsonObject }.getOrNull() ?: return@mapNotNull null
            val name = o["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val url = o["browser_download_url"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val sz = o["size"]?.jsonPrimitive?.longOrNull ?: 0L
            if (name.isNotBlank() && url.isNotBlank()) DesktopReleaseAsset(name, url, sz) else null
        }.orEmpty()
        val chosen = selectWindowsAsset(assets)
        return DesktopUpdateInfo(
            version = "Alpha ($remoteStamp)",
            tagName = tag.ifBlank { "alpha" },
            buildStamp = remoteStamp,
            notes = notes,
            htmlUrl = htmlUrl,
            downloadUrl = chosen?.downloadUrl,
            assetName = chosen?.name,
            assetSizeBytes = chosen?.sizeBytes ?: 0L,
        )
    }
}
