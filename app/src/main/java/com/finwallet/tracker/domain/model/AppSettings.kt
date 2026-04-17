package com.finwallet.tracker.domain.model

data class AppSettings(
    val currencyCode: String,
    val themeMode: ThemeMode,
    val notificationsEnabled: Boolean,
    val weeklyReviewEnabled: Boolean,
    val dailyLogReminderEnabled: Boolean,
    val weeklyReviewHour: Int,
    val dailyLogHour: Int,
    val preferUsDateFormat: Boolean,
    val strictReceiptParsing: Boolean,
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}
