package com.dogfood.sketchpad.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.dogfood.sketchpad.geometry.Geometry
import com.dogfood.sketchpad.model.Pt
import com.dogfood.sketchpad.model.SketchAction
import com.dogfood.sketchpad.model.SketchHistory
import com.dogfood.sketchpad.model.SketchReducer
import com.dogfood.sketchpad.model.Tool

private val PEN_COLORS = listOf(
    0xFF1E88E5.toInt() to "Blue",
    0xFFD32F2F.toInt() to "Red",
    0xFF388E3C.toInt() to "Green",
    0xFFFDD835.toInt() to "Yellow"
)

@Composable
fun SketchScreen() {
    var history by remember { mutableStateOf(SketchHistory()) }
    var current by remember { mutableStateOf<List<Pt>>(emptyList()) }
    var selectedColor by remember { mutableStateOf(PEN_COLORS[0].first) }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Sketchpad", style = MaterialTheme.typography.headlineSmall)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset -> current = listOf(Pt(offset.x, offset.y)) },
                        onDrag = { change, _ -> current = current + Pt(change.position.x, change.position.y) },
                        onDragEnd = {
                            val simplified = Geometry.simplify(current, epsilon = 2f)
                            history = SketchReducer.reduce(
                                history,
                                SketchAction.Commit(Tool.PEN, selectedColor, 6f, simplified),
                            )
                            current = emptyList()
                        },
                    )
                },
        ) {
            for (stroke in history.present.strokes) {
                drawPath(stroke.points.toPath(), Color(stroke.colorArgb), style = DrawStroke(stroke.widthPx, cap = StrokeCap.Round))
            }
            if (current.size >= 2) {
                drawPath(current.toPath(), Color(selectedColor), style = DrawStroke(6f, cap = StrokeCap.Round))
            }
        }
        PenColorPalette(
            selectedColor = selectedColor,
            onColorSelected = { selectedColor = it }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { history = SketchReducer.reduce(history, SketchAction.Undo) }, enabled = history.canUndo) {
                Text("Undo")
            }
            FilledTonalButton(onClick = { history = SketchReducer.reduce(history, SketchAction.Redo) }, enabled = history.canRedo) {
                Text("Redo")
            }
            Button(onClick = { history = SketchReducer.reduce(history, SketchAction.Clear) }) {
                Text("Clear")
            }
        }
    }
}

@Composable
fun PenColorPalette(
    selectedColor: Int,
    onColorSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for ((colorValue, colorName) in PEN_COLORS) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .border(
                        width = if (colorValue == selectedColor) 3.dp else 1.dp,
                        color = if (colorValue == selectedColor) Color.Black else Color.Gray,
                        shape = CircleShape
                    )
                    .clickable { onColorSelected(colorValue) },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(40.dp)) {
                    drawCircle(Color(colorValue))
                }
            }
        }
    }
}

private fun List<Pt>.toPath(): Path {
    val path = Path()
    if (isEmpty()) return path
    path.moveTo(this[0].x, this[0].y)
    for (i in 1 until size) {
        path.lineTo(this[i].x, this[i].y)
    }
    return path
}
