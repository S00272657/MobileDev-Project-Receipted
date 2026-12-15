package com.example.receipted.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.receipted.data.Category
import com.example.receipted.data.ReceiptedRepository
import com.example.receipted.logic.CategoryErrors
import com.example.receipted.logic.CategoryValidator
import com.example.receipted.logic.ExpenseValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// what's in the add/edit dialog while it's open
data class CategoryDialogState(
    val categoryId: Int? = null,        // null = adding a new category
    val name: String = "",
    val budget: String = "",
    val isBuiltIn: Boolean = false,     // Bills or Subscriptions: name can't change, can't delete
    val hasChanges: Boolean = false,
    val deleteError: String? = null     // e.g. "Can't delete: 3 expenses use this category"
)

data class SettingsUiState(
    val categories: List<Category> = emptyList(),
    val dialog: CategoryDialogState? = null        // null = no dialog open
) {
    // check the dialog's fields, comparing the name against every other category
    fun dialogErrors(): CategoryErrors {
        val currentDialog = dialog ?: return CategoryErrors()
        val otherNames = categories
            .filter { it.id != currentDialog.categoryId }
            .map { it.name }
        return CategoryValidator.validate(currentDialog.name, currentDialog.budget, otherNames)
    }
}

class SettingsViewModel(private val repository: ReceiptedRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllCategories().collect { categories ->
                _uiState.update { it.copy(categories = categories) }
            }
        }
    }

    // --- Opening and closing the dialog ---

    fun openAddDialog() {
        _uiState.update { it.copy(dialog = CategoryDialogState()) }
    }

    fun openEditDialog(category: Category) {
        _uiState.update {
            it.copy(
                dialog = CategoryDialogState(
                    categoryId = category.id,
                    name = category.name,
                    budget = ExpenseValidator.centsToText(category.monthlyBudgetCents),
                    isBuiltIn = CategoryValidator.isBuiltIn(category.name)
                )
            )
        }
    }

    fun closeDialog() {
        _uiState.update { it.copy(dialog = null) }
    }

    // --- Typing in the dialog ---

    fun updateDialogName(value: String) {
        _uiState.update { it.copy(dialog = it.dialog?.copy(name = value, hasChanges = true, deleteError = null)) }
    }

    fun updateDialogBudget(value: String) {
        _uiState.update { it.copy(dialog = it.dialog?.copy(budget = value, hasChanges = true, deleteError = null)) }
    }

    // --- Saving and deleting ---

    fun saveDialog() {
        val state = _uiState.value
        val dialog = state.dialog ?: return
        if (!state.dialogErrors().isValid) return
        val budgetCents = ExpenseValidator.parseAmountToCents(dialog.budget) ?: return

        viewModelScope.launch {
            if (dialog.categoryId == null) {
                // new category: its colour is the next one in the palette
                repository.insertCategory(
                    Category(
                        name = dialog.name.trim(),
                        colourIndex = state.categories.size,
                        monthlyBudgetCents = budgetCents
                    )
                )
            } else {
                // existing category: keep its id and colour, change the name and budget
                val existing = state.categories.find { it.id == dialog.categoryId } ?: return@launch
                repository.updateCategory(
                    existing.copy(name = dialog.name.trim(), monthlyBudgetCents = budgetCents)
                )
            }
            closeDialog()
        }
    }

    fun deleteFromDialog() {
        val state = _uiState.value
        val dialog = state.dialog ?: return
        val category = state.categories.find { it.id == dialog.categoryId } ?: return

        viewModelScope.launch {
            // A category that still has expenses can't be deleted (the database would refuse too)
            val expenseCount = repository.countExpensesInCategory(category.id)
            if (expenseCount > 0) {
                _uiState.update {
                    it.copy(dialog = it.dialog?.copy(deleteError = "Can't delete: $expenseCount expense(s) use this category."))
                }
            } else {
                repository.deleteCategory(category)
                closeDialog()
            }
        }
    }
}