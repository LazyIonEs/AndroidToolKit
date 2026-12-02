@file:OptIn(
    ExperimentalMaterial3ExpressiveApi::class,
)

package org.tool.kit.feature.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DriveFolderUpload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Highlights an empty workspace drop-target card in place without changing its layout bounds.
 */
@Composable
fun Modifier.emptyDropTargetCard(
    active: Boolean,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    inset: Dp = 1.dp,
): Modifier {
    val progress by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "empty-drop-target-card",
    )
    val clampedProgress = progress.coerceIn(0f, 1f)
    if (clampedProgress <= 0f) return this

    val dashProgress = rememberInfiniteTransition(label = "empty-drop-card-motion").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
        ),
        label = "empty-drop-card-dash",
    ).value
    val primaryColor = MaterialTheme.colorScheme.primary
    return drawWithContent {
        drawContent()
        val insetPx = inset.toPx()
        inset(horizontal = insetPx, vertical = insetPx) {
            if (size.width > 0f && size.height > 0f) {
                val outline = shape.createOutline(size, layoutDirection, this)
                val dashLength = 10.dp.toPx()
                val dashGap = 6.dp.toPx()
                drawOutline(
                    outline = outline,
                    color = primaryColor.copy(alpha = 0.08f * clampedProgress),
                )
                drawOutline(
                    outline = outline,
                    color = primaryColor.copy(alpha = 0.92f * clampedProgress),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(dashLength, dashGap),
                            phase = -dashProgress * (dashLength + dashGap),
                        ),
                    ),
                )
            }
        }
    }
}

/**
 * Softly dims secondary companion panels so the morphed drop-target card becomes the focal point.
 */
@Composable
fun Modifier.emptyDropCompanionDim(active: Boolean): Modifier {
    val alpha by animateFloatAsState(
        targetValue = if (active) 0.45f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "empty-drop-companion-dim",
    )
    val clampedAlpha = alpha.coerceIn(0f, 1f)
    return if (clampedAlpha >= 0.999f) {
        this
    } else {
        graphicsLayer { this.alpha = clampedAlpha }
    }
}

/**
 * Highlights a form card perimeter while files are dragged over the window, without blurring fields.
 */
@Composable
fun Modifier.formDropCardHighlight(
    active: Boolean,
    shape: Shape = CardDefaults.shape,
): Modifier {
    val highlightAlpha by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "form-drop-card-highlight",
    )
    val clampedAlpha = highlightAlpha.coerceIn(0f, 1f)
    val primaryColor = MaterialTheme.colorScheme.primary
    return if (clampedAlpha > 0f) {
        drawWithContent {
            drawContent()
            val outline = shape.createOutline(size, layoutDirection, this)
            drawOutline(
                outline = outline,
                color = primaryColor.copy(alpha = 0.04f * clampedAlpha),
            )
            drawOutline(
                outline = outline,
                color = primaryColor.copy(alpha = 0.65f * clampedAlpha),
                style = Stroke(width = 2.dp.toPx()),
            )
        }
    } else {
        this
    }
}

/**
 * Smoothly recedes a loaded workspace into an elevated rounded canvas while a drag is active,
 * giving the breathing drop border a real card perimeter to hug without overlapping content.
 */
@Composable
fun WorkspaceDropCanvas(
    receded: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val progress by animateFloatAsState(
        targetValue = if (receded) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "workspace-drop-recede",
    )
    val clampedProgress = progress.coerceIn(0f, 1f)
    val breatheProgress = if (clampedProgress > 0f) {
        rememberInfiniteTransition(label = "workspace-canvas-motion").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "workspace-canvas-breathe",
        ).value
    } else {
        0f
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val troughColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                if (clampedProgress > 0f) {
                    drawRect(color = troughColor.copy(alpha = clampedProgress))
                    drawRect(color = primaryColor.copy(alpha = 0.04f * clampedProgress))
                }
            },
    ) {
        val canvasModifier = if (clampedProgress > 0f) {
            Modifier
                .fillMaxSize()
                .padding((12.dp * clampedProgress).coerceAtLeast(0.dp))
                .graphicsLayer {
                    shape = RoundedCornerShape(16.dp * clampedProgress)
                    clip = true
                    shadowElevation = 10.dp.toPx() * clampedProgress
                }
                .drawBehind { drawRect(color = surfaceColor) }
                .drawWithContent {
                    drawContent()
                    val dockBackdropHeight = minOf(104.dp.toPx(), size.height)
                    if (dockBackdropHeight > 0f) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    surfaceColor.copy(alpha = 0.72f * clampedProgress),
                                ),
                                startY = size.height - dockBackdropHeight,
                                endY = size.height,
                            ),
                        )
                    }
                    drawRect(color = primaryColor.copy(alpha = 0.03f * clampedProgress))
                    val strokeWidth = 2.dp.toPx()
                    val halfStroke = strokeWidth / 2f
                    val rectWidth = (size.width - strokeWidth).coerceAtLeast(0f)
                    val rectHeight = (size.height - strokeWidth).coerceAtLeast(0f)
                    if (rectWidth > 0f && rectHeight > 0f) {
                        val borderAlpha = (0.62f + breatheProgress * 0.30f) * clampedProgress
                        drawRoundRect(
                            color = primaryColor.copy(alpha = borderAlpha),
                            topLeft = Offset(halfStroke, halfStroke),
                            size = Size(rectWidth, rectHeight),
                            cornerRadius = CornerRadius(
                                (16.dp.toPx() * clampedProgress - halfStroke).coerceAtLeast(0f),
                            ),
                            style = Stroke(width = strokeWidth),
                        )
                    }
                }
        } else {
            Modifier.fillMaxSize()
        }
        Box(modifier = canvasModifier) {
            content()
        }
    }
}

/**
 * Adaptive workspace drop overlay: blocks click-through across the whole workspace when empty
 * (while the underlying empty card morphs in place), or anchors a bottom floating drop dock above
 * the receded rounded workspace canvas when existing results are displayed.
 */
@Composable
fun WorkspaceDropOverlay(
    visible: Boolean,
    inPlaceEmpty: Boolean,
    title: String,
    subtitle: String,
    formats: List<String>,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.DriveFolderUpload,
    overlayTestTag: String? = null,
) {
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val enterScale = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val exitScale = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val enterSlide = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
    val exitSlide = MaterialTheme.motionScheme.fastSpatialSpec<androidx.compose.ui.unit.IntOffset>()

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(fastEffects),
        exit = fadeOut(fastEffects),
        label = "workspace-drop-overlay",
    ) {
        val primaryColor = MaterialTheme.colorScheme.primary
        val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
        val onPrimaryContainerColor = MaterialTheme.colorScheme.onPrimaryContainer

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (overlayTestTag != null) Modifier.testTag(overlayTestTag) else Modifier)
                // Consume all pointer events so clicks cannot leak through while dragging.
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    }
                },
        ) {
            if (inPlaceEmpty) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("file-drop-overlay"),
                )
            } else {
                val breatheProgress by rememberInfiniteTransition(label = "workspace-drop-dock-motion").animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "workspace-drop-breathe",
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                        .animateEnterExit(
                            enter = slideInVertically(enterSlide) { it / 2 } +
                                scaleIn(enterScale, initialScale = 0.94f),
                            exit = slideOutVertically(exitSlide) { it / 2 } +
                                scaleOut(exitScale, targetScale = 0.96f),
                        ),
                ) {
                    Surface(
                        modifier = Modifier
                            .testTag("workspace-drop-dock")
                            .widthIn(min = 320.dp, max = 520.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        tonalElevation = 8.dp,
                        shadowElevation = 12.dp,
                        border = BorderStroke(1.5.dp, primaryColor.copy(alpha = 0.72f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .testTag("file-drop-overlay")
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Surface(
                                modifier = Modifier.size(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = primaryContainerColor,
                                contentColor = onPrimaryContainerColor,
                                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.28f)),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .graphicsLayer {
                                                val scale = 0.97f + breatheProgress * 0.07f
                                                scaleX = scale
                                                scaleY = scale
                                            },
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f, fill = false),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (formats.isNotEmpty()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    formats.forEach { format ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = primaryContainerColor.copy(alpha = 0.78f),
                                            contentColor = onPrimaryContainerColor,
                                        ) {
                                            Text(
                                                text = format,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = FontFamily.Monospace,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Wraps an individual droppable form input with zero layout overhead at rest, revealing a
 * dashed container highlight, auto-fill label, and supported format pills while dragging.
 */
@Composable
fun FormDropTargetField(
    active: Boolean,
    hint: String,
    formats: List<String>,
    modifier: Modifier = Modifier,
    targetTestTag: String? = null,
    content: @Composable () -> Unit,
) {
    val highlightAlpha by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "form-drop-field-alpha",
    )
    val clampedAlpha = highlightAlpha.coerceIn(0f, 1f)
    val bottomPadding by animateDpAsState(
        targetValue = if (active) 6.dp else 0.dp,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "form-drop-field-padding",
    )
    val clampedBottomPadding = bottomPadding.coerceAtLeast(0.dp)
    val dashProgress = if (clampedAlpha > 0f) {
        val infiniteTransition = rememberInfiniteTransition(label = "form-drop-field-motion")
        val progress by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = LinearEasing),
            ),
            label = "form-drop-field-dash",
        )
        progress
    } else {
        0f
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer

    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                if (clampedAlpha > 0f) {
                    val left = 12.dp.toPx()
                    val rightInset = 8.dp.toPx()
                    val width = (size.width - left - rightInset).coerceAtLeast(0f)
                    val corner = CornerRadius(16.dp.toPx())
                    val dashLength = 8.dp.toPx()
                    val dashGap = 6.dp.toPx()
                    drawRoundRect(
                        color = primaryContainerColor.copy(alpha = 0.24f * clampedAlpha),
                        topLeft = Offset(left, 0f),
                        size = Size(width, size.height),
                        cornerRadius = corner,
                    )
                    drawRoundRect(
                        color = primaryColor.copy(alpha = 0.78f * clampedAlpha),
                        topLeft = Offset(left, 0f),
                        size = Size(width, size.height),
                        cornerRadius = corner,
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(
                                intervals = floatArrayOf(dashLength, dashGap),
                                phase = -dashProgress * (dashLength + dashGap),
                            ),
                        ),
                    )
                }
            }
            .padding(bottom = clampedBottomPadding),
    ) {
        AnimatedSectionVisibility(
            visible = active,
            label = "form-drop-field-hint",
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (targetTestTag != null) Modifier.testTag(targetTestTag) else Modifier)
                    .padding(start = 24.dp, end = 20.dp, top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FileUpload,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = primaryColor,
                    )
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryColor,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    formats.forEach { format ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = primaryContainerColor,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Text(
                                text = format,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                            )
                        }
                    }
                }
            }
        }
        content()
    }
}

/**
 * Floating top pill banner shown on form pages during a drag so the drop capability stays clear
 * even when individual target fields are scrolled out of view.
 */
@Composable
fun FormDropBanner(
    visible: Boolean,
    title: String,
    subtitle: String,
    formats: List<String>,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.DriveFolderUpload,
    bannerTestTag: String? = null,
) {
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val enterScale = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val exitScale = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val enterSlide = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
    val exitSlide = MaterialTheme.motionScheme.fastSpatialSpec<androidx.compose.ui.unit.IntOffset>()

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(fastEffects) +
            slideInVertically(enterSlide) { -it / 2 } +
            scaleIn(enterScale, initialScale = 0.94f),
        exit = fadeOut(fastEffects) +
            slideOutVertically(exitSlide) { -it / 2 } +
            scaleOut(exitScale, targetScale = 0.96f),
        label = "form-drop-banner",
    ) {
        Surface(
            modifier = Modifier
                .then(if (bannerTestTag != null) Modifier.testTag(bannerTestTag) else Modifier)
                .widthIn(max = 560.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
            ),
        ) {
            Row(
                modifier = Modifier
                    .testTag("file-drop-overlay")
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (formats.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        formats.forEach { format ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ) {
                                Text(
                                    text = format,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
