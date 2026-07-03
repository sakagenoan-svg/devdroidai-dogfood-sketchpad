package com.dogfood.sketchpad.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ColorPalette(onColorSelected: (Color) -> Unit) {
    val colors = listOf(
        Color(0xFF1E88E5),  // Blue
        Color(0xFFE53935),  // Red
        Color(0xFF43A047),  // Green
        Color(0xFFFB8C00),  // Orange
        Color(0xFF6A1B9A),  // Purple
        Color(0xFF00ACC1),  // Cyan
        Color(0xFF000000),  // Black
    )

    Row(
        modifier = Modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (color in colors) {
            ColorButton(color = color, onClick = { onColorSelected(color) })
        }
    }
}

@Composable
private fun ColorButton(color: Color, onClick: () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(40.dp)
            .background(color = color, shape = CircleShape)
            .clickable { onClick() },
    )
}
