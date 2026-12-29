package torrentino.core.plugin

import org.slf4j.LoggerFactory
import torrentino.plugin.api.PLUGIN_API_VERSION
import torrentino.plugin.api.PluginDescriptor
import torrentino.plugin.api.PluginProvider
import torrentino.plugin.api.PluginType

/**
 * Holds the plugin providers found by [loaders].
 *
 * A provider is skipped when it targets another plugin API version or when a provider with the same
 * type and id was already registered, so the first loader in the list wins.
 */
class PluginRegistry(loaders: List<PluginLoader>) {
    private val log = LoggerFactory.getLogger(PluginRegistry::class.java)

    val providers: List<PluginProvider> = register(loaders)

    val descriptors: List<PluginDescriptor> get() = providers.map { it.descriptor }

    fun find(type: PluginType, id: String): PluginProvider? =
        providers.firstOrNull { it.descriptor.type == type && it.descriptor.id == id }

    inline fun <reified T : PluginProvider> all(): List<T> = providers.filterIsInstance<T>()

    private fun register(loaders: List<PluginLoader>): List<PluginProvider> {
        val registered = LinkedHashMap<Pair<PluginType, String>, PluginProvider>()
        for (provider in loaders.flatMap { it.load() }) {
            val descriptor = provider.descriptor
            if (descriptor.apiVersion != PLUGIN_API_VERSION) {
                log.warn(
                    "Skipping plugin {} {}: API version {} is not supported (expected {})",
                    descriptor.id, descriptor.version, descriptor.apiVersion, PLUGIN_API_VERSION,
                )
                continue
            }
            if (registered.putIfAbsent(descriptor.type to descriptor.id, provider) != null) {
                log.warn("Skipping duplicate plugin {} of type {}", descriptor.id, descriptor.type)
            }
        }
        return registered.values.toList()
    }
}
