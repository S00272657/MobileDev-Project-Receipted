package com.example.receipted.ui.expenses

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun ExpenseDetailsScreen(
    onBack: () -> Unit,
    onAddEditExpenseClick: () -> Unit
) {
    Column {
        Text("Expense Details")
        Button(onClick = onBack) { Text("Back") }
        Button(onClick = onAddEditExpenseClick) { Text("Edit") }
    }
}