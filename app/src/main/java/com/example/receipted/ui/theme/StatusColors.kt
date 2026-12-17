package com.example.receipted.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import java.time.LocalDate

// amber from the wireframe, for budget bars that are nearly full
val amberColour = Color(0xFFD98E04)

// amber for text: darker in light mode and lighter in dark mode so it's always readable
@Composable
fun amberTextColour(): Color = if (isSystemInDarkTheme()) Color(0xFFFFB95C) else Color(0xFF8A5100)

// red when overdue, amber when due in the next 3 days, otherwise the normal grey
@Composable
fun dueColour(date: LocalDate, today: LocalDate): Color {
    val days = date.toEpochDay() - today.toEpochDay()
    if (days < 0) return MaterialTheme.colorScheme.error
    if (days <= 3) return amberTextColour()
    return MaterialTheme.colorScheme.onSurfaceVariant
}
