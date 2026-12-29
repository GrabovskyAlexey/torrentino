package torrentino.core.secret

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.PosixFilePermissions
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Encrypts secrets stored in the database (AES-256-GCM, random IV per value). */
class SecretCipher(key: ByteArray) {
    private val keySpec = SecretKeySpec(key.also { require(it.size == KEY_BYTES) { "Key must be $KEY_BYTES bytes" } }, "AES")
    private val random = SecureRandom()

    fun encrypt(plain: String): String {
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, keySpec, GCMParameterSpec(TAG_BITS, iv)) }
        return Base64.getEncoder().encodeToString(iv + cipher.doFinal(plain.toByteArray(Charsets.UTF_8)))
    }

    fun decrypt(encrypted: String): String {
        val data = Base64.getDecoder().decode(encrypted)
        require(data.size > IV_BYTES) { "Encrypted value is too short" }
        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
            init(Cipher.DECRYPT_MODE, keySpec, GCMParameterSpec(TAG_BITS, data.copyOfRange(0, IV_BYTES)))
        }
        return String(cipher.doFinal(data, IV_BYTES, data.size - IV_BYTES), Charsets.UTF_8)
    }

    companion object {
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_BYTES = 32
        private const val IV_BYTES = 12
        private const val TAG_BITS = 128

        /** Reads the key from [file], generating and storing a new one on the first run. */
        fun fromKeyFile(file: Path): SecretCipher {
            if (Files.notExists(file)) {
                Files.createDirectories(file.toAbsolutePath().parent)
                val key = ByteArray(KEY_BYTES).also(SecureRandom()::nextBytes)
                Files.writeString(file, Base64.getEncoder().encodeToString(key))
                try {
                    Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-------"))
                } catch (_: UnsupportedOperationException) {
                    // Not a POSIX file system (Windows): rely on the directory permissions.
                }
            }
            return SecretCipher(Base64.getDecoder().decode(Files.readString(file).trim()))
        }
    }
}
