package com.tejas.spendwise.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LedgerEngineTest {
    @Test
    fun parserKeepsQuotedMerchantNamesTogether() {
        val csv = """
            Date,Description,Amount
            5/1/2026,"Trader Joe's, Hoboken",82.10
        """.trimIndent()

        val rows = CsvTransactionParser().parse(csv, "Discover")

        assertEquals(1, rows.size)
        assertEquals("Trader Joe's, Hoboken", rows.first().description)
        assertEquals(Money(8_210), rows.first().amount)
    }

    @Test
    fun matcherPairsOppositeTransfersWithinDateWindow() {
        val debit = Transaction(
            id = "debit",
            merchant = "Credit Card Payment",
            category = Category.Transfer,
            amount = Money(-42_000),
            type = TransactionType.Transfer,
            date = LocalDate.of(2026, 5, 3),
            account = "Checking",
        )
        val credit = debit.copy(
            id = "credit",
            merchant = "Discover Payment Received",
            amount = Money(42_000),
            date = LocalDate.of(2026, 5, 5),
            account = "Discover",
        )

        val matches = TransferMatcher().match(listOf(debit, credit))

        assertEquals(1, matches.size)
        assertTrue(matches.first().confidence > 0.7f)
    }

    @Test
    fun forecastSubtractsBillsAndSavingsTargetFromCashFlow() {
        val safeToSpend = ForecastEngine().safeToSpend(
            income = Money(300_000),
            expenses = Money(120_000),
            upcomingBills = listOf(
                RecurringBill("Rent", Category.Rent, Money(100_000), 1, true),
                RecurringBill("Gym", Category.Fitness, Money(3_000), 15, true),
            ),
            savingsTarget = Money(50_000),
        )

        assertEquals(Money(27_000), safeToSpend)
    }

    @Test
    fun classifierTreatsCardPaymentsAsTransfers() {
        val category = MerchantClassifier().classify("Discover Payment Received", Money(42_000))

        assertEquals(Category.Transfer, category)
    }
}
