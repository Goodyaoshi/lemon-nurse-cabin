package io.github.goodyaoshi.lemonnursecabin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.local.SubjectWrongCount
import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.DAILY_GOAL_MAX
import io.github.goodyaoshi.lemonnursecabin.data.model.DAILY_GOAL_MIN
import io.github.goodyaoshi.lemonnursecabin.data.model.DailyGoalProgress
import io.github.goodyaoshi.lemonnursecabin.data.model.HomeStats
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeResponse
import io.github.goodyaoshi.lemonnursecabin.data.model.WrongQuestionItem
import io.github.goodyaoshi.lemonnursecabin.data.repository.CabinRepository
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedExamSession
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedPracticeSession
import io.github.goodyaoshi.lemonnursecabin.domain.AnswerGrader
import io.github.goodyaoshi.lemonnursecabin.domain.DailyGoalCalculator
import io.github.goodyaoshi.lemonnursecabin.domain.ExamConfig
import io.github.goodyaoshi.lemonnursecabin.domain.ExamItemResult
import io.github.goodyaoshi.lemonnursecabin.domain.applySelfAssessment
import io.github.goodyaoshi.lemonnursecabin.domain.assembleExam
import io.github.goodyaoshi.lemonnursecabin.domain.finalizePendingAsWrong
import io.github.goodyaoshi.lemonnursecabin.domain.gradeExam
import io.github.goodyaoshi.lemonnursecabin.domain.planExamAnswerWrites
import io.github.goodyaoshi.lemonnursecabin.domain.previewExam
import io.github.goodyaoshi.lemonnursecabin.domain.rebuildExamPaper
import io.github.goodyaoshi.lemonnursecabin.domain.remainingSeconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

import java.time.LocalDate
import java.time.ZoneId

/** 第二阶段 ViewModel：负责题库初始化、首页统计、刷题会话与继续刷题断点。 */
class CabinViewModel(
    private val repository: CabinRepository
) : ViewModel() {

    private val _startupState = MutableStateFlow<StartupState>(StartupState.Loading)
    val startupState: StateFlow<StartupState> = _startupState.asStateFlow()

    val questions: StateFlow<List<QuestionEntity>> = repository.questions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    val homeStats: StateFlow<HomeStats> = repository.homeStats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HomeStats()
    )

    val wrongItems: StateFlow<List<WrongQuestionItem>> = repository.wrongItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    val wrongSubjectCounts: StateFlow<List<SubjectWrongCount>> = repository.wrongSubjectCounts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList()
    )

    val savedSession: StateFlow<SavedPracticeSession?> = repository.savedSession

    val savedExamSession: StateFlow<SavedExamSession?> = repository.savedExamSession

    /** 每日目标完成情况：今日进度、连续打卡与最近 7 天走势，由作答活动与目标值组合而成。 */
    val dailyProgress: StateFlow<DailyGoalProgress> = combine(
        repository.dailyActivity,
        repository.dailyGoal
    ) { activities, goal ->
        DailyGoalCalculator.build(goal, activities, LocalDate.now(ZoneId.systemDefault()))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = DailyGoalProgress(
            goal = repository.dailyGoal.value,
            todayAnswered = 0,
            todayCorrect = 0,
            streakDays = 0,
            bestStreak = 0,
            totalMetDays = 0,
            week = emptyList()
        )
    )

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 64)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _practiceState = MutableStateFlow(PracticeUiState())
    val practiceState: StateFlow<PracticeUiState> = _practiceState.asStateFlow()

    /** 错题重练答对后待用户确认是否移出错题本的题目 ID。 */
    private val _pendingMasteredQuestionId = MutableStateFlow<String?>(null)
    val pendingMasteredQuestionId: StateFlow<String?> = _pendingMasteredQuestionId.asStateFlow()

    private val _examState = MutableStateFlow(ExamUiState())
    val examState: StateFlow<ExamUiState> = _examState.asStateFlow()

    private var initJob: Job? = null
    private var examTimerJob: Job? = null
    private var examSessionRestored = false
    private val recordedExamQuestionIds = mutableSetOf<String>()

    init {
        initializeQuestionBank()
        viewModelScope.launch {
            questions.collect { list ->
                _examState.update { state -> state.copy(preview = previewExam(list)) }
                restoreSavedExamIfNeeded(list)
            }
        }
        observeDailyGoalCelebration()
    }

    /** 调整每日目标（题/天）；非法值由计算器归一化。 */
    fun updateDailyGoal(goal: Int) {
        if (goal < DAILY_GOAL_MIN || goal > DAILY_GOAL_MAX) {
            postMessage("每日目标需在 $DAILY_GOAL_MIN ~ $DAILY_GOAL_MAX 题之间")
            return
        }
        repository.setDailyGoal(goal)
        postMessage("每日目标已更新为 ${DailyGoalCalculator.normalize(goal)} 题/天")
    }

    /** 今日首次达成目标时给一句庆祝提示；仅在“未达标 → 达标”转变时触发。 */
    private fun observeDailyGoalCelebration() {
        viewModelScope.launch {
            var celebrated = false
            dailyProgress.collect { progress ->
                val met = progress.todayMet
                if (met && !celebrated) {
                    celebrated = true
                    postMessage(
                        if (progress.streakDays > 1) {
                            "🎉 今日目标达成！已连续打卡 ${progress.streakDays} 天"
                        } else {
                            "🎉 今日目标达成！完成 ${progress.todayAnswered} 题"
                        }
                    )
                } else if (!met) {
                    celebrated = false
                }
            }
        }
    }

    /** 冷启动后把上次暂停的模拟考试恢复到内存（题号失效时清理断点）。 */
    private fun restoreSavedExamIfNeeded(questions: List<QuestionEntity>) {
        if (examSessionRestored || questions.isEmpty()) return
        examSessionRestored = true
        val saved = repository.savedExamSession.value ?: return
        restoreSavedExamToPaused(saved)
    }

    /**
     * 首页「未完成的模拟考试」入口：把断点恢复到暂停态，
     * 进入答题页后由用户点「继续考试」再开始计时，避免一点击就被扣时间。
     */
    fun resumeSavedExam(): Boolean {
        val saved = repository.savedExamSession.value ?: return false
        examSessionRestored = true
        return restoreSavedExamToPaused(saved)
    }

    private fun restoreSavedExamToPaused(saved: SavedExamSession): Boolean {
        val current = _examState.value
        if (current.isActive && current.paper != null) return true
        val paper = rebuildExamPaper(questions.value, saved.questionIds, saved.points)
        if (paper == null) {
            repository.clearExamSession()
            return false
        }
        val validIds = paper.questions.map { it.question.id }.toSet()
        _examState.update { state ->
            state.copy(
                paper = paper,
                currentIndex = saved.currentIndex.coerceIn(0, paper.questions.lastIndex),
                answers = saved.answers.filterKeys { it in validIds },
                remainingSeconds = saved.remainingSeconds.coerceAtLeast(0L),
                startedAtMillis = saved.startedAtMillis,
                deadlineElapsedMillis = 0L,
                isActive = true,
                isPaused = true,
                result = null,
                showSubmitConfirm = false,
                showExitConfirm = false,
                showLeaveConfirm = false
            )
        }
        return true
    }

    fun retryInitialize() {
        if (_startupState.value is StartupState.Loading) return
        initializeQuestionBank()
    }

    private fun initializeQuestionBank() {
        if (initJob?.isActive == true) return
        _startupState.value = StartupState.Loading
        initJob = viewModelScope.launch {
            runCatching { repository.ensureQuestionBankReady() }
                .onSuccess { _startupState.value = StartupState.Ready }
                .onFailure { error ->
                    _startupState.value = StartupState.Error(
                        error.message ?: "题库加载失败，请检查题库文件后重试"
                    )
                }
        }
    }

    private fun postMessage(message: String) {
        _messages.tryEmit(message)
    }

    // ------------------------------ 刷题会话 ------------------------------

    fun startPractice(subjectFilter: String, typeFilter: String, mode: PracticeMode): Boolean {
        val pool = questions.value.filter { question ->
            (subjectFilter == ALL_FILTER || question.subject == subjectFilter) &&
                (typeFilter == ALL_FILTER || question.type == typeFilter)
        }
        if (pool.isEmpty()) {
            postMessage("当前筛选条件下暂时没有题目，换个组合试试")
            return false
        }
        return launchPractice(pool, subjectFilter, typeFilter, mode)
    }

    /** 错题重练：只取当前筛选范围内的错题，以 WRONG_RETRY 模式进入答题页。 */
    fun startWrongRetry(subjectFilter: String): Boolean {
        val pool = wrongItems.value
            .filter { subjectFilter == ALL_FILTER || it.question.subject == subjectFilter }
            .map { it.question }
        if (pool.isEmpty()) {
            postMessage("当前筛选范围内没有错题")
            return false
        }
        return launchPractice(
            pool = pool,
            subjectFilter = subjectFilter,
            typeFilter = ALL_FILTER,
            mode = PracticeMode.WRONG_RETRY
        )
    }

    fun markMastered(questionId: String) {
        viewModelScope.launch {
            runCatching { repository.markMastered(questionId) }
                .onSuccess { postMessage("已移出错题本，这道题你掌握啦") }
                .onFailure { postMessage("操作失败：${it.message ?: "未知错误"}") }
        }
    }

    fun confirmRemoveMastered() {
        val questionId = _pendingMasteredQuestionId.value ?: return
        _pendingMasteredQuestionId.value = null
        markMastered(questionId)
    }

    fun dismissMasteredPrompt() {
        _pendingMasteredQuestionId.value = null
    }

    private fun launchPractice(
        pool: List<QuestionEntity>,
        subjectFilter: String,
        typeFilter: String,
        mode: PracticeMode
    ): Boolean {
        _pendingMasteredQuestionId.value = null
        val ordered = if (mode == PracticeMode.RANDOM) pool.shuffled() else pool
        val state = PracticeUiState(
            questions = ordered,
            currentIndex = 0,
            responses = emptyMap(),
            multiSelections = emptyMap(),
            furthestIndex = 0,
            subjectFilter = subjectFilter,
            typeFilter = typeFilter,
            mode = mode,
            completed = false
        )
        _practiceState.value = state
        persistPracticeSession(state)
        return true
    }

    /**
     * 恢复上次练习。
     * - 若内存中仍是同一轮练习，保留已作答状态与历史题目的反馈；
     * - 若是冷启动（进程被回收 / 桌面端重开），从断点里把每题的作答与判分一并恢复，
     *   翻回已答题目仍能看到当时选的选项和解析，不需要重新作答；
     * - 落点是本轮推进到的位置，往回翻查看不会让断点后退。
     */
    fun resumePractice(): Boolean {
        _pendingMasteredQuestionId.value = null
        val saved = savedSession.value ?: return false
        val byId = questions.value.associateBy { it.id }
        val restored = saved.questionIds.mapNotNull { byId[it] }
        if (restored.isEmpty()) {
            repository.clearPracticeSession()
            postMessage("上次练习的题目已不存在，请重新选择")
            return false
        }

        val restoredIds = restored.map { it.id }.toSet()
        val savedResponses = saved.responses.filterKeys { it in restoredIds }
        val savedSelections = saved.multiSelections
            .filterKeys { it in restoredIds && it !in savedResponses }
        val safeIndex = saved.currentIndex.coerceIn(0, restored.lastIndex)
        val existing = _practiceState.value
        val sameSession = existing.questions.map { it.id } == restored.map { it.id } &&
            existing.mode == saved.mode &&
            existing.subjectFilter == saved.subjectFilter &&
            existing.typeFilter == saved.typeFilter &&
            !existing.completed

        _practiceState.value = if (sameSession) {
            val mergedResponses = existing.responses +
                savedResponses.filterKeys { it !in existing.responses }
            val mergedSelections = (existing.multiSelections + savedSelections)
                .filterKeys { it !in mergedResponses }
            existing.copy(
                currentIndex = safeIndex,
                responses = mergedResponses,
                multiSelections = mergedSelections,
                furthestIndex = maxOf(existing.furthestIndex, safeIndex)
            )
        } else {
            PracticeUiState(
                questions = restored,
                currentIndex = safeIndex,
                responses = savedResponses,
                multiSelections = savedSelections,
                furthestIndex = safeIndex,
                subjectFilter = saved.subjectFilter,
                typeFilter = saved.typeFilter,
                mode = saved.mode,
                completed = false
            )
        }
        return true
    }

    private fun persistPracticeSession(state: PracticeUiState = _practiceState.value) {
        if (state.questions.isEmpty()) return
        val ids = state.questions.map { it.id }.toSet()
        repository.savePracticeSession(
            SavedPracticeSession(
                questionIds = state.questions.map { it.id },
                // 断点记录本轮推进到的位置，而不是当前正在回看的题号。
                currentIndex = state.furthestIndex.coerceIn(0, state.questions.lastIndex),
                subjectFilter = state.subjectFilter,
                typeFilter = state.typeFilter,
                mode = state.mode,
                responses = state.responses.filterKeys { it in ids },
                multiSelections = state.multiSelections
                    .filterKeys { it in ids && it !in state.responses }
            )
        )
    }

    /** 单选题 / 判断题作答：选项分别为 A-D 或“正确/错误”，作答后立即判分。 */
    fun submitPracticeObjective(userAnswer: String) {
        val state = _practiceState.value
        val question = state.currentQuestion ?: return
        if (question.id in state.responses) return
        if (!AnswerGrader.isObjectiveType(question.type)) return
        val isCorrect = AnswerGrader.gradeObjective(question, userAnswer)
        savePracticeResponse(question, userAnswer, isCorrect, selfAssessed = false)
    }

    /** 简答题 / 案例分析题：用户对照参考答案与评分要点后自评。 */
    fun selfAssessPractice(correct: Boolean) {
        val state = _practiceState.value
        val question = state.currentQuestion ?: return
        if (question.id in state.responses) return
        if (AnswerGrader.isObjectiveType(question.type)) return
        val userAnswer = if (correct) "自评：答对" else "自评：答错"
        savePracticeResponse(question, userAnswer, correct, selfAssessed = true)
    }

    /** 多选题勾选草稿：按题号保存在会话里，翻走再翻回不会丢失已勾选项。 */
    fun updatePracticeMultiSelection(selection: String) {
        val state = _practiceState.value
        val question = state.currentQuestion ?: return
        if (question.id in state.responses) return
        val updatedSelections = if (selection.isBlank()) {
            state.multiSelections - question.id
        } else {
            state.multiSelections + (question.id to selection)
        }
        val updated = state.copy(multiSelections = updatedSelections)
        _practiceState.value = updated
        // 未提交的多选草稿也随断点保存，退出重开后仍保留勾选。
        persistPracticeSession(updated)
    }

    private fun savePracticeResponse(
        question: QuestionEntity,
        userAnswer: String,
        isCorrect: Boolean,
        selfAssessed: Boolean
    ) {
        val state = _practiceState.value
        val updated = state.copy(
            responses = state.responses + (
                question.id to PracticeResponse(
                    userAnswer = userAnswer,
                    isCorrect = isCorrect,
                    selfAssessed = selfAssessed
                )
                ),
            multiSelections = state.multiSelections - question.id
        )
        _practiceState.value = updated
        // 作答后立即更新断点，避免退出/被杀后已答反馈丢失。
        persistPracticeSession(updated)
        if (isCorrect &&
            state.mode == PracticeMode.WRONG_RETRY &&
            wrongItems.value.any { it.question.id == question.id }
        ) {
            _pendingMasteredQuestionId.value = question.id
        }
        viewModelScope.launch {
            runCatching { repository.recordAnswer(question, userAnswer, isCorrect) }
                .onFailure { postMessage("保存作答记录失败：${it.message ?: "未知错误"}") }
        }
    }

    fun practiceNext() {
        val state = _practiceState.value
        if (state.currentQuestion == null) return
        if (state.isLastQuestion) {
            repository.clearPracticeSession()
            _practiceState.value = state.copy(completed = true)
        } else {
            val nextIndex = state.currentIndex + 1
            val next = state.copy(
                currentIndex = nextIndex,
                furthestIndex = maxOf(state.furthestIndex, nextIndex)
            )
            _practiceState.value = next
            persistPracticeSession(next)
        }
    }

    /** 往回翻只改变当前查看的题目，不改变作答状态、进度条与断点位置。 */
    fun practicePrevious() {
        val state = _practiceState.value
        if (state.currentIndex <= 0) return
        _practiceState.value = state.copy(currentIndex = state.currentIndex - 1)
    }

    /** 从完成弹窗回到本轮第一道未作答的题，避免误点“完成本轮”把未答题一起跳过。 */
    fun practiceGoToUnanswered(): Boolean {
        val state = _practiceState.value
        val target = state.nextUnansweredIndex ?: return false
        // 完成本轮时断点已被清空；选择补答需要把断点连同已答记录一起恢复回来。
        val restored = state.copy(
            currentIndex = target,
            furthestIndex = maxOf(state.furthestIndex, state.questions.lastIndex),
            completed = false
        )
        _practiceState.value = restored
        persistPracticeSession(restored)
        return true
    }

    /** 主动放弃当前刷题断点：清除存储与内存态，不会误影响考试断点。 */
    fun abandonPracticeSession() {
        repository.clearPracticeSession()
        _practiceState.value = PracticeUiState()
        _pendingMasteredQuestionId.value = null
    }

    fun practiceAgain() {
        val state = _practiceState.value
        when (state.mode) {
            PracticeMode.WRONG_RETRY -> startWrongRetry(state.subjectFilter)
            PracticeMode.SEQUENTIAL, PracticeMode.RANDOM ->
                startPractice(state.subjectFilter, state.typeFilter, state.mode)
        }
    }

    // ------------------------------ 模拟考试 ------------------------------

    fun startExam(): Boolean {
        val current = _examState.value
        if (current.isActive && current.result == null && current.paper != null) {
            // 已有未完成试卷（通常是暂停状态）：恢复计时后继续，而不是重新组卷。
            resumeExam()
            return true
        }
        if (!current.preview.canStart) {
            postMessage("题库暂无可用题目，无法开始模拟考试")
            return false
        }
        val paper = assembleExam(questions.value)
        if (paper.questions.isEmpty()) {
            postMessage("题库暂无可用题目，无法开始模拟考试")
            return false
        }
        recordedExamQuestionIds.clear()
        examTimerJob?.cancel()
        repository.clearExamSession()
        val durationSeconds = ExamConfig.DURATION_MINUTES * 60L
        val nowElapsed = elapsedRealtimeMillis()
        _examState.update { state ->
            state.copy(
                paper = paper,
                currentIndex = 0,
                answers = emptyMap(),
                remainingSeconds = durationSeconds,
                startedAtMillis = System.currentTimeMillis(),
                deadlineElapsedMillis = nowElapsed + durationSeconds * 1000L,
                isActive = true,
                isPaused = false,
                result = null,
                showSubmitConfirm = false,
                showExitConfirm = false,
                showLeaveConfirm = false,
                showWrongOnly = true
            )
        }
        startExamTimer()
        persistExamSession()
        return true
    }

    private fun startExamTimer() {
        examTimerJob?.cancel()
        examTimerJob = viewModelScope.launch {
            while (isActive) {
                val state = _examState.value
                if (!state.isActive || state.result != null || state.paper == null) break
                if (state.isPaused) {
                    delay(200L)
                    continue
                }
                val remaining = remainingSeconds(
                    deadlineMillis = state.deadlineElapsedMillis,
                    nowMillis = elapsedRealtimeMillis()
                )
                _examState.update { it.copy(remainingSeconds = remaining) }
                if (remaining <= 0L) {
                    submitExamInternal(autoSubmitted = true)
                    break
                }
                delay(250L)
            }
        }
    }

    /** 暂停考试：停止倒计时并把当前进度写入断点；暂停期间不会因超时自动交卷。 */
    fun pauseExam() {
        val state = _examState.value
        if (!state.isActive || state.result != null || state.paper == null || state.isPaused) return
        examTimerJob?.cancel()
        val remaining = remainingSeconds(
            deadlineMillis = state.deadlineElapsedMillis,
            nowMillis = elapsedRealtimeMillis()
        )
        _examState.update {
            it.copy(
                isPaused = true,
                remainingSeconds = remaining,
                deadlineElapsedMillis = 0L,
                showSubmitConfirm = false,
                showExitConfirm = false
            )
        }
        persistExamSession()
    }

    /** 切到后台或锁屏时自动暂停计时。 */
    fun pauseExamIfRunning() {
        pauseExam()
    }

    /** 从暂停状态继续考试：按剩余秒数重新计算截止时间并恢复倒计时。 */
    fun resumeExam() {
        val state = _examState.value
        if (!state.isActive || state.result != null || state.paper == null || !state.isPaused) return
        val remaining = state.remainingSeconds.coerceAtLeast(0L)
        if (remaining <= 0L) {
            submitExamInternal(autoSubmitted = true)
            return
        }
        _examState.update {
            it.copy(
                isPaused = false,
                remainingSeconds = remaining,
                deadlineElapsedMillis = elapsedRealtimeMillis() + remaining * 1000L
            )
        }
        startExamTimer()
        persistExamSession()
    }

    /** 把当前考试状态（题号、分值、答案、当前题、剩余时间）写入断点。 */
    private fun persistExamSession() {
        val state = _examState.value
        val paper = state.paper ?: return
        if (!state.isActive || state.result != null) return
        repository.saveExamSession(
            SavedExamSession(
                questionIds = paper.questions.map { it.question.id },
                points = paper.questions.map { it.points },
                answers = state.answers,
                currentIndex = state.currentIndex,
                remainingSeconds = state.remainingSeconds,
                startedAtMillis = state.startedAtMillis
            )
        )
    }

    fun selectExamAnswer(questionId: String, answer: String) {
        _examState.update { state ->
            if (!state.isActive || state.result != null) {
                state
            } else {
                state.copy(answers = state.answers + (questionId to answer))
            }
        }
        persistExamSession()
    }

    fun goToExamQuestion(index: Int) {
        _examState.update { state ->
            if (!state.isActive || state.result != null || state.paper == null) {
                state
            } else {
                val lastIndex = state.paper.questions.lastIndex.coerceAtLeast(0)
                state.copy(currentIndex = index.coerceIn(0, lastIndex))
            }
        }
        persistExamSession()
    }

    fun nextExamQuestion() {
        val state = _examState.value
        if (!state.isActive || state.isLastQuestion) return
        goToExamQuestion(state.currentIndex + 1)
    }

    fun previousExamQuestion() {
        val state = _examState.value
        if (!state.isActive || state.currentIndex <= 0) return
        goToExamQuestion(state.currentIndex - 1)
    }

    fun requestSubmitExam() {
        _examState.update { state ->
            if (!state.isActive || state.result != null) state else state.copy(showSubmitConfirm = true)
        }
    }

    fun cancelSubmitExam() {
        _examState.update { it.copy(showSubmitConfirm = false) }
    }

    fun submitExam(autoSubmitted: Boolean = false) {
        submitExamInternal(autoSubmitted)
    }

    private fun submitExamInternal(autoSubmitted: Boolean) {
        val state = _examState.value
        val paper = state.paper ?: return
        if (!state.isActive || state.result != null) return
        val submittedAt = System.currentTimeMillis()
        val result = gradeExam(
            paper = paper,
            answers = state.answers,
            startedAtMillis = state.startedAtMillis,
            submittedAtMillis = submittedAt,
            autoSubmitted = autoSubmitted
        )
        _examState.update {
            it.copy(
                isActive = false,
                isPaused = false,
                remainingSeconds = 0L,
                result = result,
                lastResult = result,
                showSubmitConfirm = false,
                showExitConfirm = false,
                showLeaveConfirm = false,
                showWrongOnly = true
            )
        }
        examTimerJob?.cancel()
        repository.clearExamSession()
        persistExamWrites(result.items)
    }

    fun requestExitExam() {
        _examState.update { state ->
            if (!state.isActive || state.result != null) state else state.copy(showExitConfirm = true)
        }
    }

    fun cancelExitExam() {
        _examState.update { it.copy(showExitConfirm = false) }
    }

    /** 退出并放弃本次考试；只清理考试断点，不触碰普通刷题/错题重练断点。 */
    fun abandonExam() {
        examTimerJob?.cancel()
        recordedExamQuestionIds.clear()
        repository.clearExamSession()
        _examState.update { state ->
            state.copy(
                paper = null,
                currentIndex = 0,
                answers = emptyMap(),
                remainingSeconds = 0L,
                startedAtMillis = 0L,
                deadlineElapsedMillis = 0L,
                isActive = false,
                isPaused = false,
                result = null,
                showSubmitConfirm = false,
                showExitConfirm = false,
                showLeaveConfirm = false
            )
        }
    }

    /** 放弃已保存的暂停考试断点，回到可重新组卷的状态。 */
    fun discardSavedExam() {
        if (_examState.value.isActive) {
            abandonExam()
        } else {
            repository.clearExamSession()
        }
    }

    fun assessExamSubjective(questionId: String, correct: Boolean) {
        val state = _examState.value
        val currentResult = state.result ?: return
        val updatedResult = applySelfAssessment(currentResult, questionId, correct)
        if (updatedResult == currentResult) return
        _examState.update {
            it.copy(
                result = updatedResult,
                lastResult = updatedResult
            )
        }
        val updatedItem = updatedResult.items.firstOrNull { it.question.id == questionId } ?: return
        persistExamWrites(listOf(updatedItem))
    }

    fun setExamResultFilter(showWrongOnly: Boolean) {
        _examState.update { it.copy(showWrongOnly = showWrongOnly) }
    }

    /** 打开内存中的上次模考成绩；仅当存在上次成绩时成功。 */
    fun openLastExamResult(): Boolean {
        val last = _examState.value.lastResult ?: return false
        _examState.update {
            it.copy(
                result = last,
                showWrongOnly = true,
                showSubmitConfirm = false,
                showExitConfirm = false,
                showLeaveConfirm = false
            )
        }
        return true
    }

    /** 成绩页点完成：仍有待自评时弹出离开确认并返回 false；否则清理成绩并返回 true。 */
    fun finishExamResult(): Boolean {
        val current = _examState.value.result
        if (current != null && current.pendingCount > 0) {
            _examState.update { it.copy(showLeaveConfirm = true) }
            return false
        }
        examTimerJob?.cancel()
        _examState.update {
            it.copy(
                result = null,
                showLeaveConfirm = false,
                showWrongOnly = true
            )
        }
        return true
    }

    fun dismissLeaveConfirm() {
        _examState.update { it.copy(showLeaveConfirm = false) }
    }

    /** 确认离开成绩页：剩余待自评题目统一按答错处理，并写入错题本一次。 */
    fun confirmLeaveExamResult() {
        val current = _examState.value.result
        if (current != null && current.pendingCount > 0) {
            val finalized = finalizePendingAsWrong(current)
            persistExamWrites(finalized.items)
            _examState.update {
                it.copy(
                    result = null,
                    lastResult = finalized,
                    showLeaveConfirm = false,
                    showWrongOnly = true
                )
            }
        } else {
            _examState.update { it.copy(result = null, showLeaveConfirm = false) }
        }
    }

    private fun persistExamWrites(items: List<ExamItemResult>) {
        val writes = planExamAnswerWrites(items, recordedExamQuestionIds)
        writes.forEach { write ->
            recordedExamQuestionIds.add(write.question.id)
            viewModelScope.launch {
                runCatching { repository.recordAnswer(write.question, write.userAnswer, write.isCorrect) }
                    .onFailure { postMessage("保存模拟考试作答失败：${it.message ?: "未知错误"}") }
            }
        }
    }
}
