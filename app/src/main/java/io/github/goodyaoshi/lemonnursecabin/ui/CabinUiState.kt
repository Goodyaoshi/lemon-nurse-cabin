package io.github.goodyaoshi.lemonnursecabin.ui

import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.domain.ExamPaper
import io.github.goodyaoshi.lemonnursecabin.domain.ExamPreview
import io.github.goodyaoshi.lemonnursecabin.domain.ExamQuestion
import io.github.goodyaoshi.lemonnursecabin.domain.ExamResult

sealed interface StartupState {
    data object Loading : StartupState
    data object Ready : StartupState
    data class Error(val message: String) : StartupState
}

/** 单题在本轮练习中的作答状态，仅保存在内存，作答明细已同步写入 Room。 */
data class PracticeResponse(
    val userAnswer: String,
    val isCorrect: Boolean,
    val selfAssessed: Boolean = false
)

data class PracticeUiState(
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val responses: Map<String, PracticeResponse> = emptyMap(),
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
    val correctCount: Int get() = responses.values.count { it.isCorrect }
    val isLastQuestion: Boolean get() = currentIndex == questions.lastIndex
    val progressFraction: Float
        get() = if (questions.isEmpty()) 0f else (currentIndex + 1).toFloat() / questions.size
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
    val progressFraction: Float
        get() = if (examQuestions.isEmpty()) 0f else (currentIndex + 1).toFloat() / examQuestions.size
}
