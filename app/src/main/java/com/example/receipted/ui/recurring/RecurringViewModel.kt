package com.example.receipted.ui.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.receipted.data.Expense
import com.example.receipted.data.ReceiptedRepository
import com.example.receipted.data.RecurringPayment
import com.example.receipted.data.RecurringType
import com.example.receipted.logic.RecurringCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RecurringUiState(
    val selectedType: RecurringType = RecurringType.Bill,    // which tab is open (bills/subs
    val items: List<RecurringPayment> = emptyList(),  // payments in that tab
    val billCount: Int = 0,
    val subscriptionCount: Int = 0,
    val monthlyTotalCents: Int = 0 // everything, both tabs
)

    class RecurringViewModel(private val repository: ReceiptedRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RecurringUiState())
    val uiState: StateFlow<RecurringUiState> = _uiState.asStateFlow()

    // every recurring payment from the database; the tab shows a filtered version
    private var allPayments: List<RecurringPayment> = emptyList()
    init {
        viewModelScope.launch {
            repository.getAllRecurring().collect { payments ->
                allPayments = payments
                refreshList()
            }
        }
    }

    fun selectType(type: RecurringType) {
        _uiState.update { it.copy(selectedType = type) }
        refreshList()
    }

        // record the payment as an expense, and move the bill on to its next due date
        fun markAsPaid(payment: RecurringPayment) {
            viewModelScope.launch {
                // put it in the bills or subscriptions category (or the first category if that one was renamed)
                val categories = repository.getAllCategories().first()
                val categoryName = if (payment.type == RecurringType.Bill) "Bills" else "Subscriptions"
                val category = categories.find { it.name == categoryName } ?: categories.firstOrNull() ?: return@launch

                val paidExpense = Expense(
                    title = payment.name,
                    amountCents = payment.amountCents,
                    date = LocalDate.now().toEpochDay(),
                    categoryId = category.id,
                    note = "Marked as paid"
                )

                val currentDue = LocalDate.ofEpochDay(payment.nextDueDate)
                val updatedPayment = payment.copy(
                    nextDueDate = RecurringCalculator.nextDueDate(currentDue, payment.cycle).toEpochDay(),
                    trialEndDate = null      // once its paid, it's no longer a free trial
                )

                repository.markAsPaid(paidExpense, updatedPayment)
            }
        }

    // rebuild the tab's list, the tab counts and the monthly total
    private fun refreshList() {
        val type = _uiState.value.selectedType
        _uiState.update {
            it.copy(
                items = allPayments.filter { payment -> payment.type == type },
                billCount = allPayments.count { payment -> payment.type == RecurringType.Bill },
                subscriptionCount = allPayments.count { payment -> payment.type == RecurringType.Subscription },
                monthlyTotalCents = allPayments.sumOf { payment ->
                    RecurringCalculator.monthlyCostCents(payment.amountCents, payment.cycle)
                }
            )
        }
    }
}

