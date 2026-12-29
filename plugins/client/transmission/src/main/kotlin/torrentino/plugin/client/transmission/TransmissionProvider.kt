package torrentino.plugin.client.transmission

import torrentino.plugin.api.PluginDescriptor
import torrentino.plugin.api.PluginProvider
import torrentino.plugin.api.PluginType

class TransmissionProvider : PluginProvider {
    override val descriptor = PluginDescriptor(
        id = "transmission",
        type = PluginType.CLIENT,
        version = "0.1.0",
        name = "Transmission",
    )
}
