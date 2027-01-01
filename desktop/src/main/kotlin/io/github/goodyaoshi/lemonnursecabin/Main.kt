package io.github.goodyaoshi.lemonnursecabin

import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.useResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.goodyaoshi.lemonnursecabin.di.AppContainer
import io.github.goodyaoshi.lemonnursecabin.ui.CabinViewModel
import io.github.goodyaoshi.lemonnursecabin.ui.navigation.CabinApp
import io.github.goodyaoshi.lemonnursecabin.ui.theme.LemonNurseCabinTheme
import java.awt.Dimension

/** 默认按桌面宽屏打开，界面会随窗口宽度自动切换导航形态与列数；缩小窗口也能回到手机版排版。 */
private val DEFAULT_WINDOW_SIZE = DpSize(1200.dp, 820.dp)

fun main() = application {
    val container = remember { AppContainer() }
    val viewModel = remember { CabinViewModel(container.repository) }
    val savedSize = remember { DesktopWindowPrefs.load(container.dataDir) }
    val windowState = rememberWindowState(
        size = savedSize ?: DEFAULT_WINDOW_SIZE,
        position = WindowPosition.PlatformDefault
    )
    val appIcon = BitmapPainter(useResource("app-icon.png") { loadImageBitmap(it) })

    Window(
        onCloseRequest = {
            // 直接关闭窗口也先把进行中的模考按当前剩余时间暂停并写入断点，下次打开可继续作答。
            viewModel.pauseExamIfRunning()
            DesktopWindowPrefs.save(container.dataDir, windowState.size)
            exitApplication()
        },
        title = "柠檬护理舱 · 护理学专升本",
        icon = appIcon,
        state = windowState
    ) {
        window.minimumSize = Dimension(440, 640)
        LemonNurseCabinTheme {
            CabinApp(viewModel = viewModel)
        }
    }
}
