package io.github.goodyaoshi.lemonnursecabin.data.model

import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import kotlin.math.roundToInt

data class SubjectProgress(
    val subject: String,
    val totalQuestions: Int,
    val attemptedQuestions: Int,
    val totalAttempts: Int,
    val correctAttempts: Int
) {
    val progressPercent: Int
        get() = if (totalQuestions == 0) 0 else ((attemptedQuestions * 100.0) / totalQuestions).roundToInt()

    val accuracyPercent: Int?
        get() = if (totalAttempts == 0) null else ((correctAttempts * 100.0) / totalAttempts).roundToInt()
}

data class HomeStats(
    val totalQuestions: Int = 0,
    val attemptedQuestions: Int = 0,
    val totalAttempts: Int = 0,
    val correctAttempts: Int = 0,
    val wrongCount: Int = 0,
    val subjects: List<SubjectProgress> = emptyList()
) {
    val accuracyPercent: Int?
        get() = if (totalAttempts == 0) null else ((correctAttempts * 100.0) / totalAttempts).roundToInt()
}

/** 错题本列表项：题目、累计答错次数与最近一次答错时间。 */
data class WrongQuestionItem(
    val question: QuestionEntity,
    val wrongCount: Int,
    val lastWrongAt: Long
)
