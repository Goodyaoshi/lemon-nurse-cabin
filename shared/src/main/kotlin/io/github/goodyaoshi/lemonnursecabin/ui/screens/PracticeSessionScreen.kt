package io.github.goodyaoshi.lemonnursecabin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.goodyaoshi.lemonnursecabin.ui.components.PlatformBackHandler
import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.domain.AnswerGrader
import io.github.goodyaoshi.lemonnursecabin.ui.PracticeUiState
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinProgressBar
import io.github.goodyaoshi.lemonnursecabin.ui.components.ChoiceVisualState
import io.github.goodyaoshi.lemonnursecabin.ui.components.CircleIconButton
import io.github.goodyaoshi.lemonnursecabin.ui.components.CountBadge
import io.github.goodyaoshi.lemonnursecabin.ui.components.ExplanationCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.FeedbackBanner
import io.github.goodyaoshi.lemonnursecabin.ui.components.HairlineDivider
import io.github.goodyaoshi.lemonnursecabin.ui.components.JudgeOptionCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.OptionCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.PrimaryActionButton
import io.github.goodyaoshi.lemonnursecabin.ui.components.QuestionBadges
import io.github.goodyaoshi.lemonnursecabin.ui.components.ReferenceAnswerCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.SecondaryActionButton
import io.github.goodyaoshi.lemonnursecabin.ui.components.horizontalSwipeNavigation
import io.github.goodyaoshi.lemonnursecabin.ui.components.optionLetter
import io.github.goodyaoshi.lemonnursecabin.ui.components.stripOptionPrefix
import io.github.goodyaoshi.lemonnursecabin.ui.theme.CabinTheme
import kotlin.math.roundToInt

@Composable
fun PracticeSessionScreen(
    state: PracticeUiState,
    onBack: () -> Unit,
    onExit: () -> Unit,
    onAgain: () -> Unit,
    onSubmitObjective: (String) -> Unit,
    onUpdateMultiSelection: (String) -> Unit,
    onSelfAssess: (Boolean) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onGoToUnanswered: () -> Unit,
    onRestoreIfNeeded: () -> Boolean,
    pendingMasteredQuestionId: String?,
    onConfirmMastered: () -> Unit,
    onDismissMasteredPrompt: () -> Unit
) {
    val extra = CabinTheme.colors
    val currentQuestion = state.currentQuestion

    // 进程被系统回收后恢复页面时，ViewModel 内存态为空，需要从断点重建。
    LaunchedEffect(state.questions.isEmpty()) {
        if (state.questions.isEmpty()) {
            if (!onRestoreIfNeeded()) onBack()
        }
    }

    PlatformBackHandler {
        if (state.completed) onExit() else onBack()
    }

    if (currentQuestion == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(currentQuestion.id) {
        scrollState.scrollTo(0)
    }

    val headerTitle = if (state.mode == PracticeMode.WRONG_RETRY) "错题重练" else state.mode.label
    val headerSubtitle = buildList {
        add(if (state.subjectFilter == ALL_FILTER) "全部科目" else state.subjectFilter)
        if (state.mode != PracticeMode.WRONG_RETRY && state.typeFilter != ALL_FILTER) {
            add(QuestionType.fromCode(state.typeFilter)?.label ?: state.typeFilter)
        }
    }.joinToString(" · ")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 顶部：返回、练习信息、当前进度
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "返回",
                onClick = onBack
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    text = headerSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            CountBadge(text = "${state.currentIndex + 1}/${state.totalCount}")
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            // 进度条按“本轮已答题数”推进：往回翻看已答题目时进度不会倒退。
            CabinProgressBar(progress = state.progressFraction, height = 7.dp)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "本轮已答 ${state.answeredCount}/${state.totalCount} 题",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "答对 ${state.correctCount} 题",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (state.isReviewingAnswered) {
                    "正在回看已答题目 · 仅查看解析，不重新计分"
                } else {
                    "左滑下一题 · 右滑上一题"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (state.isReviewingAnswered) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                }
            )
        }

        // 题目与作答区：支持左右滑动自由翻题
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
                QuestionBadges(question = currentQuestion)
                Spacer(Modifier.height(14.dp))
                val isCase = currentQuestion.type == QuestionType.CASE.code
                Text(
                    text = currentQuestion.question,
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
            // 多选题未提交的勾选存在会话里，翻走再翻回仍保留。
            val multiSelected = state.currentSelection
            when (QuestionType.fromCode(currentQuestion.type)) {
                QuestionType.SINGLE -> {
                    val response = state.currentResponse
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        currentQuestion.options.forEachIndexed { index, option ->
                            val letter = optionLetter(index)
                            val visualState = when {
                                response == null -> ChoiceVisualState.DEFAULT
                                letter.equals(currentQuestion.answer.trim(), ignoreCase = true) -> ChoiceVisualState.CORRECT
                                response.userAnswer.equals(letter, ignoreCase = true) -> ChoiceVisualState.WRONG
                                else -> ChoiceVisualState.DIMMED
                            }
                            OptionCard(
                                letter = letter,
                                text = stripOptionPrefix(option, index),
                                state = visualState,
                                onClick = if (response == null) {
                                    { onSubmitObjective(letter) }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                    if (response != null) {
                        Spacer(Modifier.height(14.dp))
                        FeedbackBanner(
                            correct = response.isCorrect,
                            text = if (response.isCorrect) "回答正确！" else "回答错误",
                            detail = if (response.isCorrect) {
                                "正确答案：${currentQuestion.answer}"
                            } else {
                                "正确答案：${currentQuestion.answer}，看看解析再继续。"
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                        ExplanationCard(explanation = currentQuestion.explanation)
                    }
                }

                QuestionType.MULTIPLE -> {
                    val response = state.currentResponse
                    val correctAnswer = currentQuestion.answer.trim().uppercase()
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        currentQuestion.options.forEachIndexed { index, option ->
                            val letter = optionLetter(index)
                            val visualState = when {
                                response == null -> if (multiSelected.contains(letter)) {
                                    ChoiceVisualState.SELECTED
                                } else {
                                    ChoiceVisualState.DEFAULT
                                }

                                correctAnswer.contains(letter) -> ChoiceVisualState.CORRECT
                                response.userAnswer.uppercase().contains(letter) -> ChoiceVisualState.WRONG
                                else -> ChoiceVisualState.DIMMED
                            }
                            OptionCard(
                                letter = letter,
                                text = stripOptionPrefix(option, index),
                                state = visualState,
                                onClick = if (response == null) {
                                    {
                                        onUpdateMultiSelection(
                                            AnswerGrader.toggleMultipleAnswer(multiSelected, letter)
                                        )
                                    }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                    if (response == null) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "多选题：至少选择 2 项，全部选对才得分",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        PrimaryActionButton(
                            text = if (multiSelected.isBlank()) "请选择答案" else "提交答案（$multiSelected）",
                            onClick = { onSubmitObjective(multiSelected) },
                            enabled = multiSelected.length >= 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Spacer(Modifier.height(14.dp))
                        FeedbackBanner(
                            correct = response.isCorrect,
                            text = if (response.isCorrect) "回答正确！" else "回答错误",
                            detail = if (response.isCorrect) {
                                "正确答案：$correctAnswer"
                            } else {
                                "正确答案：$correctAnswer，你的选择：${response.userAnswer}。看看解析再继续。"
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                        ExplanationCard(explanation = currentQuestion.explanation)
                    }
                }

                QuestionType.JUDGE -> {
                    val response = state.currentResponse
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf(
                            "正确" to Icons.Rounded.Check,
                            "错误" to Icons.Rounded.Close
                        ).forEach { (label, icon) ->
                            val visualState = when {
                                response == null -> ChoiceVisualState.DEFAULT
                                label == currentQuestion.answer.trim() -> ChoiceVisualState.CORRECT
                                response.userAnswer == label -> ChoiceVisualState.WRONG
                                else -> ChoiceVisualState.DIMMED
                            }
                            JudgeOptionCard(
                                label = label,
                                icon = icon,
                                state = visualState,
                                onClick = if (response == null) {
                                    { onSubmitObjective(label) }
                                } else {
                                    null
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (response != null) {
                        Spacer(Modifier.height(14.dp))
                        FeedbackBanner(
                            correct = response.isCorrect,
                            text = if (response.isCorrect) "判断正确！" else "判断错误",
                            detail = if (response.isCorrect) {
                                "正确答案：${currentQuestion.answer}"
                            } else {
                                "正确答案：${currentQuestion.answer}，看看解析再继续。"
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                        ExplanationCard(explanation = currentQuestion.explanation)
                    }
                }

                QuestionType.SHORT, QuestionType.CASE, null -> {
                    ReferenceAnswerCard(
                        answer = currentQuestion.answer,
                        scoringPoints = currentQuestion.scoringPoints
                    )
                    Spacer(Modifier.height(14.dp))
                    val response = state.currentResponse
                    if (response == null) {
                        Text(
                            text = "对照参考答案与评分要点，如实评价自己的作答：",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSelfAssess(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                border = BorderStroke(1.dp, extra.danger),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.danger)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("我答错了", style = MaterialTheme.typography.labelLarge)
                            }
                            Button(
                                onClick = { onSelfAssess(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("我答对了", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "自评结果会立即保存；答错会自动加入错题本。",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        FeedbackBanner(
                            correct = response.isCorrect,
                            text = if (response.isCorrect) "自评：我答对了" else "自评：我答错了",
                            detail = if (response.isCorrect) {
                                "已记为答对，继续保持。"
                            } else {
                                "已记入错题本，之后可以到错题本重练。"
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
        }

        // 底部操作栏
        HairlineDivider()
        Surface(color = MaterialTheme.colorScheme.background) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryActionButton(
                    text = "上一题",
                    onClick = onPrevious,
                    enabled = state.currentIndex > 0,
                    modifier = Modifier.weight(0.38f)
                )
                PrimaryActionButton(
                    text = if (state.isLastQuestion) "完成本轮" else "下一题",
                    onClick = onNext,
                    enabled = true,
                    modifier = Modifier.weight(0.62f),
                    leadingIcon = if (state.isLastQuestion) Icons.Rounded.Flag else null,
                    trailingIcon = if (!state.isLastQuestion) {
                        Icons.AutoMirrored.Rounded.ArrowForward
                    } else {
                        null
                    }
                )
            }
        }
    }

    if (pendingMasteredQuestionId != null) {
        AlertDialog(
            onDismissRequest = onDismissMasteredPrompt,
            containerColor = extra.paper,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "这道题答对了！",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "要把这道题移出错题本吗？只有确认后才会移出，之后答错还可以重新收进来。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmMastered,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("移出错题本")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissMasteredPrompt) {
                    Text("暂时保留", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (state.completed) {
        val answered = state.answeredCount
        val correct = state.correctCount
        val unanswered = state.totalCount - answered
        val accuracy = if (answered == 0) null else ((correct * 100.0) / answered).roundToInt()
        AlertDialog(
            onDismissRequest = {},
            containerColor = extra.paper,
            shape = RoundedCornerShape(28.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(extra.lemonSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = extra.onLemonSoft,
                        modifier = Modifier.size(31.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "本轮练习完成！",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "答对 $correct / $answered 题",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "本轮正确率 ${accuracy?.let { "$it%" } ?: "--"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    if (unanswered > 0) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(13.dp),
                            color = extra.dangerSoft,
                            border = BorderStroke(1.dp, extra.danger.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "还有 $unanswered 题未作答。可回到第一道未答题继续，若直接结束本轮，断点会被清空。",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.danger,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    } else {
                        Text(
                            text = if (state.mode == PracticeMode.WRONG_RETRY) {
                                "答对的错题记得确认移出错题本，或者继续留在错题本里反复巩固。"
                            } else {
                                "答错的题已经自动收进错题本，记得及时回看巩固。"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = if (unanswered > 0) onGoToUnanswered else onAgain,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        if (unanswered > 0) {
                            "去补答未答（$unanswered）"
                        } else if (state.mode == PracticeMode.WRONG_RETRY) {
                            "再练错题"
                        } else {
                            "再练一组"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onExit) {
                    Text(
                        if (unanswered > 0) "结束本轮并返回" else "返回",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}
