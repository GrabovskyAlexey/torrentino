package torrentino.plugin.source.lostfilm

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.ServiceLoader
import torrentino.plugin.api.PluginProvider

class LostFilmProviderTest {
    @Test
    fun `is discoverable through ServiceLoader`() {
        val providers = ServiceLoader.load(PluginProvider::class.java).toList()

        assertThat(providers).hasAtLeastOneElementOfType(LostFilmProvider::class.java)
    }
}
