package com.example.receipted.ui.expenses

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.receipted.data.Category
import com.example.receipted.data.Expense
import com.example.receipted.data.ReceiptedRepository
import com.example.receipted.logic.ExpenseErrors
import com.example.receipted.logic.ExpenseValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

// Everything the form shows, in one object.
data class AddEditExpenseUiState(
    val title: String = "",
    val amount: String = "", // kept as text while typing, converted to cents int on save
    val categoryId: Int? = null,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val warrantyEndDate: LocalDate? = null,
    val categories: List<Category> = emptyList(),   // for the dropdown
    val hasChanges: Boolean = false                  // user has typed something
) {
    val errors: ExpenseErrors
        get() = ExpenseValidator.validate(title, amount, categoryId, date, LocalDate.now())
    val canSave: Boolean
        get() = errors.isValid
}

class AddEditExpenseViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ReceiptedRepository
) : ViewModel() {

    // null = adding a new expense, a number = editing that expense
    private val expenseId: Int? = savedStateHandle.get<Int>("expenseId")

    private val _uiState = MutableStateFlow(AddEditExpenseUiState())
    val uiState: StateFlow<AddEditExpenseUiState> = _uiState.asStateFlow()

    init {
        // Keep the category dropdown up to date
        viewModelScope.launch {
            repository.getAllCategories().collect { categories ->
                _uiState.update { it.copy(categories = categories) }
            }
        }
        // If editing, load the expense into the form once
        if (expenseId != null) {
            viewModelScope.launch {
                val expense = repository.getExpense(expenseId).filterNotNull().first()
                _uiState.update {
                    it.copy(
                        title = expense.title,
                        amount = ExpenseValidator.centsToText(expense.amountCents),
                        categoryId = expense.categoryId,
                        date = LocalDate.ofEpochDay(expense.date),
                        note = expense.note,
                        warrantyEndDate = expense.warrantyEndDate?.let { day -> LocalDate.ofEpochDay(day) }
                    )
                }
            }
        }
    }

    fun updateTitle(value: String) = _uiState.update { it.copy(title = value, hasChanges = true) }
    fun updateAmount(value: String) = _uiState.update { it.copy(amount = value, hasChanges = true) }
    fun updateCategory(id: Int) = _uiState.update { it.copy(categoryId = id, hasChanges = true) }
    fun updateDate(value: LocalDate) = _uiState.update { it.copy(date = value, hasChanges = true) }
    fun updateNote(value: String) = _uiState.update { it.copy(note = value, hasChanges = true) }
    fun updateWarranty(value: LocalDate?) = _uiState.update { it.copy(warrantyEndDate = value, hasChanges = true) }

    suspend fun saveExpense() {
        val state = _uiState.value
        if (!state.canSave) return
        val expense = Expense(
            id = expenseId ?: 0,          // 0 tells Room "make a new id"
            title = state.title.trim(),
            amountCents = ExpenseValidator.parseAmountToCents(state.amount)!!,
            date = state.date.toEpochDay(),
            categoryId = state.categoryId!!,
            note = state.note.trim(),
            warrantyEndDate = state.warrantyEndDate?.toEpochDay()
        )
        if (expenseId == null) repository.insertExpense(expense) else repository.updateExpense(expense)
    }
}