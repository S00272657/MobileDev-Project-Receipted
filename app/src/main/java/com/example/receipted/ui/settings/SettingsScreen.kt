package com.example.receipted.ui.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.receipted.data.Category
import com.example.receipted.logic.CategoryErrors
import com.example.receipted.ui.AppViewModelProvider
import com.example.receipted.ui.theme.categoryColor
import com.example.receipted.work.ReminderNotifications
import com.example.receipted.work.ReminderScheduler
import androidx.compose.material3.FilledTonalButton

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Categories and monthly budgets", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)

        for (category in uiState.categories) {
            CategoryRow(category = category, onEditClick = { viewModel.openEditDialog(category) })
            HorizontalDivider()
        }

        // tonal (light teal fill) so it stands out more than an outlined button
        FilledTonalButton(onClick = { viewModel.openAddDialog() }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text("Add category", modifier = Modifier.padding(start = 8.dp))
        }

        Card(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Reminders", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    "Sent 3 days before a due date, 2 days before a trial ends and 30 days before a warranty ends.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!ReminderNotifications.hasPermission(context)) {
                    Text(
                        "Notifications are turned off, so reminders won't show. You can turn them on in your phone's settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                Button(
                    onClick = {
                        ReminderScheduler.runNow(context)
                        Toast.makeText(context, "Checking for reminders…", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text("Run reminder check now")
                }
            }
        }
    }

    // the add/edit dialog, shown whenever the viewModel has one open
    val dialog = uiState.dialog
    if (dialog != null) {
        CategoryDialog(
            dialog = dialog,
            errors = uiState.dialogErrors(),
            onNameChange = { viewModel.updateDialogName(it) },
            onBudgetChange = { viewModel.updateDialogBudget(it) },
            onSave = { viewModel.saveDialog() },
            onDelete = { viewModel.deleteFromDialog() },
            onDismiss = { viewModel.closeDialog() }
        )
    }
}

// one category: colour dot, name, budget, and an edit button
@Composable
private fun CategoryRow(category: Category, onEditClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(categoryColor(category.colourIndex))
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(category.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                "€${category.monthlyBudgetCents / 100} per month",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = { onEditClick() }) {
            Icon(Icons.Filled.Edit, contentDescription = "Edit ${category.name}")
        }
    }
}

// add or edit one category
@Composable
private fun CategoryDialog(
    dialog: CategoryDialogState,
    errors: CategoryErrors,
    onNameChange: (String) -> Unit,
    onBudgetChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    // only show field errors once the user has typed something
    val nameError = if (dialog.hasChanges) errors.name else null
    val budgetError = if (dialog.hasChanges) errors.budget else null
    val isAdding = dialog.categoryId == null

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text(if (isAdding) "Add category" else "Edit category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dialog.name,
                    onValueChange = { onNameChange(it) },
                    label = { Text("Name") },
                    enabled = !dialog.isBuiltIn,               // bills and subscriptions can't be renamed
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it) } },
                    singleLine = true
                )
                if (dialog.isBuiltIn) {
                    Text(
                        "Recurring payments uses this category, so only its budget can be changed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = dialog.budget,
                    onValueChange = { onBudgetChange(it) },
                    label = { Text("Monthly budget") },
                    prefix = { Text("€") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = budgetError != null,
                    supportingText = budgetError?.let { { Text(it) } },
                    singleLine = true
                )
                if (dialog.deleteError != null) {
                    Text(
                        dialog.deleteError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                // delete: only when editing, and never for Bills or Subscriptions
                if (!isAdding && !dialog.isBuiltIn) {
                    TextButton(
                        onClick = { onDelete() },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete category")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave() }, enabled = errors.isValid) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) { Text("Cancel") }
        }
    )
}