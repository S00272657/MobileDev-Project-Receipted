package com.example.receipted.ui.expenses

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun ExpenseDetailsScreen(expenseId: Int, onEditClick: () -> Unit, onDeleted: () -> Unit) {
    Column {
        Text("Expense details (id = $expenseId)")
        Button(onClick = onEditClick) { Text("Edit") }
        Button(onClick = onDeleted) { Text("Delete") }
    }
}
