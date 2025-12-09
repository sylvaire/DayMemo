package com.sun.daymemo.notification

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object NotificationScheduler {
    private const val WORK_NAME = "anniversary_notification_work"
    private const val REPEAT_WORK_NAME = "anniversary_repeat_notification_work"

    /**
     * 初始化每日检查任务
     * 每天早上检查是否有需要提醒的纪念日
     */
    fun scheduleDailyCheck(context: Context) {
        // 创建通知渠道
        NotificationHelper.createNotificationChannel(context)

        // 计算到明天早上9点的延迟时间
        val currentTime = Calendar.getInstance()
        val targetTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(currentTime)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val initialDelay = targetTime.timeInMillis - currentTime.timeInMillis

        val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    /**
     * 安排重复提醒（每2小时）
     */
    fun scheduleRepeatReminder(context: Context) {
        val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(
            2, TimeUnit.HOURS
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            REPEAT_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    /**
     * 取消所有通知任务
     */
    fun cancelAllWork(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        WorkManager.getInstance(context).cancelUniqueWork(REPEAT_WORK_NAME)
    }

    /**
     * 立即触发一次检查
     */
    fun triggerImmediateCheck(context: Context) {
        val workRequest = androidx.work.OneTimeWorkRequestBuilder<NotificationWorker>()
            .build()
        WorkManager.getInstance(context).enqueue(workRequest)
    }
}
