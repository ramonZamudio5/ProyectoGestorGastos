package zamudio.ramon.proyectogestorgastos.model.data.local

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.os.Build
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class EncryptedBiometricCredential(
    val usuarioUuid: String,
    val iv: String,
    val ciphertext: String
) {
    fun estaVinculadaA(usuarioUuid: String): Boolean =
        this.usuarioUuid.isNotBlank() && usuarioUuid.isNotBlank() && this.usuarioUuid == usuarioUuid
}

data class BiometricLoginCredential(val email: String, val password: String)

class BiometricCredentialCipher {
    fun nuevaCifraParaGuardar(): Cipher {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, obtenerOCrearClave())
        return cipher
    }

    fun nuevaCifraParaLeer(iv: String): Cipher {
        val ivBytes = Base64.decode(iv, Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            obtenerClaveExistente(),
            GCMParameterSpec(GCM_TAG_LENGTH_BITS, ivBytes)
        )
        return cipher
    }

    fun cifrarCredenciales(
        cipher: Cipher,
        usuarioUuid: String,
        email: String,
        password: String
    ): EncryptedBiometricCredential {
        require(usuarioUuid.isNotBlank())
        val plaintext = JSONObject()
            .put("email", email)
            .put("password", password)
            .toString()
            .toByteArray(StandardCharsets.UTF_8)
        return try {
            EncryptedBiometricCredential(
                usuarioUuid = usuarioUuid,
                iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP),
                ciphertext = Base64.encodeToString(cipher.doFinal(plaintext), Base64.NO_WRAP)
            )
        } finally {
            plaintext.fill(0)
        }
    }

    fun descifrarCredenciales(cipher: Cipher, ciphertext: String): BiometricLoginCredential {
        val encryptedBytes = Base64.decode(ciphertext, Base64.NO_WRAP)
        val plaintext = cipher.doFinal(encryptedBytes)
        return try {
            val payload = JSONObject(String(plaintext, StandardCharsets.UTF_8))
            BiometricLoginCredential(
                email = payload.getString("email"),
                password = payload.getString("password")
            )
        } finally {
            plaintext.fill(0)
            encryptedBytes.fill(0)
        }
    }

    fun eliminarClave() {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
    }

    private fun obtenerOCrearClave(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        val builder = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
        } else {
            builder.setUserAuthenticationValidityDurationSeconds(-1)
        }
        generator.init(builder.build())
        return generator.generateKey()
    }

    private fun obtenerClaveExistente(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        return keyStore.getKey(KEY_ALIAS, null) as? SecretKey
            ?: throw IllegalStateException("Biometric key is unavailable")
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "gastoclaro_biometric_login_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_LENGTH_BITS = 128
    }
}
