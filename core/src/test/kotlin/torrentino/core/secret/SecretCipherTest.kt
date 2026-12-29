package torrentino.core.secret

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class SecretCipherTest {
    private val cipher = SecretCipher(ByteArray(32) { it.toByte() })

    @Test
    fun `decrypts what it encrypted`() {
        assertThat(cipher.decrypt(cipher.encrypt("p@ssw0rd — пароль"))).isEqualTo("p@ssw0rd — пароль")
    }

    @Test
    fun `uses a random IV so equal values encrypt differently`() {
        assertThat(cipher.encrypt("same")).isNotEqualTo(cipher.encrypt("same"))
    }

    @Test
    fun `rejects tampered data`() {
        val encrypted = cipher.encrypt("secret")
        val tampered = encrypted.dropLast(4) + if (encrypted.endsWith("AAAA")) "BBBB" else "AAAA"

        assertThatThrownBy { cipher.decrypt(tampered) }.isInstanceOf(Exception::class.java)
    }

    @Test
    fun `generates a key file once and reuses it`(@TempDir dir: Path) {
        val file = dir.resolve("nested/secret.key")

        val encrypted = SecretCipher.fromKeyFile(file).encrypt("value")

        assertThat(file).exists()
        assertThat(SecretCipher.fromKeyFile(file).decrypt(encrypted)).isEqualTo("value")
    }
}
