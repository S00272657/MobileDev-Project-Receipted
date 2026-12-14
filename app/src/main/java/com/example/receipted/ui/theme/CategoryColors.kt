package com.example.receipted.ui.theme

import androidx.compose.ui.graphics.Color

// 1 colour per category, picked by the categorys colourIndex.
private val categoryPalette = listOf(
    Color(0xFF2F7D7E),   // 0 teal
    Color(0xFFB8732E),   // 1 orange
    Color(0xFF4A6FA5),   // 2 blue
    Color(0xFF8A5CA8),   // 3 purple
    Color(0xFFB04A6B),   // 4 pink
    Color(0xFF5E7D3A)    // 5 green
)

fun categoryColor(colourIndex: Int): Color = categoryPalette[colourIndex % categoryPalette.size]