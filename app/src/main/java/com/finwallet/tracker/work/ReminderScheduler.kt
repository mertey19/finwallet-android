package com.finwallet.tracker.work

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.finwallet.tracker.domain.model.AppSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    fun sync(settings: AppSettings) {
        val wm = WorkManager.getInstance(context)
        wm.cancelUniqueWork(WEEKLY_WORK)
        wm.cancelUniqueWork(DAILY_WORK)

        if (!settings.notificationsEnabled) return

        if (settings.weeklyReviewEnabled) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(7, TimeUnit.DAYS)
                .setInputData(
                    workDataOf(
                        ReminderWorker.KEY_TYPE to ReminderWorker.TYPE_WEEKLY,
                        ReminderWorker.KEY_HOUR to settings.weeklyReviewHour,
                    ),
                )
                .build()
            wm.enqueueUniquePeriodicWork(
                WEEKLY_WORK,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }

        if (settings.dailyLogReminderEnabled) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                .setInputData(
                    workDataOf(
                        ReminderWorker.KEY_TYPE to ReminderWorker.TYPE_DAILY,
                        ReminderWorker.KEY_HOUR to settings.dailyLogHour,
                    ),
                )
                .build()
            wm.enqueueUniquePeriodicWork(
                DAILY_WORK,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }
    }

    companion object {
        private const val WEEKLY_WORK = "finwallet_weekly_review"
        private const val DAILY_WORK = "finwallet_daily_log"
    }
}
