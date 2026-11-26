package com.example.receipted.ui.expenses

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun ExpensesScreen(onBack: () -> Unit) {
    Column {
        Text("Expenses")
        Button(onClick = onBack) { Text("Back") }
    }
}