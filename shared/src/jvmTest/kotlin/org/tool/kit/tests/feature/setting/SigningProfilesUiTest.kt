package org.tool.kit.tests.feature.setting

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.CommitTextCommand
import androidx.compose.ui.text.input.SetComposingTextCommand
import androidx.compose.ui.text.input.SetSelectionCommand
import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import org.junit.Test
import org.tool.kit.core.coroutine.AppDispatchers
import org.tool.kit.domain.keystore.GenerateKeyStoreOutcome
import org.tool.kit.domain.keystore.GenerateKeyStoreRequest
import org.tool.kit.domain.repository.KeyStoreRepository
import org.tool.kit.domain.repository.PathMetadata
import org.tool.kit.domain.repository.SavedSigningProfile
import org.tool.kit.domain.repository.StorageCapacity
import org.tool.kit.domain.repository.StorageRepository
import org.tool.kit.domain.repository.UpdateAsset
import org.tool.kit.domain.repository.UpdateCheckResult
import org.tool.kit.domain.repository.UpdateDownloadResult
import org.tool.kit.domain.repository.UpdateRepository
import org.tool.kit.domain.signing.SigningCredentials
import org.tool.kit.feature.app.AppEffectSink
import org.tool.kit.feature.setting.SettingsContent
import org.tool.kit.feature.setting.SettingsViewModel
import org.tool.kit.feature.setting.SigningProfilesIntent
import org.tool.kit.feature.setting.SigningProfilesScreen
import org.tool.kit.feature.setting.SigningProfilesUiState
import org.tool.kit.feature.setting.SigningProfilesViewModel
import org.tool.kit.feature.setting.SigningProfilesWindowContent
import org.tool.kit.feature.update.UpdateViewModel
import org.tool.kit.tests.support.AllPathsExist
import org.tool.kit.tests.support.ImmediatePreferencesRepository
import org.tool.kit.tests.support.RecordingDesktopActions
import org.tool.kit.tests.support.TestSigningProfiles
import org.tool.kit.theme.AppTheme
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class, ExperimentalComposeUiApi::class)
class SigningProfilesUiTest {
    @Test
    fun settingsApkSignatureEntryOpensFocusesAndClosesProfilesWindowContent() =
        runDesktopComposeUiTest(width = 1200, height = 700) {
            val dispatcher = StandardTestDispatcher()
            val prefs = ImmediatePreferencesRepository()
            val effects = AppEffectSink()
            val actions = RecordingDesktopActions()
            val profiles = TestSigningProfiles(
                listOf(SigningCredentials("/keys/release.jks", "store", "release", "alias"))
            )
            val updateRepo = object : UpdateRepository {
                override suspend fun check(): UpdateCheckResult = UpdateCheckResult.Latest
                override suspend fun download(
                    asset: UpdateAsset,
                    outputDirectory: String,
                    progress: suspend (Long, Long) -> Unit,
                ): UpdateDownloadResult = error("unused")
            }
            val keyStores = object : KeyStoreRepository {
                override suspend fun generate(request: GenerateKeyStoreRequest): GenerateKeyStoreOutcome =
                    error("unused")
                override suspend fun loadAliases(path: String, password: String) = listOf("release")
                override suspend fun validateAliasPassword(
                    path: String,
                    storePassword: String,
                    alias: String?,
                    password: String,
                ) = true
            }
            val settingsVm = SettingsViewModel(prefs, AllPathsExist, effects, actions)
            val profilesVm = SigningProfilesViewModel(profiles, AllPathsExist, keyStores)
            val updateVm = UpdateViewModel(updateRepo, prefs, effects, AppDispatchers(dispatcher, dispatcher, dispatcher))
            val store = ViewModelStore().also {
                it.put("settings", settingsVm)
                it.put("profiles", profilesVm)
                it.put("update", updateVm)
            }
            val seenFocusRequests = mutableListOf<Int>()
            var dismissWindow: (() -> Unit)? = null

            try {
                setContent {
                    AppTheme(false) {
                        val offsetPx = with(LocalDensity.current) { 520.dp.roundToPx() }
                        Box(Modifier.fillMaxSize()) {
                            Box(Modifier.width(500.dp).fillMaxHeight()) {
                                SettingsContent(
                                    viewModel = settingsVm,
                                    profilesViewModel = profilesVm,
                                    updateViewModel = updateVm,
                                    useDarkTheme = false,
                                    onPickOutput = {},
                                    onBrowse = {},
                                    onOpenLog = {},
                                    signingProfilesWindow = { vm, focusRequest, dismiss ->
                                        seenFocusRequests += focusRequest
                                        dismissWindow = dismiss
                                        Popup(alignment = Alignment.TopStart, offset = IntOffset(offsetPx, 0)) {
                                            val state by vm.uiState.collectAsState()
                                            Box(Modifier.size(660.dp, 680.dp)) {
                                                SigningProfilesWindowContent(
                                                    state = state,
                                                    onIntent = vm::onIntent,
                                                    onPickKey = {},
                                                )
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }

                onNode(hasScrollAction() and !hasSetTextAction())
                    .performScrollToNode(hasTestTag("settings-manage-signing-profiles"))
                onNodeWithTag("settings-manage-signing-profiles").assertIsDisplayed().performClick()
                waitForIdle()
                onNodeWithTag("signing-profiles-window-content").assertIsDisplayed()
                onNodeWithTag("signing-profile-item-0").assertIsDisplayed()

                onNodeWithTag("settings-manage-signing-profiles").performClick()
                waitForIdle()
                assertTrue(seenFocusRequests.any { it >= 1 })

                runOnIdle { dismissWindow?.invoke() }
                waitForIdle()
                onAllNodesWithTag("signing-profiles-window-content").assertCountEquals(0)
            } finally {
                store.clear()
                effects.close()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun signingProfilesScreenSupportsFullCrudSearchAndMissingFileIndication() =
        runDesktopComposeUiTest(width = 820, height = 640) {
            val profiles = TestSigningProfiles(
                listOf(SigningCredentials("/keys/missing.jks", "store-miss", "missingAlias", "alias-miss"))
            )
            val storage = object : StorageRepository {
                override suspend fun readCapacity() = StorageCapacity(1_000, 400)
                override suspend fun inspectPath(path: String): PathMetadata {
                    val exists = path == "/keys/valid.jks"
                    return PathMetadata(isFile = exists, isDirectory = false)
                }
            }
            val keyStores = object : KeyStoreRepository {
                override suspend fun generate(request: GenerateKeyStoreRequest): GenerateKeyStoreOutcome =
                    error("unused")
                override suspend fun loadAliases(path: String, password: String): List<String>? =
                    if (path == "/keys/valid.jks" && password == "store-pass") listOf("alpha", "beta") else null

                override suspend fun validateAliasPassword(
                    path: String,
                    storePassword: String,
                    alias: String?,
                    password: String,
                ): Boolean = path == "/keys/valid.jks" &&
                    storePassword == "store-pass" &&
                    ((alias == "alpha" && password == "alpha-pass") || (alias == "beta" && password == "beta-pass"))
            }
            val vm = SigningProfilesViewModel(profiles, storage, keyStores)
            val store = ViewModelStore().also { it.put("profiles", vm) }

            try {
                runOnIdle { vm.open() }
                setContent {
                    AppTheme(false) {
                        val state by vm.uiState.collectAsState()
                        SigningProfilesScreen(
                            state = state,
                            onIntent = vm::onIntent,
                            onPickKey = {},
                        )
                    }
                }

                waitUntil { !vm.uiState.value.loading }
                onNodeWithTag("signing-profile-item-0").assertIsDisplayed()
                assertEquals(false, vm.uiState.value.items.single().fileExists)

                // Add a new valid profile
                onNodeWithTag("signing-profiles-add").performClick()
                onNodeWithTag("signing-profile-editor-save").assertIsNotEnabled()
                onNodeWithTag("signing-profile-path").performTextInput("/keys/valid.jks")
                onNodeWithTag("signing-profile-store-password").performTextInput("store-pass")
                waitUntil { vm.uiState.value.editor?.credentials?.aliases == listOf("alpha", "beta") }
                onNodeWithTag("signing-profile-store-password-toggle").performClick()
                onNodeWithTag("signing-profile-alias-password").performTextInput("alpha-pass")
                waitUntil { vm.uiState.value.editor?.canSave == true }
                onNodeWithTag("signing-profile-editor-save").assertIsEnabled().performClick()
                waitUntil { vm.uiState.value.editor == null }

                // Search & clear search
                assertEquals(2, vm.uiState.value.items.size)
                onNodeWithTag("signing-profiles-search").performTextInput("alpha")
                onAllNodesWithTag("signing-profile-item-0").assertCountEquals(1)
                onAllNodesWithTag("signing-profile-item-1").assertCountEquals(0)
                onNodeWithTag("signing-profiles-search-clear").performClick()
                onAllNodesWithTag("signing-profile-item-1").assertCountEquals(1)

                // Edit the added profile (index 0 since save prepends)
                onNodeWithTag("signing-profile-edit-0").performClick()
                waitUntil { vm.uiState.value.editor != null }
                onNodeWithTag("signing-profile-alias").performClick()
                onNodeWithText("beta").performClick()
                onNodeWithTag("signing-profile-alias-password").performTextReplacement("beta-pass")
                waitUntil { vm.uiState.value.editor?.canSave == true }
                onNodeWithTag("signing-profile-editor-save").performClick()
                waitUntil { vm.uiState.value.editor == null }
                assertEquals(
                    listOf(
                        SavedSigningProfile("/keys/valid.jks", "beta"),
                        SavedSigningProfile("/keys/missing.jks", "missingAlias"),
                    ),
                    vm.uiState.value.items.map { it.profile },
                )

                // Delete the missing profile (index 1)
                onNodeWithTag("signing-profile-delete-1").performClick()
                onNodeWithTag("signing-profile-delete-confirm").performClick()
                waitUntil { vm.uiState.value.deletingProfile == null && vm.uiState.value.items.size == 1 }
                assertEquals(
                    listOf(SavedSigningProfile("/keys/valid.jks", "beta")),
                    vm.uiState.value.items.map { it.profile },
                )
            } finally {
                store.clear()
            }
        }

    @Test
    fun searchAndEditorPreserveChineseImeCompositionAndCursorUnderDelayedStateEcho() =
        runDesktopComposeUiTest(width = 820, height = 640) {
            val profiles = TestSigningProfiles(
                listOf(SigningCredentials("/keys/中文签名.jks", "store-pass", "release", "alias-pass"))
            )
            val keyStores = object : KeyStoreRepository {
                override suspend fun generate(request: GenerateKeyStoreRequest): GenerateKeyStoreOutcome =
                    error("unused")
                override suspend fun loadAliases(path: String, password: String) = listOf("release")
                override suspend fun validateAliasPassword(
                    path: String,
                    storePassword: String,
                    alias: String?,
                    password: String,
                ) = true
            }
            val vm = SigningProfilesViewModel(profiles, AllPathsExist, keyStores)
            val store = ViewModelStore().also { it.put("profiles", vm) }
            var input: PlatformTextInputMethodRequest? = null
            var heldState by mutableStateOf<SigningProfilesUiState?>(null)

            try {
                runOnIdle { vm.open() }
                setContent {
                    InterceptPlatformTextInput({ request, _ ->
                        input = request
                        awaitCancellation()
                    }) {
                        AppTheme(false) {
                            val state by vm.uiState.collectAsState()
                            SigningProfilesScreen(
                                state = heldState ?: state,
                                onIntent = vm::onIntent,
                                onPickKey = {},
                            )
                        }
                    }
                }

                waitUntil { !vm.uiState.value.loading }

                // 1. Search box IME composition & cursor stability across delayed StateFlow echoes
                onNodeWithTag("signing-profiles-search").performTextClearance()
                runOnIdle { heldState = vm.uiState.value }
                runOnIdle {
                    val request = checkNotNull(input)
                    for (pinyin in listOf("z", "zh", "zho")) {
                        request.onEditCommand(listOf(SetComposingTextCommand(pinyin, 1)))
                        assertEquals(pinyin, request.state.text)
                        assertEquals(TextRange(pinyin.length), request.state.selection)
                        assertEquals(TextRange(0, pinyin.length), request.state.composition)
                    }
                }
                waitForIdle()
                runOnIdle {
                    val request = checkNotNull(input)
                    assertEquals("zho", request.state.text)
                    assertEquals(TextRange(0, 3), request.state.composition)
                    heldState = vm.uiState.value
                    request.onEditCommand(listOf(SetComposingTextCommand("zhongwen", 1)))
                }
                waitForIdle()
                runOnIdle {
                    val request = checkNotNull(input)
                    assertEquals("zhongwen", request.state.text)
                    assertEquals(TextRange(0, 8), request.state.composition)
                    heldState = null
                }
                waitForIdle()
                runOnIdle {
                    val request = checkNotNull(input)
                    request.onEditCommand(listOf(CommitTextCommand("中文", 1)))
                    assertEquals("中文", request.state.text)
                    assertEquals(TextRange(2), request.state.selection)
                    assertNull(request.state.composition)
                    request.onEditCommand(
                        listOf(
                            SetSelectionCommand(1, 1),
                            CommitTextCommand("签名", 1),
                        )
                    )
                    assertEquals("中签名文", request.state.text)
                    assertEquals(TextRange(3), request.state.selection)
                }
                waitForIdle()
                assertEquals("中签名文", vm.uiState.value.searchQuery)
                onNodeWithTag("signing-profiles-search-clear").performClick()
                waitForIdle()
                assertEquals("", vm.uiState.value.searchQuery)

                // 2. Editor fields IME composition & external path update
                onNodeWithTag("signing-profiles-add").performClick()
                waitForIdle()
                for (tag in listOf(
                    "signing-profile-path",
                    "signing-profile-store-password",
                    "signing-profile-alias-password",
                )) {
                    onNodeWithTag(tag).performTextClearance()
                    runOnIdle { heldState = vm.uiState.value }
                    runOnIdle {
                        val request = checkNotNull(input)
                        request.onEditCommand(listOf(SetComposingTextCommand("mi", 1)))
                        assertEquals("mi", request.state.text)
                        assertEquals(TextRange(0, 2), request.state.composition)
                    }
                    waitForIdle()
                    runOnIdle { heldState = null }
                    waitForIdle()
                    runOnIdle {
                        val request = checkNotNull(input)
                        request.onEditCommand(listOf(CommitTextCommand("密码", 1)))
                        assertEquals("密码", request.state.text)
                        assertEquals(TextRange(2), request.state.selection)
                    }
                    waitForIdle()
                }
                runOnIdle { vm.onIntent(SigningProfilesIntent.EditorKeyPathChanged("/keys/picked.jks")) }
                waitForIdle()
                onNodeWithTag("signing-profile-path").assertTextContains("/keys/picked.jks")
                onNodeWithTag("signing-profile-path").performTextClearance()
                assertEquals("", vm.uiState.value.editor?.credentials?.path)
            } finally {
                store.clear()
            }
        }
}
