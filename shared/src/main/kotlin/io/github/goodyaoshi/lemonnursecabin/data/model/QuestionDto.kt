package io.github.goodyaoshi.lemonnursecabin.data.model

import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 题库 JSON 的唯一数据契约，后续题库生成与导入都必须遵守这些字段名。
 */
@Serializable
data class QuestionDto(
    val id: String,
    val subject: String,
    val chapter: String,
    @SerialName("knowledge_point")
    val knowledgePoint: String,
    val type: String,
    val difficulty: String,
    @SerialName("cognitive_level")
    val cognitiveLevel: String,
    val question: String,
    val options: List<String> = emptyList(),
    val answer: String,
    val explanation: String = "",
    @SerialName("scoring_points")
    val scoringPoints: List<String> = emptyList(),
    val source: String = "",
    @SerialName("needs_review")
    val needsReview: Boolean = false
)

fun QuestionDto.toEntity(orderIndex: Int): QuestionEntity = QuestionEntity(
    id = id.trim(),
    subject = subject.trim(),
    chapter = chapter.trim(),
    knowledgePoint = knowledgePoint.trim(),
    type = type.trim(),
    difficulty = difficulty.trim(),
    cognitiveLevel = cognitiveLevel.trim(),
    question = question.trim(),
    options = options.map { it.trim() },
    answer = answer.trim(),
    explanation = explanation.trim(),
    scoringPoints = scoringPoints.map { it.trim() },
    source = source.trim(),
    needsReview = needsReview,
    orderIndex = orderIndex
)
