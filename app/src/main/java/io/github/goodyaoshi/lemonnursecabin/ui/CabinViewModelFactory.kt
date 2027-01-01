package io.github.goodyaoshi.lemonnursecabin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.github.goodyaoshi.lemonnursecabin.data.repository.CabinRepository

/**
 * Android 端 ViewModel 工厂：MainActivity 通过 viewModel(factory = ...) 创建共享的 CabinViewModel。
 * 桌面端直接构造 CabinViewModel，不需要 Factory，因此这部分留在 app 模块。
 */
class CabinViewModelFactory(
    private val repository: CabinRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CabinViewModel::class.java)) {
            return CabinViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
