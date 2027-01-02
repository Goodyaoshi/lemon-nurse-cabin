package io.github.goodyaoshi.lemonnursecabin.data.repository

import android.content.SharedPreferences
import androidx.room.withTransaction
import io.github.goodyaoshi.lemonnursecabin.data.local.AnswerRecordDao
import io.github.goodyaoshi.lemonnursecabin.data.local.AnswerRecordEntity
import io.github.goodyaoshi.lemonnursecabin.data.local.CabinDatabase
import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionDao
import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.local.StudyProgressDao
import io.github.goodyaoshi.lemonnursecabin.data.local.StudyProgressEntity
import io.github.goodyaoshi.lemonnursecabin.data.local.SubjectWrongCount
import io.github.goodyaoshi.lemonnursecabin.data.local.WrongQuestionDao
import io.github.goodyaoshi.lemonnursecabin.data.local.WrongQuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.local.WrongQuestionWithQuestion
import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.DEFAULT_DAILY_GOAL
import io.github.goodyaoshi.lemonnursecabin.data.model.DailyActivity
import io.github.goodyaoshi.lemonnursecabin.data.model.HomeStats
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionDto
import io.github.goodyaoshi.lemonnursecabin.data.model.Subject
import io.github.goodyaoshi.lemonnursecabin.data.model.SubjectProgress
import io.github.goodyaoshi.lemonnursecabin.data.model.WrongQuestionItem
import io.github.goodyaoshi.lemonnursecabin.data.model.aggregateDailyActivity
import io.github.goodyaoshi.lemonnursecabin.data.model.toEntity
import io.github.goodyaoshi.lemonnursecabin.data.source.QuestionBankConfig
import io.github.goodyaoshi.lemonnursecabin.data.source.QuestionBankException
import io.github.goodyaoshi.lemonnursecabin.data.source.QuestionBankSource
import io.github.goodyaoshi.lemonnursecabin.data.source.QuestionBankValidator
import io.github.goodyaoshi.lemonnursecabin.data.source.UpdateBridge
import io.github.goodyaoshi.lemonnursecabin.domain.DailyGoalCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * 单一数据仓库：负责题库入库、作答落库、错题记录与首页统计。
 * 不依赖后端，所有数据都来自本地 Room 与 SharedPreferences。
 */
class CabinRepository(
    private val database: CabinDatabase,
    private val questionSource: QuestionBankSource,
    private val seedPreferences: SharedPreferences,
    private val sessionStore: SessionStore,
    val updateBridge: UpdateBridge
) {
    private val questionDao: QuestionDao = database.questionDao()
    private val answerRecordDao: AnswerRecordDao = database.answerRecordDao()
    private val wrongQuestionDao: WrongQuestionDao = database.wrongQuestionDao()
    private val studyProgressDao: StudyProgressDao = database.studyProgressDao()

    private val seedMutex = Mutex()

    /** 每日目标（题/天），存 SharedPreferences，随保存立即生效。 */
    private val _dailyGoal = MutableStateFlow(
        seedPreferences.getInt(KEY_DAILY_GOAL, DEFAULT_DAILY_GOAL)
    )
    val dailyGoal: StateFlow<Int> = _dailyGoal.asStateFlow()

    /**
     * 最近 40 天的按日作答活动（本地自然日口径），供每日目标与连续打卡统计。
     * 直接复用已有的作答流水表 answer_records，不额外建表。
     */
    val dailyActivity: Flow<List<DailyActivity>> = answerRecordDao
        .observeSince(System.currentTimeMillis() - DAILY_ACTIVITY_WINDOW_MILLIS)
        .map { records -> aggregateDailyActivity(records.map { it.timestamp to it.isCorrect }) }

    fun setDailyGoal(goal: Int) {
        val normalized = DailyGoalCalculator.normalize(goal)
        _dailyGoal.value = normalized
        seedPreferences.edit().putInt(KEY_DAILY_GOAL, normalized).apply()
    }

    val questions: Flow<List<QuestionEntity>> = questionDao.observeAll()

    /** 错题本列表：按最近答错时间倒序排列，关联题目不存在时自动跳过。 */
    val wrongItems: Flow<List<WrongQuestionItem>> = wrongQuestionDao
        .observeAllWithQuestion()
        .map { rows -> rows.toWrongItems() }

    /** 错题科目分布（仅统计题库中仍存在的题目）。 */
    val wrongSubjectCounts: Flow<List<SubjectWrongCount>> = wrongQuestionDao.observeSubjectCounts()

    val homeStats: Flow<HomeStats> = combine(
        questionDao.observeAll(),
        studyProgressDao.observeAll(),
        wrongQuestionDao.observeCount()
    ) { questions, progressList, wrongCount ->
        buildHomeStats(questions, progressList, wrongCount)
    }

    val savedSession: StateFlow<SavedPracticeSession?> = sessionStore.session

    val savedExamSession: StateFlow<SavedExamSession?> = sessionStore.examSession

    /**
     * 首次启动（或题库版本升级）时，从题库来源解析、校验并写入 Room。
     * 第一版来源为 assets/questions.json，不提供导入入口。
     */
    suspend fun ensureQuestionBankReady() = seedMutex.withLock {
        val savedVersion = seedPreferences.getString(KEY_BANK_VERSION, null)
        if (questionDao.count() > 0 && savedVersion == QuestionBankConfig.VERSION) {
            return@withLock
        }

        val loaded: List<QuestionDto> = questionSource.loadQuestions()
        val errors = QuestionBankValidator.validate(loaded)
        if (errors.isNotEmpty()) {
            throw QuestionBankException(
                "题库校验未通过：" + errors.take(4).joinToString("；") +
                    if (errors.size > 4) " 等 ${errors.size} 处问题" else ""
            )
        }

        val entities = loaded.mapIndexed { index, dto -> dto.toEntity(index) }
        database.withTransaction {
            questionDao.deleteAll()
            questionDao.insertAll(entities)
        }
        seedPreferences.edit()
            .putString(KEY_BANK_VERSION, QuestionBankConfig.VERSION)
            .putInt(KEY_BANK_COUNT, entities.size)
            .apply()
    }

    /** 记录一次作答，并同步更新单题进度；答错时写入错题表，供下一阶段错题本使用。 */
    suspend fun recordAnswer(
        question: QuestionEntity,
        userAnswer: String,
        isCorrect: Boolean
    ) {
        database.withTransaction {
            val now = System.currentTimeMillis()
            answerRecordDao.insert(
                AnswerRecordEntity(
                    questionId = question.id,
                    userAnswer = userAnswer,
                    isCorrect = isCorrect,
                    timestamp = now
                )
            )

            val previousProgress = studyProgressDao.get(question.id)
            studyProgressDao.upsert(
                StudyProgressEntity(
                    questionId = question.id,
                    subject = question.subject,
                    lastPracticedAt = now,
                    attemptCount = (previousProgress?.attemptCount ?: 0) + 1,
                    correctCount = (previousProgress?.correctCount ?: 0) + if (isCorrect) 1 else 0
                )
            )

            if (!isCorrect) {
                val previousWrong = wrongQuestionDao.get(question.id)
                wrongQuestionDao.upsert(
                    WrongQuestionEntity(
                        questionId = question.id,
                        wrongCount = (previousWrong?.wrongCount ?: 0) + 1,
                        lastWrongAt = now
                    )
                )
            }
        }
    }

    /** 按科目筛选错题流；subjectFilter 为“全部”时返回全部错题。 */
    fun observeWrongItemsBySubject(subjectFilter: String): Flow<List<WrongQuestionItem>> =
        if (subjectFilter == ALL_FILTER) {
            wrongItems
        } else {
            wrongQuestionDao.observeBySubject(subjectFilter).map { rows -> rows.toWrongItems() }
        }

    /** 错题重练题目读取：只返回当前筛选范围内的错题对应题目。 */
    suspend fun getWrongQuestionsForRetry(subjectFilter: String): List<QuestionEntity> {
        val rows = if (subjectFilter == ALL_FILTER) {
            wrongQuestionDao.getAllWithQuestion()
        } else {
            wrongQuestionDao.getBySubject(subjectFilter)
        }
        return rows.mapNotNull { it.question }
    }

    /** 标记已掌握：从错题本移除该题，不删除答题记录与题目本身。 */
    suspend fun markMastered(questionId: String) {
        wrongQuestionDao.delete(questionId)
    }

    fun savePracticeSession(session: SavedPracticeSession) {
        sessionStore.save(session)
    }

    fun clearPracticeSession() {
        sessionStore.clear()
    }

    fun saveExamSession(session: SavedExamSession) {
        sessionStore.saveExam(session)
    }

    fun clearExamSession() {
        sessionStore.clearExam()
    }

    private fun List<WrongQuestionWithQuestion>.toWrongItems(): List<WrongQuestionItem> =
        mapNotNull { row ->
            row.question?.let { question ->
                WrongQuestionItem(
                    question = question,
                    wrongCount = row.wrong.wrongCount,
                    lastWrongAt = row.wrong.lastWrongAt
                )
            }
        }

    private fun buildHomeStats(
        questions: List<QuestionEntity>,
        progressList: List<StudyProgressEntity>,
        wrongCount: Int
    ): HomeStats {
        val questionsById = questions.associateBy { it.id }
        val validProgress = progressList.mapNotNull { progress ->
            questionsById[progress.questionId]?.let { question -> question to progress }
        }

        val subjectStats = Subject.entries.map { subject ->
            val subjectQuestions = questions.filter { it.subject == subject.label }
            val subjectProgress = validProgress.filter { (question, _) -> question.subject == subject.label }
            SubjectProgress(
                subject = subject.label,
                totalQuestions = subjectQuestions.size,
                attemptedQuestions = subjectProgress.size,
                totalAttempts = subjectProgress.sumOf { (_, progress) -> progress.attemptCount },
                correctAttempts = subjectProgress.sumOf { (_, progress) -> progress.correctCount }
            )
        }

        return HomeStats(
            totalQuestions = questions.size,
            attemptedQuestions = validProgress.size.coerceAtMost(questions.size),
            totalAttempts = validProgress.sumOf { (_, progress) -> progress.attemptCount },
            correctAttempts = validProgress.sumOf { (_, progress) -> progress.correctCount },
            wrongCount = wrongCount,
            subjects = subjectStats
        )
    }

    private companion object {
        const val KEY_BANK_VERSION = "question_bank_version"
        const val KEY_BANK_COUNT = "question_bank_count"
        const val KEY_DAILY_GOAL = "daily_goal"
        const val DAILY_ACTIVITY_WINDOW_MILLIS = 40L * 24 * 60 * 60 * 1000
    }
}
