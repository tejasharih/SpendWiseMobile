package com.tejas.spendwise.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tejas.spendwise.data.FinanceRepository
import com.tejas.spendwise.domain.SpendWiseState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class SpendWiseViewModel(
    private val repository: FinanceRepository = FinanceRepository(),
) : ViewModel() {
    val uiState: StateFlow<SpendWiseState> = repository.observe()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SpendWiseState(
                month = "",
                cashFlow = com.tejas.spendwise.domain.Money(0),
                income = com.tejas.spendwise.domain.Money(0),
                expenses = com.tejas.spendwise.domain.Money(0),
                savingsRate = 0f,
                runwayDays = 0,
                safeToSpend = com.tejas.spendwise.domain.Money(0),
                budgetHealth = emptyList(),
                transactions = emptyList(),
                recurringBills = emptyList(),
                insights = emptyList(),
            ),
        )

    fun importSampleCsv() {
        repository.importSampleCsv()
    }
}
