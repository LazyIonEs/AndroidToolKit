package org.tool.kit.feature.setting

import org.jetbrains.compose.resources.StringResource
import org.tool.kit.domain.repository.SavedSigningProfile
import org.tool.kit.feature.signature.SignValidationState
import org.tool.kit.feature.signature.SigningCredentialsUi

data class SigningProfileItemUi(
    val profile: SavedSigningProfile,
    val fileExists: Boolean? = null,
)

data class SigningProfileEditorState(
    val original: SavedSigningProfile? = null,
    val credentials: SigningCredentialsUi = SigningCredentialsUi(),
    val preferredAlias: String? = null,
    val keyError: Boolean = false,
    val keyPending: Boolean = false,
    val aliasesChecked: Boolean = false,
    val credentialsValidation: SignValidationState = SignValidationState(),
    val saving: Boolean = false,
    val errorMessage: StringResource? = null,
) {
    val isEditing: Boolean get() = original != null
    val selectedAlias: String? get() = credentials.aliases?.getOrNull(credentials.aliasIndex)
    val storePasswordError: Boolean
        get() = credentials.path.isNotBlank() &&
            !keyError &&
            !keyPending &&
            credentials.storePassword.isNotBlank() &&
            !credentialsValidation.aliasesPending &&
            aliasesChecked &&
            credentials.aliases.isNullOrEmpty()
    val aliasPasswordError: Boolean
        get() = !credentials.aliases.isNullOrEmpty() &&
            credentials.aliasPassword.isNotBlank() &&
            credentialsValidation.aliasPasswordValid == false
    val pending: Boolean get() = keyPending || credentialsValidation.pending
    val hasError: Boolean get() = keyError || storePasswordError || aliasPasswordError
    val canSave: Boolean
        get() = !saving &&
            !pending &&
            !hasError &&
            credentials.path.isNotBlank() &&
            credentials.storePassword.isNotBlank() &&
            selectedAlias != null &&
            credentials.aliasPassword.isNotBlank() &&
            credentialsValidation.aliasPasswordValid == true

    override fun toString() = "SigningProfileEditorState(redacted)"
}

data class SigningProfileNotice(
    val id: Long,
    val message: StringResource,
)

data class SigningProfilesUiState(
    val items: List<SigningProfileItemUi> = emptyList(),
    val searchQuery: String = "",
    val loading: Boolean = true,
    val loadFailed: Boolean = false,
    val loadingProfile: SavedSigningProfile? = null,
    val deletingProfile: SavedSigningProfile? = null,
    val deleting: Boolean = false,
    val editor: SigningProfileEditorState? = null,
    val notice: SigningProfileNotice? = null,
) {
    val busy: Boolean get() = deleting || editor?.saving == true || loadingProfile != null
    val filteredItems: List<SigningProfileItemUi>
        get() {
            val query = searchQuery.trim()
            if (query.isEmpty()) return items
            return items.filter {
                it.profile.alias.contains(query, ignoreCase = true) ||
                    it.profile.path.contains(query, ignoreCase = true)
            }
        }

    fun editorWillOverwriteExisting(): Boolean {
        val currentEditor = editor ?: return false
        val alias = currentEditor.selectedAlias ?: return false
        val target = SavedSigningProfile(currentEditor.credentials.path, alias)
        return target != currentEditor.original && items.any { it.profile == target }
    }
}

sealed interface SigningProfilesIntent {
    data object Refresh : SigningProfilesIntent
    data class SearchQueryChanged(val value: String) : SigningProfilesIntent
    data object StartAdd : SigningProfilesIntent
    data class StartEdit(val profile: SavedSigningProfile) : SigningProfilesIntent
    data object CancelEditor : SigningProfilesIntent
    data class EditorKeyPathChanged(val value: String) : SigningProfilesIntent
    data class EditorStorePasswordChanged(val value: String) : SigningProfilesIntent {
        override fun toString() = "EditorStorePasswordChanged(redacted)"
    }
    data class EditorAliasChanged(val index: Int) : SigningProfilesIntent
    data class EditorAliasPasswordChanged(val value: String) : SigningProfilesIntent {
        override fun toString() = "EditorAliasPasswordChanged(redacted)"
    }
    data object SaveEditor : SigningProfilesIntent
    data class RequestDelete(val profile: SavedSigningProfile) : SigningProfilesIntent
    data object DismissDelete : SigningProfilesIntent
    data object ConfirmDelete : SigningProfilesIntent
    data class DismissNotice(val id: Long) : SigningProfilesIntent
}
