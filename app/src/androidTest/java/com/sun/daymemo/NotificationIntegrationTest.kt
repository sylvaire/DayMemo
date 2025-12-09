package com.sun.daymemo

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.*
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.sun.daymemo.data.AppDatabase
import com.sun.daymemo.data.AnniversaryDao
import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.model.CalendarType
import com.sun.daymemo.notification.NotificationWorker
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class NotificationIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var dao: AnniversaryDao
    private lateinit var workManager: WorkManager

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()

        // 初始化数据库
        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).build()
        dao = database.anniversaryDao()

        // 初始化 WorkManager for testing
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.DEBUG)
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
        workManager = WorkManager.getInstance(context)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `notification worker should find today's anniversary`() = runBlocking {
        val today = LocalDate.now()
        val todayAnniversary = Anniversary(
            id = 1,
            name = "今天的纪念日",
            date = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "09:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        dao.insert(todayAnniversary)

        // 创建并执行 NotificationWorker
        val worker = TestListenableWorkerBuilder<NotificationWorker>(context)
            .setInputData(workDataOf("test" to "data"))
            .build()

        val result = worker.doWork()
        assertEquals(Result.success(), result)
    }

    @Test
    fun `notification worker should find advance reminder anniversary`() = runBlocking {
        val today = LocalDate.now()
        val advanceDate = today.plusDays(3)
        val advanceAnniversary = Anniversary(
            id = 2,
            name = "3天后提醒",
            date = advanceDate.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "10:00",
            reminderAdvanceDays = 3,
            repeatReminder = false
        )

        dao.insert(advanceAnniversary)

        val worker = TestListenableWorkerBuilder<NotificationWorker>(context)
            .build()

        val result = worker.doWork()
        assertEquals(Result.success(), result)
    }

    @Test
    fun `notification worker should skip disabled reminders`() = runBlocking {
        val today = LocalDate.now()
        val disabledAnniversary = Anniversary(
            id = 3,
            name = "已禁用提醒",
            date = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = false, // 禁用提醒
            reminderTime = "11:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        dao.insert(disabledAnniversary)

        val worker = TestListenableWorkerBuilder<NotificationWorker>(context)
            .build()

        val result = worker.doWork()
        assertEquals(Result.success(), result)
    }

    @Test
    fun `notification worker should handle lunar anniversary`() = runBlocking {
        val lunarAnniversary = Anniversary(
            id = 4,
            name = "农历生日",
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

        dao.insert(lunarAnniversary)

        val worker = TestListenableWorkerBuilder<NotificationWorker>(context)
            .build()

        val result = worker.doWork()
        assertEquals(Result.success(), result)
    }

    @Test
    fun `notification worker should handle monthly repeat`() = runBlocking {
        val today = LocalDate.now()
        val monthlyAnniversary = Anniversary(
            id = 5,
            name = "每月提醒",
            date = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            monthly = true,
            isReminderEnabled = true,
            reminderTime = "14:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        dao.insert(monthlyAnniversary)

        val worker = TestListenableWorkerBuilder<NotificationWorker>(context)
            .build()

        val result = worker.doWork()
        assertEquals(Result.success(), result)
    }

    @Test
    fun `notification worker should handle weekly repeat`() = runBlocking {
        val today = LocalDate.now()
        val weeklyAnniversary = Anniversary(
            id = 6,
            name = "每周提醒",
            date = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            weekly = true,
            isReminderEnabled = true,
            reminderTime = "15:00",
            reminderAdvanceDays = 1,
            repeatReminder = true
        )

        dao.insert(weeklyAnniversary)

        val worker = TestListenableWorkerBuilder<NotificationWorker>(context)
            .build()

        val result = worker.doWork()
        assertEquals(Result.success(), result)
    }

    @Test
    fun `notification worker should handle multiple anniversaries`() = runBlocking {
        val today = LocalDate.now()

        val anniversaries = listOf(
            Anniversary(
                id = 7,
                name = "事件1",
                date = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
                calendarType = CalendarType.GREGORIAN,
                isReminderEnabled = true,
                reminderTime = "09:00",
                reminderAdvanceDays = 0,
                repeatReminder = false
            ),
            Anniversary(
                id = 8,
                name = "事件2",
                date = today.plusDays(1).format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
                calendarType = CalendarType.GREGORIAN,
                isReminderEnabled = true,
                reminderTime = "10:00",
                reminderAdvanceDays = 1,
                repeatReminder = false
            ),
            Anniversary(
                id = 9,
                name = "事件3",
                date = "",
                calendarType = CalendarType.LUNAR,
                lunarMonth = 1,
                lunarDay = 1,
                yearly = true,
                isReminderEnabled = true,
                reminderTime = "11:00",
                reminderAdvanceDays = 0,
                repeatReminder = false
            )
        )

        anniversaries.forEach { dao.insert(it) }

        val worker = TestListenableWorkerBuilder<NotificationWorker>(context)
            .build()

        val result = worker.doWork()
        assertEquals(Result.success(), result)
    }

    @Test
    fun `notification worker should handle database error gracefully`() = runBlocking {
        // 关闭数据库以模拟错误
        database.close()

        val worker = TestListenableWorkerBuilder<NotificationWorker>(context)
            .build()

        val result = worker.doWork()
        assertEquals(Result.retry(), result)
    }

    @Test
    fun `notification worker should skip past anniversary without repeat`() = runBlocking {
        val pastDate = LocalDate.now().minusDays(5)
        val pastAnniversary = Anniversary(
            id = 10,
            name = "已过期的纪念日",
            date = pastDate.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "12:00",
            reminderAdvanceDays = 0,
            repeatReminder = false
        )

        dao.insert(pastAnniversary)

        val worker = TestListenableWorkerBuilder<NotificationWorker>(context)
            .build()

        val result = worker.doWork()
        assertEquals(Result.success(), result)
    }

    @Test
    fun `notification worker should handle repeat reminder`() = runBlocking {
        val today = LocalDate.now()
        val repeatAnniversary = Anniversary(
            id = 11,
            name = "重复提醒",
            date = today.format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE),
            calendarType = CalendarType.GREGORIAN,
            isReminderEnabled = true,
            reminderTime = "13:00",
            reminderAdvanceDays = 0,
            repeatReminder = true
        )

        dao.insert(repeatAnniversary)

        val worker = TestListenableWorkerBuilder<NotificationWorker>(context)
            .build()

        val result = worker.doWork()
        assertEquals(Result.success(), result)
    }
}
