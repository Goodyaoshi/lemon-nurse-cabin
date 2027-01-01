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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.HomeStats
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.data.model.Subject
import io.github.goodyaoshi.lemonnursecabin.data.model.SubjectProgress
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedExamSession
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedPracticeSession
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.LocalWindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.WindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinCard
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
    savedSession: SavedPracticeSession?,
    savedExam: SavedExamSession?,
    onContinuePractice: () -> Unit,
    onStartPractice: () -> Unit,
    onResumeExam: () -> Unit
) {
    val scrollState = rememberScrollState()
    val subjects = stats.subjects.ifEmpty {
        Subject.entries.map { SubjectProgress(it.label, 0, 0, 0, 0) }
    }
    val expanded = LocalWindowLayout.current == WindowLayout.Expanded

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        HomeTopBar()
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
private fun HomeTopBar() {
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
