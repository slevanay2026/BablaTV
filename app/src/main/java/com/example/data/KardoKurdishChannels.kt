package com.example.data

import com.example.data.model.Channel
import kotlin.math.abs

/**
 * Verified live channels sourced from https://kardovip.short.gy/KurdishServer.m3u
 * with curated non-SVG internet logos.
 */
object KardoKurdishChannels {
    private val palette = longArrayOf(
        0xFFE1262D,
        0xFF1F9D55,
        0xFFF2C14E,
        0xFF2D9CDB,
        0xFF9B51E0,
        0xFFE55934
    )

    private fun ch(
        idx: Int,
        name: String,
        cat: String,
        url: String,
        logo: String
    ): Channel {
        val idHash = abs(url.hashCode())
        return Channel(
            id = "kardo_${idx}_$idHash",
            channelNumber = idx,
            name = name,
            category = cat,
            streamUrl = url,
            streamUrls = listOf(url),
            logoUrl = logo,
            programTitle = "Canlı Yayın • HD",
            badgeColorHex = palette[idHash % palette.size],
            isLive = true,
            contentType = Channel.CONTENT_TYPE_LIVE,
            sourceUrl = "https://kardovip.short.gy/KurdishServer.m3u"
        )
    }

    val channels: List<Channel> = listOf(
        // Kurdish Sat / News
        ch(1, "Media Haber", "Haber", "https://hlspackager.akamaized.net/live/DB/MEDYA_HABER/HLS/MEDYA_HABER.m3u8", "https://i.imgur.com/l1E2Pha.png"),
        ch(2, "Ronahi TV", "Kürtçe TV", "https://hlspackager.akamaized.net/live/DB/RONAHI_TV/HLS/RONAHI_TV.m3u8", "https://i.imgur.com/JSvJpD8.png"),
        ch(3, "VOA Dangi America", "Haber", "https://voa-ingest.akamaized.net/hls/live/2033781/tvmc02/playlist_1080.m3u8", "https://i.imgur.com/rtRnlqN.png"),
        ch(4, "Channel 8", "Kürtçe TV", "https://live.channel8.com/Channel8-Kurdish/index.m3u8", "https://upload.wikimedia.org/wikipedia/commons/thumb/4/40/Channel8corp.png/960px-Channel8corp.png"),
        ch(5, "Welat TV", "Kürtçe TV", "https://stream.badinan.xyz/welat/tv/chunklist_w676236754.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/wellat.jpg"),

        // Kurdish Local / Cinema / Quran / Sport
        ch(6, "Soran Entertainment", "Kürtçe TV", "http://avrstream.com:1935/live/SoranEntertainment/playlist.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowTV.png"),
        ch(7, "Barin Quran", "Kur'an & Din", "http://baskhd.ddns.net:40/live/QURANHDTV/mono.m3u8", "https://i.ibb.co/qjsV044/IMG-20230628-141804.jpg"),
        ch(8, "Barin Family", "Kürtçe TV", "http://baskhd.ddns.net:40/live/BarinfamilyHD/mono.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/family.png"),
        ch(9, "NEW Action", "Sinema & Dizi", "https://cdn.karwan.tv/bnar-action/index.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/action.png"),
        ch(10, "NEW Movies", "Sinema & Dizi", "https://cdn.karwan.tv/bnar-movies/index.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/movies.png"),
        ch(11, "NEW Family", "Kürtçe TV", "https://cdn.karwan.tv/bnar-family/index.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/family.png"),
        ch(12, "Barin Movies", "Sinema & Dizi", "https://cdn.karwan.tv/barin-movies/index.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/movies.png"),
        ch(13, "Infinity TV", "Kürtçe TV", "https://cdn.karwan.tv/infinity-tv/tracks-v1a1/mono.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowTV.png"),
        ch(14, "ALA TV", "Kürtçe TV", "http://avrstream.com:1935/live/ala-hd/playlist.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowTV.png"),
        ch(15, "Baba GurGur TV", "Kürtçe TV", "https://barham.short.gy/BabaGuGurTV.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowTV.png"),
        ch(16, "BASK HD", "Kur'an & Din", "http://baskhd2.ddns.net:1935/live/basktv/playlist.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/BK4.png"),
        ch(17, "Kurd 7", "Kürtçe TV", "http://avrstream.com:1935/live/Kurd7HD/playlist.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/kurdstan-tv.png"),
        ch(18, "Zaytoun TV", "Kürtçe TV", "https://barham.short.gy/VPTcoB.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowTV.png"),
        ch(19, "Zaytoun Sport V1 TV", "Spor", "https://kardovip.short.gy/Zaytounsport1.m3u8", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowSportHD.png"),

        // KurdishServer backup streams for Kids channels
        ch(20, "Baby Shark TV", "Çocuk", "https://newidco-babysharktv-1-us.roku.wurl.tv/playlist.m3u8", "https://i.imgur.com/SbBKr8L.png"),
        ch(21, "TRT Diyanet Cocuk", "Çocuk", "https://tv-trtdiyanetcocuk.medya.trt.com.tr/master_480.m3u8", "https://i.imgur.com/8PmXz9t.png")
    )
}
