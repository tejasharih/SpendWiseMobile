package com.tejas.spendwise.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        TransactionEntity::class,
        BudgetEntity::class,
        RecurringBillEntity::class,
        ImportBatchEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class SpendWiseDatabase : RoomDatabase() {
    abstract fun spendWiseDao(): SpendWiseDao
}
