package com.finwallet.tracker.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finwallet.tracker.data.preferences.UserPreferences
import com.finwallet.tracker.domain.model.AppSettings
import com.finwallet.tracker.domain.model.ThemeMode
import com.finwallet.tracker.work.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = userPreferences.settings
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AppSettings(
                currencyCode = "USD",
                themeMode = ThemeMode.SYSTEM,
                notificationsEnabled = true,
                weeklyReviewEnabled = true,
                dailyLogReminderEnabled = false,
                weeklyReviewHour = 9,
                dailyLogHour = 20,
                preferUsDateFormat = false,
                strictReceiptParsing = false,
            ),
        )

    fun setCurrency(code: String) {
        viewModelScope.launch {
            userPreferences.setCurrency(code)
            reminderScheduler.sync(settings.value.copy(currencyCode = code.uppercase()))
        }
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { userPreferences.setTheme(mode) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setNotificationsEnabled(enabled)
            reminderScheduler.sync(settings.value.copy(notificationsEnabled = enabled))
        }
    }

    fun setWeeklyReview(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setWeeklyReviewEnabled(enabled)
            reminderScheduler.sync(settings.value.copy(weeklyReviewEnabled = enabled))
        }
    }

    fun setDailyLog(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setDailyLogReminderEnabled(enabled)
            reminderScheduler.sync(settings.value.copy(dailyLogReminderEnabled = enabled))
        }
    }

    fun setWeeklyHour(hour: Int) {
        viewModelScope.launch {
            userPreferences.setWeeklyReviewHour(hour)
            reminderScheduler.sync(settings.value.copy(weeklyReviewHour = hour))
        }
    }

    fun setDailyHour(hour: Int) {
        viewModelScope.launch {
            userPreferences.setDailyLogHour(hour)
            reminderScheduler.sync(settings.value.copy(dailyLogHour = hour))
        }
    }

    fun setPreferUsDateFormat(prefer: Boolean) {
        viewModelScope.launch { userPreferences.setPreferUsDateFormat(prefer) }
    }

    fun setStrictParsing(strict: Boolean) {
        viewModelScope.launch { userPreferences.setStrictReceiptParsing(strict) }
    }
}
