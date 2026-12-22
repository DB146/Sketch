package com.example.sketch

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.R
import com.example.ui.theme.SwatchCobalt
import com.example.ui.theme.SwatchForest
import com.example.ui.theme.SwatchGraphite
import com.example.ui.theme.SwatchIndigo
import com.example.ui.theme.SwatchInk
import com.example.ui.theme.SwatchOchre
import com.example.ui.theme.SwatchSienna
import com.example.ui.theme.SwatchVermilion

const val MIN_BRUSH_SIZE_DP = 2f
const val MAX_BRUSH_SIZE_DP = 48f
const val DEFAULT_BRUSH_SIZE_DP = 6f

@Immutable
data class InkSwatch(
    val color: Color,
    @param:StringRes val nameRes: Int,
)

val CuratedInkSwatches: List<InkSwatch> = listOf(
    InkSwatch(SwatchInk, R.string.color_name_ink),
    InkSwatch(SwatchGraphite, R.string.color_name_graphite),
    InkSwatch(SwatchVermilion, R.string.color_name_vermilion),
    InkSwatch(SwatchSienna, R.string.color_name_sienna),
    InkSwatch(SwatchOchre, R.string.color_name_ochre),
    InkSwatch(SwatchForest, R.string.color_name_forest),
    InkSwatch(SwatchCobalt, R.string.color_name_cobalt),
    InkSwatch(SwatchIndigo, R.string.color_name_indigo),
)

@Immutable
data class StrokeData(
    val id: Long,
    val points: List<Offset>,
    val color: Color,
    val strokeWidthDp: Float,
    val isEraser: Boolean,
)

@Immutable
data class SketchUiState(
    val completedStrokes: List<StrokeData> = emptyList(),
    val activeStroke: StrokeData? = null,
    val selectedColor: Color = SwatchInk,
    val customColor: Color? = null,
    val brushSizeDp: Float = DEFAULT_BRUSH_SIZE_DP,
    val isEraserMode: Boolean = false,
    val isAdjustingBrushSize: Boolean = false,
    val isColorPickerOpen: Boolean = false,
    val isResetDialogOpen: Boolean = false,
    val activePointerPosition: Offset? = null,
) {
    val hasInk: Boolean
        get() = completedStrokes.any { !it.isEraser } || (activeStroke != null && !activeStroke.isEraser)

    val isCanvasEmpty: Boolean
        get() = completedStrokes.isEmpty() && activeStroke == null

    val isUsingCustomColor: Boolean
        get() = customColor != null && selectedColor == customColor &&
            CuratedInkSwatches.none { it.color == selectedColor }
}

/**
 * Builds a smooth quadratic Bezier path from raw pointer samples.
 */
fun buildSmoothPath(points: List<Offset>): Path {
    val path = Path()
    if (points.size < 2) return path

    path.moveTo(points[0].x, points[0].y)
    if (points.size == 2) {
        path.lineTo(points[1].x, points[1].y)
        return path
    }

    for (i in 1 until points.size - 1) {
        val prev = points[i]
        val next = points[i + 1]
        val midX = (prev.x + next.x) * 0.5f
        val midY = (prev.y + next.y) * 0.5f
        path.quadraticTo(prev.x, prev.y, midX, midY)
    }

    val last = points.last()
    path.lineTo(last.x, last.y)
    return path
}
