package io.github.goodyaoshi.lemonnursecabin

import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.useResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.goodyaoshi.lemonnursecabin.di.AppContainer
import io.github.goodyaoshi.lemonnursecabin.ui.CabinViewModel
import io.github.goodyaoshi.lemonnursecabin.ui.navigation.CabinApp
import io.github.goodyaoshi.lemonnursecabin.ui.theme.LemonNurseCabinTheme
import java.awt.Dimension

fun main() = application {
    val container = remember { AppContainer() }
    val viewModel = remember { CabinViewModel(container.repository) }
    val windowState = rememberWindowState(size = DpSize(480.dp, 920.dp))
    val appIcon = BitmapPainter(useResource("app-icon.png") { loadImageBitmap(it) })

    Window(
        onCloseRequest = {
            // 直接关闭窗口也先把进行中的模考按当前剩余时间暂停并写入断点，下次打开可继续作答。
            viewModel.pauseExamIfRunning()
            exitApplication()
        },
        title = "柠檬护理舱 · 护理学专升本",
        icon = appIcon,
        state = windowState
    ) {
        window.minimumSize = Dimension(380, 640)
        LemonNurseCabinTheme {
            CabinApp(viewModel = viewModel)
        }
    }
}
