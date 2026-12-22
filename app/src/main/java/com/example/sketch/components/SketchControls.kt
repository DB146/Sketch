package com.example.sketch.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixNormal
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.AutoFixNormal
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.sketch.CuratedInkSwatches
import com.example.sketch.InkSwatch
import com.example.sketch.MAX_BRUSH_SIZE_DP
import com.example.sketch.MIN_BRUSH_SIZE_DP
import kotlin.math.roundToInt

/**
 * Minimal top bar with a quiet wordmark indicator and a floating Eraser / Reset pill.
 */
@Composable
fun SketchTopBar(
    selectedColor: Color,
    isEraserMode: Boolean,
    isCanvasEmpty: Boolean,
    onToggleEraser: () -> Unit,
    onRequestReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Understated studio wordmark with live tool dot
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (isEraserMode) {
                    Canvas(modifier = Modifier.size(10.dp)) {
                        drawCircle(
                            color = Color(0xFF636366),
                            style = Stroke(
                                width = 1.6.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)),
                            ),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(selectedColor)
                            .border(0.5.dp, Color.Black.copy(alpha = 0.12f), CircleShape),
                    )
                }
                Text(
                    text = if (isEraserMode) {
                        stringResource(R.string.mode_eraser)
                    } else {
                        stringResource(R.string.app_name)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Part 3: Eraser mode toggle + Reset All button
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val eraserContainerColor by animateColorAsState(
                    targetValue = if (isEraserMode) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    },
                    animationSpec = spring(stiffness = 600f),
                    label = "eraser_container",
                )
                val eraserContentColor by animateColorAsState(
                    targetValue = if (isEraserMode) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    animationSpec = spring(stiffness = 600f),
                    label = "eraser_content",
                )
                val eraserCd = if (isEraserMode) {
                    stringResource(R.string.cd_toggle_brush)
                } else {
                    stringResource(R.string.cd_toggle_eraser)
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(eraserContainerColor)
                        .clickable(
                            role = Role.Switch,
                            onClick = onToggleEraser,
                        )
                        .semantics {
                            contentDescription = eraserCd
                            selected = isEraserMode
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("eraser_toggle_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (isEraserMode) {
                                Icons.Rounded.AutoFixNormal
                            } else {
                                Icons.Outlined.AutoFixNormal
                            },
                            contentDescription = null,
                            tint = eraserContentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.mode_eraser),
                            style = MaterialTheme.typography.labelLarge,
                            color = eraserContentColor,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .width(1.dp)
                        .height(22.dp)
                        .background(MaterialTheme.colorScheme.outline),
                )

                val resetTint = if (isCanvasEmpty) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                } else {
                    MaterialTheme.colorScheme.tertiary
                }
                val resetCd = stringResource(R.string.cd_reset_canvas)

                IconButton(
                    onClick = onRequestReset,
                    enabled = !isCanvasEmpty,
                    modifier = Modifier
                        .semantics { contentDescription = resetCd }
                        .testTag("reset_all_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = resetTint,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }
    }
}

/**
 * Floating 1:1 brush size preview pill displayed while adjusting the slider.
 */
@Composable
fun BrushSizePreviewBadge(
    brushSizeDp: Float,
    color: Color,
    isEraserMode: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (isEraserMode) {
                    val strokeColor = MaterialTheme.colorScheme.onSurfaceVariant
                    Canvas(modifier = Modifier.size(brushSizeDp.dp)) {
                        drawCircle(
                            color = strokeColor.copy(alpha = 0.14f),
                        )
                        drawCircle(
                            color = strokeColor,
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(brushSizeDp.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(0.5.dp, Color.Black.copy(alpha = 0.08f), CircleShape),
                    )
                }
            }
            Text(
                text = stringResource(R.string.label_size_value, brushSizeDp.roundToInt()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/**
 * Floating bottom studio dock housing the two core creation parts:
 * Part 1: Brush size slider with live scaled indicator & numeric readout.
 * Part 2: Curated artist ink palette + full spectrum custom color picker button.
 */
@Composable
fun SketchBottomDock(
    brushSizeDp: Float,
    selectedColor: Color,
    customColor: Color?,
    isUsingCustomColor: Boolean,
    isEraserMode: Boolean,
    onBrushSizeChange: (Float) -> Unit,
    onBrushSizeChangeFinished: () -> Unit,
    onSelectColor: (Color) -> Unit,
    onOpenColorPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.10f),
            ),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 6.dp),
        ) {
            // Part 1: Brush Size Slider
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val indicatorSizeDp by animateDpAsState(
                    targetValue = (brushSizeDp * 0.42f + 4f).coerceIn(6f, 24f).dp,
                    animationSpec = spring(stiffness = 700f),
                    label = "brush_indicator_size",
                )
                val sliderCd = stringResource(R.string.cd_brush_size_slider)

                // Live brush / eraser preview dot
                Box(
                    modifier = Modifier.size(28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isEraserMode) {
                        val outlineColor = MaterialTheme.colorScheme.onSurfaceVariant
                        Canvas(modifier = Modifier.size(indicatorSizeDp)) {
                            drawCircle(color = outlineColor.copy(alpha = 0.12f))
                            drawCircle(
                                color = outlineColor,
                                style = Stroke(width = 1.5.dp.toPx()),
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(indicatorSizeDp)
                                .clip(CircleShape)
                                .background(selectedColor)
                                .border(0.5.dp, Color.Black.copy(alpha = 0.1f), CircleShape),
                        )
                    }
                }

                Slider(
                    value = brushSizeDp,
                    onValueChange = onBrushSizeChange,
                    onValueChangeFinished = onBrushSizeChangeFinished,
                    valueRange = MIN_BRUSH_SIZE_DP..MAX_BRUSH_SIZE_DP,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = sliderCd }
                        .testTag("brush_size_slider"),
                )

                Text(
                    text = "${brushSizeDp.roundToInt()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .widthIn(min = 24.dp)
                        .testTag("brush_size_value"),
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
            )

            // Part 2: Color Picker Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                CuratedInkSwatches.forEach { swatch ->
                    InkSwatchItem(
                        swatch = swatch,
                        isSelected = !isEraserMode && selectedColor == swatch.color,
                        onClick = { onSelectColor(swatch.color) },
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                CustomColorButton(
                    customColor = customColor,
                    isSelected = !isEraserMode && isUsingCustomColor,
                    onClick = onOpenColorPicker,
                )
            }
        }
    }
}

@Composable
private fun InkSwatchItem(
    swatch: InkSwatch,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "swatch_scale",
    )
    val swatchName = stringResource(swatch.nameRes)
    val cd = stringResource(R.string.cd_color_swatch) + ": " + swatchName

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 22.dp),
                onClick = onClick,
            )
            .semantics {
                contentDescription = cd
                role = Role.RadioButton
                selected = isSelected
            }
            .testTag("color_swatch_${swatchName.lowercase()}"),
        contentAlignment = Alignment.Center,
    ) {
        // Outer active selection ring
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .scale(scale)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
            )
        }
        // Inner color dot
        Box(
            modifier = Modifier
                .size(24.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(swatch.color)
                .border(0.75.dp, Color.Black.copy(alpha = 0.12f), CircleShape),
        )
    }
}

@Composable
private fun CustomColorButton(
    customColor: Color?,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val spectrumBrush = remember {
        Brush.sweepGradient(
            colors = listOf(
                Color(0xFFFF3B30),
                Color(0xFFFF9500),
                Color(0xFFFFCC00),
                Color(0xFF34C759),
                Color(0xFF007AFF),
                Color(0xFF5856D6),
                Color(0xFFFF2D55),
                Color(0xFFFF3B30),
            ),
        )
    }
    val cd = stringResource(R.string.cd_custom_color)

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 22.dp),
                onClick = onClick,
            )
            .semantics {
                contentDescription = cd
                role = Role.Button
                selected = isSelected
            }
            .testTag("custom_color_button"),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
            )
        }
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(spectrumBrush),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(customColor ?: MaterialTheme.colorScheme.surface)
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (customColor == null) {
                    Icon(
                        imageVector = Icons.Rounded.Colorize,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ResetCanvasDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
            )
        },
        title = {
            Text(
                text = stringResource(R.string.reset_dialog_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.reset_dialog_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag("reset_confirm_button"),
            ) {
                Text(
                    text = stringResource(R.string.reset_dialog_confirm),
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("reset_cancel_button"),
            ) {
                Text(
                    text = stringResource(R.string.reset_dialog_cancel),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
    )
}
