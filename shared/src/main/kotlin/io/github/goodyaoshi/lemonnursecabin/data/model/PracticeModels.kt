package io.github.goodyaoshi.lemonnursecabin.data.model

import kotlinx.serialization.Serializable

/**
 * 单题在本轮练习中的作答状态。
 * 需要随“继续刷题”断点一起落盘，这样翻回已答题目或重启后恢复时，
 * 仍能看到当时选的选项与判分/解析，而不会被当成没答过重新作答。
 */
@Serializable
data class PracticeResponse(
    val userAnswer: String,
    val isCorrect: Boolean,
    // 题库已无主观题，新作答恒为 false；保留字段以兼容旧版本断点 JSON 的反序列化。
    val selfAssessed: Boolean = false
)
