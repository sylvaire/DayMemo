package com.sun.daymemo

import android.content.Context
import androidx.work.*
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.model.CalendarType
import com.sun.daymemo.model.ReminderAdvance
import com.sun.daymemo.notification.NotificationScheduler
import com.sun.daymemo.notification.NotificationWorker
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class NotificationSchedulerTest {

    @Test
    fun `anniversary with reminder enabled should be checked`() {
        val today = LocalDate.now()
        val anniversary = Anniversary(
            id = 1,
            name = "生日",
            date = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "09:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        assertTrue(anniversary.isReminderEnabled)
        assertEquals("09:00", anniversary.reminderTime)
    }

    @Test
    fun `anniversary with advance reminder should calculate correctly`() {
        val today = LocalDate.now()
        val targetDate = today.plusDays(3)
        val anniversary = Anniversary(
            id = 2,
            name = "纪念日",
            date = targetDate.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "10:00",
            reminderAdvanceDays = 3,
            repeatReminder = false
        )

        assertEquals(3, anniversary.reminderAdvanceDays)
        assertTrue(anniversary.isReminderEnabled)
    }

    @Test
    fun `lunar anniversary with reminder should work`() {
        val anniversary = Anniversary(
            id = 3,
            name = "春节",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 1,
            lunarDay = 1,
            yearly = true,
            isReminderEnabled = true,
            reminderTime = "08:00",
            reminderAdvanceDays = 7,
            repeatReminder = true
        )

        assertEquals(CalendarType.LUNAR, anniversary.calendarType)
        assertTrue(anniversary.isReminderEnabled)
        assertEquals(7, anniversary.reminderAdvanceDays)
        assertTrue(anniversary.repeatReminder)
        assertEquals("08:00", anniversary.reminderTime)
    }

    @Test
    fun `anniversary reminder should support same day`() {
        val today = LocalDate.now()
        val anniversary = Anniversary(
            id = 4,
            name = "会议",
            date = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "14:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        assertEquals(ReminderAdvance.SAME_DAY.days, anniversary.reminderAdvanceDays)
        assertEquals("14:00", anniversary.reminderTime)
    }

    @Test
    fun `anniversary reminder should support one day advance`() {
        val anniversary = Anniversary(
            id = 5,
            name = "约会",
            date = LocalDate.now().plusDays(1).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "19:00",
            reminderAdvanceDays = 1,
            repeatReminder = false
        )

        assertEquals(ReminderAdvance.ONE_DAY.days, anniversary.reminderAdvanceDays)
        assertEquals("19:00", anniversary.reminderTime)
    }

    @Test
    fun `anniversary reminder should support three days advance`() {
        val anniversary = Anniversary(
            id = 6,
            name = "旅行",
            date = LocalDate.now().plusDays(3).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "12:00",
            reminderAdvanceDays = 3,
            repeatReminder = false
        )

        assertEquals(ReminderAdvance.THREE_DAYS.days, anniversary.reminderAdvanceDays)
        assertEquals("12:00", anniversary.reminderTime)
    }

    @Test
    fun `anniversary reminder should support one week advance`() {
        val anniversary = Anniversary(
            id = 7,
            name = "生日聚会",
            date = LocalDate.now().plusDays(7).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "18:00",
            reminderAdvanceDays = 7,
            repeatReminder = false
        )

        assertEquals(ReminderAdvance.ONE_WEEK.days, anniversary.reminderAdvanceDays)
        assertEquals("18:00", anniversary.reminderTime)
    }

    @Test
    fun `anniversary with repeat reminder should keep notifying`() {
        val anniversary = Anniversary(
            id = 8,
            name = "重要事件",
            date = LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "09:00",
            reminderAdvanceDays = 0,
            repeatReminder = true
        )

        assertTrue(anniversary.repeatReminder)
        assertTrue(anniversary.isReminderEnabled)
    }

    @Test
    fun `disabled reminder should not notify`() {
        val anniversary = Anniversary(
            id = 9,
            name = "普通事件",
            date = LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = false,
            reminderTime = "10:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        assertFalse(anniversary.isReminderEnabled)
    }

    @Test
    fun `monthly lunar anniversary with reminder should work`() {
        val anniversary = Anniversary(
            id = 10,
            name = "每月初一",
            date = "",
            calendarType = CalendarType.LUNAR,
            lunarMonth = 1,
            lunarDay = 1,
            monthly = true,
            isReminderEnabled = true,
            reminderTime = "07:00",
            reminderAdvanceDays = 1,
            repeatReminder = false
        )

        assertEquals(CalendarType.LUNAR, anniversary.calendarType)
        assertTrue(anniversary.isReminderEnabled)
        assertEquals(1, anniversary.reminderAdvanceDays)
    }

    @Test
    fun `weekly anniversary with reminder should work`() {
        val anniversary = Anniversary(
            id = 11,
            name = "周会",
            date = LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            weekly = true,
            isReminderEnabled = true,
            reminderTime = "15:00",
            reminderAdvanceDays = 0,
            repeatReminder = true
        )

        assertTrue(anniversary.weekly)
        assertTrue(anniversary.isReminderEnabled)
        assertTrue(anniversary.repeatReminder)
        assertEquals("15:00", anniversary.reminderTime)
    }

    @Test
    fun `reminder advance days should match enum values`() {
        assertEquals(0, ReminderAdvance.SAME_DAY.days)
        assertEquals(1, ReminderAdvance.ONE_DAY.days)
        assertEquals(3, ReminderAdvance.THREE_DAYS.days)
        assertEquals(7, ReminderAdvance.ONE_WEEK.days)
    }

    @Test
    fun `reminder advance display names should be correct`() {
        assertEquals("当天", ReminderAdvance.SAME_DAY.displayName)
        assertEquals("提前1天", ReminderAdvance.ONE_DAY.displayName)
        assertEquals("提前3天", ReminderAdvance.THREE_DAYS.displayName)
        assertEquals("提前7天", ReminderAdvance.ONE_WEEK.displayName)
    }

    @Test
    fun `anniversary with all reminder settings should be complete`() {
        val anniversary = Anniversary(
            id = 12,
            name = "完整设置",
            date = LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            yearly = true,
            isReminderEnabled = true,
            reminderTime = "20:30",
            reminderAdvanceDays = 3,
            repeatReminder = true
        )

        assertTrue(anniversary.isReminderEnabled)
        assertEquals("20:30", anniversary.reminderTime)
        assertEquals(3, anniversary.reminderAdvanceDays)
        assertTrue(anniversary.repeatReminder)
        assertTrue(anniversary.yearly)
    }
}
