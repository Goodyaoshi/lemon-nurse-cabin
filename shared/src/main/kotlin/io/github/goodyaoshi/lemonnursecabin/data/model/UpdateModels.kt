package io.github.goodyaoshi.lemonnursecabin.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**  gh-proxy.org 代理前缀：把 GitHub 原始地址拼在后面即可加速访问。 */
const val GH_PROXY_PREFIX = "https://gh-proxy.org/"
const val REPO_SLUG = "Goodyaoshi/lemon-nurse-cabin"
const val LATEST_RELEASE_API = "https://api.github.com/repos/$REPO_SLUG/releases/latest"
const val RELEASES_PAGE_URL = "https://github.com/$REPO_SLUG/releases"

enum class AppPlatform(val label: String) {
    ANDROID("Android"),
    WINDOWS("Windows")
}

object ReleaseUrls {
    /** 统一为 GitHub 链接加代理前缀，已是代理链接则不重复添加。 */
    fun viaProxy(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return trimmed
        if (trimmed.startsWith(GH_PROXY_PREFIX)) return trimmed
        return if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            GH_PROXY_PREFIX + trimmed
        } else {
            trimmed
        }
    }

    /** 按当前平台挑选可安装的发布包，自动排除 .sha256 校验文件。 */
    fun preferredAssets(release: AppRelease, platform: AppPlatform): List<ReleaseAsset> {
        val all = release.assets.filterNot { it.isChecksum }
        val candidates = when (platform) {
            AppPlatform.ANDROID -> all.filter { it.name.endsWith(".apk", ignoreCase = true) }
            AppPlatform.WINDOWS -> all.filter {
                it.name.endsWith(".msi", ignoreCase = true) ||
                    it.name.endsWith("-portable.zip", ignoreCase = true)
            }
        }
        return candidates.sortedWith(
            compareBy<ReleaseAsset> { if (it.name.endsWith(".msi", ignoreCase = true)) 0 else 1 }
                .thenBy { it.name }
        )
    }
}

/** GitHub Releases API 的资产字段。 */
@Serializable
data class ReleaseAssetDto(
    val name: String,
    val size: Long = 0L,
    @SerialName("browser_download_url") val browserDownloadUrl: String
)

/** GitHub Releases API 的 latest 响应字段（仅解析本功能需要的部分）。 */
@Serializable
data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String,
    val name: String? = null,
    @SerialName("published_at") val publishedAt: String? = null,
    val body: String? = null,
    val assets: List<ReleaseAssetDto> = emptyList(),
    val draft: Boolean = false,
    @SerialName("prerelease") val prerelease: Boolean = false
) {
    fun toAppRelease(): AppRelease = AppRelease(
        tagName = tagName,
        version = AppVersion.normalize(tagName),
        publishedAt = publishedAt,
        notes = cleanNotes(body),
        assets = assets.map {
            ReleaseAsset(
                name = it.name,
                sizeBytes = it.size,
                downloadUrl = it.browserDownloadUrl
            )
        }
    )

    private fun cleanNotes(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("**Full Changelog**") && !it.startsWith("https://github.com/") }
            .take(8)
            .joinToString("\n")
            .takeIf { it.isNotBlank() }
    }
}

data class ReleaseAsset(
    val name: String,
    val sizeBytes: Long,
    val downloadUrl: String
) {
    val proxyUrl: String get() = ReleaseUrls.viaProxy(downloadUrl)
    val isChecksum: Boolean get() = name.endsWith(".sha256", ignoreCase = true)
}

data class AppRelease(
    val tagName: String,
    val version: String,
    val publishedAt: String?,
    val notes: String?,
    val assets: List<ReleaseAsset>
)

/** 语义化版本比较：忽略 v 前缀，按 major.minor.patch 逐段比较。 */
object AppVersion {
    private val NUMERIC = Regex("(\\d+)(?:\\.(\\d+))(?:\\.(\\d+))?")

    fun normalize(raw: String): String = raw.trim().removePrefix("v").removePrefix("V")

    fun parse(raw: String): List<Int>? {
        val match = NUMERIC.find(normalize(raw)) ?: return null
        return listOf(
            match.groupValues[1].toIntOrNull() ?: return null,
            match.groupValues[2].toIntOrNull() ?: 0,
            match.groupValues[3].toIntOrNull() ?: 0
        )
    }

    fun isNewer(candidate: String, current: String): Boolean {
        val c = parse(candidate) ?: return false
        val u = parse(current) ?: return false
        for (i in 0..2) {
            if (c[i] != u[i]) return c[i] > u[i]
        }
        val candidatePre = normalize(candidate).contains('-')
        val currentPre = normalize(current).contains('-')
        return currentPre && !candidatePre
    }
}

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(val currentVersion: String, val latestVersion: String) : UpdateCheckState
    data class Available(val currentVersion: String, val release: AppRelease) : UpdateCheckState
    data class Failed(val message: String) : UpdateCheckState
}

/** 未上架应用商店时的安装引导：仅跳转浏览器下载，不申请静默安装权限。 */
object UpdateGuidance {
    fun installHint(platform: AppPlatform): String = when (platform) {
        AppPlatform.ANDROID ->
            "应用未上架商店：浏览器下载 APK 后，如提示「安装未知应用」请允许本次安装，部分机型还需点「仍要安装」。覆盖安装不会清空本地刷题记录。"

        AppPlatform.WINDOWS ->
            "应用未做商店/代码签名认证：安装 MSI 时如出现「Windows 已保护你的电脑」，点「更多信息 → 仍要运行」；也可下载便携版解压直接使用。"
    }

    fun downloadButtonLabel(asset: ReleaseAsset): String = when {
        asset.name.endsWith(".apk", ignoreCase = true) -> "浏览器下载 APK"
        asset.name.endsWith(".msi", ignoreCase = true) -> "浏览器下载安装版"
        else -> "浏览器下载便携版"
    }
}
