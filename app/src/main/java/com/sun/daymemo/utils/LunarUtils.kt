package com.sun.daymemo.utils

import com.nlf.calendar.Lunar
import com.nlf.calendar.Solar
import java.time.LocalDate

/**
 * 农历日期数据类
 */
data class LunarDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val isLeapMonth: Boolean = false
)

/**
 * 农历工具类
 */
object LunarUtils {

    private val LUNAR_MONTHS = arrayOf(
        "正月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "冬月", "腊月"
    )

    private val LUNAR_DAYS = arrayOf(
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
    )

    /**
     * 公历转农历
     */
    fun gregorianToLunar(date: LocalDate): LunarDate {
        val solar = Solar.fromYmd(date.year, date.monthValue, date.dayOfMonth)
        val lunar = solar.lunar
        return LunarDate(
            year = lunar.year,
            month = lunar.month,
            day = lunar.day,
            isLeapMonth = lunar.month < 0
        )
    }

    /**
     * 农历转公历
     * @param month 农历月份 1-12
     * @param day 农历日期 1-30
     * @param year 公历年份（用于确定农历年）
     * @param isLeapMonth 是否闰月
     */
    fun lunarToGregorian(month: Int, day: Int, year: Int, isLeapMonth: Boolean): LocalDate {
        return try {
            // 使用公历年份构造农历日期
            val lunar = if (isLeapMonth) {
                Lunar.fromYmd(year, -month, day)
            } else {
                Lunar.fromYmd(year, month, day)
            }
            val solar = lunar.solar
            LocalDate.of(solar.year, solar.month, solar.day)
        } catch (e: Exception) {
            // 如果日期无效（如某月没有30日），尝试使用该月最后一天
            try {
                val lunar = if (isLeapMonth) {
                    Lunar.fromYmd(year, -month, day - 1)
                } else {
                    Lunar.fromYmd(year, month, day - 1)
                }
                val solar = lunar.solar
                LocalDate.of(solar.year, solar.month, solar.day)
            } catch (e2: Exception) {
                LocalDate.of(year, 1, 1)
            }
        }
    }

    /**
     * 格式化农历日期显示
     */
    fun formatLunarDate(month: Int, day: Int, isLeapMonth: Boolean): String {
        val monthStr = if (isLeapMonth) "闰${getMonthName(month)}" else getMonthName(month)
        val dayStr = getDayName(day)
        return "$monthStr$dayStr"
    }

    /**
     * 获取农历月份名称
     */
    fun getMonthName(month: Int): String {
        return if (month in 1..12) LUNAR_MONTHS[month - 1] else "未知"
    }

    /**
     * 获取农历日期名称
     */
    fun getDayName(day: Int): String {
        return if (day in 1..30) LUNAR_DAYS[day - 1] else "未知"
    }

    /**
     * 获取所有农历月份列表（用于下拉选择）
     */
    fun getAllMonths(): List<Pair<Int, String>> {
        return (1..12).map { it to LUNAR_MONTHS[it - 1] }
    }

    /**
     * 获取农历日期列表（用于下拉选择）
     */
    fun getAllDays(): List<Pair<Int, String>> {
        return (1..30).map { it to LUNAR_DAYS[it - 1] }
    }

    /**
     * 检查指定年份是否有闰月
     */
    fun hasLeapMonth(year: Int): Boolean {
        return try {
            val lunar = Lunar.fromYmd(year, 1, 1)
            lunar.year == year && getLeapMonth(year) > 0
        } catch (e: Exception) {
            false
        }
    }

    /**
     * 获取指定年份的闰月月份（0表示无闰月）
     */
    fun getLeapMonth(year: Int): Int {
        return try {
            val lunar = Lunar.fromYmd(year, 1, 1)
            // 遍历检查是否有闰月
            for (m in 1..12) {
                try {
                    Lunar.fromYmd(year, -m, 1)
                    return m
                } catch (e: Exception) {
                    continue
                }
            }
            0
        } catch (e: Exception) {
            0
        }
    }
}
