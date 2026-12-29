package torrentino.plugin.api

const val PLUGIN_API_VERSION = 1

enum class PluginType {
    SOURCE,
    CLIENT,
    NOTIFIER,
}

data class PluginDescriptor(
    val id: String,
    val type: PluginType,
    val version: String,
    val name: String,
    val apiVersion: Int = PLUGIN_API_VERSION,
)

/** Metadata entry point that can be discovered without connecting to an external service. */
interface PluginProvider {
    val descriptor: PluginDescriptor
}
