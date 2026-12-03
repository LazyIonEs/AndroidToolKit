package org.tool.kit.feature.signature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.jetbrains.compose.resources.getString
import org.tool.kit.core.validation.LatestRequest
import org.tool.kit.domain.preferences.PreferencesRepository
import org.tool.kit.domain.repository.KeyStoreRepository
import org.tool.kit.domain.repository.SavedSigningProfile
import org.tool.kit.domain.repository.SigningProfileRepository
import org.tool.kit.domain.repository.StorageRepository
import org.tool.kit.domain.signing.*
import org.tool.kit.domain.usecase.SignApkUseCase
import org.tool.kit.feature.app.*
import org.tool.kit.shared.generated.resources.*
import org.tool.kit.utils.isApk
import org.tool.kit.utils.isKey

private val logger = KotlinLogging.logger("ApkSigning")

/** 持有签名表单及异步校验结果，将一次提交转换为单个或批量签名请求。 */
class ApkSigningViewModel(
    private val sign: SignApkUseCase,
    private val preferences: PreferencesRepository,
    private val storage: StorageRepository,
    keyStores: KeyStoreRepository,
    private val effects: AppEffectSink,
    val presets: SigningPresets,
    private val signingProfiles: SigningProfileRepository,
) : ViewModel() {
    private val initial = preferences.state.value
    private val _uiState = MutableStateFlow(ApkSigningUiState(form = ApkSignatureForm(outputPath = initial.userData.defaultOutputPath)))
    val uiState = _uiState.asStateFlow()
    val busy = uiState.map { it.busy }.distinctUntilChanged().stateIn(viewModelScope, SharingStarted.Eagerly, false)
    private val apkRequest = LatestRequest(viewModelScope)
    private val outputRequest = LatestRequest(viewModelScope)
    private val keyRequest = LatestRequest(viewModelScope)
    private val nameRequest = LatestRequest(viewModelScope)
    private val profileListRequest = LatestRequest(viewModelScope)
    private val profileSelection = LatestRequest(viewModelScope)
    private var outputVersion = initial.takeIf { it.ready }?.outputPathVersion
    // 标识本页面接受的操作；关闭或替换操作后，旧任务不能再发布结果。
    private var operationId = 0L
    private val credentials = SigningCredentialsValidation(viewModelScope, storage, keyStores) { aliases ->
        val form = _uiState.value.form
        setForm(form.copy(credentials = form.credentials.copy(aliases = aliases?.toList())))
    }

    init {
        viewModelScope.launch { credentials.state.collect { result -> validation { it.copy(credentials = result) } } }
        refreshPaths()
        viewModelScope.launch {
            preferences.state.filter { it.ready }.collect { snapshot ->
                if (snapshot.outputPathVersion != outputVersion) {
                    outputVersion = snapshot.outputPathVersion
                    onIntent(ApkSigningIntent.OutputPathChanged(snapshot.userData.defaultOutputPath))
                }
            }
        }
        addCloseable {
            operationId++
            apkRequest.cancel(); outputRequest.cancel(); keyRequest.cancel(); nameRequest.cancel()
            profileListRequest.cancel(); profileSelection.cancel()
            _uiState.update { it.copy(busy = false) }
        }
    }

    /** 在主线程处理页面事件，先更新本地状态，再触发相应的校验或业务操作。 */
    fun onIntent(intent: ApkSigningIntent) {
        when (intent) {
            ApkSigningIntent.Submit -> { submit(); return }
            ApkSigningIntent.Refresh -> {
                refreshPaths()
                refreshSigningProfiles()
                credentials.refreshAliasPassword(_uiState.value.form.credentials)
                return
            }
            is ApkSigningIntent.SigningProfileSelected -> {
                selectSigningProfile(intent.profile)
                return
            }
            is ApkSigningIntent.KeyPathChanged, is ApkSigningIntent.StorePasswordChanged,
            is ApkSigningIntent.AliasChanged, is ApkSigningIntent.AliasPasswordChanged -> {
                profileSelection.cancel()
                validation { it.copy(profilePending = false) }
            }
            is ApkSigningIntent.FilesDropped -> {
                intent.paths.firstOrNull { it.isApk }?.let { onIntent(ApkSigningIntent.ApkPathChanged(it)) }
                intent.paths.firstOrNull { it.isKey }?.let { onIntent(ApkSigningIntent.KeyPathChanged(it)) }
                return
            }
            else -> Unit
        }
        val old = _uiState.value.form
        val form = SigningFormReducer.field(old, intent)
        setForm(form)
        if (form.apkPath != old.apkPath) validateApk()
        if (form.outputPath != old.outputPath) validateOutput()
        if (form.credentials.path != old.credentials.path) validateKey()
        if (form.apkPath != old.apkPath || form.outputPrefix != old.outputPrefix) deriveName()
        if (intent is ApkSigningIntent.V4NameChanged) { nameRequest.cancel(); validation { it.copy(namePending = false) } }
        if (intent is ApkSigningIntent.StorePasswordChanged) credentials.passwordChanged(form.credentials)
        if (intent is ApkSigningIntent.PolicyChanged && intent.value == org.tool.kit.model.SignaturePolicy.V2Only)
            notify(UiMessage.Resource(Res.string.v2_tips))
    }

    /** 发布表单同时通知凭据校验器，保证字段状态和异步验证使用相同输入。 */
    private fun setForm(form: ApkSignatureForm) {
        _uiState.update { it.copy(form = form) }
        credentials.formChanged(form.credentials)
    }
    private fun validation(update: (ApkSigningValidation) -> ApkSigningValidation) {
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
    /** 页面恢复时重查路径，反映应用外部发生的文件变化。 */
    private fun refreshPaths() { validateApk(); validateOutput(); validateKey() }
    /** 验证普通 APK 路径；批量预设使用虚拟路径标记，不做文件检查。 */
    private fun validateApk() {
        apkRequest.cancel()
        val path = _uiState.value.form.apkPath
        val pending = path.isNotBlank() && path != presets.allPath
        validation { it.copy(apkError = false, apkPending = pending) }
        if (pending) apkRequest.launch(block = { storage.inspectPath(path).isFile }) { valid ->
            validation { it.copy(apkError = !valid, apkPending = false) }
        }
    }
    /** 检查输出目录，并让旧路径的异步结果失效。 */
    private fun validateOutput() {
        outputRequest.cancel()
        val path = _uiState.value.form.outputPath
        validation { it.copy(outputError = false, outputPending = path.isNotBlank()) }
        if (path.isNotBlank()) outputRequest.launch(block = { storage.inspectPath(path).isDirectory }) { valid ->
            validation { it.copy(outputError = !valid, outputPending = false) }
        }
    }
    /** 检查密钥文件路径；密码和别名由独立校验器处理。 */
    private fun validateKey() {
        keyRequest.cancel()
        val path = _uiState.value.form.credentials.path
        validation { it.copy(keyError = false, keyPending = path.isNotBlank()) }
        if (path.isNotBlank()) keyRequest.launch(block = { storage.inspectPath(path).isFile }) { valid ->
            validation { it.copy(keyError = !valid, keyPending = false) }
        }
    }
    /** 根据当前输入路径和前缀推导 V4 文件名，只回填相关字段而不覆盖其他表单编辑。 */
    private fun deriveName() {
        nameRequest.cancel()
        val form = _uiState.value.form
        val pending = form.apkPath.isNotBlank() && form.apkPath != presets.allPath
        validation { it.copy(namePending = pending) }
        if (pending) nameRequest.launch(block = {
            storage.inspectPath(form.apkPath).let { if (it.isFile || it.isDirectory) it.fileName else null }
        }) { name ->
            // LatestRequest rejects an earlier path/prefix revision; preserve unrelated field edits.
            _uiState.update { it.copy(form = SigningFormReducer.resolvedName(it.form, name)) }
            validation { it.copy(namePending = false) }
        }
    }

    /** 校验当前表单并固定签名策略、设置和凭据；busy 防止同一页面重复提交。 */
    private fun submit() {
        val state = _uiState.value
        if (state.busy) return
        val form = state.form
        val keys = form.credentials
        val alias = keys.aliases?.getOrNull(keys.aliasIndex)
        if (state.hasError || state.validation.pending || credentials.state.value.pending ||
            listOf(form.apkPath, form.outputPath, keys.path, keys.storePassword, keys.aliasPassword).any { it.isBlank() } || alias == null) {
            notify(UiMessage.Resource(Res.string.check_error)); return
        }
        val settings = preferences.state.value
        val request = SignApkRequest(form.apkPath, form.outputPath, form.outputPrefix,
            settings.userData.defaultSignerSuffix, settings.userData.duplicateFileRemoval,
            settings.userData.alignFileSize, settings.isHuaweiAlignFileSize, presets.huaweiPath,
            ApkSigningPolicy.valueOf(form.policy.name), form.v4FileName,
            SigningCredentials(keys.path, keys.storePassword, alias, keys.aliasPassword))
        val batch = form.apkPath == presets.allPath
        val requests = if (batch) presets.batchPaths.map { request.copy(inputPath = it) } else listOf(request)
        val id = ++operationId
        _uiState.update { it.copy(busy = true) }
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                if (batch) {
                    logger.info { "开始批量 APK 签名: count=${requests.size}, policy=${request.policy.name}" }
                }
                val outcomes = if (batch) sign.batch(requests) else listOf(sign(request))
                currentCoroutineContext().ensureActive()
                if (id != operationId) return@launch
                if (batch) {
                    val successCount = outcomes.count { it is SignApkOutcome.Success && it.outputExists }
                    val failCount = outcomes.size - successCount
                    logger.info {
                        "批量 APK 签名完成: total=${outcomes.size}, success=$successCount, failed=$failCount, policy=${request.policy.name}"
                    }
                }
                // 批量成功还要求每个输出实际存在，避免只因签名库正常返回就报告整批完成。
                val outcome = if (batch && outcomes.any { it !is SignApkOutcome.Success || !it.outputExists })
                    SignApkOutcome.Failure(null) else outcomes.last()
                val message = when (outcome) {
                    is SignApkOutcome.Success -> {
                        val shouldSave = settings.saveSigningProfiles && outcome.outputExists
                        val message = if (shouldSave && !saveSigningProfile(request.credentials)) {
                            Res.string.apk_signed_profile_save_failed
                        } else Res.string.apk_is_signed_successfully
                        SnackbarMessage(UiMessage.Resource(message), actionLabel = getString(Res.string.jump),
                            withDismissAction = true, action = SnackbarAction.OpenDirectory(outcome.outputPath))
                    }
                    is SignApkOutcome.OutputAlreadyExists -> SnackbarMessage(UiMessage.Text(getString(Res.string.output_file_already_exists, outcome.fileName)))
                    is SignApkOutcome.Failure -> SnackbarMessage(outcome.message?.let(UiMessage::Text) ?: UiMessage.Resource(Res.string.signature_failed))
                }
                currentCoroutineContext().ensureActive()
                if (id == operationId) effects.send("apk-signing", message, id)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                logger.error(error) { "APK 签名任务异常: batch=$batch, policy=${request.policy.name}" }
                currentCoroutineContext().ensureActive()
                if (id == operationId) effects.send("apk-signing", SnackbarMessage(error.message?.let(UiMessage::Text)
                    ?: UiMessage.Resource(Res.string.signature_failed)), id)
            } finally {
                if (id == operationId) _uiState.update { it.copy(busy = false) }
            }
        }
    }
    private fun notify(message: UiMessage) { viewModelScope.launch { effects.send("apk-signing", SnackbarMessage(message)) } }
}
