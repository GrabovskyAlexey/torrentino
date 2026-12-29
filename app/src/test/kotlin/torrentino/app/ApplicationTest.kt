package torrentino.app

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.simple.JdbcClient
import torrentino.core.plugin.PluginRegistry

@SpringBootTest(
    properties = ["spring.datasource.url=jdbc:h2:mem:torrentino-test", "torrentino.data-dir=build/test-data"],
)
class ApplicationTest {
    @Autowired
    private lateinit var plugins: PluginRegistry

    @Autowired
    private lateinit var jdbc: JdbcClient

    @Test
    fun `loads the three initial plugin descriptors`() {
        assertThat(plugins.descriptors.map { it.type.name.lowercase() })
            .containsExactlyInAnyOrder("source", "client", "notifier")
    }

    @Test
    fun `liquibase creates persisted plugin selection table`() {
        val total = jdbc.sql("select count(*) from plugin_installation")
            .query(Long::class.javaObjectType)
            .single()
        assertThat(total).isZero()
    }
}
