package org.tool.kit.feature.setting

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.tool.kit.feature.ui.AnimatedScaleVisibility
import org.tool.kit.feature.ui.PickerSmallFabButton
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.cancel
import org.tool.kit.shared.generated.resources.choose_signing_keystore
import org.tool.kit.shared.generated.resources.key_alias
import org.tool.kit.shared.generated.resources.key_password
import org.tool.kit.shared.generated.resources.key_store_file
import org.tool.kit.shared.generated.resources.key_store_password
import org.tool.kit.shared.generated.resources.signing_profile_load_failed
import org.tool.kit.shared.generated.resources.signing_profiles_add
import org.tool.kit.shared.generated.resources.signing_profiles_add_title
import org.tool.kit.shared.generated.resources.signing_profiles_alias_password_invalid
import org.tool.kit.shared.generated.resources.signing_profiles_back
import org.tool.kit.shared.generated.resources.signing_profiles_clear_search
import org.tool.kit.shared.generated.resources.signing_profiles_complete_fields
import org.tool.kit.shared.generated.resources.signing_profiles_count
import org.tool.kit.shared.generated.resources.signing_profiles_delete
import org.tool.kit.shared.generated.resources.signing_profiles_delete_message
import org.tool.kit.shared.generated.resources.signing_profiles_delete_title
import org.tool.kit.shared.generated.resources.signing_profiles_edit
import org.tool.kit.shared.generated.resources.signing_profiles_edit_title
import org.tool.kit.shared.generated.resources.signing_profiles_empty_description
import org.tool.kit.shared.generated.resources.signing_profiles_empty_title
import org.tool.kit.shared.generated.resources.signing_profiles_file_missing
import org.tool.kit.shared.generated.resources.signing_profiles_filtered_count
import org.tool.kit.shared.generated.resources.signing_profiles_hide_password
import org.tool.kit.shared.generated.resources.signing_profiles_manager_title
import org.tool.kit.shared.generated.resources.signing_profiles_no_match
import org.tool.kit.shared.generated.resources.signing_profiles_overwrite_warning
import org.tool.kit.shared.generated.resources.signing_profiles_ready_to_save
import org.tool.kit.shared.generated.resources.signing_profiles_retry
import org.tool.kit.shared.generated.resources.signing_profiles_save
import org.tool.kit.shared.generated.resources.signing_profiles_search
import org.tool.kit.shared.generated.resources.signing_profiles_show_password
import org.tool.kit.shared.generated.resources.signing_profiles_store_password_invalid
import org.tool.kit.shared.generated.resources.signing_profiles_validating

@Composable
fun SigningProfilesScreen(
    state: SigningProfilesUiState,
    onIntent: (SigningProfilesIntent) -> Unit,
    onPickKey: () -> Unit,
    pickingKey: Boolean = false,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val notice = state.notice
    val noticeMessage = notice?.let { stringResource(it.message) }
    LaunchedEffect(notice?.id) {
        if (notice != null && noticeMessage != null) {
            snackbarHostState.showSnackbar(noticeMessage)
            onIntent(SigningProfilesIntent.DismissNotice(notice.id))
        }
    }

    var cachedEditor by remember { mutableStateOf(state.editor) }
    if (state.editor != null) {
        cachedEditor = state.editor
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        AnimatedContent(
            targetState = state.editor != null,
            modifier = Modifier.fillMaxSize().padding(padding),
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
            },
            label = "signing-profiles-mode",
        ) { editing ->
            LaunchedEffect(editing, state.editor == null) {
                if (!editing && state.editor == null) {
                    cachedEditor = null
                }
            }
            if (editing) {
                val editor = state.editor ?: cachedEditor
                if (editor != null) {
                    SigningProfileEditorView(
                        editor = editor,
                        interactive = state.editor != null && !editor.saving,
                        willOverwriteExisting = state.editorWillOverwriteExisting(),
                        onIntent = onIntent,
                        onPickKey = onPickKey,
                        pickingKey = pickingKey,
                    )
                }
            } else {
                SigningProfilesListView(
                    state = state,
                    onIntent = onIntent,
                )
            }
        }
    }

    val deletingProfile = state.deletingProfile
    if (deletingProfile != null) {
        AlertDialog(
            onDismissRequest = { onIntent(SigningProfilesIntent.DismissDelete) },
            title = { Text(stringResource(Res.string.signing_profiles_delete_title)) },
            text = {
                Text(
                    stringResource(
                        Res.string.signing_profiles_delete_message,
                        deletingProfile.alias,
                        deletingProfile.path,
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { onIntent(SigningProfilesIntent.ConfirmDelete) },
                    enabled = !state.deleting,
                    modifier = Modifier.testTag("signing-profile-delete-confirm"),
                ) {
                    Text(
                        text = stringResource(Res.string.signing_profiles_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { onIntent(SigningProfilesIntent.DismissDelete) },
                    enabled = !state.deleting,
                ) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun SigningProfilesListView(
    state: SigningProfilesUiState,
    onIntent: (SigningProfilesIntent) -> Unit,
) {
    val filteredItems = state.filteredItems
    Column(Modifier.fillMaxSize()) {
        Surface {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 880.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.signing_profiles_manager_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        val countText = if (state.searchQuery.isNotBlank() && state.items.isNotEmpty()) {
                            stringResource(
                                Res.string.signing_profiles_filtered_count,
                                filteredItems.size,
                                state.items.size,
                            )
                        } else {
                            stringResource(Res.string.signing_profiles_count, state.items.size)
                        }
                        Text(
                            text = countText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilledTonalButton(
                        onClick = { onIntent(SigningProfilesIntent.StartAdd) },
                        enabled = !state.loading && !state.busy,
                        modifier = Modifier.testTag("signing-profiles-add"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(Res.string.signing_profiles_add))
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            when {
                state.loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                state.loadFailed -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.signing_profile_load_failed),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center,
                            )
                            OutlinedButton(onClick = { onIntent(SigningProfilesIntent.Refresh) }) {
                                Text(stringResource(Res.string.signing_profiles_retry))
                            }
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.widthIn(max = 880.dp).fillMaxSize(),
                    ) {
                        if (state.items.isNotEmpty() || state.searchQuery.isNotBlank()) {
                            val searchLabel = stringResource(Res.string.signing_profiles_search)
                            val searchField = rememberBufferedTextFieldState(state.searchQuery) {
                                onIntent(SigningProfilesIntent.SearchQueryChanged(it))
                            }
                            OutlinedTextField(
                                value = searchField.input,
                                onValueChange = searchField::onInputChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 12.dp)
                                    .testTag("signing-profiles-search")
                                    .semantics { contentDescription = searchLabel },
                                singleLine = true,
                                shape = MaterialTheme.shapes.small,
                                placeholder = {
                                    Text(
                                        text = searchLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                trailingIcon = {
                                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                        AnimatedScaleVisibility(
                                            visible = searchField.input.text.isNotEmpty(),
                                            label = "signing-profiles-search-clear",
                                        ) {
                                            IconButton(
                                                onClick = searchField::clear,
                                                modifier = Modifier.testTag("signing-profiles-search-clear"),
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Close,
                                                    contentDescription = stringResource(Res.string.signing_profiles_clear_search),
                                                )
                                            }
                                        }
                                    }
                                },
                            )
                        }

                        when {
                            state.items.isEmpty() -> {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(
                                        modifier = Modifier.padding(24.dp).widthIn(max = 420.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.VpnKey,
                                            contentDescription = null,
                                            modifier = Modifier.size(40.dp),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = stringResource(Res.string.signing_profiles_empty_title),
                                            style = MaterialTheme.typography.titleMedium,
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(
                                            text = stringResource(Res.string.signing_profiles_empty_description),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        FilledTonalButton(
                                            onClick = { onIntent(SigningProfilesIntent.StartAdd) },
                                            enabled = !state.busy,
                                        ) {
                                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(stringResource(Res.string.signing_profiles_add))
                                        }
                                    }
                                }
                            }

                            filteredItems.isEmpty() -> {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.signing_profiles_no_match),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        TextButton(onClick = { onIntent(SigningProfilesIntent.SearchQueryChanged("")) }) {
                                            Text(stringResource(Res.string.signing_profiles_clear_search))
                                        }
                                    }
                                }
                            }

                            else -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize().testTag("signing-profiles-list"),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                ) {
                                    itemsIndexed(
                                        items = filteredItems,
                                        key = { _, item -> "${item.profile.path}\u0000${item.profile.alias}" },
                                    ) { index, item ->
                                        val isLoadingThis = state.loadingProfile == item.profile
                                        SigningProfileRow(
                                            item = item,
                                            index = index,
                                            enabled = !state.busy,
                                            loading = isLoadingThis,
                                            onEdit = { onIntent(SigningProfilesIntent.StartEdit(item.profile)) },
                                            onDelete = { onIntent(SigningProfilesIntent.RequestDelete(item.profile)) },
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant,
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

@Composable
private fun SigningProfileRow(
    item: SigningProfileItemUi,
    index: Int,
    enabled: Boolean,
    loading: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val fileMissing = item.fileExists == false
    Surface(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("signing-profile-item-$index"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable(enabled = enabled, onClick = onEdit)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.VpnKey,
                contentDescription = null,
                tint = if (fileMissing) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.profile.alias,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.profile.path,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (fileMissing) {
                    Text(
                        text = stringResource(Res.string.signing_profiles_file_missing),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                IconButton(
                    onClick = onEdit,
                    enabled = enabled,
                    modifier = Modifier.testTag("signing-profile-edit-$index"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(Res.string.signing_profiles_edit),
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                enabled = enabled,
                modifier = Modifier.testTag("signing-profile-delete-$index"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(Res.string.signing_profiles_delete),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SigningProfileEditorView(
    editor: SigningProfileEditorState,
    interactive: Boolean,
    willOverwriteExisting: Boolean,
    onIntent: (SigningProfilesIntent) -> Unit,
    onPickKey: () -> Unit,
    pickingKey: Boolean,
) {
    var storePasswordVisible by remember { mutableStateOf(false) }
    var aliasPasswordVisible by remember { mutableStateOf(false) }
    var aliasMenuExpanded by remember { mutableStateOf(false) }
    val pathField = rememberBufferedTextFieldState(editor.credentials.path, editor.original) {
        onIntent(SigningProfilesIntent.EditorKeyPathChanged(it))
    }
    val storePasswordField = rememberBufferedTextFieldState(editor.credentials.storePassword, editor.original) {
        onIntent(SigningProfilesIntent.EditorStorePasswordChanged(it))
    }
    val aliasPasswordField = rememberBufferedTextFieldState(editor.credentials.aliasPassword, editor.original) {
        onIntent(SigningProfilesIntent.EditorAliasPasswordChanged(it))
    }
    val aliases = editor.credentials.aliases
    val selectedAlias = editor.selectedAlias.orEmpty()

    Column(Modifier.fillMaxSize()) {
        Surface {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = { onIntent(SigningProfilesIntent.CancelEditor) },
                        enabled = interactive,
                        modifier = Modifier.testTag("signing-profile-editor-back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(Res.string.signing_profiles_back),
                        )
                    }
                    Text(
                        text = stringResource(
                            if (editor.isEditing) Res.string.signing_profiles_edit_title
                            else Res.string.signing_profiles_add_title
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = pathField.input,
                        onValueChange = pathField::onInputChange,
                        modifier = Modifier.weight(1f).testTag("signing-profile-path"),
                        enabled = interactive,
                        singleLine = true,
                        isError = editor.keyError,
                        label = {
                            Text(
                                stringResource(Res.string.key_store_file),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        supportingText = if (editor.keyError) {
                            { Text(stringResource(Res.string.signing_profiles_file_missing)) }
                        } else {
                            null
                        },
                    )
                    PickerSmallFabButton(
                        loading = pickingKey,
                        contentDescription = stringResource(Res.string.choose_signing_keystore),
                        onClick = { if (interactive) onPickKey() },
                    )
                }

                OutlinedTextField(
                    value = storePasswordField.input,
                    onValueChange = storePasswordField::onInputChange,
                    modifier = Modifier.fillMaxWidth().testTag("signing-profile-store-password"),
                    enabled = interactive,
                    singleLine = true,
                    isError = editor.storePasswordError,
                    visualTransformation = if (storePasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    label = {
                        Text(
                            stringResource(Res.string.key_store_password),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { storePasswordVisible = !storePasswordVisible },
                            modifier = Modifier.testTag("signing-profile-store-password-toggle"),
                        ) {
                            Icon(
                                imageVector = if (storePasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = stringResource(
                                    if (storePasswordVisible) Res.string.signing_profiles_hide_password
                                    else Res.string.signing_profiles_show_password
                                ),
                            )
                        }
                    },
                    supportingText = if (editor.storePasswordError) {
                        { Text(stringResource(Res.string.signing_profiles_store_password_invalid)) }
                    } else {
                        null
                    },
                )

                val aliasMenuOpen = aliasMenuExpanded && !aliases.isNullOrEmpty() && interactive
                ExposedDropdownMenuBox(
                    expanded = aliasMenuOpen,
                    onExpandedChange = { if (!aliases.isNullOrEmpty() && interactive) aliasMenuExpanded = it },
                ) {
                    OutlinedTextField(
                        value = selectedAlias,
                        onValueChange = {},
                        readOnly = true,
                        enabled = interactive && !aliases.isNullOrEmpty(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .testTag("signing-profile-alias"),
                        label = {
                            Text(
                                stringResource(Res.string.key_alias),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = aliasMenuOpen) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    )
                    ExposedDropdownMenu(
                        expanded = aliasMenuOpen,
                        onDismissRequest = { aliasMenuExpanded = false },
                    ) {
                        aliases.orEmpty().forEachIndexed { index, aliasOption ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = aliasOption,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                onClick = {
                                    aliasMenuExpanded = false
                                    onIntent(SigningProfilesIntent.EditorAliasChanged(index))
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = aliasPasswordField.input,
                    onValueChange = aliasPasswordField::onInputChange,
                    modifier = Modifier.fillMaxWidth().testTag("signing-profile-alias-password"),
                    enabled = interactive,
                    singleLine = true,
                    isError = editor.aliasPasswordError,
                    visualTransformation = if (aliasPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    label = {
                        Text(
                            stringResource(Res.string.key_password),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { aliasPasswordVisible = !aliasPasswordVisible },
                            modifier = Modifier.testTag("signing-profile-alias-password-toggle"),
                        ) {
                            Icon(
                                imageVector = if (aliasPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = stringResource(
                                    if (aliasPasswordVisible) Res.string.signing_profiles_hide_password
                                    else Res.string.signing_profiles_show_password
                                ),
                            )
                        }
                    },
                    supportingText = if (editor.aliasPasswordError) {
                        { Text(stringResource(Res.string.signing_profiles_alias_password_invalid)) }
                    } else {
                        null
                    },
                )

                if (willOverwriteExisting) {
                    Text(
                        text = stringResource(Res.string.signing_profiles_overwrite_warning),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }

                editor.errorMessage?.let { errorRes ->
                    Text(
                        text = stringResource(errorRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        Surface(tonalElevation = 3.dp) {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val statusText = when {
                        editor.pending -> stringResource(Res.string.signing_profiles_validating)
                        editor.canSave -> stringResource(Res.string.signing_profiles_ready_to_save)
                        else -> stringResource(Res.string.signing_profiles_complete_fields)
                    }
                    val statusColor = when {
                        editor.hasError -> MaterialTheme.colorScheme.error
                        editor.canSave -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Text(
                        text = statusText,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor,
                    )

                    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
                    val fastSpatialFloat = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
                    val fastSpatialSize = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()
                    AnimatedVisibility(
                        visible = editor.saving,
                        enter = fadeIn(fastEffects) +
                            scaleIn(fastSpatialFloat, initialScale = 0.72f) +
                            expandHorizontally(fastSpatialSize),
                        exit = fadeOut(fastEffects) +
                            scaleOut(fastSpatialFloat, targetScale = 0.72f) +
                            shrinkHorizontally(fastSpatialSize),
                    ) {
                        ContainedLoadingIndicator(Modifier.size(32.dp))
                    }

                    TextButton(
                        onClick = { onIntent(SigningProfilesIntent.CancelEditor) },
                        enabled = interactive,
                        modifier = Modifier.testTag("signing-profile-editor-cancel"),
                    ) {
                        Text(stringResource(Res.string.cancel))
                    }
                    Button(
                        onClick = { onIntent(SigningProfilesIntent.SaveEditor) },
                        enabled = interactive && editor.canSave,
                        modifier = Modifier.testTag("signing-profile-editor-save"),
                    ) {
                        Text(stringResource(Res.string.signing_profiles_save))
                    }
                }
            }
        }
    }
}

/** Keeps IME composing range and selection locally while ignoring delayed StateFlow echoes. */
@Stable
private class BufferedTextFieldState(
    initialValue: String,
    private var onValueChange: (String) -> Unit,
) {
    var input by mutableStateOf(TextFieldValue(initialValue, TextRange(initialValue.length)))
    private var previousModelText = initialValue
    private val pendingEchoes = mutableListOf<String>()

    fun sync(value: String, callback: (String) -> Unit) {
        onValueChange = callback
        if (value != previousModelText) {
            previousModelText = value
            val echo = pendingEchoes.indexOfLast { it == value }
            if (echo >= 0) {
                pendingEchoes.subList(0, echo + 1).clear()
            } else if (value != input.text) {
                pendingEchoes.clear()
                input = TextFieldValue(value, TextRange(value.length))
            }
        }
    }

    fun onInputChange(next: TextFieldValue) {
        val textChanged = input.text != next.text
        input = next
        if (textChanged) {
            pendingEchoes.add(next.text)
            onValueChange(next.text)
        }
    }

    fun clear() {
        if (input.text.isEmpty() && previousModelText.isEmpty()) return
        input = TextFieldValue("", TextRange(0))
        if (previousModelText.isNotEmpty() || pendingEchoes.isNotEmpty()) {
            pendingEchoes.add("")
        }
        onValueChange("")
    }
}

@Composable
private fun rememberBufferedTextFieldState(
    value: String,
    key: Any? = Unit,
    onValueChange: (String) -> Unit,
): BufferedTextFieldState {
    val state = remember(key) { BufferedTextFieldState(value, onValueChange) }
    state.sync(value, onValueChange)
    return state
}
