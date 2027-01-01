package io.github.goodyaoshi.lemonnursecabin.data.local

import kotlinx.serialization.Serializable

/**
 * 桌面端题目实体：字段与 Android Room 的 QuestionEntity 完全一致，
 * 共享的界面、领域逻辑与 ViewModel 无需感知存储实现差异。
 */
data class QuestionEntity(
    val id: String,
    val subject: String,
    val chapter: String,
    val knowledgePoint: String,
    val type: String,
    val difficulty: String,
    val cognitiveLevel: String,
    val question: String,
    val options: List<String>,
    val answer: String,
    val explanation: String,
    val scoringPoints: List<String>,
    val source: String,
    val needsReview: Boolean,
    val orderIndex: Int
)

/** 错题科目分布统计结果。 */
data class SubjectWrongCount(
    val subject: String,
    val count: Int
)

/** 单题学习进度：用于首页的已刷题数、正确率和分科目进度。 */
@Serializable
data class StudyProgressEntity(
    val questionId: String,
    val subject: String,
    val lastPracticedAt: Long,
    val attemptCount: Int,
    val correctCount: Int
)

/** 错题记录：与 Android 端一致，同一道题重复答错时累计次数。 */
@Serializable
data class WrongQuestionEntity(
    val questionId: String,
    val wrongCount: Int,
    val lastWrongAt: Long
)
