package io.github.goodyaoshi.lemonnursecabin

import io.github.goodyaoshi.lemonnursecabin.data.model.AppPlatform
import io.github.goodyaoshi.lemonnursecabin.data.model.AppVersion
import io.github.goodyaoshi.lemonnursecabin.data.model.GH_PROXY_PREFIX
import io.github.goodyaoshi.lemonnursecabin.data.model.LATEST_RELEASE_API
import io.github.goodyaoshi.lemonnursecabin.data.model.ReleaseUrls
import io.github.goodyaoshi.lemonnursecabin.data.model.UpdateCheckState
import io.github.goodyaoshi.lemonnursecabin.data.source.UpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    private val sampleRelease = """
        {
          "tag_name": "v1.10.0",
          "published_at": "2027-02-01T08:00:00Z",
          "body": "修复提醒\n**Full Changelog**: https://github.com/Goodyaoshi/lemon-nurse-cabin/compare/v1.9.2...v1.10.0",
          "assets": [
            {"name": "lemon-nurse-cabin-1.10.0.apk", "size": 12000000, "browser_download_url": "https://github.com/Goodyaoshi/lemon-nurse-cabin/releases/download/v1.10.0/lemon-nurse-cabin-1.10.0.apk"},
            {"name": "lemon-nurse-cabin-1.10.0.apk.sha256", "size": 65, "browser_download_url": "https://github.com/Goodyaoshi/lemon-nurse-cabin/releases/download/v1.10.0/lemon-nurse-cabin-1.10.0.apk.sha256"},
            {"name": "lemon-nurse-cabin-1.10.0-windows-x64-portable.zip", "size": 100000000, "browser_download_url": "https://github.com/Goodyaoshi/lemon-nurse-cabin/releases/download/v1.10.0/lemon-nurse-cabin-1.10.0-windows-x64-portable.zip"},
            {"name": "lemon-nurse-cabin-1.10.0-windows-x64.msi", "size": 101000000, "browser_download_url": "https://github.com/Goodyaoshi/lemon-nurse-cabin/releases/download/v1.10.0/lemon-nurse-cabin-1.10.0-windows-x64.msi"}
          ]
        }
    """.trimIndent()

    @Test
    fun versionCompare_handlesVPrefixMinorMajorAndInvalid() {
        assertTrue(AppVersion.isNewer("1.9.3", "1.9.2"))
        assertTrue(AppVersion.isNewer("v1.10.0", "1.9.2"))
        assertTrue(AppVersion.isNewer("2.0.0", "1.99.99"))
        assertFalse(AppVersion.isNewer("v1.9.2", "1.9.2"))
        assertFalse(AppVersion.isNewer("1.9.1", "1.9.2"))
        assertFalse(AppVersion.isNewer("1.9.2-rc1", "1.9.2"))
        assertTrue(AppVersion.isNewer("1.9.2", "1.9.2-rc1"))
        assertFalse(AppVersion.isNewer("unknown", "1.9.2"))
    }

    @Test
    fun proxyUrl_prefixesGithubLinksWithoutDoublePrefix() {
        val original = "https://github.com/Goodyaoshi/lemon-nurse-cabin/releases/download/v1.9.2/app.apk"
        assertEquals(GH_PROXY_PREFIX + original, ReleaseUrls.viaProxy(original))
        assertEquals(GH_PROXY_PREFIX + original, ReleaseUrls.viaProxy(ReleaseUrls.viaProxy(original)))
        assertEquals("", ReleaseUrls.viaProxy(""))
    }

    @Test
    fun preferredAssets_filtersByPlatformAndExcludesChecksums() {
        val checker = UpdateChecker(fetchJson = { sampleRelease })
        val state = checker.checkLatest("1.9.2", AppPlatform.ANDROID)
        assertTrue(state is UpdateCheckState.Available)
        state as UpdateCheckState.Available
        val android = ReleaseUrls.preferredAssets(state.release, AppPlatform.ANDROID)
        assertEquals(1, android.size)
        assertTrue(android.first().name.endsWith(".apk"))
        assertTrue(android.first().proxyUrl.startsWith(GH_PROXY_PREFIX + "https://github.com/"))

        val windows = ReleaseUrls.preferredAssets(state.release, AppPlatform.WINDOWS)
        assertEquals(2, windows.size)
        assertTrue(windows.first().name.endsWith(".msi"))
        assertTrue(windows[1].name.endsWith("-portable.zip"))
        assertEquals("修复提醒", state.release.notes)
    }

    @Test
    fun checkLatest_usesProxyFirstAndReportsAvailable() {
        val called = mutableListOf<String>()
        val checker = UpdateChecker { url ->
            called.add(url)
            sampleRelease
        }
        val state = checker.checkLatest("1.9.2", AppPlatform.WINDOWS)
        assertTrue(state is UpdateCheckState.Available)
        assertEquals(listOf(ReleaseUrls.viaProxy(LATEST_RELEASE_API)), called)
    }

    @Test
    fun checkLatest_fallsBackToDirectApiWhenProxyFails() {
        val called = mutableListOf<String>()
        val checker = UpdateChecker { url ->
            called.add(url)
            if (url.startsWith(GH_PROXY_PREFIX)) error("proxy down") else sampleRelease
        }
        assertTrue(checker.checkLatest("1.9.2", AppPlatform.ANDROID) is UpdateCheckState.Available)
        assertEquals(listOf(ReleaseUrls.viaProxy(LATEST_RELEASE_API), LATEST_RELEASE_API), called)
    }

    @Test
    fun checkLatest_reportsUpToDateAndInvalidResponses() {
        val normal = UpdateChecker { sampleRelease }
        val upToDate = normal.checkLatest("1.10.0", AppPlatform.ANDROID)
        assertTrue(upToDate is UpdateCheckState.UpToDate)
        assertEquals("1.10.0", (upToDate as UpdateCheckState.UpToDate).latestVersion)

        val broken = UpdateChecker { "not json" }
        assertTrue(broken.checkLatest("1.9.2", AppPlatform.ANDROID) is UpdateCheckState.Failed)

        val offline = UpdateChecker { error("offline") }
        assertTrue(offline.checkLatest("1.9.2", AppPlatform.ANDROID) is UpdateCheckState.Failed)

        val noAsset = UpdateChecker {
            """{"tag_name":"v1.10.0","assets":[]}"""
        }
        assertTrue(noAsset.checkLatest("1.9.2", AppPlatform.WINDOWS) is UpdateCheckState.Failed)
    }
}
