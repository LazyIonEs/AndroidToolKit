package org.tool.kit.feature.signature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.tool.kit.domain.repository.SavedSigningProfile
import org.tool.kit.feature.ui.AnimatedScaleVisibility
import org.tool.kit.feature.ui.PickerSmallFabButton
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.choose_signing_keystore
import org.tool.kit.shared.generated.resources.key_store_file

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SigningKeyPath(
    path: String,
    profiles: List<SavedSigningProfile>,
    isError: Boolean,
    pickKey: () -> Unit,
    pickingKey: Boolean = false,
    onPathChanged: (String) -> Unit,
    onProfileSelected: (SavedSigningProfile) -> Unit,
    pickerLoadingTestTag: String = "signing-key-picker-loading",
) {
    var expanded by remember { mutableStateOf(false) }
    var filtering by remember { mutableStateOf(false) }
    val options = remember(path, profiles, filtering) {
        val query = path.trim()
        if (filtering) profiles.filter { it.matches(query) } else profiles
    }
    val menuExpanded = expanded && options.isNotEmpty()
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 16.dp, bottom = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ExposedDropdownMenuBox(
            modifier = Modifier.weight(1f),
            expanded = menuExpanded,
            onExpandedChange = {
                expanded = it
                filtering = false
            },
        ) {
            OutlinedTextField(
                value = path,
                onValueChange = { value ->
                    onPathChanged(value)
                    filtering = true
                    val query = value.trim()
                    expanded = profiles.any { it.matches(query) }
                },
                modifier = Modifier.fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = profiles.isNotEmpty()),
                label = { Text(stringResource(Res.string.key_store_file), style = MaterialTheme.typography.labelLarge) },
                singleLine = true,
                isError = isError && !menuExpanded,
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                trailingIcon = {
                    AnimatedScaleVisibility(
                        visible = profiles.isNotEmpty(),
                        label = "signing-profiles-chevron",
                    ) {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = menuExpanded,
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.SecondaryEditable)
                                .minimumInteractiveComponentSize(),
                        )
                    }
                },
            )
            ExposedDropdownMenu(expanded = menuExpanded, onDismissRequest = { expanded = false }) {
                options.forEach { profile ->
                    DropdownMenuItem(
                        text = {
                            Column(Modifier.padding(vertical = 8.dp)) {
                                Text(profile.alias, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    profile.path,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                        onClick = {
                            expanded = false
                            onProfileSelected(profile)
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    )
                }
            }
        }
        val pickerLabel = stringResource(Res.string.choose_signing_keystore)
        TooltipBox(
            positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = { PlainTooltip { Text(pickerLabel) } },
            state = rememberTooltipState(),
        ) {
            PickerSmallFabButton(
                loading = pickingKey,
                contentDescription = pickerLabel,
                onClick = {
                    expanded = false
                    pickKey()
                },
                loadingTestTag = pickerLoadingTestTag,
            )
        }
    }
}

private fun SavedSigningProfile.matches(query: String): Boolean =
    path.contains(query, ignoreCase = true) || alias.contains(query, ignoreCase = true)
