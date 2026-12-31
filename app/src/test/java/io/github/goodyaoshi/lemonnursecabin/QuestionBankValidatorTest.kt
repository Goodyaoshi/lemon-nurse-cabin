package io.github.goodyaoshi.lemonnursecabin

import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionDto
import io.github.goodyaoshi.lemonnursecabin.data.source.QuestionBankValidator
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionBankValidatorTest {

    private fun validSingle(id: String = "T-001") = QuestionDto(
        id = id,
        subject = "内科护理学",
        chapter = "测试章节",
        knowledgePoint = "测试知识点",
        type = "single",
        difficulty = "基础",
        cognitiveLevel = "记忆",
        question = "测试题干",
        options = listOf("A. 选项一", "B. 选项二", "C. 选项三", "D. 选项四"),
        answer = "B",
        explanation = "测试解析",
        scoringPoints = emptyList(),
        source = "单元测试",
        needsReview = false
    )

    @Test
    fun validQuestion_passes() {
        assertTrue(QuestionBankValidator.validate(listOf(validSingle())).isEmpty())
    }

    @Test
    fun emptyBank_isRejected() {
        val errors = QuestionBankValidator.validate(emptyList())
        assertTrue(errors.isNotEmpty())
    }

    @Test
    fun duplicateIds_areReported() {
        val errors = QuestionBankValidator.validate(listOf(validSingle("DUP"), validSingle("DUP")))
        assertTrue(errors.any { it.contains("id 重复") })
    }

    @Test
    fun invalidSingle_reportsOptionAndAnswerProblems() {
        val broken = validSingle("S-BAD").copy(
            options = listOf("A. 一", "B. 二", "C. 三"),
            answer = "E"
        )
        val errors = QuestionBankValidator.validate(listOf(broken))
        assertTrue(errors.any { it.contains("4 个选项") })
        assertTrue(errors.any { it.contains("answer 必须为") })
    }

    @Test
    fun invalidJudgeAndSubjective_areReported() {
        val base = validSingle("J-BAD")
        val judge = base.copy(type = "judge", options = emptyList(), answer = "对")
        val short = base.copy(type = "short", options = emptyList(), answer = "", scoringPoints = emptyList())
        val errors = QuestionBankValidator.validate(listOf(judge, short))
        assertTrue(errors.any { it.contains("判断题 answer 必须为 正确 / 错误") })
        assertTrue(errors.any { it.contains("主观题 answer 不能为空") })
        assertTrue(errors.any { it.contains("必须提供评分要点") })
    }

    @Test
    fun unknownTypeAndFields_areReported() {
        val broken = validSingle("X-BAD").copy(
            type = "essay",
            difficulty = "简单",
            cognitiveLevel = "背诵",
            subject = "儿科护理学"
        )
        val errors = QuestionBankValidator.validate(listOf(broken))
        assertTrue(errors.any { it.contains("type 必须是") })
        assertTrue(errors.any { it.contains("difficulty 必须是") })
        assertTrue(errors.any { it.contains("cognitive_level 必须是") })
        assertTrue(errors.any { it.contains("subject 必须是") })
    }
}
