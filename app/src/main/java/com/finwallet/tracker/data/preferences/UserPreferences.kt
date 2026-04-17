package com.finwallet.tracker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.finwallet.tracker.domain.model.AppSettings
import com.finwallet.tracker.domain.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "finwallet_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val dataStore get() = context.dataStore

    val settings: Flow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            currencyCode = prefs[CURRENCY] ?: "USD",
            themeMode = ThemeMode.valueOf(prefs[THEME] ?: ThemeMode.SYSTEM.name),
            notificationsEnabled = prefs[NOTIF_ENABLED] ?: true,
            weeklyReviewEnabled = prefs[WEEKLY_REVIEW] ?: true,
            dailyLogReminderEnabled = prefs[DAILY_LOG] ?: false,
            weeklyReviewHour = prefs[WEEKLY_HOUR] ?: 9,
            dailyLogHour = prefs[DAILY_HOUR] ?: 20,
            preferUsDateFormat = prefs[US_DATE] ?: false,
            strictReceiptParsing = prefs[STRICT_PARSE] ?: false,
        )
    }

    suspend fun setCurrency(code: String) {
        dataStore.edit { it[CURRENCY] = code.uppercase() }
    }

    suspend fun setTheme(mode: ThemeMode) {
        dataStore.edit { it[THEME] = mode.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[NOTIF_ENABLED] = enabled }
    }

    suspend fun setWeeklyReviewEnabled(enabled: Boolean) {
        dataStore.edit { it[WEEKLY_REVIEW] = enabled }
    }

    suspend fun setDailyLogReminderEnabled(enabled: Boolean) {
        dataStore.edit { it[DAILY_LOG] = enabled }
    }

    suspend fun setWeeklyReviewHour(hour: Int) {
        dataStore.edit { it[WEEKLY_HOUR] = hour.coerceIn(0, 23) }
    }

    suspend fun setDailyLogHour(hour: Int) {
        dataStore.edit { it[DAILY_HOUR] = hour.coerceIn(0, 23) }
    }

    suspend fun setPreferUsDateFormat(prefer: Boolean) {
        dataStore.edit { it[US_DATE] = prefer }
    }

    suspend fun setStrictReceiptParsing(strict: Boolean) {
        dataStore.edit { it[STRICT_PARSE] = strict }
    }

    companion object {
        private val CURRENCY = stringPreferencesKey("currency")
        private val THEME = stringPreferencesKey("theme")
        private val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
        private val WEEKLY_REVIEW = booleanPreferencesKey("weekly_review")
        private val DAILY_LOG = booleanPreferencesKey("daily_log")
        private val WEEKLY_HOUR = intPreferencesKey("weekly_hour")
        private val DAILY_HOUR = intPreferencesKey("daily_hour")
        private val US_DATE = booleanPreferencesKey("us_date")
        private val STRICT_PARSE = booleanPreferencesKey("strict_parse")
    }
}
