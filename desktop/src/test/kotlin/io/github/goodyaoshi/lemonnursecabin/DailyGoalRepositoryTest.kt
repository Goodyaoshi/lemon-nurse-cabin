package io.github.goodyaoshi.lemonnursecabin

import io.github.goodyaoshi.lemonnursecabin.data.model.DEFAULT_DAILY_GOAL
import io.github.goodyaoshi.lemonnursecabin.data.repository.CabinRepository
import io.github.goodyaoshi.lemonnursecabin.data.repository.SessionStore
import io.github.goodyaoshi.lemonnursecabin.data.source.ClasspathQuestionBankSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** 每日目标数据层：作答按本地日聚合、目标持久化与旧版 progress.json 兼容。 */
class DailyGoalRepositoryTest {

    @get:Rule
    val temp = TemporaryFolder()

    private fun newRepository(dir: File): CabinRepository = CabinRepository(
        questionSource = ClasspathQuestionBankSource(),
        sessionStore = SessionStore(dir),
        dataFile = File(dir, "progress.json")
    )

    @Test
    fun dailyGoal_defaultsAndPersistsAcrossRestart() = runBlocking {
        val dir = temp.newFolder()
        val first = newRepository(dir)
        first.ensureQuestionBankReady()

        assertEquals(DEFAULT_DAILY_GOAL, first.dailyGoal.value)
        first.setDailyGoal(50)
        assertEquals(50, first.dailyGoal.value)

        val restarted = newRepository(dir)
        assertEquals(50, restarted.dailyGoal.value)

        // 非法值被归一化到默认目标
        first.setDailyGoal(0)
        assertEquals(DEFAULT_DAILY_GOAL, first.dailyGoal.value)
    }

    @Test
    fun recordAnswer_aggregatesIntoDailyActivityByLocalDay() = runBlocking {
        val repository = newRepository(temp.root)
        repository.ensureQuestionBankReady()
        val questions = repository.questions.first()
        val today = repository.dailyActivity.first()

        assertEquals(0, today.size) // 还没有作答记录

        repeat(3) { index ->
            repository.recordAnswer(questions[index], "A", isCorrect = index != 2)
        }
        // 再答两道，凑 5 题（其中 1 错 4 对）
        repository.recordAnswer(questions[3], "B", isCorrect = true)
        repository.recordAnswer(questions[4], "C", isCorrect = true)

        val activities = repository.dailyActivity.first()
        assertEquals(1, activities.size) // 全部发生在今天，只有一个自然日
        val todayActivity = activities.first()
        assertEquals(5, todayActivity.answered)
        assertEquals(4, todayActivity.correct)
        // epochDay 与本地今天一致
        val expectedDay = java.time.LocalDate.now().toEpochDay()
        assertEquals(expectedDay, todayActivity.epochDay)
    }

    @Test
    fun legacyProgressJsonWithoutDailyFields_stillLoads() = runBlocking {
        val dir = temp.newFolder()
        val repository = newRepository(dir)
        repository.ensureQuestionBankReady()
        val questions = repository.questions.first()
        repository.recordAnswer(questions[0], "A", isCorrect = true)

        // 手工把 progress.json 改写为旧版结构（无 answerLog / dailyGoal 字段）
        val file = File(dir, "progress.json")
        val legacyJson = """
            {"progress":[{"questionId":"${questions[0].id}","subject":"${questions[0].subject}","lastPracticedAt":1700000000000,"attemptCount":2,"correctCount":1}],"wrong":[]}
        """.trimIndent()
        file.writeText(legacyJson)

        val restarted = newRepository(dir)
        restarted.ensureQuestionBankReady()
        assertEquals(DEFAULT_DAILY_GOAL, restarted.dailyGoal.value)
        assertTrue(restarted.dailyActivity.first().isEmpty())
        assertEquals(1, restarted.homeStats.first().attemptedQuestions)
    }
}
