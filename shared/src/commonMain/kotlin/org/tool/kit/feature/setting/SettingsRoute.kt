package org.tool.kit.feature.setting

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.mikepenz.aboutlibraries.ui.compose.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.variant.LibraryDetailMode
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.tool.kit.LocalIsAppDarkTheme
import org.tool.kit.feature.app.DesktopActionHandler
import org.tool.kit.feature.ui.rememberDirectoryPickerRequest
import org.tool.kit.feature.update.UpdateIntent
import org.tool.kit.feature.update.UpdateViewModel
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.icon

/** 组合设置、更新检查和桌面操作回调，负责打开许可证窗口与签名管理窗口。 */
@Composable
fun SettingsRoute(
    updateViewModel: UpdateViewModel,
    actions: DesktopActionHandler,
    viewModel: SettingsViewModel = koinViewModel(),
    profilesViewModel: SigningProfilesViewModel = koinViewModel(),
    useDarkTheme: Boolean = LocalIsAppDarkTheme.current,
) {
    val scope = rememberCoroutineScope()
    LaunchedEffect(viewModel) { viewModel.onIntent(SettingsIntent.Refresh) }
    DisposableEffect(profilesViewModel) {
        onDispose { profilesViewModel.close() }
    }
    val picker = rememberDirectoryPickerRequest { viewModel.onIntent(SettingsIntent.OutputPath(it)) }
    SettingsContent(
        viewModel = viewModel,
        profilesViewModel = profilesViewModel,
        updateViewModel = updateViewModel,
        useDarkTheme = useDarkTheme,
        onPickOutput = picker::launch,
        onBrowse = actions::browse,
        onOpenLog = { scope.launch { actions.openDirectory(viewModel.uiState.value.logFilePath) } },
        pickingOutput = picker.loading,
    )
}

@Composable
internal fun SettingsContent(
    viewModel: SettingsViewModel,
    profilesViewModel: SigningProfilesViewModel,
    updateViewModel: UpdateViewModel,
    useDarkTheme: Boolean,
    onPickOutput: () -> Unit,
    onBrowse: (String) -> Unit,
    onOpenLog: () -> Unit,
    pickingOutput: Boolean = false,
    librariesWindow: @Composable (() -> Unit) -> Unit = { AboutLibrariesWindow(it) },
    signingProfilesWindow: @Composable (
        SigningProfilesViewModel,
        Int,
        () -> Unit,
    ) -> Unit = { vm, focusRequest, dismiss ->
        SigningProfilesWindow(
            viewModel = vm,
            useDarkTheme = useDarkTheme,
            focusRequest = focusRequest,
            onDismiss = dismiss,
        )
    },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val update by updateViewModel.uiState.collectAsStateWithLifecycle()
    var managingProfiles by remember { mutableStateOf(false) }
    var profilesFocusRequest by remember { mutableIntStateOf(0) }

    SettingsScreen(
        state = state,
        isCheckUpdate = update.checking,
        onIntent = viewModel::onIntent,
        onCheckUpdate = { updateViewModel.onIntent(UpdateIntent.Check()) },
        onPickOutput = onPickOutput,
        onBrowse = onBrowse,
        onOpenLog = onOpenLog,
        librariesWindow = librariesWindow,
        pickingOutput = pickingOutput,
        onManageSigningProfiles = {
            if (managingProfiles) {
                profilesFocusRequest++
            } else {
                profilesViewModel.open()
                managingProfiles = true
            }
        },
    )

    if (managingProfiles) {
        signingProfilesWindow(profilesViewModel, profilesFocusRequest) {
            if (!profilesViewModel.uiState.value.busy) {
                profilesViewModel.close()
                managingProfiles = false
            }
        }
    }
}

/** 创建独立许可证窗口，通过挂起加载器读取随应用打包的依赖元数据。 */
@Composable
internal fun AboutLibrariesWindow(onCloseRequest: () -> Unit) {
    val windowState = rememberWindowState(size = DpSize(800.dp, 600.dp))
    Window(
        onCloseRequest = onCloseRequest,
        state = windowState,
        title = "Open Source Licenses",
        icon = painterResource(Res.drawable.icon),
        alwaysOnTop = true
    ) {
        val libraries by produceLibraries {
            Res.readBytes("files/aboutlibraries.json").decodeToString()
        }
        LibrariesContainer(
            libraries = libraries,
            modifier = Modifier.fillMaxSize(),
            detailMode = LibraryDetailMode.Sheet
        )
    }
}
