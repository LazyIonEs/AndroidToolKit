package org.tool.kit.feature.setting

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.tool.kit.feature.ui.rememberFilePickerRequest
import org.tool.kit.model.FileSelectorType
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.icon
import org.tool.kit.shared.generated.resources.signing_profiles_manager_title
import org.tool.kit.theme.AppTheme
import java.awt.Dimension

/** A dedicated native window for managing saved APK signing profiles. */
@Composable
internal fun SigningProfilesWindow(
    viewModel: SigningProfilesViewModel,
    useDarkTheme: Boolean,
    focusRequest: Int = 0,
    onDismiss: () -> Unit,
) {
    val windowState = rememberWindowState(
        position = WindowPosition(Alignment.Center),
        size = DpSize(760.dp, 580.dp),
    )
    Window(
        onCloseRequest = { if (!viewModel.uiState.value.busy) onDismiss() },
        state = windowState,
        title = stringResource(Res.string.signing_profiles_manager_title),
        icon = painterResource(Res.drawable.icon),
    ) {
        SideEffect { window.minimumSize = Dimension(640, 480) }
        LaunchedEffect(focusRequest) {
            if (focusRequest > 0) {
                windowState.isMinimized = false
                window.toFront()
                window.requestFocus()
            }
        }
        AppTheme(useDarkTheme) {
            val state by viewModel.uiState.collectAsState()
            val keyPicker = rememberFilePickerRequest(FileSelectorType.KEY) { path ->
                viewModel.onIntent(SigningProfilesIntent.EditorKeyPathChanged(path))
            }
            SigningProfilesWindowContent(
                state = state,
                onIntent = viewModel::onIntent,
                onPickKey = keyPicker::launch,
                pickingKey = keyPicker.loading,
            )
        }
    }
}

/** Shared content wrapper for the native window and offscreen UI tests. */
@Composable
internal fun SigningProfilesWindowContent(
    state: SigningProfilesUiState,
    onIntent: (SigningProfilesIntent) -> Unit,
    onPickKey: () -> Unit,
    pickingKey: Boolean = false,
) {
    Box(Modifier.fillMaxSize().testTag("signing-profiles-window-content")) {
        SigningProfilesScreen(
            state = state,
            onIntent = onIntent,
            onPickKey = onPickKey,
            pickingKey = pickingKey,
        )
    }
}
