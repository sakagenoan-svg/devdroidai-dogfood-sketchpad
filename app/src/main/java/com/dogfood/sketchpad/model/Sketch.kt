package com.dogfood.sketchpad.model

/** A 2D point in canvas space. */
data class Pt(val x: Float, val y: Float)

/** Tools the user can draw with. */
enum class Tool { PEN, HIGHLIGHTER, ERASER }

/** A single committed stroke. */
data class Stroke(
    val id: Long,
    val tool: Tool,
    val colorArgb: Int,
    val widthPx: Float,
    val points: List<Pt>,
)

/** Immutable canvas document. */
data class Sketch(
    val strokes: List<Stroke> = emptyList(),
    val nextId: Long = 1L,
)

/** Actions that mutate the sketch document. */
sealed interface SketchAction {
    data class Commit(
        val tool: Tool,
        val colorArgb: Int,
        val widthPx: Float,
        val points: List<Pt>,
    ) : SketchAction

    data object Undo : SketchAction
    data object Redo : SketchAction
    data object Clear : SketchAction
}

/** History wrapper giving undo/redo over immutable [Sketch] snapshots. */
data class SketchHistory(
    val present: Sketch = Sketch(),
    val past: List<Sketch> = emptyList(),
    val future: List<Sketch> = emptyList(),
) {
    val canUndo: Boolean get() = past.isNotEmpty()
    val canRedo: Boolean get() = future.isNotEmpty()
}

/** Pure reducer: (history, action) -> history. Framework-free, fully testable. */
object SketchReducer {

    fun reduce(history: SketchHistory, action: SketchAction): SketchHistory = when (action) {
        is SketchAction.Commit -> {
            if (action.points.size < 2) {
                history
            } else {
                val stroke = Stroke(
                    id = history.present.nextId,
                    tool = action.tool,
                    colorArgb = action.colorArgb,
                    widthPx = action.widthPx,
                    points = action.points,
                )
                val next = history.present.copy(
                    strokes = history.present.strokes + stroke,
                    nextId = history.present.nextId + 1,
                )
                history.copy(present = next, past = history.past + history.present, future = emptyList())
            }
        }

        SketchAction.Undo -> {
            val previous = history.past.lastOrNull() ?: return history
            history.copy(
                present = previous,
                past = history.past.dropLast(1),
                future = listOf(history.present) + history.future,
            )
        }

        SketchAction.Redo -> {
            val next = history.future.firstOrNull() ?: return history
            history.copy(
                present = next,
                past = history.past + history.present,
                future = history.future.drop(1),
            )
        }

        SketchAction.Clear -> {
            if (history.present.strokes.isEmpty()) {
                history
            } else {
                history.copy(
                    present = Sketch(nextId = history.present.nextId),
                    past = history.past + history.present,
                    future = emptyList(),
                )
            }
        }
    }
}
