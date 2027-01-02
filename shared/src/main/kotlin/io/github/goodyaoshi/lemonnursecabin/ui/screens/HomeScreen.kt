package io.github.goodyaoshi.lemonnursecabin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.DAILY_GOAL_PRESETS
import io.github.goodyaoshi.lemonnursecabin.data.model.DailyGoalProgress
import io.github.goodyaoshi.lemonnursecabin.data.model.HomeStats
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.data.model.Subject
import io.github.goodyaoshi.lemonnursecabin.data.model.SubjectProgress
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedExamSession
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedPracticeSession
import io.github.goodyaoshi.lemonnursecabin.domain.DailyGoalCalculator
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.LocalWindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.WindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinFilterChip
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinProgressBar
import io.github.goodyaoshi.lemonnursecabin.ui.components.PillTag
import io.github.goodyaoshi.lemonnursecabin.ui.components.SectionHeader
import io.github.goodyaoshi.lemonnursecabin.ui.components.formatDurationText
import io.github.goodyaoshi.lemonnursecabin.ui.components.formatPercent
import io.github.goodyaoshi.lemonnursecabin.ui.theme.CabinTheme
import io.github.goodyaoshi.lemonnursecabin.ui.theme.LeafGreenDark

@Composable
fun HomeScreen(
    stats: HomeStats,
    dailyProgress: DailyGoalProgress,
    savedSession: SavedPracticeSession?,
    savedExam: SavedExamSession?,
    onContinuePractice: () -> Unit,
    onStartPractice: () -> Unit,
    onResumeExam: () -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onCheckUpdates: () -> Unit
) {
    val scrollState = rememberScrollState()
    val subjects = stats.subjects.ifEmpty {
        Subject.entries.map { SubjectProgress(it.label, 0, 0, 0, 0) }
    }
    val expanded = LocalWindowLayout.current == WindowLayout.Expanded
    var showGoalDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        HomeTopBar(onCheckUpdates = onCheckUpdates)
        Spacer(Modifier.height(18.dp))

        if (savedExam != null) {
            SavedExamBanner(savedExam = savedExam, onResume = onResumeExam)
            Spacer(Modifier.height(18.dp))
        }

        if (expanded) {
            // 宽屏双列：左列安排今日练习与学习概览，右列查看科目进度与提示。
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    HeroCard(
                        savedSession = savedSession,
                        onContinuePractice = onContinuePractice,
                        onStartPractice = onStartPractice
                    )
                    Spacer(Modifier.height(24.dp))
                    SectionHeader(title = "学习概览", subtitle = "每一步都算数，保持自己的节奏")
                    Spacer(Modifier.height(12.dp))
                    StatsGrid(stats = stats)
                }
                Column(modifier = Modifier.weight(1f)) {
                    DailyGoalCard(
                        progress = dailyProgress,
                        onAdjust = { showGoalDialog = true }
                    )
                    Spacer(Modifier.height(24.dp))
                    SectionHeader(title = "科目进度", subtitle = "三科并进，不留短板")
                    Spacer(Modifier.height(12.dp))
                    subjects.forEachIndexed { index, subject ->
                        SubjectProgressCard(progress = subject, accentIndex = index)
                        if (index != subjects.lastIndex) Spacer(Modifier.height(10.dp))
                    }
                    Spacer(Modifier.height(18.dp))
                    HomeTipCard()
                }
            }
        } else {
            HeroCard(
                savedSession = savedSession,
                onContinuePractice = onContinuePractice,
                onStartPractice = onStartPractice
            )
            Spacer(Modifier.height(24.dp))
            DailyGoalCard(
                progress = dailyProgress,
                onAdjust = { showGoalDialog = true }
            )
            Spacer(Modifier.height(24.dp))
            SectionHeader(title = "学习概览", subtitle = "每一步都算数，保持自己的节奏")
            Spacer(Modifier.height(12.dp))
            StatsGrid(stats = stats)
            Spacer(Modifier.height(24.dp))
            SectionHeader(title = "科目进度", subtitle = "三科并进，不留短板")
            Spacer(Modifier.height(12.dp))
            subjects.forEachIndexed { index, subject ->
                SubjectProgressCard(progress = subject, accentIndex = index)
                if (index != subjects.lastIndex) Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(18.dp))
            HomeTipCard()
        }
        Spacer(Modifier.height(28.dp))
    }

    if (showGoalDialog) {
        DailyGoalDialog(
            currentGoal = dailyProgress.goal,
            onConfirm = { goal ->
                showGoalDialog = false
                onUpdateDailyGoal(goal)
            },
            onDismiss = { showGoalDialog = false }
        )
    }
}

@Composable
private fun HomeTipCard() {
    val extra = CabinTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = extra.lemonSoft,
        border = BorderStroke(1.dp, extra.lemon.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(extra.lemon),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = LeafGreenDark,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(modifier = Modifier.padding(start = 11.dp)) {
                Text(
                    text = "小屋提示",
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.onLemonSoft
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "先理解，再记忆；错题及时回看，比盲目刷新题更有效。每天进步一点点，上岸就会近一点。",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.onLemonSoft.copy(alpha = 0.88f),
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun SavedExamBanner(
    savedExam: SavedExamSession,
    onResume: () -> Unit
) {
    val extra = CabinTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = extra.infoSoft,
        border = BorderStroke(1.dp, extra.info.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(extra.info.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.TrackChanges,
                    contentDescription = null,
                    tint = extra.info,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 11.dp)) {
                Text(
                    text = "有未完成的模拟考试",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "已答 ${savedExam.answeredCount}/${savedExam.totalCount} 题 · 剩余 ${formatDurationText(savedExam.remainingSeconds)} · 第 ${savedExam.currentIndex + 1} 题",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            TextButton(
                onClick = onResume,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "继续考试",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun HomeTopBar(onCheckUpdates: () -> Unit) {
    val extra = CabinTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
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
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 11.dp)
        ) {
            Text(
                text = "柠檬的护考小屋",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            Text(
                text = "把今天的努力，存进上岸账户",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        TextButton(
            onClick = onCheckUpdates,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "检查更新",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HeroCard(
    savedSession: SavedPracticeSession?,
    onContinuePractice: () -> Unit,
    onStartPractice: () -> Unit
) {
    val extra = CabinTheme.colors
    val shape = RoundedCornerShape(28.dp)
    val hasSavedSession = savedSession != null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(extra.heroStart, extra.heroEnd)))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = extra.heroAccent.copy(alpha = 0.10f),
                radius = size.width * 0.38f,
                center = Offset(size.width * 0.94f, size.height * 0.04f)
            )
            drawCircle(
                color = extra.heroAccent.copy(alpha = 0.07f),
                radius = size.width * 0.22f,
                center = Offset(size.width * 0.08f, size.height * 0.98f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = 7.dp.toPx(),
                center = Offset(size.width * 0.84f, size.height * 0.62f)
            )
        }

        Column(modifier = Modifier.padding(22.dp)) {
            PillTag(
                text = "护考备考进行时",
                background = Color.White.copy(alpha = 0.14f),
                contentColor = extra.heroAccent
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "每一道题，\n都在靠近上岸。",
                style = MaterialTheme.typography.headlineLarge,
                color = extra.onHero,
                lineHeight = 36.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (hasSavedSession) {
                    "接着上次的进度继续，保持手感，稳稳积累。"
                } else {
                    "从一组小题开始，把知识点一点点装进小屋。"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = extra.onHeroMuted
            )

            if (savedSession != null) {
                Spacer(Modifier.height(12.dp))
                val total = savedSession.questionIds.size
                val current = (savedSession.currentIndex + 1).coerceIn(1, total.coerceAtLeast(1))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.18f))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = savedSessionDescription(savedSession),
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.onHero,
                        maxLines = 1,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$current/$total",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.heroAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = if (hasSavedSession) onContinuePractice else onStartPractice,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extra.heroAccent,
                    contentColor = LeafGreenDark
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (hasSavedSession) "继续刷题" else "开始刷题",
                    style = MaterialTheme.typography.labelLarge
                )
                if (savedSession != null) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "第 ${(savedSession.currentIndex + 1).coerceAtMost(savedSession.questionIds.size)} 题待完成",
                        style = MaterialTheme.typography.labelSmall,
                        color = LeafGreenDark.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}

private fun savedSessionDescription(session: SavedPracticeSession): String = buildList {
    add(session.mode.label)
    if (session.subjectFilter != ALL_FILTER) add(session.subjectFilter)
    if (session.mode != PracticeMode.WRONG_RETRY && session.typeFilter != ALL_FILTER) {
        add(QuestionType.fromCode(session.typeFilter)?.label ?: session.typeFilter)
    }
}.joinToString(" · ")

@Composable
private fun StatsGrid(stats: HomeStats) {
    val extra = CabinTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                label = "总题量",
                value = stats.totalQuestions.toString(),
                unit = "题",
                tint = extra.info,
                softBackground = extra.infoSoft
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.TaskAlt,
                label = "已刷题数",
                value = stats.attemptedQuestions.toString(),
                unit = "题",
                tint = extra.success,
                softBackground = extra.successSoft
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.TrackChanges,
                label = "正确率",
                value = formatPercent(stats.accuracyPercent),
                unit = "",
                tint = extra.amber,
                softBackground = extra.amberSoft
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.ErrorOutline,
                label = "错题数",
                value = stats.wrongCount.toString(),
                unit = "题",
                tint = extra.danger,
                softBackground = extra.dangerSoft
            )
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    unit: String,
    tint: Color,
    softBackground: Color,
    modifier: Modifier = Modifier
) {
    CabinCard(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(softBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            if (unit.isNotBlank()) {
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 3.dp, bottom = 4.dp)
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SubjectProgressCard(progress: SubjectProgress, accentIndex: Int) {
    val extra = CabinTheme.colors
    val tint: Color
    val soft: Color
    when (accentIndex % 3) {
        0 -> {
            tint = extra.info
            soft = extra.infoSoft
        }

        1 -> {
            tint = extra.amber
            soft = extra.amberSoft
        }

        else -> {
            tint = extra.success
            soft = extra.successSoft
        }
    }
    val fraction = if (progress.totalQuestions == 0) {
        0f
    } else {
        progress.attemptedQuestions.toFloat() / progress.totalQuestions
    }

    CabinCard(contentPadding = PaddingValues(17.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(soft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = progress.subject.take(1),
                    style = MaterialTheme.typography.titleMedium,
                    color = tint,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = progress.subject,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "已刷 ${progress.attemptedQuestions} / ${progress.totalQuestions} 题",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${progress.progressPercent}%",
                style = MaterialTheme.typography.titleLarge,
                color = tint,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(13.dp))
        CabinProgressBar(progress = fraction, color = tint)
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = when {
                    progress.totalQuestions == 0 -> "暂无题目"
                    progress.attemptedQuestions == 0 -> "还没有开始，去练几道吧"
                    progress.attemptedQuestions >= progress.totalQuestions -> "全部题目已练过一遍"
                    else -> "还剩 ${progress.totalQuestions - progress.attemptedQuestions} 题待解锁"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "正确率 ${formatPercent(progress.accuracyPercent)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ------------------------------ 每日目标 ------------------------------

/** 今日目标卡片：环形进度 + 打卡统计 + 最近 7 天走势，达标后转为庆祝态。 */
@Composable
private fun DailyGoalCard(
    progress: DailyGoalProgress,
    onAdjust: () -> Unit
) {
    val extra = CabinTheme.colors
    val met = progress.todayMet
    val accent = if (met) extra.success else extra.lemon
    val soft = if (met) extra.successSoft else extra.lemonSoft

    CabinCard(contentPadding = PaddingValues(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(soft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (met) Icons.Rounded.TaskAlt else Icons.Rounded.TrackChanges,
                    contentDescription = null,
                    tint = if (met) extra.success else LeafGreenDark,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 11.dp)
            ) {
                Text(
                    text = "今日目标",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (met) "今日目标已达成，继续保持！" else "刷题、错题重练、模考都算进度",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = onAdjust,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "调整",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            GoalRing(
                fraction = progress.todayFraction,
                label = "${progress.todayAnswered}/${progress.goal}",
                accent = accent,
                track = soft,
                modifier = Modifier.size(84.dp)
            )
            Spacer(Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                // 已答题数已由左侧圆环显示，这里只补充圆环未表达的正确率信息。
                Text(
                    text = progress.todayAccuracyPercent?.let { "今日答对率 ${formatPercent(it)}" }
                        ?: "今天还没作答，先来几题吧",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = extra.amber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "连续打卡 ${progress.streakDays} 天",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 3.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "最长连续 ${progress.bestStreak} 天 · 累计达标 ${progress.totalMetDays} 天",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        WeekBars(
            bars = progress.week,
            goal = progress.goal,
            accent = accent,
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
        )
    }
}

/** 环形进度：中间显示 今日已答/目标。 */
@Composable
private fun GoalRing(
    fraction: Float,
    label: String,
    accent: Color,
    track: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            if (fraction > 0f) {
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = 360f * fraction,
                    useCenter = false,
                    style = stroke
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
    }
}

/** 最近 7 天迷你柱状图：达标日高亮，虚线示意目标水平；下方为星期标签。 */
@Composable
private fun WeekBars(
    bars: List<io.github.goodyaoshi.lemonnursecabin.data.model.DailyBar>,
    goal: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val extra = CabinTheme.colors
    val muted = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val todayEpoch = bars.lastOrNull()?.epochDay

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            val maxCount = maxOf(goal, bars.maxOfOrNull { it.answered } ?: 0, 1)
            bars.forEach { bar ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(0.92f),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val fraction = (bar.answered.toFloat() / maxCount).coerceIn(0.04f, 1f)
                    val met = goal in 1..bar.answered
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                            .background(if (met) accent else muted)
                    )
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            bars.forEach { bar ->
                Text(
                    text = if (bar.epochDay == todayEpoch) "今天" else DailyGoalCalculator.weekdayLabel(bar.epochDay),
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = "最近 7 天 · 虚线为每日目标水平",
            style = MaterialTheme.typography.labelSmall,
            color = labelColor.copy(alpha = 0.8f)
        )
    }
}

/** 调整每日目标：预设档位一键选择，确认后立即生效。 */
@Composable
private fun DailyGoalDialog(
    currentGoal: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(currentGoal) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("每日目标") },
        text = {
            Column {
                Text(
                    text = "每天刷多少题算达标？目标只是提醒，不是负担。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DAILY_GOAL_PRESETS.take(3).forEach { preset ->
                        CabinFilterChip(
                            text = "$preset 题",
                            selected = selected == preset,
                            onClick = { selected = preset },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DAILY_GOAL_PRESETS.drop(3).forEach { preset ->
                        CabinFilterChip(
                            text = "$preset 题",
                            selected = selected == preset,
                            onClick = { selected = preset },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "当前目标：$currentGoal 题/天 → 新目标：$selected 题/天",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selected) },
                shape = RoundedCornerShape(13.dp)
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
