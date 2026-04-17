package com.finwallet.tracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    indices = [
        Index("categoryId"),
        Index("dateEpochDay"),
        Index(value = ["createdAt"]),
    ],
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val amountMinor: Long,
    val currencyCode: String,
    val categoryId: Long,
    val note: String?,
    val merchant: String?,
    val dateEpochDay: Long,
    val paymentType: String,
    val ocrRawText: String?,
    val createdAt: Long,
)
