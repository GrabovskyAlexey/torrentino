package torrentino.app.security

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.mock.web.MockHttpSession
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest(
    properties = ["spring.datasource.url=jdbc:h2:mem:torrentino-auth-test", "torrentino.data-dir=build/test-data"],
)
@AutoConfigureMockMvc
class AuthIntegrationTest {
    @Autowired
    private lateinit var mvc: MockMvc

    @Autowired
    private lateinit var jdbc: JdbcClient

    @BeforeEach
    fun cleanUsers() {
        jdbc.sql("delete from app_user").update()
    }

    /** Mimics the frontend: the token comes from the XSRF-TOKEN cookie and goes back in X-XSRF-TOKEN. */
    private fun MockHttpServletRequestBuilder.withCsrf(): MockHttpServletRequestBuilder {
        val token = mvc.perform(get("/api/auth/status")).andReturn().response.getCookie("XSRF-TOKEN")!!.value
        return cookie(jakarta.servlet.http.Cookie("XSRF-TOKEN", token)).header("X-XSRF-TOKEN", token)
    }

    private fun json(username: String, password: String) = """{"username":"$username","password":"$password"}"""

    private fun setUp(username: String = "admin", password: String = "correct-horse") =
        mvc.perform(
            post("/api/auth/setup").withCsrf().contentType(MediaType.APPLICATION_JSON).content(json(username, password)),
        )

    @Test
    fun `status reports that setup is required on a fresh installation`() {
        mvc.perform(get("/api/auth/status"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.setupRequired").value(true))
            .andExpect(jsonPath("$.username").doesNotExist())
            .andExpect(cookie().exists("XSRF-TOKEN"))
    }

    @Test
    fun `api requires authentication`() {
        mvc.perform(get("/api/subscriptions")).andExpect(status().isUnauthorized)
    }

    @Test
    fun `mutating requests without a CSRF token are rejected`() {
        mvc.perform(
            post("/api/auth/setup").contentType(MediaType.APPLICATION_JSON).content(json("admin", "correct-horse")),
        ).andExpect(status().isForbidden)
    }

    @Test
    fun `setup creates the administrator only once`() {
        setUp().andExpect(status().isCreated)
        setUp("other", "another-password").andExpect(status().isConflict)
    }

    @Test
    fun `setup validates the password length`() {
        setUp(password = "short").andExpect(status().isBadRequest)
    }

    @Test
    fun `login opens a session that status recognises`() {
        setUp().andExpect(status().isCreated)

        val session = mvc.perform(
            post("/api/auth/login").withCsrf().contentType(MediaType.APPLICATION_JSON).content(json("admin", "correct-horse")),
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$.username").value("admin"))
            .andReturn().request.session as MockHttpSession

        mvc.perform(get("/api/auth/status").session(session))
            .andExpect(jsonPath("$.setupRequired").value(false))
            .andExpect(jsonPath("$.username").value("admin"))
    }

    @Test
    fun `login with a wrong password is rejected`() {
        setUp().andExpect(status().isCreated)

        mvc.perform(
            post("/api/auth/login").withCsrf().contentType(MediaType.APPLICATION_JSON).content(json("admin", "wrong-password")),
        ).andExpect(status().isUnauthorized)
    }
}
