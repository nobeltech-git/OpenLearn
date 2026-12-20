package com.openlearn.app.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.openlearn.app.MainActivity
import com.openlearn.app.R
import com.openlearn.app.data.ProgressStore
import com.openlearn.app.i18n.Strings

/**
 * Runs about once an hour. If the learner has not finished any lesson since the previous run,
 * it posts a "do your lesson now" reminder in the language currently selected in the app.
 */
class ReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : Worker(appContext, params) {

    override fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences(ProgressStore.PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean("onboarded", false) || !prefs.getBoolean("reminders", true)) {
            return Result.success()
        }
        val now = System.currentTimeMillis()
        val lastLesson = prefs.getLong("lastLessonAt", 0L)
        val lastCheck = prefs.getLong("lastReminderCheckAt", 0L)
        prefs.edit().putLong("lastReminderCheckAt", now).apply()

        // A lesson was completed since the previous hourly check: nothing to nag about.
        if (lastLesson > lastCheck) return Result.success()

        val language = prefs.getString("language", "ru") ?: "ru"
        postReminder(applicationContext, language)
        return Result.success()
    }

    private fun postReminder(context: Context, language: String) {
        if (!hasNotificationPermission(context)) return
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return

        val t = Strings(language)
        ensureChannel(context, t)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pending = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_openlearn)
            .setColor(0xFF00A876.toInt())
            .setContentTitle(t.reminderTitle)
            .setContentText(t.reminderText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(t.reminderText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .setContentIntent(pending)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
        try {
            manager.notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission was revoked between the check and notify().
        }
    }

    private fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun ensureChannel(context: Context, t: Strings) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            t.reminderChannelName,
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = t.remindersSettingDesc
            enableVibration(true)
            setShowBadge(true)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "openlearn_reminders"
        const val NOTIFICATION_ID = 1001
    }
}
