package com.example.data

import com.example.data.model.Channel
import kotlin.math.abs

object KrdOnlineChannels {
    private val palette = longArrayOf(
        0xFFE1262D,
        0xFF1F9D55,
        0xFFF2C14E,
        0xFF2D9CDB,
        0xFF9B51E0,
        0xFFE55934
    )

    private fun live(
        num: Int,
        name: String,
        cat: String,
        url: String,
        logo: String?,
        backup: String? = null
    ): Channel {
        val servers = listOfNotNull(url, backup).distinct()
        val idHash = abs(url.hashCode())
        return Channel(
            id = "krd_${num}_$idHash",
            channelNumber = num,
            name = name,
            category = cat,
            streamUrl = servers.first(),
            streamUrls = servers,
            logoUrl = logo,
            programTitle = if (cat.startsWith("Radio", ignoreCase = true)) {
                "Radyo • Canlı"
            } else {
                "Canlı Yayın • HD"
            },
            badgeColorHex = palette[idHash % palette.size],
            isLive = true,
            contentType = Channel.CONTENT_TYPE_LIVE
        )
    }

    private fun vod(
        num: Int,
        name: String,
        cat: String,
        url: String,
        logo: String?,
        contentType: String
    ): Channel {
        val idHash = abs(url.hashCode())
        return Channel(
            id = "krd_vod_${num}_$idHash",
            channelNumber = num,
            name = name,
            category = cat,
            streamUrl = url,
            streamUrls = listOf(url),
            logoUrl = logo,
            programTitle = if (contentType == Channel.CONTENT_TYPE_SERIES) "Dizi • VOD" else "Film • VOD",
            badgeColorHex = palette[idHash % palette.size],
            isLive = false,
            contentType = contentType
        )
    }

    private val rawChannels: List<Channel> = listOf(
        // Live TV / General
        live(1, "adventure earth ᴴᴰ", "Live TV / General", "https://autentic-adventure-earth-1-gb.lg.wurl.tv/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTYz4DM8v_mjbzBNJ0ESUaYI-_msCT8g2VPBoIhqqGmCg&s=10"),
        live(2, "arte ᴴᴰ", "Live TV / General", "https://dash4.antik.sk/live/test_arte_avc_25p/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRK30QpoJt940S1OXkI3enr2nYMVWgnymPMBC6j1Pdy4g&s=10"),
        live(3, "BBC DRAMA", "Sinema & Dizi", "https://amg00793-amg00793c40-rakuten-es-5444.playouts.now.amagi.tv/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTBWtjzFfwqNw4QbKBjlOrFvKBbU6jaT8QKPnYqwURjVA&s=10"),
        live(4, "BBC Earth ᴴᴰ", "Live TV / General", "http://88.212.15.29/live/test_bbc_eartch_hevc/playlist.m3u8", "https://i.imgur.com/nGSsUd4.png"),
        live(5, "BBC ONE", "Live TV / General", "https://r.eu.cdn-redge.media/livehls/oeu/mt/live/bbc_one/live.livx/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQT0_VMyYLy1Bq54_f88uhLfbx_DVesCk2azCwq8Z8Rtw&s=10"),
        live(6, "BBC Two", "Live TV / General", "https://r.eu.cdn-redge.media/livehls/oeu/mt/live/bbc_two/live.livx/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQR-66JppdFtICYPC_id5VN8usE1sEnM6_4tpa9kjFstA&s=10"),
        live(7, "CGTN Doc ᴴᴰ", "Live TV / General", "http://english-livetx.cgtn.com/hls/yypdjlctzb_hd.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTXYH0HTk1xdTxMaxD_OzTASFw8cvJ03iVWnsfc8nZdjg&s=10"),
        live(8, "CGTN ᴴᴰ", "Haber", "http://amg00405-rakutentv-cgtn-rakuten-i9tar.amagi.tv/master1080p.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTXYH0HTk1xdTxMaxD_OzTASFw8cvJ03iVWnsfc8nZdjg&s=10"),
        live(9, "Docu Bby ᴴᴰ", "Live TV / General", "https://cc-mgr91yrk4pehy.akamaized.net/v1/master/3722c60a815c199d9c0ef36c5b73da68a62b09d1/cc-mgr91yrk4pehy/playlist.m3u8", "https://i.imgur.com/OGyeLLR.png"),
        live(10, "Docu Box ᴴᴰ", "Live TV / General", "https://dash3.antik.sk/live/test_docubox_medium_atk/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTZUtL_UQwtrmyyxLRwtLcHjgzYjyY-iICmcaZu96ZxOg&s=10"),
        live(11, "tv5 monde ᴴᴰ", "Live TV / General", "http://ott.tv5monde.com/Content/HLS/Live/channel(info)/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR_a0JhX_PzrpqMr9nKtIMfH6JQpGczJbs-TpZebAUS0w&s=10"),
        live(12, "Wild Earth ᴴᴰ", "Live TV / General", "https://wildearth-plex.amagi.tv/masterR1080p.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTQrmnHMJNdkfNMfqMb4S9eD9Y0aD6aqzW70TXqJbAJsg&s=10"),
        live(13, "Wild ᴴᴰ", "Live TV / General", "http://dfhsahpa45kk2.cloudfront.net/scheduler/scheduleMaster/476/variant/22100058.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQmjByaFeAMxboDRA7QOltGQ62OAaH9I6HMixygKb5aNw&s=10"),

        // Live TV / Arabic
        live(14, "ajyal ᴴᴰ", "Live TV / Arabic", "http://htvajyal.mada.ps:8888/ajyal/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTFzmUUHpwzFxQQERh67USSVcR8ym2ziacTnA7ZO4ekKQ&s=10"),
        live(15, "Al Saudiya", "Live TV / Arabic", "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-saudi-tv/2ad66056b51fd8c1b624854623112e43/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRtf4PC2VXd4iYs0He20clKQohXfn7NNGQBZjkeyS_wRQ&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=https://shd-gcp-live.edgenextcdn.net/live/bitmovin-saudi-tv/2ad66056b51fd8c1b624854623112e43/index.m3u8"),
        live(17, "alghad ᴴᴰ", "Live TV / Arabic", "https://eazyvwqssi.erbvr.com/alghadtv/alghadtv.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQNXlcRnsX8qNu6w-Z4Oqff1s03Z0F2WHde2TkmdSd9QQ&s=10"),
        live(18, "alRayan ᴴᴰ", "Live TV / Arabic", "https://alrayyancdn.vidgyor.com/pub-noalrayy3pwz0l/liveabr/playlist_dvr.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRTi6jJ2u3ZOALKktzGlDcYv0uYnYXBW5TxJV6c9u73fQ&s=10"),
        live(19, "alsharq discovery ᴴᴰ", "Belgesel & Genel", "https://svs.itworkscdn.net/asharqdiscoverylive/asharqd.smil/asharqdiscoverypublish/asharqd_source/chunks_dvr.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS2NSHTTNPU_XUt_iCNhWiNatZe1czircDSxjepEXqPuQ&s=10"),
        live(20, "alsharq documentary ᴴᴰ", "Belgesel & Genel", "https://svs.itworkscdn.net/asharqdocumentarylive/asharqdocumentary.smil/asharqdocumentarypublish/asharqdocumentary_source/chunks_dvr.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTenZ0DbB5_XSZkPkTDw9LEzdQDQuswHYNbDe-d0JPXAw&s=10"),
        live(21, "Dijlah ᴴᴰ", "Live TV / Arabic", "https://ghaasiflu.online/Dijlah/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRpb8gZZhjqvNCpxP8em0ttThU-kCTWlwkfYeYT1TzqGw&s=10"),
        live(22, "jordan TV ᴴᴰ", "Live TV / Arabic", "https://jrtv-live.ercdn.net/jordanhd/jordanhd.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR51zwgho4Dsdny8Xp9yRvcZMIZ_-7xnR__clsHoV8EBw&s=10"),
        live(23, "Kuwait TV ᴴᴰ", "Live TV / Arabic", "http://kwtktv1ta.cdn.mangomolo.com/ktv1/smil:ktv1.stream.smil/chunklist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSwdj5Q-VCddD5EHUrF1LH_A8hpCwtowWUZ1bhI-hts7g&s=10"),
        live(24, "MBC Bollywood", "Live TV / Arabic", "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-bollywood/546eb40d7dcf9a209255dd2496903764/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRm0IZvBXiBb7ue6-2WBirwFlLMpKOj4zVbR8d0uj87lA&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-bollywood/546eb40d7dcf9a209255dd2496903764/index.m3u8"),
        live(25, "MBC Drama", "Live TV / Arabic", "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-drama/2c28a458e2f3253e678b07ac7d13fe71/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR0BRCPsdUda74SgrAE0dfhFC6D6L_1sIEQkWDJRFBqnA&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-drama/2c28a458e2f3253e678b07ac7d13fe71/index.m3u8"),
        live(26, "MBC Iraq", "Live TV / Arabic", "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-iraq/e38c44b1b43474e1c39cb5b90203691e/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQuHtsFojuoqR0l0_AGxowsvvCIw2KnFzkXR5rMPpckAg&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-iraq/e38c44b1b43474e1c39cb5b90203691e/index.m3u8"),
        live(27, "MBC Persia", "Live TV / Arabic", "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-persia/818ee8e4b592dc497608f066d825bfb4/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRZLGjeRbeuaA1BG_OLgL04psekfG07YvF_NiwSAJ4FpQ&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-persia/818ee8e4b592dc497608f066d825bfb4/index.m3u8"),
        live(28, "MBC1", "Live TV / Arabic", "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-1/15cf99af5de54063fdabfefe66adc075/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQDBa1TsbJqpjNbcgNMmDMXtOHCC-kJSN0sPhiZDj7dgA&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-1/15cf99af5de54063fdabfefe66adc075/index.m3u8"),
        live(29, "MBC4", "Live TV / Arabic", "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-4/24f134f1cd63db9346439e96b86ca6ed/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQJp8qYhOvhlTvEinI0Ckyj9zh7ke15LG6oDIknLDkO_w&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-4/24f134f1cd63db9346439e96b86ca6ed/index.m3u8"),
        live(30, "MBC5", "Live TV / Arabic", "https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-5/ee6b000cee0629411b666ab26cb13e9b/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRKZL0KPHkk4ubO-VLeCPRWcjuhnHAj1GdmXovNlx8-2w&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-5/ee6b000cee0629411b666ab26cb13e9b/index.m3u8"),
        live(31, "MiX ᴴᴰ", "Live TV / Arabic", "https://ml-pull-hwc.myco.io/MixTV/hls/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTtBl99Bx-jiGAqUajwbgzXIucOqeE0tkTJPJtK4llldA&s=10"),
        live(32, "Syria TV ᴴᴰ", "Live TV / Arabic", "http://svs.itworkscdn.net/syriatvlive/syriatv.smil/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTrUWDkJEAoxuU5vc4jaQd8EYSEaGWur4LcacZGYeZpAw&s=10"),
        live(33, "TRT Arabic HD", "Live TV / Arabic", "https://tv-trtarabi.medya.trt.com.tr/master_1440.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRm1DVW44efdqZfFYm8Ztvu4Md3KGTIJFKzpt9eQ_zJZA&s"),

        // Live TV / Persian
        live(34, "4U TV ᴴᴰ", "Live TV / Persian", "https://hls.4utv.live/hls/stream.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRGd58Z86pyCD_jZaRFwPQvYxhKMSqMx8Ys_UGQwYUTvg&s"),
        live(35, "Avang ᴴᴰ", "Live TV / Persian", "https://hls.avang.live/hls/stream.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSgJzCqixqRPcDtCtWpoAzjRUSt04xkBIHphbye3aiIPw&s=10"),
        live(36, "Grand Cinema ᴴᴰ", "Sinema & Dizi", "https://gcinemahls.wns.live/hls/stream.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcStr8lea-YIXJD-oi6WGG563wS3H0sdmVlpa4k6bolBvA&s=10"),
        live(37, "IRIB 4K", "Live TV / Persian", "https://live-aburayhan1109.telewebion.ir/ek/faratar/live/2160p/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRjFRNKUyHuDPJ7UdeqSNXF0HuN2OMPNN2YsPRfkKDONg&s=10"),
        live(38, "irib TV1 ᴴᴰ", "Live TV / Persian", "https://live-aburayhan1111.telewebion.ir/ek/tv1/live/1080p/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSEDYPyiw8k-LIR1I3K10FfJU0He8HLs4X8Ns1VN1vjuw&s=10"),
        live(39, "irib TV2 ᴴᴰ", "Live TV / Persian", "https://live-aburayhan1111.telewebion.ir/ek/tv2/live/1080p/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQrTNBLgxvZW6hb6gzQVsFxGGk9-PtTnDVx0Xp-jni8FQ&s=10"),
        live(40, "irib TV3 ᴴᴰ", "Live TV / Persian", "https://live-aburayhan1102.telewebion.ir/ek/tv3/live/1080p/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTCm9MWvnW2vVTfXgf1D2CI8vrALshWGY7qRlezGkK2PA&s=10"),
        live(41, "Nasim ᴴᴰ", "Live TV / Persian", "https://live-aburayhan1112.telewebion.ir/ek/nasim/live/1080p/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQOg3CbOAi1IlWbduIZe0N2zTQWShy2h3iOzaffg06iVg&s=10"),
        live(42, "Radio Javan ᴴᴰ", "Live TV / Persian", "https://rjtvhls.wns.live/hls/stream.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT-QlmIOh1qny2TTTTxwQ6n4XEi5jbhrWdmA0pPQZSzAw&s=10"),

        // Live TV / Kids
        live(43, "Afarin Baxcha ᴴᴰ", "Live TV / Kids", "http://afarintv2.flashmediacast.com:1935/afarinTV/livestream/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTCTgZRZosxJIYACO8_kTsN9tIn4jiJH0fqUNfDmumVDw&s=10", "http://afarintv.flashmediacast.com:1935/afarinTV/livestream/playlist.m3u8"),
        live(44, "Afarin Kids ᴴᴰ", "Live TV / Kids", "http://afarintv.flashmediacast.com:1935/afarinTV/livestream/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTCTgZRZosxJIYACO8_kTsN9tIn4jiJH0fqUNfDmumVDw&s=10"),
        live(45, "duck Kids", "Live TV / Kids", "https://dash3.antik.sk/live/duck_tv/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTFhXjPZIqNb8bYZHxaphseNgw7u2TYjkGF2BVI0_gXLQ&s=10"),
        live(46, "Kidco kids ᴴᴰ", "Live TV / Kids", "http://avrstream.com:1935/live/kidcohd/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTnl0kTpRXq-bNthc_HKrIuZuEyCngHjL4XWd9zaovSSQ&s=10"),
        live(47, "Minika Kids ᴴᴰ", "Live TV / Kids", "http://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/minikago/minikago_720p.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQTCUvwTX0Rx4-LB_ybGAMPnqPiulNfLfjGESeXA5caMQ&s=10"),
        live(48, "Minikago cocuk ᴴᴰ", "Live TV / Kids", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/minikago_cocuk/minikago_cocuk_720p.m3u8", "https://images.seeklogo.com/logo-png/52/2/minika-cocuk-logo-png_seeklogo-520742.png"),
        live(49, "Zarok Sorani ᴴᴰ", "Live TV / Kids", "https://zindisorani.zaroktv.com.tr/hls/0/stream.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSgyF8ZuYKI_FG1RZrIlnGh851BEv3hlzqCxbrB6jTx8g&s=10"),
        live(50, "ZooMoo ᴴᴰ", "Live TV / Kids", "http://zoomoo-samsungau.amagi.tv/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQZQlb5CAmd0vv2MiplCjcp8-PLUtb53NOVnPzSogBG9Q&s=10"),

        // Live TV / Kurdish
        live(51, "4KURD ᴴᴰ", "Live TV / Kurdish", "http://4kuhls.persiana.live/hls/stream.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRKonU489QV7-5q2vQENrJnaZLN1m-74UKsSSPbLzou-oP29QxvSoZofIy5&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://4kuhls.persiana.live/hls/stream.m3u8"),
        live(52, "Derin ᴴᴰ", "Live TV / Kurdish", "http://baskhd.ddns.net:40/live/Derin/index.m3u8", "https://mixmedia.tv/wp-content/uploads/2022/08/derin.png", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://baskhd.ddns.net:40/live/Derin/index.m3u8"),
        live(53, "Gali Kurdistan ᴴᴰ", "Live TV / Kurdish", "http://live.host247.net/gk/gksat/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS8JClNUJHVPpZO3Yy1tyrMopoy-A9tRtH5XWvCvNUKPA&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://live.host247.net/gk/gksat/playlist.m3u8"),
        live(54, "GK PLUS ᴴᴰ", "Live TV / Kurdish", "https://live.host247.net/gk/gkplus/playlist.m3u8", "https://play-lh.googleusercontent.com/NxMXgHL_wcmBgBSSanBQPoAhUft0dz7UP3EAth9Y3rtvUR3A1tpycBa5PEYZ0-qh0o7cM7dH4IGWtr8C-NsuHQ"),
        live(55, "IRIB Kurdistan HD", "Live TV / Kurdish", "https://live-aburayhan1108.telewebion.ir/ek/kordestan/live/1080p/index.m3u8", "https://www.parsatv.com/index_files/channels/kordestan.png"),
        live(56, "Kahk ᴴᴰ", "Live TV / Kurdish", "http://bblserver.ddns.net:1935/stream/khakhd/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSgi-UNPS9aLTWAGJmnLOmReldyM-PsAk8N16cGEFdl9w&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://bblserver.ddns.net:1935/stream/khakhd/playlist.m3u8"),
        live(57, "Kirkuk ᴴᴰ", "Live TV / Kurdish", "https://live.kirkuklive.live/hls/stream/index.m3u8", "https://mixmedia.tv/wp-content/uploads/2022/08/kirkuk-1.png"),
        live(58, "Komala TV", "Live TV / Kurdish", "http://komhls.wns.live/hls/stream.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQbYX1yteAEXAmPZVrlEIkAk3ATj0lXq6ZppCX-aOPNog&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://komhls.wns.live/hls/stream.m3u8"),
        live(59, "Kurd Channel ᴴᴰ", "Live TV / Kurdish", "http://kurdchhls.wns.live/hls/stream.m3u8", "https://yt3.googleusercontent.com/RihQd8lOLF5H8i-PhAK1tfij3RUEdANdFYIEWl5iM_W3qGMpVs1WDfs3f_G_yW-XPHie9YFj5g=s900-c-k-c0x00ffffff-no-rj", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://kurdchhls.wns.live/hls/stream.m3u8"),
        live(60, "Kurdsat ᴴᴰ", "Live TV / Kurdish", "https://hlspackager.akamaized.net/live/DB/KURDSAT_HD/HLS/KURDSAT_HD.m3u8", "https://mixmedia.tv/wp-content/uploads/2022/08/kurdsat.png"),
        live(61, "Nucha ᴴᴰ", "Live TV / Kurdish", "https://hlspackager.akamaized.net/live/DB/NU_TV/HLS/NU_TV.m3u8", "https://i.postimg.cc/66m13Rjc/20260624-131338.png"),
        live(62, "Payam ᴴᴰ", "Live TV / Kurdish", "https://hlspackager.akamaized.net/live/DB/PAYAM_TV/HLS/PAYAM_TV.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTwZm-5kendAuG93FwikYl_qJEvK4LNYbwh3CwY8Z4Agg&s=10"),
        live(63, "Qalat tv HD", "Live TV / Kurdish", "http://213.32.255.86:1935/live/Qellat_tv/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSIqmYvUwaXN-CxHmdPlh9Ge-ZTSRJmuHhIGQ&s", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://213.32.255.86:1935/live/Qellat_tv/playlist.m3u8"),
        live(64, "Ranya City", "Live TV / Kurdish", "http://avr.host247.net/Ranya/RanyaCity/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSnOiTWQqYX9iYrpPYYbmO0ah90Bi9-yaTb-_8RSsOg4g&s"),
        live(65, "RANYA TV", "Live TV / Kurdish", "https://ranyatv.avrstream.com/RanyaTV/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSsDawKjLvnrMaJdO9sf1vft8tQhph7LtW4yFFvRih9qw&s"),
        live(66, "SHAR TV", "Live TV / Kurdish", "http://avrstream.com:1935/live/SHARTV/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSSMv3bYV9fkXycf2YexAKivrnFUvkbqJ7vus8CpJNO3S56tLVJDkcM5OE&s=10"),
        live(67, "SHNA TV", "Live TV / Kurdish", "http://shnatv.ddns.net:1935/live/shnatv/playlist.m3u8", "https://i.postimg.cc/JzX5dYvf/20260712-200922.png"),
        live(68, "SPEDA ᴴᴰ", "Live TV / Kurdish", "http://31.43.191.125:8080/live/restream/restream/25208.m3u8", "https://upload.wikimedia.org/wikipedia/commons/6/61/Speda_TV_Logo.jpg?utm_source=ar.wikipedia.org&utm_campaign=index&utm_content=original", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://31.43.191.125:8080/live/restream/restream/25208.m3u8"),
        live(69, "SUPER TV", "Live TV / Kurdish", "https://super.krd/live/tv.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSUEqQtyob67Po8MiAIZ8cVnhrb2T6sX6A0zZX6TdqOpyLqRxdXcGXK2Gj5&s=10"),
        live(70, "TRT KURDi ᴴᴰ", "Live TV / Kurdish", "http://tv-trtkurdi.medya.trt.com.tr/master_720.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSn7xBKhegsegKhfxvx1jnn3Ysn68fcejVHYSle4ABvwsRxKsYvIchKl3Q&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://tv-trtkurdi.medya.trt.com.tr/master_720.m3u8"),
        live(71, "Waar Media ᴴᴰ", "Live TV / Kurdish", "http://live.kwikmotion.com/waarmedialive/waarmedia.smil/waarmediapublish/waarmedia_source/chunks.m3u8", "https://play-lh.googleusercontent.com/aKPl-HuizsCh1U3WS0pa86AkA4MTjF0I2EPpfsRFQH_CtO6e723ngYvq_a8zZMspVj-aeY10EaoGgG5QXipJ", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://live.kwikmotion.com/waarmedialive/waarmedia.smil/waarmediapublish/waarmedia_source/chunks.m3u8"),
        live(72, "Walla ᴴᴰ", "Live TV / Kurdish", "https://cdn.karwan.tv/wallatv/index.m3u8", "https://yt3.googleusercontent.com/ytc/AIdro_lMJv8BC0vorTISeyjka7VAUmjbdXX7mLb-1Ybr32P0rA=s900-c-k-c0x00ffffff-no-rj", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=https://cdn.karwan.tv/wallatv/index.m3u8"),
        live(73, "Welat ᴴᴰ", "Live TV / Kurdish", "http://stream.welattv.net:1935/welat/tv/playlist.m3u8", "https://yt3.googleusercontent.com/_laY0R4yVfeK2cuyVzQiqLdKWPOrTzWiiazSqwn1JD-uM1dFA7J-SmS7PUufdmwLz5OVoR55DA=s900-c-k-c0x00ffffff-no-rj"),
        live(74, "Zagros 24 ᴴᴰ", "Live TV / Kurdish", "https://hlspackager.akamaized.net/live/DB/ZAGROS_24/HLS/ZAGROS_24.m3u8", "https://zagros24.net/wp-content/uploads/2026/02/222-scaled.png"),

        // Live TV / News
        live(75, "A HABER ᴴᴰ", "Live TV / News", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/ahaber/ahaber_1080p.m3u8", "https://iahbr.tmgrup.com.tr/tmdcore/v1/images/logo.png"),
        live(76, "AL Arabia hadath ᴴᴰ", "Live TV / News", "https://live.alarabiya.net/alarabiapublish/alhadath.smil/alarabiapublish/alhadath_1080p/chunks.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRh2ZOole-C2jOtc8AJ1o4G8ZyF8q1DdZRyVXkfqRxoSA&s=10"),
        live(77, "Al Arabiya ᴴᴰ", "Live TV / News", "https://live.alarabiya.net/alarabiapublish/alarabiya.smil/alarabiapublish/alarabiya_720p/chunks.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTGX_M6Q9e_H2zYRgFAWMm8AM9kZzfiqZxk-J6nl_Pwng&s=10"),
        live(78, "Al Jazeera English ᴴᴰ", "Live TV / News", "https://live-hls-apps-aje-fa.getaj.net/AJE/01.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ7Pst3QfRsXzjmI0L4CFGDmwWb4fJOsxJTuuteE6-InA&s=10"),
        live(79, "Al sharqiya News ᴴᴰ", "Live TV / News", "http://ns8.indexforce.com:1935/alsharqiyalive/mystream/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS4eD_ajA07xWjs0G8RLtJbilshBLQUpxoHv1VBmkLpLA&s"),
        live(80, "AlJazeera Mubasher ᴴᴰ", "Live TV / News", "https://live-hls-web-ajm.getaj.net/AJM/01.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR0UL3eoWl2JGKgjkCoOrKlCMQ86gJXI-ry2OkK6qke0Q&s=10"),
        live(81, "aljazeera ᴴᴰ", "Live TV / News", "https://live-hls-web-aja.getaj.net/AJA/01.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR0UL3eoWl2JGKgjkCoOrKlCMQ86gJXI-ry2OkK6qke0Q&s=10"),
        live(82, "BBC ARABIC", "Live TV / News", "https://vs-cmaf-pushb-ww-live.akamaized.net/x=4/i=urn:bbc:pips:service:bbc_arabic_tv/pc_hd_abr_v2.mpd", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS-n5IRXcmUezThT8w5aY33LNOOswwSW-ntbYxSYRNTTg&s=10"),
        live(83, "BBC NEWS", "Live TV / News", "https://vs-hls-push-ww-live.akamaized.net/x=4/i=urn:bbc:pips:service:bbc_news_channel_hd/t=3840/v=pv14/b=5070016/main.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRVWncEaewJ3E_qUdwsCjJYePp5cKkimAecVoUR0e8rUg&s=10", "https://dash2.antik.sk/live/test_bbc_world/playlist.m3u8"),
        live(84, "Channel 8 ᴴᴰ", "Live TV / News", "https://live.channel8.com/Channel8-Kurdish/index.m3u8", "https://mixmedia.tv/wp-content/uploads/2024/01/cannel-8.png"),
        live(85, "CNN", "Live TV / News", "https://d3bp6dwmpbdajl.cloudfront.net/v1/master/3722c60a815c199d9c0ef36c5b73da68a62b09d1/cc-ury0meh5m4nzm/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQns78KpGQHUKVK9I89XtxiRS2jJP7Qy-9SCJ7K9Gt2lw&s=10"),
        live(86, "DW arabic ᴴᴰ", "Live TV / News", "https://dwamdstream103.akamaized.net/hls/live/2015526/dwstream103/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSfgaauYhz6Dy7S2uKSMabrOZDgWjXfZBaMypdA4vFFxQ&s=10"),
        live(87, "DW News ᴴᴰ", "Live TV / News", "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQBa04idwC0Cof2TcmgTFXv6oDWehcMQy2BcAlk7KRpbg&s=10"),
        live(88, "france 24 Arabic ᴴᴰ", "Live TV / News", "https://live.france24.com/hls/live/2037222-b/F24_AR_HI_HLS/master_5000.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQle79OtRystArl1k7DfnzCGuCdlTtjUF9vzfWr-TA_2Q&s=10"),
        live(89, "iran International ᴴᴰ", "Live TV / News", "http://dev-live.livetvstream.co.uk/LS-63503-4/chunklist_b1196000.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTKhjDvfCWnxttu0j00XvxjhQFaHrUJTo4Ce1sA-uYUQQ&s"),
        live(90, "Kurdistan 24 ᴴᴰ", "Live TV / News", "https://hlspackager.akamaized.net/live/DB/K24/HLS/K24.m3u8", "https://mixmedia.tv/wp-content/uploads/2022/08/k-24.png"),
        live(91, "Kurdsat News ᴴᴰ", "Live TV / News", "https://hlspackager.akamaized.net/live/DB/KURDSAT_NEWS/HLS/KURDSAT_NEWS-avc1_400000=10000.m3u8", "https://mixmedia.tv/wp-content/uploads/2022/08/kurdsat-news.png"),
        live(92, "RT ARABIC ᴴᴰ", "Live TV / News", "https://rt-arb.rttv.com/dvr/rtarab/playlist_4500Kb.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR0QB6T4oyDTsRAyY9xXXePBkjoss5wFeolXmc0dmD20Q&s"),
        live(93, "Rudaw ᴴᴰ", "Live TV / News", "https://live.rudaw.net/hls/rudaw-tv/master.m3u8", "https://mixmedia.tv/wp-content/uploads/2022/08/rwdaw.png"),
        live(94, "SKY NEWS ᴴᴰ", "Live TV / News", "https://live-stream.skynewsarabia.com/c-horizontal-channel/horizontal-stream/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSPs4zpgok1_ulgfh2_82Dy4M6zIonA_Jk0jg0FxK6KRg&s=10"),
        live(95, "Voa Persian ᴴᴰ", "Live TV / News", "http://voa-ingest.akamaized.net/hls/live/2033876/tvmc07/playlist_1080.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTvhoO1s7wat0WDTop6n11Zyk7LaDQUj-yoSrFr5maoZA&s=10"),

        // Live TV / Quran
        live(96, "Amozhgary ᴴᴰ", "Live TV / Quran", "https://app-live.org/live/3268334b/index.m3u8", "https://lh3.googleusercontent.com/YNFQ7A_GqqfwzneRZXX3zmOGxcTFyH-AOdCzEfmnlN4kZlv97pjIVhopBc54fgiSTQ"),
        live(97, "Bask ᴴᴰ", "Live TV / Quran", "http://baskhd.ddns.net:40/live/baskhd/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTcBqtYt4wJl1F4gnM9brj4wx3D0yJN_iHNAgRzQvFzmg&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://baskhd.ddns.net:40/live/baskhd/playlist.m3u8"),
        live(98, "imk Quran ᴴᴰ", "Live TV / Quran", "http://avrstream.com:1935/live/IMKQURANHD/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS62Kwu3KjtfRzDaR1IhMcoreVC0jUgDEgmep7E10NNSQ&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://avrstream.com:1935/live/IMKQURANHD/playlist.m3u8"),
        live(99, "iqra ᴴᴰ", "Live TV / Quran", "https://playlist.fasttvcdn.com/pl/dlkqw1ftuvuuzkcb4pxdcg/Iqraafasttv3/playlist/0.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRRReGIx1FwHR4sqGgxSNPp76v_sC_bhsIPptAUL3xT7w&s"),
        live(100, "Mihrab ᴴᴰ", "Live TV / Quran", "http://baskhd.ddns.net:40/live/MihrabTV/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ_bpsue_qjtXL-naiVFPTmOkdMwClNaJGCM3a_J30S3g&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://baskhd.ddns.net:40/live/MihrabTV/playlist.m3u8"),
        live(101, "Quran Al Karem ᴴᴰ", "Live TV / Quran", "https://cdn-globecast.akamaized.net/live/eds/saudi_quran/hls_roku/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRJP12RJbR1yuwLrytjQy_YlQnV-hEpjbNINjvYClyfFw&s=10"),
        live(102, "SADA ᴴᴰ", "Live TV / Quran", "http://sada-hd.ddns.net:40/live/sadatv/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSDMZHZvnHXy4wCVt5Og6cFSpTQhgAhlWywX4sHel2Fig&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://sada-hd.ddns.net:40/live/sadatv/index.m3u8"),
        live(103, "Saudi For Sunnah ᴴᴰ", "Live TV / Quran", "https://cdn-globecast.akamaized.net/live/eds/saudi_sunnah/hls_roku/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQekbxWPN9RzGXaUAo3CgSYwvor3-qjrbOgxVTwK51fGg&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=https://cdn-globecast.akamaized.net/live/eds/saudi_sunnah/hls_roku/index.m3u8"),

        // Live TV / Sport
        live(104, "AVA SPORT ᴴᴰ", "Live TV / Sport", "http://fgadsfadsfadsfdsf.servequake.com/live/ku/ku/unit/Ava_Sport/tracks-a1v1/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS_O5kvWkmwrVsR82EmYQa5ZAT3QW-4aH2FJ8Y1WSUM5w&s", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://fgadsfadsfadsfdsf.servequake.com/live/ku/ku/unit/Ava_Sport/tracks-a1v1/index.m3u8"),
        live(105, "beIN SPORT 1", "Live TV / Sport", "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_1_hd/tracks-v1a1/index.m3u8", "https://images.seeklogo.com/logo-png/24/1/bein-sport-1-logo-png_seeklogo-249530.png", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=https://ayassport.776740.ir.cdn.ir/hls2/bein1.m3u8"),
        live(106, "beIN SPORT 1 (Yedek)", "Live TV / Sport", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_1_hd/tracks-v1a1/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR1pbk5GLUfcwTqOEW96A14qslqF4WXhOZREKWsV8TIJQ&s=10"),
        live(107, "beIN SPORT 2", "Live TV / Sport", "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_2_hd/tracks-v1a1/index.m3u8", "https://images.seeklogo.com/logo-png/24/1/bein-sport-1-logo-png_seeklogo-249530.png", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_2_hd/tracks-v1a1/index.m3u8"),
        live(108, "beIN SPORT 3", "Live TV / Sport", "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_3_hd/tracks-v1a1/index.m3u8", "https://images.seeklogo.com/logo-png/24/1/bein-sport-1-logo-png_seeklogo-249530.png", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_3_hd/tracks-v1a1/index.m3u8"),
        live(109, "beIN SPORT 4", "Live TV / Sport", "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_4_hd/tracks-v1a1/index.m3u8", "https://images.seeklogo.com/logo-png/24/1/bein-sport-1-logo-png_seeklogo-249530.png", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_4_hd/tracks-v1a1/index.m3u8"),
        live(110, "beIN SPORT 5", "Live TV / Sport", "http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_5_hd/tracks-v1a1/index.m3u8", "https://images.seeklogo.com/logo-png/24/1/bein-sport-1-logo-png_seeklogo-249530.png", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://fgadsfadsfadsfdsf.servequake.com/live/ar/qa/bein/bein_sport_5_hd/tracks-v1a1/index.m3u8"),
        live(111, "FALCONE SPORT 1", "Live TV / Sport", "http://fgadsfadsfadsfdsf.servequake.com/live/ku/ku/unit/falcone_1/tracks-v1a1/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSLmfz8iYHCx0q02-v1u5om2c5UjFQnhEJiju_vBCTS0g&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://fgadsfadsfadsfdsf.servequake.com/live/ku/ku/unit/falcone_1/tracks-v1a1/index.m3u8"),
        live(112, "Falcone SPORT 2", "Live TV / Sport", "http://fgadsfadsfadsfdsf.servequake.com/live/ku/ku/unit/falcone_2/tracks-v1a1/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSLmfz8iYHCx0q02-v1u5om2c5UjFQnhEJiju_vBCTS0g&s=10", "https://iptv-stream-proxy.amanjmnj80.workers.dev/playlist.m3u8?url=http://fgadsfadsfadsfdsf.servequake.com/live/ku/ku/unit/falcone_2/tracks-v1a1/index.m3u8"),
        live(113, "Gawhar Sport HD", "Live TV / Sport", "https://cdn.karwan.tv/gewher-sport/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRh1yyZ8Du7_uWZ8ptfM04esEO_2yhgBxDK2rRzglbJkA&s=10"),
        live(114, "irib3 SPORT", "Live TV / Sport", "https://cp11.adabmedia.com/hls2/tv3test.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTF-RS-HBOROsis_8EFluyVs7D7kNT1C19mHeyR0T4Nig&s=10"),
        live(115, "NRT Sport", "Live TV / Sport", "https://halabja88.short.gy/nrts", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQkH6AkR7XCCKdyF6_S8h6bDxZ1BKA51A9s0oAs8Krs1g&s=10", "https://andam.uk/ytlive/nrtsport/index.m3u8"),
        live(116, "Sports Grid ᴴᴰ", "Live TV / Sport", "https://sportsgrid-tribal.amagi.tv/playlist1080p.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSd8PyZhYpCppzhoYBMSEHq7rZ5-fvAW8XkcYcohQML6g&s=10"),
        live(117, "Varzesh SPORT", "Live TV / Sport", "https://cp11.adabmedia.com/hls2/varzeshtest.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSucAwUiQvRDkc1PnEG_AxfGfkPTI7YHH8cXVR77ML0xw&s=10"),

        // Live TV / Turkish
        live(118, "365TV ᴴᴰ", "Live TV / Turkish", "https://turkmedya-live.ercdn.net/tv360/tv360_1080p.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS3Yw4_9hegcSqGGLaMF2iHWgS86xy4PAnRGMlJocUyiw&s=10"),
        live(119, "A2TV", "Live TV / Turkish", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/a2tv/a2tv.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ6SfX1Cxw40f3tgKxlTXuAsY17QtS16exU9yamRjpxLA&s=10"),
        live(120, "ATV ᴴᴰ", "Live TV / Turkish", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/atv/atv_1080p.m3u8", "https://i.imgur.com/HyVUwFC.png"),
        live(121, "BBC First", "Sinema & Dizi", "http://88.212.7.14/live/bbc_first/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR-AzJDGakSmci6mplUXgSJpq0igbSZeZ6D0TP6DaRp1A&s=10"),
        live(122, "CNBC-e", "Live TV / Turkish", "https://hnpsechtsc.turknet.ercdn.net/xpnvudnlsv/cnbc-e/cnbc-e.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS_Uztci0ycZj2rkPXXLngy2T5NEZSCMK8U0mMtCIlN1A&s=10"),
        live(123, "Dost TV", "Live TV / Turkish", "https://dost.stream.emsal.im/tv/live.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRSwo1Wbeo93IiVBE1kMx--MIXrzkgz5GcCiYUKHjbmMg&s=10"),
        live(124, "EURO D HD", "Live TV / Turkish", "https://live.duhnet.tv/S2/HLS_LIVE/eurodnp/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQmyzMkZ4OhGkWAkgnM4lu2feAIbN24_SNPWHWD3WjWzw&s=10"),
        live(125, "Halk TV", "Haber", "https://halktv-live.daioncdn.net/halktv/halktv.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTNK0s_4wYRbRVKgZAKumVv5MkUjZuUDn125LKKGDvmoQ&s=10"),
        live(126, "kanal D ᴴᴰ", "Live TV / Turkish", "https://live.duhnet.tv/S2/HLS_LIVE/kanalddainp/track_4_1250/playlist.m3u8", "https://upload.wikimedia.org/wikipedia/tr/1/1c/KANALD_HD.png?utm_source=tr.wikipedia.org&utm_campaign=index&utm_content=original"),
        live(127, "NTV ᴴᴰ", "Haber", "http://dogus.daioncdn.net/ntv/ntv.m3u8?app=7c4bb802-0c41-409e-8cd2-799984995694", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRAu2VFYMZo-9A28qpczsTttFzz4SKkOhwjexxRhEFxag&s=10"),
        live(128, "Show ᴴᴰ", "Live TV / Turkish", "https://rmtftbjlne.turknet.ercdn.net/bpeytmnqyp/showtv/showtv_1080p.m3u8", "https://play-lh.googleusercontent.com/lqQ8Ck8O-gs-s0H4JgOQS1hjT3HDbf6Utn2bKkna5ivFav1KaG7YYqR1Pk7X8WpYTT9ONmtM9tsRJLctCbsX4eE"),
        live(129, "TGRT Haber", "Haber", "https://canli.tgrthaber.com/tgrt.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRrJ8ux6cFcKBhTCkEzZonNOcMrMcRWafHh8Fe-Roc97g&s=10"),
        live(130, "TRT 1 ᴴᴰ", "Live TV / Turkish", "https://tv-trt1.medya.trt.com.tr/master_1440.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSzS4D7_FqaPU503vZabfSo1Yi2jWYQEY9tzgv-uFb5Ew&s=10"),
        live(131, "TRT AVAZ ᴴᴰ", "Live TV / Turkish", "https://tv-trtavaz.medya.trt.com.tr/master_1080.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQWkDX7Pc-lCg2qszoYzbppZgDbQGk_oNEqZ8Sn7vnk1Q&s=10"),
        live(132, "TRT Diyanet ᴴᴰ", "Kur'an & Din", "http://eustr73.mediatriple.net/videoonlylive/mtikoimxnztxlive/broadcast_5e3bf95a47e07.smil/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTv7C0CTPIsIQGT-f6fyyyj_zEwHW7UtVY19TBXiRm7UA&s=10"),
        live(133, "TRT Haber ᴴᴰ", "Live TV / Turkish", "https://tv-trthaber.medya.trt.com.tr/master_1080.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRduwBlxJ6SQLTeW1GT1iPe98J8cji1FXL2dbKEFsp9lg&s=10"),
        live(134, "TRT MÜZİK ᴴᴰ", "Live TV / Turkish", "https://tv-trtmuzik.medya.trt.com.tr/master_1080.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRejjDef7GmRbVd0tmYxv7UIysbcIYG5c1q0x7YANE0UQ&s=10", "https://tv-trtmuzik.medya.trt.com.tr/master.m3u8"),
        live(135, "TRT TURK ᴴᴰ", "Live TV / Turkish", "https://tv-trtturk.medya.trt.com.tr/master_1080.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQjo7LgZaZ1STrEuXzvcJoD_w_aEq-p90OMBUAdltS73eR1xItneNwHeBQ&s=10"),
        live(136, "TRT World ᴴᴰ", "Haber", "https://dash2.antik.sk/live/test_trt_world_atktv/playlist.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRsG-HnPp5bwnpcXg8OcXJ7uChu6u1QbW2LXFIVWT8lqg&s=10"),

        // Radio / General & Kurdish
        live(137, "Dangi Gali Kurdistan", "Radio / General", "https://a10.asurahosting.com:9470/radio.mp3", "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/GKkurdistan.png"),
        live(138, "Dangi Gorran FM", "Radio / General", "https://radio.host247.net/dgoran", null),
        live(139, "Dangi Islam", "Radio / General", "https://radio.host247.net/dislam", null),
        live(140, "Dangi Kurdi FM", "Radio / General", "https://fm.host247.net/kurde", null),
        live(141, "Kirkuk FM", "Radio / General", "https://video1.getstreamhosting.com:8154/stream", null),
        live(142, "Kurdish Radio", "Radio / General", "https://a12.asurahosting.com/listen/kurdish_radio/radio.mp3", null),
        live(143, "Play Radio", "Radio / General", "https://playradiokurdistanstream.com/stream", null),
        live(144, "Radio Shafaq", "Radio / General", "https://radio.shafaq.com/kurdish", null),
        live(145, "Radio Sunnat FM", "Radio / General", "https://a1.asurahosting.com:9380/radio.mp3", null),
        live(146, "Speda FM", "Radio / General", "https://radio.host247.net/spedafm", null),
        live(147, "Sumer FM", "Radio / General", "https://l3.itworkscdn.net/itwaudio/9012/stream", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQGQcxbpb0-5syrE1McPWbdyawNc7dNQtdIuVsJ1zAa-g&s=10"),
        live(148, "رمضان شكور", "Radio / General", "http://r4.tarat.com:8124/index.html/stream", null),
        live(149, "Hawa Dijlah Radio", "Radio / Kurdish", "https://listen.radioking.com/radio/96766/stream/136027", null),
        live(150, "Rudaw FM", "Radio / Kurdish", "https://radio.rudaw.net/stream/live", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRwV0JqskV0LlPsKIRh4Mr6vpM-BFgTXvb-txHamHYrTQ&s"),

        // Movies / General
        vod(151, "Cowboys And Aliens 2011", "Movies / General", "http://classicvod.zinamedia.net/hls/Movie-A8000/Kurdish/Cowboys-And-Aliens/Cowboys-And-Aliens.mp4/index.m3u8", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR-2L_RVPAIspJ1yJaDoiSw8K583FwCU-ESndyy7SjP3Q&s=10", Channel.CONTENT_TYPE_MOVIE),
        vod(152, "Eight Below 2006", "Movies / General", "http://classicvod.zinamedia.net/hls/Movie-A8000/Kurdish/Eight-Below/Eight-Below.mp4/index.m3u8", "https://m.media-amazon.com/images/I/71tz10Tr1kL._AC_UF894,1000_QL80_FMwebp_.jpg", Channel.CONTENT_TYPE_MOVIE),
        vod(153, "Enemy at the gates 2001", "Movies / General", "http://classicvod.zinamedia.net/hls/Movie-A8000/Kurdish/Enemy-At-The-Gates/Enemy-At-The-Gates.mp4/index.m3u8", "https://c7.alamy.com/comp/F6K4GW/release-date-march-16-2001-movie-title-enemy-at-the-gates-studio-paramount-F6K4GW.jpg", Channel.CONTENT_TYPE_MOVIE),
        vod(154, "The Expendables 2 2012", "Movies / General", "http://classicvod.zinamedia.net/hls/Movie-A8000/Kurdish/The-Expendables-2/The-Expendables-2.mp4/index.m3u8", "https://upload.wikimedia.org/wikipedia/en/e/ed/The_Expendables_2_poster.jpg", Channel.CONTENT_TYPE_MOVIE),

        // Series / General
        vod(155, "ئەنیشتاین وەرزی 1", "Series / General", "https://vz-436f3b70-ee3.b-cdn.net/33d84127-0d50-4fa7-9f57-fcadd4b8d373/playlist.m3u8", "https://i.postimg.cc/N05CQ9df/file-00000000254c81f4999e6ab6a88467b9.png", Channel.CONTENT_TYPE_SERIES),
        vod(156, "ئەنیشتاین وەرزی 2", "Series / General", "https://vz-436f3b70-ee3.b-cdn.net/c1443ea6-e337-4338-965f-2503b75e58ad/playlist.m3u8", "https://i.postimg.cc/N05CQ9df/file-00000000254c81f4999e6ab6a88467b9.png", Channel.CONTENT_TYPE_SERIES)
    )

    val channels: List<Channel> = M3uParser.mergeDuplicateChannels(
        rawChannels,
        startingChannelNumber = 1
    )
}
