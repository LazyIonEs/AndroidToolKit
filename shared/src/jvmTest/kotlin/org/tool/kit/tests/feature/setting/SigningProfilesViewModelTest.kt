package org.tool.kit.tests.feature.setting

import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Test
import org.tool.kit.domain.keystore.GenerateKeyStoreOutcome
import org.tool.kit.domain.keystore.GenerateKeyStoreRequest
import org.tool.kit.domain.repository.KeyStoreRepository
import org.tool.kit.domain.repository.PathMetadata
import org.tool.kit.domain.repository.SavedSigningProfile
import org.tool.kit.domain.repository.SigningProfileRepository
import org.tool.kit.domain.repository.StorageCapacity
import org.tool.kit.domain.repository.StorageRepository
import org.tool.kit.domain.signing.SigningCredentials
import org.tool.kit.feature.setting.SigningProfilesIntent
import org.tool.kit.feature.setting.SigningProfilesViewModel
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.signing_profile_load_failed
import org.tool.kit.shared.generated.resources.signing_profiles_delete_failed
import org.tool.kit.shared.generated.resources.signing_profiles_deleted
import org.tool.kit.shared.generated.resources.signing_profiles_save_failed
import org.tool.kit.shared.generated.resources.signing_profiles_saved
import org.tool.kit.tests.support.TestSigningProfiles
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SigningProfilesViewModelTest {
    @Test
    fun openLoadsProfilesChecksMissingFilesAndFiltersBySearch() = runTest {
        val f = ProfilesFixture(
            scheduler = testScheduler,
            initial = listOf(
                SigningCredentials("/keys/release.jks", "store1", "release", "alias1"),
                SigningCredentials("/keys/missing.jks", "store2", "debug", "alias2"),
            ),
            existingFiles = setOf("/keys/release.jks"),
        )
        try {
            f.vm.open()
            runCurrent()
            val state = f.vm.uiState.value
            assertFalse(state.loading)
            assertFalse(state.loadFailed)
            assertEquals(2, state.items.size)
            assertEquals(true, state.items[0].fileExists)
            assertEquals(false, state.items[1].fileExists)

            f.vm.onIntent(SigningProfilesIntent.SearchQueryChanged("missing"))
            assertEquals(listOf(SavedSigningProfile("/keys/missing.jks", "debug")), f.vm.uiState.value.filteredItems.map { it.profile })

            f.vm.onIntent(SigningProfilesIntent.SearchQueryChanged("RELEASE"))
            assertEquals(listOf(SavedSigningProfile("/keys/release.jks", "release")), f.vm.uiState.value.filteredItems.map { it.profile })

            f.vm.onIntent(SigningProfilesIntent.SearchQueryChanged(""))
            assertEquals(2, f.vm.uiState.value.filteredItems.size)
        } finally {
            f.close()
        }
    }

    @Test
    fun addEditAndDeleteProfilesUpdateRepositoryAndClearSecretsOnClose() = runTest {
        val f = ProfilesFixture(
            scheduler = testScheduler,
            existingFiles = setOf("/keys/app.jks", "/keys/moved.jks"),
            aliasesByKey = mapOf(
                ("/keys/app.jks" to "store-ok") to listOf("alpha", "beta"),
                ("/keys/moved.jks" to "store-ok") to listOf("beta", "gamma"),
            ),
            validAliasPasswords = setOf(
                AliasKey("/keys/app.jks", "store-ok", "beta", "alias-beta"),
                AliasKey("/keys/moved.jks", "store-ok", "beta", "alias-beta"),
                AliasKey("/keys/moved.jks", "store-ok", "gamma", "alias-gamma"),
            ),
        )
        try {
            f.vm.open()
            runCurrent()
            assertTrue(f.vm.uiState.value.items.isEmpty())

            // Add flow with credential validation
            f.vm.onIntent(SigningProfilesIntent.StartAdd)
            assertNotNull(f.vm.uiState.value.editor)
            assertFalse(f.vm.uiState.value.editor!!.canSave)

            f.vm.onIntent(SigningProfilesIntent.EditorKeyPathChanged("/keys/app.jks"))
            f.vm.onIntent(SigningProfilesIntent.EditorStorePasswordChanged("wrong-store"))
            runCurrent()
            assertTrue(f.vm.uiState.value.editor!!.storePasswordError)
            assertFalse(f.vm.uiState.value.editor!!.canSave)

            f.vm.onIntent(SigningProfilesIntent.EditorStorePasswordChanged("store-ok"))
            runCurrent()
            assertFalse(f.vm.uiState.value.editor!!.storePasswordError)
            assertEquals(listOf("alpha", "beta"), f.vm.uiState.value.editor!!.credentials.aliases)

            f.vm.onIntent(SigningProfilesIntent.EditorAliasChanged(1))
            f.vm.onIntent(SigningProfilesIntent.EditorAliasPasswordChanged("wrong-alias"))
            runCurrent()
            assertTrue(f.vm.uiState.value.editor!!.aliasPasswordError)
            assertFalse(f.vm.uiState.value.editor!!.canSave)

            f.vm.onIntent(SigningProfilesIntent.EditorAliasPasswordChanged("alias-beta"))
            runCurrent()
            assertFalse(f.vm.uiState.value.editor!!.aliasPasswordError)
            assertTrue(f.vm.uiState.value.editor!!.canSave)

            f.vm.onIntent(SigningProfilesIntent.SaveEditor)
            runCurrent()
            assertNull(f.vm.uiState.value.editor)
            assertEquals(Res.string.signing_profiles_saved, f.vm.uiState.value.notice?.message)
            val savedProfile = SavedSigningProfile("/keys/app.jks", "beta")
            assertEquals(listOf(savedProfile), f.vm.uiState.value.items.map { it.profile })

            // Edit flow: move keystore path while keeping passwords, then switch alias and replace
            f.vm.onIntent(SigningProfilesIntent.StartEdit(savedProfile))
            runCurrent()
            val editState = assertNotNull(f.vm.uiState.value.editor)
            assertEquals(savedProfile, editState.original)
            assertEquals("beta", editState.selectedAlias)
            assertTrue(editState.canSave)

            f.vm.onIntent(SigningProfilesIntent.EditorKeyPathChanged("/keys/moved.jks"))
            runCurrent()
            val movedState = assertNotNull(f.vm.uiState.value.editor)
            assertEquals("beta", movedState.selectedAlias)
            assertTrue(movedState.canSave)

            f.vm.onIntent(SigningProfilesIntent.EditorAliasChanged(1))
            assertEquals("", f.vm.uiState.value.editor!!.credentials.aliasPassword)
            f.vm.onIntent(SigningProfilesIntent.EditorAliasPasswordChanged("alias-gamma"))
            runCurrent()
            assertTrue(f.vm.uiState.value.editor!!.canSave)

            f.vm.onIntent(SigningProfilesIntent.SaveEditor)
            runCurrent()
            assertNull(f.vm.uiState.value.editor)
            val movedProfile = SavedSigningProfile("/keys/moved.jks", "gamma")
            assertEquals(listOf(movedProfile), f.vm.uiState.value.items.map { it.profile })
            assertNull(f.profiles.load(savedProfile))
            assertEquals(
                SigningCredentials("/keys/moved.jks", "store-ok", "gamma", "alias-gamma"),
                f.profiles.load(movedProfile),
            )

            // Reopen editor and verify close() clears sensitive editor state
            f.vm.onIntent(SigningProfilesIntent.StartEdit(movedProfile))
            runCurrent()
            assertNotNull(f.vm.uiState.value.editor)
            f.vm.close()
            assertNull(f.vm.uiState.value.editor)

            // Delete flow
            f.vm.onIntent(SigningProfilesIntent.RequestDelete(movedProfile))
            assertEquals(movedProfile, f.vm.uiState.value.deletingProfile)
            f.vm.onIntent(SigningProfilesIntent.ConfirmDelete)
            runCurrent()
            assertNull(f.vm.uiState.value.deletingProfile)
            assertTrue(f.vm.uiState.value.items.isEmpty())
            assertEquals(Res.string.signing_profiles_deleted, f.vm.uiState.value.notice?.message)
        } finally {
            f.close()
        }
    }

    @Test
    fun repositoryFailuresReportSafeNoticesAndPreserveState() = runTest {
        val sample = SigningCredentials("/keys/app.jks", "store-ok", "release", "alias-ok")
        val sampleProfile = SavedSigningProfile("/keys/app.jks", "release")
        var failList = true
        var failLoad = true
        var failSave = true
        var failDelete = true
        val backing = TestSigningProfiles(listOf(sample))
        val failingRepo = object : SigningProfileRepository by backing {
            override suspend fun list(): List<SavedSigningProfile> =
                if (failList) error("read failure") else backing.list()

            override suspend fun load(profile: SavedSigningProfile): SigningCredentials? =
                if (failLoad) error("decrypt failure") else backing.load(profile)

            override suspend fun save(credentials: SigningCredentials): List<SavedSigningProfile> =
                if (failSave) error("write failure") else backing.save(credentials)

            override suspend fun replace(previous: SavedSigningProfile, credentials: SigningCredentials): List<SavedSigningProfile> =
                if (failSave) error("replace failure") else backing.replace(previous, credentials)

            override suspend fun delete(profile: SavedSigningProfile): List<SavedSigningProfile> =
                if (failDelete) error("delete failure") else backing.delete(profile)
        }
        val f = ProfilesFixture(
            scheduler = testScheduler,
            overrideProfiles = failingRepo,
            existingFiles = setOf("/keys/app.jks"),
            aliasesByKey = mapOf(("/keys/app.jks" to "store-ok") to listOf("release")),
            validAliasPasswords = setOf(AliasKey("/keys/app.jks", "store-ok", "release", "alias-ok")),
        )
        try {
            f.vm.open()
            runCurrent()
            assertTrue(f.vm.uiState.value.loadFailed)
            assertEquals(Res.string.signing_profile_load_failed, f.vm.uiState.value.notice?.message)

            failList = false
            f.vm.onIntent(SigningProfilesIntent.Refresh)
            runCurrent()
            assertFalse(f.vm.uiState.value.loadFailed)
            assertEquals(listOf(sampleProfile), f.vm.uiState.value.items.map { it.profile })

            f.vm.onIntent(SigningProfilesIntent.StartEdit(sampleProfile))
            runCurrent()
            assertNull(f.vm.uiState.value.editor)
            assertEquals(Res.string.signing_profile_load_failed, f.vm.uiState.value.notice?.message)

            f.vm.onIntent(SigningProfilesIntent.StartAdd)
            f.vm.onIntent(SigningProfilesIntent.EditorKeyPathChanged("/keys/app.jks"))
            f.vm.onIntent(SigningProfilesIntent.EditorStorePasswordChanged("store-ok"))
            runCurrent()
            f.vm.onIntent(SigningProfilesIntent.EditorAliasPasswordChanged("alias-ok"))
            runCurrent()
            f.vm.onIntent(SigningProfilesIntent.SaveEditor)
            runCurrent()
            assertEquals(Res.string.signing_profiles_save_failed, f.vm.uiState.value.editor?.errorMessage)

            f.vm.onIntent(SigningProfilesIntent.CancelEditor)
            f.vm.onIntent(SigningProfilesIntent.RequestDelete(sampleProfile))
            f.vm.onIntent(SigningProfilesIntent.ConfirmDelete)
            runCurrent()
            assertNull(f.vm.uiState.value.deletingProfile)
            assertEquals(Res.string.signing_profiles_delete_failed, f.vm.uiState.value.notice?.message)
            assertEquals(listOf(sampleProfile), f.vm.uiState.value.items.map { it.profile })
        } finally {
            f.close()
        }
    }

    private data class AliasKey(
        val path: String,
        val storePassword: String,
        val alias: String?,
        val aliasPassword: String,
    )

    private class ProfilesFixture(
        scheduler: kotlinx.coroutines.test.TestCoroutineScheduler,
        initial: List<SigningCredentials> = emptyList(),
        overrideProfiles: SigningProfileRepository? = null,
        existingFiles: Set<String> = emptySet(),
        aliasesByKey: Map<Pair<String, String>, List<String>> = emptyMap(),
        validAliasPasswords: Set<AliasKey> = emptySet(),
    ) : AutoCloseable {
        val dispatcher = StandardTestDispatcher(scheduler)
        val profiles = TestSigningProfiles(initial)
        private val storage = object : StorageRepository {
            override suspend fun readCapacity() = StorageCapacity(1_000, 400)
            override suspend fun inspectPath(path: String): PathMetadata {
                val isFile = path in existingFiles
                return PathMetadata(isFile = isFile, isDirectory = false)
            }
        }
        private val keyStores = object : KeyStoreRepository {
            override suspend fun generate(request: GenerateKeyStoreRequest): GenerateKeyStoreOutcome =
                error("unused")

            override suspend fun loadAliases(path: String, password: String): List<String>? =
                aliasesByKey[path to password]

            override suspend fun validateAliasPassword(
                path: String,
                storePassword: String,
                alias: String?,
                password: String,
            ): Boolean = AliasKey(path, storePassword, alias, password) in validAliasPasswords
        }
        val vm: SigningProfilesViewModel
        private val store = ViewModelStore()

        init {
            Dispatchers.setMain(dispatcher)
            vm = SigningProfilesViewModel(overrideProfiles ?: profiles, storage, keyStores)
            store.put("profiles", vm)
        }

        override fun close() {
            store.clear()
            Dispatchers.resetMain()
        }
    }
}
