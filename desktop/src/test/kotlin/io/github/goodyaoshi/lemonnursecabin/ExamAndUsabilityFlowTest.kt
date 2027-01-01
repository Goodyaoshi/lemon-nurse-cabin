package io.github.goodyaoshi.lemonnursecabin

import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.repository.CabinRepository
import io.github.goodyaoshi.lemonnursecabin.data.repository.SessionStore
import io.github.goodyaoshi.lemonnursecabin.data.source.ClasspathQuestionBankSource
import io.github.goodyaoshi.lemonnursecabin.domain.AnswerGrader
import io.github.goodyaoshi.lemonnursecabin.ui.CabinViewModel
import io.github.goodyaoshi.lemonnursecabin.ui.StartupState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * 跨模块交互回归：模考回看进度、断点恢复与放弃后的状态一致性，
 * 以及刷题多选草稿持久化、未答题补答与断点主动放弃。
 *
 * 使用真实 Main 调度器（而非虚拟时间调度器），避免模考倒计时协程在测试中被无限快进。
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ExamAndUsabilityFlowTest {

    @get:Rule
    val temp = TemporaryFolder()

    private val created = mutableListOf<CabinViewModel>()

    @Before
    fun setUp() {
        Dispatchers.setMain(Dispatchers.Default)
    }

    @After
    fun tearDown() {
        created.forEach { it.pauseExam() }
        created.clear()
        Dispatchers.resetMain()
    }

    private fun newRepository(dir: File): CabinRepository = CabinRepository(
        questionSource = ClasspathQuestionBankSource(),
        sessionStore = SessionStore(dir),
        dataFile = File(dir, "progress.json")
    )

    private fun readyViewModel(dir: File): CabinViewModel {
        val viewModel = CabinViewModel(newRepository(dir))
        created.add(viewModel)
        val deadline = System.currentTimeMillis() + 15_000
        while ((viewModel.startupState.value !is StartupState.Ready ||
                viewModel.questions.value.isEmpty() ||
                !viewModel.examState.value.preview.canStart) &&
            System.currentTimeMillis() < deadline
        ) {
            Thread.sleep(10)
        }
        assertEquals(StartupState.Ready, viewModel.startupState.value)
        assertTrue(viewModel.examState.value.preview.canStart)
        return viewModel
    }

    @Test
    fun examProgress_doesNotRetreatWhenJumpingBack() {
        val viewModel = readyViewModel(temp.newFolder())
        assertTrue(viewModel.startExam())
        viewModel.pauseExam()
        val total = viewModel.examState.value.totalCount

        val first = viewModel.examState.value.currentExamQuestion!!
        viewModel.selectExamAnswer(first.question.id, first.question.answer)
        viewModel.nextExamQuestion()
        val second = viewModel.examState.value.currentExamQuestion!!
        viewModel.selectExamAnswer(second.question.id, second.question.answer)
        assertEquals(2f / total, viewModel.examState.value.progressFraction, 0.0001f)

        // 用答题卡或上一题回看第 1 题：进度条仍代表已答进度，不会退回 1/total。
        viewModel.goToExamQuestion(0)
        assertEquals(0, viewModel.examState.value.currentIndex)
        assertEquals(2, viewModel.examState.value.answeredCount)
        assertEquals(2f / total, viewModel.examState.value.progressFraction, 0.0001f)
        assertEquals(first.question.answer, viewModel.examState.value.currentAnswer)
    }

    @Test
    fun resumeSavedExam_restoresPausedStateWithoutRestartingTimer() {
        val dir = temp.newFolder()
        val firstRun = readyViewModel(dir)
        assertTrue(firstRun.startExam())
        val first = firstRun.examState.value.currentExamQuestion!!
        firstRun.selectExamAnswer(first.question.id, first.question.answer)
        firstRun.nextExamQuestion()
        firstRun.pauseExam()
        val remaining = firstRun.examState.value.remainingSeconds
        assertTrue(firstRun.examState.value.isPaused)
        assertNotNull(firstRun.savedExamSession.value)

        // 冷启动后从首页“未完成的模拟考试”入口恢复：保持暂停态，等用户点继续考试再计时。
        val restarted = readyViewModel(dir)
        assertTrue(restarted.resumeSavedExam())
        val state = restarted.examState.value
        assertTrue(state.isActive)
        assertTrue(state.isPaused)
        assertEquals(1, state.currentIndex)
        assertEquals(remaining, state.remainingSeconds)
        assertEquals(first.question.answer, state.answers[first.question.id])

        // 放弃后只清考试断点，不影响普通刷题断点。
        assertTrue(restarted.startPractice(ALL_FILTER, ALL_FILTER, PracticeMode.SEQUENTIAL))
        assertNotNull(restarted.savedSession.value)
        restarted.discardSavedExam()
        assertNull(restarted.savedExamSession.value)
        assertFalse(restarted.examState.value.isActive)
        assertNotNull(restarted.savedSession.value)
    }

    @Test
    fun multiSelectionDraft_isPersistedToBreakpoint() {
        val dir = temp.newFolder()
        val viewModel = readyViewModel(dir)
        assertTrue(viewModel.startPractice(ALL_FILTER, "multiple", PracticeMode.SEQUENTIAL))
        val question = viewModel.practiceState.value.currentQuestion!!

        viewModel.updatePracticeMultiSelection("AB")
        assertEquals("AB", viewModel.savedSession.value?.multiSelections?.get(question.id))
        assertEquals("AB", viewModel.practiceState.value.currentSelection)

        // 冷启动恢复后仍未提交的多选草稿不丢。
        val restarted = readyViewModel(dir)
        assertTrue(restarted.resumePractice())
        assertEquals("AB", restarted.practiceState.value.currentSelection)
        restarted.updatePracticeMultiSelection(AnswerGrader.toggleMultipleAnswer("AB", "A"))
        assertEquals("B", restarted.savedSession.value?.multiSelections?.get(question.id))
    }

    @Test
    fun practiceGoToUnanswered_recoversFromCompletionWithoutClearingAnswers() {
        val dir = temp.newFolder()
        val viewModel = readyViewModel(dir)
        assertTrue(viewModel.startPractice("内科护理学", "multiple", PracticeMode.SEQUENTIAL))
        val total = viewModel.practiceState.value.totalCount
        assertTrue(total > 1)
        val first = viewModel.practiceState.value.currentQuestion!!
        viewModel.submitPracticeObjective(first.answer)

        // 一路不作答翻到最后一题并点“完成本轮”。
        repeat(total) { viewModel.practiceNext() }
        assertTrue(viewModel.practiceState.value.completed)
        assertEquals(1, viewModel.practiceState.value.answeredCount)

        // 从完成弹窗点“去补答未答”：回到第 2 题，已答反馈与断点仍在。
        assertTrue(viewModel.practiceGoToUnanswered())
        val state = viewModel.practiceState.value
        assertFalse(state.completed)
        assertEquals(1, state.currentIndex)
        assertEquals(first.answer, state.responses[first.id]?.userAnswer)
        assertEquals(1f / total, state.progressFraction, 0.0001f)
        assertEquals(total - 1, viewModel.savedSession.value?.currentIndex)
    }

    @Test
    fun abandonPracticeSession_clearsOnlyPracticeBreakpoint() {
        val dir = temp.newFolder()
        val viewModel = readyViewModel(dir)
        assertTrue(viewModel.startExam())
        assertTrue(viewModel.startPractice(ALL_FILTER, ALL_FILTER, PracticeMode.SEQUENTIAL))
        assertNotNull(viewModel.savedSession.value)

        viewModel.abandonPracticeSession()
        assertNull(viewModel.savedSession.value)
        assertTrue(viewModel.practiceState.value.questions.isEmpty())
        assertNotNull(viewModel.savedExamSession.value)
    }
}
