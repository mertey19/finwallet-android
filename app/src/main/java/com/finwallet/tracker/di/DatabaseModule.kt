package com.finwallet.tracker.di

import android.content.Context
import androidx.room.Room
import com.finwallet.tracker.data.local.AppDatabase
import com.finwallet.tracker.data.local.CategorySeed
import com.finwallet.tracker.data.local.dao.CategoryDao
import com.finwallet.tracker.data.local.dao.ExpenseDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        val db = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "finwallet.db",
        )
            .fallbackToDestructiveMigration()
            .build()
        runBlocking(Dispatchers.IO) {
            CategorySeed.ensureSeeded(db, db.categoryDao())
        }
        return db
    }

    @Provides
    fun provideExpenseDao(db: AppDatabase): ExpenseDao = db.expenseDao()

    @Provides
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()
}
