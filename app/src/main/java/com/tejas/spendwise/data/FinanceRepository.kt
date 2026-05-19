package com.tejas.spendwise.data

import com.tejas.spendwise.domain.Budget
import com.tejas.spendwise.domain.Category
import com.tejas.spendwise.domain.CategorySpend
import com.tejas.spendwise.domain.CsvTransactionParser
import com.tejas.spendwise.domain.ForecastEngine
import com.tejas.spendwise.domain.Insight
import com.tejas.spendwise.domain.MerchantClassifier
import com.tejas.spendwise.domain.Money
import com.tejas.spendwise.domain.RawTransactionRow
import com.tejas.spendwise.domain.RecurringBill
import com.tejas.spendwise.domain.Severity
import com.tejas.spendwise.domain.SpendWiseState
import com.tejas.spendwise.domain.Transaction
import com.tejas.spendwise.domain.TransactionType
import com.tejas.spendwise.domain.TransferMatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class FinanceRepository {
    private val transactions = seedTransactions().toMutableList()
    private val parser = CsvTransactionParser()
    private val classifier = MerchantClassifier()
    private val forecastEngine = ForecastEngine()
    private val transferMatcher = TransferMatcher()
    private val budgets = listOf(
        Budget(Category.Groceries, Money(42_000)),
        Budget(Category.Dining, Money(28_000)),
        Budget(Category.Transit, Money(16_000)),
        Budget(Category.Entertainment, Money(18_000)),
        Budget(Category.Fitness, Money(9_000)),
        Budget(Category.Shopping, Money(22_000)),
    )
    private val bills = listOf(
        RecurringBill("Rent", Category.Rent, Money(148_000), 1, true),
        RecurringBill("Spotify", Category.Entertainment, Money(1_199), 12, true),
        RecurringBill("Gym", Category.Fitness, Money(3_200), 18, false),
        RecurringBill("Utilities", Category.Utilities, Money(9_600), 22, true),
    )

    private val state = MutableStateFlow(buildState())

    fun observe(): Flow<SpendWiseState> = state

    fun importSampleCsv() {
        val before = transactions.size
        val rows = parser.parse(sampleDiscoverCsv, "Discover")
        val imported = rows.mapIndexed { index, row -> row.toTransaction("import-$before-$index") }
        val existingIds = transactions.map { "${it.merchant}-${it.amount.cents}-${it.date}-${it.account}" }.toSet()
        val deduped = imported.filterNot { "${it.merchant}-${it.amount.cents}-${it.date}-${it.account}" in existingIds }
        transactions += deduped
        val matches = transferMatcher.match(transactions)
        state.value = buildState(
            importSummary = "Imported ${deduped.size} new rows from Discover preview; ${matches.size} transfer pair matched.",
        )
    }

    private fun buildState(importSummary: String? = null): SpendWiseState {
        val income = transactions
            .filter { it.type == TransactionType.Income }
            .fold(Money(0)) { total, item -> total + item.amount }
        val expenses = transactions
            .filter { it.type == TransactionType.Expense }
            .fold(Money(0)) { total, item -> total + item.amount }
        val budgetHealth = budgets.map { budget ->
            val spent = transactions
                .filter { it.type == TransactionType.Expense && it.category == budget.category }
                .fold(Money(0)) { total, item -> total + item.amount }
            CategorySpend(budget.category, spent, budget.monthlyLimit)
        }.sortedByDescending { it.progress }
        val cashFlow = income - expenses
        val month = LocalDate.now().month.getDisplayName(TextStyle.FULL, Locale.US)
        val safeToSpend = forecastEngine.safeToSpend(
            income = income,
            expenses = expenses,
            upcomingBills = bills,
            savingsTarget = Money(35_000),
        )
        return SpendWiseState(
            month = month,
            cashFlow = cashFlow,
            income = income,
            expenses = expenses,
            savingsRate = if (income.cents == 0L) 0f else cashFlow.cents.toFloat() / income.cents,
            runwayDays = estimateRunwayDays(cashFlow, bills),
            safeToSpend = safeToSpend,
            budgetHealth = budgetHealth,
            transactions = transactions.sortedByDescending { it.date },
            recurringBills = bills,
            insights = buildInsights(budgetHealth, cashFlow, safeToSpend),
            importSummary = importSummary,
        )
    }

    private fun estimateRunwayDays(cashFlow: Money, bills: List<RecurringBill>): Int {
        val fixedMonthly = bills.fold(0L) { total, bill -> total + bill.amount.cents }
        val dailyBurn = (fixedMonthly / 30).coerceAtLeast(1)
        return (cashFlow.cents / dailyBurn).toInt().coerceAtLeast(0)
    }

    private fun buildInsights(budgetHealth: List<CategorySpend>, cashFlow: Money, safeToSpend: Money): List<Insight> {
        val topRisk = budgetHealth.firstOrNull()
        return buildList {
            if (topRisk != null && topRisk.progress > 0.85f) {
                add(
                    Insight(
                        title = "${topRisk.category.label} is trending hot",
                        body = "You have used ${(topRisk.progress * 100).toInt()}% of this category's monthly budget.",
                        severity = Severity.Warning,
                    )
                )
            }
            if (cashFlow.cents > 0) {
                add(
                    Insight(
                        title = "Positive monthly cash flow",
                        body = "SpendWise projects ${cashFlow.format()} remaining after current expenses and recurring bills.",
                        severity = Severity.Positive,
                    )
                )
            }
            add(
                Insight(
                    title = "Safe-to-spend guardrail",
                    body = "After upcoming bills and a $350 savings target, this month has ${safeToSpend.format()} of flexible room.",
                    severity = if (safeToSpend.cents > 10_000) Severity.Positive else Severity.Warning,
                )
            )
            add(
                Insight(
                    title = "Transfer-aware ledger",
                    body = "Credit card payments and Venmo-style reimbursements are modeled as transfers so spending is not double counted.",
                    severity = Severity.Positive,
                )
            )
        }
    }

    private fun seedTransactions(): List<Transaction> {
        val today = LocalDate.now()
        return listOf(
            Transaction("t1", "NBCUniversal Payroll", Category.Income, Money(245_000), TransactionType.Income, today.minusDays(2), "Checking"),
            Transaction("t2", "Trader Joe's", Category.Groceries, Money(8_142), TransactionType.Expense, today.minusDays(1), "Discover"),
            Transaction("t3", "Rutgers Dining", Category.Dining, Money(2_186), TransactionType.Expense, today.minusDays(2), "Discover"),
            Transaction("t4", "NJ Transit", Category.Transit, Money(1_575), TransactionType.Expense, today.minusDays(3), "Checking"),
            Transaction("t5", "Rent", Category.Rent, Money(148_000), TransactionType.Expense, today.minusDays(4), "Checking", isRecurring = true),
            Transaction("t6", "AMC", Category.Entertainment, Money(1_980), TransactionType.Expense, today.minusDays(5), "Discover"),
            Transaction("t7", "Gym", Category.Fitness, Money(3_200), TransactionType.Expense, today.minusDays(6), "Discover", isRecurring = true),
            Transaction("t8", "Amazon", Category.Shopping, Money(9_420), TransactionType.Expense, today.minusDays(6), "Discover"),
            Transaction("t9", "Venmo from Arjun", Category.Transfer, Money(3_600), TransactionType.Transfer, today.minusDays(7), "Checking", "Dinner split"),
            Transaction("t10", "Credit Card Payment", Category.Transfer, Money(42_000), TransactionType.Transfer, today.minusDays(8), "Checking"),
        )
    }

    private fun RawTransactionRow.toTransaction(id: String): Transaction {
        val category = classifier.classify(description, amount)
        val type = when {
            category == Category.Transfer -> TransactionType.Transfer
            category == Category.Income -> TransactionType.Income
            else -> TransactionType.Expense
        }
        return Transaction(
            id = id,
            merchant = description,
            category = category,
            amount = Money(kotlin.math.abs(amount.cents)),
            type = type,
            date = postedAt,
            account = account,
        )
    }

    private val sampleDiscoverCsv = """
        Date,Description,Amount
        5/9/2026,"Whole Foods Market",54.32
        5/10/2026,"Cafe Roma",18.75
        5/12/2026,"Spotify",11.99
        5/14/2026,"Discover Payment Received",420.00
    """.trimIndent()
}
