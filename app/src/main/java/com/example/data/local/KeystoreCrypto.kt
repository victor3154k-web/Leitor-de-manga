package com.example.data.local

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

sealed interface CryptoResult<out T> {
  data class Success<T>(val value: T) : CryptoResult<T>
  data class Failure(val reason: CryptoFailureReason) : CryptoResult<Nothing>
}

enum class CryptoFailureReason {
  KEY_UNAVAILABLE,
  KEY_INVALIDATED,
  CORRUPTED_DATA,
}

/**
 * Encrypts and decrypts password store payloads at rest using an AES-256-GCM key
 * generated and maintained inside the Android Keystore (never written to disk in plaintext).
 */
open class KeystoreCrypto(private val alias: String = DEFAULT_KEY_ALIAS) {

  open fun encrypt(plaintext: ByteArray): CryptoResult<String> {
    return try {
      val secretKey = getOrCreateKey()
      val cipher = Cipher.getInstance(TRANSFORMATION)
      cipher.init(Cipher.ENCRYPT_MODE, secretKey)
      val iv = cipher.iv
      val ciphertext = cipher.doFinal(plaintext)
      val combined = ByteArray(1 + iv.size + ciphertext.size)
      combined[0] = iv.size.toByte()
      System.arraycopy(iv, 0, combined, 1, iv.size)
      System.arraycopy(ciphertext, 0, combined, 1 + iv.size, ciphertext.size)
      CryptoResult.Success(Base64.encodeToString(combined, Base64.NO_WRAP))
    } catch (_: KeyPermanentlyInvalidatedException) {
      CryptoResult.Failure(CryptoFailureReason.KEY_INVALIDATED)
    } catch (_: Exception) {
      CryptoResult.Failure(CryptoFailureReason.KEY_UNAVAILABLE)
    }
  }

  open fun decrypt(encoded: String): CryptoResult<ByteArray> {
    return try {
      val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
      val secretKey =
        (keyStore.getKey(alias, null) as? SecretKey)
          ?: return CryptoResult.Failure(CryptoFailureReason.KEY_UNAVAILABLE)

      val combined = Base64.decode(encoded.trim(), Base64.NO_WRAP)
      if (combined.size < 2) {
        return CryptoResult.Failure(CryptoFailureReason.CORRUPTED_DATA)
      }
      val ivLength = combined[0].toInt() and 0xFF
      if (ivLength !in 12..16 || combined.size <= 1 + ivLength) {
        return CryptoResult.Failure(CryptoFailureReason.CORRUPTED_DATA)
      }
      val iv = combined.copyOfRange(1, 1 + ivLength)
      val ciphertext = combined.copyOfRange(1 + ivLength, combined.size)

      val cipher = Cipher.getInstance(TRANSFORMATION)
      cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
      CryptoResult.Success(cipher.doFinal(ciphertext))
    } catch (_: KeyPermanentlyInvalidatedException) {
      CryptoResult.Failure(CryptoFailureReason.KEY_INVALIDATED)
    } catch (_: AEADBadTagException) {
      CryptoResult.Failure(CryptoFailureReason.CORRUPTED_DATA)
    } catch (_: IllegalArgumentException) {
      CryptoResult.Failure(CryptoFailureReason.CORRUPTED_DATA)
    } catch (_: Exception) {
      CryptoResult.Failure(CryptoFailureReason.KEY_UNAVAILABLE)
    }
  }

  open fun recreateKey(): Boolean {
    return runCatching {
      val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
      if (keyStore.containsAlias(alias)) {
        keyStore.deleteEntry(alias)
      }
      generateKey()
      true
    }.getOrDefault(false)
  }

  private fun getOrCreateKey(): SecretKey {
    val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    val existing = keyStore.getKey(alias, null) as? SecretKey
    if (existing != null) return existing
    return generateKey()
  }

  private fun generateKey(): SecretKey {
    val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
    val spec =
      KeyGenParameterSpec.Builder(
        alias,
        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
      )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(256)
        .build()
    generator.init(spec)
    return generator.generateKey()
  }

  companion object {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
    private const val DEFAULT_KEY_ALIAS = "leitor_manga_pwd_key_v1"
  }
}
