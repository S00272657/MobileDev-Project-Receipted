package com.example.receipted.ui.expenses

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.receipted.data.Category
import com.example.receipted.data.Expense
import com.example.receipted.data.ReceiptedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

// one row in the list, with the category details already looked up
data class ExpenseListItem(
    val id: Int,
    val title: String,
    val amountCents: Int,
    val date: LocalDate,
    val categoryName: String,
    val colourIndex: Int,
    val hasPhoto: Boolean
)

data class ExpensesUiState(
    val month: YearMonth = YearMonth.now(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Int? = null,          // null = "All"
    val items: List<ExpenseListItem> = emptyList()
)

class ExpensesViewModel(
    savedStateHandle: SavedStateHandle,
    repository: ReceiptedRepository
) : ViewModel() {

    // if opened from a dashboard bar, start filtered to that category
    private val startCategoryId: Int? = savedStateHandle.get<Int>("categoryId")

    private val _uiState = MutableStateFlow(ExpensesUiState(selectedCategoryId = startCategoryId))
    val uiState: StateFlow<ExpensesUiState> = _uiState.asStateFlow()

    // every expense from the database; the list on screen is a filtered version of this
    private var allExpenses: List<Expense> = emptyList()
    private var expenseIdsWithPhotos: Set<Int> = emptySet()

    init {
        // keep the categories (for the chips) up to date
        viewModelScope.launch {
            repository.getAllCategories().collect { categories ->
                _uiState.update { it.copy(categories = categories) }
                refreshList()
            }
        }
        // keep the expenses up to date
        viewModelScope.launch {
            repository.getAllExpenses().collect { expenses ->
                allExpenses = expenses
                refreshList()
            }
        }
        // get expenses that have a photo
        viewModelScope.launch {
            repository.getExpenseIdsWithPhotos().collect { ids ->
                expenseIdsWithPhotos = ids.toSet()
                refreshList()
            }
        }
    }

    fun previousMonth() {
        _uiState.update { it.copy(month = it.month.minusMonths(1)) }
        refreshList()
    }
    fun nextMonth() {
        _uiState.update { it.copy(month = it.month.plusMonths(1)) }
        refreshList()
    }
    fun selectCategory(id: Int?) {
        _uiState.update { it.copy(selectedCategoryId = id) }
        refreshList()
    }

    // rebuild the rows from allExpenses, using the chosen month and category
    private fun refreshList() {
        val state = _uiState.value
        val categoriesById = state.categories.associateBy { it.id }

        val items = allExpenses
            .filter { YearMonth.from(LocalDate.ofEpochDay(it.date)) == state.month }
            .filter { state.selectedCategoryId == null || it.categoryId == state.selectedCategoryId }
            .map { expense ->
                val category = categoriesById[expense.categoryId]
                ExpenseListItem(
                    id = expense.id,
                    title = expense.title,
                    amountCents = expense.amountCents,
                    date = LocalDate.ofEpochDay(expense.date),
                    categoryName = category?.name ?: "",
                    colourIndex = category?.colourIndex ?: 0,
                    hasPhoto = expense.id in expenseIdsWithPhotos
                )
            }

        _uiState.update { it.copy(items = items) }
    }
}