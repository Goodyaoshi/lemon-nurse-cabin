package io.github.goodyaoshi.lemonnursecabin.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity
import io.github.goodyaoshi.lemonnursecabin.data.model.QuestionType
import io.github.goodyaoshi.lemonnursecabin.ui.theme.CabinTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun optionLetter(index: Int): String = ('A' + index).toString()

/**
 * 水平滑动翻题手势，遵循通用翻页惯例（翻书 / ViewPager）：
 * 手指向左滑（从右往左）翻到下一题 [onSwipeToNext]，向右滑（从左往右）回到上一题 [onSwipeToPrevious]。
 * 位移超过阈值才生效，避免与纵向滚动和选项点击冲突；通过 rememberUpdatedState 保证回调不过期。
 */
@Composable
fun Modifier.horizontalSwipeNavigation(
    onSwipeToNext: () -> Unit,
    onSwipeToPrevious: () -> Unit,
    thresholdDp: Dp = 72.dp
): Modifier {
    val currentNext by rememberUpdatedState(onSwipeToNext)
    val currentPrevious by rememberUpdatedState(onSwipeToPrevious)
    return pointerInput(Unit) {
        var totalDrag = 0f
        detectHorizontalDragGestures(
            onDragStart = { totalDrag = 0f },
            onDragCancel = { totalDrag = 0f },
            onDragEnd = {
                val threshold = thresholdDp.toPx()
                when {
                    // 手指向左滑（位移为负）→ 露出右侧的下一题
                    totalDrag <= -threshold -> currentNext()
                    // 手指向右滑（位移为正）→ 露出左侧的上一题
                    totalDrag >= threshold -> currentPrevious()
                }
                totalDrag = 0f
            },
            onHorizontalDrag = { change, dragAmount ->
                change.consume()
                totalDrag += dragAmount
            }
        )
    }
}

fun stripOptionPrefix(option: String, index: Int): String =
    option.trim().replaceFirst(Regex("^[A-Da-d][.．、]\\s*"), "").ifBlank {
        option.trim().removePrefix(optionLetter(index))
    }

fun formatPercent(value: Int?): String = value?.let { "$it%" } ?: "--"

fun formatShortDate(timestamp: Long): String =
    Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("MM月dd日", Locale.CHINA))

fun formatDurationText(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    val seconds = safe % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

fun formatUsedTime(durationMillis: Long): String {
    val totalSeconds = (durationMillis / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return if (minutes > 0) "${minutes} 分 ${seconds} 秒" else "${seconds} 秒"
}

/** 根据底色亮度选择可读的前景色（适配浅色 / 深色主题）。 */
@Composable
fun contentColorOn(background: Color): Color =
    if (background.luminance() > 0.55f) Color(0xFF15231B) else Color.White

@Composable
fun CabinCard(
    modifier: Modifier = Modifier,
    color: Color = CabinTheme.colors.paper,
    borderColor: Color = CabinTheme.colors.cardBorder,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val border = BorderStroke(1.dp, borderColor)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = color,
            border = border
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = color,
            border = border
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun PillTag(
    text: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun typeBadgeColors(typeCode: String?): Pair<Color, Color> {
    val extra = CabinTheme.colors
    return when (QuestionType.fromCode(typeCode.orEmpty())) {
        QuestionType.SINGLE -> extra.infoSoft to extra.info
        QuestionType.MULTIPLE -> extra.amberSoft to extra.amber
        QuestionType.JUDGE -> extra.lemonSoft to extra.onLemonSoft
        QuestionType.SHORT -> extra.successSoft to extra.success
        QuestionType.CASE -> extra.amberSoft to extra.amber
        null -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
}

@Composable
fun TypeBadge(typeCode: String?, modifier: Modifier = Modifier) {
    val (background, foreground) = typeBadgeColors(typeCode)
    PillTag(
        text = QuestionType.fromCode(typeCode.orEmpty())?.label ?: "题目",
        background = background,
        contentColor = foreground,
        modifier = modifier
    )
}

@Composable
fun DifficultyBadge(difficulty: String, modifier: Modifier = Modifier) {
    val extra = CabinTheme.colors
    val (background, foreground) = when (difficulty) {
        "基础" -> extra.successSoft to extra.success
        "中等" -> extra.lemonSoft to extra.onLemonSoft
        "难" -> extra.dangerSoft to extra.danger
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    PillTag(text = difficulty, background = background, contentColor = foreground, modifier = modifier)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionBadges(
    question: QuestionEntity,
    modifier: Modifier = Modifier,
    showSubject: Boolean = true,
    showType: Boolean = true,
    showDifficulty: Boolean = true
) {
    val extra = CabinTheme.colors
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (showType) TypeBadge(question.type)
        if (showSubject) {
            PillTag(
                text = question.subject,
                background = extra.successSoft,
                contentColor = extra.success
            )
        }
        if (showDifficulty) DifficultyBadge(question.difficulty)
        PillTag(
            text = question.knowledgePoint,
            background = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CabinProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = CabinTheme.colors.track,
    height: Dp = 8.dp
) {
    val fraction = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        if (fraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    horizontalPadding: Dp = 20.dp
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 52.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        if (trailingIcon != null) {
            Spacer(Modifier.width(6.dp))
            Icon(trailingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    horizontalPadding: Dp = 18.dp
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 52.dp),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 14.dp),
        border = BorderStroke(1.dp, if (enabled) borderColor else borderColor.copy(alpha = 0.4f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(7.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = CabinTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier.size(42.dp),
        shape = CircleShape,
        color = extra.paper,
        border = BorderStroke(1.dp, extra.cardBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
fun CabinSubTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircleIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "返回",
            onClick = onBack
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailing != null) trailing()
    }
}

// ------------------------------ 选项与判分反馈 ------------------------------

enum class ChoiceVisualState {
    DEFAULT,
    SELECTED,
    CORRECT,
    WRONG,
    DIMMED
}

private data class ChoicePalette(
    val background: Color,
    val border: Color,
    val accentBackground: Color,
    val accentContent: Color,
    val textColor: Color
)

@Composable
private fun choicePalette(state: ChoiceVisualState): ChoicePalette {
    val extra = CabinTheme.colors
    val scheme = MaterialTheme.colorScheme
    return when (state) {
        ChoiceVisualState.DEFAULT -> ChoicePalette(
            background = extra.optionDefault,
            border = extra.cardBorder,
            accentBackground = scheme.surfaceVariant,
            accentContent = scheme.onSurfaceVariant,
            textColor = scheme.onSurface
        )

        ChoiceVisualState.SELECTED -> ChoicePalette(
            background = scheme.primaryContainer.copy(alpha = 0.72f),
            border = scheme.primary,
            accentBackground = scheme.primary,
            accentContent = scheme.onPrimary,
            textColor = scheme.onPrimaryContainer
        )

        ChoiceVisualState.CORRECT -> ChoicePalette(
            background = extra.successSoft,
            border = extra.success,
            accentBackground = extra.success,
            accentContent = contentColorOn(extra.success),
            textColor = scheme.onSurface
        )

        ChoiceVisualState.WRONG -> ChoicePalette(
            background = extra.dangerSoft,
            border = extra.danger,
            accentBackground = extra.danger,
            accentContent = contentColorOn(extra.danger),
            textColor = scheme.onSurface
        )

        ChoiceVisualState.DIMMED -> ChoicePalette(
            background = extra.optionDimmed,
            border = extra.cardBorder.copy(alpha = 0.65f),
            accentBackground = scheme.surfaceVariant.copy(alpha = 0.7f),
            accentContent = scheme.onSurfaceVariant.copy(alpha = 0.7f),
            textColor = scheme.onSurfaceVariant
        )
    }
}

@Composable
fun OptionCard(
    letter: String,
    text: String,
    state: ChoiceVisualState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val palette = choicePalette(state)
    val extra = CabinTheme.colors
    val shape = RoundedCornerShape(16.dp)
    val borderWidth = if (state == ChoiceVisualState.DEFAULT || state == ChoiceVisualState.DIMMED) 1.dp else 1.5.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        shape = shape,
        color = palette.background,
        border = BorderStroke(borderWidth, palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.accentBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accentContent,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textColor,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, top = 3.dp)
            )
            when (state) {
                ChoiceVisualState.CORRECT -> Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "正确答案",
                    tint = extra.success,
                    modifier = Modifier
                        .padding(start = 8.dp, top = 3.dp)
                        .size(22.dp)
                )

                ChoiceVisualState.WRONG -> Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = "你的选择错误",
                    tint = extra.danger,
                    modifier = Modifier
                        .padding(start = 8.dp, top = 3.dp)
                        .size(22.dp)
                )

                ChoiceVisualState.SELECTED -> Icon(
                    imageVector = Icons.Rounded.RadioButtonChecked,
                    contentDescription = "已选择",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(start = 8.dp, top = 3.dp)
                        .size(22.dp)
                )

                else -> Unit
            }
        }
    }
}

@Composable
fun JudgeOptionCard(
    label: String,
    icon: ImageVector,
    state: ChoiceVisualState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val palette = choicePalette(state)
    val extra = CabinTheme.colors
    val shape = RoundedCornerShape(16.dp)
    val borderWidth = if (state == ChoiceVisualState.DEFAULT || state == ChoiceVisualState.DIMMED) 1.dp else 1.5.dp

    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        shape = shape,
        color = palette.background,
        border = BorderStroke(borderWidth, palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(palette.accentBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.accentContent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(9.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textColor,
                fontWeight = FontWeight.SemiBold
            )
            if (state == ChoiceVisualState.CORRECT) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "正确答案",
                    tint = extra.success,
                    modifier = Modifier.size(18.dp)
                )
            } else if (state == ChoiceVisualState.WRONG) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = "选择错误",
                    tint = extra.danger,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun FeedbackBanner(
    correct: Boolean,
    text: String,
    modifier: Modifier = Modifier,
    detail: String? = null
) {
    val extra = CabinTheme.colors
    val background = if (correct) extra.successSoft else extra.dangerSoft
    val foreground = if (correct) extra.success else extra.danger
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (correct) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
            contentDescription = null,
            tint = foreground,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(21.dp)
        )
        Column(modifier = Modifier.padding(start = 10.dp)) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = foreground
            )
            if (!detail.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ExplanationCard(
    explanation: String,
    modifier: Modifier = Modifier
) {
    if (explanation.isBlank()) return
    val extra = CabinTheme.colors
    CabinCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(extra.lemonSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = extra.onLemonSoft,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = "解析",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 9.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = explanation,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 23.sp
        )
    }
}

@Composable
fun ReferenceAnswerCard(
    answer: String,
    scoringPoints: List<String>,
    modifier: Modifier = Modifier,
    title: String = "参考答案"
) {
    val extra = CabinTheme.colors
    CabinCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(extra.successSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = extra.success,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 9.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = answer,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 24.sp
        )
        if (scoringPoints.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CabinTheme.colors.cardBorder)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "评分要点",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            scoringPoints.forEachIndexed { index, point ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(extra.lemonSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.onLemonSoft,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = point,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 9.dp),
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    val extra = CabinTheme.colors
    CabinCard(modifier = modifier, contentPadding = PaddingValues(horizontal = 22.dp, vertical = 28.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(extra.lemonSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = extra.onLemonSoft,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
            if (actionText != null && onAction != null) {
                Spacer(Modifier.height(18.dp))
                PrimaryActionButton(text = actionText, onClick = onAction)
            }
        }
    }
}

/** 与主题无关的答题数字标签，用于答题卡、进度等。 */
@Composable
fun CountBadge(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun HairlineDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(CabinTheme.colors.cardBorder)
    )
}

/** 统一的筛选胶囊：选中时使用柠檬黄底色，未选中时为纸面底色。 */
@Composable
fun CabinFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = CabinTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) extra.lemonSoft else extra.paper,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) extra.lemon else extra.cardBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = extra.onLemonSoft,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) extra.onLemonSoft else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}
