package com.example.receipted.ui.expenses

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.receipted.ui.AppViewModelProvider
import com.example.receipted.ui.components.CategoryDropdown
import com.example.receipted.ui.components.DatePickerField
import com.example.receipted.ui.components.PhotoThumbnail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun AddEditExpenseScreen(
    onScanClick: () -> Unit,
    onDone: () -> Unit,
    photoResult: SavedStateHandle,     // where the scan screen leaves a new photos path
    viewModel: AddEditExpenseViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val errors = uiState.errors
    val coroutineScope = rememberCoroutineScope()

    // when the scan screen hands back a photo, add it to the form, then clear it so it isn't added twice
    LaunchedEffect(Unit) {
        photoResult.getStateFlow<String?>("photoPath", null).collect { path ->
            if (path != null) {
                viewModel.addPhoto(path)
                photoResult["photoPath"] = null
            }
        }
    }
    var showDiscardDialog by remember { mutableStateOf(false) }

    // back button (and the top bar arrow) ask first if there are unsaved changes
    BackHandler(enabled = uiState.hasChanges) { showDiscardDialog = true }

    // only show a field's error once the user has typed in that field, so the form doesn't go red before they get to it.
    // category has no error message: it can only be picked from the list, and Save stays off until one is picked
    val titleError = if (uiState.titleTouched) errors.title else null
    val amountError = if (uiState.amountTouched) errors.amount else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = uiState.title,
            onValueChange = viewModel::updateTitle,
            label = { Text("Title") },
            isError = titleError != null,
            supportingText = titleError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.amount,
            onValueChange = viewModel::updateAmount,
            label = { Text("Amount") },
            prefix = { Text("€") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = amountError != null,
            supportingText = amountError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        CategoryDropdown(
            categories = uiState.categories,
            selectedId = uiState.categoryId,
            onSelect = viewModel::updateCategory,
            modifier = Modifier.fillMaxWidth()
        )
        DatePickerField(
            label = "Date",
            date = uiState.date,
            onDateChange = viewModel::updateDate,
            errorText = errors.date,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.note,
            onValueChange = viewModel::updateNote,
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth()
        )
        DatePickerField(
            label = "Warranty end date (optional)",
            date = uiState.warrantyEndDate,
            onDateChange = viewModel::updateWarranty,
            modifier = Modifier.fillMaxWidth()
        )
        if (uiState.warrantyEndDate != null) {
            TextButton(onClick = { viewModel.updateWarranty(null) }) { Text("Remove warranty date") }
        }

        OutlinedButton(onClick = onScanClick, modifier = Modifier.fillMaxWidth()) {
            Text("Scan receipt")
        }
        // thumbnails: saved photos first, then new ones, each with an X to remove it
        if (uiState.savedPhotos.isNotEmpty() || uiState.photoPaths.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (photo in uiState.savedPhotos) {
                    PhotoThumbnail(
                        path = photo.filePath,
                        modifier = Modifier.size(80.dp),
                        onRemove = { viewModel.removeSavedPhoto(photo) }
                    )
                }
                for (path in uiState.photoPaths) {
                    PhotoThumbnail(
                        path = path,
                        modifier = Modifier.size(80.dp),
                        onRemove = { viewModel.removeNewPhoto(path) }
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(
                onClick = { if (uiState.hasChanges) showDiscardDialog = true else onDone() },
                modifier = Modifier.weight(1f)
            ) { Text("Cancel") }
            Button(
                onClick = {
                    // Dispatchers.Main so navigating back always happens on the main thread (ui tests need this)
                    coroutineScope.launch(Dispatchers.Main) {
                        viewModel.saveExpense()
                        onDone()
                    }
                },
                enabled = uiState.canSave,
                modifier = Modifier.weight(1f)
            ) { Text("Save") }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard changes?") },
            text = { Text("Your changes to this expense won't be saved.") },
            confirmButton = {
                TextButton(onClick = { showDiscardDialog = false; onDone() }) { Text("Discard") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text("Keep editing") }
            }
        )
    }
}