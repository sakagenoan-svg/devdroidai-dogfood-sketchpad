package com.dogfood.sketchpad.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Color palette component that displays 4 selectable colors.
 * When a color is selected, the onColorSelected callback is invoked with the ARGB color value.
 *
 * @param selectedColor The currently selected color (ARGB format). Used to visually highlight the selection.
 * @param onColorSelected Callback invoked when a color button is clicked, passing the ARGB color value.
 */
@Composable
fun ColorPalette(
    selectedColor: Int,
    onColorSelected: (Int) -> Unit,
) {
    // Define 4 colors in ARGB format
    val colors = listOf(
        ColorOption("Red", 0xFFFF5252.toInt()),
        ColorOption("Blue", 0xFF1E88E5.toInt()),
        ColorOption("Green", 0xFF43A047.toInt()),
        ColorOption("Black", 0xFF212121.toInt()),
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (colorOption in colors) {
            ColorButton(
                color = colorOption.value,
                isSelected = selectedColor == colorOption.value,
                onClick = { onColorSelected(colorOption.value) },
            )
        }
    }
}

/**
 * Individual color button in the palette.
 * Shows a 48x48 dp colored square, with a border when selected.
 *
 * @param color The ARGB color value to display.
 * @param isSelected Whether this color is currently selected.
 * @param onClick Callback invoked when the button is clicked.
 */
@Composable
private fun ColorButton(
    color: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(
                color = Color(color),
                shape = RoundedCornerShape(8.dp),
            )
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) Color.White else Color.Transparent,
                shape = RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick),
    )
}

/**
 * Data class to represent a color option.
 */
private data class ColorOption(
    val name: String,
    val value: Int,
)
