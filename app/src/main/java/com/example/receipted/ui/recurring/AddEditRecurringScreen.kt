package com.example.receipted.ui.recurring

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun AddEditRecurringScreen(recurringId: Int?, onDone: () -> Unit) {
    Column {
        Text(if (recurringId == null) "Add recurring payment" else "Edit recurring payment (id = $recurringId)")
        Button(onClick = onDone) { Text("Save") }
    }
}
