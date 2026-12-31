package io.github.goodyaoshi.lemonnursecabin.domain

import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType

/** 纯函数判分逻辑，便于单元测试与后续扩展题型。 */
object AnswerGrader {
    fun isObjectiveType(type: String): Boolean {
        val questionType = QuestionType.fromCode(type)
        return questionType == QuestionType.SINGLE || questionType == QuestionType.JUDGE
    }

    fun gradeObjective(question: QuestionEntity, userAnswer: String): Boolean {
        val answer = userAnswer.trim()
        if (answer.isEmpty()) return false
        return when (QuestionType.fromCode(question.type)) {
            QuestionType.SINGLE -> answer.equals(question.answer.trim(), ignoreCase = true)
            QuestionType.JUDGE -> answer == question.answer.trim()
            else -> false
        }
    }
}
