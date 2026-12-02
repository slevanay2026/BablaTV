package com.example.data.model

data class Channel(
    val id: String,
    val channelNumber: Int,
    val name: String,
    val category: String,
    val streamUrl: String,
    val streamUrls: List<String> = listOf(streamUrl),
    val activeServerIndex: Int = 0,
    val logoUrl: String? = null,
    val programTitle: String = "Live • HD",
    val badgeColorHex: Long = 0xFFE1262D,
    val isLive: Boolean = true,
    val contentType: String = CONTENT_TYPE_LIVE,
    val isFavorite: Boolean = false,
    val lastWatchedAt: Long = 0L,
    val watchCount: Int = 0,
    val isCustom: Boolean = false,
    val sourceUrl: String? = null
) {
    val availableServers: List<String>
        get() {
            val base = streamUrls.map { it.trim() }.filter { it.isNotEmpty() }
            val current = streamUrl.trim()
            val combined = if (current.isNotEmpty() && current !in base) {
                listOf(current) + base
            } else {
                base
            }
            return combined.distinct()
        }

    val serverCount: Int
        get() = availableServers.size

    fun withServerIndex(index: Int): Channel {
        val servers = availableServers
        if (servers.isEmpty()) return this
        val safeIdx = ((index % servers.size) + servers.size) % servers.size
        return copy(
            streamUrl = servers[safeIdx],
            streamUrls = servers,
            activeServerIndex = safeIdx
        )
    }

    fun nextServer(): Channel = withServerIndex(activeServerIndex + 1)

    companion object {
        const val CONTENT_TYPE_LIVE = "LIVE"
        const val CONTENT_TYPE_MOVIE = "MOVIE"
        const val CONTENT_TYPE_SERIES = "SERIES"
    }
}
