package io.github.goodyaoshi.lemonnursecabin

import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionDto
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.data.model.Subject
import io.github.goodyaoshi.lemonnursecabin.data.source.QuestionBankValidator
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class QuestionBankContractTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun loadDtos(): List<QuestionDto> {
        val candidates = listOf(
            File("src/main/assets/questions.json"),
            File("app/src/main/assets/questions.json")
        )
        val file = candidates.firstOrNull { it.exists() }
        assertTrue("找不到题库文件，已尝试：${candidates.joinToString { it.absolutePath }}", file != null)
        return json.decodeFromString<List<QuestionDto>>(file!!.readText(Charsets.UTF_8))
    }

    @Test
    fun sampleBank_has3000ValidQuestionsCoveringAllSubjectsAndTypes() {
        val dtos = loadDtos()

        val errors = QuestionBankValidator.validate(dtos)
        assertTrue("题库校验应全部通过，但发现：$errors", errors.isEmpty())

        assertEquals(3000, dtos.size)
        assertEquals(3000, dtos.map { it.id }.toSet().size)

        val subjects = dtos.map { it.subject }.toSet()
        assertEquals(Subject.entries.map { it.label }.toSet(), subjects)
        assertEquals(
            Subject.entries.associateWith { subject -> dtos.count { it.subject == subject.label } },
            mapOf(
                Subject.INTERNAL to 900,
                Subject.SURGERY to 900,
                Subject.FUNDAMENTALS to 1200
            )
        )

        val typeCounts = dtos.groupingBy { it.type }.eachCount()
        assertEquals(1288, typeCounts[QuestionType.SINGLE.code])
        assertEquals(1705, typeCounts[QuestionType.JUDGE.code])
        assertEquals(3, typeCounts[QuestionType.SHORT.code])
        assertEquals(4, typeCounts[QuestionType.CASE.code])
        assertEquals(62, dtos.map { it.subject to it.chapter }.toSet().size)
        assertTrue("题库不应再有 needs_review 标记", dtos.none { it.needsReview })
    }

    @Test
    fun objectiveQuestions_haveAutoGradableAnswers() {
        val dtos = loadDtos()
        val singles = dtos.filter { it.type == QuestionType.SINGLE.code }
        val judges = dtos.filter { it.type == QuestionType.JUDGE.code }

        singles.forEach { question ->
            assertEquals("单选题 ${question.id} 应有 4 个选项", 4, question.options.size)
            assertTrue("单选题 ${question.id} 答案应为 A-D", question.answer in setOf("A", "B", "C", "D"))
        }
        judges.forEach { question ->
            assertTrue("判断题 ${question.id} 答案应为 正确/错误", question.answer in setOf("正确", "错误"))
        }
    }

    @Test
    fun subjectiveQuestions_haveReferenceAnswerAndScoringPoints() {
        val dtos = loadDtos()
            .filter { it.type == QuestionType.SHORT.code || it.type == QuestionType.CASE.code }

        assertEquals(7, dtos.size)
        dtos.forEach { question ->
            assertTrue("主观题 ${question.id} 应有参考答案", question.answer.isNotBlank())
            assertTrue("主观题 ${question.id} 应有评分要点", question.scoringPoints.isNotEmpty())
        }
    }

}
