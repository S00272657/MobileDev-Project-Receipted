package com.example.receipted.ui.recurring

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.receipted.data.BillingCycle
import com.example.receipted.data.RecurringType
import com.example.receipted.ui.AppViewModelProvider
import com.example.receipted.ui.components.DatePickerField
import kotlinx.coroutines.launch

@Composable
fun AddEditRecurringScreen(
    onDone: () -> Unit,
    viewModel: AddEditRecurringViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val errors = uiState.errors
    val coroutineScope = rememberCoroutineScope()
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // back button / arrow ask first if there are unsaved changes
    BackHandler(enabled = uiState.hasChanges) { showDiscardDialog = true }

    // only show a field's error once the user has typed in that field, so the form doesn't go red before they get to it
    val nameError = if (uiState.nameTouched) errors.name else null
    val amountError = if (uiState.amountTouched) errors.amount else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = uiState.name,
            onValueChange = { viewModel.updateName(it) },
            label = { Text("Name") },
            isError = nameError != null,
            supportingText = nameError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.amount,
            onValueChange = { viewModel.updateAmount(it) },
            label = { Text("Amount") },
            prefix = { Text("€") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = amountError != null,
            supportingText = amountError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // type and cycle side by side, as radio buttons
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Type", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                RadioOption(
                    label = "Bill",
                    selected = uiState.type == RecurringType.Bill,
                    onSelect = { viewModel.updateType(RecurringType.Bill) }
                )
                RadioOption(
                    label = "Subscription",
                    selected = uiState.type == RecurringType.Subscription,
                    onSelect = { viewModel.updateType(RecurringType.Subscription) }
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Cycle", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                RadioOption(
                    label = "Weekly",
                    selected = uiState.cycle == BillingCycle.Weekly,
                    onSelect = { viewModel.updateCycle(BillingCycle.Weekly) }
                )
                RadioOption(
                    label = "Monthly",
                    selected = uiState.cycle == BillingCycle.Monthly,
                    onSelect = { viewModel.updateCycle(BillingCycle.Monthly) }
                )
                RadioOption(
                    label = "Yearly",
                    selected = uiState.cycle == BillingCycle.Yearly,
                    onSelect = { viewModel.updateCycle(BillingCycle.Yearly) }
                )
            }
        }

        DatePickerField(
            label = "Next due date",
            date = uiState.nextDueDate,
            onDateChange = { viewModel.updateDueDate(it) },
            modifier = Modifier.fillMaxWidth()
        )

        // free trial switch; the trial date only appears when it's on
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Free trial", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Switch(checked = uiState.hasTrial, onCheckedChange = { viewModel.updateHasTrial(it) })
        }
        if (uiState.hasTrial) {
            DatePickerField(
                label = "Trial end date",
                date = uiState.trialEndDate,
                onDateChange = { viewModel.updateTrialEndDate(it) },
                errorText = errors.trialEndDate,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(
                onClick = { if (uiState.hasChanges) showDiscardDialog = true else onDone() },
                modifier = Modifier.weight(1f)
            ) { Text("Cancel") }
            Button(
                onClick = {
                    coroutineScope.launch {
                        viewModel.save()
                        onDone()
                    }
                },
                enabled = uiState.canSave,
                modifier = Modifier.weight(1f)
            ) { Text("Save") }
        }

        // delete only makes sense when editing an existing payment
        if (uiState.isEditing) {
            OutlinedButton(
                onClick = { showDeleteDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Text("Delete", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard changes?") },
            text = { Text("Your changes to this payment won't be saved.") },
            confirmButton = {
                TextButton(onClick = { showDiscardDialog = false; onDone() }) { Text("Discard") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text("Keep editing") }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete this payment?") },
            text = { Text("It will be removed from your bills and subscriptions.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    coroutineScope.launch {
                        viewModel.delete()
                        onDone()
                    }
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// one radio button with its label; tapping the label works too
@Composable
private fun RadioOption(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { onSelect() }
    ) {
        RadioButton(selected = selected, onClick = { onSelect() })
        Text(label)
    }
}