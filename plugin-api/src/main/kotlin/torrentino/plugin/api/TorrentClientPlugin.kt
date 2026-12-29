package torrentino.plugin.api

import java.net.URI

interface TorrentClientPlugin : PluginProvider {
    fun add(request: AddTorrentRequest): AddedTorrent

    fun status(id: String): TorrentStatus
}

sealed interface TorrentPayload {
    class Metainfo(content: ByteArray) : TorrentPayload {
        private val content = content.copyOf()

        fun copyContent(): ByteArray = content.copyOf()
    }

    data class Magnet(val uri: URI) : TorrentPayload
}

data class AddTorrentRequest(
    val payload: TorrentPayload,
    val downloadDirectory: String,
)

data class AddedTorrent(val id: String, val alreadyExists: Boolean)

enum class TorrentStatus {
    QUEUED,
    DOWNLOADING,
    COMPLETE,
    FAILED,
    UNKNOWN,
}
