package com.example.sketch

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.hypot

class SketchViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SketchUiState())
    val uiState: StateFlow<SketchUiState> = _uiState.asStateFlow()

    private var nextStrokeId = 1L

    fun onStrokeStart(position: Offset) {
        _uiState.update { state ->
            val stroke = StrokeData(
                id = nextStrokeId++,
                points = listOf(position),
                color = state.selectedColor,
                strokeWidthDp = state.brushSizeDp,
                isEraser = state.isEraserMode,
            )
            state.copy(
                activeStroke = stroke,
                activePointerPosition = position,
                isAdjustingBrushSize = false,
            )
        }
    }

    fun onStrokeMove(position: Offset) {
        _uiState.update { state ->
            val active = state.activeStroke ?: return@update state
            val last = active.points.lastOrNull()
            if (last != null && hypot(position.x - last.x, position.y - last.y) < MIN_POINT_DISTANCE_PX) {
                return@update state.copy(activePointerPosition = position)
            }
            state.copy(
                activeStroke = active.copy(points = active.points + position),
                activePointerPosition = position,
            )
        }
    }

    fun onStrokeEnd() {
        _uiState.update { state ->
            val active = state.activeStroke ?: return@update state.copy(activePointerPosition = null)
            // Keep completed strokes; ignore eraser strokes on an already blank canvas.
            val shouldRecord = !active.isEraser || state.completedStrokes.isNotEmpty()
            state.copy(
                completedStrokes = if (shouldRecord) state.completedStrokes + active else state.completedStrokes,
                activeStroke = null,
                activePointerPosition = null,
            )
        }
    }

    fun onBrushSizeChange(sizeDp: Float) {
        val clamped = sizeDp.coerceIn(MIN_BRUSH_SIZE_DP, MAX_BRUSH_SIZE_DP)
        _uiState.update { state ->
            state.copy(
                brushSizeDp = clamped,
                isAdjustingBrushSize = true,
            )
        }
    }

    fun onBrushSizeChangeFinished() {
        _uiState.update { state ->
            state.copy(isAdjustingBrushSize = false)
        }
    }

    fun onSelectColor(color: Color) {
        _uiState.update { state ->
            state.copy(
                selectedColor = color,
                isEraserMode = false,
            )
        }
    }

    fun onApplyCustomColor(color: Color) {
        _uiState.update { state ->
            state.copy(
                selectedColor = color,
                customColor = color,
                isEraserMode = false,
                isColorPickerOpen = false,
            )
        }
    }

    fun onSetEraserMode(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(isEraserMode = enabled)
        }
    }

    fun onToggleEraserMode() {
        _uiState.update { state ->
            state.copy(isEraserMode = !state.isEraserMode)
        }
    }

    fun onOpenColorPicker() {
        _uiState.update { state ->
            state.copy(isColorPickerOpen = true)
        }
    }

    fun onDismissColorPicker() {
        _uiState.update { state ->
            state.copy(isColorPickerOpen = false)
        }
    }

    fun onRequestReset() {
        if (_uiState.value.isCanvasEmpty) return
        _uiState.update { state ->
            state.copy(isResetDialogOpen = true)
        }
    }

    fun onDismissReset() {
        _uiState.update { state ->
            state.copy(isResetDialogOpen = false)
        }
    }

    fun onConfirmReset() {
        _uiState.update { state ->
            state.copy(
                completedStrokes = emptyList(),
                activeStroke = null,
                activePointerPosition = null,
                isResetDialogOpen = false,
                isEraserMode = false,
            )
        }
    }

    companion object {
        private const val MIN_POINT_DISTANCE_PX = 1.5f
    }
}
