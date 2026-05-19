package com.tejas.spendwise.domain

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs

data class RawTransactionRow(
    val postedAt: LocalDate,
    val description: String,
    val amount: Money,
    val account: String,
)

data class TransferMatch(
    val debit: Transaction,
    val credit: Transaction,
    val confidence: Float,
)

class CsvTransactionParser {
    private val formatter = DateTimeFormatter.ofPattern("M/d/yyyy")

    fun parse(csv: String, account: String): List<RawTransactionRow> {
        return csv.lineSequence()
            .drop(1)
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val cells = splitCsvLine(line)
                if (cells.size < 3) return@mapNotNull null
                RawTransactionRow(
                    postedAt = LocalDate.parse(cells[0].trim(), formatter),
                    description = cells[1].trim().trim('"'),
                    amount = Money((cells[2].replace("$", "").replace(",", "").toDouble() * 100).toLong()),
                    account = account,
                )
            }
            .toList()
    }

    private fun splitCsvLine(line: String): List<String> {
        val cells = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        line.forEach { char ->
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    cells += current.toString()
                    current.clear()
                }
                else -> current.append(char)
            }
        }
        cells += current.toString()
        return cells
    }
}

class MerchantClassifier {
    fun classify(description: String, amount: Money): Category {
        val normalized = description.lowercase()
        return when {
            amount.cents > 0 && ("payroll" in normalized || "deposit" in normalized) -> Category.Income
            "trader joe" in normalized || "whole foods" in normalized -> Category.Groceries
            "restaurant" in normalized || "dining" in normalized || "cafe" in normalized -> Category.Dining
            "transit" in normalized || "uber" in normalized || "lyft" in normalized -> Category.Transit
            "gym" in normalized || "fitness" in normalized -> Category.Fitness
            "spotify" in normalized || "amc" in normalized || "netflix" in normalized -> Category.Entertainment
            "payment" in normalized || "venmo" in normalized || "transfer" in normalized -> Category.Transfer
            else -> Category.Shopping
        }
    }
}

class TransferMatcher {
    fun match(transactions: List<Transaction>): List<TransferMatch> {
        val transfers = transactions.filter { it.category == Category.Transfer }
        val debits = transfers.filter { it.amount.cents < 0 }
        val credits = transfers.filter { it.amount.cents > 0 }
        return debits.mapNotNull { debit ->
            credits
                .filter { credit -> abs(credit.amount.cents + debit.amount.cents) <= 100 }
                .filter { credit -> abs(credit.date.toEpochDay() - debit.date.toEpochDay()) <= 3 }
                .maxByOrNull { credit -> confidence(debit, credit) }
                ?.let { credit -> TransferMatch(debit, credit, confidence(debit, credit)) }
        }
    }

    private fun confidence(debit: Transaction, credit: Transaction): Float {
        val amountScore = 1f - (abs(credit.amount.cents + debit.amount.cents) / 100f).coerceIn(0f, 1f)
        val dateScore = 1f - (abs(credit.date.toEpochDay() - debit.date.toEpochDay()) / 3f).toFloat().coerceIn(0f, 1f)
        return (amountScore * 0.7f) + (dateScore * 0.3f)
    }
}

class ForecastEngine {
    fun safeToSpend(income: Money, expenses: Money, upcomingBills: List<RecurringBill>, savingsTarget: Money): Money {
        val fixed = upcomingBills.fold(Money(0)) { total, bill -> total + bill.amount }
        val remaining = income - expenses - fixed - savingsTarget
        return Money(remaining.cents.coerceAtLeast(0))
    }
}
