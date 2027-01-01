package io.github.goodyaoshi.lemonnursecabin.domain

import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.data.model.Subject
import kotlin.math.roundToInt
import kotlin.random.Random

data class ExamSection(
    val type: QuestionType,
    val questionCount: Int,
    val pointsEach: Int
)

/** 标准模拟考试蓝图：每科单选 50×1、多选 10×2、判断 30×1，三科合计 270 题 300 分，时长 150 分钟，合格线 210。 */
object ExamConfig {
    const val DURATION_MINUTES = 150
    const val PASS_SCORE = 210
    const val PASS_PERCENT = 70

    val sections: List<ExamSection> = listOf(
        ExamSection(QuestionType.SINGLE, questionCount = 150, pointsEach = 1),
        ExamSection(QuestionType.MULTIPLE, questionCount = 30, pointsEach = 2),
        ExamSection(QuestionType.JUDGE, questionCount = 90, pointsEach = 1)
    )

    val totalQuestions: Int get() = sections.sumOf { it.questionCount }
    val totalScore: Int get() = sections.sumOf { it.questionCount * it.pointsEach }
}

data class ExamSectionPlan(
    val type: QuestionType,
    val requestedCount: Int,
    val actualCount: Int,
    val pointsEach: Int
) {
    val requestedPoints: Int get() = requestedCount * pointsEach
    val actualPoints: Int get() = actualCount * pointsEach
    val missingCount: Int get() = (requestedCount - actualCount).coerceAtLeast(0)
}

data class ExamQuestion(
    val question: QuestionEntity,
    val points: Int
) {
    val type: QuestionType? get() = QuestionType.fromCode(question.type)
}

/** 实际试卷；题量不足时 totalScore/passScore 按实际抽题结果动态计算。 */
data class ExamPaper(
    val questions: List<ExamQuestion>,
    val sections: List<ExamSectionPlan>
) {
    val totalQuestions: Int get() = questions.size
    val totalScore: Int get() = questions.sumOf { it.points }
    val passScore: Int get() = passScoreFor(totalScore)
    val shortened: Boolean get() = sections.any { it.actualCount < it.requestedCount }
    val shortage: Map<QuestionType, Int>
        get() = sections
            .filter { it.actualCount < it.requestedCount }
            .associate { it.type to (it.requestedCount - it.actualCount) }
}

data class ExamPreview(
    val sections: List<ExamSectionPlan> = emptyList(),
    val totalQuestions: Int = 0,
    val totalScore: Int = 0,
    val passScore: Int = passScoreFor(0),
    val shortened: Boolean = false,
    val shortage: Map<QuestionType, Int> = emptyMap(),
    val canStart: Boolean = false
)

enum class ExamItemStatus {
    UNANSWERED,
    ANSWERED,
    CORRECT,
    WRONG,
    PENDING_SELF
}

data class ExamItemResult(
    val examQuestion: ExamQuestion,
    val userAnswer: String,
    val status: ExamItemStatus,
    val earnedPoints: Int
) {
    val question: QuestionEntity get() = examQuestion.question
    val points: Int get() = examQuestion.points
    val isObjective: Boolean get() = AnswerGrader.isObjectiveType(examQuestion.question.type)
    val isUnanswered: Boolean get() = status == ExamItemStatus.UNANSWERED
}

data class ExamSectionResult(
    val type: QuestionType,
    val totalCount: Int,
    val answeredCount: Int,
    val correctCount: Int,
    val totalPoints: Int,
    val earnedPoints: Int
)

data class ExamResult(
    val items: List<ExamItemResult>,
    val startedAtMillis: Long,
    val submittedAtMillis: Long,
    val durationMillis: Long,
    val autoSubmitted: Boolean,
    val totalScore: Int,
    val passScore: Int
) {
    val earnedScore: Int get() = items.sumOf { it.earnedPoints }
    val passed: Boolean get() = totalScore > 0 && earnedScore >= passScore
    val answeredCount: Int get() = items.count { it.userAnswer.isNotBlank() }
    val correctCount: Int get() = items.count { it.status == ExamItemStatus.CORRECT }
    val wrongCount: Int get() = items.count { it.status == ExamItemStatus.WRONG }
    val unansweredCount: Int get() = items.count { it.status == ExamItemStatus.UNANSWERED }
    val pendingCount: Int get() = items.count { it.status == ExamItemStatus.PENDING_SELF }
    val gradedCount: Int
        get() = items.count {
            it.status == ExamItemStatus.CORRECT ||
                it.status == ExamItemStatus.WRONG ||
                it.status == ExamItemStatus.UNANSWERED
        }
    val accuracyPercent: Int?
        get() = if (gradedCount == 0) null else ((correctCount * 100.0) / gradedCount).roundToInt()
    val wrongItems: List<ExamItemResult>
        get() = items.filter {
            it.status == ExamItemStatus.WRONG || it.status == ExamItemStatus.UNANSWERED
        }
    val pendingItems: List<ExamItemResult>
        get() = items.filter { it.status == ExamItemStatus.PENDING_SELF }

    val sectionResults: List<ExamSectionResult>
        get() = ExamConfig.sections.map { section ->
            val sectionItems = items.filter {
                QuestionType.fromCode(it.question.type) == section.type
            }
            ExamSectionResult(
                type = section.type,
                totalCount = sectionItems.size,
                answeredCount = sectionItems.count { it.userAnswer.isNotBlank() },
                correctCount = sectionItems.count { it.status == ExamItemStatus.CORRECT },
                totalPoints = sectionItems.sumOf { it.points },
                earnedPoints = sectionItems.sumOf { it.earnedPoints }
            )
        }
}

data class ExamAnswerWrite(
    val question: QuestionEntity,
    val userAnswer: String,
    val isCorrect: Boolean
)

/** 合格线按实际满分 70% 向上取整；300 分对应 210，90 分对应 63。 */
fun passScoreFor(totalScore: Int): Int {
    if (totalScore <= 0) return 0
    return (totalScore * ExamConfig.PASS_PERCENT + 99) / 100
}

/** 倒计时基于截止时间计算，不依赖 delay 累加；到达或超过截止时间返回 0。 */
fun remainingSeconds(deadlineMillis: Long, nowMillis: Long): Long =
    ((deadlineMillis - nowMillis) / 1000L).coerceAtLeast(0L)

/** 考试题库预览：不随机抽题，只按标准蓝图统计当前可组题量和缺口。 */
fun previewExam(questions: List<QuestionEntity>): ExamPreview {
    val distinctQuestions = questions.distinctBy { it.id }
    val plans = ExamConfig.sections.map { section ->
        val available = distinctQuestions.count { it.type == section.type.code }
        ExamSectionPlan(
            type = section.type,
            requestedCount = section.questionCount,
            actualCount = minOf(section.questionCount, available),
            pointsEach = section.pointsEach
        )
    }
    val totalQuestions = plans.sumOf { it.actualCount }
    val totalScore = plans.sumOf { it.actualPoints }
    val shortage = plans
        .filter { it.actualCount < it.requestedCount }
        .associate { it.type to (it.requestedCount - it.actualCount) }
    return ExamPreview(
        sections = plans,
        totalQuestions = totalQuestions,
        totalScore = totalScore,
        passScore = passScoreFor(totalScore),
        shortened = shortage.isNotEmpty(),
        shortage = shortage,
        canStart = totalQuestions > 0
    )
}

/**
 * 标准组卷：按 单选→多选→判断 顺序，每题型内部按科目轮转（三科均分，对应每科 50 / 10 / 30 题）、
 * 章节轮转优先抽题，题目不足时按可用题量降级；同一题不重复。
 */
fun assembleExam(
    questions: List<QuestionEntity>,
    random: Random = Random.Default
): ExamPaper {
    val usedIds = mutableSetOf<String>()
    val sectionPairs = ExamConfig.sections.map { section ->
        val candidates = questions
            .filter { it.type == section.type.code && it.id !in usedIds }
            .distinctBy { it.id }
        val selected = selectBalancedQuestions(candidates, section.questionCount, random)
        selected.forEach { usedIds.add(it.id) }
        val plan = ExamSectionPlan(
            type = section.type,
            requestedCount = section.questionCount,
            actualCount = selected.size,
            pointsEach = section.pointsEach
        )
        plan to selected
    }

    val examQuestions = sectionPairs.flatMap { (plan, selected) ->
        selected.map { question -> ExamQuestion(question = question, points = plan.pointsEach) }
    }
    return ExamPaper(
        questions = examQuestions,
        sections = sectionPairs.map { it.first }
    )
}

private fun selectBalancedQuestions(
    candidates: List<QuestionEntity>,
    limit: Int,
    random: Random
): List<QuestionEntity> {
    if (limit <= 0 || candidates.isEmpty()) return emptyList()
    val selectedLimit = minOf(limit, candidates.size)

    val bySubject = candidates.groupBy { it.subject }
    val knownSubjects = Subject.entries.map { it.label }
    val subjectKeys = knownSubjects.filter { it in bySubject } +
        bySubject.keys.filter { it !in knownSubjects }.sorted()

    // 每个科目内部做两级轮转：章节内先按知识点轮转，再按章节轮转。
    // 同一知识点的题不会连续被抽中，一套卷能覆盖尽可能多的独立考点。
    val subjectQueues = subjectKeys.associateWith { subject ->
        val byChapter = bySubject.getValue(subject).groupBy { it.chapter }
        val chapterQueues = byChapter.values.map { chapterQuestions ->
            val knowledgeQueues = chapterQuestions
                .groupBy { it.knowledgePoint }
                .values
                .map { it.shuffled(random).toMutableList() }
            interleaveQueues(knowledgeQueues)
        }
        interleaveQueues(chapterQueues)
    }

    // 科目之间轮转，保证三个科目尽量均衡。
    val selected = mutableListOf<QuestionEntity>()
    while (selected.size < selectedLimit && subjectQueues.values.any { it.isNotEmpty() }) {
        for (subject in subjectKeys) {
            if (selected.size >= selectedLimit) break
            val queue = subjectQueues.getValue(subject)
            if (queue.isNotEmpty()) selected.add(queue.removeAt(0))
        }
    }
    return selected
}

/**
 * 多队列交错：小题量组先抽，随后各队列轮流取一题，直到全部取完。
 * 用于保证抽题时优先覆盖不同的章节与知识点，而非集中在一个组内。
 */
private fun interleaveQueues(queues: List<MutableList<QuestionEntity>>): MutableList<QuestionEntity> {
    val ordered = queues.sortedBy { it.size }
    val result = mutableListOf<QuestionEntity>()
    while (ordered.any { it.isNotEmpty() }) {
        ordered.forEach { queue ->
            if (queue.isNotEmpty()) result.add(queue.removeAt(0))
        }
    }
    return result
}

/**
 * 用保存的题号与分值重建试卷（用于恢复暂停的模拟考试）。
 * 任一题号在题库中已不存在时返回 null，表示断点失效，由调用方清理。
 */
fun rebuildExamPaper(
    questions: List<QuestionEntity>,
    questionIds: List<String>,
    points: List<Int>
): ExamPaper? {
    if (questionIds.isEmpty()) return null
    val byId = questions.associateBy { it.id }
    val examQuestions = questionIds.mapIndexed { index, id ->
        val question = byId[id] ?: return null
        ExamQuestion(
            question = question,
            points = points.getOrElse(index) { 1 }.coerceAtLeast(1)
        )
    }
    return ExamPaper(questions = examQuestions, sections = emptyList())
}

/** 交卷判分：客观题自动判分，主观题有答案待自评，未作答记为 UNANSWERED。 */
fun gradeExam(
    paper: ExamPaper,
    answers: Map<String, String>,
    startedAtMillis: Long,
    submittedAtMillis: Long,
    autoSubmitted: Boolean
): ExamResult {
    val items = paper.questions.map { examQuestion ->
        val question = examQuestion.question
        val userAnswer = answers[question.id].orEmpty().trim()
        when (QuestionType.fromCode(question.type)) {
            QuestionType.SINGLE, QuestionType.MULTIPLE, QuestionType.JUDGE -> {
                if (userAnswer.isBlank()) {
                    ExamItemResult(
                        examQuestion = examQuestion,
                        userAnswer = "",
                        status = ExamItemStatus.UNANSWERED,
                        earnedPoints = 0
                    )
                } else {
                    val correct = AnswerGrader.gradeObjective(question, userAnswer)
                    ExamItemResult(
                        examQuestion = examQuestion,
                        userAnswer = userAnswer,
                        status = if (correct) ExamItemStatus.CORRECT else ExamItemStatus.WRONG,
                        earnedPoints = if (correct) examQuestion.points else 0
                    )
                }
            }

            QuestionType.SHORT, QuestionType.CASE, null -> {
                if (userAnswer.isBlank()) {
                    ExamItemResult(
                        examQuestion = examQuestion,
                        userAnswer = "",
                        status = ExamItemStatus.UNANSWERED,
                        earnedPoints = 0
                    )
                } else {
                    ExamItemResult(
                        examQuestion = examQuestion,
                        userAnswer = userAnswer,
                        status = ExamItemStatus.PENDING_SELF,
                        earnedPoints = 0
                    )
                }
            }
        }
    }
    return ExamResult(
        items = items,
        startedAtMillis = startedAtMillis,
        submittedAtMillis = submittedAtMillis,
        durationMillis = (submittedAtMillis - startedAtMillis).coerceAtLeast(0L),
        autoSubmitted = autoSubmitted,
        totalScore = paper.totalScore,
        passScore = paper.passScore
    )
}

/** 主观题自评：只对 PENDING_SELF 生效，答对得满分、答错得 0 分，重复调用幂等。 */
fun applySelfAssessment(
    result: ExamResult,
    questionId: String,
    correct: Boolean
): ExamResult {
    var changed = false
    val updatedItems = result.items.map { item ->
        if (item.question.id != questionId || item.status != ExamItemStatus.PENDING_SELF) {
            item
        } else {
            changed = true
            item.copy(
                status = if (correct) ExamItemStatus.CORRECT else ExamItemStatus.WRONG,
                earnedPoints = if (correct) item.points else 0
            )
        }
    }
    return if (changed) result.copy(items = updatedItems) else result
}

/** 离开成绩页时将仍未自评的主观题统一按答错处理。 */
fun finalizePendingAsWrong(result: ExamResult): ExamResult {
    var changed = false
    val updatedItems = result.items.map { item ->
        if (item.status != ExamItemStatus.PENDING_SELF) {
            item
        } else {
            changed = true
            item.copy(status = ExamItemStatus.WRONG, earnedPoints = 0)
        }
    }
    return if (changed) result.copy(items = updatedItems) else result
}

/**
 * 生成待写入现有作答/错题表的计划：跳过待自评与本次考试已写入过的题目，
 * 确保同一场考试同一道题只写一次。
 */
fun planExamAnswerWrites(
    items: List<ExamItemResult>,
    alreadyRecordedQuestionIds: Set<String>
): List<ExamAnswerWrite> = items
    .filter { item ->
        item.status != ExamItemStatus.PENDING_SELF &&
            item.question.id !in alreadyRecordedQuestionIds
    }
    .map { item ->
        ExamAnswerWrite(
            question = item.question,
            userAnswer = item.userAnswer,
            isCorrect = item.status == ExamItemStatus.CORRECT
        )
    }
