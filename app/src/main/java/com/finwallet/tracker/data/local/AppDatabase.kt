package com.finwallet.tracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.finwallet.tracker.data.local.dao.CategoryDao
import com.finwallet.tracker.data.local.dao.ExpenseDao
import com.finwallet.tracker.data.local.entity.CategoryEntity
import com.finwallet.tracker.data.local.entity.ExpenseEntity

@Database(
    entities = [ExpenseEntity::class, CategoryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao
}
