package io.github.goodyaoshi.lemonnursecabin.ui

import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeResponse
import io.github.goodyaoshi.lemonnursecabin.domain.ExamPaper
import io.github.goodyaoshi.lemonnursecabin.domain.ExamPreview
import io.github.goodyaoshi.lemonnursecabin.domain.ExamQuestion
import io.github.goodyaoshi.lemonnursecabin.domain.ExamResult

sealed interface StartupState {
    data object Loading : StartupState
    data object Ready : StartupState
    data class Error(val message: String) : StartupState
}

data class PracticeUiState(
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val responses: Map<String, PracticeResponse> = emptyMap(),
    /** 多选题还没提交的勾选草稿（按题号保存），翻走再翻回不会丢。 */
    val multiSelections: Map<String, String> = emptyMap(),
    /** 本轮推进到的最远题号；往回翻查看不会让它回退，断点续刷也按它恢复。 */
    val furthestIndex: Int = 0,
    val subjectFilter: String = ALL_FILTER,
    val typeFilter: String = ALL_FILTER,
    val mode: PracticeMode = PracticeMode.SEQUENTIAL,
    val completed: Boolean = false
) {
    val currentQuestion: QuestionEntity? get() = questions.getOrNull(currentIndex)
    val totalCount: Int get() = questions.size
    val answeredCount: Int get() = questions.count { it.id in responses }
    val currentResponse: PracticeResponse? get() = currentQuestion?.let { responses[it.id] }
    val currentAnswered: Boolean get() = currentResponse != null
    /** 当前多选题未提交的勾选。 */
    val currentSelection: String get() = currentQuestion?.let { multiSelections[it.id] }.orEmpty()
    /** 仅回看前面已答过的题目（不是本轮推进到的最远位置）。 */
    val isReviewingAnswered: Boolean get() = currentAnswered && currentIndex < furthestIndex
    /** 本轮还没作答的题目中最靠前的一题，全部答完时为 null。 */
    val nextUnansweredIndex: Int? get() = questions.indexOfFirst { it.id !in responses }.takeIf { it >= 0 }
    val correctCount: Int get() = responses.values.count { it.isCorrect }
    val isLastQuestion: Boolean get() = currentIndex == questions.lastIndex
    /** 进度条表示本轮“已答”进度，往回翻看已答题目时不会倒退。 */
    val progressFraction: Float
        get() = if (questions.isEmpty()) 0f else answeredCount.toFloat() / questions.size
}

/** 模拟考试状态：包含准备页预览、答题中状态与成绩页状态。 */
data class ExamUiState(
    val preview: ExamPreview = ExamPreview(),
    val paper: ExamPaper? = null,
    val currentIndex: Int = 0,
    val answers: Map<String, String> = emptyMap(),
    val remainingSeconds: Long = 0L,
    val startedAtMillis: Long = 0L,
    val deadlineElapsedMillis: Long = 0L,
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val result: ExamResult? = null,
    val lastResult: ExamResult? = null,
    val showWrongOnly: Boolean = true,
    val showSubmitConfirm: Boolean = false,
    val showExitConfirm: Boolean = false,
    val showLeaveConfirm: Boolean = false
) {
    val examQuestions: List<ExamQuestion> get() = paper?.questions.orEmpty()
    val currentExamQuestion: ExamQuestion? get() = examQuestions.getOrNull(currentIndex)
    val currentAnswer: String
        get() = currentExamQuestion?.let { answers[it.question.id] }.orEmpty()
    val answeredCount: Int
        get() = examQuestions.count { !answers[it.question.id].isNullOrBlank() }
    val totalCount: Int get() = examQuestions.size
    val isLastQuestion: Boolean get() = currentIndex >= examQuestions.lastIndex
    /** 进度条表示本轮“已答”进度，回看/跳题时不会倒退。 */
    val progressFraction: Float
        get() = if (examQuestions.isEmpty()) 0f else answeredCount.toFloat() / examQuestions.size
}
