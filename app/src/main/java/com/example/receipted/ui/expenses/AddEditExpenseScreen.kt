package com.example.receipted.ui.expenses

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun AddEditExpenseScreen(expenseId: Int?, onScanClick: () -> Unit, onDone: () -> Unit) {
    Column {
        Text(if (expenseId == null) "Add expense" else "Edit expense (id = $expenseId)")
        Button(onClick = onScanClick) { Text("Scan receipt") }
        Button(onClick = onDone) { Text("Save") }
    }
}
