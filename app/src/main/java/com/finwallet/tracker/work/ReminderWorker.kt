package com.finwallet.tracker.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.finwallet.tracker.R
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val type = inputData.getString(KEY_TYPE) ?: return Result.success()
        val title = when (type) {
            TYPE_WEEKLY -> "Weekly budget review"
            TYPE_DAILY -> "Log today’s expenses"
            else -> "FinWallet reminder"
        }
        val text = when (type) {
            TYPE_WEEKLY -> "Review your spending and categories for the past week."
            TYPE_DAILY -> "Take a minute to capture any purchases you missed."
            else -> "Stay on top of your finances."
        }
        showNotification(title, text)
        return Result.success()
    }

    private fun showNotification(title: String, text: String) {
        val channelId = CHANNEL_ID
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "FinWallet reminders",
                NotificationManager.IMPORTANCE_DEFAULT,
            )
            val nm = applicationContext.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(applicationContext)
            .notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    }

    companion object {
        const val KEY_TYPE = "type"
        const val KEY_HOUR = "hour"
        const val TYPE_WEEKLY = "weekly"
        const val TYPE_DAILY = "daily"
        private const val CHANNEL_ID = "finwallet_reminders"
    }
}
