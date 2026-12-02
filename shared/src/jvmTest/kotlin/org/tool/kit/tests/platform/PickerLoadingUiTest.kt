package org.tool.kit.tests.platform

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CompletableDeferred
import org.junit.Test
import org.tool.kit.domain.preferences.PreferencesSnapshot
import org.tool.kit.feature.apk.ApkInformationPhase
import org.tool.kit.feature.apk.ApkInformationScreen
import org.tool.kit.feature.apk.ApkInformationUiState
import org.tool.kit.feature.cleaner.CleanerItemUi
import org.tool.kit.feature.cleaner.CleanerScreen
import org.tool.kit.feature.cleaner.CleanerUiState
import org.tool.kit.feature.iconfactory.IconFactoryForm
import org.tool.kit.feature.iconfactory.IconFactoryScreen
import org.tool.kit.feature.iconfactory.IconFactoryUiState
import org.tool.kit.feature.setting.SettingsScreen
import org.tool.kit.feature.setting.SettingsUiState
import org.tool.kit.feature.signature.ApkSigningScreen
import org.tool.kit.feature.signature.ApkSigningUiState
import org.tool.kit.feature.signature.SignatureInformationScreen
import org.tool.kit.feature.signature.SignatureInformationUiState
import org.tool.kit.feature.signature.VerificationPhase
import org.tool.kit.feature.signature.VerifierResultUi
import org.tool.kit.feature.ui.FileInput
import org.tool.kit.feature.ui.FolderInput
import org.tool.kit.feature.ui.PickerLaunchGate
import org.tool.kit.feature.ui.PickerLoadingContent
import org.tool.kit.feature.ui.rememberManagedPickerRequest
import org.tool.kit.tests.feature.apk.ApkInformationTestData
import org.tool.kit.theme.AppTheme
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
class PickerLoadingUiTest {

    @Test
    fun pickerShowsLoadingOnClickAndResetsWhenWindowLosesFocusWhileBlockingReentry() =
        runDesktopComposeUiTest(width = 600, height = 400) {
            val focused = mutableStateOf(true)
            val gate = PickerLaunchGate()
            var firstDialog = CompletableDeferred<String?>()
            var firstOpenCalls = 0
            var siblingOpenCalls = 0
            val selected = mutableListOf<String>()

            setContent {
                val originalWindow = LocalWindowInfo.current
                val window = remember {
                    object : WindowInfo by originalWindow {
                        override val isWindowFocused get() = focused.value
                    }
                }
                CompositionLocalProvider(LocalWindowInfo provides window) {
                    AppTheme(false) {
                        val primary = rememberManagedPickerRequest(
                            openDialog = {
                                firstOpenCalls++
                                firstDialog.await()
                            },
                            onSelected = { selected += it },
                            gate = gate,
                        )
                        val sibling = rememberManagedPickerRequest(
                            openDialog = {
                                siblingOpenCalls++
                                "/sibling.apk"
                            },
                            onSelected = { selected += it },
                            gate = gate,
                        )
                        Column {
                            PickerLoadingContent(
                                loading = primary.loading,
                                loadingTestTag = "primary-loading",
                            ) {
                                Button(
                                    onClick = primary::launch,
                                    modifier = Modifier.testTag("primary-button"),
                                ) {
                                    Text("Primary")
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            PickerLoadingContent(
                                loading = sibling.loading,
                                loadingTestTag = "sibling-loading",
                            ) {
                                Button(
                                    onClick = sibling::launch,
                                    modifier = Modifier.testTag("sibling-button"),
                                ) {
                                    Text("Sibling")
                                }
                            }
                        }
                    }
                }
            }

            mainClock.autoAdvance = false
            onNodeWithTag("primary-button").performClick()

            // Advance one frame for recomposition: loading indicator starts appearing before openDialog starts.
            mainClock.advanceTimeByFrame()
            onNodeWithTag("primary-loading").assertIsDisplayed()
            onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertExists()
            assertEquals(0, firstOpenCalls)

            // A sibling picker sharing the same gate must ignore clicks while the first is active.
            onNodeWithTag("sibling-button").performClick()
            mainClock.advanceTimeByFrame()
            onNodeWithTag("sibling-loading").assertDoesNotExist()
            assertEquals(0, siblingOpenCalls)

            // Advance past the second frame barrier and exit animation so openDialog starts cleanly.
            mainClock.advanceTimeBy(500)
            waitUntil { firstOpenCalls == 1 }
            onNodeWithTag("primary-loading").assertIsDisplayed()
            onNodeWithTag("primary-button").assertDoesNotExist()

            // Simulate native picker dialog popping up and stealing window focus.
            runOnIdle { focused.value = false }
            mainClock.advanceTimeBy(500)
            waitForIdle()
            onNodeWithTag("primary-loading").assertDoesNotExist()
            onNodeWithTag("primary-button").assertIsDisplayed()

            // While the native modal dialog is still open (deferred pending), re-entry remains blocked.
            onNodeWithTag("sibling-button").performClick()
            mainClock.advanceTimeByFrame()
            onNodeWithTag("sibling-loading").assertDoesNotExist()
            assertEquals(0, siblingOpenCalls)

            // Completing the native dialog delivers the path and releases the gate.
            runOnIdle {
                focused.value = true
                firstDialog.complete("/picked/app.apk")
            }
            mainClock.advanceTimeBy(500)
            waitUntil { selected == listOf("/picked/app.apk") }

            // Subsequent clicks can acquire the gate again.
            firstDialog = CompletableDeferred()
            onNodeWithTag("primary-button").performClick()
            mainClock.advanceTimeByFrame()
            onNodeWithTag("primary-loading").assertIsDisplayed()
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeByFrame()
            waitUntil { firstOpenCalls == 2 }
            runOnIdle { firstDialog.complete(null) }
            mainClock.advanceTimeBy(500)
            waitForIdle()
            onNodeWithTag("primary-button").assertIsDisplayed()
            assertEquals(listOf("/picked/app.apk"), selected)
        }

    @Test
    fun pickerResetsLoadingOnCompletionAndCancellationWithoutFocusLoss() =
        runDesktopComposeUiTest(width = 600, height = 400) {
            val gate = PickerLaunchGate()
            var showPrimary by mutableStateOf(true)
            var primaryDialog = CompletableDeferred<String?>()
            var siblingDialog = CompletableDeferred<String?>()
            val selected = mutableListOf<String>()

            setContent {
                AppTheme(false) {
                    Column {
                        if (showPrimary) {
                            val primary = rememberManagedPickerRequest(
                                openDialog = { primaryDialog.await() },
                                onSelected = { selected += it },
                                gate = gate,
                            )
                            PickerLoadingContent(
                                loading = primary.loading,
                                loadingTestTag = "primary-loading",
                            ) {
                                Button(
                                    onClick = primary::launch,
                                    modifier = Modifier.testTag("primary-button"),
                                ) {
                                    Text("Primary")
                                }
                            }
                        }
                        val sibling = rememberManagedPickerRequest(
                            openDialog = { siblingDialog.await() },
                            onSelected = { selected += it },
                            gate = gate,
                        )
                        PickerLoadingContent(
                            loading = sibling.loading,
                            loadingTestTag = "sibling-loading",
                        ) {
                            Button(
                                onClick = sibling::launch,
                                modifier = Modifier.testTag("sibling-button"),
                            ) {
                                Text("Sibling")
                            }
                        }
                    }
                }
            }

            // Case 1: Dialog closes/cancels without window focus ever changing.
            onNodeWithTag("primary-button").performClick()
            waitUntil { onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).fetchSemanticsNodes().isNotEmpty() }
            runOnIdle { primaryDialog.complete(null) }
            waitUntil { onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).fetchSemanticsNodes().isEmpty() }
            onNodeWithTag("primary-button").assertIsDisplayed()
            assertTrue(selected.isEmpty())

            // Case 2: Host composable is disposed while waiting; coroutine cancellation releases the gate.
            primaryDialog = CompletableDeferred()
            onNodeWithTag("primary-button").performClick()
            waitUntil { onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).fetchSemanticsNodes().isNotEmpty() }
            runOnIdle { showPrimary = false }
            waitForIdle()
            onNodeWithTag("primary-loading").assertDoesNotExist()

            // Sibling picker must be able to acquire the released gate immediately.
            onNodeWithTag("sibling-button").performClick()
            waitUntil { onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithTag("sibling-loading").assertIsDisplayed()
            runOnIdle { siblingDialog.complete("/after-cancel.apk") }
            waitUntil { selected == listOf("/after-cancel.apk") }
            onNodeWithTag("sibling-button").assertIsDisplayed()
        }

    @Test
    fun allPickerButtonVariantsTransitionBetweenIdleAndLoadingWithoutReflow() =
        runDesktopComposeUiTest(width = 800, height = 900) {
            val target = object : DragAndDropTarget {
                override fun onDrop(event: DragAndDropEvent) = false
            }

            // 1. FileInput & FolderInput preserve adjacent field widths during loading.
            var pickingFileInput by mutableStateOf(false)
            var pickingFolderInput by mutableStateOf(false)
            var mode by mutableStateOf("inputs")

            var apkInfoState by mutableStateOf(ApkInformationUiState())
            var pickingApkInfo by mutableStateOf(false)

            var signatureState by mutableStateOf(SignatureInformationUiState())
            var pickingSignature by mutableStateOf(false)

            var iconState by mutableStateOf(
                IconFactoryUiState(
                    IconFactoryForm(outputPath = "/tmp/out"),
                    PreferencesSnapshot().iconFactoryData,
                )
            )
            var pickingIcon by mutableStateOf(false)
            var pickingIconOutput by mutableStateOf(false)

            var cleanerState by mutableStateOf(CleanerUiState())
            var pickingCleaner by mutableStateOf(false)

            var signingPickingApk by mutableStateOf(false)
            var signingPickingOutput by mutableStateOf(false)
            var signingPickingKey by mutableStateOf(false)

            var settingsPickingOutput by mutableStateOf(false)

            setContent {
                AppTheme(false) {
                    when (mode) {
                        "inputs" -> Column(Modifier.fillMaxSize()) {
                            FileInput(
                                value = "/a.apk",
                                label = "FileField",
                                isError = false,
                                onPickerRequest = {},
                                picking = pickingFileInput,
                            ) {}
                            FolderInput(
                                value = "/out",
                                label = "FolderField",
                                isError = false,
                                onPickerRequest = {},
                                picking = pickingFolderInput,
                            ) {}
                        }

                        "apkInfo" -> ApkInformationScreen(
                            state = apkInfoState,
                            useDarkTheme = false,
                            onIntent = {},
                            onPickFile = {},
                            dragging = false,
                            dropTarget = target,
                            pickingFile = pickingApkInfo,
                        )

                        "signatureInfo" -> SignatureInformationScreen(
                            state = signatureState,
                            onIntent = {},
                            onPickFile = {},
                            dragging = false,
                            dropTarget = target,
                            pickingFile = pickingSignature,
                        )

                        "iconFactory" -> IconFactoryScreen(
                            state = iconState,
                            inputImage = null,
                            resultImages = null,
                            onIntent = {},
                            pickOutput = {},
                            pickIcon = {},
                            dragging = false,
                            target = target,
                            pickingOutput = pickingIconOutput,
                            pickingIcon = pickingIcon,
                        )

                        "cleaner" -> CleanerScreen(
                            state = cleanerState,
                            onIntent = {},
                            onSelectDirectory = {},
                            onOpenDirectory = {},
                            pickingDirectory = pickingCleaner,
                        )

                        "apkSigning" -> ApkSigningScreen(
                            state = ApkSigningUiState(),
                            presets = emptyList(),
                            onIntent = {},
                            pickApk = {},
                            pickOutput = {},
                            pickKey = {},
                            dragging = false,
                            target = target,
                            pickingApk = signingPickingApk,
                            pickingOutput = signingPickingOutput,
                            pickingKey = signingPickingKey,
                        )

                        "settings" -> SettingsScreen(
                            state = SettingsUiState(),
                            isCheckUpdate = false,
                            onIntent = {},
                            onCheckUpdate = {},
                            onPickOutput = {},
                            onBrowse = {},
                            onOpenLog = {},
                            librariesWindow = {},
                            pickingOutput = settingsPickingOutput,
                        )
                    }
                }
            }

            // Check FileInput & FolderInput width stability.
            val fileFieldBoundsIdle = onNode(hasSetTextAction() and hasText("FileField")).fetchSemanticsNode().boundsInRoot
            val folderFieldBoundsIdle = onNode(hasSetTextAction() and hasText("FolderField")).fetchSemanticsNode().boundsInRoot
            onAllNodesWithContentDescription("FolderOpen").assertCountEquals(2)
            runOnIdle {
                pickingFileInput = true
                pickingFolderInput = true
            }
            waitForIdle()
            onAllNodesWithContentDescription("FolderOpen").assertCountEquals(0)
            onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertCountEquals(2)
            assertEquals(fileFieldBoundsIdle.width, onNode(hasSetTextAction() and hasText("FileField")).fetchSemanticsNode().boundsInRoot.width)
            assertEquals(folderFieldBoundsIdle.width, onNode(hasSetTextAction() and hasText("FolderField")).fetchSemanticsNode().boundsInRoot.width)
            runOnIdle {
                pickingFileInput = false
                pickingFolderInput = false
            }
            waitForIdle()
            onAllNodesWithContentDescription("FolderOpen").assertCountEquals(2)

            // Check ApkInformationScreen (empty + result states).
            runOnIdle { mode = "apkInfo" }
            waitForIdle()
            onNodeWithTag("apk-pick-file").assertIsDisplayed()
            runOnIdle { pickingApkInfo = true }
            waitForIdle()
            onNodeWithTag("apk-pick-file-loading").assertIsDisplayed()
            onNodeWithTag("apk-pick-file").assertDoesNotExist()
            runOnIdle { pickingApkInfo = false }
            waitForIdle()
            onNodeWithTag("apk-pick-file").assertIsDisplayed()

            runOnIdle {
                apkInfoState = ApkInformationUiState(
                    phase = ApkInformationPhase.Result,
                    inputFile = "/test.apk",
                    result = ApkInformationTestData.sample,
                )
            }
            waitForIdle()
            onNodeWithTag("apk-pick-file").assertIsDisplayed()
            runOnIdle { pickingApkInfo = true }
            waitForIdle()
            onNodeWithTag("apk-pick-file-loading").assertIsDisplayed()
            runOnIdle { pickingApkInfo = false }
            waitForIdle()
            onNodeWithTag("apk-pick-file").assertIsDisplayed()

            // Check SignatureInformationScreen (empty + result SplitButtonLayout trailing height stability).
            runOnIdle { mode = "signatureInfo" }
            waitForIdle()
            onNodeWithTag("signature-pick-file").assertIsDisplayed()
            runOnIdle { pickingSignature = true }
            waitForIdle()
            onNodeWithTag("signature-pick-file-loading").assertIsDisplayed()
            runOnIdle { pickingSignature = false }
            waitForIdle()
            onNodeWithTag("signature-pick-file").assertIsDisplayed()

            runOnIdle {
                signatureState = SignatureInformationUiState(
                    phase = VerificationPhase.Result,
                    result = VerifierResultUi(true, true, "/test.apk", "test.apk", emptyList()),
                )
            }
            waitForIdle()
            val trailingButtonMatcher = hasContentDescription("切换复制模式")
            val trailingHeightIdle = onNode(trailingButtonMatcher).fetchSemanticsNode().boundsInRoot.height
            runOnIdle { pickingSignature = true }
            waitForIdle()
            onNodeWithTag("signature-result-pick-file-loading").assertIsDisplayed()
            assertEquals(trailingHeightIdle, onNode(trailingButtonMatcher).fetchSemanticsNode().boundsInRoot.height)
            runOnIdle { pickingSignature = false }
            waitForIdle()
            onNodeWithText("上传").assertIsDisplayed()

            // Check IconFactoryScreen (overview, detail, and bottom sheet FolderInput).
            runOnIdle { mode = "iconFactory" }
            waitForIdle()
            onNodeWithTag("icon-pick-image").assertIsDisplayed()
            runOnIdle { pickingIcon = true }
            waitForIdle()
            onNodeWithTag("icon-pick-image-loading").assertIsDisplayed()
            runOnIdle { pickingIcon = false }
            waitForIdle()
            onNodeWithTag("icon-layout-detail").performClick()
            waitForIdle()
            runOnIdle { pickingIcon = true }
            waitForIdle()
            onNodeWithTag("icon-pick-image-loading").assertIsDisplayed()
            runOnIdle {
                pickingIcon = false
                iconState = iconState.copy(sheetOpen = true)
            }
            waitForIdle()
            onNodeWithText("图标输出路径").assertExists()
            runOnIdle { pickingIconOutput = true }
            waitForIdle()
            onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertCountEquals(1)
            runOnIdle { pickingIconOutput = false }
            waitForIdle()
            onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertCountEquals(0)

            // Check CleanerScreen (idle FAB and results toolbar action).
            runOnIdle { mode = "cleaner" }
            waitForIdle()
            onNodeWithTag("cleaner-start-scan").assertIsDisplayed()
            runOnIdle { pickingCleaner = true }
            waitForIdle()
            onNodeWithTag("cleaner-start-scan-loading").assertIsDisplayed()
            onNodeWithTag("cleaner-start-scan").assertDoesNotExist()
            runOnIdle {
                pickingCleaner = false
                cleanerState = CleanerUiState(
                    items = listOf(CleanerItemUi("1", "/a/build", "a/build", 10, 0, true, true))
                )
            }
            waitForIdle()
            onNodeWithTag("cleaner-select-folder").assertIsDisplayed()
            runOnIdle { pickingCleaner = true }
            waitForIdle()
            onNodeWithTag("cleaner-select-folder-loading").assertIsDisplayed()
            onNodeWithTag("cleaner-select-folder").assertDoesNotExist()
            runOnIdle { pickingCleaner = false }
            waitForIdle()
            onNodeWithTag("cleaner-select-folder").assertIsDisplayed()

            // Check ApkSigningScreen (three pickers animate independently).
            runOnIdle { mode = "apkSigning" }
            waitForIdle()
            onAllNodesWithContentDescription("FolderOpen").assertCountEquals(2)
            onNodeWithContentDescription("选择密钥文件").assertIsDisplayed()
            runOnIdle { signingPickingApk = true }
            waitForIdle()
            onAllNodesWithContentDescription("FolderOpen").assertCountEquals(1)
            onNodeWithContentDescription("选择密钥文件").assertIsDisplayed()
            runOnIdle {
                signingPickingApk = false
                signingPickingKey = true
            }
            waitForIdle()
            onNodeWithTag("signing-key-picker-loading").assertIsDisplayed()
            onAllNodesWithContentDescription("FolderOpen").assertCountEquals(2)
            runOnIdle {
                signingPickingKey = false
                signingPickingOutput = true
            }
            waitForIdle()
            onAllNodesWithContentDescription("FolderOpen").assertCountEquals(1)
            onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertCountEquals(1)
            runOnIdle { signingPickingOutput = false }
            waitForIdle()
            onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertCountEquals(0)

            // Check SettingsScreen (output picker loading leaves update buttons untouched).
            runOnIdle { mode = "settings" }
            waitForIdle()
            onNodeWithContentDescription("FolderOpen").assertIsDisplayed()
            onNodeWithText("检查更新").assertIsDisplayed()
            onNodeWithTag("settings-update-lib-rules").assertIsDisplayed()
            runOnIdle { settingsPickingOutput = true }
            waitForIdle()
            onNodeWithContentDescription("FolderOpen").assertDoesNotExist()
            onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertCountEquals(1)
            onNodeWithText("检查更新").assertIsDisplayed()
            onNodeWithTag("settings-update-lib-rules").assertIsDisplayed()
            runOnIdle { settingsPickingOutput = false }
            waitForIdle()
            onNodeWithContentDescription("FolderOpen").assertIsDisplayed()
        }
}
