package com.example.data

import com.example.data.model.Channel
import kotlin.math.abs

/**
 * Verified Brazil & ESPN live sports/TV channels (cdn-sp2.satlabscloud.com.br)
 * with verified internet PNG logos.
 */
object BrazilSportsChannels {
    private val palette = longArrayOf(
        0xFFE1262D,
        0xFF1F9D55,
        0xFFF2C14E,
        0xFF2D9CDB,
        0xFF9B51E0,
        0xFFE55934
    )

    private const val LOGO_XSPORTS =
        "https://upload.wikimedia.org/wikipedia/commons/3/3f/Xsports_logo.png"
    private const val LOGO_CAZETV =
        "https://i.imgur.com/oJJ8AAI.png"
    private const val LOGO_BAND_SPORTS =
        "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/brazil/band-sports-br.png"
    private const val LOGO_NSPORTS =
        "https://upload.wikimedia.org/wikipedia/commons/5/54/Logo_NSports_Horizontal.png"
    private const val LOGO_TV_BRASIL =
        "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/brazil/tv-brasil-br.png"
    private const val LOGO_ESPN =
        "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/united-states/espn-us.png"
    private const val LOGO_ESPN_2 =
        "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/united-states/espn-2-us.png"
    private const val LOGO_ESPN_3 =
        "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/united-states/espn-3-us.png"
    private const val LOGO_ESPN_4 =
        "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/brazil/espn-4-br.png"
    private const val LOGO_ESPN_5 =
        "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/brazil/espn-5-br.png"
    private const val LOGO_ESPN_6 =
        "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/brazil/espn-extra-br.png"

    private fun ch(
        num: Int,
        name: String,
        category: String,
        url: String,
        logoUrl: String,
        extraServers: List<String> = emptyList()
    ): Channel {
        val servers = (listOf(url) + extraServers).distinct()
        val idHash = abs(url.hashCode())
        return Channel(
            id = "sat_seed_${num}_$idHash",
            channelNumber = num,
            name = name,
            category = category,
            streamUrl = servers.first(),
            streamUrls = servers,
            logoUrl = logoUrl,
            programTitle = if (category == "Spor") "Spor • Canlı HD" else "Canlı Yayın • HD",
            badgeColorHex = palette[idHash % palette.size],
            isLive = true,
            contentType = Channel.CONTENT_TYPE_LIVE
        )
    }

    val channels: List<Channel> = listOf(
        ch(
            num = 1,
            name = "XSPORTS HD",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/XSPORTS/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_XSPORTS
        ),
        ch(
            num = 2,
            name = "CAZETV HD",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/CAZE_TV/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_CAZETV
        ),
        ch(
            num = 3,
            name = "BAND SPORTS HD",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/BAND_SPORTS_HD/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_BAND_SPORTS
        ),
        ch(
            num = 4,
            name = "NSPORTS HD",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/NSPORTS/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_NSPORTS
        ),
        ch(
            num = 5,
            name = "TV BRASIL HD",
            category = "Belgesel & Genel",
            url = "https://cdn-sp2.satlabscloud.com.br/TV_BRASIL/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_TV_BRASIL
        ),
        ch(
            num = 6,
            name = "ESPN HD",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/ESPN_HD/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_ESPN
        ),
        ch(
            num = 7,
            name = "ESPN 2 HD",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/ESPN2_HD/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_ESPN_2
        ),
        ch(
            num = 8,
            name = "ESPN 3 HD",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/ESPN3_HD/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_ESPN_3
        ),
        ch(
            num = 9,
            name = "ESPN 4 HD",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/ESPN4_HD/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_ESPN_4
        ),
        ch(
            num = 10,
            name = "ESPN 5 HD",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/FOX_SPORTS_2/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_ESPN_5
        ),
        ch(
            num = 11,
            name = "ESPN",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/ESPN1/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_ESPN
        ),
        ch(
            num = 12,
            name = "ESPN 2",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/ESPN2/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_ESPN_2
        ),
        ch(
            num = 13,
            name = "ESPN 3",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/ESPN3/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_ESPN_3
        ),
        ch(
            num = 14,
            name = "ESPN 4",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/ESPN4/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_ESPN_4
        ),
        ch(
            num = 15,
            name = "ESPN 5",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/ESPN5/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_ESPN_5
        ),
        ch(
            num = 16,
            name = "ESPN 6",
            category = "Spor",
            url = "https://cdn-sp2.satlabscloud.com.br/ESPN6/index.m3u8?token=ulDZjn1kAAan1kzoXmUL1B84gijOI6v7",
            logoUrl = LOGO_ESPN_6
        )
    )
}
