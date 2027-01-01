package io.github.goodyaoshi.lemonnursecabin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.TaskAlt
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.goodyaoshi.lemonnursecabin.data.local.SubjectWrongCount
import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.data.model.Subject
import io.github.goodyaoshi.lemonnursecabin.data.model.WrongQuestionItem
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.LocalWindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.WindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.CabinFilterChip
import io.github.goodyaoshi.lemonnursecabin.ui.components.EmptyStateCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.ExplanationCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.HairlineDivider
import io.github.goodyaoshi.lemonnursecabin.ui.components.QuestionBadges
import io.github.goodyaoshi.lemonnursecabin.ui.components.ReferenceAnswerCard
import io.github.goodyaoshi.lemonnursecabin.ui.components.formatShortDate
import io.github.goodyaoshi.lemonnursecabin.ui.components.optionLetter
import io.github.goodyaoshi.lemonnursecabin.ui.components.stripOptionPrefix
import io.github.goodyaoshi.lemonnursecabin.ui.theme.CabinTheme

@Composable
fun WrongBookScreen(
    wrongItems: List<WrongQuestionItem>,
    wrongSubjectCounts: List<SubjectWrongCount>,
    onRetry: (subjectFilter: String) -> Unit,
    onMastered: (questionId: String) -> Unit
) {
    val extra = CabinTheme.colors
    var subjectFilter by rememberSaveable { mutableStateOf(ALL_FILTER) }
    var selectedItem by remember { mutableStateOf<WrongQuestionItem?>(null) }
    var pendingMastered by remember { mutableStateOf<WrongQuestionItem?>(null) }

    val filteredItems = remember(wrongItems, subjectFilter) {
        if (subjectFilter == ALL_FILTER) {
            wrongItems
        } else {
            wrongItems.filter { it.question.subject == subjectFilter }
        }
    }
    val countsBySubject = remember(wrongSubjectCounts) {
        wrongSubjectCounts.associate { it.subject to it.count }
    }
    fun subjectCount(subject: String): Int =
        countsBySubject[subject] ?: wrongItems.count { it.question.subject == subject }

    val filterOptions = remember(wrongItems, countsBySubject) {
        buildList {
            add(ALL_FILTER to wrongItems.size)
            Subject.entries.forEach { subject ->
                add(subject.label to (countsBySubject[subject.label] ?: wrongItems.count { it.question.subject == subject.label }))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "错题本",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "把易错点，变成得分点",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(extra.dangerSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = extra.danger,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        CabinCard(
            modifier = Modifier.padding(horizontal = 20.dp),
            contentPadding = PaddingValues(17.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "当前错题总数",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = wrongItems.size.toString(),
                            style = MaterialTheme.typography.headlineLarge,
                            color = extra.danger,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = " 题",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(extra.dangerSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = extra.danger,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            HairlineDivider()
            Spacer(Modifier.height(12.dp))
            Subject.entries.forEach { subject ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(extra.danger.copy(alpha = 0.72f))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = subject.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${subjectCount(subject.label)} 题",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            filterOptions.forEach { (subject, count) ->
                CabinFilterChip(
                    text = "$subject $count",
                    selected = subjectFilter == subject,
                    onClick = { subjectFilter = subject }
                )
            }
        }
        if (subjectFilter != ALL_FILTER) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { subjectFilter = ALL_FILTER },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "查看全部科目",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        if (filteredItems.isEmpty()) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                EmptyStateCard(
                    icon = Icons.Rounded.TaskAlt,
                    title = if (wrongItems.isEmpty()) "当前没有错题" else "这个科目当前没有错题",
                    description = if (wrongItems.isEmpty()) {
                        "答错的题会自动收进这里。现在没有错题，继续保持好状态！"
                    } else {
                        "当前筛选范围内没有错题，可以切换其他科目，或查看全部错题。"
                    },
                    actionText = if (wrongItems.isNotEmpty() && subjectFilter != ALL_FILTER) {
                        "查看全部错题"
                    } else {
                        null
                    },
                    onAction = if (wrongItems.isNotEmpty() && subjectFilter != ALL_FILTER) {
                        { subjectFilter = ALL_FILTER }
                    } else {
                        null
                    }
                )
                Spacer(Modifier.height(20.dp))
            }
        } else {
            CabinCard(
                modifier = Modifier.padding(horizontal = 20.dp),
                contentPadding = PaddingValues(16.dp)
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
                            imageVector = Icons.Rounded.Replay,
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
                            text = "错题重练",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "当前筛选范围 ${filteredItems.size} 道题，重新作答加深记忆",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { onRetry(subjectFilter) },
                        shape = RoundedCornerShape(13.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(text = "重练", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "点击题目可回看完整题干、选项、正确答案与解析",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(10.dp))

            val expanded = LocalWindowLayout.current == WindowLayout.Expanded
            if (expanded) {
                // 宽屏下错题卡片两列排布，减少纵向滚动。
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    gridItems(items = filteredItems, key = { it.question.id }) { item ->
                        WrongQuestionCard(
                            item = item,
                            onOpen = { selectedItem = item },
                            onMastered = { pendingMastered = item }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = filteredItems, key = { it.question.id }) { item ->
                        WrongQuestionCard(
                            item = item,
                            onOpen = { selectedItem = item },
                            onMastered = { pendingMastered = item }
                        )
                    }
                }
            }
        }
    }

    selectedItem?.let { item ->
        WrongQuestionDetailDialog(
            item = item,
            onDismiss = { selectedItem = null }
        )
    }

    pendingMastered?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingMastered = null },
            containerColor = extra.paper,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "标记已掌握？",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column {
                    Text(
                        text = "确认后将把这道题移出错题本（答错 ${item.wrongCount} 次）。作答记录仍会保留，以后答错会重新收进错题本。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = item.question.question,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingMastered = null
                        onMastered(item.question.id)
                    },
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
                TextButton(onClick = { pendingMastered = null }) {
                    Text("再保留一会儿", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun WrongQuestionCard(
    item: WrongQuestionItem,
    onOpen: () -> Unit,
    onMastered: () -> Unit
) {
    val extra = CabinTheme.colors
    val question = item.question
    CabinCard(
        onClick = onOpen,
        contentPadding = PaddingValues(17.dp)
    ) {
        QuestionBadges(question = question)
        Spacer(Modifier.height(11.dp))
        Text(
            text = question.question,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 22.sp
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = extra.danger,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "答错 ${item.wrongCount} 次 · 最近 ${formatShortDate(item.lastWrongAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = onMastered,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = extra.success,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "标记已掌握",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.success
                )
            }
        }
    }
}

@Composable
private fun WrongQuestionDetailDialog(
    item: WrongQuestionItem,
    onDismiss: () -> Unit
) {
    val extra = CabinTheme.colors
    val question = item.question
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = extra.paper,
        shape = RoundedCornerShape(26.dp),
        title = {
            Column {
                Text(
                    text = "题目详情",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                QuestionBadges(question = question)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = question.question,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 27.sp
                )
                Spacer(Modifier.height(14.dp))

                when (QuestionType.fromCode(question.type)) {
                    QuestionType.SINGLE, QuestionType.MULTIPLE -> {
                        val multiple = QuestionType.fromCode(question.type) == QuestionType.MULTIPLE
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            question.options.forEachIndexed { index, option ->
                                val letter = optionLetter(index)
                                val isAnswer = if (multiple) {
                                    question.answer.uppercase().contains(letter)
                                } else {
                                    letter.equals(question.answer.trim(), ignoreCase = true)
                                }
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isAnswer) extra.successSoft else extra.optionDefault,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isAnswer) extra.success else extra.cardBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = letter,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isAnswer) extra.success else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.width(9.dp))
                                        Text(
                                            text = stripOptionPrefix(option, index),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            lineHeight = 21.sp
                                        )
                                        if (isAnswer) {
                                            Spacer(Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "正确答案",
                                                tint = extra.success,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "正确答案：${question.answer}",
                            style = MaterialTheme.typography.titleSmall,
                            color = extra.success,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    QuestionType.JUDGE -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = extra.successSoft,
                            border = BorderStroke(1.dp, extra.success)
                        ) {
                            Text(
                                text = "正确答案：${question.answer}",
                                style = MaterialTheme.typography.titleSmall,
                                color = extra.success,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp)
                            )
                        }
                    }

                    QuestionType.SHORT, QuestionType.CASE, null -> {
                        ReferenceAnswerCard(
                            answer = question.answer,
                            scoringPoints = question.scoringPoints
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                ExplanationCard(explanation = question.explanation)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "答错 ${item.wrongCount} 次 · 最近 ${formatShortDate(item.lastWrongAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "关闭", color = MaterialTheme.colorScheme.primary)
            }
        }
    )
}
