package io.github.goodyaoshi.lemonnursecabin

import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.model.HomeStats
import io.github.goodyaoshi.lemonnursecabin.data.model.SubjectProgress
import io.github.goodyaoshi.lemonnursecabin.domain.AnswerGrader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GradingTest {

    private fun question(type: String, answer: String): QuestionEntity = QuestionEntity(
        id = "t-$type",
        subject = "内科护理学",
        chapter = "测试章节",
        knowledgePoint = "测试考点",
        type = type,
        difficulty = "基础",
        cognitiveLevel = "记忆",
        question = "测试题干",
        options = if (type == "single") listOf("A. 甲", "B. 乙", "C. 丙", "D. 丁") else emptyList(),
        answer = answer,
        explanation = "测试解析",
        scoringPoints = emptyList(),
        source = "样例题库",
        needsReview = false,
        orderIndex = 0
    )

    @Test
    fun singleChoice_isGradedIgnoringCaseAndWhitespace() {
        val single = question("single", "B")
        assertTrue(AnswerGrader.gradeObjective(single, "B"))
        assertTrue(AnswerGrader.gradeObjective(single, " b "))
        assertFalse(AnswerGrader.gradeObjective(single, "A"))
        assertFalse(AnswerGrader.gradeObjective(single, ""))
    }

    @Test
    fun judge_isGradedByExactLabel() {
        val judge = question("judge", "正确")
        assertTrue(AnswerGrader.gradeObjective(judge, "正确"))
        assertFalse(AnswerGrader.gradeObjective(judge, "错误"))
        assertFalse(AnswerGrader.gradeObjective(judge, "正确。"))
    }

    @Test
    fun objectiveTypeDetection_coversSingleAndJudgeOnly() {
        assertTrue(AnswerGrader.isObjectiveType("single"))
        assertTrue(AnswerGrader.isObjectiveType("judge"))
        assertFalse(AnswerGrader.isObjectiveType("short"))
        assertFalse(AnswerGrader.isObjectiveType("case"))
        assertFalse(AnswerGrader.isObjectiveType("unknown"))
    }

    @Test
    fun subjectiveTypes_areNeverAutoGraded() {
        val short = question("short", "参考答案")
        val case = question("case", "参考答案")
        assertFalse(AnswerGrader.gradeObjective(short, "参考答案"))
        assertFalse(AnswerGrader.gradeObjective(case, "参考答案"))
    }

    @Test
    fun homeStats_accuracyIsNullBeforeAnyAttemptAndRoundsAfterwards() {
        val empty = HomeStats(totalQuestions = 20)
        assertNull(empty.accuracyPercent)

        val stats = HomeStats(
            totalQuestions = 20,
            attemptedQuestions = 3,
            totalAttempts = 3,
            correctAttempts = 2,
            wrongCount = 1
        )
        assertEquals(67, stats.accuracyPercent)
    }

    @Test
    fun subjectProgress_computesProgressAndAccuracy() {
        val progress = SubjectProgress(
            subject = "内科护理学",
            totalQuestions = 7,
            attemptedQuestions = 2,
            totalAttempts = 3,
            correctAttempts = 2
        )
        assertEquals(29, progress.progressPercent)
        assertEquals(67, progress.accuracyPercent)

        val untouched = SubjectProgress("外科护理学", 7, 0, 0, 0)
        assertEquals(0, untouched.progressPercent)
        assertNull(untouched.accuracyPercent)

        val noQuestions = SubjectProgress("护理学基础", 0, 0, 0, 0)
        assertEquals(0, noQuestions.progressPercent)
    }
}
