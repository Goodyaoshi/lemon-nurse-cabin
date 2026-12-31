package io.github.goodyaoshi.lemonnursecabin.data.source

import android.content.Context
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionDto
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.data.model.Subject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

object QuestionBankConfig {
    const val ASSET_FILE = "questions.json"
    const val VERSION = "2.0.0"
}

class QuestionBankException(message: String) : Exception(message)

/**
 * 题库来源扩展点。
 * 第一版只有内置 assets 实现；后续做“导入题库”时，只需新增文件/剪贴板等实现，
 * 再由 CabinRepository.ensureQuestionBankReady() 的统一流程校验并落库。
 */
interface QuestionBankSource {
    suspend fun loadQuestions(): List<QuestionDto>
}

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

/** 对题库进行契约校验，避免坏题进入数据库。 */
object QuestionBankValidator {
    private val subjectLabels = Subject.entries.map { it.label }.toSet()
    private val difficulties = setOf("基础", "中等", "难")
    private val cognitiveLevels = setOf("记忆", "理解", "应用", "分析")
    private val singleAnswers = setOf("A", "B", "C", "D")
    private val judgeAnswers = setOf("正确", "错误")

    fun validate(questions: List<QuestionDto>): List<String> {
        val errors = mutableListOf<String>()
        if (questions.isEmpty()) {
            return listOf("题库为空，至少需要 1 道题目")
        }

        val seenIds = mutableSetOf<String>()
        questions.forEachIndexed { index, dto ->
            val id = dto.id.trim()
            val label = buildString {
                append("第 ${index + 1} 题")
                if (id.isNotBlank()) append("（$id）")
            }
            fun error(message: String) {
                errors += "$label：$message"
            }

            if (id.isBlank()) {
                error("id 不能为空")
            } else if (!seenIds.add(id)) {
                error("id 重复")
            }
            if (dto.subject.trim() !in subjectLabels) {
                error("subject 必须是 ${subjectLabels.joinToString(" / ")} 之一")
            }
            if (dto.chapter.isBlank()) error("chapter 不能为空")
            if (dto.knowledgePoint.isBlank()) error("knowledge_point 不能为空")
            if (dto.question.isBlank()) error("question 不能为空")
            if (dto.difficulty.trim() !in difficulties) {
                error("difficulty 必须是 基础 / 中等 / 难 之一")
            }
            if (dto.cognitiveLevel.trim() !in cognitiveLevels) {
                error("cognitive_level 必须是 记忆 / 理解 / 应用 / 分析 之一")
            }
            if (dto.explanation.isBlank()) error("explanation 不能为空")
            if (dto.scoringPoints.any { it.isBlank() }) {
                error("scoring_points 不能包含空字符串")
            }

            when (QuestionType.fromCode(dto.type.trim())) {
                QuestionType.SINGLE -> {
                    if (dto.options.size != 4) {
                        error("单选题必须提供 4 个选项")
                    } else {
                        dto.options.forEachIndexed { optionIndex, option ->
                            val letter = 'A' + optionIndex
                            val pattern = Regex("^$letter[.．、]\\s*\\S")
                            if (!pattern.containsMatchIn(option.trim())) {
                                error("选项 ${letter} 必须以“$letter. ”开头")
                            }
                        }
                    }
                    if (dto.answer.trim() !in singleAnswers) {
                        error("单选题 answer 必须为 A / B / C / D")
                    }
                }

                QuestionType.MULTIPLE -> {
                    if (dto.options.size != 4) {
                        error("多选题必须提供 4 个选项")
                    } else {
                        dto.options.forEachIndexed { optionIndex, option ->
                            val letter = 'A' + optionIndex
                            val pattern = Regex("^$letter[.．、]\\s*\\S")
                            if (!pattern.containsMatchIn(option.trim())) {
                                error("选项 ${letter} 必须以“$letter. ”开头")
                            }
                        }
                    }
                    val answer = dto.answer.trim()
                    val normalized = ('A'..'D').filter { letter -> letter in answer }.joinToString("")
                    val wellFormed = answer.length in 2..4 &&
                        answer.all { letter -> letter.toString() in singleAnswers } &&
                        normalized.length == answer.length &&
                        answer == normalized
                    if (!wellFormed) {
                        error("多选题 answer 必须为 2～4 个不重复的大写字母且按字母顺序排列，如 ABD")
                    }
                }

                QuestionType.JUDGE -> {
                    if (dto.answer.trim() !in judgeAnswers) {
                        error("判断题 answer 必须为 正确 / 错误")
                    }
                }

                QuestionType.SHORT, QuestionType.CASE -> {
                    if (dto.answer.isBlank()) error("主观题 answer 不能为空（应为参考答案）")
                    if (dto.scoringPoints.isEmpty()) {
                        error("简答题 / 案例分析题必须提供评分要点")
                    }
                }

                null -> error("type 必须是 single / multiple / judge / short / case 之一")
            }
        }
        return errors
    }
}
