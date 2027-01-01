package io.github.goodyaoshi.lemonnursecabin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.data.model.Subject
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedPracticeSession
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.LocalWindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.WindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.PrimaryActionButton
import io.github.goodyaoshi.lemonnursecabin.ui.components.SectionHeader
import io.github.goodyaoshi.lemonnursecabin.ui.theme.CabinTheme
import io.github.goodyaoshi.lemonnursecabin.ui.theme.LeafGreenDark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeSetupScreen(
    questions: List<QuestionEntity>,
    savedSession: SavedPracticeSession?,
    onResumeSaved: () -> Unit,
    onAbandonSaved: () -> Unit,
    onStart: (subjectFilter: String, typeFilter: String, mode: PracticeMode) -> Unit
) {
    val extra = CabinTheme.colors
    val scrollState = rememberScrollState()
    var showAbandonConfirm by remember { mutableStateOf(false) }

    var subjectFilter by rememberSaveable { mutableStateOf(ALL_FILTER) }
    var typeFilter by rememberSaveable { mutableStateOf(ALL_FILTER) }
    var modeName by rememberSaveable { mutableStateOf(PracticeMode.SEQUENTIAL.name) }
    val mode = if (modeName == PracticeMode.RANDOM.name) PracticeMode.RANDOM else PracticeMode.SEQUENTIAL

    val availableCount = remember(questions, subjectFilter, typeFilter) {
        questions.count { question ->
            (subjectFilter == ALL_FILTER || question.subject == subjectFilter) &&
                (typeFilter == ALL_FILTER || question.type == typeFilter)
        }
    }
    // 只展示当前题库里真实存在的题型，避免出现无题可练的筛选项。
    val availableTypes = remember(questions) {
        QuestionType.entries.filter { type -> questions.any { it.type == type.code } }
    }
    val filterSummary = buildList {
        add(if (subjectFilter == ALL_FILTER) "全部科目" else subjectFilter)
        add(if (typeFilter == ALL_FILTER) "全部题型" else QuestionType.fromCode(typeFilter)?.label ?: "全部题型")
        add(mode.label)
    }.joinToString(" · ")

    val expanded = LocalWindowLayout.current == WindowLayout.Expanded
    val hasActiveFilters = subjectFilter != ALL_FILTER ||
        typeFilter != ALL_FILTER ||
        mode != PracticeMode.SEQUENTIAL

    val subjectSection: @Composable () -> Unit = {
        SectionHeader(title = "选择科目")
        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            (listOf(ALL_FILTER) + Subject.entries.map { it.label }).forEach { subject ->
                SelectableChip(
                    text = subject,
                    selected = subjectFilter == subject,
                    onClick = { subjectFilter = subject }
                )
            }
        }
    }

    val typeSection: @Composable () -> Unit = {
        SectionHeader(title = "选择题型")
        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SelectableChip(
                text = "全部",
                selected = typeFilter == ALL_FILTER,
                onClick = { typeFilter = ALL_FILTER }
            )
            availableTypes.forEach { type ->
                SelectableChip(
                    text = type.shortLabel,
                    selected = typeFilter == type.code,
                    onClick = { typeFilter = type.code }
                )
            }
        }
    }

    val modeSection: @Composable () -> Unit = {
        SectionHeader(title = "练习方式", subtitle = "顺序巩固或随机自测，按状态自由切换")
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ModeCard(
                modifier = Modifier.weight(1f),
                title = "顺序练习",
                description = "按题库顺序\n逐题稳步推进",
                icon = Icons.Rounded.FormatListNumbered,
                selected = mode == PracticeMode.SEQUENTIAL,
                onClick = { modeName = PracticeMode.SEQUENTIAL.name }
            )
            ModeCard(
                modifier = Modifier.weight(1f),
                title = "随机练习",
                description = "打乱题目顺序\n避免机械记忆",
                icon = Icons.Rounded.Shuffle,
                selected = mode == PracticeMode.RANDOM,
                onClick = { modeName = PracticeMode.RANDOM.name }
            )
        }
    }

    val summaryCard: @Composable () -> Unit = {
        CabinCard(contentPadding = PaddingValues(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "本次练习",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = availableCount.toString(),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = " 题",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = filterSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(extra.lemonSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (mode == PracticeMode.RANDOM) {
                            Icons.Rounded.Shuffle
                        } else {
                            Icons.Rounded.FormatListNumbered
                        },
                        contentDescription = null,
                        tint = extra.onLemonSoft,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }
            if (availableCount == 0) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "当前组合暂时没有题目，换一个科目或题型试试。",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.danger
                )
            }
        }
    }

    val startSection: @Composable () -> Unit = {
        PrimaryActionButton(
            text = if (availableCount == 0) {
                "当前组合暂无题目"
            } else {
                "开始${mode.label} · 共 $availableCount 题"
            },
            onClick = { onStart(subjectFilter, typeFilter, mode) },
            enabled = availableCount > 0,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = Icons.Rounded.PlayArrow
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "练习进度会自动保存，可随时从首页“继续刷题”接着练。",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text(
            text = "刷题",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "选好科目和题型，把今天的练习安排上",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (hasActiveFilters) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(
                    onClick = {
                        subjectFilter = ALL_FILTER
                        typeFilter = ALL_FILTER
                        modeName = PracticeMode.SEQUENTIAL.name
                    },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "重置筛选",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (savedSession != null) {
            Spacer(Modifier.height(18.dp))
            ResumeSessionBanner(
                savedSession = savedSession,
                onResume = onResumeSaved,
                onAbandon = { showAbandonConfirm = true }
            )
        }

        if (expanded) {
            Spacer(Modifier.height(24.dp))
            // 宽屏双列：左列选范围，右列实时看题量并开始练习。
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1.1f)) {
                    subjectSection()
                    Spacer(Modifier.height(24.dp))
                    typeSection()
                    Spacer(Modifier.height(24.dp))
                    modeSection()
                }
                Column(modifier = Modifier.weight(0.9f)) {
                    summaryCard()
                    Spacer(Modifier.height(16.dp))
                    startSection()
                }
            }
        } else {
            Spacer(Modifier.height(24.dp))
            subjectSection()
            Spacer(Modifier.height(24.dp))
            typeSection()
            Spacer(Modifier.height(24.dp))
            modeSection()
            Spacer(Modifier.height(22.dp))
            summaryCard()
            Spacer(Modifier.height(16.dp))
            startSection()
        }
        Spacer(Modifier.height(28.dp))
    }

    if (showAbandonConfirm && savedSession != null) {
        AlertDialog(
            onDismissRequest = { showAbandonConfirm = false },
            containerColor = extra.paper,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "放弃上次练习？",
                    style = MaterialTheme.typography.titleLarge,
                    color = extra.danger
                )
            },
            text = {
                Text(
                    text = "本次已答 ${savedSession.responses.size}/${savedSession.questionIds.size} 题。放弃后这些作答反馈与进度都会清空且无法恢复；如果只是想换一组题，可以不放弃直接开始新练习。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAbandonConfirm = false
                        onAbandonSaved()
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
                TextButton(onClick = { showAbandonConfirm = false }) {
                    Text("保留进度", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun ResumeSessionBanner(
    savedSession: SavedPracticeSession,
    onResume: () -> Unit,
    onAbandon: () -> Unit
) {
    val extra = CabinTheme.colors
    val total = savedSession.questionIds.size
    val current = (savedSession.currentIndex + 1).coerceIn(1, total.coerceAtLeast(1))
    val answered = savedSession.responses.size.coerceAtMost(total)
    val progressText = if (answered > 0) {
        "已答 $answered/$total 题 · 第 $current 题"
    } else {
        "进度 $current/$total"
    }
    val description = buildString {
        append(savedSession.mode.label)
        if (savedSession.subjectFilter != ALL_FILTER) append(" · ${savedSession.subjectFilter}")
        if (savedSession.mode != PracticeMode.WRONG_RETRY && savedSession.typeFilter != ALL_FILTER) {
            append(" · ${QuestionType.fromCode(savedSession.typeFilter)?.label ?: savedSession.typeFilter}")
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = extra.lemonSoft,
        border = BorderStroke(1.dp, extra.lemon.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(extra.lemon),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = LeafGreenDark,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 11.dp)
                ) {
                    Text(
                        text = "上次练习还没结束",
                        style = MaterialTheme.typography.titleSmall,
                        color = extra.onLemonSoft
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "$description · $progressText",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.onLemonSoft.copy(alpha = 0.82f),
                        maxLines = 2
                    )
                }
                Button(
                    onClick = onResume,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(text = "继续", style = MaterialTheme.typography.labelMedium)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onAbandon,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "放弃上次练习",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.danger
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectableChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val extra = CabinTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (selected) extra.lemonSoft else extra.paper,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) extra.lemon else extra.cardBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = extra.onLemonSoft,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) extra.onLemonSoft else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = CabinTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Surface(
        onClick = onClick,
        modifier = modifier.height(140.dp),
        shape = shape,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
        } else {
            extra.paper
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else extra.cardBorder
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (selected) extra.lemon else extra.lemonSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) LeafGreenDark else extra.onLemonSoft,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "已选择",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }
    }
}
