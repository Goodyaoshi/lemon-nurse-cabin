package io.github.goodyaoshi.lemonnursecabin

import io.github.goodyaoshi.lemonnursecabin.data.model.DEFAULT_DAILY_GOAL
import io.github.goodyaoshi.lemonnursecabin.data.model.DailyActivity
import io.github.goodyaoshi.lemonnursecabin.domain.DailyGoalCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DailyGoalCalculatorTest {

    private val today: LocalDate = LocalDate.of(2027, 1, 15)
    private val todayEpoch = today.toEpochDay()

    private fun activity(daysAgo: Long, answered: Int, correct: Int = answered): DailyActivity =
        DailyActivity(todayEpoch - daysAgo, answered, correct)

    @Test
    fun normalize_keepsValidRangeAndFallsBackForInvalid() {
        assertEquals(30, DailyGoalCalculator.normalize(30))
        assertEquals(5, DailyGoalCalculator.normalize(5))
        assertEquals(500, DailyGoalCalculator.normalize(500))
        assertEquals(DEFAULT_DAILY_GOAL, DailyGoalCalculator.normalize(0))
        assertEquals(DEFAULT_DAILY_GOAL, DailyGoalCalculator.normalize(999))
        assertEquals(DEFAULT_DAILY_GOAL, DailyGoalCalculator.normalize(-10))
    }

    @Test
    fun emptyActivity_todayZeroAndNoStreak() {
        val progress = DailyGoalCalculator.build(30, emptyList(), today)
        assertEquals(30, progress.goal)
        assertEquals(0, progress.todayAnswered)
        assertEquals(0, progress.streakDays)
        assertEquals(0, progress.bestStreak)
        assertEquals(0, progress.totalMetDays)
        assertEquals(7, progress.week.size)
        // 最近 7 天：今天是最后一天，全部为 0
        assertEquals(todayEpoch - 6, progress.week.first().epochDay)
        assertEquals(todayEpoch, progress.week.last().epochDay)
        assertEquals(0, progress.week.sumOf { it.answered })
    }

    @Test
    fun todayMet_includesTodayInStreak() {
        val progress = DailyGoalCalculator.build(
            goal = 30,
            activities = listOf(activity(0, 35), activity(1, 40), activity(2, 30)),
            today = today
        )
        assertEquals(35, progress.todayAnswered)
        assertEquals(true, progress.todayMet)
        assertEquals(3, progress.streakDays)
        assertEquals(3, progress.bestStreak)
        assertEquals(3, progress.totalMetDays)
    }

    @Test
    fun todayNotMet_streakStillCountsYesterday() {
        val progress = DailyGoalCalculator.build(
            goal = 30,
            activities = listOf(activity(0, 5), activity(1, 40), activity(2, 31)),
            today = today
        )
        assertEquals(5, progress.todayAnswered)
        assertEquals(false, progress.todayMet)
        // 今天没达标不断签：连续数从昨天开始算
        assertEquals(2, progress.streakDays)
        assertEquals(2, progress.bestStreak)
        assertEquals(2, progress.totalMetDays)
    }

    @Test
    fun brokenStreak_countsOnlyConsecutiveDays() {
        val progress = DailyGoalCalculator.build(
            goal = 30,
            activities = listOf(
                activity(0, 35),
                activity(1, 0),      // 中断（无记录）
                activity(2, 35),
                activity(3, 35),
                activity(4, 35)
            ),
            today = today
        )
        // 今天达标：连续 1 天；最长连续是 3 天前那段
        assertEquals(1, progress.streakDays)
        assertEquals(3, progress.bestStreak)
        assertEquals(4, progress.totalMetDays)
    }

    @Test
    fun accuracyAndFraction_areSafe() {
        val progress = DailyGoalCalculator.build(
            goal = 20,
            activities = listOf(activity(0, 10, correct = 4)),
            today = today
        )
        assertEquals(40, progress.todayAccuracyPercent)
        assertEquals(0.5f, progress.todayFraction, 0.001f)
        val empty = DailyGoalCalculator.build(20, emptyList(), today)
        assertEquals(null, empty.todayAccuracyPercent)
        assertEquals(0f, empty.todayFraction, 0.001f)
    }

    @Test
    fun weekdayLabel_matchesCalendar() {
        // 2027-01-11 是周一
        val monday = LocalDate.of(2027, 1, 11).toEpochDay()
        assertEquals("一", DailyGoalCalculator.weekdayLabel(monday))
        assertEquals("日", DailyGoalCalculator.weekdayLabel(monday + 6))
    }
}
