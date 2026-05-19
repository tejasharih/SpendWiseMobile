package com.tejas.spendwise.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface SpendWiseDao {
    @Query("SELECT * FROM transactions ORDER BY postedAtEpochDay DESC")
    suspend fun getTransactions(): List<TransactionEntity>

    @Query("SELECT * FROM budgets ORDER BY category ASC")
    suspend fun getBudgets(): List<BudgetEntity>

    @Query("SELECT * FROM recurring_bills ORDER BY dueDay ASC")
    suspend fun getRecurringBills(): List<RecurringBillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransactions(transactions: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudgets(budgets: List<BudgetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecurringBills(bills: List<RecurringBillEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImportBatch(batch: ImportBatchEntity)

    @Transaction
    suspend fun persistImport(batch: ImportBatchEntity, transactions: List<TransactionEntity>) {
        insertImportBatch(batch)
        upsertTransactions(transactions)
    }
}
