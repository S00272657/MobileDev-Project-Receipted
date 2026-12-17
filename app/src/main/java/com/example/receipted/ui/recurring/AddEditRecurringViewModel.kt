package com.example.receipted.ui.recurring

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.receipted.data.BillingCycle
import com.example.receipted.data.ReceiptedRepository
import com.example.receipted.data.RecurringPayment
import com.example.receipted.data.RecurringType
import com.example.receipted.logic.ExpenseValidator
import com.example.receipted.logic.RecurringErrors
import com.example.receipted.logic.RecurringValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class AddEditRecurringUiState(
    val name: String = "",
    val amount: String = "",
    val type: RecurringType = RecurringType.Bill,
    val cycle: BillingCycle = BillingCycle.Monthly,
    val nextDueDate: LocalDate = LocalDate.now(),
    val hasTrial: Boolean = false,
    val trialEndDate: LocalDate = LocalDate.now(),
    val isEditing: Boolean = false,       // shows the Delete button
    val hasChanges: Boolean = false,
    val nameTouched: Boolean = false,       // user has typed in the name, so its error can show
    val amountTouched: Boolean = false      // same for the amount
) {
    val errors: RecurringErrors
        get() = RecurringValidator.validate(name, amount, hasTrial, trialEndDate, LocalDate.now())
    val canSave: Boolean
        get() = errors.isValid

}

class AddEditRecurringViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ReceiptedRepository
) : ViewModel() {

    // null = adding, a number = editing that payment
    private val recurringId: Int? = savedStateHandle.get<Int>("recurringId")

    private val _uiState = MutableStateFlow(AddEditRecurringUiState(isEditing = recurringId != null))
    val uiState: StateFlow<AddEditRecurringUiState> = _uiState.asStateFlow()

    init {
        // If editing, load the payment into the form once
        if (recurringId != null) {
            viewModelScope.launch {
                val payment = repository.getRecurring(recurringId).filterNotNull().first()
                _uiState.update {
                    it.copy(
                        name = payment.name,
                        amount = ExpenseValidator.centsToText(payment.amountCents),
                        type = payment.type,
                        cycle = payment.cycle,
                        nextDueDate = LocalDate.ofEpochDay(payment.nextDueDate),
                        hasTrial = payment.trialEndDate != null,
                        trialEndDate = if (payment.trialEndDate != null) LocalDate.ofEpochDay(payment.trialEndDate) else LocalDate.now()
                    )
                }
            }
        }
    }

    fun updateName(value: String) = _uiState.update { it.copy(name = value, nameTouched = true, hasChanges = true) }
    fun updateAmount(value: String) = _uiState.update { it.copy(amount = value, amountTouched = true, hasChanges = true) }
    fun updateType(value: RecurringType) = _uiState.update { it.copy(type = value, hasChanges = true) }
    fun updateCycle(value: BillingCycle) = _uiState.update { it.copy(cycle = value, hasChanges = true) }
    fun updateDueDate(value: LocalDate) = _uiState.update { it.copy(nextDueDate = value, hasChanges = true) }
    fun updateHasTrial(value: Boolean) = _uiState.update { it.copy(hasTrial = value, hasChanges = true) }
    fun updateTrialEndDate(value: LocalDate) = _uiState.update { it.copy(trialEndDate = value, hasChanges = true) }

    suspend fun save() {
        val state = _uiState.value
        if (!state.canSave) return
        val amountCents = ExpenseValidator.parseAmountToCents(state.amount) ?: return
        val payment = RecurringPayment(
            id = recurringId ?: 0,
            name = state.name.trim(),
            amountCents = amountCents,
            type = state.type,
            cycle = state.cycle,
            nextDueDate = state.nextDueDate.toEpochDay(),
            trialEndDate = if (state.hasTrial) state.trialEndDate.toEpochDay() else null
        )
        if (recurringId == null) repository.insertRecurring(payment) else repository.updateRecurring(payment)
    }

    suspend fun delete() {
        val id = recurringId ?: return
        val payment = repository.getRecurring(id).first()
        repository.deleteRecurring(payment)
    }

}