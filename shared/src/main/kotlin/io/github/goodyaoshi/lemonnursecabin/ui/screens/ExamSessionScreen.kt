package io.github.goodyaoshi.lemonnursecabin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.goodyaoshi.lemonnursecabin.ui.components.PlatformBackHandler
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.domain.AnswerGrader
import io.github.goodyaoshi.lemonnursecabin.ui.ExamUiState
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinProgressBar
import io.github.goodyaoshi.lemonnursecabin.ui.components.ChoiceVisualState
import io.github.goodyaoshi.lemonnursecabin.ui.components.CircleIconButton
import io.github.goodyaoshi.lemonnursecabin.ui.components.JudgeOptionCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.OptionCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.PrimaryActionButton
import io.github.goodyaoshi.lemonnursecabin.ui.components.QuestionBadges
import io.github.goodyaoshi.lemonnursecabin.ui.components.SecondaryActionButton
import io.github.goodyaoshi.lemonnursecabin.ui.components.horizontalSwipeNavigation
import io.github.goodyaoshi.lemonnursecabin.ui.components.formatDurationText
import io.github.goodyaoshi.lemonnursecabin.ui.components.optionLetter
import io.github.goodyaoshi.lemonnursecabin.ui.components.stripOptionPrefix
import io.github.goodyaoshi.lemonnursecabin.ui.theme.CabinTheme

@Composable
fun ExamSessionScreen(
    state: ExamUiState,
    onSelectAnswer: (questionId: String, answer: String) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onGoTo: (index: Int) -> Unit,
    onRequestSubmit: () -> Unit,
    onCancelSubmit: () -> Unit,
    onConfirmSubmit: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onPauseAndLeave: () -> Unit,
    onRequestExit: () -> Unit,
    onCancelExit: () -> Unit,
    onAbandon: () -> Unit,
    onSubmitted: () -> Unit
) {
    val extra = CabinTheme.colors

    if (state.result != null) {
        LaunchedEffect(state.result) { onSubmitted() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "正在生成成绩报告…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val current = state.currentExamQuestion
    if (!state.isActive || current == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "考试尚未开始",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "请返回模拟考试页重新开始。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onAbandon,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("返回模拟考试页")
                }
            }
        }
        return
    }

    var showAnswerSheet by remember { mutableStateOf(false) }
    var showAbandonConfirm by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    LaunchedEffect(current.question.id, state.currentIndex) {
        scrollState.scrollTo(0)
    }

    // 返回键先关闭当前弹层，避免弹窗叠在一起时反复弹出或无法退出。
    PlatformBackHandler {
        when {
            showAnswerSheet -> showAnswerSheet = false
            showAbandonConfirm -> {
                showAbandonConfirm = false
                onRequestExit()
            }

            state.showSubmitConfirm -> onCancelSubmit()
            state.showExitConfirm -> onCancelExit()
            state.isPaused -> onPauseAndLeave()
            else -> onRequestExit()
        }
    }

    val type = QuestionType.fromCode(current.question.type)
    val urgent = !state.isPaused && state.remainingSeconds <= URGENT_SECONDS

    if (state.isPaused) {
        PausedExamContent(
            state = state,
            onResume = onResume,
            onSubmit = onRequestSubmit,
            onPauseAndLeave = onPauseAndLeave
        )
    } else {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "退出考试",
                onClick = onRequestExit
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = "模拟考试",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    text = "已答 ${state.answeredCount}/${state.totalCount} 题",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (urgent) extra.dangerSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, if (urgent) extra.danger.copy(alpha = 0.5f) else extra.cardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = if (urgent) extra.danger else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = formatDurationText(state.remainingSeconds),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (urgent) extra.danger else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            CircleIconButton(
                icon = Icons.Rounded.Pause,
                contentDescription = "暂停考试",
                onClick = onPause
            )
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            CabinProgressBar(progress = state.progressFraction, height = 7.dp)
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "第 ${state.currentIndex + 1} 题 / 共 ${state.totalCount} 题",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (urgent) {
                    Text(
                        text = "剩余不足 10 分钟，注意时间",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.danger,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "左滑下一题 · 右滑上一题 · 答题卡可跳题",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .horizontalSwipeNavigation(
                    onSwipeToNext = { if (!state.isLastQuestion) onNext() },
                    onSwipeToPrevious = onPrevious
                )
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            CabinCard(contentPadding = PaddingValues(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuestionBadges(question = current.question)
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "第 ${state.currentIndex + 1} 题",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${current.points} 分",
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.amber,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                val isCase = type == QuestionType.CASE
                Text(
                    text = current.question.question,
                    style = if (isCase) {
                        MaterialTheme.typography.bodyLarge.copy(lineHeight = 27.sp)
                    } else {
                        MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            lineHeight = 29.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(14.dp))
            when (type) {
                QuestionType.SINGLE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        current.question.options.forEachIndexed { index, option ->
                            val letter = optionLetter(index)
                            val selected = state.currentAnswer.trim().equals(letter, ignoreCase = true)
                            OptionCard(
                                letter = letter,
                                text = stripOptionPrefix(option, index),
                                state = if (selected) ChoiceVisualState.SELECTED else ChoiceVisualState.DEFAULT,
                                onClick = { onSelectAnswer(current.question.id, letter) }
                            )
                        }
                    }
                }

                QuestionType.MULTIPLE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        current.question.options.forEachIndexed { index, option ->
                            val letter = optionLetter(index)
                            val selected = state.currentAnswer.uppercase().contains(letter)
                            OptionCard(
                                letter = letter,
                                text = stripOptionPrefix(option, index),
                                state = if (selected) {
                                    ChoiceVisualState.SELECTED
                                } else {
                                    ChoiceVisualState.DEFAULT
                                },
                                onClick = {
                                    onSelectAnswer(
                                        current.question.id,
                                        AnswerGrader.toggleMultipleAnswer(state.currentAnswer, letter)
                                    )
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "多选题：至少选择 2 项，全部选对才得分",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                QuestionType.JUDGE -> {
                    val answer = state.currentAnswer.trim()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf(
                            "正确" to Icons.Rounded.Check,
                            "错误" to Icons.Rounded.Close
                        ).forEach { (label, icon) ->
                            JudgeOptionCard(
                                label = label,
                                icon = icon,
                                state = if (answer == label) ChoiceVisualState.SELECTED else ChoiceVisualState.DEFAULT,
                                onClick = { onSelectAnswer(current.question.id, label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                QuestionType.SHORT, QuestionType.CASE, null -> {
                    OutlinedTextField(
                        value = state.currentAnswer,
                        onValueChange = { value -> onSelectAnswer(current.question.id, value) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 150.dp),
                        placeholder = {
                            Text(
                                text = "在这里写下你的作答要点…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                        shape = RoundedCornerShape(16.dp),
                        maxLines = 10
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "交卷后系统自动判分并生成成绩。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
        }

        Surface(color = MaterialTheme.colorScheme.background) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryActionButton(
                    text = "上一题",
                    onClick = onPrevious,
                    enabled = state.currentIndex > 0,
                    modifier = Modifier.weight(0.3f),
                    horizontalPadding = 8.dp
                )
                OutlinedButton(
                    onClick = { showAnswerSheet = true },
                    modifier = Modifier
                        .weight(0.3f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("答题卡", style = MaterialTheme.typography.labelMedium)
                }
                PrimaryActionButton(
                    text = if (state.isLastQuestion) "交卷" else "下一题",
                    onClick = if (state.isLastQuestion) onRequestSubmit else onNext,
                    enabled = true,
                    modifier = Modifier.weight(0.4f),
                    horizontalPadding = 8.dp
                )
            }
        }
    }
    }

    if (showAnswerSheet) {
        AlertDialog(
            onDismissRequest = { showAnswerSheet = false },
            containerColor = extra.paper,
            shape = RoundedCornerShape(26.dp),
            title = {
                Column {
                    Text(
                        text = "答题卡",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "已答 ${state.answeredCount} 题 · 未答 ${state.totalCount - state.answeredCount} 题",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.padding(bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnswerLegend(color = MaterialTheme.colorScheme.primary, label = "当前")
                        Spacer(Modifier.width(12.dp))
                        AnswerLegend(color = extra.lemon, label = "已答")
                        Spacer(Modifier.width(12.dp))
                        AnswerLegend(color = extra.cardBorder, label = "未答")
                    }
                    val rows = state.examQuestions.indices.chunked(5)
                    rows.forEach { rowIndices ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowIndices.forEach { index ->
                                val question = state.examQuestions[index].question
                                val answered = !state.answers[question.id].isNullOrBlank()
                                val isCurrent = index == state.currentIndex
                                val background = when {
                                    isCurrent -> MaterialTheme.colorScheme.primary
                                    answered -> extra.lemon
                                    else -> extra.paper
                                }
                                val contentColor = when {
                                    isCurrent -> MaterialTheme.colorScheme.onPrimary
                                    answered -> extra.onLemonSoft
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(background)
                                        .clickable {
                                            onGoTo(index)
                                            showAnswerSheet = false
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        modifier = Modifier.matchParentSize(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.Transparent,
                                        border = if (!answered && !isCurrent) {
                                            BorderStroke(1.dp, extra.cardBorder)
                                        } else {
                                            null
                                        }
                                    ) {}
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = contentColor,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                            repeat(5 - rowIndices.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAnswerSheet = false
                        onRequestSubmit()
                    },
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("提前交卷")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAnswerSheet = false }) {
                    Text("继续答题", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (state.showSubmitConfirm) {
        AlertDialog(
            onDismissRequest = onCancelSubmit,
            containerColor = extra.paper,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "确认交卷？",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                val unanswered = state.totalCount - state.answeredCount
                Text(
                    text = "已答 ${state.answeredCount} 题，未答 $unanswered 题。未作答题目按 0 分计，并自动收进错题本。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmSubmit,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("确认交卷")
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelSubmit) {
                    Text("继续答题", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (state.showExitConfirm) {
        AlertDialog(
            onDismissRequest = onCancelExit,
            containerColor = extra.paper,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "暂时离开考试？",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column {
                    Text(
                        text = "已答 ${state.answeredCount}/${state.totalCount} 题。暂停后倒计时停止，答案、当前题号与剩余时间都会保存在本机，下次可接着作答。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            onCancelExit()
                            showAbandonConfirm = true
                        },
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    ) {
                        Text(
                            text = "放弃本次考试（清空进度）",
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.danger
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onPauseAndLeave,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("暂停并离开")
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelExit) {
                    Text("继续答题", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (showAbandonConfirm) {
        AlertDialog(
            onDismissRequest = {
                showAbandonConfirm = false
                onRequestExit()
            },
            containerColor = extra.paper,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "确认放弃本次考试？",
                    style = MaterialTheme.typography.titleLarge,
                    color = extra.danger
                )
            },
            text = {
                Text(
                    text = "已答 ${state.answeredCount}/${state.totalCount} 题。放弃后本次试卷、已填答案与剩余时间都会清空且无法恢复，不会影响普通刷题进度。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAbandonConfirm = false
                        onAbandon()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extra.danger,
                        contentColor = Color.White
                    )
                ) {
                    Text("确认放弃")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAbandonConfirm = false
                        onRequestExit()
                    }
                ) {
                    Text("保留考试", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun PausedExamContent(
    state: ExamUiState,
    onResume: () -> Unit,
    onSubmit: () -> Unit,
    onPauseAndLeave: () -> Unit
) {
    val extra = CabinTheme.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(extra.lemonSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pause,
                    contentDescription = null,
                    tint = extra.onLemonSoft,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "考试已暂停",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "倒计时已停止，切到后台或锁屏也不会扣时间。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = extra.paper,
                border = BorderStroke(1.dp, extra.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 30.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formatDurationText(state.remainingSeconds),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "剩余时间",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "已答 ${state.answeredCount} / ${state.totalCount} 题 · 当前第 ${state.currentIndex + 1} 题",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            PrimaryActionButton(
                text = "继续考试",
                onClick = onResume,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = Icons.Rounded.PlayArrow
            )
            Spacer(Modifier.height(10.dp))
            SecondaryActionButton(
                text = "交卷",
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onPauseAndLeave) {
                Text("保存并返回", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AnswerLegend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private const val URGENT_SECONDS = 10 * 60L
