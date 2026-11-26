package com.example.receipted.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun HomeScreen(
    onAddClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onExpenseDetailsClick: () -> Unit,
    onExpensesClick: () -> Unit
) {
    Column {
        Text("Home")
        Button(onClick = onAddClick) { Text("Add expense") }
        Button(onClick = onExpensesClick) { Text("Expenses") }
        Button(onClick = onExpenseDetailsClick) { Text("Expense Details") }
        Button(onClick = onSettingsClick) { Text("Settings") }
    }
}