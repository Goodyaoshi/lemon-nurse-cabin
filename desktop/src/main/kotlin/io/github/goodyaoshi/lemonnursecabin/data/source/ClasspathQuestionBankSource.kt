package io.github.goodyaoshi.lemonnursecabin.data.source

import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** 桌面端题库来源：从打包进应用的 classpath 资源 questions.json 读取。 */
class ClasspathQuestionBankSource : QuestionBankSource {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun loadQuestions(): List<QuestionDto> = withContext(Dispatchers.IO) {
        val stream = javaClass.classLoader.getResourceAsStream(QuestionBankConfig.ASSET_FILE)
            ?: throw QuestionBankException("内置题库资源缺失：${QuestionBankConfig.ASSET_FILE}")
        val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        try {
            json.decodeFromString<List<QuestionDto>>(raw)
        } catch (e: SerializationException) {
            throw QuestionBankException("题库 JSON 解析失败：${e.message ?: "格式不正确"}")
        } catch (e: IllegalArgumentException) {
            throw QuestionBankException("题库 JSON 解析失败：${e.message ?: "格式不正确"}")
        }
    }
}
