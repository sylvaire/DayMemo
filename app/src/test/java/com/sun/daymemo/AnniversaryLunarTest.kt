package com.sun.daymemo

import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.model.CalendarType
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class AnniversaryLunarTest {

    @Test
    fun `lunar anniversary should calculate days remaining correctly`() {
        // 创建一个农历春节纪念日（每年正月初一）
        val springFestival = Anniversary(
            id = 1,
            name = "春节",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 1,
            lunarDay = 1,
            yearly = true
        )

        // 计算剩余天数应该返回非负值（因为是重复的）
        val daysRemaining = springFestival.calculateDaysRemaining()
        assertTrue("Days remaining should be >= 0 for yearly event", daysRemaining >= 0)
    }

    @Test
    fun `mid autumn festival should be calculated correctly`() {
        // 中秋节（农历八月十五）
        val midAutumn = Anniversary(
            id = 2,
            name = "中秋节",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 8,
            lunarDay = 15,
            yearly = true
        )

        val daysRemaining = midAutumn.calculateDaysRemaining()
        assertTrue("Days remaining should be >= 0 for yearly event", daysRemaining >= 0)
    }

    @Test
    fun `gregorian anniversary should still work`() {
        // 公历纪念日
        val gregorianEvent = Anniversary(
            id = 3,
            name = "新年",
            date = "2025-01-01",
            calendarType = CalendarType.GREGORIAN,
            yearly = true
        )

        val daysRemaining = gregorianEvent.calculateDaysRemaining()
        assertTrue("Days remaining should be >= 0 for yearly event", daysRemaining >= 0)
    }

    @Test
    fun `getFormattedDate should return lunar format for lunar type`() {
        val lunarAnniversary = Anniversary(
            id = 4,
            name = "端午节",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 5,
            lunarDay = 5
        )

        val formatted = lunarAnniversary.getFormattedDate()
        assertEquals("五月初五", formatted)
    }

    @Test
    fun `getFormattedDate should return gregorian format for gregorian type`() {
        val gregorianAnniversary = Anniversary(
            id = 5,
            name = "元旦",
            date = "2025-01-01",
            calendarType = CalendarType.GREGORIAN
        )

        val formatted = gregorianAnniversary.getFormattedDate()
        assertEquals("2025年1月1日", formatted)
    }

    @Test
    fun `leap month should be handled correctly`() {
        // 闰月测试
        val leapMonthAnniversary = Anniversary(
            id = 6,
            name = "闰月纪念日",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 4,
            lunarDay = 15,
            isLeapMonth = true,
            yearly = true
        )

        val formatted = leapMonthAnniversary.getFormattedDate()
        assertEquals("闰四月十五", formatted)
    }

    @Test
    fun `monthly lunar repeat should work`() {
        // 每月农历初一
        val monthlyLunar = Anniversary(
            id = 7,
            name = "农历初一",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 1,
            lunarDay = 1,
            monthly = true
        )

        val daysRemaining = monthlyLunar.calculateDaysRemaining()
        // 每月重复的农历初一，天数应该在0-30之间
        assertTrue("Days remaining should be between 0 and 30", daysRemaining in 0..30)
    }

    @Test
    fun `reminder settings should be stored correctly`() {
        val anniversaryWithReminder = Anniversary(
            id = 8,
            name = "生日提醒",
            date = "2025-06-15",
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "08:00",
            reminderAdvanceDays = 3,
            repeatReminder = true
        )

        assertTrue(anniversaryWithReminder.isReminderEnabled)
        assertEquals("08:00", anniversaryWithReminder.reminderTime)
        assertEquals(3, anniversaryWithReminder.reminderAdvanceDays)
        assertTrue(anniversaryWithReminder.repeatReminder)
    }
}
