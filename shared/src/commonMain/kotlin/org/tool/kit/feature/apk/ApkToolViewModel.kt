package org.tool.kit.feature.apk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.tool.kit.core.validation.LatestRequest
import org.tool.kit.domain.apk.BuildApkOutcome
import org.tool.kit.domain.apk.BuildApkRequest
import org.tool.kit.domain.preferences.PreferencesRepository
import org.tool.kit.domain.repository.KeyStoreRepository
import org.tool.kit.domain.repository.SavedSigningProfile
import org.tool.kit.domain.repository.SigningProfileRepository
import org.tool.kit.domain.repository.StorageRepository
import org.tool.kit.domain.signing.ApkSigningPolicy
import org.tool.kit.domain.signing.SignApkOutcome
import org.tool.kit.domain.signing.SignApkRequest
import org.tool.kit.domain.signing.SigningCredentials
import org.tool.kit.domain.usecase.BuildApkUseCase
import org.tool.kit.feature.app.AppEffectSink
import org.tool.kit.feature.app.SnackbarAction
import org.tool.kit.feature.app.SnackbarMessage
import org.tool.kit.feature.app.UiMessage
import org.tool.kit.feature.signature.SigningCredentialsUi
import org.tool.kit.feature.signature.SigningCredentialsValidation
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.apk_signed_profile_save_failed
import org.tool.kit.shared.generated.resources.build_end
import org.tool.kit.shared.generated.resources.build_failure
import org.tool.kit.shared.generated.resources.check_empty
import org.tool.kit.shared.generated.resources.check_error
import org.tool.kit.shared.generated.resources.jump
import org.tool.kit.shared.generated.resources.signing_profile_load_failed
import org.tool.kit.utils.formatFileSize
import org.tool.kit.utils.isImage
import org.tool.kit.utils.isKey

private val logger = KotlinLogging.logger("ApkTool")

/** 管理 APK 构建表单和可选签名，路径校验与构建任务分别维护生命周期。 */
class ApkToolViewModel(
    private val build: BuildApkUseCase,
    private val preferences: PreferencesRepository,
    private val storage: StorageRepository,
    keyStores: KeyStoreRepository,
    private val effects: AppEffectSink,
    private val huaweiPresetPath: String,
    private val signingProfiles: SigningProfileRepository,
) : ViewModel() {
    private val initial = preferences.state.value
    private val _uiState =
        MutableStateFlow(ApkToolUiState(form = ApkToolForm(outputPath = initial.userData.defaultOutputPath)))
    val uiState = _uiState.asStateFlow()
    val busy = uiState.map { it.busy }.distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    private val outputRequest = LatestRequest(viewModelScope)
    private val iconRequest = LatestRequest(viewModelScope)
    private val keyRequest = LatestRequest(viewModelScope)
    private val profileListRequest = LatestRequest(viewModelScope)
    private val profileSelection = LatestRequest(viewModelScope)
    private var outputVersion = initial.takeIf { it.ready }?.outputPathVersion

    // 标识本页面接受的操作；关闭或替换操作后，旧任务不能再发布结果。
    private var operationId = 0L
    private val credentials =
        SigningCredentialsValidation(viewModelScope, storage, keyStores) { aliases ->
            val form = _uiState.value.form
            setForm(form.copy(credentials = form.credentials.copy(aliases = aliases?.toList())))
        }

    init {
        viewModelScope.launch {
            credentials.state.collect { result ->
                validation {
                    it.copy(
                        credentials = result
                    )
                }
            }
        }
        refreshPaths()
        viewModelScope.launch {
            preferences.state.filter { it.ready }.collect { snapshot ->
                if (snapshot.outputPathVersion != outputVersion) {
                    outputVersion = snapshot.outputPathVersion
                    onIntent(ApkToolIntent.OutputPathChanged(snapshot.userData.defaultOutputPath))
                }
            }
        }
        addCloseable {
            operationId++
            outputRequest.cancel(); iconRequest.cancel(); keyRequest.cancel()
            profileListRequest.cancel(); profileSelection.cancel()
            _uiState.update { it.copy(busy = false) }
        }
    }

    /** 在主线程处理页面事件，先更新本地状态，再触发相应的校验或业务操作。 */
    fun onIntent(intent: ApkToolIntent) {
        when (intent) {
            ApkToolIntent.Submit -> {
                submit(); return
            }

            ApkToolIntent.Refresh -> {
                refreshPaths()
                refreshSigningProfiles()
                credentials.refreshAliasPassword(_uiState.value.form.credentials)
                return
            }

            is ApkToolIntent.SigningProfileSelected -> {
                selectSigningProfile(intent.profile)
                return
            }

            is ApkToolIntent.EnableSignChanged, is ApkToolIntent.KeyPathChanged,
            is ApkToolIntent.StorePasswordChanged, is ApkToolIntent.AliasChanged,
            is ApkToolIntent.AliasPasswordChanged -> {
                profileSelection.cancel()
                validation { it.copy(profilePending = false) }
            }

            is ApkToolIntent.FilesDropped -> {
                // The platform has filtered the entire list for existence; this page uses only its first item.
                intent.paths.firstOrNull()?.let { path ->
                    if (path.isImage) onIntent(ApkToolIntent.IconPathChanged(path))
                    else if (path.isKey) onIntent(ApkToolIntent.KeyPathChanged(path))
                }
                return
            }

            else -> Unit
        }
        val old = _uiState.value.form
        val form = ApkToolFormReducer.field(old, intent)
        setForm(form)
        if (form.outputPath != old.outputPath) validateOutput()
        if (form.icon != old.icon) validateIcon()
        if (form.credentials.path != old.credentials.path) validateKey()
        if (intent is ApkToolIntent.StorePasswordChanged) credentials.passwordChanged(form.credentials)
    }

    /** 发布构建表单，并同步可选签名凭据的校验输入。 */
    private fun setForm(form: ApkToolForm) {
        _uiState.update { it.copy(form = form) }
        credentials.formChanged(form.credentials)
    }

    private fun validation(update: (ApkToolValidation) -> ApkToolValidation) {
        _uiState.update { it.copy(validation = update(it.validation)) }
    }

    private fun refreshSigningProfiles() {
        profileListRequest.launch(block = { tryProfileOperation { signingProfiles.list() } }) { profiles ->
            if (profiles != null) _uiState.update { it.copy(savedSigningProfiles = profiles) }
            else notify(UiMessage.Resource(Res.string.signing_profile_load_failed))
        }
    }

    private fun selectSigningProfile(profile: SavedSigningProfile) {
        validation { it.copy(profilePending = true) }
        profileSelection.launch(block = { tryProfileOperation { signingProfiles.load(profile) } }) { saved ->
            validation { it.copy(profilePending = false) }
            if (saved == null) {
                notify(UiMessage.Resource(Res.string.signing_profile_load_failed))
                return@launch
            }
            val restored = SigningCredentialsUi(
                path = saved.path,
                storePassword = saved.storePassword,
                aliasPassword = saved.aliasPassword,
            )
            setForm(_uiState.value.form.copy(credentials = restored))
            validateKey()
            credentials.passwordChanged(restored) { aliases ->
                val form = _uiState.value.form
                val index = aliases?.indexOf(profile.alias) ?: -1
                val currentPassword = form.credentials.aliasPassword
                setForm(form.copy(credentials = form.credentials.copy(
                    aliases = aliases?.toList(),
                    aliasIndex = index,
                    aliasPassword = if (index < 0 && currentPassword == saved.aliasPassword) "" else currentPassword,
                )))
            }
        }
    }

    private suspend fun <T> tryProfileOperation(operation: suspend () -> T): T? = try {
        operation()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        // Never log credentials or exception details from profile store.
        logger.warn { "签名配置操作失败 (${error.javaClass.simpleName})" }
        null
    }

    private suspend fun saveSigningProfile(credentials: SigningCredentials): Boolean {
        val profiles = tryProfileOperation { signingProfiles.save(credentials) } ?: return false
        currentCoroutineContext().ensureActive()
        profileListRequest.cancel()
        _uiState.update { it.copy(savedSigningProfiles = profiles) }
        return true
    }

    /** 重新校验输出、图标和密钥路径，以反映页面停留期间的外部文件变化。 */
    private fun refreshPaths() {
        validateOutput(); validateIcon(); validateKey()
    }

    /** 验证非空输出路径是否为目录，空值交由提交时的必填检查处理。 */
    private fun validateOutput() {
        outputRequest.cancel()
        val path = _uiState.value.form.outputPath
        validation { it.copy(outputError = false, outputPending = path.isNotBlank()) }
        if (path.isNotBlank()) outputRequest.launch(block = { storage.inspectPath(path).isDirectory }) { valid ->
            validation { it.copy(outputError = !valid, outputPending = false) }
        }
    }

    /** 异步确认非空图标路径为文件，空图标表示沿用模板资源。 */
    private fun validateIcon() {
        iconRequest.cancel()
        val path = _uiState.value.form.icon
        validation { it.copy(iconError = false, iconPending = path.isNotBlank()) }
        if (path.isNotBlank()) iconRequest.launch(block = { storage.inspectPath(path).isFile }) { valid ->
            validation { it.copy(iconError = !valid, iconPending = false) }
        }
    }

    /** 读取密钥路径的文件状态，待完成状态供可选签名提交检查使用。 */
    private fun validateKey() {
        keyRequest.cancel()
        val path = _uiState.value.form.credentials.path
        validation { it.copy(keyError = false, keyPending = path.isNotBlank()) }
        if (path.isNotBlank()) keyRequest.launch(block = { storage.inspectPath(path).isFile }) { valid ->
            validation { it.copy(keyError = !valid, keyPending = false) }
        }
    }

    /** 按提交顺序检查必填项和待完成校验，固定构建参数与可选签名配置后启动任务。 */
    private fun submit() {
        val state = _uiState.value
        if (state.busy) return
        val form = state.form
        val validation = state.validation
        // Check submission fields in order. Completed key/password errors
        // are displayed inline but optional-signing failure still belongs to the build outcome.
        if (validation.outputError || validation.iconError || validation.outputPending || validation.iconPending ||
            (form.enableSign && (validation.keyPending || validation.profilePending || credentials.state.value.pending))
        ) {
            notify(UiMessage.Resource(Res.string.check_error)); return
        }
        if (listOf(
                form.outputPath, form.packageName, form.targetSdkVersion, form.minSdkVersion,
                form.versionName, form.appName
            ).any { it.isBlank() } || form.versionCode.isEmpty()
        ) {
            notify(UiMessage.Resource(Res.string.check_empty)); return
        }
        val settings = preferences.state.value
        val keys = form.credentials
        val signing = if (form.enableSign) SignApkRequest(
            "", form.outputPath, "",
            settings.userData.defaultSignerSuffix, settings.userData.duplicateFileRemoval,
            settings.userData.alignFileSize, settings.isHuaweiAlignFileSize, huaweiPresetPath,
            ApkSigningPolicy.valueOf(form.policy.name), "apk-name.apk.idsig",
            SigningCredentials(
                keys.path,
                keys.storePassword,
                keys.aliases?.getOrNull(keys.aliasIndex),
                keys.aliasPassword
            )
        ) else null
        val request = BuildApkRequest(
            form.outputPath, form.icon, form.packageName, form.targetSdkVersion,
            form.minSdkVersion, form.versionCode, form.versionName, form.appName, signing
        )
        val id = ++operationId
        _uiState.update { it.copy(busy = true) }
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                val result = build(request)
                currentCoroutineContext().ensureActive()
                if (id != operationId) return@launch
                val message = when (result) {
                    is BuildApkOutcome.Success -> {
                        logger.info {
                            "APK 构建流程完成: outputPath=${result.outputPath}, sizeBytes=${result.sizeBytes}, signed=${result.signing != null}, signingOutcome=${result.signing?.let { it::class.simpleName } ?: "none"}"
                        }
                        val signedCredentials = request.signing?.credentials?.takeIf {
                            settings.saveSigningProfiles &&
                                result.signing is SignApkOutcome.Success &&
                                result.signing.outputExists &&
                                it.path.isNotBlank() &&
                                !it.alias.isNullOrBlank()
                        }
                        val uiMessage = if (signedCredentials != null && !saveSigningProfile(signedCredentials)) {
                            UiMessage.Resource(Res.string.apk_signed_profile_save_failed)
                        } else {
                            UiMessage.Text(
                                getString(
                                    Res.string.build_end,
                                    result.sizeBytes.formatFileSize()
                                )
                            )
                        }
                        SnackbarMessage(
                            uiMessage,
                            actionLabel = getString(Res.string.jump),
                            withDismissAction = true,
                            action = SnackbarAction.OpenDirectory(result.outputPath)
                        )
                    }

                    is BuildApkOutcome.Failure -> {
                        logger.warn { "APK 构建流程失败: packageName=${request.packageName}, reason=${result.message ?: "unknown"}" }
                        SnackbarMessage(
                            result.message?.let(UiMessage::Text)
                                ?: UiMessage.Resource(Res.string.build_failure)
                        )
                    }
                }
                currentCoroutineContext().ensureActive()
                if (id == operationId) effects.send("apk-tool", message, id)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                logger.error(error) { "APK 构建任务异常: packageName=${request.packageName}" }
                currentCoroutineContext().ensureActive()
                if (id == operationId) effects.send(
                    "apk-tool", SnackbarMessage(
                        error.message?.let(UiMessage::Text)
                            ?: UiMessage.Resource(Res.string.build_failure)
                    ), id
                )
            } finally {
                if (id == operationId) _uiState.update { it.copy(busy = false) }
            }
        }
    }

    private fun notify(message: UiMessage) {
        viewModelScope.launch { effects.send("apk-tool", SnackbarMessage(message)) }
    }
}
