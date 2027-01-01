package io.github.goodyaoshi.lemonnursecabin.data.repository

import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.local.StudyProgressEntity
import io.github.goodyaoshi.lemonnursecabin.data.local.SubjectWrongCount
import io.github.goodyaoshi.lemonnursecabin.data.local.WrongQuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.HomeStats
import io.github.goodyaoshi.lemonnursecabin.data.model.Subject
import io.github.goodyaoshi.lemonnursecabin.data.model.SubjectProgress
import io.github.goodyaoshi.lemonnursecabin.data.model.WrongQuestionItem
import io.github.goodyaoshi.lemonnursecabin.data.model.toEntity
import io.github.goodyaoshi.lemonnursecabin.data.source.QuestionBankException
import io.github.goodyaoshi.lemonnursecabin.data.source.QuestionBankSource
import io.github.goodyaoshi.lemonnursecabin.data.source.QuestionBankValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * 桌面端数据仓库：与 Android 的 Room 版 CabinRepository 保持完全相同的公开 API，
 * 共享的 ViewModel 与界面无需改动；存储改为「内存状态 + progress.json」。
 * 题库体量（4600 题）远小于内存上限，因此直接整体载入内存并做原子落盘，
 * 既避免引入 SQLite/Room 的跨平台适配，也保证双端统计口径一致。
 */
class CabinRepository(
    private val questionSource: QuestionBankSource,
    private val sessionStore: SessionStore,
    private val dataFile: File
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val persistLock = Any()
    private val seedMutex = Mutex()

    private val _questions = MutableStateFlow<List<QuestionEntity>>(emptyList())
    private val _progress = MutableStateFlow<Map<String, StudyProgressEntity>>(emptyMap())
    private val _wrong = MutableStateFlow<Map<String, WrongQuestionEntity>>(emptyMap())

    init {
        loadPersisted()
    }

    val questions: Flow<List<QuestionEntity>> = _questions

    /** 错题本列表：按最近答错时间倒序排列，题目不存在时自动跳过。 */
    val wrongItems: Flow<List<WrongQuestionItem>> = combine(_wrong, _questions) { wrong, questions ->
        val byId = questions.associateBy { it.id }
        wrong.values
            .mapNotNull { row ->
                byId[row.questionId]?.let { question ->
                    WrongQuestionItem(
                        question = question,
                        wrongCount = row.wrongCount,
                        lastWrongAt = row.lastWrongAt
                    )
                }
            }
            .sortedByDescending { it.lastWrongAt }
    }

    /** 错题科目分布（仅统计题库中仍存在的题目）。 */
    val wrongSubjectCounts: Flow<List<SubjectWrongCount>> = combine(_wrong, _questions) { wrong, questions ->
        val byId = questions.associateBy { it.id }
        val counts = mutableMapOf<String, Int>()
        wrong.values.forEach { row ->
            val question = byId[row.questionId] ?: return@forEach
            counts[question.subject] = (counts[question.subject] ?: 0) + 1
        }
        Subject.entries.mapNotNull { subject ->
            counts[subject.label]?.let { SubjectWrongCount(subject = subject.label, count = it) }
        }
    }

    val homeStats: Flow<HomeStats> = combine(
        _questions,
        _progress,
        _wrong
    ) { questions, progress, wrong ->
        buildHomeStats(questions, progress.values.toList(), wrong.size)
    }

    val savedSession: StateFlow<SavedPracticeSession?> = sessionStore.session

    val savedExamSession: StateFlow<SavedExamSession?> = sessionStore.examSession

    /**
     * 从内置题库加载、校验并建立题目列表。题库固定随应用打包，因此每次启动都重新解析，
     * 同时清理题库中已不存在的题目对应的旧进度与错题。
     */
    suspend fun ensureQuestionBankReady() = seedMutex.withLock {
        val loaded = questionSource.loadQuestions()
        val errors = QuestionBankValidator.validate(loaded)
        if (errors.isNotEmpty()) {
            throw QuestionBankException(
                "题库校验未通过：" + errors.take(4).joinToString("；") +
                    if (errors.size > 4) " 等 ${errors.size} 处问题" else ""
            )
        }

        val entities = loaded.mapIndexed { index, dto -> dto.toEntity(index) }
        val ids = entities.map { it.id }.toSet()
        _questions.value = entities
        _progress.update { current -> current.filterKeys { it in ids } }
        _wrong.update { current -> current.filterKeys { it in ids } }
        persist()
    }

    /** 记录一次作答，并同步更新单题进度；答错时写入错题记录。 */
    suspend fun recordAnswer(
        question: QuestionEntity,
        userAnswer: String,
        isCorrect: Boolean
    ) {
        val now = System.currentTimeMillis()
        _progress.update { current ->
            val previous = current[question.id]
            current + (
                question.id to StudyProgressEntity(
                    questionId = question.id,
                    subject = question.subject,
                    lastPracticedAt = now,
                    attemptCount = (previous?.attemptCount ?: 0) + 1,
                    correctCount = (previous?.correctCount ?: 0) + if (isCorrect) 1 else 0
                )
                )
        }
        if (!isCorrect) {
            _wrong.update { current ->
                val previous = current[question.id]
                current + (
                    question.id to WrongQuestionEntity(
                        questionId = question.id,
                        wrongCount = (previous?.wrongCount ?: 0) + 1,
                        lastWrongAt = now
                    )
                    )
            }
        }
        persist()
    }

    /** 按科目筛选错题流；subjectFilter 为“全部”时返回全部错题。 */
    fun observeWrongItemsBySubject(subjectFilter: String): Flow<List<WrongQuestionItem>> =
        if (subjectFilter == ALL_FILTER) {
            wrongItems
        } else {
            wrongItems.map { items -> items.filter { it.question.subject == subjectFilter } }
        }

    /** 错题重练题目读取：只返回当前筛选范围内的错题对应题目。 */
    suspend fun getWrongQuestionsForRetry(subjectFilter: String): List<QuestionEntity> {
        val byId = _questions.value.associateBy { it.id }
        return _wrong.value.values
            .sortedByDescending { it.lastWrongAt }
            .mapNotNull { byId[it.questionId] }
            .filter { subjectFilter == ALL_FILTER || it.subject == subjectFilter }
    }

    /** 标记已掌握：从错题本移除该题，不删除答题进度与题目本身。 */
    suspend fun markMastered(questionId: String) {
        _wrong.update { current -> current - questionId }
        persist()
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

    private fun loadPersisted() {
        if (!dataFile.exists()) return
        runCatching {
            val state = json.decodeFromString<PersistedState>(dataFile.readText(Charsets.UTF_8))
            _progress.value = state.progress.associateBy { it.questionId }
            _wrong.value = state.wrong.associateBy { it.questionId }
        }
    }

    private fun persist() {
        synchronized(persistLock) {
            val state = PersistedState(
                progress = _progress.value.values.toList(),
                wrong = _wrong.value.values.toList()
            )
            runCatching {
                AtomicFile.write(dataFile, json.encodeToString(state))
            }
        }
    }

    @Serializable
    private data class PersistedState(
        val progress: List<StudyProgressEntity> = emptyList(),
        val wrong: List<WrongQuestionEntity> = emptyList()
    )
}
