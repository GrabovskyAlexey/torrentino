package torrentino.app.security

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import torrentino.core.account.AdminAccountService
import torrentino.core.account.InvalidCredentialsFormatException
import torrentino.core.account.SetupAlreadyCompletedException

data class Credentials(val username: String = "", val password: String = "")

data class AuthStatus(val setupRequired: Boolean, val username: String?)

data class ErrorMessage(val message: String)

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val accounts: AdminAccountService,
    private val authenticationManager: AuthenticationManager,
    private val contextRepository: SecurityContextRepository,
) {
    @GetMapping("/status")
    fun status(authentication: Authentication?): AuthStatus = AuthStatus(
        setupRequired = accounts.isSetupRequired(),
        username = authentication?.takeIf { it.isAuthenticated && it.name != "anonymousUser" }?.name,
    )

    @PostMapping("/setup")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    fun setup(@RequestBody credentials: Credentials) {
        accounts.createInitialAdmin(credentials.username, credentials.password)
    }

    @PostMapping("/login")
    fun login(
        @RequestBody credentials: Credentials,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): AuthStatus {
        val authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(credentials.username.trim(), credentials.password),
        )
        val context = SecurityContextHolder.createEmptyContext().apply { this.authentication = authentication }
        SecurityContextHolder.setContext(context)
        contextRepository.saveContext(context, request, response)
        return AuthStatus(setupRequired = false, username = authentication.name)
    }

    @ExceptionHandler(AuthenticationException::class)
    fun badCredentials(e: AuthenticationException): ResponseEntity<ErrorMessage> =
        ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ErrorMessage("Invalid username or password"))

    @ExceptionHandler(SetupAlreadyCompletedException::class)
    fun setupDone(e: SetupAlreadyCompletedException): ResponseEntity<ErrorMessage> =
        ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorMessage("Setup is already completed"))

    @ExceptionHandler(InvalidCredentialsFormatException::class)
    fun invalid(e: InvalidCredentialsFormatException): ResponseEntity<ErrorMessage> =
        ResponseEntity.badRequest().body(ErrorMessage(e.message ?: "Invalid request"))
}
