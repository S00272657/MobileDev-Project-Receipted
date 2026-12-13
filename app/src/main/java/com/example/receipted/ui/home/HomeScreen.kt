package com.example.receipted.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun HomeScreen(onAddClick: () -> Unit, onExpenseClick: (Int) -> Unit) {
    Column {
        Text("Dashboard")
        Button(onClick = onAddClick) { Text("+ Add expense") }
        Button(onClick = { onExpenseClick(1) }) { Text("Open test expense (id 1)") }
    }
}
