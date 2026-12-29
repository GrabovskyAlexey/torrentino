package torrentino.core.plugin

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class PluginConfiguration {
    @Bean
    fun classpathPluginLoader(): PluginLoader = ClasspathPluginLoader()

    @Bean
    fun pluginRegistry(loaders: List<PluginLoader>): PluginRegistry = PluginRegistry(loaders)
}
