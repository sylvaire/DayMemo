package com.sun.daymemo

import com.sun.daymemo.utils.LunarUtils
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class LunarUtilsTest {

    @Test
    fun `gregorianToLunar should convert 2025-01-29 to lunar new year`() {
        // 2025年1月29日是农历2025年正月初一（春节）
        val date = LocalDate.of(2025, 1, 29)
        val lunar = LunarUtils.gregorianToLunar(date)

        assertEquals(2025, lunar.year)
        assertEquals(1, lunar.month)
        assertEquals(1, lunar.day)
        assertFalse(lunar.isLeapMonth)
    }

    @Test
    fun `lunarToGregorian should convert lunar new year 2025 to correct date`() {
        // 农历2025年正月初一应该是公历2025年1月29日
        val gregorian = LunarUtils.lunarToGregorian(1, 1, 2025, false)

        assertEquals(2025, gregorian.year)
        assertEquals(1, gregorian.monthValue)
        assertEquals(29, gregorian.dayOfMonth)
    }

    @Test
    fun `formatLunarDate should format correctly`() {
        assertEquals("正月初一", LunarUtils.formatLunarDate(1, 1, false))
        assertEquals("八月十五", LunarUtils.formatLunarDate(8, 15, false))
        assertEquals("腊月三十", LunarUtils.formatLunarDate(12, 30, false))
        assertEquals("闰正月初一", LunarUtils.formatLunarDate(1, 1, true))
    }

    @Test
    fun `getMonthName should return correct month names`() {
        assertEquals("正月", LunarUtils.getMonthName(1))
        assertEquals("二月", LunarUtils.getMonthName(2))
        assertEquals("冬月", LunarUtils.getMonthName(11))
        assertEquals("腊月", LunarUtils.getMonthName(12))
    }

    @Test
    fun `getDayName should return correct day names`() {
        assertEquals("初一", LunarUtils.getDayName(1))
        assertEquals("初十", LunarUtils.getDayName(10))
        assertEquals("十五", LunarUtils.getDayName(15))
        assertEquals("二十", LunarUtils.getDayName(20))
        assertEquals("三十", LunarUtils.getDayName(30))
    }

    @Test
    fun `getAllMonths should return 12 months`() {
        val months = LunarUtils.getAllMonths()
        assertEquals(12, months.size)
        assertEquals(1 to "正月", months.first())
        assertEquals(12 to "腊月", months.last())
    }

    @Test
    fun `getAllDays should return 30 days`() {
        val days = LunarUtils.getAllDays()
        assertEquals(30, days.size)
        assertEquals(1 to "初一", days.first())
        assertEquals(30 to "三十", days.last())
    }

    @Test
    fun `mid autumn festival should be lunar 8-15`() {
        // 测试中秋节（农历八月十五）的公历日期转换
        val gregorian2025 = LunarUtils.lunarToGregorian(8, 15, 2025, false)

        // 2025年中秋节是10月6日
        assertEquals(2025, gregorian2025.year)
        assertEquals(10, gregorian2025.monthValue)
        assertEquals(6, gregorian2025.dayOfMonth)
    }

    @Test
    fun `dragon boat festival should be lunar 5-5`() {
        // 测试端午节（农历五月初五）
        val gregorian2025 = LunarUtils.lunarToGregorian(5, 5, 2025, false)

        // 2025年端午节是5月31日
        assertEquals(2025, gregorian2025.year)
        assertEquals(5, gregorian2025.monthValue)
        assertEquals(31, gregorian2025.dayOfMonth)
    }
}
