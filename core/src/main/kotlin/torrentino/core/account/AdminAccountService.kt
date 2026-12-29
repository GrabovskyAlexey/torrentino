package torrentino.core.account

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

class SetupAlreadyCompletedException : RuntimeException("The administrator account already exists")

class InvalidCredentialsFormatException(message: String) : RuntimeException(message)

/** Manages the single administrator account that is created on the first run. */
@Service
class AdminAccountService(
    private val users: AppUserRepository,
    private val passwordEncoder: PasswordEncoder,
) {
    fun isSetupRequired(): Boolean = users.count() == 0L

    @Transactional
    fun createInitialAdmin(username: String, password: String): AppUser {
        val name = username.trim()
        if (name.length !in 3..100) throw InvalidCredentialsFormatException("Username must be 3 to 100 characters")
        if (password.length < MIN_PASSWORD_LENGTH) {
            throw InvalidCredentialsFormatException("Password must be at least $MIN_PASSWORD_LENGTH characters")
        }
        if (!isSetupRequired()) throw SetupAlreadyCompletedException()
        return users.save(AppUser(username = name, passwordHash = passwordEncoder.encode(password)!!))
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 8
    }
}
