package com.example

import android.content.Context
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CryptoFailureReason
import com.example.data.local.CryptoResult
import com.example.data.local.KeystoreCrypto
import com.example.data.local.PasswordFileStore
import com.example.data.local.PasswordManager
import com.example.data.local.SettingsDataStore
import com.example.data.zip.ZipRepository
import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PasswordMigrationAndStoreTest {

  private lateinit var context: Context
  private lateinit var settingsStore: SettingsDataStore
  private lateinit var legacyFile: File
  private lateinit var protectedFile: File

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    settingsStore = SettingsDataStore(context)
    legacyFile = File(context.filesDir, PasswordFileStore.FILE_NAME)
    protectedFile = File(context.filesDir, PasswordManager.PROTECTED_FILE_NAME)
    legacyFile.delete()
    protectedFile.delete()
  }

  private class FakeRoundtripCrypto : KeystoreCrypto("fake_alias") {
    var shouldFailDecryptReason: CryptoFailureReason? = null

    override fun encrypt(plaintext: ByteArray): CryptoResult<String> {
      val xored = ByteArray(plaintext.size) { i -> (plaintext[i].toInt() xor 0x5A).toByte() }
      return CryptoResult.Success(Base64.encodeToString(xored, Base64.NO_WRAP))
    }

    override fun decrypt(encoded: String): CryptoResult<ByteArray> {
      shouldFailDecryptReason?.let { return CryptoResult.Failure(it) }
      val raw = Base64.decode(encoded, Base64.NO_WRAP)
      return CryptoResult.Success(ByteArray(raw.size) { i -> (raw[i].toInt() xor 0x5A).toByte() })
    }

    override fun recreateKey(): Boolean {
      shouldFailDecryptReason = null
      return true
    }
  }

  @Test
  fun legacyFile_unlocksReadOnlyAndMigratesWithoutDeletingByDefault() = runTest {
    val legacyStore = PasswordFileStore(context)
    legacyStore.savePassword("content://book/1.zip", "Mangá 1", "segredo123")
    assertTrue(legacyFile.exists())

    val fakeCrypto = FakeRoundtripCrypto()
    val manager = PasswordManager(context, settingsStore, fakeCrypto)

    // Candidate lookup still sees legacy password before migration
    val candidatesBefore = manager.getCandidatePasswords("content://book/1.zip")
    assertTrue(candidatesBefore.contains("segredo123"))

    // Migrate without deleting legacy file
    val migrated = manager.migrateLegacyToProtected(deleteLegacyAfter = false)
    assertEquals(1, migrated)
    assertTrue("Legacy file must remain when deleteLegacyAfter is false", legacyFile.exists())
    assertTrue("Protected encrypted file must be created", protectedFile.exists())
    assertFalse(
      "Protected file must not store password in plaintext",
      protectedFile.readText().contains("segredo123"),
    )

    val entries = manager.getAllEntries()
    assertEquals(1, entries.size)
    assertEquals("segredo123", entries[0].password)
  }

  @Test
  fun corruptedOrInvalidatedKeystore_reportsWarningGracefullyAndCanReset() = runTest {
    val fakeCrypto = FakeRoundtripCrypto()
    val manager = PasswordManager(context, settingsStore, fakeCrypto)
    assertTrue(manager.savePassword("content://book/2.zip", "Mangá 2", "outraSenha"))

    // Simulate invalidated Android Keystore key
    fakeCrypto.shouldFailDecryptReason = CryptoFailureReason.KEY_INVALIDATED
    val entriesDuringFailure = manager.getAllEntries()
    assertTrue(entriesDuringFailure.isEmpty())
    assertNotNull(manager.lastWarningMessage)

    // Reset recreates key and clears warning
    assertTrue(manager.resetCorruptedProtectedKeyAndStore())
    assertEquals(null, manager.lastWarningMessage)
    assertFalse(protectedFile.exists())
  }

  @Test
  fun contentSignature_changesWhenMetadataChangesAndSanitizesPublicFileName() {
    val sig1 = ZipRepository.computeContentSignature("One Piece", 10_000L, 1700000L)
    val sig2 = ZipRepository.computeContentSignature("one piece", 10_000L, 1700000L)
    val sig3 = ZipRepository.computeContentSignature("One Piece", 10_500L, 1700000L)
    val sig4 = ZipRepository.computeContentSignature("One Piece", 10_000L, 1700999L)

    assertEquals(sig1, sig2)
    assertNotEquals(sig1, sig3)
    assertNotEquals(sig1, sig4)

    assertEquals("minhas_senhas.txt", SettingsDataStore.sanitizeFileName("../minhas/senhas"))
    assertEquals("senhas.txt", SettingsDataStore.sanitizeFileName("   "))
    assertEquals("lista.txt", SettingsDataStore.sanitizeFileName("lista.txt"))
  }
}
