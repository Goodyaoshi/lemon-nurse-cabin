package io.github.goodyaoshi.lemonnursecabin.data.source

import io.github.goodyaoshi.lemonnursecabin.data.model.AppPlatform
import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.net.URI

/** 桌面端更新桥：用系统默认浏览器打开代理下载链接，不自动下载或启动安装程序。 */
class DesktopUpdateBridge : UpdateBridge {
    override val currentVersion: String
        get() = System.getProperty("lemonnursecabin.version")
            ?.takeIf { it.isNotBlank() }
            ?: DesktopUpdateBridge::class.java.`package`?.implementationVersion
            ?: "0.0.0"

    override val platform: AppPlatform = AppPlatform.WINDOWS

    override fun openInBrowser(url: String): Boolean = runCatching {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            return false
        }
        Desktop.getDesktop().browse(URI(url))
        true
    }.getOrDefault(false)

    override fun copyText(text: String): Boolean = runCatching {
        Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
        true
    }.getOrDefault(false)
}
