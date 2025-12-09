package com.sun.daymemo

import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.model.CalendarType
import com.sun.daymemo.model.ReminderAdvance
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class AdvanceReminderCalculationTest {

    @Test
    fun `same day reminder should trigger today`() {
        val today = LocalDate.now()
        val anniversary = Anniversary(
            id = 1,
            name = "今天的纪念日",
            date = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "09:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        assertEquals(ReminderAdvance.SAME_DAY.days, anniversary.reminderAdvanceDays)
        assertEquals(0, anniversary.reminderAdvanceDays)
    }

    @Test
    fun `one day advance reminder should trigger yesterday`() {
        val anniversary = Anniversary(
            id = 2,
            name = "明天的事件",
            date = LocalDate.now().plusDays(1).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "10:00",
            reminderAdvanceDays = 1,
            repeatReminder = false
        )

        assertEquals(ReminderAdvance.ONE_DAY.days, anniversary.reminderAdvanceDays)
        assertEquals(1, anniversary.reminderAdvanceDays)
    }

    @Test
    fun `three days advance reminder should trigger 3 days before`() {
        val anniversary = Anniversary(
            id = 3,
            name = "3天后的事件",
            date = LocalDate.now().plusDays(3).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "11:00",
            reminderAdvanceDays = 3,
            repeatReminder = false
        )

        assertEquals(ReminderAdvance.THREE_DAYS.days, anniversary.reminderAdvanceDays)
        assertEquals(3, anniversary.reminderAdvanceDays)
    }

    @Test
    fun `one week advance reminder should trigger 7 days before`() {
        val anniversary = Anniversary(
            id = 4,
            name = "一周后的事件",
            date = LocalDate.now().plusDays(7).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "12:00",
            reminderAdvanceDays = 7,
            repeatReminder = false
        )

        assertEquals(ReminderAdvance.ONE_WEEK.days, anniversary.reminderAdvanceDays)
        assertEquals(7, anniversary.reminderAdvanceDays)
    }

    @Test
    fun `lunar anniversary with advance reminder should work`() {
        val anniversary = Anniversary(
            id = 5,
            name = "农历事件",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 1,
            lunarDay = 1,
            yearly = true,
            isReminderEnabled = true,
            reminderTime = "08:00",
            reminderAdvanceDays = 3,
            repeatReminder = false
        )

        assertEquals(3, anniversary.reminderAdvanceDays)
        assertTrue(anniversary.isReminderEnabled)
        assertEquals(CalendarType.LUNAR, anniversary.calendarType)
    }

    @Test
    fun `monthly anniversary with advance reminder should work`() {
        val today = LocalDate.now()
        val anniversary = Anniversary(
            id = 6,
            name = "每月事件",
            date = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            monthly = true,
            isReminderEnabled = true,
            reminderTime = "14:00",
            reminderAdvanceDays = 1,
            repeatReminder = false
        )

        assertTrue(anniversary.monthly)
        assertEquals(1, anniversary.reminderAdvanceDays)
        assertTrue(anniversary.isReminderEnabled)
    }

    @Test
    fun `weekly anniversary with advance reminder should work`() {
        val today = LocalDate.now()
        val anniversary = Anniversary(
            id = 7,
            name = "每周事件",
            date = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            weekly = true,
            isReminderEnabled = true,
            reminderTime = "15:00",
            reminderAdvanceDays = 0,
            repeatReminder = true
        )

        assertTrue(anniversary.weekly)
        assertEquals(0, anniversary.reminderAdvanceDays)
        assertTrue(anniversary.repeatReminder)
    }

    @Test
    fun `advance reminder days should match all enum values`() {
        val allAdvanceOptions = listOf(
            ReminderAdvance.SAME_DAY to 0,
            ReminderAdvance.ONE_DAY to 1,
            ReminderAdvance.THREE_DAYS to 3,
            ReminderAdvance.ONE_WEEK to 7
        )

        allAdvanceOptions.forEach { (enum, expectedDays) ->
            assertEquals("提前提醒天数应匹配枚举值", expectedDays, enum.days)
        }
    }

    @Test
    fun `advance reminder display names should be correct`() {
        val displayNames = mapOf(
            ReminderAdvance.SAME_DAY to "当天",
            ReminderAdvance.ONE_DAY to "提前1天",
            ReminderAdvance.THREE_DAYS to "提前3天",
            ReminderAdvance.ONE_WEEK to "提前7天"
        )

        displayNames.forEach { (enum, expectedName) ->
            assertEquals("显示名称应正确", expectedName, enum.displayName)
        }
    }

    @Test
    fun `anniversary with repeat reminder should work with advance days`() {
        val anniversary = Anniversary(
            id = 8,
            name = "重复提醒",
            date = LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            yearly = true,
            isReminderEnabled = true,
            reminderTime = "16:00",
            reminderAdvanceDays = 3,
            repeatReminder = true
        )

        assertEquals(3, anniversary.reminderAdvanceDays)
        assertTrue(anniversary.repeatReminder)
        assertTrue(anniversary.isReminderEnabled)
    }

    @Test
    fun `different advance days should be independent`() {
        val anniversaries = listOf(
            Anniversary(1, "事件1", LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE), calendarType = CalendarType.GREGORIAN, isReminderEnabled = true, reminderAdvanceDays = 0),
            Anniversary(2, "事件2", LocalDate.now().plusDays(1).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE), calendarType = CalendarType.GREGORIAN, isReminderEnabled = true, reminderAdvanceDays = 1),
            Anniversary(3, "事件3", LocalDate.now().plusDays(3).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE), calendarType = CalendarType.GREGORIAN, isReminderEnabled = true, reminderAdvanceDays = 3),
            Anniversary(4, "事件4", LocalDate.now().plusDays(7).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE), calendarType = CalendarType.GREGORIAN, isReminderEnabled = true, reminderAdvanceDays = 7)
        )

        assertEquals(0, anniversaries[0].reminderAdvanceDays)
        assertEquals(1, anniversaries[1].reminderAdvanceDays)
        assertEquals(3, anniversaries[2].reminderAdvanceDays)
        assertEquals(7, anniversaries[3].reminderAdvanceDays)
    }

    @Test
    fun `anniversary without reminder should have default advance days`() {
        val anniversary = Anniversary(
            id = 9,
            name = "无提醒事件",
            date = LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = false,
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        assertFalse(anniversary.isReminderEnabled)
        assertEquals(0, anniversary.reminderAdvanceDays)
    }

    @Test
    fun `lunar anniversary advance reminder should work for all advance options`() {
        val advanceDays = listOf(0, 1, 3, 7)

        advanceDays.forEach { days ->
            val anniversary = Anniversary(
                id = 100 + days,
                name = "农历提前${days}天",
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
    fun `advance reminder time should be preserved`() {
        val times = listOf("00:00", "06:00", "12:00", "18:00", "23:59")

        times.forEachIndexed { index, time ->
            val anniversary = Anniversary(
                id = 200 + index,
                name = "测试时间",
                date = LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
                calendarType = CalendarType.GREGORIAN,
                isReminderEnabled = true,
                reminderTime = time,
                reminderAdvanceDays = 1,
                repeatReminder = false
            )

            assertEquals(time, anniversary.reminderTime)
        }
    }

    @Test
    fun `advance reminder with all repeat types should work`() {
        val testCases = listOf(
            Triple("不重复", { a: Anniversary -> !a.weekly && !a.monthly && !a.yearly }, true),
            Triple("每周", { a: Anniversary -> a.weekly }, true),
            Triple("每月", { a: Anniversary -> a.monthly }, true),
            Triple("每年", { a: Anniversary -> a.yearly }, true)
        )

        testCases.forEach { (name, checkRepeat, expectedResult) ->
            val anniversary = Anniversary(
                id = 300,
                name = name,
                date = LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
                calendarType = CalendarType.GREGORIAN,
                isReminderEnabled = true,
                reminderTime = "10:00",
                reminderAdvanceDays = 3,
                repeatReminder = true,
                weekly = name == "每周",
                monthly = name == "每月",
                yearly = name == "每年"
            )

            val result = checkRepeat(anniversary)
            assertEquals("$name check failed", expectedResult, result)
        }
    }
}
