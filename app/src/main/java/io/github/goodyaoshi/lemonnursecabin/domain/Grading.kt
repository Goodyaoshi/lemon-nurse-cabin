package io.github.goodyaoshi.lemonnursecabin.domain

import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType

/** 纯函数判分逻辑，便于单元测试与后续扩展题型。 */
object AnswerGrader {
    private val OPTION_LETTERS = 'A'..'D'

    fun isObjectiveType(type: String): Boolean {
        val questionType = QuestionType.fromCode(type)
        return questionType == QuestionType.SINGLE ||
            questionType == QuestionType.MULTIPLE ||
            questionType == QuestionType.JUDGE
    }

    fun gradeObjective(question: QuestionEntity, userAnswer: String): Boolean {
        val answer = userAnswer.trim()
        if (answer.isEmpty()) return false
        return when (QuestionType.fromCode(question.type)) {
            QuestionType.SINGLE -> answer.equals(question.answer.trim(), ignoreCase = true)
            QuestionType.MULTIPLE ->
                normalizeMultipleAnswer(answer) == normalizeMultipleAnswer(question.answer)
            QuestionType.JUDGE -> answer == question.answer.trim()
            else -> false
        }
    }

    /** 多选题答案规范化：保留 A-D、转大写、去重并升序排列，如 "c, a" → "AC"。 */
    fun normalizeMultipleAnswer(answer: String): String = answer
        .uppercase()
        .filter { it in OPTION_LETTERS }
        .toSet()
        .sorted()
        .joinToString("")

    /** 多选题点击某个选项：已选则取消，未选则加入，返回规范化后的答案串。 */
    fun toggleMultipleAnswer(current: String, letter: String): String {
        val target = letter.trim().uppercase().firstOrNull() ?: return normalizeMultipleAnswer(current)
        if (target !in OPTION_LETTERS) return normalizeMultipleAnswer(current)
        val selected = normalizeMultipleAnswer(current).toSet().toMutableSet()
        if (!selected.add(target)) selected.remove(target)
        return selected.sorted().joinToString("")
    }
}
