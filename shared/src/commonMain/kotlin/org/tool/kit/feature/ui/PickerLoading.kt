package org.tool.kit.feature.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * Transitions an interactive trigger or primary action button between its normal button content and a
 * Material 3 Expressive [ContainedLoadingIndicator] using smooth scale, fade, and size transitions.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ActionLoadingContent(
    loading: Boolean,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.Center,
    indicatorSize: Dp = 48.dp,
    indicatorSlotSize: Dp = indicatorSize,
    containerColor: Color = LoadingIndicatorDefaults.containedContainerColor,
    indicatorColor: Color = LoadingIndicatorDefaults.containedIndicatorColor,
    loadingTestTag: String? = null,
    label: String = "action-loading",
    content: @Composable () -> Unit,
) {
    val enterEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val enterSpatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val exitEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val exitSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val sizeSpatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    AnimatedContent(
        targetState = loading,
        modifier = modifier,
        transitionSpec = {
            (fadeIn(enterEffects) + scaleIn(enterSpatial, initialScale = 0.72f)) togetherWith
                (fadeOut(exitEffects) + scaleOut(exitSpatial, targetScale = 0.72f)) using
                SizeTransform(clip = false) { _, _ -> sizeSpatial }
        },
        contentAlignment = contentAlignment,
        label = label,
    ) { isLoading ->
        if (isLoading) {
            Box(
                modifier = Modifier.size(indicatorSlotSize),
                contentAlignment = Alignment.Center,
            ) {
                ContainedLoadingIndicator(
                    modifier = Modifier
                        .size(indicatorSize)
                        .then(if (loadingTestTag != null) Modifier.testTag(loadingTestTag) else Modifier),
                    containerColor = containerColor,
                    indicatorColor = indicatorColor,
                )
            }
        } else {
            content()
        }
    }
}

/**
 * Transitions a file/folder picker trigger between its normal button content and a
 * Material 3 Expressive [ContainedLoadingIndicator] while the native picker dialog is initializing.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PickerLoadingContent(
    loading: Boolean,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.Center,
    indicatorSize: Dp = 48.dp,
    indicatorSlotSize: Dp = indicatorSize,
    containerColor: Color = LoadingIndicatorDefaults.containedContainerColor,
    indicatorColor: Color = LoadingIndicatorDefaults.containedIndicatorColor,
    loadingTestTag: String? = null,
    content: @Composable () -> Unit,
) {
    ActionLoadingContent(
        loading = loading,
        modifier = modifier,
        contentAlignment = contentAlignment,
        indicatorSize = indicatorSize,
        indicatorSlotSize = indicatorSlotSize,
        containerColor = containerColor,
        indicatorColor = indicatorColor,
        loadingTestTag = loadingTestTag,
        label = "picker-loading",
        content = content,
    )
}

/**
 * Compact folder picker FAB that preserves a 48dp layout slot while transitioning to a 40dp
 * [ContainedLoadingIndicator] so adjacent text fields never reflow.
 */
@Composable
fun PickerSmallFabButton(
    loading: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loadingTestTag: String? = null,
) {
    PickerLoadingContent(
        loading = loading,
        modifier = modifier,
        indicatorSize = 40.dp,
        indicatorSlotSize = 48.dp,
        loadingTestTag = loadingTestTag,
    ) {
        SmallFloatingActionButton(onClick = onClick) {
            Icon(Icons.Rounded.FolderOpen, contentDescription = contentDescription)
        }
    }
}
