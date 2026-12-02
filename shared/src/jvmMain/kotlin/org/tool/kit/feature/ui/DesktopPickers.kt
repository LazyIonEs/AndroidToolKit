package org.tool.kit.feature.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalWindowInfo
import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitDialogException
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openDirectoryPicker
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.tool.kit.model.FileSelectorType
import org.tool.kit.platform.DesktopFileSelection
import org.tool.kit.utils.toFileExtensions
import java.util.concurrent.atomic.AtomicBoolean

private val logger = KotlinLogging.logger("org.tool.kit.feature.ui.DesktopPickers")

/** Process-wide gate ensuring at most one native file/directory dialog is active at a time. */
internal class PickerLaunchGate {
    private val active = AtomicBoolean(false)

    fun tryAcquire(): Boolean = active.compareAndSet(false, true)

    fun release() = active.set(false)
}

private val desktopPickerGate = PickerLaunchGate()

/** FileKit stays on its UI thread; acceptance (including executable checks) runs on IO. */
@Composable
actual fun rememberFilePickerRequest(vararg types: FileSelectorType, onSelected: (String) -> Unit): PickerRequest {
    val files = koinInject<DesktopFileSelection>()
    val currentTypes by rememberUpdatedState(types.toList())
    return rememberManagedPickerRequest(
        openDialog = {
            try {
                FileKit.openFilePicker(
                    type = FileKitType.File(currentTypes.toTypedArray().toFileExtensions()),
                    mode = FileKitMode.Single,
                )?.path
            } catch (e: FileKitDialogException) {
                logger.warn(e) { "Failed to open file picker dialog" }
                null
            }
        },
        acceptPath = { path -> files.acceptPickerPath(path, currentTypes) },
        onSelected = onSelected,
    )
}

/** Opens a multi-select native file picker without extension filtering or Koin dependencies. */
@Composable
actual fun rememberAnyFilesPickerRequest(onSelected: (List<String>) -> Unit): PickerRequest {
    return rememberManagedPickerRequest(
        openDialog = {
            try {
                FileKit.openFilePicker(
                    type = FileKitType.File(),
                    mode = FileKitMode.Multiple(),
                )?.map { it.path }?.takeIf { it.isNotEmpty() }
            } catch (e: FileKitDialogException) {
                logger.warn(e) { "Failed to open file picker dialog" }
                null
            }
        },
        onSelected = onSelected,
    )
}

/** 保留最新页面回调，取消系统目录选择时保持原表单不变。 */
@Composable
actual fun rememberDirectoryPickerRequest(onSelected: (String) -> Unit): PickerRequest {
    return rememberManagedPickerRequest(
        openDialog = {
            try {
                FileKit.openDirectoryPicker()?.path
            } catch (e: FileKitDialogException) {
                logger.warn(e) { "Failed to open directory picker dialog" }
                null
            }
        },
        onSelected = onSelected,
    )
}

/**
 * Manages the loading state around launching an OS picker dialog:
 * sets loading immediately on click, renders two frames so the indicator paints before the native
 * modal call runs, clears loading as soon as the app window loses focus to the popped-up dialog
 * (or when the dialog returns/cancels), and blocks concurrent picker launches via [gate].
 */
@Composable
internal fun <T : Any> rememberManagedPickerRequest(
    openDialog: suspend () -> T?,
    acceptPath: suspend (T) -> T? = { it },
    onSelected: (T) -> Unit,
    gate: PickerLaunchGate = desktopPickerGate,
): PickerRequest {
    val scope = rememberCoroutineScope()
    val windowInfo = LocalWindowInfo.current
    val loadingState = remember { mutableStateOf(false) }
    val currentOpenDialog by rememberUpdatedState(openDialog)
    val currentAcceptPath by rememberUpdatedState(acceptPath)
    val currentOnSelected by rememberUpdatedState(onSelected)
    val currentWindowInfo by rememberUpdatedState(windowInfo)

    return remember(scope, gate) {
        PickerRequest(loadingState) {
            if (!scope.isActive || !gate.tryAcquire()) return@PickerRequest
            loadingState.value = true
            var entered = false
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                entered = true
                val path = try {
                    withFrameNanos {}
                    withFrameNanos {}
                    val focusWatcher = launch(start = CoroutineStart.UNDISPATCHED) {
                        snapshotFlow { currentWindowInfo.isWindowFocused }
                            .drop(1)
                            .first { !it }
                        loadingState.value = false
                    }
                    try {
                        currentOpenDialog()
                    } finally {
                        focusWatcher.cancel()
                    }
                } finally {
                    loadingState.value = false
                    gate.release()
                }
                if (path != null) {
                    currentAcceptPath(path)?.let { currentOnSelected(it) }
                }
            }
            if (!entered) {
                loadingState.value = false
                gate.release()
            }
        }
    }
}
