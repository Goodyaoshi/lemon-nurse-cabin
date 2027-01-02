package io.github.goodyaoshi.lemonnursecabin.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.goodyaoshi.lemonnursecabin.ui.CabinViewModel
import io.github.goodyaoshi.lemonnursecabin.ui.StartupState
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.AdaptiveContent
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.AdaptiveWidths
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.ProvideWindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.WindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.screens.ExamResultScreen
import io.github.goodyaoshi.lemonnursecabin.ui.screens.ExamSessionScreen
import io.github.goodyaoshi.lemonnursecabin.ui.screens.ExamSetupScreen
import io.github.goodyaoshi.lemonnursecabin.ui.screens.HomeScreen
import io.github.goodyaoshi.lemonnursecabin.ui.screens.PracticeSessionScreen
import io.github.goodyaoshi.lemonnursecabin.ui.screens.PracticeSetupScreen
import io.github.goodyaoshi.lemonnursecabin.ui.screens.StartupErrorScreen
import io.github.goodyaoshi.lemonnursecabin.ui.screens.StartupLoadingScreen
import io.github.goodyaoshi.lemonnursecabin.ui.screens.WrongBookScreen
import io.github.goodyaoshi.lemonnursecabin.ui.theme.CabinTheme
import io.github.goodyaoshi.lemonnursecabin.ui.theme.LeafGreenDark
import kotlinx.coroutines.flow.collectLatest

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(route = Routes.HOME, label = "首页", icon = Icons.Rounded.Home),
    BottomTab(route = Routes.PRACTICE, label = "刷题", icon = Icons.Rounded.Edit),
    BottomTab(route = Routes.WRONG_BOOK, label = "错题本", icon = Icons.Rounded.Bookmarks),
    BottomTab(route = Routes.EXAM, label = "模拟考试", icon = Icons.Rounded.Timer)
)

@Composable
fun CabinApp(viewModel: CabinViewModel) {
    val startupState by viewModel.startupState.collectAsStateWithLifecycle()
    when (val state = startupState) {
        StartupState.Loading -> StartupLoadingScreen()
        is StartupState.Error -> StartupErrorScreen(
            message = state.message,
            onRetry = viewModel::retryInitialize
        )

        StartupState.Ready -> CabinMainContent(viewModel = viewModel)
    }
}

@Composable
private fun CabinMainContent(viewModel: CabinViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val stats by viewModel.homeStats.collectAsStateWithLifecycle()
    val questions by viewModel.questions.collectAsStateWithLifecycle()
    val wrongItems by viewModel.wrongItems.collectAsStateWithLifecycle()
    val wrongSubjectCounts by viewModel.wrongSubjectCounts.collectAsStateWithLifecycle()
    val savedSession by viewModel.savedSession.collectAsStateWithLifecycle()
    val savedExamSession by viewModel.savedExamSession.collectAsStateWithLifecycle()
    val dailyProgress by viewModel.dailyProgress.collectAsStateWithLifecycle()
    val practiceState by viewModel.practiceState.collectAsStateWithLifecycle()
    val pendingMasteredQuestionId by viewModel.pendingMasteredQuestionId.collectAsStateWithLifecycle()
    val examState by viewModel.examState.collectAsStateWithLifecycle()

    // 切到后台或锁屏时自动暂停考试计时，避免离开几分钟就被倒计时扣完而自动交卷。
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.pauseExamIfRunning()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collectLatest { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Routes.topLevelRoutes

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // 按窗口宽度切换导航形态：手机竖屏用底部导航；桌面宽屏（或平板横屏）改用左侧导航，
    // 把横向空间留给内容，页面内部再按窗口宽度启用双列排版。
    ProvideWindowLayout { layout ->
        val useSideNav = showBottomBar && layout != WindowLayout.Compact
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showBottomBar && !useSideNav) {
                    CabinBottomBar(
                        currentRoute = currentRoute,
                        onSelect = ::navigateToTab
                    )
                }
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(16.dp),
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useSideNav) {
                    CabinSideNav(
                        currentRoute = currentRoute,
                        onSelect = ::navigateToTab
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(Routes.HOME) {
                            AdaptiveContent(maxWidth = AdaptiveWidths.Home) {
                                HomeScreen(
                                    stats = stats,
                                    dailyProgress = dailyProgress,
                                    savedSession = savedSession,
                                    savedExam = savedExamSession,
                                    onContinuePractice = {
                                        if (viewModel.resumePractice()) {
                                            navController.navigate(Routes.PRACTICE_SESSION)
                                        } else {
                                            navigateToTab(Routes.PRACTICE)
                                        }
                                    },
                                    onStartPractice = { navigateToTab(Routes.PRACTICE) },
                                    onResumeExam = {
                                        if (viewModel.resumeSavedExam()) {
                                            navController.navigate(Routes.EXAM_SESSION)
                                        } else {
                                            navigateToTab(Routes.EXAM)
                                        }
                                    },
                                    onUpdateDailyGoal = viewModel::updateDailyGoal
                                )
                            }
                        }

                        composable(Routes.PRACTICE) {
                            AdaptiveContent(maxWidth = AdaptiveWidths.Listing) {
                                PracticeSetupScreen(
                                    questions = questions,
                                    savedSession = savedSession,
                                    onResumeSaved = {
                                        if (viewModel.resumePractice()) {
                                            navController.navigate(Routes.PRACTICE_SESSION)
                                        }
                                    },
                                    onAbandonSaved = viewModel::abandonPracticeSession,
                                    onStart = { subjectFilter, typeFilter, mode ->
                                        if (viewModel.startPractice(subjectFilter, typeFilter, mode)) {
                                            navController.navigate(Routes.PRACTICE_SESSION)
                                        }
                                    }
                                )
                            }
                        }

                        composable(Routes.WRONG_BOOK) {
                            AdaptiveContent(maxWidth = AdaptiveWidths.Listing) {
                                WrongBookScreen(
                                    wrongItems = wrongItems,
                                    wrongSubjectCounts = wrongSubjectCounts,
                                    onRetry = { subjectFilter ->
                                        if (viewModel.startWrongRetry(subjectFilter)) {
                                            navController.navigate(Routes.PRACTICE_SESSION)
                                        }
                                    },
                                    onMastered = viewModel::markMastered
                                )
                            }
                        }

                        composable(Routes.EXAM) {
                            AdaptiveContent(maxWidth = AdaptiveWidths.Listing) {
                                ExamSetupScreen(
                                    preview = examState.preview,
                                    lastResult = examState.lastResult,
                                    savedExam = savedExamSession,
                                    onStart = {
                                        if (viewModel.startExam()) {
                                            navController.navigate(Routes.EXAM_SESSION)
                                        }
                                    },
                                    onViewLastResult = {
                                        if (viewModel.openLastExamResult()) {
                                            navController.navigate(Routes.EXAM_RESULT)
                                        }
                                    },
                                    onDiscardSavedExam = viewModel::discardSavedExam
                                )
                            }
                        }

                        composable(Routes.EXAM_SESSION) {
                            AdaptiveContent(maxWidth = AdaptiveWidths.Session) {
                                ExamSessionScreen(
                                    state = examState,
                                    onSelectAnswer = viewModel::selectExamAnswer,
                                    onPrevious = viewModel::previousExamQuestion,
                                    onNext = viewModel::nextExamQuestion,
                                    onGoTo = viewModel::goToExamQuestion,
                                    onRequestSubmit = viewModel::requestSubmitExam,
                                    onCancelSubmit = viewModel::cancelSubmitExam,
                                    onConfirmSubmit = { viewModel.submitExam() },
                                    onPause = viewModel::pauseExam,
                                    onResume = viewModel::resumeExam,
                                    onPauseAndLeave = {
                                        viewModel.pauseExam()
                                        navController.popBackStack()
                                    },
                                    onRequestExit = viewModel::requestExitExam,
                                    onCancelExit = viewModel::cancelExitExam,
                                    onAbandon = {
                                        viewModel.abandonExam()
                                        navController.popBackStack()
                                    },
                                    onSubmitted = {
                                        if (navController.currentDestination?.route == Routes.EXAM_SESSION) {
                                            navController.navigate(Routes.EXAM_RESULT) {
                                                popUpTo(Routes.EXAM_SESSION) { inclusive = true }
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        composable(Routes.EXAM_RESULT) {
                            AdaptiveContent(maxWidth = AdaptiveWidths.Listing) {
                                ExamResultScreen(
                                    result = examState.result,
                                    showWrongOnly = examState.showWrongOnly,
                                    showLeaveConfirm = examState.showLeaveConfirm,
                                    onSelfAssess = viewModel::assessExamSubjective,
                                    onFilterChange = viewModel::setExamResultFilter,
                                    onFinish = {
                                        if (viewModel.finishExamResult()) {
                                            navController.popBackStack()
                                        }
                                    },
                                    onConfirmLeave = {
                                        viewModel.confirmLeaveExamResult()
                                        navController.popBackStack()
                                    },
                                    onDismissLeave = viewModel::dismissLeaveConfirm
                                )
                            }
                        }

                        composable(Routes.PRACTICE_SESSION) {
                            AdaptiveContent(maxWidth = AdaptiveWidths.Session) {
                                PracticeSessionScreen(
                                    state = practiceState,
                                    onBack = { navController.popBackStack() },
                                    onExit = { navController.popBackStack() },
                                    onAgain = viewModel::practiceAgain,
                                    onSubmitObjective = viewModel::submitPracticeObjective,
                                    onUpdateMultiSelection = viewModel::updatePracticeMultiSelection,
                                    onSelfAssess = viewModel::selfAssessPractice,
                                    onPrevious = viewModel::practicePrevious,
                                    onNext = viewModel::practiceNext,
                                    onGoToUnanswered = viewModel::practiceGoToUnanswered,
                                    onRestoreIfNeeded = viewModel::resumePractice,
                                    pendingMasteredQuestionId = pendingMasteredQuestionId,
                                    onConfirmMastered = viewModel::confirmRemoveMastered,
                                    onDismissMasteredPrompt = viewModel::dismissMasteredPrompt
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CabinBottomBar(
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    val extra = CabinTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = extra.paper,
        shadowElevation = 14.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomTabs.forEach { tab ->
                val selected = currentRoute == tab.route
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelect(tab.route) }
                        .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(52.dp)
                            .height(30.dp)
                            .clip(CircleShape)
                            .background(if (selected) extra.lemonSoft else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) extra.onLemonSoft else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/** 宽屏（桌面 / 平板横屏）下的左侧导航栏：与底部导航使用同一组入口，纵向排列。 */
@Composable
private fun CabinSideNav(
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    val extra = CabinTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(116.dp),
        color = extra.paper,
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 12.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(extra.lemon),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "柠",
                    style = MaterialTheme.typography.titleLarge,
                    color = LeafGreenDark,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "护考小屋",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = "专升本备考",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(30.dp))

            bottomTabs.forEach { tab ->
                val selected = currentRoute == tab.route
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelect(tab.route) }
                        .background(if (selected) extra.lemonSoft.copy(alpha = 0.55f) else Color.Transparent)
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(52.dp)
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(if (selected) extra.lemonSoft else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) extra.onLemonSoft else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
