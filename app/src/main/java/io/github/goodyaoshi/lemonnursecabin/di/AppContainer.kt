package io.github.goodyaoshi.lemonnursecabin.di

import android.content.Context
import io.github.goodyaoshi.lemonnursecabin.data.local.CabinDatabase
import io.github.goodyaoshi.lemonnursecabin.data.repository.CabinRepository
import io.github.goodyaoshi.lemonnursecabin.data.repository.SessionStore
import io.github.goodyaoshi.lemonnursecabin.data.source.AndroidUpdateBridge
import io.github.goodyaoshi.lemonnursecabin.data.source.AssetQuestionBankSource
import io.github.goodyaoshi.lemonnursecabin.data.source.QuestionBankSource

/** 手动依赖容器；第一版不引入 Hilt，保持构建简单、离线可用。 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: CabinDatabase = CabinDatabase.getInstance(appContext)
    private val sessionStore = SessionStore(appContext)

    /** 预留题库来源扩展点：后续可替换为文件导入等实现。 */
    private val questionSource: QuestionBankSource = AssetQuestionBankSource(appContext)

    private val seedPreferences = appContext.getSharedPreferences("lemon_question_bank", Context.MODE_PRIVATE)

    val repository: CabinRepository = CabinRepository(
        database = database,
        questionSource = questionSource,
        seedPreferences = seedPreferences,
        sessionStore = sessionStore,
        updateBridge = AndroidUpdateBridge(appContext)
    )
}
