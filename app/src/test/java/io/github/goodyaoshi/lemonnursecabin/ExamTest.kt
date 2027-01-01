package io.github.goodyaoshi.lemonnursecabin

import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionDto
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.data.model.Subject
import io.github.goodyaoshi.lemonnursecabin.data.model.toEntity
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedExamSession
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedPracticeSession
import io.github.goodyaoshi.lemonnursecabin.domain.ExamConfig
import io.github.goodyaoshi.lemonnursecabin.domain.ExamItemStatus
import io.github.goodyaoshi.lemonnursecabin.domain.ExamPaper
import io.github.goodyaoshi.lemonnursecabin.domain.ExamQuestion
import io.github.goodyaoshi.lemonnursecabin.domain.applySelfAssessment
import io.github.goodyaoshi.lemonnursecabin.domain.assembleExam
import io.github.goodyaoshi.lemonnursecabin.domain.finalizePendingAsWrong
import io.github.goodyaoshi.lemonnursecabin.domain.gradeExam
import io.github.goodyaoshi.lemonnursecabin.domain.planExamAnswerWrites
import io.github.goodyaoshi.lemonnursecabin.domain.previewExam
import io.github.goodyaoshi.lemonnursecabin.domain.rebuildExamPaper
import io.github.goodyaoshi.lemonnursecabin.domain.remainingSeconds
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class ExamTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun question(
        id: String,
        type: QuestionType,
        subject: String = Subject.INTERNAL.label,
        chapter: String = "第一章",
        answer: String = "B",
        options: List<String> = if (type == QuestionType.SINGLE || type == QuestionType.MULTIPLE) {
            listOf("A. 甲", "B. 乙", "C. 丙", "D. 丁")
        } else {
            emptyList()
        },
        scoringPoints: List<String> = if (type == QuestionType.SHORT || type == QuestionType.CASE) {
            listOf("评分要点一", "评分要点二")
        } else {
            emptyList()
        }
    ): QuestionEntity = QuestionEntity(
        id = id,
        subject = subject,
        chapter = chapter,
        knowledgePoint = "测试考点",
        type = type.code,
        difficulty = "基础",
        cognitiveLevel = "记忆",
        question = "测试题干 $id",
        options = options,
        answer = answer,
        explanation = "测试解析 $id",
        scoringPoints = scoringPoints,
        source = "样例题库",
        needsReview = false,
        orderIndex = 0
    )

    private fun fullBank(): List<QuestionEntity> {
        val subjects = Subject.entries
        val single = (0 until 150).map { index ->
            question(
                id = "single-$index",
                type = QuestionType.SINGLE,
                subject = subjects[index % subjects.size].label,
                chapter = "章节${index % 5}",
                answer = if (index % 2 == 0) "B" else "C"
            )
        }
        val multiple = (0 until 30).map { index ->
            question(
                id = "multiple-$index",
                type = QuestionType.MULTIPLE,
                subject = subjects[index % subjects.size].label,
                chapter = "章节${index % 5}",
                answer = if (index % 2 == 0) "ABD" else "AC"
            )
        }
        val judge = (0 until 90).map { index ->
            question(
                id = "judge-$index",
                type = QuestionType.JUDGE,
                subject = subjects[index % subjects.size].label,
                chapter = "章节${index % 5}",
                answer = if (index % 2 == 0) "正确" else "错误"
            )
        }
        return single + multiple + judge
    }

    private fun loadSampleQuestions(): List<QuestionEntity> {
        val file = listOf(
            File("src/main/assets/questions.json"),
            File("app/src/main/assets/questions.json")
        ).first { it.exists() }
        val dtos = json.decodeFromString<List<QuestionDto>>(file.readText())
        return dtos.mapIndexed { index, dto -> dto.toEntity(index) }
    }

    @Test
    fun assembleExam_fullBank_generatesStandardPaper() {
        val paper = assembleExam(fullBank(), Random(2026))

        assertEquals(270, paper.totalQuestions)
        assertEquals(300, paper.totalScore)
        assertEquals(210, paper.passScore)
        assertFalse(paper.shortened)
        assertTrue(paper.shortage.isEmpty())
        assertEquals(270, paper.questions.map { it.question.id }.toSet().size)

        val counts = paper.questions.groupingBy { it.question.type }.eachCount()
        assertEquals(150, counts["single"])
        assertEquals(30, counts["multiple"])
        assertEquals(90, counts["judge"])

        Subject.entries.forEach { subject ->
            val bySubject = paper.questions.filter { it.question.subject == subject.label }
            assertEquals(50, bySubject.count { it.question.type == QuestionType.SINGLE.code })
            assertEquals(10, bySubject.count { it.question.type == QuestionType.MULTIPLE.code })
            assertEquals(30, bySubject.count { it.question.type == QuestionType.JUDGE.code })
        }
    }

    @Test
    fun assembleExam_sampleBank_generatesFullPaper() {
        val sample = loadSampleQuestions()
        val paper = assembleExam(sample, Random(2026))

        // 当前内置题库：单选 1943、多选 696、判断 1961，三类题量均充足，模考满配。
        assertEquals(270, paper.totalQuestions)
        assertEquals(300, paper.totalScore)
        assertEquals(210, paper.passScore)
        assertFalse(paper.shortened)
        assertTrue(paper.shortage.isEmpty())
        assertEquals(270, paper.questions.map { it.question.id }.toSet().size)
        assertEquals(
            mapOf("single" to 150, "multiple" to 30, "judge" to 90),
            paper.questions.groupingBy { it.question.type }.eachCount()
        )

        val preview = previewExam(sample)
        assertEquals(270, preview.totalQuestions)
        assertEquals(300, preview.totalScore)
        assertEquals(210, preview.passScore)
        assertFalse(preview.shortened)
        assertTrue(preview.canStart)
        assertEquals(paper.shortage, preview.shortage)
    }

    @Test
    fun assembleExam_interleavesKnowledgePoints_beforeRepeatingTheSameOne() {
        val subjects = Subject.entries
        // 200 道单选题：100 道集中在同一考点，另 100 道分属 100 个独立考点。
        // 只抽 150 道时应优先覆盖独立考点，而不是反复抽同一考点。
        val singles = (0 until 200).map { index ->
            question(
                id = "kp-single-$index",
                type = QuestionType.SINGLE,
                subject = subjects[index % subjects.size].label,
                chapter = "章节${index % 4}",
                answer = "B"
            ).copy(knowledgePoint = if (index < 100) "密集考点" else "独立考点-$index")
        }
        val multiples = (0 until 30).map { index ->
            question(id = "kp-multiple-$index", type = QuestionType.MULTIPLE,
                subject = subjects[index % subjects.size].label, answer = "AB")
        }
        val judges = (0 until 90).map { index ->
            question(id = "kp-judge-$index", type = QuestionType.JUDGE,
                subject = subjects[index % subjects.size].label, answer = "正确")
        }
        val paper = assembleExam(singles + multiples + judges, Random(7))
        val distinctPoints = paper.questions
            .filter { it.question.type == QuestionType.SINGLE.code }
            .map { it.question.knowledgePoint }
            .toSet().size
        assertTrue("单选应覆盖尽可能多的独立考点，实际 $distinctPoints", distinctPoints >= 90)
    }

    @Test
    fun assembleExam_smallBank_degradesAndReportsShortage() {
        val subjects = Subject.entries
        val singles = (0 until 10).map { index ->
            question(
                id = "small-single-$index",
                type = QuestionType.SINGLE,
                subject = subjects[index % subjects.size].label,
                chapter = "章节${index % 3}",
                answer = if (index % 2 == 0) "B" else "C"
            )
        }
        val multiples = (0 until 2).map { index ->
            question(
                id = "small-multiple-$index",
                type = QuestionType.MULTIPLE,
                subject = subjects[index % subjects.size].label,
                chapter = "章节$index",
                answer = "AB"
            )
        }
        val judges = (0 until 5).map { index ->
            question(
                id = "small-judge-$index",
                type = QuestionType.JUDGE,
                subject = subjects[index % subjects.size].label,
                chapter = "章节$index",
                answer = "正确"
            )
        }
        val smallBank = singles + multiples + judges

        val preview = previewExam(smallBank)
        assertEquals(17, preview.totalQuestions)
        assertEquals(19, preview.totalScore)
        assertEquals(14, preview.passScore)
        assertTrue(preview.shortened)
        assertTrue(preview.canStart)
        assertEquals(
            mapOf(
                QuestionType.SINGLE to 140,
                QuestionType.MULTIPLE to 28,
                QuestionType.JUDGE to 85
            ),
            preview.shortage
        )

        val paper = assembleExam(smallBank, Random(2026))
        assertEquals(17, paper.totalQuestions)
        assertEquals(19, paper.totalScore)
        assertEquals(14, paper.passScore)
        assertTrue(paper.shortened)
        assertEquals(preview.shortage, paper.shortage)
        assertEquals(17, paper.questions.map { it.question.id }.toSet().size)
        assertEquals(
            mapOf("single" to 10, "multiple" to 2, "judge" to 5),
            paper.questions.groupingBy { it.question.type }.eachCount()
        )
    }

    @Test
    fun assembleExam_fixedSeed_isReproducible() {
        val bank = fullBank()
        val first = assembleExam(bank, Random(2026))
        val second = assembleExam(bank, Random(2026))

        assertEquals(
            first.questions.map { it.question.id },
            second.questions.map { it.question.id }
        )
        assertEquals(first.sections, second.sections)
    }

    private fun paperOf(vararg examQuestions: ExamQuestion): ExamPaper =
        ExamPaper(questions = examQuestions.toList(), sections = emptyList())

    @Test
    fun gradeExam_gradesAllObjectiveTypes() {
        val single1 = question("s1", QuestionType.SINGLE, answer = "B")
        val single2 = question("s2", QuestionType.SINGLE, answer = "B")
        val multiple = question("m1", QuestionType.MULTIPLE, answer = "ABD")
        val judge = question("j1", QuestionType.JUDGE, answer = "正确")
        val paper = paperOf(
            ExamQuestion(single1, 1),
            ExamQuestion(single2, 1),
            ExamQuestion(multiple, 2),
            ExamQuestion(judge, 1)
        )

        val result = gradeExam(
            paper = paper,
            answers = mapOf(
                "s1" to "B",
                "s2" to "A",
                "m1" to "d, b a",
                "j1" to "正确"
            ),
            startedAtMillis = 1_000L,
            submittedAtMillis = 61_000L,
            autoSubmitted = false
        )

        assertEquals(5, result.totalScore)
        assertEquals(4, result.passScore)
        assertEquals(4, result.earnedScore)
        assertTrue(result.passed)
        assertEquals(60_000L, result.durationMillis)
        assertFalse(result.autoSubmitted)
        assertEquals(3, result.correctCount)
        assertEquals(1, result.wrongCount)
        assertEquals(0, result.unansweredCount)
        assertEquals(0, result.pendingCount)
        assertEquals(4, result.answeredCount)
        assertEquals(1, result.wrongItems.size)
        assertTrue(result.pendingItems.isEmpty())

        val multipleSection = result.sectionResults.first { it.type == QuestionType.MULTIPLE }
        assertEquals(1, multipleSection.totalCount)
        assertEquals(1, multipleSection.correctCount)
        assertEquals(2, multipleSection.totalPoints)
        assertEquals(2, multipleSection.earnedPoints)

        assertTrue(result.items.none { it.status == ExamItemStatus.PENDING_SELF })
    }

    @Test
    fun examResult_passBoundary_isCorrectForStandardAndDegradedPapers() {
        val q1 = question("p1", QuestionType.SINGLE, answer = "B")
        val q2 = question("p2", QuestionType.SHORT, answer = "参考答案")

        val standardPassPaper = paperOf(ExamQuestion(q1, 210), ExamQuestion(q2, 90))
        assertEquals(300, standardPassPaper.totalScore)
        assertEquals(210, standardPassPaper.passScore)
        val standardPass = gradeExam(
            standardPassPaper,
            mapOf("p1" to "B"),
            0L,
            1000L,
            false
        )
        assertEquals(210, standardPass.earnedScore)
        assertTrue(standardPass.passed)

        val standardFailPaper = paperOf(ExamQuestion(q1, 209), ExamQuestion(q2, 91))
        assertEquals(300, standardFailPaper.totalScore)
        assertEquals(210, standardFailPaper.passScore)
        val standardFail = gradeExam(
            standardFailPaper,
            mapOf("p1" to "B"),
            0L,
            1000L,
            false
        )
        assertEquals(209, standardFail.earnedScore)
        assertFalse(standardFail.passed)

        val degradedPassPaper = paperOf(ExamQuestion(q1, 63), ExamQuestion(q2, 27))
        assertEquals(90, degradedPassPaper.totalScore)
        assertEquals(63, degradedPassPaper.passScore)
        val degradedPass = gradeExam(
            degradedPassPaper,
            mapOf("p1" to "B"),
            0L,
            1000L,
            false
        )
        assertEquals(63, degradedPass.earnedScore)
        assertTrue(degradedPass.passed)

        val degradedFailPaper = paperOf(ExamQuestion(q1, 62), ExamQuestion(q2, 28))
        assertEquals(90, degradedFailPaper.totalScore)
        assertEquals(63, degradedFailPaper.passScore)
        val degradedFail = gradeExam(
            degradedFailPaper,
            mapOf("p1" to "B"),
            0L,
            1000L,
            false
        )
        assertEquals(62, degradedFail.earnedScore)
        assertFalse(degradedFail.passed)
    }

    @Test
    fun selfAssessment_updatesScoreAndIsIdempotent() {
        val single = question("s1", QuestionType.SINGLE, answer = "B")
        val short = question("sh1", QuestionType.SHORT, answer = "参考答案")
        val case = question("ca1", QuestionType.CASE, answer = "案例答案")
        val paper = paperOf(
            ExamQuestion(single, 2),
            ExamQuestion(short, 10),
            ExamQuestion(case, 20)
        )
        val graded = gradeExam(
            paper = paper,
            answers = mapOf(
                "s1" to "B",
                "sh1" to "简答作答",
                "ca1" to "案例作答"
            ),
            startedAtMillis = 0L,
            submittedAtMillis = 1000L,
            autoSubmitted = false
        )
        assertEquals(32, graded.totalScore)
        assertEquals(23, graded.passScore)
        assertEquals(2, graded.earnedScore)
        assertEquals(2, graded.pendingCount)
        assertFalse(graded.passed)

        val afterShort = applySelfAssessment(graded, "sh1", true)
        assertEquals(12, afterShort.earnedScore)
        assertEquals(1, afterShort.pendingCount)
        assertEquals(2, afterShort.correctCount)
        assertFalse(afterShort.passed)

        val repeated = applySelfAssessment(afterShort, "sh1", true)
        assertEquals(afterShort, repeated)
        assertEquals(12, repeated.earnedScore)
        assertEquals(1, repeated.pendingCount)

        val repeatedWrong = applySelfAssessment(afterShort, "sh1", false)
        assertEquals(afterShort, repeatedWrong)

        val afterCaseWrong = applySelfAssessment(afterShort, "ca1", false)
        assertEquals(12, afterCaseWrong.earnedScore)
        assertEquals(0, afterCaseWrong.pendingCount)
        assertEquals(1, afterCaseWrong.wrongCount)
        assertFalse(afterCaseWrong.passed)

        val afterCaseCorrect = applySelfAssessment(afterShort, "ca1", true)
        assertEquals(32, afterCaseCorrect.earnedScore)
        assertEquals(0, afterCaseCorrect.pendingCount)
        assertTrue(afterCaseCorrect.passed)
    }

    @Test
    fun remainingSeconds_handlesBeforeAtAndAfterDeadline() {
        assertEquals(6L, remainingSeconds(deadlineMillis = 10_000L, nowMillis = 4_000L))
        assertEquals(0L, remainingSeconds(deadlineMillis = 10_000L, nowMillis = 10_000L))
        assertEquals(0L, remainingSeconds(deadlineMillis = 10_000L, nowMillis = 15_000L))
    }

    @Test
    fun timeoutSubmission_setsAutoSubmittedFlag() {
        val single = question("s1", QuestionType.SINGLE, answer = "B")
        val paper = paperOf(ExamQuestion(single, 2))
        val remaining = remainingSeconds(deadlineMillis = 1_000L, nowMillis = 2_000L)
        assertEquals(0L, remaining)

        val result = gradeExam(
            paper = paper,
            answers = emptyMap(),
            startedAtMillis = 0L,
            submittedAtMillis = 10_000L,
            autoSubmitted = true
        )
        assertTrue(result.autoSubmitted)
        assertEquals(1, result.unansweredCount)
        assertEquals(0, result.earnedScore)
    }

    @Test
    fun planExamAnswerWrites_recordsEachQuestionAtMostOnce() {
        val single = question("s1", QuestionType.SINGLE, answer = "B")
        val wrongSingle = question("s2", QuestionType.SINGLE, answer = "B")
        val short = question("sh1", QuestionType.SHORT, answer = "参考答案")
        val case = question("ca1", QuestionType.CASE, answer = "案例答案")
        val paper = paperOf(
            ExamQuestion(single, 2),
            ExamQuestion(wrongSingle, 2),
            ExamQuestion(short, 10),
            ExamQuestion(case, 20)
        )
        val graded = gradeExam(
            paper = paper,
            answers = mapOf("s1" to "B", "s2" to "A", "sh1" to "简答作答"),
            startedAtMillis = 0L,
            submittedAtMillis = 1000L,
            autoSubmitted = false
        )

        val firstPlan = planExamAnswerWrites(graded.items, emptySet())
        assertEquals(3, firstPlan.size)
        assertEquals(
            setOf("s1", "s2", "ca1"),
            firstPlan.map { it.question.id }.toSet()
        )
        assertTrue(firstPlan.first { it.question.id == "s1" }.isCorrect)
        assertFalse(firstPlan.first { it.question.id == "s2" }.isCorrect)
        assertFalse(firstPlan.first { it.question.id == "ca1" }.isCorrect)
        assertTrue(firstPlan.none { it.question.id == "sh1" })

        val recordedIds = firstPlan.map { it.question.id }.toMutableSet()
        assertTrue(planExamAnswerWrites(graded.items, recordedIds).isEmpty())

        val assessedCorrect = applySelfAssessment(graded, "sh1", true)
        val shortItem = assessedCorrect.items.first { it.question.id == "sh1" }
        val shortPlan = planExamAnswerWrites(listOf(shortItem), recordedIds)
        assertEquals(1, shortPlan.size)
        assertTrue(shortPlan.first().isCorrect)
        recordedIds.add("sh1")
        assertTrue(planExamAnswerWrites(listOf(shortItem), recordedIds).isEmpty())

        val repeatedAssessment = applySelfAssessment(assessedCorrect, "sh1", true)
        assertEquals(assessedCorrect, repeatedAssessment)
        val repeatedItem = repeatedAssessment.items.first { it.question.id == "sh1" }
        assertTrue(planExamAnswerWrites(listOf(repeatedItem), recordedIds).isEmpty())
    }

    @Test
    fun finalizePendingAsWrong_marksPendingWrongAndRecordsOnce() {
        val short = question("sh1", QuestionType.SHORT, answer = "参考答案")
        val case = question("ca1", QuestionType.CASE, answer = "案例答案")
        val paper = paperOf(ExamQuestion(short, 10), ExamQuestion(case, 20))
        val graded = gradeExam(
            paper = paper,
            answers = mapOf("sh1" to "简答作答", "ca1" to "案例作答"),
            startedAtMillis = 0L,
            submittedAtMillis = 1000L,
            autoSubmitted = false
        )
        assertEquals(2, graded.pendingCount)

        val finalized = finalizePendingAsWrong(graded)
        assertEquals(0, finalized.pendingCount)
        assertEquals(2, finalized.wrongCount)
        assertEquals(0, finalized.earnedScore)
        assertTrue(finalized.items.all { it.status == ExamItemStatus.WRONG })

        val plan = planExamAnswerWrites(finalized.items, emptySet())
        assertEquals(2, plan.size)
        assertTrue(plan.all { !it.isCorrect })
        val recorded = plan.map { it.question.id }.toSet()
        assertTrue(planExamAnswerWrites(finalized.items, recorded).isEmpty())
    }

    @Test
    fun emptyBankPreview_cannotStartAndEmptyPaperHasNoAccuracy() {
        val preview = previewExam(emptyList())
        assertEquals(0, preview.totalQuestions)
        assertEquals(0, preview.totalScore)
        assertEquals(0, preview.passScore)
        assertFalse(preview.canStart)
        assertEquals(3, preview.sections.size)
        assertTrue(preview.sections.all { it.actualCount == 0 && it.actualPoints == 0 })

        val paper = assembleExam(emptyList(), Random(2026))
        assertEquals(0, paper.totalQuestions)
        assertEquals(0, paper.totalScore)
        assertEquals(0, paper.passScore)
        assertTrue(paper.questions.isEmpty())
        assertTrue(paper.shortened)
        assertEquals(3, paper.sections.size)
        assertTrue(paper.sections.all { it.actualCount == 0 && it.actualPoints == 0 })

        val result = gradeExam(
            paper = paper,
            answers = emptyMap(),
            startedAtMillis = 0L,
            submittedAtMillis = 1000L,
            autoSubmitted = false
        )
        assertEquals(0, result.earnedScore)
        assertEquals(0, result.totalScore)
        assertNull(result.accuracyPercent)
        assertEquals(0, result.gradedCount)
        assertFalse(result.passed)
        assertTrue(result.items.isEmpty())
        assertTrue(result.wrongItems.isEmpty())
        assertTrue(result.pendingItems.isEmpty())
        assertEquals(3, result.sectionResults.size)
        assertTrue(
            result.sectionResults.all {
                it.totalCount == 0 && it.totalPoints == 0 && it.earnedPoints == 0
            }
        )
    }

    @Test
    fun practiceSessionSerialization_staysIntactAcrossExamFlow() {
        // 纯 JVM 测试无法构造 Android SharedPreferences 版 SessionStore；
        // 这里验证考试域逻辑不会改变普通练习断点的序列化协议，
        // 实际 abandonExam() 不引用 SessionStore，由代码检查与 PracticeModeSessionTest 覆盖。
        val session = SavedPracticeSession(
            questionIds = listOf("q1", "q2", "q3"),
            currentIndex = 1,
            subjectFilter = Subject.INTERNAL.label,
            typeFilter = ALL_FILTER,
            mode = PracticeMode.WRONG_RETRY
        )
        val encoded = json.encodeToString(session)

        val paper = assembleExam(emptyList(), Random(1))
        gradeExam(paper, emptyMap(), 0L, 1000L, autoSubmitted = true)

        val restored = json.decodeFromString<SavedPracticeSession>(encoded)
        assertEquals(session, restored)
        assertEquals(PracticeMode.WRONG_RETRY, restored.mode)
        assertEquals(1, restored.currentIndex)
    }

    @Test
    fun savedExamSession_roundTripsWithAnswersAndRemainingTime() {
        val saved = SavedExamSession(
            questionIds = listOf("q1", "q2", "q3"),
            points = listOf(1, 2, 1),
            answers = mapOf("q1" to "B", "q2" to "AC"),
            currentIndex = 2,
            remainingSeconds = 5_280L,
            startedAtMillis = 1_700_000_000_000L
        )
        val restored = json.decodeFromString<SavedExamSession>(json.encodeToString(saved))

        assertEquals(saved, restored)
        assertEquals(3, restored.totalCount)
        assertEquals(2, restored.answeredCount)
        assertEquals(5_280L, restored.remainingSeconds)
        assertEquals("AC", restored.answers["q2"])
    }

    @Test
    fun rebuildExamPaper_restoresOrderPointsAndRejectsMissingQuestion() {
        val q1 = question("q1", QuestionType.SINGLE, answer = "B")
        val q2 = question("q2", QuestionType.MULTIPLE, answer = "AB")
        val bank = listOf(q1, q2)

        val paper = rebuildExamPaper(
            questions = bank,
            questionIds = listOf("q2", "q1"),
            points = listOf(2, 1)
        )
        assertNotNull(paper)
        assertEquals(listOf("q2", "q1"), paper!!.questions.map { it.question.id })
        assertEquals(listOf(2, 1), paper.questions.map { it.points })
        assertEquals(3, paper.totalScore)
        assertEquals(3, paper.passScore)

        // 题库升级后题号缺失：断点失效，交由调用方清理。
        assertNull(rebuildExamPaper(bank, listOf("q1", "missing"), listOf(1, 1)))
        assertNull(rebuildExamPaper(bank, emptyList(), emptyList()))
    }

    @Test
    fun examConfig_matchesConfirmedStandard() {
        assertEquals(270, ExamConfig.totalQuestions)
        assertEquals(300, ExamConfig.totalScore)
        assertEquals(210, ExamConfig.PASS_SCORE)
        assertEquals(150, ExamConfig.DURATION_MINUTES)
        assertEquals(3, ExamConfig.sections.size)
        assertNotNull(ExamConfig.sections.firstOrNull { it.type == QuestionType.SINGLE })
        assertNotNull(ExamConfig.sections.firstOrNull { it.type == QuestionType.MULTIPLE })
        assertNotNull(ExamConfig.sections.firstOrNull { it.type == QuestionType.JUDGE })
        assertTrue(ExamConfig.sections.none { it.type == QuestionType.SHORT || it.type == QuestionType.CASE })
    }
}
