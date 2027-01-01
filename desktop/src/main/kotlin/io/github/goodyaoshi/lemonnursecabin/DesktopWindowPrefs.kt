package io.github.goodyaoshi.lemonnursecabin

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Properties

/** 记住上一次关闭窗口时的宽高，下次启动沿用（大小换行与手机版布局切换都能保留）。 */
object DesktopWindowPrefs {
    private const val FILE_NAME = "window.properties"
    private const val KEY_WIDTH = "width"
    private const val KEY_HEIGHT = "height"
    private const val MIN_WIDTH = 440f
    private const val MIN_HEIGHT = 640f
    private const val MAX_WIDTH = 4096f
    private const val MAX_HEIGHT = 2400f

    fun load(dataDir: File): DpSize? {
        val file = File(dataDir, FILE_NAME)
        if (!file.isFile) return null
        return runCatching {
            val props = Properties()
            file.inputStream().use { props.load(it) }
            val width = props.getProperty(KEY_WIDTH)?.toFloatOrNull()
            val height = props.getProperty(KEY_HEIGHT)?.toFloatOrNull()
            if (width == null || height == null || width < MIN_WIDTH || height < MIN_HEIGHT) {
                null
            } else {
                DpSize(
                    width.coerceAtMost(MAX_WIDTH).dp,
                    height.coerceAtMost(MAX_HEIGHT).dp
                )
            }
        }.getOrNull()
    }

    fun save(dataDir: File, size: DpSize) {
        runCatching {
            dataDir.mkdirs()
            val props = Properties()
            props.setProperty(KEY_WIDTH, size.width.value.toInt().toString())
            props.setProperty(KEY_HEIGHT, size.height.value.toInt().toString())
            File(dataDir, FILE_NAME).outputStream().use { props.store(it, "lemon-nurse-cabin window size") }
        }
    }
}
