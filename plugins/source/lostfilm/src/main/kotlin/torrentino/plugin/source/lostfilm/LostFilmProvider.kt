package torrentino.plugin.source.lostfilm

import torrentino.plugin.api.PluginDescriptor
import torrentino.plugin.api.PluginProvider
import torrentino.plugin.api.PluginType

class LostFilmProvider : PluginProvider {
    override val descriptor = PluginDescriptor(
        id = "lostfilm",
        type = PluginType.SOURCE,
        version = "0.1.0",
        name = "LostFilm",
    )
}
