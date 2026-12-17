package com.example.receipted.ui.expenses

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.receipted.data.Category
import com.example.receipted.data.Expense
import com.example.receipted.data.ReceiptPhoto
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
import java.io.File
import java.time.LocalDate

// everything the form shows, in one object
data class AddEditExpenseUiState(
    val title: String = "",
    val amount: String = "", // kept as text while typing, converted to cents int on save
    val categoryId: Int? = null,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val warrantyEndDate: LocalDate? = null,
    val categories: List<Category> = emptyList(),   // for the dropdown
    val hasChanges: Boolean = false,                  // user has typed something
    val titleTouched: Boolean = false,                // user has typed in the title, so its error can show
    val amountTouched: Boolean = false,               // same for the amount
    val photoPaths: List<String> = emptyList(),      // new photos taken on this visit, saved with the expense
    val savedPhotos: List<ReceiptPhoto> = emptyList(),     // already in the database (when editing)
    val removedPhotos: List<ReceiptPhoto> = emptyList(),   // saved photos the user removed; deleted on Save
) {
    val errors: ExpenseErrors
        get() = ExpenseValidator.validate(title, amount, categoryId, date, LocalDate.now())
    val canSave: Boolean
        get() = errors.isValid
}

class AddEditExpenseViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: ReceiptedRepository
) : ViewModel() {

    // null = adding a new expense, a number = editing that expense
    private val expenseId: Int? = savedStateHandle.get<Int>("expenseId")

    private val _uiState = MutableStateFlow(AddEditExpenseUiState())
    val uiState: StateFlow<AddEditExpenseUiState> = _uiState.asStateFlow()

    init {
        // keep the category dropdown up to date
        viewModelScope.launch {
            repository.getAllCategories().collect { categories ->
                _uiState.update { it.copy(categories = categories) }
            }
        }
        // if editing, load the expense into the form once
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
                // ...and load its saved photos once
                val photos = repository.getPhotosForExpense(expenseId).first()
                _uiState.update { it.copy(savedPhotos = photos) }
            }
        }
    }

    // called by the screen when the Scan screen hands back a photo
    fun addPhoto(path: String) = _uiState.update { it.copy(photoPaths = it.photoPaths + path, hasChanges = true) }

    // remove a saved photo: add to 'removedPhotos' until the form is saved
    fun removeSavedPhoto(photo: ReceiptPhoto) = _uiState.update {
        it.copy(savedPhotos = it.savedPhotos - photo, removedPhotos = it.removedPhotos + photo, hasChanges = true)
    }
    // remove a photo taken on this visit: it was never saved, so delete its file straight away
    fun removeNewPhoto(path: String) {
        File(path).delete()
        _uiState.update { it.copy(photoPaths = it.photoPaths - path, hasChanges = true) }
    }

    fun updateTitle(value: String) = _uiState.update { it.copy(title = value, titleTouched = true, hasChanges = true) }
    fun updateAmount(value: String) = _uiState.update { it.copy(amount = value, amountTouched = true, hasChanges = true) }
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
        // save the expense, and find out its id (a new expense gets its id from the database)
        val savedId = if (expenseId == null) {
            repository.insertExpense(expense).toInt()
        } else {
            repository.updateExpense(expense)
            expenseId
        }
        // save a receiptPhoto row for each new photo, linked to this expense
        for (path in state.photoPaths) {
            repository.insertPhoto(
                ReceiptPhoto(
                    expenseId = savedId,
                    filePath = path,
                    takenAt = System.currentTimeMillis()
                )
            )
        }
        // delete the saved photos the user removed: the database row and the file
        for (photo in state.removedPhotos) {
            repository.deletePhoto(photo)
            File(photo.filePath).delete()
        }
    }
}