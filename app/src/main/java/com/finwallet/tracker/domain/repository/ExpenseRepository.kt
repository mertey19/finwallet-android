package com.finwallet.tracker.domain.repository

import com.finwallet.tracker.domain.model.Category
import com.finwallet.tracker.domain.model.Expense
import com.finwallet.tracker.domain.model.PaymentType
import com.finwallet.tracker.domain.model.PeriodSummary
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ExpenseRepository {

    fun observeCategories(): Flow<List<Category>>

    suspend fun getExpense(id: Long): Expense?

    fun observeExpense(id: Long): Flow<Expense?>

    suspend fun upsertExpense(expense: Expense): Long

    suspend fun deleteExpense(id: Long)

    fun observeFilteredExpenses(
        from: LocalDate,
        to: LocalDate,
        categoryId: Long?,
        paymentType: PaymentType?,
    ): Flow<List<Expense>>

    fun observeRecentExpenses(limit: Int): Flow<List<Expense>>

    suspend fun periodSummary(
        from: LocalDate,
        to: LocalDate,
        currencyFallback: String,
    ): PeriodSummary

    suspend fun sumBetween(
        from: LocalDate,
        to: LocalDate,
        categoryId: Long?,
    ): Long

    suspend fun categoryTotalsBetween(
        from: LocalDate,
        to: LocalDate,
    ): Map<Long, Long>

    suspend fun dailyTotalsBetween(
        from: LocalDate,
        to: LocalDate,
    ): List<Pair<LocalDate, Long>>

    suspend fun previousMonthComparison(
        referenceMonthStart: LocalDate,
        currencyFallback: String,
    ): Pair<PeriodSummary, PeriodSummary>
}
