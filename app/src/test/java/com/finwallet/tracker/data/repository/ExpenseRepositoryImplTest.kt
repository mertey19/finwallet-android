package com.finwallet.tracker.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.finwallet.tracker.data.local.AppDatabase
import com.finwallet.tracker.data.local.CategorySeed
import com.finwallet.tracker.domain.model.Expense
import com.finwallet.tracker.domain.model.PaymentType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ExpenseRepositoryImplTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: ExpenseRepositoryImpl

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        runBlocking {
            CategorySeed.ensureSeeded(db, db.categoryDao())
        }
        repository = ExpenseRepositoryImpl(db, db.expenseDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `insert and observe expense maps category name`() = runBlocking {
        val cat = db.categoryDao().getAll().first { it.name == "Other" }
        val expense = Expense(
            id = 0L,
            amountMinor = 1500L,
            currencyCode = "USD",
            categoryId = cat.id,
            categoryName = "",
            note = null,
            merchant = "Test",
            date = LocalDate.now(),
            paymentType = PaymentType.CARD,
            ocrRawText = null,
            createdAt = 0L,
        )
        val id = repository.upsertExpense(expense)
        val loaded = repository.getExpense(id)
        assertEquals("Test", loaded?.merchant)
        assertEquals(cat.id, loaded?.categoryId)
    }
}
