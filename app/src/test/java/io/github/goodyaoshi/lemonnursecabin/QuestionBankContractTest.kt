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
    fun sampleBank_has4600ValidQuestionsCoveringAllSubjectsAndTypes() {
        val dtos = loadDtos()

        val errors = QuestionBankValidator.validate(dtos)
        assertTrue("题库校验应全部通过，但发现：$errors", errors.isEmpty())

        assertEquals(4600, dtos.size)
        assertEquals(4600, dtos.map { it.id }.toSet().size)

        val subjects = dtos.map { it.subject }.toSet()
        assertEquals(Subject.entries.map { it.label }.toSet(), subjects)
        assertEquals(
            Subject.entries.associateWith { subject -> dtos.count { it.subject == subject.label } },
            mapOf(
                Subject.INTERNAL to 1380,
                Subject.SURGERY to 1380,
                Subject.FUNDAMENTALS to 1840
            )
        )

        val typeCounts = dtos.groupingBy { it.type }.eachCount()
        assertEquals(1943, typeCounts[QuestionType.SINGLE.code])
        assertEquals(696, typeCounts[QuestionType.MULTIPLE.code])
        assertEquals(1961, typeCounts[QuestionType.JUDGE.code])
        assertEquals(null, typeCounts[QuestionType.SHORT.code])
        assertEquals(null, typeCounts[QuestionType.CASE.code])
        assertEquals(62, dtos.map { it.subject to it.chapter }.toSet().size)
        assertTrue("题库不应再有 needs_review 标记", dtos.none { it.needsReview })
    }

    @Test
    fun objectiveQuestions_haveAutoGradableAnswers() {
        val dtos = loadDtos()
        val singles = dtos.filter { it.type == QuestionType.SINGLE.code }
        val multiples = dtos.filter { it.type == QuestionType.MULTIPLE.code }
        val judges = dtos.filter { it.type == QuestionType.JUDGE.code }

        singles.forEach { question ->
            assertEquals("单选题 ${question.id} 应有 4 个选项", 4, question.options.size)
            assertTrue("单选题 ${question.id} 答案应为 A-D", question.answer in setOf("A", "B", "C", "D"))
        }
        multiples.forEach { question ->
            assertEquals("多选题 ${question.id} 应有 4 个选项", 4, question.options.size)
            val answer = question.answer
            val normalized = ('A'..'D').filter { letter -> letter in answer }.joinToString("")
            assertTrue(
                "多选题 ${question.id} 答案应为 2～4 个不重复且按字母序排列的大写字母",
                answer.length in 2..4 &&
                    answer.all { letter -> letter in 'A'..'D' } &&
                    normalized.length == answer.length &&
                    answer == normalized
            )
        }
        judges.forEach { question ->
            assertTrue("判断题 ${question.id} 答案应为 正确/错误", question.answer in setOf("正确", "错误"))
        }
    }

    @Test
    fun bank_hasNoSubjectiveQuestions() {
        val dtos = loadDtos()
        assertTrue(
            "正式考试题型仅含单选、多选、判断，题库不应再有简答题或案例分析题",
            dtos.none { it.type == QuestionType.SHORT.code || it.type == QuestionType.CASE.code }
        )
    }
}
