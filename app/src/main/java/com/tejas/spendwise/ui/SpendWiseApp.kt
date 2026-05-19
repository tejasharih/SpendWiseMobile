package com.tejas.spendwise.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tejas.spendwise.domain.CategorySpend
import com.tejas.spendwise.domain.Insight
import com.tejas.spendwise.domain.Money
import com.tejas.spendwise.domain.RecurringBill
import com.tejas.spendwise.domain.Severity
import com.tejas.spendwise.domain.SpendWiseState
import com.tejas.spendwise.domain.Transaction
import com.tejas.spendwise.domain.TransactionType

@Composable
fun SpendWiseApp(viewModel: SpendWiseViewModel) {
    val state by viewModel.uiState.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Ledger", "Budgets", "Insights")
    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = index == selectedTab,
                        onClick = { selectedTab = index },
                        icon = { Text(label.first().toString()) },
                        label = { Text(label) },
                    )
                }
            }
        }
    ) { padding ->
        SpendWiseContent(
            state = state,
            selectedTab = selectedTab,
            padding = padding,
            onImportSample = viewModel::importSampleCsv,
        )
    }
}

@Composable
private fun SpendWiseContent(
    state: SpendWiseState,
    selectedTab: Int,
    padding: PaddingValues,
    onImportSample: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(padding),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { Header(state) }
        when (selectedTab) {
            0 -> {
                item { CashFlowCard(state) }
                item { SectionTitle("Budget health") }
                items(state.budgetHealth.take(4)) { BudgetRow(it) }
                item { SectionTitle("Smart insights") }
                items(state.insights) { InsightRow(it) }
                item { ImportPreviewCard(state.importSummary, onImportSample) }
            }
            1 -> {
                item { SectionTitle("Transaction ledger") }
                items(state.transactions) { TransactionRow(it) }
                item { ImportPreviewCard(state.importSummary, onImportSample) }
            }
            2 -> {
                item { SectionTitle("Budget health") }
                items(state.budgetHealth) { BudgetRow(it) }
                item { SectionTitle("Upcoming recurring bills") }
                items(state.recurringBills) { BillRow(it) }
            }
            else -> {
                item { SectionTitle("Smart insights") }
                items(state.insights) { InsightRow(it) }
                item { CashFlowCard(state) }
            }
        }
    }
}

@Composable
private fun Header(state: SpendWiseState) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "SpendWise",
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "${state.month} financial cockpit",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF4A5759),
        )
    }
}

@Composable
private fun CashFlowCard(state: SpendWiseState) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("Projected cash flow", color = Color.White.copy(alpha = 0.82f))
            Text(
                text = state.cashFlow.format(),
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricPill("Income", state.income.format())
                MetricPill("Expenses", state.expenses.format())
                MetricPill("Runway", "${state.runwayDays}d")
            }
            MetricPill("Safe to spend", state.safeToSpend.format())
            LinearProgressIndicator(
                progress = { state.savingsRate.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = Color(0xFFF4D35E),
                trackColor = Color.White.copy(alpha = 0.22f),
            )
            Text(
                text = "${(state.savingsRate * 100).toInt()}% savings rate after transfer-aware normalization",
                color = Color.White.copy(alpha = 0.82f),
            )
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
            Text(value, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun BudgetRow(item: CategorySpend) {
    Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(item.category.label, fontWeight = FontWeight.Bold)
                Text("${item.spent.format()} / ${item.limit.format()}", color = Color(0xFF52605C))
            }
            LinearProgressIndicator(
                progress = { item.progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
                color = when {
                    item.progress > 0.95f -> MaterialTheme.colorScheme.error
                    item.progress > 0.80f -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.primary
                },
                trackColor = Color(0xFFE7ECE8),
            )
            Text("Remaining: ${item.remaining.format()}", color = Color(0xFF52605C), fontSize = 13.sp)
        }
    }
}

@Composable
private fun InsightRow(insight: Insight) {
    val accent = when (insight.severity) {
        Severity.Positive -> MaterialTheme.colorScheme.primary
        Severity.Warning -> MaterialTheme.colorScheme.tertiary
        Severity.Critical -> MaterialTheme.colorScheme.error
    }
    Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(10.dp).clip(RoundedCornerShape(10.dp)).background(accent))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(insight.title, fontWeight = FontWeight.Bold)
                Text(insight.body, color = Color(0xFF52605C), lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun BillRow(bill: RecurringBill) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(bill.merchant, fontWeight = FontWeight.Bold)
            Text("${bill.category.label} - due day ${bill.dueDay}", color = Color(0xFF52605C), fontSize = 13.sp)
        }
        AssistChip(onClick = {}, label = { Text(if (bill.autopayEnabled) "Autopay" else "Review") })
    }
}

@Composable
private fun TransactionRow(transaction: Transaction) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(transaction.merchant, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${transaction.category.label} - ${transaction.account}", color = Color(0xFF52605C), fontSize = 13.sp)
        }
        Text(
            text = amountLabel(transaction.type, transaction.amount),
            color = when (transaction.type) {
                TransactionType.Income -> MaterialTheme.colorScheme.primary
                TransactionType.Transfer -> Color(0xFF64748B)
                TransactionType.Expense -> Color(0xFF1F2937)
            },
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun amountLabel(type: TransactionType, amount: Money): String {
    return when (type) {
        TransactionType.Income -> "+${amount.format()}"
        TransactionType.Transfer -> "Transfer ${amount.format()}"
        TransactionType.Expense -> "-${amount.format()}"
    }
}

@Composable
private fun ImportPreviewCard(importSummary: String?, onImportSample: () -> Unit) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("CSV import pipeline", fontWeight = FontWeight.Bold)
            Text(
                "Planned importer normalizes bank, credit card, and Venmo rows into one ledger, then classifies reimbursements and card payments as transfers.",
                color = Color(0xFF52605C),
                lineHeight = 19.sp,
            )
            Button(onClick = onImportSample) {
                Text("Preview Discover import")
            }
            if (importSummary != null) {
                Text(importSummary, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}
