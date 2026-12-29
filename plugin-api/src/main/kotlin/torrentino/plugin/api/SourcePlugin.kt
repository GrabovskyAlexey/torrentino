package torrentino.plugin.api

import java.net.URI

interface SourcePlugin : PluginProvider {
    fun supports(url: URI): Boolean

    fun inspect(url: URI): SourceSubscription

    fun findReleases(subscription: SourceSubscription): List<SourceRelease>

    fun fetchTorrent(release: SourceRelease): TorrentPayload
}

data class SourceSubscription(
    val id: String,
    val canonicalUrl: URI,
    val title: String,
    val availableQualities: List<ReleaseQuality> = emptyList(),
)

data class ReleaseQuality(val id: String, val label: String)

data class SourceRelease(
    val id: String,
    val title: String,
    val version: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
    val qualityId: String? = null,
)
