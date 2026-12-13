package com.example.worker

import android.Manifest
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
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.repository.HesabRepository
import com.example.data.util.FormatUtils
import java.util.Calendar
import java.util.concurrent.TimeUnit

class HesabReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val repository = HesabRepository(applicationContext)
        val settings = repository.settingsStore.getOnce()

        if (settings.dueNotificationsEnabled) {
            val dueShops = repository.getDueShopsForNotification()
            if (dueShops.isNotEmpty()) {
                val strings = com.example.data.util.stringsForLanguage(settings.languageCode)
                postDueNotification(
                    count = dueShops.size,
                    firstShopName = dueShops.first().first.name,
                    firstAmount = FormatUtils.money(dueShops.first().second, settings.currency),
                    strings = strings
                )
            }
        }

        if (settings.autoDailyBackupEnabled && repository.hasAnyRecordsOnce()) {
            runCatching { repository.createAutoDailyBackupAndPruneOlder() }
        }

        if (settings.googleDriveBackupEnabled && settings.googleDriveEmail.isNotBlank() && repository.hasAnyRecordsOnce()) {
            runCatching { repository.performDailyGoogleDriveBackupIfDue(forceTodayCheck = true) }
        }

        return Result.success()
    }

    private fun postDueNotification(
        count: Int,
        firstShopName: String,
        firstAmount: String,
        strings: com.example.data.util.AppStrings
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                strings.notifChannelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = strings.notifChannelDesc
            }
            nm.createNotificationChannel(channel)
        }

        val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            1001,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = strings.notifDueBody(count, firstShopName, firstAmount)

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_ledger)
            .setColor(0xFF153956.toInt())
            .setContentTitle(strings.notifTitle)
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
        }
    }

    companion object {
        private const val WORK_NAME = "hesab_daily_maintenance_work"
        private const val CHANNEL_ID = "hesab_due_reminders"
        private const val NOTIFICATION_ID = 4201
        private const val DEFAULT_END_OF_DAY_HOUR = 23
        private const val DEFAULT_END_OF_DAY_MINUTE = 30

        fun computeMillisUntilEndOfDay(
            nowMs: Long = System.currentTimeMillis(),
            targetHour: Int = DEFAULT_END_OF_DAY_HOUR,
            targetMinute: Int = DEFAULT_END_OF_DAY_MINUTE
        ): Long {
            val target = Calendar.getInstance().apply {
                timeInMillis = nowMs
                set(Calendar.HOUR_OF_DAY, targetHour)
                set(Calendar.MINUTE, targetMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= nowMs) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }
            return (target.timeInMillis - nowMs).coerceAtLeast(60_000L)
        }

        fun syncSchedule(context: Context, enabled: Boolean) {
            val wm = WorkManager.getInstance(context.applicationContext)
            if (enabled) {
                val delayMs = computeMillisUntilEndOfDay()
                val req = PeriodicWorkRequestBuilder<HesabReminderWorker>(24, TimeUnit.HOURS)
                    .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                    .build()
                wm.enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    req
                )
            } else {
                wm.cancelUniqueWork(WORK_NAME)
            }
        }
    }
}
