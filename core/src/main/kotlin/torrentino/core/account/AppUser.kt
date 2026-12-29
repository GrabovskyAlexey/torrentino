package torrentino.core.account

import org.springframework.data.annotation.Id
import org.springframework.data.repository.CrudRepository
import java.time.Instant

data class AppUser(
    @Id val id: Long? = null,
    val username: String,
    val passwordHash: String,
    val createdAt: Instant = Instant.now(),
)

interface AppUserRepository : CrudRepository<AppUser, Long> {
    fun findByUsername(username: String): AppUser?
}
