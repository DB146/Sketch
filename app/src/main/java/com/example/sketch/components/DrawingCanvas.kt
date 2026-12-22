package com.example.sketch.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.sketch.StrokeData
import com.example.sketch.buildSmoothPath
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary

@Composable
fun DrawingCanvas(
    completedStrokes: List<StrokeData>,
    activeStroke: StrokeData?,
    brushSizeDp: Float,
    isEraserMode: Boolean,
    isCanvasEmpty: Boolean,
    activePointerPosition: Offset?,
    onStrokeStart: (Offset) -> Unit,
    onStrokeMove: (Offset) -> Unit,
    onStrokeEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canvasDesc = stringResource(R.string.canvas_content_description)
    val cachedPaths = remember(completedStrokes) {
        completedStrokes.map { stroke ->
            stroke to buildSmoothPath(stroke.points)
        }
    }
    val activePath = remember(activeStroke) {
        activeStroke?.let { buildSmoothPath(it.points) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .semantics { contentDescription = canvasDesc }
            .testTag("drawing_canvas"),
    ) {
        // Subtle editorial empty state that vanishes on the first touch.
        AnimatedVisibility(
            visible = isCanvasEmpty,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 84.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Gesture,
                    contentDescription = null,
                    tint = InkTertiary.copy(alpha = 0.65f),
                    modifier = Modifier.size(30.dp),
                )
                Text(
                    text = stringResource(R.string.canvas_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkTertiary,
                )
            }
        }

        // Dedicated offscreen layer so eraser strokes punch clean holes via BlendMode.Clear
        // revealing the warm archival paper background beneath.
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        onStrokeStart(down.position)
                        down.consume()

                        var pointerId = down.id
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == pointerId }
                                ?: break

                            when (event.type) {
                                PointerEventType.Move -> {
                                    onStrokeMove(change.position)
                                    change.consume()
                                }
                                PointerEventType.Release -> {
                                    change.consume()
                                    onStrokeEnd()
                                    break
                                }
                                else -> {
                                    if (!change.pressed) {
                                        onStrokeEnd()
                                        break
                                    }
                                }
                            }
                        }
                    }
                },
        ) {
            cachedPaths.forEach { (stroke, path) ->
                drawStroke(stroke = stroke, path = path)
            }
            if (activeStroke != null && activePath != null) {
                drawStroke(stroke = activeStroke, path = activePath)
            }
        }

        // Crisp translucent cursor ring while erasing so the exact eraser diameter is visible.
        if (isEraserMode && activePointerPosition != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radiusPx = (brushSizeDp.dp.toPx()) * 0.5f
                drawCircle(
                    color = InkSecondary.copy(alpha = 0.14f),
                    radius = radiusPx,
                    center = activePointerPosition,
                )
                drawCircle(
                    color = InkSecondary.copy(alpha = 0.55f),
                    radius = radiusPx,
                    center = activePointerPosition,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
        }
    }
}

private fun DrawScope.drawStroke(
    stroke: StrokeData,
    path: Path,
) {
    val strokeWidthPx = stroke.strokeWidthDp.dp.toPx()
    val blendMode = if (stroke.isEraser) BlendMode.Clear else BlendMode.SrcOver
    val drawColor = if (stroke.isEraser) androidx.compose.ui.graphics.Color.Transparent else stroke.color

    if (stroke.points.size == 1) {
        drawCircle(
            color = drawColor,
            radius = strokeWidthPx * 0.5f,
            center = stroke.points.first(),
            blendMode = blendMode,
        )
    } else if (stroke.points.size >= 2) {
        drawPath(
            path = path,
            color = drawColor,
            style = Stroke(
                width = strokeWidthPx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
            blendMode = blendMode,
        )
    }
}
