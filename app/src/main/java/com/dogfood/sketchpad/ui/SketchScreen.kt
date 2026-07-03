package com.dogfood.sketchpad.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

@Composable
fun SketchScreen() {
    var history by remember { mutableStateOf(SketchHistory()) }
    var current by remember { mutableStateOf<List<Pt>>(emptyList()) }
    var currentColor by remember { mutableStateOf(Color(0xFF1E88E5)) }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Sketchpad", style = MaterialTheme.typography.headlineSmall)
        ColorPalette(onColorSelected = { color -> currentColor = color })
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
                                SketchAction.Commit(Tool.PEN, currentColor.value.toInt(), 6f, simplified),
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
                drawPath(current.toPath(), currentColor, style = DrawStroke(6f, cap = StrokeCap.Round))
            }
        }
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

private fun List<Pt>.toPath(): Path {
    val path = Path()
    if (isEmpty()) return path
    path.moveTo(this[0].x, this[0].y)
    for (i in 1 until size) {
        path.lineTo(this[i].x, this[i].y)
    }
    return path
}
