package org.tool.kit.tests.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.tool.kit.data.repository.JvmSigningProfileRepository
import org.tool.kit.domain.repository.SavedSigningProfile
import org.tool.kit.domain.signing.SigningCredentials
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNull

class SigningProfileRepositoryTest {
    @get:Rule val temporary = TemporaryFolder()

    @Test fun profilesSurviveReopeningAndUpdateByPathAndAlias() = runTest {
        val file = temporary.root.resolve("profiles.json").toPath()
        val key = ByteArray(32) { it.toByte() }
        val repository = JvmSigningProfileRepository(Dispatchers.Unconfined, file) { key.copyOf() }
        val release = SigningCredentials("/密钥文件.jks", "fixture store password", "release", "fixture alias password")
        val preview = release.copy(alias = "preview", aliasPassword = "fixture preview password 😀")
        val releaseProfile = SavedSigningProfile(release.path, "release")
        val previewProfile = SavedSigningProfile(preview.path, "preview")

        assertEquals(emptyList(), repository.list())
        assertEquals(listOf(releaseProfile), repository.save(release))
        assertEquals(listOf(previewProfile, releaseProfile), repository.save(preview))
        val updated = release.copy(aliasPassword = "fixture updated password")
        assertEquals(listOf(releaseProfile, previewProfile), repository.save(updated))

        val reopened = JvmSigningProfileRepository(Dispatchers.Unconfined, file) { key.copyOf() }
        assertEquals(listOf(releaseProfile, previewProfile), reopened.list())
        assertEquals(updated, reopened.load(releaseProfile))
        assertEquals(preview, reopened.load(previewProfile))
        assertNull(reopened.load(SavedSigningProfile(release.path, "missing")))
        assertFalse(Files.readString(file).contains("fixture"))

        val inaccessible = JvmSigningProfileRepository(Dispatchers.Unconfined, file) { error("No credential store") }
        assertEquals(reopened.list(), inaccessible.list())
        assertFails { inaccessible.save(preview.copy(aliasPassword = "different password")) }
        assertFails { inaccessible.replace(previewProfile, preview.copy(aliasPassword = "different password")) }
        assertEquals(preview, reopened.load(previewProfile))
    }

    @Test fun replacePreservesOrderDeduplicatesCollisionsAndDeleteWorksWithoutVaultKey() = runTest {
        val file = temporary.root.resolve("profiles-crud.json").toPath()
        val key = ByteArray(32) { (it + 1).toByte() }
        val repository = JvmSigningProfileRepository(Dispatchers.Unconfined, file) { key.copyOf() }
        val first = SigningCredentials("/first.jks", "store-1", "first", "alias-1")
        val second = SigningCredentials("/second.jks", "store-2", "second", "alias-2")
        val third = SigningCredentials("/third.jks", "store-3", "third", "alias-3")
        val firstProfile = SavedSigningProfile("/first.jks", "first")
        val secondProfile = SavedSigningProfile("/second.jks", "second")
        val thirdProfile = SavedSigningProfile("/third.jks", "third")

        repository.save(first)
        repository.save(second)
        repository.save(third)
        // list order is [third, second, first]
        assertEquals(listOf(thirdProfile, secondProfile, firstProfile), repository.list())

        // Replace middle item with new path & alias -> preserves middle slot
        val editedSecond = SigningCredentials("/second-moved.jks", "store-2b", "renamed", "alias-2b")
        val editedSecondProfile = SavedSigningProfile("/second-moved.jks", "renamed")
        assertEquals(
            listOf(thirdProfile, editedSecondProfile, firstProfile),
            repository.replace(secondProfile, editedSecond),
        )
        assertNull(repository.load(secondProfile))
        assertEquals(editedSecond, repository.load(editedSecondProfile))

        // Replace first item colliding with third -> deduplicates third and updates credentials
        val collision = third.copy(aliasPassword = "alias-3-updated")
        assertEquals(
            listOf(editedSecondProfile, thirdProfile),
            repository.replace(firstProfile, collision),
        )
        assertNull(repository.load(firstProfile))
        assertEquals(collision, repository.load(thirdProfile))

        // Delete works even when vault key is inaccessible (e.g. removing orphaned record)
        val noKeyRepo = JvmSigningProfileRepository(Dispatchers.Unconfined, file) { error("No credential store") }
        assertEquals(listOf(thirdProfile), noKeyRepo.delete(editedSecondProfile))
        assertEquals(listOf(thirdProfile), noKeyRepo.delete(SavedSigningProfile("/nonexistent.jks", "missing")))
        assertEquals(listOf(thirdProfile), repository.list())
    }
}
