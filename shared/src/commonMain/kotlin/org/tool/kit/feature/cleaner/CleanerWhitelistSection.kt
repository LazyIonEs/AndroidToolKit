package org.tool.kit.feature.cleaner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.tool.kit.domain.cleaner.CleanerRuleIssue
import org.tool.kit.domain.cleaner.CleanerTarget
import org.tool.kit.domain.cleaner.CleanerWhitelistItem
import org.tool.kit.feature.ui.PickerLoadingContent
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.cleaner_invalid_whitelist
import org.tool.kit.shared.generated.resources.cleaner_whitelist
import org.tool.kit.shared.generated.resources.cleaner_whitelist_add_file
import org.tool.kit.shared.generated.resources.cleaner_whitelist_add_folder
import org.tool.kit.shared.generated.resources.cleaner_whitelist_clear
import org.tool.kit.shared.generated.resources.cleaner_whitelist_empty
import org.tool.kit.shared.generated.resources.cleaner_whitelist_empty_summary
import org.tool.kit.shared.generated.resources.cleaner_whitelist_help
import org.tool.kit.shared.generated.resources.cleaner_whitelist_remove
import org.tool.kit.shared.generated.resources.cleaner_whitelist_summary

/** Collapsible whitelist card for protecting specific files and folders from scanning and deletion. */
@Composable
internal fun WhitelistSection(
    whitelist: List<CleanerWhitelistItem>,
    invalid: Boolean,
    editable: Boolean,
    expanded: Boolean,
    pickingFolder: Boolean,
    pickingFile: Boolean,
    onToggle: () -> Unit,
    onAddFolder: () -> Unit,
    onAddFiles: () -> Unit,
    onRemove: (String) -> Unit,
    onClear: () -> Unit,
) {
    val fileCount = whitelist.count { it.target == CleanerTarget.FILE }
    val folderCount = whitelist.count { it.target == CleanerTarget.DIRECTORY }
    val title = stringResource(Res.string.cleaner_whitelist)
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp).testTag("cleaner-whitelist"),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth().testTag("cleaner-whitelist-header")
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(onClick = onToggle)
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Outlined.Shield,
                    null,
                    Modifier.size(24.dp),
                    tint = if (invalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    RuleContentSwap(
                        Triple(invalid, whitelist.size, fileCount to folderCount),
                        label = "whitelist-subtitle",
                    ) { (hasError, total, counts) ->
                        val text = when {
                            hasError -> stringResource(Res.string.cleaner_invalid_whitelist)
                            total == 0 -> stringResource(Res.string.cleaner_whitelist_empty_summary)
                            else -> stringResource(
                                Res.string.cleaner_whitelist_summary,
                                total,
                                counts.first,
                                counts.second,
                            )
                        }
                        Text(
                            text,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(
                    onClick = onToggle,
                    modifier = Modifier.testTag("cleaner-whitelist-toggle"),
                ) {
                    CleanerExpandIcon(expanded, title)
                }
            }
            AnimatedVisibility(expanded, enter = ruleContentEnter, exit = ruleContentExit) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(
                            stringResource(Res.string.cleaner_whitelist_help),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            itemVerticalAlignment = Alignment.CenterVertically,
                        ) {
                            PickerLoadingContent(
                                loading = pickingFolder,
                                indicatorSize = 32.dp,
                                indicatorSlotSize = 40.dp,
                                loadingTestTag = "cleaner-whitelist-add-folder-loading",
                            ) {
                                FilledTonalButton(
                                    onClick = onAddFolder,
                                    enabled = editable,
                                    modifier = Modifier.testTag("cleaner-whitelist-add-folder"),
                                ) {
                                    Icon(Icons.Outlined.CreateNewFolder, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(Res.string.cleaner_whitelist_add_folder))
                                }
                            }
                            PickerLoadingContent(
                                loading = pickingFile,
                                indicatorSize = 32.dp,
                                indicatorSlotSize = 40.dp,
                                loadingTestTag = "cleaner-whitelist-add-file-loading",
                            ) {
                                FilledTonalButton(
                                    onClick = onAddFiles,
                                    enabled = editable,
                                    modifier = Modifier.testTag("cleaner-whitelist-add-file"),
                                ) {
                                    Icon(Icons.Outlined.NoteAdd, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(Res.string.cleaner_whitelist_add_file))
                                }
                            }
                            if (whitelist.isNotEmpty()) {
                                TextButton(
                                    onClick = onClear,
                                    enabled = editable,
                                    modifier = Modifier.testTag("cleaner-whitelist-clear"),
                                ) {
                                    Icon(Icons.Outlined.DeleteSweep, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(Res.string.cleaner_whitelist_clear))
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (whitelist.isEmpty()) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainer,
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Outlined.Info,
                                        null,
                                        Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        stringResource(Res.string.cleaner_whitelist_empty),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainer,
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    whitelist.forEachIndexed { index, item ->
                                        key(item.path) {
                                            if (index > 0) {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            }
                                            WhitelistEntryRow(
                                                item = item,
                                                editable = editable,
                                                onRemove = { onRemove(item.path) },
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

@Composable
private fun WhitelistEntryRow(
    item: CleanerWhitelistItem,
    editable: Boolean,
    onRemove: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth()
            .testTag("whitelist-item-${item.path}")
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (item.target == CleanerTarget.FILE) Icons.Outlined.Description else Icons.Outlined.Folder,
            null,
            Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                whitelistDisplayName(item.path),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                item.path,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(
            onClick = onRemove,
            enabled = editable,
            modifier = Modifier.testTag("whitelist-remove-${item.path}"),
        ) {
            Icon(
                Icons.Outlined.Close,
                stringResource(Res.string.cleaner_whitelist_remove),
                Modifier.size(18.dp),
            )
        }
    }
}
