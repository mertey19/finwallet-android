package com.finwallet.tracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.finwallet.tracker.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query(
        """
        SELECT * FROM expenses
        WHERE dateEpochDay BETWEEN :fromDay AND :toDay
        AND (:categoryId < 0 OR categoryId = :categoryId)
        AND (:paymentType IS NULL OR paymentType = :paymentType)
        ORDER BY dateEpochDay DESC, createdAt DESC
        """,
    )
    fun observeFiltered(
        fromDay: Long,
        toDay: Long,
        categoryId: Long,
        paymentType: String?,
    ): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ExpenseEntity?

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<ExpenseEntity?>

    @Query(
        """
        SELECT COALESCE(SUM(amountMinor), 0) FROM expenses
        WHERE dateEpochDay BETWEEN :fromDay AND :toDay
        """,
    )
    suspend fun sumBetweenDays(fromDay: Long, toDay: Long): Long

    @Query(
        """
        SELECT COALESCE(SUM(amountMinor), 0) FROM expenses
        WHERE dateEpochDay BETWEEN :fromDay AND :toDay
        AND (:categoryId < 0 OR categoryId = :categoryId)
        """,
    )
    suspend fun sumBetweenDaysForCategory(fromDay: Long, toDay: Long, categoryId: Long): Long

    @Query(
        """
        SELECT categoryId, COALESCE(SUM(amountMinor), 0) as total
        FROM expenses
        WHERE dateEpochDay BETWEEN :fromDay AND :toDay
        GROUP BY categoryId
        """,
    )
    suspend fun sumByCategoryBetweenDays(fromDay: Long, toDay: Long): List<CategoryTotalRow>

    @Query(
        """
        SELECT dateEpochDay, COALESCE(SUM(amountMinor), 0) as total
        FROM expenses
        WHERE dateEpochDay BETWEEN :fromDay AND :toDay
        GROUP BY dateEpochDay
        ORDER BY dateEpochDay ASC
        """,
    )
    suspend fun dailyTotalsBetween(fromDay: Long, toDay: Long): List<DailyTotalRow>

    @Query(
        """
        SELECT COUNT(*) FROM expenses
        WHERE dateEpochDay BETWEEN :fromDay AND :toDay
        """,
    )
    suspend fun countBetweenDays(fromDay: Long, toDay: Long): Int

    @Transaction
    @Query(
        """
        SELECT * FROM expenses
        ORDER BY dateEpochDay DESC, createdAt DESC
        LIMIT :limit
        """,
    )
    fun observeRecent(limit: Int): Flow<List<ExpenseEntity>>

    data class CategoryTotalRow(
        val categoryId: Long,
        val total: Long,
    )

    data class DailyTotalRow(
        val dateEpochDay: Long,
        val total: Long,
    )
}
