package com.example.receipted.ui.recurring

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun RecurringScreen(onAddClick: () -> Unit, onItemClick: (Int) -> Unit) {
    Column {
        Text("Bills & Subscriptions")
        Button(onClick = onAddClick) { Text("+ Add recurring") }
        Button(onClick = { onItemClick(1) }) { Text("Open test bill (id 1)") }
    }
}
