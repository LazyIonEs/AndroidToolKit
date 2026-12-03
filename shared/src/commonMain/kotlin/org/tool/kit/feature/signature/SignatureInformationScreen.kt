package org.tool.kit.feature.signature

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.rounded.Subject
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.SentimentDissatisfied
import androidx.compose.material.icons.outlined.SentimentVeryDissatisfied
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DriveFolderUpload
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QueryBuilder
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.tool.kit.feature.ui.ActionLoadingContent
import org.tool.kit.feature.ui.AnimatedFadeContent
import org.tool.kit.feature.ui.WorkspaceDropCanvas
import org.tool.kit.feature.ui.WorkspaceDropOverlay
import org.tool.kit.model.CopyMode
import androidx.compose.ui.draganddrop.DragAndDropTarget
import org.tool.kit.feature.signature.SignatureInformationIntent.*
import org.tool.kit.domain.signature.CertificateInformation
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.cancel
import org.tool.kit.shared.generated.resources.confirm
import org.tool.kit.shared.generated.resources.drop_signature_replace_title
import org.tool.kit.shared.generated.resources.drop_signature_subtitle
import org.tool.kit.shared.generated.resources.drop_signature_verify_title
import org.tool.kit.shared.generated.resources.key_alias
import org.tool.kit.shared.generated.resources.key_store_password
import org.tool.kit.shared.generated.resources.password_verification
import org.tool.kit.shared.generated.resources.switch_copy_mode
import org.tool.kit.shared.generated.resources.upload

/**
 * @Author      : LazyIonEs
 * @CreateDate  : 2024/2/5 19:47
 * @Description : 展示签名证书、校验结果和密码弹窗，业务操作通过事件上报
 * @Version     : 1.0
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SignatureInformationScreen(
    state: SignatureInformationUiState,
    onIntent: (SignatureInformationIntent) -> Unit,
    onPickFile: () -> Unit,
    dragging: Boolean,
    dropTarget: DragAndDropTarget,
    pickingFile: Boolean = false,
) {
    val showDrop = dragging && !state.busy && state.passwordDialog == null
    val pickFile = { if (!state.busy && !dragging && state.passwordDialog == null) onPickFile() }
    Box(
        Modifier.fillMaxSize().testTag("signature-page")
            .dragAndDropTarget(shouldStartDragAndDrop = { !state.busy && state.passwordDialog == null }, target = dropTarget)
    ) {
        WorkspaceDropCanvas(
            receded = showDrop && state.result != null,
            modifier = Modifier.fillMaxSize(),
        ) {
            AnimatedFadeContent(
                targetState = state,
                modifier = Modifier.fillMaxSize(),
                contentKey = { it.result != null },
                label = "signature-screen-content",
            ) { displayed ->
                val result = displayed.result
                if (result == null) {
                    SignatureInformationEmptyState(
                        onPickFile = pickFile,
                        pickingFile = pickingFile || displayed.busy,
                        dragging = showDrop,
                    )
                } else {
                    val actionAlpha by animateFloatAsState(
                        targetValue = if (showDrop) 0f else 1f,
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "signature-box-drop-alpha",
                    )
                    Box(Modifier.fillMaxSize()) {
                        SignatureList(result, onIntent, dragging = showDrop)
                        Box(Modifier.fillMaxSize().graphicsLayer { alpha = actionAlpha.coerceIn(0f, 1f) }) {
                            SignatureBox(
                                copyMode = displayed.copyMode,
                                onIntent = onIntent,
                                onPickFile = pickFile,
                                loading = pickingFile || displayed.busy,
                            )
                        }
                    }
                }
            }
        }
        WorkspaceDropOverlay(
            visible = showDrop,
            inPlaceEmpty = state.result == null,
            title = stringResource(if (state.result != null) Res.string.drop_signature_replace_title else Res.string.drop_signature_verify_title),
            subtitle = stringResource(Res.string.drop_signature_subtitle),
            formats = listOf(".apk", ".jks", ".keystore"),
            icon = Icons.Outlined.VerifiedUser,
            modifier = Modifier.matchParentSize(),
            overlayTestTag = "signature-drop-animation",
        )
    }
    SignatureDialog(state.passwordDialog, onIntent)
}

/**
 * 结果页文件选择与复制格式操作
 */
@OptIn(
    ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class,
    ExperimentalMaterial3ExpressiveApi::class
)
@Composable
private fun SignatureBox(
    copyMode: CopyMode,
    onIntent: (SignatureInformationIntent) -> Unit,
    onPickFile: () -> Unit,
    loading: Boolean = false,
) {
    Box(
        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter
    ) {
        Row(modifier = Modifier.align(Alignment.BottomEnd)) {
            Box(modifier = Modifier.padding(end = 16.dp, bottom = 8.dp).wrapContentSize()) {
                var checked by remember { mutableStateOf(false) }
                LaunchedEffect(loading) {
                    if (loading) checked = false
                }
                val size = SplitButtonDefaults.SmallContainerHeight
                SplitButtonLayout(
                    leadingButton = {
                        ActionLoadingContent(
                            loading = loading,
                            contentAlignment = Alignment.CenterEnd,
                            indicatorSize = size,
                            indicatorSlotSize = size,
                            containerColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.onPrimary,
                            loadingTestTag = "signature-result-pick-file-loading",
                        ) {
                            SplitButtonDefaults.LeadingButton(
                                onClick = {
                                    onPickFile()
                                },
                                modifier = Modifier.heightIn(size),
                                shapes = SplitButtonDefaults.leadingButtonShapesFor(size),
                                contentPadding = SplitButtonDefaults.leadingButtonContentPaddingFor(
                                    size
                                ),
                                elevation = ButtonDefaults.elevatedButtonElevation(),
                            ) {
                                Icon(
                                    Icons.Rounded.DriveFolderUpload,
                                    "DriveFolderUpload",
                                    Modifier.size(SplitButtonDefaults.leadingButtonIconSizeFor(size))
                                )
                                Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(size)))
                                Text(
                                    text = stringResource(Res.string.upload),
                                    style = ButtonDefaults.textStyleFor(size)
                                )
                            }
                        }
                    },
                    trailingButton = {
                        val description = stringResource(Res.string.switch_copy_mode)
                        TooltipBox(
                            positionProvider = rememberTooltipPositionProvider(
                                TooltipAnchorPosition.Above
                            ),
                            tooltip = { PlainTooltip { Text(description) } },
                            state = rememberTooltipState(),
                        ) {
                            SplitButtonDefaults.TrailingButton(
                                checked = checked,
                                onCheckedChange = { if (!loading) checked = it },
                                modifier = Modifier.heightIn(size).semantics {
                                    stateDescription = if (checked) "Expanded" else "Collapsed"
                                    contentDescription = description
                                },
                                enabled = !loading,
                                elevation = ButtonDefaults.elevatedButtonElevation(),
                                shapes = SplitButtonDefaults.trailingButtonShapesFor(size),
                                contentPadding = SplitButtonDefaults.trailingButtonContentPaddingFor(
                                    size
                                ),
                            ) {
                                val rotation: Float by
                                animateFloatAsState(
                                    targetValue = if (checked) 180f else 0f,
                                    label = "Trailing Icon Rotation",
                                )
                                Icon(
                                    Icons.Filled.KeyboardArrowDown,
                                    modifier =
                                        Modifier.size(
                                            SplitButtonDefaults.trailingButtonIconSizeFor(
                                                size
                                            )
                                        )
                                            .graphicsLayer {
                                                this.rotationZ = rotation
                                            },
                                    contentDescription = "Localized description",
                                )
                            }
                        }
                    }
                )
                DropdownMenu(
                    expanded = checked,
                    onDismissRequest = { checked = false }
                ) {
                    val typeList = CopyMode.entries
                    typeList.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(stringResource(mode.title)) },
                            onClick = {
                                onIntent(CopyModeChanged(mode))
                            },
                            leadingIcon = {
                                AnimatedFadeContent(
                                    targetState = copyMode == mode,
                                    contentAlignment = Alignment.Center,
                                    label = "copy-mode-icon",
                                ) { selected ->
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Done,
                                            contentDescription = "Done"
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Stars,
                                            contentDescription = "Stars"
                                        )
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 签名信息列表
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SignatureList(
    result: VerifierResultUi,
    onIntent: (SignatureInformationIntent) -> Unit,
    dragging: Boolean = false,
) {
    val startPadding by animateDpAsState(
        targetValue = if (dragging) 14.dp else 0.dp,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "signature-list-drop-start-padding",
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(start = startPadding.coerceAtLeast(0.dp), end = 14.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item { Spacer(Modifier.size(6.dp)) }
        items(result.data) { verifier ->
            Column(Modifier.padding(vertical = 8.dp)) {
                Card(
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()
                ) {
                    if (result.isApk) {
                        Text(
                            "Valid APK signature V${verifier.version} found",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium
                        )
                    } else {
                        Text(
                            "Valid KeyStore Signature V${verifier.version} found",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                SignatureListTop(verifier) { onIntent(CopyText(it)) }
                SignatureListCenter(verifier) { onIntent(CopyText(it)) }
                SignatureListBottom(verifier) { onIntent(CopyFingerprint(it)) }
            }
        }
        item { Spacer(Modifier.size(40.dp)) }
    }
}

/**
 * 签名验证弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SignatureDialog(
    dialog: PasswordDialogState?, onIntent: (SignatureInformationIntent) -> Unit
) {
    if (dialog != null) {
        val options = dialog.aliases
        val alisa = dialog.selectedAlias
        AlertDialog(icon = {
            Icon(Icons.Rounded.Password, contentDescription = "Password")
        }, title = {
            Text(text = stringResource(Res.string.password_verification))
        }, text = {
            var expanded by remember { mutableStateOf(false) }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    modifier = Modifier.padding(vertical = 4.dp),
                    value = dialog.password,
                    onValueChange = { value ->
                        onIntent(PasswordChanged(value))
                    },
                    label = {
                        Text(
                            text = stringResource(Res.string.key_store_password),
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    isError = alisa.isBlank(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                ExposedDropdownMenuBox(
                    modifier = Modifier.padding(vertical = 6.dp),
                    expanded = expanded,
                    onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        value = alisa,
                        readOnly = true,
                        onValueChange = { },
                        label = {
                            Text(
                                text = stringResource(Res.string.key_alias),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = ExposedDropdownMenuDefaults.textFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                    ) {
                        options?.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = selectionOption,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                onClick = {
                                    onIntent(AliasSelected(selectionOption))
                                    expanded = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                            )
                        }
                    }
                }
            }
        }, onDismissRequest = {
            onIntent(DismissPasswordDialog)
        }, confirmButton = {
            TextButton(onClick = {
                onIntent(VerifyCertificate)
            }) {
                Text(text = stringResource(Res.string.confirm))
            }
        }, dismissButton = {
            TextButton(onClick = {
                onIntent(DismissPasswordDialog)
            }) {
                Text(text = stringResource(Res.string.cancel))
            }
        })
    }
}

/**
 * 签名信息 - { Subject，Valid from，Valid until}
 */
@Composable
private fun SignatureListTop(
    verifier: CertificateInformation, onCopy: (String) -> Unit
) {
    Card(
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth(), onClick = {
                onCopy(verifier.subject)
            }) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Subject,
                        contentDescription = "Subject",
                        modifier = Modifier.padding(end = 14.dp)
                    )
                    Column {
                        Text("Subject", style = MaterialTheme.typography.titleMedium)
                        Text(verifier.subject, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.size(16.dp))
            Card(modifier = Modifier.fillMaxWidth(), onClick = {
                onCopy(verifier.validFrom)
            }) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QueryBuilder,
                        contentDescription = "Valid from",
                        modifier = Modifier.padding(end = 14.dp)
                    )
                    Column {
                        Text("Valid from", style = MaterialTheme.typography.titleMedium)
                        Text(verifier.validFrom, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.size(16.dp))
            Card(modifier = Modifier.fillMaxWidth(), onClick = {
                onCopy(verifier.validUntil)
            }) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = "Valid until",
                        modifier = Modifier.padding(end = 14.dp)
                    )
                    Column {
                        Text("Valid until", style = MaterialTheme.typography.titleMedium)
                        Text(verifier.validUntil, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}


/**
 * 签名信息 - { Public Key Type，Modulus，Signature Type}
 */
@Composable
private fun SignatureListCenter(
    verifier: CertificateInformation, onCopy: (String) -> Unit
) {
    Card(
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth(), onClick = {
                onCopy(verifier.publicKeyType)
            }) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = "Public Key Type",
                        modifier = Modifier.padding(end = 14.dp)
                    )
                    Column {
                        Text("Public Key Type", style = MaterialTheme.typography.titleMedium)
                        Text(verifier.publicKeyType, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.size(16.dp))
            Card(modifier = Modifier.fillMaxWidth(), onClick = {
                onCopy(verifier.modulus)
            }) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.LibraryBooks,
                        contentDescription = "Modulus",
                        modifier = Modifier.padding(end = 14.dp)
                    )
                    Column {
                        Text("Modulus", style = MaterialTheme.typography.titleMedium)
                        Text(verifier.modulus, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.size(16.dp))
            Card(modifier = Modifier.fillMaxWidth(), onClick = {
                onCopy(verifier.signatureType)
            }) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Signature Type",
                        modifier = Modifier.padding(end = 14.dp)
                    )
                    Column {
                        Text("Signature Type", style = MaterialTheme.typography.titleMedium)
                        Text(verifier.signatureType, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

/**
 * 签名信息 - { MD5，SHA-1，SHA-256}
 */
@Composable
private fun SignatureListBottom(
    verifier: CertificateInformation, onCopy: (String) -> Unit
) {
    Card(
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp).fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth(), onClick = {
                onCopy(verifier.md5)
            }) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SentimentSatisfied,
                        contentDescription = "MD5",
                        modifier = Modifier.padding(end = 14.dp)
                    )
                    Column {
                        Text("MD5", style = MaterialTheme.typography.titleMedium)
                        Text(verifier.md5, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.size(16.dp))
            Card(modifier = Modifier.fillMaxWidth(), onClick = {
                onCopy(verifier.sha1)
            }) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SentimentDissatisfied,
                        contentDescription = "SHA-1",
                        modifier = Modifier.padding(end = 14.dp)
                    )
                    Column {
                        Text("SHA-1", style = MaterialTheme.typography.titleMedium)
                        Text(verifier.sha1, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.size(16.dp))
            Card(modifier = Modifier.fillMaxWidth(), onClick = {
                onCopy(verifier.sha256)
            }) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SentimentVeryDissatisfied,
                        contentDescription = "SHA-256",
                        modifier = Modifier.padding(end = 14.dp)
                    )
                    Column {
                        Text("SHA-256", style = MaterialTheme.typography.titleMedium)
                        Text(verifier.sha256, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
