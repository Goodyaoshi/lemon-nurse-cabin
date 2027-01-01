package io.github.goodyaoshi.lemonnursecabin.data.source

import android.content.Context
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Android 端题库来源：从 APK 的 assets/questions.json 读取。 */
class AssetQuestionBankSource(
    private val context: Context
) : QuestionBankSource {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun loadQuestions(): List<QuestionDto> = withContext(Dispatchers.IO) {
        val raw = context.assets
            .open(QuestionBankConfig.ASSET_FILE)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        try {
            json.decodeFromString<List<QuestionDto>>(raw)
        } catch (e: SerializationException) {
            throw QuestionBankException("题库 JSON 解析失败：${e.message ?: "格式不正确"}")
        } catch (e: IllegalArgumentException) {
            throw QuestionBankException("题库 JSON 解析失败：${e.message ?: "格式不正确"}")
        }
    }
}
