package io.github.goodyaoshi.lemonnursecabin.data.source

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import io.github.goodyaoshi.lemonnursecabin.BuildConfig
import io.github.goodyaoshi.lemonnursecabin.data.model.AppPlatform

/** Android 端更新桥：只跳系统浏览器下载 APK，不申请安装未知应用的静默权限。 */
class AndroidUpdateBridge(private val context: Context) : UpdateBridge {
    private val appContext = context.applicationContext

    override val currentVersion: String = BuildConfig.VERSION_NAME
    override val platform: AppPlatform = AppPlatform.ANDROID

    override fun openInBrowser(url: String): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        appContext.startActivity(intent)
        true
    }.getOrDefault(false)

    override fun copyText(text: String): Boolean = runCatching {
        val manager = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        manager.setPrimaryClip(ClipData.newPlainText("下载地址", text))
        true
    }.getOrDefault(false)
}
