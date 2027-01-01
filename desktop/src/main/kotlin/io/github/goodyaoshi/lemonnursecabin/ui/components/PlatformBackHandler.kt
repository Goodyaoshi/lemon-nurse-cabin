package io.github.goodyaoshi.lemonnursecabin.ui.components

import androidx.compose.runtime.Composable

/**
 * 桌面端没有系统返回键：页面内均提供返回/关闭按钮，因此这里保持空实现，
 * 让共享界面源码可以双端编译。
 */
@Composable
@Suppress("UNUSED_PARAMETER")
fun PlatformBackHandler(enabled: Boolean = true, onBack: () -> Unit) {
}
