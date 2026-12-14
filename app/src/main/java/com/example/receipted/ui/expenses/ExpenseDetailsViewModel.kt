package com.example.receipted.ui.expenses

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.receipted.data.Expense
import com.example.receipted.data.ReceiptedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExpenseDetailsUiState(
    val expense: Expense? = null,     // null while loading, or once deleted
    val categoryName: String = "",
    val colourIndex: Int = 0
)

class ExpenseDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ReceiptedRepository
) : ViewModel() {

    // which expense to show, taken from the route "ExpenseDetails/{expenseId}"
    private val expenseId: Int = savedStateHandle.get<Int>("expenseId") ?: 0

    private val _uiState = MutableStateFlow(ExpenseDetailsUiState())
    val uiState: StateFlow<ExpenseDetailsUiState> = _uiState.asStateFlow()

    init {
        // keep watching this expense, so the screen updates after you edit it
        viewModelScope.launch {
            repository.getExpense(expenseId).collect { expense ->
                if (expense == null) {
                    _uiState.update { it.copy(expense = null) }
                } else {
                    val category = repository.getCategory(expense.categoryId).first()
                    _uiState.update {
                        it.copy(
                            expense = expense,
                            categoryName = category.name,
                            colourIndex = category.colourIndex
                        )
                    }
                }
            }
        }
    }

    suspend fun deleteExpense() {
        val expense = _uiState.value.expense ?: return
        repository.deleteExpense(expense)    // its receipt photos are deleted too (CASCADE)
    }
}