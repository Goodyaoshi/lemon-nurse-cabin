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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.domain.ExamConfig
import io.github.goodyaoshi.lemonnursecabin.domain.ExamPreview
import io.github.goodyaoshi.lemonnursecabin.domain.ExamResult
import io.github.goodyaoshi.lemonnursecabin.domain.ExamSectionPlan
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedExamSession
import io.github.goodyaoshi.lemonnursecabin.domain.passScoreFor
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.LocalWindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.WindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.PillTag
import io.github.goodyaoshi.lemonnursecabin.ui.components.PrimaryActionButton
import io.github.goodyaoshi.lemonnursecabin.ui.components.SectionHeader
import io.github.goodyaoshi.lemonnursecabin.ui.components.formatDurationText
import io.github.goodyaoshi.lemonnursecabin.ui.components.formatPercent
import io.github.goodyaoshi.lemonnursecabin.ui.theme.CabinTheme

@Composable
fun ExamSetupScreen(
    preview: ExamPreview,
    lastResult: ExamResult?,
    savedExam: SavedExamSession?,
    onStart: () -> Unit,
    onViewLastResult: () -> Unit,
    onDiscardSavedExam: () -> Unit
) {
    val extra = CabinTheme.colors
    val scrollState = rememberScrollState()
    var showDiscardConfirm by remember { mutableStateOf(false) }

    val previewSections = preview.sections.ifEmpty {
        ExamConfig.sections.map { section ->
            ExamSectionPlan(
                type = section.type,
                requestedCount = section.questionCount,
                actualCount = 0,
                pointsEach = section.pointsEach
            )
        }
    }
    val actualTotalQuestions = preview.totalQuestions
    val actualTotalScore = preview.totalScore
    val actualPassScore = if (actualTotalScore > 0) passScoreFor(actualTotalScore) else preview.passScore
    val isShortened = preview.shortened && actualTotalQuestions > 0


    val heroBlock: @Composable () -> Unit = {
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(extra.heroStart, extra.heroEnd)))
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    PillTag(
                        text = "标准结构 · ${ExamConfig.totalQuestions} 题",
                        background = Color.White.copy(alpha = 0.15f),
                        contentColor = extra.heroAccent
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "${ExamConfig.DURATION_MINUTES} 分钟\n真实考场节奏",
                        style = MaterialTheme.typography.headlineLarge,
                        color = extra.onHero,
                        lineHeight = 35.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeroMetric(
                            label = "总题量",
                            value = "${ExamConfig.totalQuestions}",
                            unit = "题",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetric(
                            label = "总分",
                            value = "${ExamConfig.totalScore}",
                            unit = "分",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetric(
                            label = "合格线",
                            value = "${ExamConfig.PASS_SCORE}",
                            unit = "分",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
    }

    val savedExamBlock: @Composable () -> Unit = {
            if (savedExam != null) {
                Spacer(Modifier.height(18.dp))
                SectionHeader(title = "未完成的模拟考试", subtitle = "计时已暂停，答案与进度已保存在本机")
                Spacer(Modifier.height(12.dp))
                CabinCard(
                    onClick = onStart,
                    contentPadding = PaddingValues(17.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(extra.infoSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = extra.info,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 11.dp)
                        ) {
                            Text(
                                text = "继续考试 · 已答 ${savedExam.answeredCount}/${savedExam.totalCount} 题",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "剩余 ${formatDurationText(savedExam.remainingSeconds)} · 第 ${savedExam.currentIndex + 1} 题",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "继续",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = { showDiscardConfirm = true },
                        contentPadding = PaddingValues(horizontal = 0.dp)
                    ) {
                        Text(
                            text = "放弃这份试卷并重新组卷",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.danger
                        )
                    }
                }
            }
    }

    val structureBlock: @Composable () -> Unit = {
            SectionHeader(title = "标准试卷结构", subtitle = "三科各 50 单选、10 多选、30 判断")
            Spacer(Modifier.height(12.dp))
            CabinCard(contentPadding = PaddingValues(16.dp)) {
                ExamConfig.sections.forEachIndexed { index, section ->
                    val plan = previewSections.firstOrNull { it.type == section.type }
                    val actualCount = plan?.actualCount ?: 0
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
                                text = "${section.questionCount} 题 × ${section.pointsEach} 分 · 题库可抽 $actualCount 题",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${section.questionCount * section.pointsEach} 分",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (index != ExamConfig.sections.lastIndex) {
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

    val paperBlock: @Composable () -> Unit = {
            SectionHeader(title = "当前题库组卷", subtitle = "按可用题量自动适配")
            Spacer(Modifier.height(12.dp))
            CabinCard(contentPadding = PaddingValues(17.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExamSummaryCell(
                        label = "可组题量",
                        value = "$actualTotalQuestions 题",
                        modifier = Modifier.weight(1f)
                    )
                    ExamSummaryCell(
                        label = "实际满分",
                        value = "$actualTotalScore 分",
                        modifier = Modifier.weight(1f)
                    )
                    ExamSummaryCell(
                        label = "实际合格线",
                        value = "$actualPassScore 分",
                        modifier = Modifier.weight(1f)
                    )
                }

                if (actualTotalQuestions == 0) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = extra.dangerSoft,
                        border = BorderStroke(1.dp, extra.danger.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(13.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = extra.danger,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "题库暂无可用题目，无法开始模拟考试。请先确认题库已正确加载。",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.danger,
                                lineHeight = 20.sp
                            )
                        }
                    }
                } else if (isShortened) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = extra.amberSoft,
                        border = BorderStroke(1.dp, extra.amber.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(13.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = extra.amber,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "题量不足，已按可用题量组卷",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            val shortageText = buildList {
                                preview.shortage.forEach { (type, missing) ->
                                    val label = when (type) {
                                        QuestionType.SINGLE -> "单选题"
                                        QuestionType.MULTIPLE -> "多选题"
                                        QuestionType.JUDGE -> "判断题"
                                        QuestionType.SHORT -> "简答题"
                                        QuestionType.CASE -> "案例分析题"
                                    }
                                    add("$label 缺 $missing 题")
                                }
                            }.joinToString("；")
                            Text(
                                text = "$shortageText。本次将按 $actualTotalQuestions 题、满分 $actualTotalScore 分组卷，合格线按 70% 折算为 $actualPassScore 分。",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
    }

    val lastResultBlock: @Composable () -> Unit = {
            if (lastResult != null) {
                Spacer(Modifier.height(18.dp))
                SectionHeader(title = "上次模考", subtitle = "仅保留在本次应用运行期间")
                Spacer(Modifier.height(12.dp))
                CabinCard(
                    onClick = onViewLastResult,
                    contentPadding = PaddingValues(17.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(extra.lemonSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = extra.onLemonSoft,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 11.dp)
                        ) {
                            Text(
                                text = "${lastResult.earnedScore} / ${lastResult.totalScore} 分 · ${
                                    if (lastResult.pendingCount > 0) {
                                        "待自评 ${lastResult.pendingCount} 题"
                                    } else if (lastResult.passed) {
                                        "合格"
                                    } else {
                                        "未合格"
                                    }
                                }",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "合格线 ${lastResult.passScore} 分 · 正确率 ${formatPercent(lastResult.accuracyPercent)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "查看",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
    }

    val notesBlock: @Composable () -> Unit = {
            SectionHeader(title = "考试说明")
            Spacer(Modifier.height(12.dp))
            CabinCard(contentPadding = PaddingValues(17.dp)) {
                listOf(
                    "开考后开始计时，倒计时结束自动交卷。",
                    "支持暂停：点顶部暂停按钮、切到后台或锁屏都会自动暂停计时，答案与进度保存在本机，下次可继续作答。",
                    "每科 50 道单选、10 道多选、30 道判断，三科合计 270 题 300 分。",
                    "单选与判断每题 1 分、多选每题 2 分，交卷后系统自动判分。",
                    "未作答题目按 0 分计，并自动收进错题本。",
                    "只有主动选择「放弃本次考试」或交卷才会结束本场考试，暂停不会丢失作答。"
                ).forEachIndexed { index, line ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(top = 7.dp)
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
    }

    val startBlock: @Composable () -> Unit = {
            PrimaryActionButton(
                text = when {
                    savedExam != null -> "继续模拟考试 · 剩余 ${formatDurationText(savedExam.remainingSeconds)}"
                    preview.canStart -> "开始模拟考试 · $actualTotalQuestions 题"
                    else -> "题库暂无可用题目"
                },
                onClick = onStart,
                enabled = preview.canStart || savedExam != null,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = Icons.Rounded.PlayArrow
            )
    }

    val expanded = LocalWindowLayout.current == WindowLayout.Expanded

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text(
            text = "模拟考试",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "按真实考试结构组卷，提前适应节奏与时间分配",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        heroBlock()

        if (expanded) {
            Spacer(Modifier.height(18.dp))
            // 宽屏双列：左列看试卷结构与组卷结果，右列看未完成考试、说明并开始。
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1.1f)) {
                    structureBlock()
                    Spacer(Modifier.height(18.dp))
                    paperBlock()
                }
                Column(modifier = Modifier.weight(0.9f)) {
                    savedExamBlock()
                    lastResultBlock()
                    Spacer(Modifier.height(18.dp))
                    notesBlock()
                    Spacer(Modifier.height(20.dp))
                    startBlock()
                }
            }
        } else {
            savedExamBlock()
            Spacer(Modifier.height(18.dp))
            structureBlock()
            Spacer(Modifier.height(18.dp))
            paperBlock()
            lastResultBlock()
            Spacer(Modifier.height(18.dp))
            notesBlock()
            Spacer(Modifier.height(20.dp))
            startBlock()
        }
        Spacer(Modifier.height(28.dp))
    }

    if (showDiscardConfirm && savedExam != null) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            containerColor = extra.paper,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "放弃这份未完成的试卷？",
                    style = MaterialTheme.typography.titleLarge,
                    color = extra.danger
                )
            },
            text = {
                Text(
                    text = "已答 ${savedExam.answeredCount}/${savedExam.totalCount} 题，剩余 ${formatDurationText(savedExam.remainingSeconds)}。放弃后答案与计时都会清空且无法恢复，重新组卷需从 0 分开始。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardConfirm = false
                        onDiscardSavedExam()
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
                TextButton(onClick = { showDiscardConfirm = false }) {
                    Text("保留试卷", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun HeroMetric(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    val extra = CabinTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.11f))
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = extra.heroAccent,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "$label · $unit",
            style = MaterialTheme.typography.labelSmall,
            color = extra.onHeroMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun ExamSummaryCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
