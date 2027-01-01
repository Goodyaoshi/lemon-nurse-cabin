package io.github.goodyaoshi.lemonnursecabin.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

/** 系统返回键处理：Android 交给 Activity 的返回分发；桌面端在 desktop 模块提供空实现。 */
@Composable
fun PlatformBackHandler(enabled: Boolean = true, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}
