package io.github.goodyaoshi.lemonnursecabin.ui.adaptive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 窗口宽度档位（按 dp 划分），用于让同一套界面在手机竖屏、桌面宽屏与窗口缩放时都保持合适的排版：
 * - [Compact]：手机竖屏或很窄的桌面窗口，沿用底部导航与单列布局；
 * - [Medium]：小平板或半宽的桌面窗口，仍是单列，但内容居中限宽；
 * - [Expanded]：桌面宽屏或平板横屏，使用侧边导航并把部分页面改为双列。
 */
enum class WindowLayout {
    Compact,
    Medium,
    Expanded
}

/** 当前可用宽度对应的布局档位。阈值按 Material 3 的窗口尺寸分级习惯取值。 */
fun windowLayoutForWidth(width: Dp): WindowLayout = when {
    width < 600.dp -> WindowLayout.Compact
    width < 900.dp -> WindowLayout.Medium
    else -> WindowLayout.Expanded
}

/** 由 [CabinApp] 在根部根据窗口宽度提供，页面内部按需读取以切换多列排版。 */
val LocalWindowLayout = staticCompositionLocalOf { WindowLayout.Compact }

/**
 * 在 [BoxWithConstraints] 内计算布局档位并下发给子树，
 * 避免每个页面各自重复测量窗口宽度。
 */
@Composable
fun ProvideWindowLayout(content: @Composable (WindowLayout) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val layout = windowLayoutForWidth(maxWidth)
        CompositionLocalProvider(LocalWindowLayout provides layout) {
            content(layout)
        }
    }
}

/**
 * 宽屏下把页面内容限制在 [maxWidth] 内并水平居中，避免文字行过长、卡片被拉伸；
 * 窗口窄于 [maxWidth] 时与普通全宽布局完全一致（手机端零变化）。
 */
@Composable
fun AdaptiveContent(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 1080.dp,
    content: @Composable () -> Unit
) {
    if (LocalWindowLayout.current == WindowLayout.Compact) {
        Box(modifier = modifier.fillMaxSize()) {
            content()
        }
        return
    }
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = maxWidth)
                .fillMaxWidth()
        ) {
            content()
        }
    }
}

/** 常用内容列宽：首页、列表页与答题页分别取值，保证阅读行宽舒适。 */
object AdaptiveWidths {
    val Home: Dp = 1180.dp
    val Listing: Dp = 1080.dp
    val Session: Dp = 960.dp
}
