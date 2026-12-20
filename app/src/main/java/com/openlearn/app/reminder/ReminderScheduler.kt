package com.openlearn.app.reminder

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** Schedules (or cancels) the hourly lesson reminder. */
object ReminderScheduler {
    private const val UNIQUE_NAME = "openlearn_hourly_reminder"
    private const val HOUR_MS = 60 * 60 * 1000L

    fun sync(context: Context, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context)
        if (!enabled) {
            workManager.cancelUniqueWork(UNIQUE_NAME)
            return
        }
        // First run lands on the next full hour, then repeats every hour.
        val now = System.currentTimeMillis()
        val delay = (HOUR_MS - (now % HOUR_MS)).coerceIn(1_000L, HOUR_MS)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setBackoffCriteria(BackoffPolicy.LINEAR, 15, TimeUnit.MINUTES)
            .addTag(UNIQUE_NAME)
            .build()
        workManager.enqueueUniquePeriodicWork(UNIQUE_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }
}
