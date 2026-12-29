package torrentino.plugin.notifier.telegram

import torrentino.plugin.api.PluginDescriptor
import torrentino.plugin.api.PluginProvider
import torrentino.plugin.api.PluginType

class TelegramProvider : PluginProvider {
    override val descriptor = PluginDescriptor(
        id = "telegram",
        type = PluginType.NOTIFIER,
        version = "0.1.0",
        name = "Telegram",
    )
}
