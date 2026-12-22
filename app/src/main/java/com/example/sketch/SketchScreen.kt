package com.example.sketch

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sketch.components.BrushSizePreviewBadge
import com.example.sketch.components.ColorPickerSheet
import com.example.sketch.components.DrawingCanvas
import com.example.sketch.components.ResetCanvasDialog
import com.example.sketch.components.SketchBottomDock
import com.example.sketch.components.SketchTopBar

@Composable
fun SketchScreen(
    modifier: Modifier = Modifier,
    viewModel: SketchViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed blank archival canvas
        DrawingCanvas(
            completedStrokes = uiState.completedStrokes,
            activeStroke = uiState.activeStroke,
            brushSizeDp = uiState.brushSizeDp,
            isEraserMode = uiState.isEraserMode,
            isCanvasEmpty = uiState.isCanvasEmpty,
            activePointerPosition = uiState.activePointerPosition,
            onStrokeStart = viewModel::onStrokeStart,
            onStrokeMove = viewModel::onStrokeMove,
            onStrokeEnd = viewModel::onStrokeEnd,
            modifier = Modifier.fillMaxSize(),
        )

        // Minimal top floating bar: wordmark + Eraser mode toggle & Reset All
        SketchTopBar(
            selectedColor = uiState.selectedColor,
            isEraserMode = uiState.isEraserMode,
            isCanvasEmpty = uiState.isCanvasEmpty,
            onToggleEraser = viewModel::onToggleEraserMode,
            onRequestReset = viewModel::onRequestReset,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .displayCutoutPadding(),
        )

        // Centered floating preview showing exact stroke diameter while dragging the slider
        AnimatedVisibility(
            visible = uiState.isAdjustingBrushSize,
            enter = fadeIn() + scaleIn(initialScale = 0.85f, animationSpec = spring(stiffness = 600f)),
            exit = fadeOut() + scaleOut(targetScale = 0.9f),
            modifier = Modifier.align(Alignment.Center),
        ) {
            BrushSizePreviewBadge(
                brushSizeDp = uiState.brushSizeDp,
                color = uiState.selectedColor,
                isEraserMode = uiState.isEraserMode,
            )
        }

        // Bottom floating studio dock: Brush Size Slider + Color Picker
        SketchBottomDock(
            brushSizeDp = uiState.brushSizeDp,
            selectedColor = uiState.selectedColor,
            customColor = uiState.customColor,
            isUsingCustomColor = uiState.isUsingCustomColor,
            isEraserMode = uiState.isEraserMode,
            onBrushSizeChange = viewModel::onBrushSizeChange,
            onBrushSizeChangeFinished = viewModel::onBrushSizeChangeFinished,
            onSelectColor = viewModel::onSelectColor,
            onOpenColorPicker = viewModel::onOpenColorPicker,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .displayCutoutPadding(),
        )

        // Full spectrum custom color picker modal sheet
        if (uiState.isColorPickerOpen) {
            ColorPickerSheet(
                initialColor = uiState.customColor ?: uiState.selectedColor,
                onApply = viewModel::onApplyCustomColor,
                onDismiss = viewModel::onDismissColorPicker,
            )
        }

        // Confirmation dialog before wiping canvas
        if (uiState.isResetDialogOpen) {
            ResetCanvasDialog(
                onConfirm = viewModel::onConfirmReset,
                onDismiss = viewModel::onDismissReset,
            )
        }
    }
}
