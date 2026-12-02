package com.example.data

import com.example.data.model.Channel
import kotlin.math.abs

/**
 * Verified live channels sourced from https://alwan-live-k3x9.web.zaka.live/index.html
 * grouped under their dedicated "Alwan Live" category with active primary + backup servers.
 */
object AlwanLiveChannels {
    const val SOURCE_URL = "https://alwan-live-k3x9.web.zaka.live/index.html"
    const val CATEGORY_NAME = "Alwan Live"

    private const val ALWAN_ICON = "https://alwan-live-k3x9.web.zaka.live/apple-touch-icon.png"
    private const val PROXY_PREFIX = "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url="

    private val palette = longArrayOf(
        0xFFE1262D,
        0xFF1F9D55,
        0xFFF2C14E,
        0xFF2D9CDB,
        0xFF9B51E0,
        0xFFE55934
    )

    private fun alwan(
        num: Int,
        name: String,
        url: String,
        logo: String? = ALWAN_ICON,
        extraServers: List<String> = emptyList()
    ): Channel {
        val servers = (listOf(url) + extraServers + listOf("$PROXY_PREFIX$url")).distinct()
        val idHash = abs(url.hashCode())
        return Channel(
            id = "alwan_${num}_$idHash",
            channelNumber = num,
            name = name,
            category = CATEGORY_NAME,
            streamUrl = servers.first(),
            streamUrls = servers,
            logoUrl = logo,
            programTitle = "Alwan Live • Canlı HD",
            badgeColorHex = palette[idHash % palette.size],
            isLive = true,
            contentType = Channel.CONTENT_TYPE_LIVE,
            sourceUrl = SOURCE_URL
        )
    }

    val channels: List<Channel> = listOf(
        alwan(
            num = 1,
            name = "ALWAN SPORT 1",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_1_hd/tracks-v1a1/mono.ts.m3u8"
        ),
        alwan(
            num = 2,
            name = "ALWAN SPORT 2",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_2_hd/tracks-v1a1/mono.ts.m3u8"
        ),
        alwan(
            num = 3,
            name = "ALWAN SPORT 3",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_3_hd/tracks-v1a1/mono.ts.m3u8"
        ),
        alwan(
            num = 4,
            name = "ALWAN SPORT 4",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_4_hd/tracks-v1a1/mono.ts.m3u8"
        ),
        alwan(
            num = 5,
            name = "ALWAN SPORT 5",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_5_hd/tracks-v1a1/mono.ts.m3u8"
        ),
        alwan(
            num = 6,
            name = "ALWAN SPORT 6",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_6_hd/tracks-v1a1/mono.ts.m3u8"
        ),
        alwan(
            num = 7,
            name = "ALWAN SPORT 7",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_7_hd/tracks-v1a1/mono.ts.m3u8"
        ),
        alwan(
            num = 8,
            name = "ALWAN SPORT 8",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_8_hd/tracks-v1a1/mono.ts.m3u8"
        ),
        alwan(
            num = 9,
            name = "NRT SPORT",
            url = "https://halabja88.short.gy/nrts",
            logo = "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/nrt-sport.png",
            extraServers = listOf(
                "https://andam.uk/ytlive/nrtsport/index.m3u8"
            )
        ),
        alwan(
            num = 10,
            name = "LD SPORT",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ku/ku/unit/ld_sport/index.m3u8"
        ),
        alwan(
            num = 11,
            name = "AVA SPORT",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ku/ku/unit/Ava_Sport/index.m3u8",
            logo = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS_O5kvWkmwrVsR82EmYQa5ZAT3QW-4aH2FJ8Y1WSUM5w&s"
        ),
        alwan(
            num = 12,
            name = "NRT SPORT 2",
            url = "https://andam.uk/ytlive/nrtsport/index.m3u8",
            logo = "https://mixmedia.tv/wp-content/uploads/2022/08/nrt-sport.png",
            extraServers = listOf(
                "https://halabja88.short.gy/nrts"
            )
        ),
        alwan(
            num = 13,
            name = "ASO SPORT",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ku/ku/unit/aso_sport/index.m3u8"
        ),
        alwan(
            num = 14,
            name = "FALCON EYE 1",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ku/ku/unit/falcone_1/index.m3u8",
            logo = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSLmfz8iYHCx0q02-v1u5om2c5UjFQnhEJiju_vBCTS0g&s=10"
        ),
        alwan(
            num = 15,
            name = "FALCON EYE 2",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ku/ku/unit/falcone_2/index.m3u8",
            logo = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSLmfz8iYHCx0q02-v1u5om2c5UjFQnhEJiju_vBCTS0g&s=10"
        ),
        alwan(
            num = 16,
            name = "ALWAN SPORT 9",
            url = "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_9_hd/tracks-v1a1/mono.ts.m3u8"
        )
    )
}
