package com.sun.daymemo.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sun.daymemo.data.AppDatabase
import com.sun.daymemo.model.CalendarType
import com.sun.daymemo.utils.LunarUtils
import java.time.LocalDate

class NotificationWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            checkAndNotify()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private suspend fun checkAndNotify() {
        val database = AppDatabase.getDatabase(context)
        val dao = database.anniversaryDao()
        val anniversariesWithReminder = dao.getAnniversariesWithReminder()

        val today = LocalDate.now()

        anniversariesWithReminder.forEach { anniversary ->
            val daysRemaining = anniversary.calculateDaysRemaining()
            val shouldNotify = when {
                // 当天提醒
                daysRemaining == 0 -> true
                // 提前提醒
                anniversary.reminderAdvanceDays > 0 && daysRemaining == anniversary.reminderAdvanceDays -> true
                else -> false
            }

            if (shouldNotify) {
                val title = "纪念日提醒"
                val content = when {
                    daysRemaining == 0 -> "今天是 ${anniversary.name}"
                    else -> "${anniversary.name} 还有 $daysRemaining 天"
                }

                NotificationHelper.showNotification(
                    context = context,
                    notificationId = anniversary.id,
                    title = title,
                    content = content
                )
            }
        }
    }
}
