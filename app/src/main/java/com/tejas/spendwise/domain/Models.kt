package com.tejas.spendwise.domain

import java.time.LocalDate

enum class TransactionType { Income, Expense, Transfer }

enum class Category(val label: String) {
    Income("Income"),
    Rent("Rent"),
    Groceries("Groceries"),
    Dining("Dining"),
    Transit("Transit"),
    Entertainment("Entertainment"),
    Fitness("Fitness"),
    Shopping("Shopping"),
    Utilities("Utilities"),
    Savings("Savings"),
    Transfer("Transfer")
}

data class Money(val cents: Long) {
    operator fun plus(other: Money) = Money(cents + other.cents)
    operator fun minus(other: Money) = Money(cents - other.cents)
    operator fun unaryMinus() = Money(-cents)

    fun format(): String {
        val sign = if (cents < 0) "-" else ""
        val absolute = kotlin.math.abs(cents)
        return "$sign$${absolute / 100}.${(absolute % 100).toString().padStart(2, '0')}"
    }
}

data class Transaction(
    val id: String,
    val merchant: String,
    val category: Category,
    val amount: Money,
    val type: TransactionType,
    val date: LocalDate,
    val account: String,
    val note: String = "",
    val isRecurring: Boolean = false,
)

data class Budget(
    val category: Category,
    val monthlyLimit: Money,
)

data class RecurringBill(
    val merchant: String,
    val category: Category,
    val amount: Money,
    val dueDay: Int,
    val autopayEnabled: Boolean,
)

data class CategorySpend(
    val category: Category,
    val spent: Money,
    val limit: Money,
) {
    val progress: Float = if (limit.cents == 0L) 0f else spent.cents.toFloat() / limit.cents
    val remaining: Money = limit - spent
}

data class Insight(
    val title: String,
    val body: String,
    val severity: Severity,
)

enum class Severity { Positive, Warning, Critical }

data class SpendWiseState(
    val month: String,
    val cashFlow: Money,
    val income: Money,
    val expenses: Money,
    val savingsRate: Float,
    val runwayDays: Int,
    val safeToSpend: Money,
    val budgetHealth: List<CategorySpend>,
    val transactions: List<Transaction>,
    val recurringBills: List<RecurringBill>,
    val insights: List<Insight>,
    val importSummary: String? = null,
)
