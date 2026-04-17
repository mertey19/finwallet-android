package com.finwallet.tracker.data.mapper

import com.finwallet.tracker.data.local.entity.CategoryEntity
import com.finwallet.tracker.data.local.entity.ExpenseEntity
import com.finwallet.tracker.domain.model.Category
import com.finwallet.tracker.domain.model.Expense
import com.finwallet.tracker.domain.model.PaymentType
import java.time.LocalDate

fun ExpenseEntity.toDomain(categoryName: String): Expense = Expense(
    id = id,
    amountMinor = amountMinor,
    currencyCode = currencyCode,
    categoryId = categoryId,
    categoryName = categoryName,
    note = note,
    merchant = merchant,
    date = LocalDate.ofEpochDay(dateEpochDay),
    paymentType = PaymentType.fromStorage(paymentType),
    ocrRawText = ocrRawText,
    createdAt = createdAt,
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    colorArgb = colorArgb,
    iconName = iconName,
)

fun Expense.toEntity(): ExpenseEntity {
    val now = System.currentTimeMillis()
    return ExpenseEntity(
        id = id,
        amountMinor = amountMinor,
        currencyCode = currencyCode,
        categoryId = categoryId,
        note = note,
        merchant = merchant,
        dateEpochDay = date.toEpochDay(),
        paymentType = paymentType.storageKey,
        ocrRawText = ocrRawText,
        createdAt = if (id == 0L) now else createdAt,
    )
}

fun localDateToEpochDay(date: LocalDate): Long = date.toEpochDay()
