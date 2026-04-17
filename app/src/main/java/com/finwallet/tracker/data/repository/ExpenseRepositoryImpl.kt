package com.finwallet.tracker.data.repository

import com.finwallet.tracker.data.local.AppDatabase
import com.finwallet.tracker.data.local.dao.ExpenseDao
import com.finwallet.tracker.data.mapper.toDomain
import com.finwallet.tracker.data.mapper.toEntity
import com.finwallet.tracker.domain.model.Category
import com.finwallet.tracker.domain.model.Expense
import com.finwallet.tracker.domain.model.PaymentType
import com.finwallet.tracker.domain.model.PeriodSummary
import com.finwallet.tracker.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val database: AppDatabase,
    private val expenseDao: ExpenseDao,
) : ExpenseRepository {

    override fun observeCategories(): Flow<List<Category>> =
        database.categoryDao().observeCategories().map { list -> list.map { it.toDomain() } }

    override suspend fun getExpense(id: Long): Expense? {
        val entity = expenseDao.getById(id) ?: return null
        val category = database.categoryDao().getById(entity.categoryId) ?: return null
        return entity.toDomain(category.name)
    }

    override fun observeExpense(id: Long): Flow<Expense?> =
        combine(
            expenseDao.observeById(id),
            database.categoryDao().observeCategories(),
        ) { expense, categories ->
            val map = categories.associateBy { it.id }
            expense?.let { e ->
                val cat = map[e.categoryId] ?: return@combine null
                e.toDomain(cat.name)
            }
        }

    override suspend fun upsertExpense(expense: Expense): Long {
        val entity = expense.toEntity()
        return if (entity.id == 0L) {
            expenseDao.insert(entity)
        } else {
            expenseDao.update(entity)
            entity.id
        }
    }

    override suspend fun deleteExpense(id: Long) {
        expenseDao.deleteById(id)
    }

    override fun observeFilteredExpenses(
        from: LocalDate,
        to: LocalDate,
        categoryId: Long?,
        paymentType: PaymentType?,
    ): Flow<List<Expense>> {
        val fromDay = from.toEpochDay()
        val toDay = to.toEpochDay()
        val cat = categoryId ?: -1L
        val pay = paymentType?.storageKey
        return combine(
            expenseDao.observeFiltered(fromDay, toDay, cat, pay),
            database.categoryDao().observeCategories(),
        ) { expenses, categories ->
            val map = categories.associateBy { it.id }
            expenses.mapNotNull { e ->
                val cat = map[e.categoryId] ?: return@mapNotNull null
                e.toDomain(cat.name)
            }
        }
    }

    override fun observeRecentExpenses(limit: Int): Flow<List<Expense>> =
        combine(
            expenseDao.observeRecent(limit),
            database.categoryDao().observeCategories(),
        ) { expenses, categories ->
            val map = categories.associateBy { it.id }
            expenses.mapNotNull { e ->
                val cat = map[e.categoryId] ?: return@mapNotNull null
                e.toDomain(cat.name)
            }
        }

    override suspend fun periodSummary(
        from: LocalDate,
        to: LocalDate,
        currencyFallback: String,
    ): PeriodSummary {
        val fromDay = from.toEpochDay()
        val toDay = to.toEpochDay()
        val total = expenseDao.sumBetweenDays(fromDay, toDay)
        val count = expenseDao.countBetweenDays(fromDay, toDay)
        return PeriodSummary(
            periodStart = from,
            periodEnd = to,
            totalMinor = total,
            currencyCode = currencyFallback,
            transactionCount = count,
        )
    }

    override suspend fun sumBetween(
        from: LocalDate,
        to: LocalDate,
        categoryId: Long?,
    ): Long {
        val fromDay = from.toEpochDay()
        val toDay = to.toEpochDay()
        val cat = categoryId ?: -1L
        return expenseDao.sumBetweenDaysForCategory(fromDay, toDay, cat)
    }

    override suspend fun categoryTotalsBetween(
        from: LocalDate,
        to: LocalDate,
    ): Map<Long, Long> {
        val rows = expenseDao.sumByCategoryBetweenDays(from.toEpochDay(), to.toEpochDay())
        return rows.associate { it.categoryId to it.total }
    }

    override suspend fun dailyTotalsBetween(
        from: LocalDate,
        to: LocalDate,
    ): List<Pair<LocalDate, Long>> {
        val rows = expenseDao.dailyTotalsBetween(from.toEpochDay(), to.toEpochDay())
        return rows.map { LocalDate.ofEpochDay(it.dateEpochDay) to it.total }
    }

    override suspend fun previousMonthComparison(
        referenceMonthStart: LocalDate,
        currencyFallback: String,
    ): Pair<PeriodSummary, PeriodSummary> {
        val firstDay = referenceMonthStart.with(TemporalAdjusters.firstDayOfMonth())
        val lastDay = referenceMonthStart.with(TemporalAdjusters.lastDayOfMonth())
        val prevFirst = firstDay.minusMonths(1)
        val prevLast = firstDay.minusDays(1)
        val current = periodSummary(firstDay, lastDay, currencyFallback)
        val previous = periodSummary(prevFirst, prevLast, currencyFallback)
        return current to previous
    }
}
