package torrentino.core

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories
import torrentino.core.secret.SecretCipher
import java.nio.file.Path

@Configuration(proxyBeanMethods = false)
@EnableJdbcRepositories(basePackages = ["torrentino.core"])
class CoreConfiguration {
    @Bean
    fun secretCipher(@Value("\${torrentino.data-dir}") dataDir: String): SecretCipher =
        SecretCipher.fromKeyFile(Path.of(dataDir, "secret.key"))
}
