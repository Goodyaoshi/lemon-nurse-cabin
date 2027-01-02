package io.github.goodyaoshi.lemonnursecabin.data.model

import kotlin.math.roundToInt
import java.time.Instant
import java.time.ZoneId

/** 把毫秒时间戳换算成本地时区自然日的 epochDay，双端聚合口径的唯一出处。 */
fun localDayEpoch(timestampMillis: Long): Long =
    Instant.ofEpochMilli(timestampMillis).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

/** 把 (时间戳, 是否答对) 流水按本地日聚合作答活动；仅含有记录的日期会出现在结果里。 */
fun aggregateDailyActivity(entries: List<Pair<Long, Boolean>>): List<DailyActivity> {
    if (entries.isEmpty()) return emptyList()
    val acc = HashMap<Long, IntArray>()
    for ((timestamp, correct) in entries) {
        val slot = acc.getOrPut(localDayEpoch(timestamp)) { IntArray(2) }
        slot[0]++
        if (correct) slot[1]++
    }
    return acc.map { (day, counts) -> DailyActivity(epochDay = day, answered = counts[0], correct = counts[1]) }
}

/**
 * 按本地日聚合的作答活动：answered / correct 为该自然日的作答次数（含模考交卷写入）。
 * 仅含有记录的日期会出现；没有记录的日期由计算器按 0 填充。
 */
data class DailyActivity(
    val epochDay: Long,
    val answered: Int,
    val correct: Int
)

/** 最近 7 天的单日柱状数据，供首页迷你柱状图使用。 */
data class DailyBar(
    val epochDay: Long,
    val answered: Int,
    val correct: Int
)

/**
 * 每日目标完成情况：今日进度、连续打卡、累计达标与最近 7 天走势。
 * 连续打卡口径：从今天（若已达标）或昨天（若今天尚未达标）往前数连续达标的天数。
 */
data class DailyGoalProgress(
    val goal: Int,
    val todayAnswered: Int,
    val todayCorrect: Int,
    val streakDays: Int,
    val bestStreak: Int,
    val totalMetDays: Int,
    val week: List<DailyBar>
) {
    val todayMet: Boolean get() = goal > 0 && todayAnswered >= goal

    val todayAccuracyPercent: Int?
        get() = if (todayAnswered == 0) null else ((todayCorrect * 100.0) / todayAnswered).roundToInt()

    val todayFraction: Float
        get() = if (goal <= 0) 0f else (todayAnswered.toFloat() / goal).coerceIn(0f, 1f)
}

/** 每日目标默认值：30 题/天，新用户开箱即有一个合理的小目标。 */
const val DEFAULT_DAILY_GOAL = 30

/** 每日目标允许的最小 / 最大值与调整弹窗的预设档位。 */
const val DAILY_GOAL_MIN = 5
const val DAILY_GOAL_MAX = 500
val DAILY_GOAL_PRESETS = listOf(10, 20, 30, 50, 100, 200)
