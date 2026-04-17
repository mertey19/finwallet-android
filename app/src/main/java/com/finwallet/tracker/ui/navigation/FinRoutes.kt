package com.finwallet.tracker.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object DashboardRoute

@Serializable
data object AddExpenseRoute

@Serializable
data object ScanReceiptRoute

@Serializable
data object HistoryRoute

@Serializable
data object AnalyticsRoute

@Serializable
data object SettingsRoute

@Serializable
data class ExpenseDetailRoute(val expenseId: Long)
