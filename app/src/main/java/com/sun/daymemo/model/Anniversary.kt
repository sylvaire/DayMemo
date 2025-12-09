package com.sun.daymemo.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sun.daymemo.utils.LunarUtils
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/**
 * 日历类型枚举
 */
enum class CalendarType(val displayName: String) {
    GREGORIAN("公历"),
    LUNAR("农历")
}

/**
 * 提前提醒选项枚举
 */
enum class ReminderAdvance(val days: Int, val displayName: String) {
    SAME_DAY(0, "当天"),
    ONE_DAY(1, "提前1天"),
    THREE_DAYS(3, "提前3天"),
    ONE_WEEK(7, "提前7天")
}

/**
 * 纪念日数据模型
 */
@Entity(tableName = "anniversaries")
data class Anniversary(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val date: String, // 格式：yyyy-MM-dd（公历）或 农历月-日（如 "1-15" 表示正月十五）
    val notes: String? = null,
    val weekly: Boolean = false,
    val monthly: Boolean = false,
    val yearly: Boolean = false,
    // 新增字段
    val calendarType: CalendarType = CalendarType.GREGORIAN,
    val lunarMonth: Int = 1,  // 农历月份 1-12
    val lunarDay: Int = 1,    // 农历日期 1-30
    val isLeapMonth: Boolean = false,  // 是否闰月
    val isReminderEnabled: Boolean = false,
    val reminderTime: String = "09:00",
    val reminderAdvanceDays: Int = 0,
    val repeatReminder: Boolean = false,
) {
    /**
     * 计算距离事件的天数（考虑重复类型和日历类型）
     * @return 正数：剩余天数 / 负数：已过天数 / 0：今天
     */
    fun calculateDaysRemaining(): Int {
        return try {
            val currentDate = LocalDate.now()

            when {
                calendarType == CalendarType.LUNAR && yearly ->
                    calculateLunarYearlyDays(currentDate)
                calendarType == CalendarType.LUNAR && monthly ->
                    calculateLunarMonthlyDays(currentDate)
                weekly -> calculateWeeklyDays(currentDate, LocalDate.parse(date))
                monthly -> calculateMonthlyDays(currentDate, LocalDate.parse(date))
                yearly -> calculateYearlyDays(currentDate, LocalDate.parse(date))
                else -> {
                    val targetDate = if (calendarType == CalendarType.LUNAR) {
                        LunarUtils.lunarToGregorian(lunarMonth, lunarDay, currentDate.year, isLeapMonth)
                    } else {
                        LocalDate.parse(date)
                    }
                    calculateSingleEventDays(currentDate, targetDate)
                }
            }
        } catch (e: Exception) {
            -1 // 日期格式错误
        }
    }

    /**
     * 计算农历每年重复的天数
     */
    private fun calculateLunarYearlyDays(current: LocalDate): Int {
        // 计算今年的农历日期对应的公历日期
        var targetGregorian = LunarUtils.lunarToGregorian(lunarMonth, lunarDay, current.year, isLeapMonth)

        return when {
            targetGregorian.isAfter(current) -> daysBetween(current, targetGregorian)
            targetGregorian.isBefore(current) -> {
                // 今年已过，计算明年
                targetGregorian = LunarUtils.lunarToGregorian(lunarMonth, lunarDay, current.year + 1, isLeapMonth)
                daysBetween(current, targetGregorian)
            }
            else -> 0
        }
    }

    /**
     * 计算农历每月重复的天数
     */
    private fun calculateLunarMonthlyDays(current: LocalDate): Int {
        // 获取当前农历日期
        val currentLunar = LunarUtils.gregorianToLunar(current)

        // 计算本月农历目标日期的公历日期
        var targetGregorian = LunarUtils.lunarToGregorian(
            currentLunar.month, lunarDay, current.year, false
        )

        return when {
            targetGregorian.isAfter(current) -> daysBetween(current, targetGregorian)
            targetGregorian.isBefore(current) -> {
                // 本月已过，计算下个农历月
                val nextMonth = if (currentLunar.month == 12) 1 else currentLunar.month + 1
                val nextYear = if (currentLunar.month == 12) current.year + 1 else current.year
                targetGregorian = LunarUtils.lunarToGregorian(nextMonth, lunarDay, nextYear, false)
                daysBetween(current, targetGregorian)
            }
            else -> 0
        }
    }

    private fun calculateWeeklyDays(current: LocalDate, original: LocalDate): Int {
        val targetDayOfWeek = original.dayOfWeek
        var nextTarget = current.with(targetDayOfWeek)

        return when {
            nextTarget.isBefore(current) -> {
                nextTarget = nextTarget.plusWeeks(1)
                daysBetween(current, nextTarget)
            }
            nextTarget.isAfter(current) -> daysBetween(current, nextTarget)
            else -> 0
        }
    }

    private fun calculateMonthlyDays(current: LocalDate, original: LocalDate): Int {
        val dayOfMonth = original.dayOfMonth.coerceAtMost(
            YearMonth.from(current).lengthOfMonth()
        )
        val thisMonthTarget = current.withDayOfMonth(dayOfMonth)

        return when {
            thisMonthTarget.isAfter(current) -> daysBetween(current, thisMonthTarget)
            thisMonthTarget.isBefore(current) -> {
                val nextMonthTarget = current.plusMonths(1).withDayOfMonth(dayOfMonth)
                daysBetween(current, nextMonthTarget)
            }
            else -> 0
        }
    }

    private fun calculateYearlyDays(current: LocalDate, original: LocalDate): Int {
        val adjustedDate = try {
            original.withYear(current.year)
        } catch (e: Exception) {
            if (original.monthValue == 2 && original.dayOfMonth == 29) {
                LocalDate.of(current.year, 3, 1).minusDays(1)
            } else {
                throw e
            }
        }

        return when {
            adjustedDate.isAfter(current) -> daysBetween(current, adjustedDate)
            adjustedDate.isBefore(current) -> {
                val nextYearDate = adjustedDate.plusYears(1)
                daysBetween(current, nextYearDate)
            }
            else -> 0
        }
    }

    private fun calculateSingleEventDays(current: LocalDate, target: LocalDate): Int {
        return when {
            target.isAfter(current) -> daysBetween(current, target)
            target.isBefore(current) -> -daysBetween(target, current)
            else -> 0
        }
    }

    private fun daysBetween(start: LocalDate, end: LocalDate): Int {
        return abs(ChronoUnit.DAYS.between(start, end).toInt())
    }

    /**
     * 获取格式化的日期显示
     */
    fun getFormattedDate(): String {
        return if (calendarType == CalendarType.LUNAR) {
            LunarUtils.formatLunarDate(lunarMonth, lunarDay, isLeapMonth)
        } else {
            try {
                val parsedDate = LocalDate.parse(date)
                parsedDate.format(DateTimeFormatter.ofPattern("yyyy年M月d日"))
            } catch (e: Exception) {
                date
            }
        }
    }
}

enum class AnniversaryType {
    BIRTHDAY, WEDDING, HOLIDAY, MEMORIAL, CUSTOM
}

fun typeToString(type: AnniversaryType): String {
    return when (type) {
        AnniversaryType.BIRTHDAY -> "生日"
        AnniversaryType.WEDDING -> "结婚纪念日"
        AnniversaryType.HOLIDAY -> "节日"
        AnniversaryType.MEMORIAL -> "纪念日"
        AnniversaryType.CUSTOM -> "自定义"
    }
}

fun generateSampleData() = listOf(
    Anniversary(
        id = 1,
        name = typeToString(AnniversaryType.WEDDING),
        date = "2025-05-06",
        notes = "第5个纪念日",
        yearly = true
    ),
    Anniversary(
        id = 2,
        name = typeToString(AnniversaryType.BIRTHDAY),
        date = LocalDate.now().plusDays(-10).toString(),
        weekly = true
    ),
    Anniversary(
        id = 3,
        name = "春节",
        date = "",
        notes = "农历新年",
        calendarType = CalendarType.LUNAR,
        lunarMonth = 1,
        lunarDay = 1,
        yearly = true
    ),
    Anniversary(
        id = 4,
        name = typeToString(AnniversaryType.MEMORIAL),
        date = "2024-12-31",
        notes = "纪念日"
    ),
    Anniversary(
        id = 5,
        name = "中秋节",
        date = "",
        notes = "农历八月十五",
        calendarType = CalendarType.LUNAR,
        lunarMonth = 8,
        lunarDay = 15,
        yearly = true
    ),
)
