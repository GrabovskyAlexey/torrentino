package torrentino.plugin.notifier.telegram

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.ServiceLoader
import torrentino.plugin.api.PluginProvider

class TelegramProviderTest {
    @Test
    fun `is discoverable through ServiceLoader`() {
        val providers = ServiceLoader.load(PluginProvider::class.java).toList()

        assertThat(providers).hasAtLeastOneElementOfType(TelegramProvider::class.java)
    }
}
