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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.domain.ExamItemResult
import io.github.goodyaoshi.lemonnursecabin.domain.ExamItemStatus
import io.github.goodyaoshi.lemonnursecabin.domain.ExamResult
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinFilterChip
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinSubTopBar
import io.github.goodyaoshi.lemonnursecabin.ui.components.ChoiceVisualState
import io.github.goodyaoshi.lemonnursecabin.ui.components.EmptyStateCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.ExplanationCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.OptionCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.PrimaryActionButton
import io.github.goodyaoshi.lemonnursecabin.ui.components.QuestionBadges
import io.github.goodyaoshi.lemonnursecabin.ui.components.ReferenceAnswerCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.PlatformBackHandler
import io.github.goodyaoshi.lemonnursecabin.ui.components.SectionHeader
import io.github.goodyaoshi.lemonnursecabin.ui.components.formatPercent
import io.github.goodyaoshi.lemonnursecabin.ui.components.formatUsedTime
import io.github.goodyaoshi.lemonnursecabin.ui.components.optionLetter
import io.github.goodyaoshi.lemonnursecabin.ui.components.stripOptionPrefix
import io.github.goodyaoshi.lemonnursecabin.ui.theme.CabinTheme

@Composable
fun ExamResultScreen(
    result: ExamResult?,
    showWrongOnly: Boolean,
    showLeaveConfirm: Boolean,
    onSelfAssess: (questionId: String, correct: Boolean) -> Unit,
    onFilterChange: (showWrongOnly: Boolean) -> Unit,
    onFinish: () -> Unit,
    onConfirmLeave: () -> Unit,
    onDismissLeave: () -> Unit
) {
    val extra = CabinTheme.colors

    // 系统返回与顶部返回、完成按钮一致：有待自评题目时先弹确认，避免绕过错题本写入。
    PlatformBackHandler(onBack = onFinish)

    if (result == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            CabinSubTopBar(title = "模考报告", onBack = onFinish)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.TaskAlt,
                    title = "成绩暂时不可用",
                    description = "本次模拟考试成绩只保存在当前应用运行内存中，退出后不会保留。",
                    actionText = "返回模拟考试页",
                    onAction = onFinish
                )
            }
        }
        return
    }

    val reviewItems = if (showWrongOnly) {
        result.wrongItems
    } else {
        result.items.filter { it.status != ExamItemStatus.PENDING_SELF }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CabinSubTopBar(title = "模考报告", onBack = onFinish)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { ResultSummaryCard(result = result) }
            item { ResultSectionBreakdownCard(result = result) }

            if (result.pendingItems.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    SectionHeader(
                        title = "主观题待自评",
                        subtitle = "对照参考答案与评分要点，答对得满分，答错得 0 分"
                    )
                }
                items(result.pendingItems, key = { "pending-${it.question.id}" }) { item ->
                    ExamReviewCard(
                        item = item,
                        pending = true,
                        onSelfAssess = onSelfAssess
                    )
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(
                    title = if (showWrongOnly) "错题解析" else "全部题目",
                    subtitle = if (showWrongOnly) {
                        "共 ${result.wrongItems.size} 题，区分答错与未作答"
                    } else {
                        "共 ${result.items.size} 题，可回看每题作答与解析"
                    }
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CabinFilterChip(
                        text = "错题解析 ${result.wrongItems.size}",
                        selected = showWrongOnly,
                        onClick = { onFilterChange(true) }
                    )
                    CabinFilterChip(
                        text = "全部题目 ${result.items.size}",
                        selected = !showWrongOnly,
                        onClick = { onFilterChange(false) }
                    )
                }
            }

            if (reviewItems.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.CheckCircle,
                        title = if (showWrongOnly) "本次没有错题" else "本次没有可回看的题目",
                        description = if (showWrongOnly) {
                            "答对全部题目，状态很棒！错题本也不会新增题目。"
                        } else {
                            "本次考试没有作答记录。"
                        }
                    )
                }
            } else {
                items(reviewItems, key = { "review-${it.question.id}" }) { item ->
                    ExamReviewCard(
                        item = item,
                        pending = item.status == ExamItemStatus.PENDING_SELF,
                        onSelfAssess = onSelfAssess
                    )
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                PrimaryActionButton(
                    text = "完成，返回模拟考试页",
                    onClick = onFinish,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = onDismissLeave,
            containerColor = extra.paper,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "还有 ${result.pendingCount} 题待自评",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "离开后将按答错处理，这些题目记 0 分，并写入错题本一次。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmLeave,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("确认离开")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissLeave) {
                    Text("继续自评", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun ResultSummaryCard(result: ExamResult) {
    val extra = CabinTheme.colors
    val pending = result.pendingCount > 0
    val statusText = when {
        pending && result.passed -> "待自评 · 暂定合格"
        pending -> "待自评 · 暂定未合格"
        result.passed -> "合格"
        else -> "未合格"
    }
    val statusColor = if (result.passed) extra.success else extra.danger
    val statusSoft = if (result.passed) extra.successSoft else extra.dangerSoft

    CabinCard(contentPadding = PaddingValues(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "本次得分",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = result.earnedScore.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (result.passed) extra.success else extra.danger,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = " / ${result.totalScore} 分",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = statusSoft,
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelLarge,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "合格线 ${result.passScore} 分（实际满分 70%）· 用时 ${formatUsedTime(result.durationMillis)}" +
                if (result.autoSubmitted) " · 超时自动交卷" else "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ResultMetric(
                label = "正确率",
                value = formatPercent(result.accuracyPercent),
                modifier = Modifier.weight(1f)
            )
            ResultMetric(
                label = "答对",
                value = result.correctCount.toString(),
                modifier = Modifier.weight(1f)
            )
            ResultMetric(
                label = "答错",
                value = result.wrongCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ResultMetric(
                label = "未答",
                value = result.unansweredCount.toString(),
                modifier = Modifier.weight(1f)
            )
            ResultMetric(
                label = "待自评",
                value = result.pendingCount.toString(),
                modifier = Modifier.weight(1f)
            )
            ResultMetric(
                label = "已答",
                value = result.answeredCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ResultSectionBreakdownCard(result: ExamResult) {
    val extra = CabinTheme.colors
    SectionHeader(title = "各题型得分")
    Spacer(Modifier.height(10.dp))
    CabinCard(contentPadding = PaddingValues(17.dp)) {
        result.sectionResults.forEachIndexed { index, section ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(extra.lemonSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = section.type.shortLabel.take(1),
                        style = MaterialTheme.typography.titleSmall,
                        color = extra.onLemonSoft,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 11.dp)
                ) {
                    Text(
                        text = section.type.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${section.totalCount} 题 · 答对 ${section.correctCount} 题",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${section.earnedPoints}/${section.totalPoints} 分",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            if (index != result.sectionResults.lastIndex) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(extra.cardBorder.copy(alpha = 0.65f))
                )
            }
        }
    }
}

@Composable
private fun ResultMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 6.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun ExamReviewCard(
    item: ExamItemResult,
    pending: Boolean,
    onSelfAssess: (questionId: String, correct: Boolean) -> Unit
) {
    val extra = CabinTheme.colors
    val question = item.question
    val type = QuestionType.fromCode(question.type)

    CabinCard(contentPadding = PaddingValues(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                QuestionBadges(question = question)
            }
            Spacer(Modifier.width(8.dp))
            StatusPill(item = item, pending = pending)
        }
        Spacer(Modifier.height(11.dp))
        Text(
            text = question.question,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 23.sp
        )
        if (item.userAnswer.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Text(
                    text = "你的作答：${item.userAnswer}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        if (type == QuestionType.SINGLE || type == QuestionType.MULTIPLE) {
            val multiple = type == QuestionType.MULTIPLE
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.options.forEachIndexed { index, option ->
                    val letter = optionLetter(index)
                    val isCorrectAnswer = if (multiple) {
                        question.answer.uppercase().contains(letter)
                    } else {
                        letter.equals(question.answer.trim(), ignoreCase = true)
                    }
                    val isUserAnswer = if (multiple) {
                        item.userAnswer.uppercase().contains(letter)
                    } else {
                        letter.equals(item.userAnswer.trim(), ignoreCase = true)
                    }
                    OptionCard(
                        letter = letter,
                        text = stripOptionPrefix(option, index),
                        state = when {
                            isCorrectAnswer -> ChoiceVisualState.CORRECT
                            isUserAnswer -> ChoiceVisualState.WRONG
                            else -> ChoiceVisualState.DEFAULT
                        },
                        onClick = null
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "正确答案：${question.answer}",
                style = MaterialTheme.typography.titleSmall,
                color = extra.success,
                fontWeight = FontWeight.SemiBold
            )
        } else if (type == QuestionType.JUDGE) {
            Text(
                text = "正确答案：${question.answer}",
                style = MaterialTheme.typography.titleSmall,
                color = extra.success,
                fontWeight = FontWeight.SemiBold
            )
        } else {
            ReferenceAnswerCard(
                answer = question.answer,
                scoringPoints = question.scoringPoints
            )
        }

        if (item.isUnanswered) {
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = extra.dangerSoft,
                border = BorderStroke(1.dp, extra.danger.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "本题未作答，按 0 分计，并写入错题本。",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.danger,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        if (question.explanation.isNotBlank()) {
            ExplanationCard(explanation = question.explanation)
            Spacer(Modifier.height(10.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "本题 ${item.points} 分 · 得分 ${item.earnedPoints} 分",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }

        if (pending && item.status == ExamItemStatus.PENDING_SELF) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onSelfAssess(item.question.id, false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    border = BorderStroke(1.dp, extra.danger),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.danger)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("我答错了", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = { onSelfAssess(item.question.id, true) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("我答对了", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun StatusPill(item: ExamItemResult, pending: Boolean) {
    val extra = CabinTheme.colors
    val text: String
    val color: Color
    val soft: Color
    when {
        pending && item.status == ExamItemStatus.PENDING_SELF -> {
            text = "待自评"
            color = extra.amber
            soft = extra.amberSoft
        }

        item.status == ExamItemStatus.UNANSWERED -> {
            text = "未作答"
            color = extra.amber
            soft = extra.amberSoft
        }

        item.status == ExamItemStatus.WRONG -> {
            text = "答错"
            color = extra.danger
            soft = extra.dangerSoft
        }

        item.status == ExamItemStatus.CORRECT -> {
            text = "答对"
            color = extra.success
            soft = extra.successSoft
        }

        else -> {
            text = "已答"
            color = extra.info
            soft = extra.infoSoft
        }
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = soft
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        )
    }
}
