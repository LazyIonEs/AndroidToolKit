@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class
)

package org.tool.kit.feature.apk

import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import org.tool.kit.feature.ui.ActionLoadingContent
import org.tool.kit.feature.ui.AnimatedFadeContent
import org.tool.kit.feature.ui.WorkspaceDropCanvas
import org.tool.kit.feature.ui.WorkspaceDropOverlay
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.apk_info_pick
import org.tool.kit.shared.generated.resources.apk_info_replace
import org.tool.kit.shared.generated.resources.drop_apk_read_title
import org.tool.kit.shared.generated.resources.drop_apk_replace_title
import org.tool.kit.shared.generated.resources.drop_apk_subtitle

/** 复用公共拖入动画与状态切换动效，操作与数据读取仍交由 Route/ViewModel。 */
@Composable
fun ApkInformationScreen(
    state: ApkInformationUiState,
    useDarkTheme: Boolean,
    onIntent: (ApkInformationIntent) -> Unit,
    onPickFile: () -> Unit,
    dragging: Boolean,
    dropTarget: DragAndDropTarget,
    pickingFile: Boolean = false,
) {
    val showDrop = dragging && !state.busy
    Box(
        Modifier.fillMaxSize().testTag("apk-information-page")
            .dragAndDropTarget(shouldStartDragAndDrop = { !state.busy }, target = dropTarget)
    ) {
        WorkspaceDropCanvas(
            receded = showDrop && state.result != null,
            modifier = Modifier.fillMaxSize(),
        ) {
            Surface(Modifier.fillMaxSize()) {
                AnimatedFadeContent(
                    targetState = state,
                    modifier = Modifier.fillMaxSize(),
                    contentKey = { it.result != null },
                    label = "APK read state",
                ) { displayed ->
                    val result = displayed.result
                    Box(Modifier.fillMaxSize()) {
                        if (result == null) {
                            ApkInformationEmptyState(
                                pickingFile = pickingFile || displayed.busy,
                                dragging = showDrop,
                            ) {
                                if (state.result == null && !state.busy) onPickFile()
                            }
                        } else {
                            val isActiveResult =
                                state.phase == ApkInformationPhase.Result && state.inputFile == displayed.inputFile
                            ApkInformationResult(
                                result = result,
                                inputFile = displayed.inputFile,
                                dark = useDarkTheme,
                                active = isActiveResult,
                                ruleIcons = displayed.ruleIcons,
                                ruleDetails = displayed.ruleDetails,
                                rulesMetadata = displayed.rulesMetadata,
                                updatingRules = displayed.updatingRules,
                                manifestPreview = displayed.manifestPreview,
                                entryPreview = displayed.entryPreview,
                                onPickFile = { if (state.phase == ApkInformationPhase.Result) onPickFile() },
                                onLoadRuleDetail = { uuid, ruleId, force ->
                                    if (isActiveResult) onIntent(ApkInformationIntent.LoadRuleDetail(uuid, ruleId, force))
                                },
                                onOpenUrl = { url ->
                                    if (isActiveResult) onIntent(ApkInformationIntent.OpenUrl(url))
                                },
                                onUpdateRules = {
                                    if (isActiveResult) onIntent(ApkInformationIntent.UpdateLibRules)
                                },
                                onOpenManifest = {
                                    if (isActiveResult) onIntent(ApkInformationIntent.LoadManifestPreview)
                                },
                                onPreviewFile = { path, kind ->
                                    if (isActiveResult) onIntent(ApkInformationIntent.PreviewArchiveEntry(path, kind))
                                },
                                onCloseEntryPreview = {
                                    if (isActiveResult) onIntent(ApkInformationIntent.CloseArchiveEntryPreview)
                                },
                                pickingFile = pickingFile || displayed.busy,
                            ) {
                                if (isActiveResult) {
                                    onIntent(ApkInformationIntent.CopyText(it))
                                }
                            }
                        }
                    }
                }
            }
        }
        // Cover the identity header and the complete workspace; block click-through during a drop.
        WorkspaceDropOverlay(
            visible = showDrop,
            inPlaceEmpty = state.result == null,
            title = stringResource(if (state.result != null) Res.string.drop_apk_replace_title else Res.string.drop_apk_read_title),
            subtitle = stringResource(Res.string.drop_apk_subtitle),
            formats = listOf(".apk"),
            icon = Icons.Outlined.Android,
            modifier = Modifier.matchParentSize(),
            overlayTestTag = "apk-drop-animation",
        )
    }
}

@Composable
internal fun ApkSelectButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    replace: Boolean = false,
    loading: Boolean = false,
    fillWidth: Boolean = false,
) {
    ActionLoadingContent(
        loading = loading,
        modifier = modifier,
        containerColor = if (replace) LoadingIndicatorDefaults.containedContainerColor else MaterialTheme.colorScheme.primary,
        indicatorColor = if (replace) LoadingIndicatorDefaults.containedIndicatorColor else MaterialTheme.colorScheme.onPrimary,
        loadingTestTag = "apk-pick-file-loading",
    ) {
        val buttonModifier = (if (fillWidth) Modifier.fillMaxWidth() else Modifier).testTag("apk-pick-file")
        val content: @Composable RowScope.() -> Unit = {
            Icon(Icons.Outlined.FolderOpen, null, Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(stringResource(if (replace) Res.string.apk_info_replace else Res.string.apk_info_pick))
        }
        if (replace) FilledTonalButton(onClick, buttonModifier, content = content)
        else Button(onClick, buttonModifier, content = content)
    }
}
