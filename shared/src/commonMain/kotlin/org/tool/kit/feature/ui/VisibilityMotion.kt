@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package org.tool.kit.feature.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize

/**
 * Vertically expands and fades in a section using Material 3 Expressive motion tokens,
 * collapsing quickly on exit so disappearing elements leave the tree promptly.
 */
@Composable
fun AnimatedSectionVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    label: String = "section-visibility",
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    val enterEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val enterSpatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    val exitEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val exitSpatial = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(enterEffects) + expandVertically(enterSpatial),
        exit = shrinkVertically(exitSpatial) + fadeOut(exitEffects),
        label = label,
        content = content,
    )
}

/**
 * Horizontally expands and fades an inline element (such as trailing badges, counts, or action buttons).
 */
@Composable
fun AnimatedInlineVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    label: String = "inline-visibility",
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(effects) + expandHorizontally(spatial),
        exit = shrinkHorizontally(spatial) + fadeOut(effects),
        label = label,
        content = content,
    )
}

/**
 * Scales and fades an element in place (ideal for fixed-size icons or trailing clear buttons).
 */
@Composable
fun AnimatedScaleVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    label: String = "scale-visibility",
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(effects) + scaleIn(spatial, initialScale = 0.72f),
        exit = fadeOut(effects) + scaleOut(spatial, targetScale = 0.72f),
        label = label,
        content = content,
    )
}

/**
 * Crossfades between states using Material 3 Expressive effects tokens, optionally animating size changes.
 */
@Composable
fun <S> AnimatedFadeContent(
    targetState: S,
    modifier: Modifier = Modifier,
    contentKey: (S) -> Any? = { it },
    contentAlignment: Alignment = Alignment.TopStart,
    animateSize: Boolean = false,
    label: String = "fade-content",
    content: @Composable AnimatedContentScope.(S) -> Unit,
) {
    val enterEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val exitEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val sizeSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            (fadeIn(enterEffects) togetherWith fadeOut(exitEffects)) using
                (if (animateSize) SizeTransform(clip = false) { _, _ -> sizeSpec } else null)
        },
        contentAlignment = contentAlignment,
        label = label,
        contentKey = contentKey,
        content = content,
    )
}
