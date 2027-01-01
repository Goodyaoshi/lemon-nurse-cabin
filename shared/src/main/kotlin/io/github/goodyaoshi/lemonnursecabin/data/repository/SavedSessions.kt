package io.github.goodyaoshi.lemonnursecabin.data.repository

import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeResponse
import kotlinx.serialization.Serializable

/**
 * “继续刷题”断点：题号顺序、进度位置、筛选条件、模式，以及本轮已作答题目的作答反馈。
 * [responses] 与 [multiSelections] 带默认值，兼容旧版本只保存题号与位置的断点。
 */
@Serializable
data class SavedPracticeSession(
    val questionIds: List<String>,
    val currentIndex: Int,
    val subjectFilter: String,
    val typeFilter: String,
    val mode: PracticeMode,
    val responses: Map<String, PracticeResponse> = emptyMap(),
    val multiSelections: Map<String, String> = emptyMap()
)

/** 未完成模拟考试的断点：保存卷面、答案、当前题号与暂停时的剩余秒数。 */
@Serializable
data class SavedExamSession(
    val questionIds: List<String>,
    val points: List<Int>,
    val answers: Map<String, String>,
    val currentIndex: Int,
    val remainingSeconds: Long,
    val startedAtMillis: Long
) {
    val totalCount: Int get() = questionIds.size
    val answeredCount: Int get() = answers.count { (id, answer) ->
        id in questionIds && answer.isNotBlank()
    }
}
