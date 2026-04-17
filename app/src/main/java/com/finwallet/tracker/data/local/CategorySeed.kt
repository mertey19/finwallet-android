package com.finwallet.tracker.data.local

import androidx.room.withTransaction
import com.finwallet.tracker.data.local.dao.CategoryDao
import com.finwallet.tracker.data.local.entity.CategoryEntity

object CategorySeed {

    private val seeds: List<CategoryEntity>
        get() = listOf(
            CategoryEntity(
                name = "Food & Dining",
                colorArgb = 0xFFE57373,
                iconName = "restaurant",
                isSystem = true,
            ),
            CategoryEntity(
                name = "Transport",
                colorArgb = 0xFF64B5F6,
                iconName = "directions_car",
                isSystem = true,
            ),
            CategoryEntity(
                name = "Shopping",
                colorArgb = 0xFFBA68C8,
                iconName = "shopping_bag",
                isSystem = true,
            ),
            CategoryEntity(
                name = "Bills & Utilities",
                colorArgb = 0xFFFFB74D,
                iconName = "receipt_long",
                isSystem = true,
            ),
            CategoryEntity(
                name = "Health",
                colorArgb = 0xFF81C784,
                iconName = "favorite",
                isSystem = true,
            ),
            CategoryEntity(
                name = "Entertainment",
                colorArgb = 0xFF4DD0E1,
                iconName = "movie",
                isSystem = true,
            ),
            CategoryEntity(
                name = "Travel",
                colorArgb = 0xFF9575CD,
                iconName = "flight",
                isSystem = true,
            ),
            CategoryEntity(
                name = "Other",
                colorArgb = 0xFF90A4AE,
                iconName = "category",
                isSystem = true,
            ),
        )

    suspend fun ensureSeeded(database: AppDatabase, categoryDao: CategoryDao) {
        database.withTransaction {
            val existing = categoryDao.getAll()
            if (existing.isNotEmpty()) return@withTransaction
            seeds.forEach { entity ->
                categoryDao.insert(entity)
            }
        }
    }
}
