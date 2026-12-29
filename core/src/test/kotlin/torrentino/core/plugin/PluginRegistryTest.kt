package torrentino.core.plugin

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import torrentino.plugin.api.PluginDescriptor
import torrentino.plugin.api.PluginProvider
import torrentino.plugin.api.PluginType

class PluginRegistryTest {
    private fun provider(id: String, type: PluginType, version: String = "1.0.0", apiVersion: Int = 1) =
        object : PluginProvider {
            override val descriptor = PluginDescriptor(id, type, version, id, apiVersion)
        }

    @Test
    fun `registers providers from all loaders`() {
        val registry = PluginRegistry(
            listOf(
                PluginLoader { listOf(provider("a", PluginType.SOURCE)) },
                PluginLoader { listOf(provider("b", PluginType.CLIENT)) },
            ),
        )

        assertThat(registry.descriptors.map { it.id }).containsExactly("a", "b")
        assertThat(registry.find(PluginType.CLIENT, "b")).isNotNull()
        assertThat(registry.find(PluginType.SOURCE, "b")).isNull()
    }

    @Test
    fun `first loader wins for the same type and id`() {
        val registry = PluginRegistry(
            listOf(
                PluginLoader { listOf(provider("a", PluginType.SOURCE, version = "2.0.0")) },
                PluginLoader { listOf(provider("a", PluginType.SOURCE, version = "1.0.0")) },
            ),
        )

        assertThat(registry.descriptors.map { it.version }).containsExactly("2.0.0")
    }

    @Test
    fun `skips plugins built for another API version`() {
        val registry = PluginRegistry(
            listOf(PluginLoader { listOf(provider("old", PluginType.NOTIFIER, apiVersion = 99)) }),
        )

        assertThat(registry.providers).isEmpty()
    }
}
