package com.example.receipted.ui.expenses

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun AddEditExpenseScreen(onCancel: () -> Unit) {
    Column {
        Text("Add / Edit Expense")
        Button(onClick = onCancel) { Text("Back") }
    }
}