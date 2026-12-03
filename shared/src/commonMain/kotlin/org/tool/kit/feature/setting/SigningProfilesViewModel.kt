package org.tool.kit.feature.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.tool.kit.core.validation.LatestRequest
import org.tool.kit.domain.repository.KeyStoreRepository
import org.tool.kit.domain.repository.SavedSigningProfile
import org.tool.kit.domain.repository.SigningProfileRepository
import org.tool.kit.domain.repository.StorageRepository
import org.tool.kit.domain.signing.SigningCredentials
import org.tool.kit.feature.signature.SigningCredentialsUi
import org.tool.kit.feature.signature.SigningCredentialsValidation
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.signing_profile_load_failed
import org.tool.kit.shared.generated.resources.signing_profiles_delete_failed
import org.tool.kit.shared.generated.resources.signing_profiles_deleted
import org.tool.kit.shared.generated.resources.signing_profiles_save_failed
import org.tool.kit.shared.generated.resources.signing_profiles_saved

private val logger = KotlinLogging.logger("SigningProfiles")

/** Manages saved signing profiles (list, search, add, edit, delete) in a dedicated window. */
class SigningProfilesViewModel(
    private val signingProfiles: SigningProfileRepository,
    private val storage: StorageRepository,
    keyStores: KeyStoreRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SigningProfilesUiState())
    val uiState = _uiState.asStateFlow()

    private val listRequest = LatestRequest(viewModelScope)
    private val fileCheckRequest = LatestRequest(viewModelScope)
    private val loadProfileRequest = LatestRequest(viewModelScope)
    private val keyPathRequest = LatestRequest(viewModelScope)
    private var nextNoticeId = 0L

    private val credentialsValidation = SigningCredentialsValidation(viewModelScope, storage, keyStores) { aliases ->
        onEditorAliasesLoaded(aliases)
    }

    init {
        viewModelScope.launch {
            credentialsValidation.state.collect { validationState ->
                _uiState.update { state ->
                    val editor = state.editor ?: return@update state
                    state.copy(editor = editor.copy(credentialsValidation = validationState))
                }
            }
        }
        addCloseable {
            clearSession()
        }
    }

    fun open() {
        if (_uiState.value.busy) return
        cancelAllRequests()
        credentialsValidation.formChanged(SigningCredentialsUi())
        _uiState.value = SigningProfilesUiState(loading = true)
        refresh()
    }

    fun close() {
        if (_uiState.value.busy) return
        clearSession()
    }

    fun onIntent(intent: SigningProfilesIntent) {
        when (intent) {
            SigningProfilesIntent.Refresh -> refresh()
            is SigningProfilesIntent.SearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = intent.value) }
            }
            SigningProfilesIntent.StartAdd -> startAdd()
            is SigningProfilesIntent.StartEdit -> startEdit(intent.profile)
            SigningProfilesIntent.CancelEditor -> cancelEditor()
            is SigningProfilesIntent.EditorKeyPathChanged -> updateKeyPath(intent.value)
            is SigningProfilesIntent.EditorStorePasswordChanged -> updateStorePassword(intent.value)
            is SigningProfilesIntent.EditorAliasChanged -> updateAlias(intent.index)
            is SigningProfilesIntent.EditorAliasPasswordChanged -> updateAliasPassword(intent.value)
            SigningProfilesIntent.SaveEditor -> saveEditor()
            is SigningProfilesIntent.RequestDelete -> {
                if (!_uiState.value.busy) {
                    _uiState.update { it.copy(deletingProfile = intent.profile) }
                }
            }
            SigningProfilesIntent.DismissDelete -> {
                if (!_uiState.value.deleting) {
                    _uiState.update { it.copy(deletingProfile = null) }
                }
            }
            SigningProfilesIntent.ConfirmDelete -> confirmDelete()
            is SigningProfilesIntent.DismissNotice -> {
                _uiState.update { state ->
                    if (state.notice?.id == intent.id) state.copy(notice = null) else state
                }
            }
        }
    }

    private fun refresh() {
        _uiState.update { it.copy(loading = true, loadFailed = false) }
        listRequest.launch(block = { tryProfileOperation { signingProfiles.list() } }) { profiles ->
            if (profiles == null) {
                _uiState.update { it.copy(loading = false, loadFailed = true) }
                postNotice(Res.string.signing_profile_load_failed)
                return@launch
            }
            updateItems(profiles)
            _uiState.update { it.copy(loading = false, loadFailed = false) }
        }
    }

    private fun updateItems(profiles: List<SavedSigningProfile>) {
        val previousStatuses = _uiState.value.items.associate { it.profile.path to it.fileExists }
        _uiState.update { state ->
            state.copy(
                items = profiles.map { profile ->
                    SigningProfileItemUi(profile, fileExists = previousStatuses[profile.path])
                }
            )
        }
        checkProfileFiles(profiles)
    }

    private fun checkProfileFiles(profiles: List<SavedSigningProfile>) {
        fileCheckRequest.cancel()
        val distinctPaths = profiles.map { it.path }.distinct()
        if (distinctPaths.isEmpty()) return
        fileCheckRequest.launch(block = {
            distinctPaths.associateWith { path -> storage.inspectPath(path).isFile }
        }) { existsMap ->
            _uiState.update { state ->
                state.copy(
                    items = state.items.map { item ->
                        val exists = existsMap[item.profile.path]
                        if (exists != null) item.copy(fileExists = exists) else item
                    }
                )
            }
        }
    }

    private fun startAdd() {
        if (_uiState.value.busy) return
        loadProfileRequest.cancel()
        keyPathRequest.cancel()
        credentialsValidation.formChanged(SigningCredentialsUi())
        _uiState.update { it.copy(editor = SigningProfileEditorState()) }
    }

    private fun startEdit(profile: SavedSigningProfile) {
        if (_uiState.value.busy) return
        keyPathRequest.cancel()
        _uiState.update { it.copy(loadingProfile = profile) }
        loadProfileRequest.launch(block = { tryProfileOperation { signingProfiles.load(profile) } }) { saved ->
            _uiState.update { it.copy(loadingProfile = null) }
            if (saved == null) {
                postNotice(Res.string.signing_profile_load_failed)
                return@launch
            }
            val credentials = SigningCredentialsUi(
                path = saved.path,
                storePassword = saved.storePassword,
                aliasPassword = saved.aliasPassword,
            )
            _uiState.update {
                it.copy(
                    editor = SigningProfileEditorState(
                        original = profile,
                        credentials = credentials,
                        preferredAlias = saved.alias ?: profile.alias,
                    )
                )
            }
            validateEditorKeyPath()
            if (credentials.path.isNotBlank() && credentials.storePassword.isNotBlank()) {
                loadEditorAliases()
            } else {
                credentialsValidation.formChanged(credentials)
            }
        }
    }

    private fun cancelEditor() {
        val editor = _uiState.value.editor ?: return
        if (editor.saving) return
        keyPathRequest.cancel()
        credentialsValidation.formChanged(SigningCredentialsUi())
        _uiState.update { it.copy(editor = null) }
    }

    private fun updateKeyPath(value: String) {
        val editor = _uiState.value.editor ?: return
        if (editor.saving) return
        val updated = editor.credentials.copy(
            path = value,
            aliases = null,
            aliasIndex = 0,
        )
        _uiState.update { state ->
            val current = state.editor ?: return@update state
            state.copy(
                editor = current.copy(
                    credentials = updated,
                    aliasesChecked = false,
                    errorMessage = null,
                )
            )
        }
        validateEditorKeyPath()
        if (updated.path.isNotBlank() && updated.storePassword.isNotBlank()) {
            loadEditorAliases()
        } else {
            credentialsValidation.formChanged(updated)
        }
    }

    private fun updateStorePassword(value: String) {
        val editor = _uiState.value.editor ?: return
        if (editor.saving) return
        val updated = editor.credentials.copy(
            storePassword = value,
            aliases = null,
            aliasIndex = 0,
        )
        _uiState.update { state ->
            val current = state.editor ?: return@update state
            state.copy(
                editor = current.copy(
                    credentials = updated,
                    aliasesChecked = false,
                    errorMessage = null,
                )
            )
        }
        if (updated.path.isNotBlank() && value.isNotBlank()) {
            loadEditorAliases()
        } else {
            credentialsValidation.formChanged(updated)
        }
    }

    private fun updateAlias(index: Int) {
        val editor = _uiState.value.editor ?: return
        if (editor.saving) return
        val aliases = editor.credentials.aliases
        val changed = index != editor.credentials.aliasIndex
        val updated = editor.credentials.copy(
            aliasIndex = index,
            aliasPassword = if (changed) "" else editor.credentials.aliasPassword,
        )
        _uiState.update { state ->
            val current = state.editor ?: return@update state
            state.copy(
                editor = current.copy(
                    credentials = updated,
                    preferredAlias = aliases?.getOrNull(index) ?: current.preferredAlias,
                    errorMessage = null,
                )
            )
        }
        credentialsValidation.formChanged(updated)
    }

    private fun updateAliasPassword(value: String) {
        val editor = _uiState.value.editor ?: return
        if (editor.saving) return
        val updated = editor.credentials.copy(aliasPassword = value)
        _uiState.update { state ->
            val current = state.editor ?: return@update state
            state.copy(editor = current.copy(credentials = updated, errorMessage = null))
        }
        credentialsValidation.formChanged(updated)
    }

    private fun validateEditorKeyPath() {
        keyPathRequest.cancel()
        val path = _uiState.value.editor?.credentials?.path.orEmpty()
        val pending = path.isNotBlank()
        _uiState.update { state ->
            val editor = state.editor ?: return@update state
            state.copy(editor = editor.copy(keyError = false, keyPending = pending))
        }
        if (pending) {
            keyPathRequest.launch(block = { storage.inspectPath(path).isFile }) { valid ->
                _uiState.update { state ->
                    val editor = state.editor ?: return@update state
                    state.copy(editor = editor.copy(keyError = !valid, keyPending = false))
                }
            }
        }
    }

    private fun loadEditorAliases() {
        val editor = _uiState.value.editor ?: return
        credentialsValidation.passwordChanged(editor.credentials) { aliases ->
            onEditorAliasesLoaded(aliases)
        }
    }

    private fun onEditorAliasesLoaded(aliases: List<String>?) {
        val editor = _uiState.value.editor ?: return
        val list = aliases?.toList()
        val preferred = editor.preferredAlias
        val index = when {
            list.isNullOrEmpty() -> -1
            preferred != null && preferred in list -> list.indexOf(preferred)
            else -> 0
        }
        val updated = editor.credentials.copy(
            aliases = list,
            aliasIndex = index,
        )
        _uiState.update { state ->
            val current = state.editor ?: return@update state
            state.copy(
                editor = current.copy(
                    credentials = updated,
                    aliasesChecked = true,
                    preferredAlias = list?.getOrNull(index) ?: current.preferredAlias,
                )
            )
        }
        credentialsValidation.formChanged(updated)
    }

    private fun saveEditor() {
        val editor = _uiState.value.editor ?: return
        if (!editor.canSave) return
        val alias = editor.selectedAlias ?: return
        val credentials = SigningCredentials(
            path = editor.credentials.path,
            storePassword = editor.credentials.storePassword,
            alias = alias,
            aliasPassword = editor.credentials.aliasPassword,
        )
        val original = editor.original
        _uiState.update { state ->
            val current = state.editor ?: return@update state
            state.copy(editor = current.copy(saving = true, errorMessage = null))
        }
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            val profiles = tryProfileOperation {
                if (original != null) signingProfiles.replace(original, credentials)
                else signingProfiles.save(credentials)
            }
            currentCoroutineContext().ensureActive()
            if (profiles == null) {
                _uiState.update { state ->
                    val current = state.editor ?: return@update state
                    state.copy(editor = current.copy(saving = false, errorMessage = Res.string.signing_profiles_save_failed))
                }
                return@launch
            }
            listRequest.cancel()
            keyPathRequest.cancel()
            credentialsValidation.formChanged(SigningCredentialsUi())
            updateItems(profiles)
            _uiState.update { it.copy(editor = null, loading = false, loadFailed = false) }
            postNotice(Res.string.signing_profiles_saved)
        }
    }

    private fun confirmDelete() {
        val state = _uiState.value
        val target = state.deletingProfile ?: return
        if (state.deleting) return
        _uiState.update { it.copy(deleting = true) }
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            val profiles = tryProfileOperation { signingProfiles.delete(target) }
            currentCoroutineContext().ensureActive()
            if (profiles == null) {
                _uiState.update { it.copy(deleting = false, deletingProfile = null) }
                postNotice(Res.string.signing_profiles_delete_failed)
                return@launch
            }
            listRequest.cancel()
            updateItems(profiles)
            _uiState.update { it.copy(deleting = false, deletingProfile = null, loading = false, loadFailed = false) }
            postNotice(Res.string.signing_profiles_deleted)
        }
    }

    private fun postNotice(message: StringResource) {
        val id = ++nextNoticeId
        _uiState.update { it.copy(notice = SigningProfileNotice(id, message)) }
    }

    private fun clearSession() {
        cancelAllRequests()
        credentialsValidation.formChanged(SigningCredentialsUi())
        _uiState.update {
            it.copy(
                editor = null,
                deletingProfile = null,
                loadingProfile = null,
                notice = null,
            )
        }
    }

    private fun cancelAllRequests() {
        listRequest.cancel()
        fileCheckRequest.cancel()
        loadProfileRequest.cancel()
        keyPathRequest.cancel()
    }

    private suspend fun <T> tryProfileOperation(operation: suspend () -> T): T? = try {
        operation()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        // Never log credentials or exception details from profile store.
        logger.warn { "签名配置管理操作失败 (${error.javaClass.simpleName})" }
        null
    }
}
