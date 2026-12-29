package torrentino.plugin.api

import java.net.URI

interface NotifierPlugin : PluginProvider {
    fun notify(event: NotificationEvent)
}

data class NotificationEvent(
    val type: NotificationType,
    val title: String,
    val detail: String? = null,
    val sourceUrl: URI? = null,
)

enum class NotificationType {
    TORRENT_ADDED,
    DOWNLOAD_COMPLETED,
    CHECK_FAILED,
}
