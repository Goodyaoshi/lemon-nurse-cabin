package io.github.goodyaoshi.lemonnursecabin.di

import io.github.goodyaoshi.lemonnursecabin.data.repository.CabinRepository
import io.github.goodyaoshi.lemonnursecabin.data.repository.SessionStore
import io.github.goodyaoshi.lemonnursecabin.data.source.ClasspathQuestionBankSource
import java.io.File

/**
 * 桌面端手动依赖容器。用户数据默认保存在：
 * - Windows: %APPDATA%\LemonNurseCabin
 * - 其他系统: ~/.lemon-nurse-cabin
 * 可通过 JVM 参数 -Dlemonnursecabin.dataDir=<目录> 覆盖（便于测试与便携使用）。
 */
class AppContainer(val dataDir: File = defaultDataDir()) {
    private val sessionStore = SessionStore(dataDir)

    val repository: CabinRepository = CabinRepository(
        questionSource = ClasspathQuestionBankSource(),
        sessionStore = sessionStore,
        dataFile = File(dataDir, "progress.json")
    )

    companion object {
        fun defaultDataDir(): File {
            val override = System.getProperty("lemonnursecabin.dataDir")
            if (!override.isNullOrBlank()) return File(override).apply { mkdirs() }

            val os = System.getProperty("os.name").orEmpty().lowercase()
            val base = if (os.contains("win")) {
                File(System.getenv("APPDATA") ?: System.getProperty("user.home"), "LemonNurseCabin")
            } else {
                File(System.getProperty("user.home"), ".lemon-nurse-cabin")
            }
            return base.apply { mkdirs() }
        }
    }
}
