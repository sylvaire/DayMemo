package com.sun.daymemo

import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.model.CalendarType
import com.sun.daymemo.utils.LunarUtils
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class LunarAnniversaryReminderTest {

    @Test
    fun `lunar new year should be recognized`() {
        val today = LocalDate.of(2025, 1, 29)
        val lunar = LunarUtils.gregorianToLunar(today)

        assertEquals(2025, lunar.year)
        assertEquals(1, lunar.month)
        assertEquals(1, lunar.day)
        assertFalse(lunar.isLeapMonth)
    }

    @Test
    fun `mid autumn festival should be recognized`() {
        val today = LocalDate.of(2025, 10, 6)
        val lunar = LunarUtils.gregorianToLunar(today)

        assertEquals(8, lunar.month)
        assertEquals(15, lunar.day)
        assertFalse(lunar.isLeapMonth)
    }

    @Test
    fun `lunar anniversary reminder should work for spring festival`() {
        val anniversary = Anniversary(
            id = 1,
            name = "春节",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 1,
            lunarDay = 1,
            yearly = true,
            isReminderEnabled = true,
            reminderTime = "08:00",
            reminderAdvanceDays = 7,
            repeatReminder = false
        )

        assertEquals(CalendarType.LUNAR, anniversary.calendarType)
        assertEquals(1, anniversary.lunarMonth)
        assertEquals(1, anniversary.lunarDay)
        assertTrue(anniversary.yearly)
        assertTrue(anniversary.isReminderEnabled)
        assertEquals("08:00", anniversary.reminderTime)
        assertEquals(7, anniversary.reminderAdvanceDays)
    }

    @Test
    fun `lunar anniversary reminder should work for mid autumn`() {
        val anniversary = Anniversary(
            id = 2,
            name = "中秋节",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 8,
            lunarDay = 15,
            yearly = true,
            isReminderEnabled = true,
            reminderTime = "18:00",
            reminderAdvanceDays = 3,
            repeatReminder = false
        )

        assertEquals(CalendarType.LUNAR, anniversary.calendarType)
        assertEquals(8, anniversary.lunarMonth)
        assertEquals(15, anniversary.lunarDay)
        assertTrue(anniversary.isReminderEnabled)
        assertEquals("18:00", anniversary.reminderTime)
        assertEquals(3, anniversary.reminderAdvanceDays)
    }

    @Test
    fun `lunar anniversary reminder should support leap month`() {
        val anniversary = Anniversary(
            id = 3,
            name = "闰月节日",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 4,
            lunarDay = 15,
            isLeapMonth = true,
            yearly = true,
            isReminderEnabled = true,
            reminderTime = "10:00",
            reminderAdvanceDays = 1,
            repeatReminder = false
        )

        assertTrue(anniversary.isLeapMonth)
        assertEquals(4, anniversary.lunarMonth)
        assertEquals(15, anniversary.lunarDay)
        assertTrue(anniversary.isReminderEnabled)
    }

    @Test
    fun `lunar monthly anniversary should work`() {
        val anniversary = Anniversary(
            id = 4,
            name = "每月初一",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 1,
            lunarDay = 1,
            monthly = true,
            isReminderEnabled = true,
            reminderTime = "09:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        assertEquals(CalendarType.LUNAR, anniversary.calendarType)
        assertTrue(anniversary.monthly)
        assertTrue(anniversary.isReminderEnabled)
        assertEquals(1, anniversary.lunarMonth)
        assertEquals(1, anniversary.lunarDay)
    }

    @Test
    fun `lunar anniversary should calculate days remaining correctly`() {
        val anniversary = Anniversary(
            id = 5,
            name = "春节",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 1,
            lunarDay = 1,
            yearly = true,
            isReminderEnabled = true,
            reminderTime = "08:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        val daysRemaining = anniversary.calculateDaysRemaining()
        // 应该返回非负值（重复事件）
        assertTrue("Days remaining should be >= 0", daysRemaining >= 0)
        assertTrue("Days remaining should be reasonable (< 400)", daysRemaining < 400)
    }

    @Test
    fun `lunar anniversary formatted date should be correct`() {
        val anniversary = Anniversary(
            id = 6,
            name = "春节",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 1,
            lunarDay = 1,
            yearly = true,
            isReminderEnabled = false,
            reminderTime = "08:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        val formatted = anniversary.getFormattedDate()
        assertEquals("正月初一", formatted)
    }

    @Test
    fun `lunar anniversary with different months should format correctly`() {
        val testCases = listOf(
            Triple(1, 15, "正月十五"),
            Triple(5, 5, "五月初五"),
            Triple(8, 15, "八月十五"),
            Triple(12, 30, "腊月三十")
        )

        testCases.forEach { (month, day, expected) ->
            val anniversary = Anniversary(
                id = 100,
                name = "测试",
                date = "",
                calendarType = CalendarType.LUNAR,
                lunarMonth = month,
                lunarDay = day,
                yearly = true,
                isReminderEnabled = false,
                reminderTime = "08:00",
                reminderAdvanceDays = 0,
                repeatReminder = false
            )

            val formatted = anniversary.getFormattedDate()
            assertEquals("农历$month-$day 应该格式化为: $expected", expected, formatted)
        }
    }

    @Test
    fun `leap month lunar anniversary should format correctly`() {
        val anniversary = Anniversary(
            id = 7,
            name = "闰月节日",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 4,
            lunarDay = 15,
            isLeapMonth = true,
            yearly = true,
            isReminderEnabled = false,
            reminderTime = "08:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        val formatted = anniversary.getFormattedDate()
        assertEquals("闰四月十五", formatted)
    }

    @Test
    fun `lunar anniversary should support all advance reminder options`() {
        val advanceDays = listOf(0, 1, 3, 7)

        advanceDays.forEach { days ->
            val anniversary = Anniversary(
                id = 100 + days,
                name = "提前${days}天提醒",
                date = "",
                calendarType = CalendarType.LUNAR,
                lunarMonth = 1,
                lunarDay = 1,
                yearly = true,
                isReminderEnabled = true,
                reminderTime = "09:00",
                reminderAdvanceDays = days,
                repeatReminder = false
            )

            assertEquals(days, anniversary.reminderAdvanceDays)
            assertTrue(anniversary.isReminderEnabled)
        }
    }

    @Test
    fun `lunar anniversary should support repeat reminder`() {
        val anniversary = Anniversary(
            id = 8,
            name = "重复农历提醒",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 1,
            lunarDay = 1,
            yearly = true,
            isReminderEnabled = true,
            reminderTime = "07:00",
            reminderAdvanceDays = 0,
            repeatReminder = true
        )

        assertTrue(anniversary.repeatReminder)
        assertTrue(anniversary.isReminderEnabled)
        assertEquals("07:00", anniversary.reminderTime)
    }

    @Test
    fun `mixed calendar types in list should work correctly`() {
        val anniversaries = listOf(
            Anniversary(
                id = 1,
                name = "公历生日",
                date = LocalDate.now().plusDays(10).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
                calendarType = CalendarType.GREGORIAN,
                yearly = true,
                isReminderEnabled = true,
                reminderTime = "08:00",
                reminderAdvanceDays = 1,
                repeatReminder = false
            ),
            Anniversary(
                id = 2,
                name = "春节",
                date = "",
                calendarType = CalendarType.LUNAR,
                lunarMonth = 1,
                lunarDay = 1,
                yearly = true,
                isReminderEnabled = true,
                reminderTime = "08:00",
                reminderAdvanceDays = 7,
                repeatReminder = false
            )
        )

        assertEquals(CalendarType.GREGORIAN, anniversaries[0].calendarType)
        assertEquals(CalendarType.LUNAR, anniversaries[1].calendarType)
        assertTrue(anniversaries.all { it.isReminderEnabled })
    }
}
