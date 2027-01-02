package io.github.goodyaoshi.lemonnursecabin.data.source

import io.github.goodyaoshi.lemonnursecabin.data.model.AppPlatform
import io.github.goodyaoshi.lemonnursecabin.data.model.AppVersion
import io.github.goodyaoshi.lemonnursecabin.data.model.GitHubReleaseDto
import io.github.goodyaoshi.lemonnursecabin.data.model.LATEST_RELEASE_API
import io.github.goodyaoshi.lemonnursecabin.data.model.ReleaseUrls
import io.github.goodyaoshi.lemonnursecabin.data.model.UpdateCheckState
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/**
 * 手动检查 GitHub Releases 最新版本。
 * 只查询与返回下载链接，不自动下载、不自动安装；优先走 gh-proxy.org 代理，失败回退直连。
 */
class UpdateChecker(
    private val fetchJson: (String) -> String = ::fetchWithConnection
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun checkLatest(currentVersion: String, platform: AppPlatform): UpdateCheckState {
        val raw = fetchReleaseJson()
            ?: return UpdateCheckState.Failed("暂时连接不上更新服务，请检查网络后再试。")

        val dto = runCatching { json.decodeFromString<GitHubReleaseDto>(raw) }.getOrElse {
            return UpdateCheckState.Failed("版本信息解析失败，请稍后重试或前往 Release 页面查看。")
        }
        if (dto.tagName.isBlank()) {
            return UpdateCheckState.Failed("未获取到有效的版本号，请稍后重试。")
        }

        val release = dto.toAppRelease()
        val assets = ReleaseUrls.preferredAssets(release, platform)
        if (assets.isEmpty()) {
            return UpdateCheckState.Failed("已发布新版本，但暂未找到适配当前平台的安装包，请前往 Release 页面查看。")
        }

        return if (AppVersion.isNewer(release.version, currentVersion)) {
            UpdateCheckState.Available(currentVersion = currentVersion, release = release)
        } else {
            UpdateCheckState.UpToDate(currentVersion = currentVersion, latestVersion = release.version)
        }
    }

    private fun fetchReleaseJson(): String? {
        val proxyUrl = ReleaseUrls.viaProxy(LATEST_RELEASE_API)
        return runCatching { fetchJson(proxyUrl) }.getOrNull()
            ?: runCatching { fetchJson(LATEST_RELEASE_API) }.getOrNull()
    }
}

fun fetchWithConnection(url: String): String {
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.connectTimeout = 8_000
    connection.readTimeout = 8_000
    connection.instanceFollowRedirects = true
    connection.setRequestProperty("Accept", "application/vnd.github+json")
    connection.setRequestProperty("User-Agent", "LemonNurseCabin-UpdateChecker")
    return try {
        val code = connection.responseCode
        if (code != HttpURLConnection.HTTP_OK) error("HTTP $code")
        connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    } finally {
        connection.disconnect()
    }
}
