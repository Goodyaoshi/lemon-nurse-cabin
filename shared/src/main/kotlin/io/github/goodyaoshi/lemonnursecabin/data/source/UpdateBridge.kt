package io.github.goodyaoshi.lemonnursecabin.data.source

import io.github.goodyaoshi.lemonnursecabin.data.model.AppPlatform

/**
 * 平台能力桥：提供当前版本、平台类型，以及跳转浏览器下载 / 复制链接的能力。
 * 由 Android 与桌面端各自实现，共享 ViewModel 与界面只依赖此接口。
 */
interface UpdateBridge {
    val currentVersion: String
    val platform: AppPlatform

    /** 用系统浏览器打开代理后的下载链接，返回是否成功唤起。 */
    fun openInBrowser(url: String): Boolean

    /** 复制下载链接到系统剪贴板，返回是否成功。 */
    fun copyText(text: String): Boolean
}
