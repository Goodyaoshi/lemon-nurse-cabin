package io.github.goodyaoshi.lemonnursecabin.domain

import io.github.goodyaoshi.lemonnursecabin.data.model.DAILY_GOAL_MAX
import io.github.goodyaoshi.lemonnursecabin.data.model.DAILY_GOAL_MIN
import io.github.goodyaoshi.lemonnursecabin.data.model.DEFAULT_DAILY_GOAL
import io.github.goodyaoshi.lemonnursecabin.data.model.DailyActivity
import io.github.goodyaoshi.lemonnursecabin.data.model.DailyBar
import io.github.goodyaoshi.lemonnursecabin.data.model.DailyGoalProgress
import java.time.LocalDate

/**
 * 每日目标计算器：把按日聚合的作答活动换算成今日进度、连续打卡与最近 7 天走势。
 * 全部以本地时区的自然日为口径（与 recordAnswer 的时间戳换算保持一致）。
 */
object DailyGoalCalculator {

    /** 目标值合法化：限制在允许范围内，非法输入回退默认值。 */
    fun normalize(goal: Int): Int =
        if (goal in DAILY_GOAL_MIN..DAILY_GOAL_MAX) goal else DEFAULT_DAILY_GOAL

    /**
     * 汇总每日目标完成情况。
     * @param activities 各日作答活动（仅含有记录的日期，其他日期按 0 处理）
     * @param today      “今天”的本地日期，由调用方传入以便测试
     */
    fun build(
        goal: Int,
        activities: List<DailyActivity>,
        today: LocalDate
    ): DailyGoalProgress {
        val safeGoal = normalize(goal)
        val byDay = activities.associateBy { it.epochDay }

        val todayEpoch = today.toEpochDay()
        val todayActivity = byDay[todayEpoch] ?: DailyActivity(todayEpoch, 0, 0)
        val todayMet = todayActivity.answered >= safeGoal

        // 连续打卡：今天达标从今天回数；今天还没达标则从昨天回数（不断签，不惩罚今天还没刷）。
        val streakDays = countStreakEndingAt(byDay, safeGoal, if (todayMet) todayEpoch else todayEpoch - 1)
        val bestStreak = longestStreak(byDay, safeGoal)
        val totalMetDays = byDay.values.count { it.answered >= safeGoal }

        val week = (0L..6L).map { offset ->
            val epochDay = todayEpoch - (6 - offset)
            val activity = byDay[epochDay] ?: DailyActivity(epochDay, 0, 0)
            DailyBar(epochDay = epochDay, answered = activity.answered, correct = activity.correct)
        }

        return DailyGoalProgress(
            goal = safeGoal,
            todayAnswered = todayActivity.answered,
            todayCorrect = todayActivity.correct,
            streakDays = streakDays,
            bestStreak = maxOf(bestStreak, streakDays),
            totalMetDays = totalMetDays,
            week = week
        )
    }

    /** 星期文案（周一…周日），供柱状图 x 轴标签使用。 */
    fun weekdayLabel(epochDay: Long): String {
        val dayOfWeek = LocalDate.ofEpochDay(epochDay).dayOfWeek.value
        return listOf("一", "二", "三", "四", "五", "六", "日")[dayOfWeek - 1]
    }

    private fun countStreakEndingAt(
        byDay: Map<Long, DailyActivity>,
        goal: Int,
        endEpoch: Long
    ): Int {
        var streak = 0
        var cursor = endEpoch
        while ((byDay[cursor]?.answered ?: 0) >= goal) {
            streak++
            cursor--
        }
        return streak
    }

    private fun longestStreak(byDay: Map<Long, DailyActivity>, goal: Int): Int {
        var best = 0
        var current = 0
        var previous: Long? = null
        for (day in byDay.keys.sorted()) {
            if ((byDay[day]?.answered ?: 0) < goal) {
                current = 0
                previous = day
                continue
            }
            current = if (previous != null && day == previous + 1) current + 1 else 1
            best = maxOf(best, current)
            previous = day
        }
        return best
    }
}
