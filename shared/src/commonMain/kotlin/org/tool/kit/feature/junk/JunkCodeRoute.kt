package org.tool.kit.feature.junk

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.tool.kit.LocalIsAppDarkTheme
import org.tool.kit.feature.ui.rememberDirectoryPickerRequest

/** 绑定垃圾代码页面状态和输出目录选择，在页面进入时刷新路径校验并管理使用说明弹窗。 */
@Composable
fun JunkCodeRoute(
    viewModel: JunkCodeViewModel = koinViewModel(),
    useDarkTheme: Boolean = LocalIsAppDarkTheme.current,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showGuide by remember { mutableStateOf(false) }
    var guideFocusRequest by remember { mutableIntStateOf(0) }
    LaunchedEffect(viewModel) { viewModel.onIntent(JunkCodeIntent.Refresh) }
    val pickOutput = rememberDirectoryPickerRequest { viewModel.onIntent(JunkCodeIntent.OutputPathChanged(it)) }
    JunkCodeScreen(
        state = state,
        onIntent = viewModel::onIntent,
        pickOutput = pickOutput::launch,
        pickingOutput = pickOutput.loading,
        onOpenGuide = {
            if (showGuide) guideFocusRequest++ else showGuide = true
        },
    )
    if (showGuide) {
        JunkUsageGuideWindow(
            state = state,
            useDarkTheme = useDarkTheme,
            focusRequest = guideFocusRequest,
            onDismiss = { showGuide = false },
        )
    }
}
