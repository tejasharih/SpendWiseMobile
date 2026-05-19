package com.tejas.spendwise.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tejas.spendwise.domain.Category
import com.tejas.spendwise.domain.Money
import com.tejas.spendwise.domain.RecurringBill
import com.tejas.spendwise.domain.Transaction
import com.tejas.spendwise.domain.TransactionType
import java.time.LocalDate

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val merchant: String,
    val category: String,
    val amountCents: Long,
    val type: String,
    val postedAtEpochDay: Long,
    val account: String,
    val note: String,
    val isRecurring: Boolean,
    val importBatchId: String?,
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val category: String,
    val monthlyLimitCents: Long,
)

@Entity(tableName = "recurring_bills")
data class RecurringBillEntity(
    @PrimaryKey val merchant: String,
    val category: String,
    val amountCents: Long,
    val dueDay: Int,
    val autopayEnabled: Boolean,
)

@Entity(tableName = "import_batches")
data class ImportBatchEntity(
    @PrimaryKey val id: String,
    val sourceName: String,
    val importedAtEpochMillis: Long,
    val rowsRead: Int,
    val rowsInserted: Int,
    val duplicatesSkipped: Int,
)

fun Transaction.toEntity(importBatchId: String? = null): TransactionEntity {
    return TransactionEntity(
        id = id,
        merchant = merchant,
        category = category.name,
        amountCents = amount.cents,
        type = type.name,
        postedAtEpochDay = date.toEpochDay(),
        account = account,
        note = note,
        isRecurring = isRecurring,
        importBatchId = importBatchId,
    )
}

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        merchant = merchant,
        category = Category.valueOf(category),
        amount = Money(amountCents),
        type = TransactionType.valueOf(type),
        date = LocalDate.ofEpochDay(postedAtEpochDay),
        account = account,
        note = note,
        isRecurring = isRecurring,
    )
}

fun RecurringBill.toEntity(): RecurringBillEntity {
    return RecurringBillEntity(
        merchant = merchant,
        category = category.name,
        amountCents = amount.cents,
        dueDay = dueDay,
        autopayEnabled = autopayEnabled,
    )
}
