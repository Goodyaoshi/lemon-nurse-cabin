package io.github.goodyaoshi.lemonnursecabin

import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.model.Subject
import io.github.goodyaoshi.lemonnursecabin.data.repository.CabinRepository
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedExamSession
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedPracticeSession
import io.github.goodyaoshi.lemonnursecabin.data.repository.SessionStore
import io.github.goodyaoshi.lemonnursecabin.data.source.ClasspathQuestionBankSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DesktopRepositoryTest {

    @get:Rule
    val temp = TemporaryFolder()

    private fun newRepository(dir: File): CabinRepository = CabinRepository(
        questionSource = ClasspathQuestionBankSource(),
        sessionStore = SessionStore(dir),
        dataFile = File(dir, "progress.json")
    )

    @Test
    fun questionBank_loadsAll4600QuestionsWithSameQuotaAsAndroid() = runBlocking {
        val repository = newRepository(temp.root)
        repository.ensureQuestionBankReady()

        val questions = repository.questions.first()
        assertEquals(4600, questions.size)
        assertEquals(4600, questions.map { it.id }.toSet().size)

        val stats = repository.homeStats.first()
        assertEquals(4600, stats.totalQuestions)
        assertEquals(0, stats.attemptedQuestions)
        assertEquals(3, stats.subjects.size)
        assertEquals(
            mapOf(
                Subject.FUNDAMENTALS.label to 1840,
                Subject.INTERNAL.label to 1380,
                Subject.SURGERY.label to 1380
            ),
            stats.subjects.associate { it.subject to it.totalQuestions }
        )
        assertEquals(1943, questions.count { it.type == "single" })
        assertEquals(696, questions.count { it.type == "multiple" })
        assertEquals(1961, questions.count { it.type == "judge" })
    }

    @Test
    fun recordAnswer_updatesStatsWrongBookAndMastered() = runBlocking {
        val repository = newRepository(temp.root)
        repository.ensureQuestionBankReady()
        val questions = repository.questions.first()
        val correctQuestion = questions.first()
        val wrongQuestion = questions.first { it.subject != correctQuestion.subject }

        repository.recordAnswer(correctQuestion, correctQuestion.answer, true)
        repository.recordAnswer(wrongQuestion, "错误答案", false)
        repository.recordAnswer(wrongQuestion, "错误答案", false)

        val stats = repository.homeStats.first()
        assertEquals(2, stats.attemptedQuestions)
        assertEquals(3, stats.totalAttempts)
        assertEquals(1, stats.correctAttempts)
        assertEquals(1, stats.wrongCount)
        assertEquals(33, stats.accuracyPercent)

        val wrongItems = repository.wrongItems.first()
        assertEquals(1, wrongItems.size)
        assertEquals(wrongQuestion.id, wrongItems.single().question.id)
        assertEquals(2, wrongItems.single().wrongCount)

        val distribution = repository.wrongSubjectCounts.first().map { it.subject to it.count }
        assertEquals(listOf(wrongQuestion.subject to 1), distribution)

        assertEquals(
            listOf(wrongQuestion.id),
            repository.observeWrongItemsBySubject(wrongQuestion.subject).first().map { it.question.id }
        )
        assertTrue(repository.observeWrongItemsBySubject(correctQuestion.subject).first().isEmpty())
        assertEquals(listOf(wrongQuestion.id), repository.getWrongQuestionsForRetry("全部").map { it.id })
        assertTrue(repository.getWrongQuestionsForRetry(correctQuestion.subject).isEmpty())

        repository.markMastered(wrongQuestion.id)
        assertTrue(repository.wrongItems.first().isEmpty())
        assertTrue(repository.wrongSubjectCounts.first().isEmpty())
        assertEquals(0, repository.homeStats.first().wrongCount)
        // 移出错题本不影响已刷题进度
        assertEquals(2, repository.homeStats.first().attemptedQuestions)
        assertEquals(3, repository.homeStats.first().totalAttempts)
    }

    @Test
    fun persistedProgressAndSessions_surviveRestart() = runBlocking {
        val dir = temp.root
        val repository = newRepository(dir)
        repository.ensureQuestionBankReady()
        val question = repository.questions.first().first()
        repository.recordAnswer(question, "错误答案", false)

        val practice = SavedPracticeSession(
            questionIds = listOf(question.id),
            currentIndex = 0,
            subjectFilter = "全部",
            typeFilter = "全部",
            mode = PracticeMode.SEQUENTIAL
        )
        val exam = SavedExamSession(
            questionIds = listOf(question.id),
            points = listOf(2),
            answers = mapOf(question.id to "AB"),
            currentIndex = 0,
            remainingSeconds = 3600L,
            startedAtMillis = 123L
        )
        repository.savePracticeSession(practice)
        repository.saveExamSession(exam)

        val restarted = newRepository(dir)
        restarted.ensureQuestionBankReady()
        assertEquals(1, restarted.homeStats.first().wrongCount)
        assertEquals(1, restarted.homeStats.first().attemptedQuestions)
        assertEquals(practice, restarted.savedSession.value)
        assertEquals(exam, restarted.savedExamSession.value)
        assertTrue(File(dir, "progress.json").exists())
        assertTrue(File(dir, "sessions.json").exists())

        restarted.clearPracticeSession()
        restarted.clearExamSession()
        assertNull(restarted.savedSession.value)
        assertNull(restarted.savedExamSession.value)

        val third = newRepository(dir)
        assertNull(third.savedSession.value)
        assertNull(third.savedExamSession.value)
    }

    @Test
    fun corruptDataFiles_fallBackToEmptyStateInsteadOfCrashing() = runBlocking {
        val dir = temp.root
        File(dir, "progress.json").writeText("{ not json")
        File(dir, "sessions.json").writeText("broken")

        val repository = newRepository(dir)
        repository.ensureQuestionBankReady()
        assertEquals(4600, repository.questions.first().size)
        assertEquals(0, repository.homeStats.first().totalAttempts)
        assertNull(repository.savedSession.value)
        assertNull(repository.savedExamSession.value)
    }
}
