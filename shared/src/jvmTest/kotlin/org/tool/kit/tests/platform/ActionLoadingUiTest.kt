package org.tool.kit.tests.platform

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import kotlin.test.Test
import org.tool.kit.feature.apk.ApkInformationPhase
import org.tool.kit.feature.apk.ApkInformationScreen
import org.tool.kit.feature.apk.ApkInformationUiState
import org.tool.kit.feature.apk.ApkToolForm
import org.tool.kit.feature.apk.ApkToolScreen
import org.tool.kit.feature.apk.ApkToolUiState
import org.tool.kit.feature.iconfactory.IconFactoryForm
import org.tool.kit.feature.iconfactory.IconFactoryScreen
import org.tool.kit.feature.iconfactory.IconFactoryUiState
import org.tool.kit.feature.junk.JunkCodeScreen
import org.tool.kit.feature.junk.JunkCodeUiState
import org.tool.kit.feature.keystore.KeyStoreGenerationScreen
import org.tool.kit.feature.keystore.KeyStoreGenerationUiState
import org.tool.kit.feature.setting.SettingsScreen
import org.tool.kit.feature.setting.SettingsUiState
import org.tool.kit.feature.signature.ApkSigningScreen
import org.tool.kit.feature.signature.ApkSigningUiState
import org.tool.kit.feature.signature.SignatureInformationScreen
import org.tool.kit.feature.signature.SignatureInformationUiState
import org.tool.kit.feature.signature.VerificationPhase
import org.tool.kit.feature.signature.VerifierResultUi
import org.tool.kit.feature.ui.ActionLoadingContent
import org.tool.kit.domain.preferences.PreferencesSnapshot
import org.tool.kit.model.JunkMode
import org.tool.kit.tests.feature.apk.ApkInformationTestData
import org.tool.kit.theme.AppTheme

@OptIn(ExperimentalTestApi::class)
class ActionLoadingUiTest {
    private val emptyTarget = object : DragAndDropTarget {
        override fun onDrop(event: DragAndDropEvent) = false
    }

    @Test
    fun actionLoadingContentCrossfadesAndScalesThroughIntermediateFrames() =
        runDesktopComposeUiTest(width = 600, height = 300) {
            var loading by mutableStateOf(false)
            mainClock.autoAdvance = false
            setContent {
                AppTheme(false) {
                    ActionLoadingContent(
                        loading = loading,
                        loadingTestTag = "action-loading",
                    ) {
                        Button(onClick = {}, modifier = Modifier.testTag("action-button")) {
                            Text("Primary Action")
                        }
                    }
                }
            }
            onNodeWithTag("action-button").assertIsDisplayed()
            onNodeWithTag("action-loading").assertDoesNotExist()

            runOnIdle { loading = true }
            mainClock.advanceTimeBy(64)
            onNodeWithTag("action-loading").assertExists()
            onNodeWithTag("action-button").assertExists()

            mainClock.advanceTimeBy(500)
            onNodeWithTag("action-loading").assertIsDisplayed()
            onNodeWithTag("action-button").assertDoesNotExist()

            runOnIdle { loading = false }
            mainClock.advanceTimeBy(64)
            onNodeWithTag("action-button").assertExists()
            onNodeWithTag("action-loading").assertExists()

            mainClock.advanceTimeBy(500)
            onNodeWithTag("action-button").assertIsDisplayed()
            onNodeWithTag("action-loading").assertDoesNotExist()
            mainClock.autoAdvance = true
        }

    @Test
    fun primaryButtonsShowLoadingIndicatorsWithoutLottieOverlays() =
        runDesktopComposeUiTest(width = 900, height = 650) {
            var page by mutableStateOf("apkSigning")
            var signingState by mutableStateOf(ApkSigningUiState())
            var keyStoreState by mutableStateOf(KeyStoreGenerationUiState())
            var apkToolState by mutableStateOf(ApkToolUiState())
            var junkState by mutableStateOf(JunkCodeUiState("/tmp", JunkMode.SINGLE))
            var signatureState by mutableStateOf(
                SignatureInformationUiState(
                    phase = VerificationPhase.Result,
                    result = VerifierResultUi(true, true, "/signed.apk", "signed.apk", emptyList()),
                )
            )
            var apkInfoState by mutableStateOf(
                ApkInformationUiState(
                    phase = ApkInformationPhase.Result,
                    inputFile = "/loaded.apk",
                    result = ApkInformationTestData.sample,
                )
            )
            var settingsState by mutableStateOf(SettingsUiState())
            var checkingUpdate by mutableStateOf(false)

            setContent {
                AppTheme(false) {
                    when (page) {
                        "apkSigning" -> ApkSigningScreen(
                            state = signingState,
                            presets = emptyList(),
                            onIntent = {},
                            pickApk = {},
                            pickOutput = {},
                            pickKey = {},
                            dragging = false,
                            target = emptyTarget,
                        )

                        "keyStore" -> KeyStoreGenerationScreen(
                            state = keyStoreState,
                            onIntent = {},
                            onPickOutput = {},
                        )

                        "apkTool" -> ApkToolScreen(
                            state = apkToolState,
                            onIntent = {},
                            pickOutput = {},
                            pickIcon = {},
                            pickKey = {},
                            dragging = false,
                            target = emptyTarget,
                        )

                        "junkCode" -> JunkCodeScreen(
                            state = junkState,
                            onIntent = {},
                            pickOutput = {},
                        )

                        "signatureResult" -> SignatureInformationScreen(
                            state = signatureState,
                            onIntent = {},
                            onPickFile = {},
                            dragging = false,
                            dropTarget = emptyTarget,
                        )

                        "apkResult" -> ApkInformationScreen(
                            state = apkInfoState,
                            useDarkTheme = false,
                            onIntent = {},
                            onPickFile = {},
                            dragging = false,
                            dropTarget = emptyTarget,
                        )

                        "settings" -> SettingsScreen(
                            state = settingsState,
                            isCheckUpdate = checkingUpdate,
                            onIntent = {},
                            onCheckUpdate = {},
                            onPickOutput = {},
                            onBrowse = {},
                            onOpenLog = {},
                            librariesWindow = {},
                        )
                    }
                }
            }

            // 1. APK Signing primary submit button
            onNode(hasScrollAction() and !hasSetTextAction()).performScrollToNode(hasText("开始签名"))
            onNodeWithText("开始签名").assertIsDisplayed()
            runOnIdle { signingState = signingState.copy(busy = true) }
            waitForIdle()
            onNodeWithTag("apk-signing-loading").assertIsDisplayed()
            onNodeWithText("开始签名").assertDoesNotExist()
            onNodeWithTag("file-drop-overlay").assertDoesNotExist()

            // 2. KeyStore Generation primary submit button
            runOnIdle { page = "keyStore" }
            waitForIdle()
            onNode(hasScrollAction() and !hasSetTextAction()).performScrollToNode(hasText("创建密钥库"))
            onNodeWithText("创建密钥库").assertIsDisplayed()
            runOnIdle { keyStoreState = keyStoreState.copy(busy = true) }
            waitForIdle()
            onNodeWithTag("keystore-generate-loading").assertIsDisplayed()
            onNodeWithText("创建密钥库").assertDoesNotExist()
            onNodeWithTag("file-drop-overlay").assertDoesNotExist()

            // 3. APK Tool primary submit button
            runOnIdle { page = "apkTool" }
            waitForIdle()
            onNode(hasScrollAction() and !hasSetTextAction()).performScrollToNode(hasText("开始生成"))
            onNodeWithText("开始生成").assertIsDisplayed()
            runOnIdle { apkToolState = apkToolState.copy(busy = true) }
            waitForIdle()
            onNodeWithTag("apk-tool-generate-loading").assertIsDisplayed()
            onNodeWithText("开始生成").assertDoesNotExist()
            onNodeWithTag("file-drop-overlay").assertDoesNotExist()

            // 4. Junk Code primary submit button
            runOnIdle { page = "junkCode" }
            waitForIdle()
            onNodeWithText("开始生成").assertIsDisplayed()
            runOnIdle { junkState = junkState.copy(busy = true) }
            waitForIdle()
            onNodeWithTag("junk-generate-loading").assertIsDisplayed()
            onNodeWithText("开始生成").assertDoesNotExist()
            onNodeWithTag("file-drop-overlay").assertDoesNotExist()

            // 5. Signature Information result upload button while busy verifying replacement
            runOnIdle { page = "signatureResult" }
            waitForIdle()
            onNodeWithText("上传").assertIsDisplayed()
            runOnIdle { signatureState = signatureState.copy(phase = VerificationPhase.Loading) }
            waitForIdle()
            onNodeWithTag("signature-result-pick-file-loading").assertIsDisplayed()
            onNodeWithText("上传").assertDoesNotExist()
            onNodeWithTag("file-drop-overlay").assertDoesNotExist()

            // 6. APK Information result replace button while busy reading replacement
            runOnIdle { page = "apkResult" }
            waitForIdle()
            onNodeWithTag("apk-pick-file").assertIsDisplayed()
            runOnIdle { apkInfoState = apkInfoState.copy(phase = ApkInformationPhase.Loading) }
            waitForIdle()
            onNodeWithTag("apk-pick-file-loading").assertIsDisplayed()
            onNodeWithTag("apk-pick-file").assertDoesNotExist()
            onNodeWithTag("file-drop-overlay").assertDoesNotExist()

            // 7. Settings update buttons
            runOnIdle { page = "settings" }
            waitForIdle()
            runOnIdle {
                settingsState = settingsState.copy(updatingRules = true)
                checkingUpdate = true
            }
            waitForIdle()
            onNode(hasScrollAction() and !hasSetTextAction()).performScrollToNode(
                hasTestTag("settings-check-update-loading")
            )
            onNodeWithTag("settings-check-update-loading").assertIsDisplayed()
            onNode(hasScrollAction() and !hasSetTextAction()).performScrollToNode(
                hasTestTag("settings-update-lib-rules-loading")
            )
            onNodeWithTag("settings-update-lib-rules-loading").assertIsDisplayed()
            onAllNodesWithTag("settings-update-lib-rules-loading").assertCountEquals(1)
            onNodeWithTag("file-drop-overlay").assertDoesNotExist()
        }

    @Test
    fun fileDropOverlayShowsContextualHintsAndSuppressesWhenBusy() =
        runDesktopComposeUiTest(width = 900, height = 650) {
            var page by mutableStateOf("apkSigning")
            var signingState by mutableStateOf(ApkSigningUiState())
            var apkToolState by mutableStateOf(ApkToolUiState())
            var dragging by mutableStateOf(false)

            mainClock.autoAdvance = false
            setContent {
                AppTheme(false) {
                    when (page) {
                        "apkSigning" -> ApkSigningScreen(
                            state = signingState,
                            presets = emptyList(),
                            onIntent = {},
                            pickApk = {},
                            pickOutput = {},
                            pickKey = {},
                            dragging = dragging,
                            target = emptyTarget,
                        )

                        "apkTool" -> ApkToolScreen(
                            state = apkToolState,
                            onIntent = {},
                            pickOutput = {},
                            pickIcon = {},
                            pickKey = {},
                            dragging = dragging,
                            target = emptyTarget,
                        )
                    }
                }
            }

            try {
                onNodeWithTag("file-drop-overlay").assertDoesNotExist()
                onNodeWithTag("signing-drop-target-apk").assertDoesNotExist()

                runOnIdle { dragging = true }
                mainClock.advanceTimeBy(400)
                onNodeWithTag("signing-drop-overlay").assertIsDisplayed()
                onNodeWithTag("file-drop-overlay").assertIsDisplayed()
                onNodeWithText("松开即可填入签名表单").assertIsDisplayed()
                onNodeWithTag("signing-drop-target-apk").assertIsDisplayed()
                onNode(hasSetTextAction() and hasText("APK文件")).assertIsDisplayed()
                onAllNodesWithText(".apk").onFirst().assertIsDisplayed()
                onAllNodesWithText(".jks").onFirst().assertIsDisplayed()
                onNode(hasScrollAction() and !hasSetTextAction()).performScrollToNode(
                    hasTestTag("signing-drop-target-key")
                )
                onNodeWithTag("signing-drop-target-key").assertIsDisplayed()
                onNode(hasSetTextAction() and hasText("密钥文件路径")).assertIsDisplayed()

                runOnIdle { signingState = signingState.copy(busy = true) }
                mainClock.advanceTimeBy(400)
                onNodeWithTag("file-drop-overlay").assertDoesNotExist()
                onNodeWithTag("signing-drop-target-apk").assertDoesNotExist()
                onNodeWithTag("signing-drop-target-key").assertDoesNotExist()

                runOnIdle {
                    page = "apkTool"
                    signingState = signingState.copy(busy = false)
                }
                mainClock.advanceTimeBy(400)
                onNodeWithTag("apk-tool-drop-overlay").assertIsDisplayed()
                onNodeWithTag("file-drop-overlay").assertIsDisplayed()
                onNodeWithText("松开即可填入生成表单").assertIsDisplayed()
                onNodeWithTag("apk-tool-drop-target-icon").assertIsDisplayed()
                onNodeWithText("PNG / JPG / WEBP").assertIsDisplayed()
                onNode(hasScrollAction() and !hasSetTextAction()).performScrollToNode(
                    hasTestTag("apk-tool-sign-drop-hint")
                )
                onNodeWithTag("apk-tool-sign-drop-hint").assertIsDisplayed()

                runOnIdle {
                    apkToolState = apkToolState.copy(form = ApkToolForm(enableSign = true))
                }
                mainClock.advanceTimeBy(400)
                onNode(hasScrollAction() and !hasSetTextAction()).performScrollToNode(
                    hasTestTag("apk-tool-drop-target-key")
                )
                onNodeWithTag("apk-tool-drop-target-key").assertIsDisplayed()

                runOnIdle { apkToolState = apkToolState.copy(busy = true) }
                mainClock.advanceTimeBy(400)
                onNodeWithTag("file-drop-overlay").assertDoesNotExist()
                onNodeWithTag("apk-tool-drop-target-icon").assertDoesNotExist()
                onNodeWithTag("apk-tool-drop-target-key").assertDoesNotExist()
            } finally {
                mainClock.autoAdvance = true
            }
        }

    @Test
    fun workspaceDropMorphsEmptyStateInPlaceAndShowsDockOnLoadedState() =
        runDesktopComposeUiTest(width = 900, height = 650) {
            var page by mutableStateOf("apk")
            var apkState by mutableStateOf(ApkInformationUiState())
            var signatureState by mutableStateOf(SignatureInformationUiState())
            var iconState by mutableStateOf(
                IconFactoryUiState(
                    form = IconFactoryForm(),
                    settings = PreferencesSnapshot().iconFactoryData,
                )
            )
            var dragging by mutableStateOf(false)

            mainClock.autoAdvance = false
            setContent {
                AppTheme(false) {
                    when (page) {
                        "apk" -> ApkInformationScreen(
                            state = apkState,
                            useDarkTheme = false,
                            onIntent = {},
                            onPickFile = {},
                            dragging = dragging,
                            dropTarget = emptyTarget,
                        )

                        "signature" -> SignatureInformationScreen(
                            state = signatureState,
                            onIntent = {},
                            onPickFile = {},
                            dragging = dragging,
                            dropTarget = emptyTarget,
                        )

                        "icon" -> IconFactoryScreen(
                            state = iconState,
                            inputImage = null,
                            resultImages = null,
                            onIntent = {},
                            pickOutput = {},
                            pickIcon = {},
                            dragging = dragging,
                            target = emptyTarget,
                        )
                    }
                }
            }

            try {
                runOnIdle { dragging = true }
                mainClock.advanceTimeBy(500)
                onNodeWithTag("apk-drop-animation").assertIsDisplayed()
                onNodeWithTag("file-drop-overlay").assertIsDisplayed()
                onNodeWithTag("apk-import-card").assertIsDisplayed()
                onNodeWithText("松开即可解析 APK").assertIsDisplayed()
                onNodeWithTag("workspace-drop-dock").assertDoesNotExist()

                runOnIdle { apkState = apkState.copy(phase = ApkInformationPhase.Loading) }
                mainClock.advanceTimeBy(500)
                onNodeWithTag("apk-drop-animation").assertDoesNotExist()
                onNodeWithTag("file-drop-overlay").assertDoesNotExist()

                runOnIdle {
                    page = "signature"
                    apkState = ApkInformationUiState()
                }
                mainClock.advanceTimeBy(500)
                onNodeWithTag("signature-drop-animation").assertIsDisplayed()
                onNodeWithTag("file-drop-overlay").assertIsDisplayed()
                onNodeWithText("松开即可校验签名").assertIsDisplayed()
                onNodeWithTag("workspace-drop-dock").assertDoesNotExist()

                runOnIdle {
                    signatureState = signatureState.copy(
                        phase = VerificationPhase.Result,
                        inputFile = "/example.apk",
                        result = VerifierResultUi(
                            isSuccess = true,
                            isApk = true,
                            path = "/example.apk",
                            name = "example.apk",
                            data = emptyList(),
                        ),
                    )
                }
                mainClock.advanceTimeBy(500)
                onNodeWithTag("workspace-drop-dock").assertIsDisplayed()
                onNodeWithTag("file-drop-overlay").assertIsDisplayed()
                onNodeWithText("松开以校验新文件").assertIsDisplayed()

                runOnIdle {
                    page = "icon"
                    signatureState = SignatureInformationUiState()
                }
                mainClock.advanceTimeBy(500)
                onNodeWithTag("icon-drop-overlay").assertIsDisplayed()
                onNodeWithTag("file-drop-overlay").assertIsDisplayed()
                onNodeWithText("松开即可导入源图标").assertIsDisplayed()
                onNodeWithTag("workspace-drop-dock").assertDoesNotExist()

                runOnIdle {
                    iconState = iconState.copy(form = IconFactoryForm(inputPath = "/tmp/icon.png"))
                }
                mainClock.advanceTimeBy(500)
                onNodeWithTag("workspace-drop-dock").assertIsDisplayed()
                onNodeWithTag("file-drop-overlay").assertIsDisplayed()
                onNodeWithText("松开以替换源图标").assertIsDisplayed()
            } finally {
                mainClock.autoAdvance = true
            }
        }
}
