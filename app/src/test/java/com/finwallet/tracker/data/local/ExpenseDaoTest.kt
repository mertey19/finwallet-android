package com.finwallet.tracker.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.finwallet.tracker.data.local.entity.ExpenseEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ExpenseDaoTest {

    private lateinit var db: AppDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        runBlocking {
            CategorySeed.ensureSeeded(db, db.categoryDao())
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `sum between days aggregates`() = runBlocking {
        val cat = db.categoryDao().getAll().first()
        val today = java.time.LocalDate.now().toEpochDay()
        db.expenseDao().insert(
            ExpenseEntity(
                amountMinor = 1000L,
                currencyCode = "USD",
                categoryId = cat.id,
                note = null,
                merchant = "m",
                dateEpochDay = today,
                paymentType = "CARD",
                ocrRawText = null,
                createdAt = 1L,
            ),
        )
        val sum = db.expenseDao().sumBetweenDays(today, today)
        assertEquals(1000L, sum)
    }
}
