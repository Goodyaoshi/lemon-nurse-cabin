package io.github.goodyaoshi.lemonnursecabin

import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.repository.CabinRepository
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedPracticeSession
import io.github.goodyaoshi.lemonnursecabin.data.repository.SessionStore
import io.github.goodyaoshi.lemonnursecabin.data.source.ClasspathQuestionBankSource
import io.github.goodyaoshi.lemonnursecabin.ui.CabinViewModel
import io.github.goodyaoshi.lemonnursecabin.ui.PracticeUiState
import io.github.goodyaoshi.lemonnursecabin.ui.StartupState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * 刷题会话的作答状态与断点行为：
 * 往回翻只是查看，不能清空已答选项/解析，也不能让进度条与断点位置倒退。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PracticeSessionFlowTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newRepository(dir: File): CabinRepository = CabinRepository(
        questionSource = ClasspathQuestionBankSource(),
        sessionStore = SessionStore(dir),
        dataFile = File(dir, "progress.json")
    )

    private fun readyViewModel(dir: File): CabinViewModel {
        val viewModel = CabinViewModel(newRepository(dir))
        val deadline = System.currentTimeMillis() + 15_000
        while (viewModel.startupState.value !is StartupState.Ready && System.currentTimeMillis() < deadline) {
            Thread.sleep(10)
        }
        assertEquals(StartupState.Ready, viewModel.startupState.value)
        return viewModel
    }

    private fun PracticeUiState.currentId(): String = currentQuestion!!.id

    @Test
    fun previousQuestion_keepsAnswersExplanationAndProgress() = runTest {
        val dir = temp.newFolder()
        val viewModel = readyViewModel(dir)
        assertTrue(viewModel.startPractice(ALL_FILTER, ALL_FILTER, PracticeMode.SEQUENTIAL))
        val total = viewModel.practiceState.value.totalCount

        val first = viewModel.practiceState.value.currentQuestion!!
        viewModel.submitPracticeObjective(first.answer)
        viewModel.practiceNext()
        val second = viewModel.practiceState.value.currentQuestion!!
        viewModel.submitPracticeObjective(second.answer)

        val beforeRewind = viewModel.practiceState.value
        assertEquals(1, beforeRewind.currentIndex)
        assertEquals(2, beforeRewind.answeredCount)
        val progressBefore = beforeRewind.progressFraction
        assertEquals(2f / total, progressBefore, 0.0001f)

        // 往左翻回第 1 题：只是查看，已答选项与解析仍在，进度条和断点都不倒退。
        viewModel.practicePrevious()
        val reviewing = viewModel.practiceState.value
        assertEquals(0, reviewing.currentIndex)
        assertTrue(reviewing.currentAnswered)
        assertEquals(first.answer, reviewing.currentResponse!!.userAnswer)
        assertTrue(reviewing.currentResponse!!.isCorrect)
        assertTrue(reviewing.isReviewingAnswered)
        assertEquals(2, reviewing.answeredCount)
        assertEquals(progressBefore, reviewing.progressFraction, 0.0001f)

        val saved = viewModel.savedSession.value!!
        assertEquals("断点应停留在本轮推进到的位置", 1, saved.currentIndex)
        assertEquals(2, saved.responses.size)
        assertEquals(first.answer, saved.responses[first.id]?.userAnswer)

        // 回看期间再次点击选项不会覆盖原答案或重复记分。
        viewModel.submitPracticeObjective("错误选项")
        assertEquals(first.answer, viewModel.practiceState.value.responses[first.id]?.userAnswer)
        assertEquals(2, viewModel.practiceState.value.answeredCount)
    }

    @Test
    fun resumeAfterRestart_restoresAnswersAndStaysAtProgress() = runTest {
        val dir = temp.newFolder()
        val firstRun = readyViewModel(dir)
        assertTrue(firstRun.startPractice(ALL_FILTER, ALL_FILTER, PracticeMode.SEQUENTIAL))
        val first = firstRun.practiceState.value.currentQuestion!!
        firstRun.submitPracticeObjective(first.answer)
        firstRun.practiceNext()
        val second = firstRun.practiceState.value.currentQuestion!!
        firstRun.submitPracticeObjective(second.answer)
        // 退出前翻回第 1 题查看。
        firstRun.practicePrevious()
        assertEquals(0, firstRun.practiceState.value.currentIndex)

        // 冷启动（桌面端重开 / 手机端进程被回收）：新仓库 + 新 ViewModel 从断点恢复。
        val restarted = readyViewModel(dir)
        assertTrue(restarted.resumePractice())
        val restored = restarted.practiceState.value
        assertEquals("恢复到本轮推进到的题号", 1, restored.currentIndex)
        assertEquals(2, restored.responses.size)
        assertEquals(first.answer, restored.responses[first.id]?.userAnswer)
        assertEquals(second.answer, restored.responses[second.id]?.userAnswer)
        assertTrue(restored.currentAnswered)

        // 恢复后往回翻，历史题目的选项与解析仍然保留。
        restarted.practicePrevious()
        val reviewing = restarted.practiceState.value
        assertEquals(0, reviewing.currentIndex)
        assertTrue(reviewing.currentAnswered)
        assertTrue(reviewing.currentResponse!!.isCorrect)
        assertFalse(reviewing.isLastQuestion)
    }

    @Test
    fun multiSelectionSurvivesPagingAndClearsAfterSubmit() = runTest {
        val dir = temp.newFolder()
        val viewModel = readyViewModel(dir)
        assertTrue(viewModel.startPractice(ALL_FILTER, "multiple", PracticeMode.SEQUENTIAL))
        val current = viewModel.practiceState.value.currentQuestion!!

        viewModel.updatePracticeMultiSelection("A")
        viewModel.practiceNext()
        viewModel.practicePrevious()
        assertEquals("A", viewModel.practiceState.value.currentSelection)

        viewModel.updatePracticeMultiSelection("AB")
        assertEquals("AB", viewModel.practiceState.value.currentSelection)
        viewModel.updatePracticeMultiSelection(current.answer)
        viewModel.submitPracticeObjective(current.answer)
        val response = viewModel.practiceState.value.responses[current.id]
        assertEquals(current.answer, response?.userAnswer)
        assertTrue(response!!.isCorrect)
        assertEquals("提交后清除未提交勾选草稿", "", viewModel.practiceState.value.currentSelection)
    }

    @Test
    fun legacySavedSessionWithoutResponses_stillDecodes() {
        val json = Json { ignoreUnknownKeys = true }
        val legacy = """
            {"questionIds":["q1","q2"],"currentIndex":1,"subjectFilter":"全部","typeFilter":"全部","mode":"SEQUENTIAL"}
        """.trimIndent()
        val decoded = json.decodeFromString<SavedPracticeSession>(legacy)
        assertEquals(2, decoded.questionIds.size)
        assertEquals(1, decoded.currentIndex)
        assertTrue(decoded.responses.isEmpty())
        assertNotNull(decoded.mode)
    }
}
