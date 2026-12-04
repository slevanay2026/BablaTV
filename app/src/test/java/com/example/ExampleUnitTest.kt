package com.example

import com.example.data.AppRelease
import com.example.data.AppReleaseRepository
import com.example.data.ChannelLogoResolver
import com.example.data.M3uParser
import com.example.data.ReleaseLookupResult
import com.example.data.SeedChannels
import com.example.data.XtreamClient
import com.example.data.model.BuiltInSources
import com.example.data.model.Channel
import com.example.data.model.MediaKind
import com.example.data.model.SavedSourceDoc
import com.example.data.model.Source
import com.example.ui.BrowserUiState
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.AppStringsTable
import com.google.firebase.firestore.FieldValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class ExampleUnitTest {
    @Test
    fun m3uParser_parsesChannelsGroupsAndFiltersInvalidUrls() {
        val sample = """
            #EXTM3U
            #EXTINF:-1 group-title="Haber" tvg-logo="https://example.com/logo.png",Haber 1
            https://example.com/live1.m3u8
            #EXTINF:-1,Bozuk Link
            not_a_valid_url
            #EXTINF:-1,Eglence Kanal
            https://example.com/live2.m3u8
        """.trimIndent()

        val channels = M3uParser.parse(
            content = sample,
            startingChannelNumber = 800,
            sourceUrl = "https://example.com/list.m3u8"
        )
        assertEquals(2, channels.size)
        assertEquals("Haber 1", channels[0].name)
        assertEquals("Haber", channels[0].category)
        assertEquals(800, channels[0].channelNumber)
        assertEquals("https://example.com/logo.png", channels[0].logoUrl)
        assertEquals("https://example.com/list.m3u8", channels[0].sourceUrl)
        assertEquals("Özel Listem", channels[1].category)
        assertEquals(801, channels[1].channelNumber)
    }

    @Test
    fun m3uParser_classifiesLiveMovieSeriesPreservesCommasAndRejectsBase64Logos() {
        val sample = """
            #EXTM3U
            #EXTINF:-1 tvg-id="" tvg-name="10,000 BC (2008)" tvg-logo="https://image.tmdb.org/t/p/w600/a.jpg" group-title=" Adventure ",10,000 BC (2008)
            http://185.95.184.33:25461/movie/120541/20364/226.mkv
            #EXTINF:-1 tvg-id="" tvg-name="Alchemy S01 E01" tvg-logo="data:image/png;base64,AAAA" group-title="Romance",Alchemy S01 E01
            http://185.95.184.33:25461/series/120541/20364/1898.mkv
            #EXTINF:-1 tvg-id="" tvg-name="Kurdsat" tvg-logo="https://i.ibb.co/pf5722L/kurdsat.jpg" group-title="News",Kurdsat
            http://185.95.184.33:25461/live/120541/20364/84.m3u8
        """.trimIndent()

        val items = M3uParser.parse(content = sample, startingChannelNumber = 1)
        assertEquals(3, items.size)

        assertEquals("10,000 BC (2008)", items[0].name)
        assertEquals("Adventure", items[0].category)
        assertEquals(Channel.CONTENT_TYPE_MOVIE, items[0].contentType)
        assertFalse(items[0].isLive)

        assertEquals("Alchemy S01 E01", items[1].name)
        assertNull(items[1].logoUrl)
        assertEquals(Channel.CONTENT_TYPE_SERIES, items[1].contentType)
        assertFalse(items[1].isLive)

        assertEquals("Kurdsat", items[2].name)
        assertEquals(Channel.CONTENT_TYPE_LIVE, items[2].contentType)
        assertTrue(items[2].isLive)
    }

    @Test
    fun builtInSources_includeSanazXtreamAndKurdishTvWithSeedChannels() {
        val sources = BuiltInSources.list
        assertEquals(2, sources.size)

        val sanaz = sources[0] as Source.Xtream
        assertEquals("builtin-sanaz", sanaz.id)
        assertEquals("SANAZ", sanaz.name)
        assertEquals("http://188.72.5.30:8080", sanaz.server)
        assertEquals("ALSARD", sanaz.username)
        assertEquals("555666", sanaz.password)
        assertTrue(sanaz.isBuiltIn)

        var lazyEvaluated = false
        val lazyProbe = Source.M3u(
            id = "lazy-probe",
            name = "Lazy Probe",
            url = "https://example.com/list.m3u",
            extraProvider = {
                lazyEvaluated = true
                emptyList()
            }
        )
        assertFalse("extraProvider must stay lazy until extra is read", lazyEvaluated)
        assertTrue(lazyProbe.extra.isEmpty())
        assertTrue(lazyEvaluated)

        val kurdish = sources[1] as Source.M3u
        assertEquals("builtin-kurdish", kurdish.id)
        assertEquals("Kurdish TV", kurdish.name)
        assertEquals("https://iptv-org.github.io/iptv/languages/kur.m3u", kurdish.url)
        assertTrue(kurdish.extraUrls.contains(BuiltInSources.KURDISTAN_IPTV_M3U_URL))
        assertTrue(kurdish.extraUrls.contains(BuiltInSources.KARDO_KURDISH_M3U_URL))
        assertTrue(kurdish.verifyExtraStreams)
        assertTrue(kurdish.organizeCategories)
        assertEquals("Kürtçe TV", kurdish.defaultCategory)
        assertTrue("Expected >= 300 organized channels, was ${kurdish.extra.size}", kurdish.extra.size >= 300)
        assertEquals("Rudaw TV", kurdish.extra.first().name)
        assertEquals("Kürtçe TV", kurdish.extra.first().category)
        assertEquals((1..kurdish.extra.size).toList(), kurdish.extra.map { it.channelNumber })

        // Verify existing channels keep primary URL and gained backup servers from KRD Online + livetv.media
        assertTrue(kurdish.extra.first { it.id == "ch_afarin_tv" }.serverCount >= 2)
        assertTrue(kurdish.extra.first { it.id == "ch_kurdsat_hd" }.serverCount >= 2)
        assertTrue(kurdish.extra.first { it.id == "ch_channel8" }.serverCount >= 3)
        assertTrue(kurdish.extra.first { it.id == "ch_welat_tv" }.serverCount >= 2)
        assertTrue(kurdish.extra.first { it.id == "ch_trt_kurdi" }.serverCount >= 3)
        assertTrue(kurdish.extra.first { it.id == "ch_payam_tv" }.serverCount >= 2)
        assertTrue(kurdish.extra.first { it.id == "ch_gk_kurdistan" }.serverCount >= 2)
        assertTrue(kurdish.extra.first { it.id == "ch_sharqia_news" }.serverCount >= 2)
        assertTrue(kurdish.extra.first { it.id == "ch_gewher_sport" }.serverCount >= 3)
        assertTrue(kurdish.extra.first { it.id == "ch_nrt_sport" }.serverCount >= 2)
        assertTrue(kurdish.extra.first { it.id == "ch_mbc_1_tv" }.serverCount >= 2)
        assertTrue(kurdish.extra.first { it.id == "ch_trt_music_tv" }.serverCount >= 2)
        assertTrue(kurdish.extra.first { it.id == "ch_trt_haber_tv" }.serverCount >= 2)
        assertTrue(kurdish.extra.first { it.name == "beIN SPORT 1" }.serverCount >= 3)
        val stvOremar = kurdish.extra.first { it.id == "ch_stv_oremar" }
        assertEquals("STV Oremar", stvOremar.name)
        assertEquals("Kürtçe TV", stvOremar.category)
        assertTrue(stvOremar.serverCount >= 3)
        assertTrue(stvOremar.availableServers.contains("https://lbgo.bozztv.com/ssh101/live/stv-oremar/playlist.m3u8"))

        // Verify clean category organization across Live TV, Radio, Movies, and Series
        val categories = kurdish.extra.map { it.category }.toSet()
        assertTrue("Kürtçe TV" in categories)
        assertTrue("Spor" in categories)
        assertTrue("Alwan Live" !in categories)
        assertTrue("Haber" in categories)
        assertTrue("Çocuk" in categories)
        assertTrue("Sinema & Dizi" in categories)
        assertTrue("Türkçe TV" in categories)
        assertTrue("Irak TV" in categories)
        assertTrue("Arapça TV" in categories)
        assertTrue("Farsça TV" in categories)
        assertTrue("Belgesel & Genel" in categories)
        assertTrue("Kur'an & Din" in categories)
        assertTrue("Radyo" in categories)
        assertTrue("Filmler" in categories)
        assertTrue("Diziler" in categories)

        assertTrue(
            kurdish.extra.none {
                it.name.contains("alwan", ignoreCase = true) ||
                    it.category.equals("Alwan Live", ignoreCase = true)
            }
        )
        assertTrue(
            SeedChannels.defaultChannels.none {
                it.name.contains("alwan", ignoreCase = true) ||
                    it.category.equals("Alwan Live", ignoreCase = true)
            }
        )

        val irakChannels = kurdish.extra.filter { it.category == "Irak TV" }
        assertTrue("Expected >= 8 Irak TV channels, was ${irakChannels.size}", irakChannels.size >= 8)
        assertTrue(irakChannels.any { it.name.contains("Al Iraqia", ignoreCase = true) })
        assertTrue(irakChannels.any { it.name.contains("Al Rasheed", ignoreCase = true) })
        assertTrue(irakChannels.any { it.name.contains("UTV", ignoreCase = true) })
        val turkChannels = kurdish.extra.filter { it.category == "Türkçe TV" }
        assertTrue("Expected >= 40 Türkçe TV channels, was ${turkChannels.size}", turkChannels.size >= 40)
        assertTrue(turkChannels.any { it.name.contains("Show", ignoreCase = true) })
        assertTrue(turkChannels.any { it.name.contains("TV8", ignoreCase = true) })

        val sporChannels = kurdish.extra.filter { it.category == "Spor" }
        assertTrue(sporChannels.size >= 20)
        assertTrue(sporChannels.any { it.name == "Sport 5" })
        assertTrue(sporChannels.any { it.name == "Sport 5 4K" })
        assertTrue(sporChannels.any { it.name == "ONE 1" })
        assertTrue(sporChannels.any { it.name == "ONE 2" })
        assertTrue(sporChannels.any { it.name == "beIN SPORT 1" })
        assertTrue(sporChannels.any { it.name == "XSPORTS HD" && !it.logoUrl.isNullOrBlank() })
        assertTrue(sporChannels.any { it.name == "CAZETV HD" && !it.logoUrl.isNullOrBlank() })
        assertTrue(sporChannels.any { it.name == "BAND SPORTS HD" && !it.logoUrl.isNullOrBlank() })
        assertTrue(sporChannels.any { it.name == "NSPORTS HD" && !it.logoUrl.isNullOrBlank() })
        assertTrue(sporChannels.any { it.name == "ESPN HD" && it.serverCount >= 2 && !it.logoUrl.isNullOrBlank() })
        assertTrue(sporChannels.any { it.name == "ESPN 6" && !it.logoUrl.isNullOrBlank() })
        assertTrue(kurdish.extra.any { it.name == "TV BRASIL HD" && !it.logoUrl.isNullOrBlank() })

        assertTrue(kurdish.extra.any { it.name == "Ronahi TV" && !it.logoUrl.isNullOrBlank() })
        assertTrue(kurdish.extra.any { it.name == "Media Haber" && !it.logoUrl.isNullOrBlank() })
        assertTrue(kurdish.extra.any { it.name == "VOA Dangi America" && !it.logoUrl.isNullOrBlank() })
        assertTrue(kurdish.extra.any { it.name == "Baba GurGur TV" && !it.logoUrl.isNullOrBlank() })
        assertTrue(kurdish.extra.any { it.name == "Barin Quran" && it.category == "Kur'an & Din" && !it.logoUrl.isNullOrBlank() })
        assertTrue(kurdish.extra.any { it.name == "Zaytoun Sport V1 TV" && it.category == "Spor" && !it.logoUrl.isNullOrBlank() })
        assertTrue(kurdish.extra.any { it.name == "NEW Action" && it.category == "Sinema & Dizi" && !it.logoUrl.isNullOrBlank() })

        assertTrue(kurdish.extra.any { it.contentType == Channel.CONTENT_TYPE_MOVIE && !it.isLive })
        assertTrue(kurdish.extra.any { it.contentType == Channel.CONTENT_TYPE_SERIES && !it.isLive })
        assertTrue(kurdish.extra.none { it.streamUrl.contains("ameditv.ai.studio") })
    }

    @Test
    fun xtreamClient_buildsCorrectApiAndStreamUrls() {
        val loginUrl = XtreamClient.buildPlayerApiUrl(
            server = "http://188.72.5.30:8080/",
            username = "ALSARD",
            password = "555666"
        )
        assertEquals("http://188.72.5.30:8080/player_api.php?username=ALSARD&password=555666", loginUrl)

        assertEquals(
            "http://188.72.5.30:8080/live/ALSARD/555666/101.m3u8",
            XtreamClient.buildStreamUrl("http://188.72.5.30:8080/", "ALSARD", "555666", "101", MediaKind.LIVE)
        )
        assertEquals(
            "http://188.72.5.30:8080/movie/ALSARD/555666/202.mkv",
            XtreamClient.buildStreamUrl("http://188.72.5.30:8080", "ALSARD", "555666", "202", MediaKind.MOVIE, "mkv")
        )
        assertEquals(
            "http://188.72.5.30:8080/series/ALSARD/555666/303.mp4",
            XtreamClient.buildStreamUrl("http://188.72.5.30:8080", "ALSARD", "555666", "303", MediaKind.SERIES, null)
        )
    }

    @Test
    fun browserUiState_filtersByKindCategorySearchAndAiMap() {
        val live1 = Channel(id = "1", channelNumber = 1, name = "Rudaw TV", category = "News", streamUrl = "https://a.m3u8", contentType = Channel.CONTENT_TYPE_LIVE)
        val live2 = Channel(id = "2", channelNumber = 2, name = "Zarok TV", category = "Kids", streamUrl = "https://b.m3u8", contentType = Channel.CONTENT_TYPE_LIVE)
        val movie1 = Channel(id = "3", channelNumber = 3, name = "Dune", category = "Sci-Fi", streamUrl = "https://c.mp4", isLive = false, contentType = Channel.CONTENT_TYPE_MOVIE)

        val state = BrowserUiState(
            kind = MediaKind.LIVE,
            items = listOf(live1, live2, movie1),
            aiMap = mapOf("Rudaw TV" to "Haber", "Zarok TV" to "Çocuk")
        )
        assertEquals(listOf(BrowserUiState.GROUP_ALL, "Haber", "Çocuk"), state.groups)
        assertEquals(2, state.shownItems.size)

        val filtered = state.copy(selectedGroup = "Haber", searchQuery = "rud")
        assertEquals(1, filtered.shownItems.size)
        assertEquals("Rudaw TV", filtered.shownItems.first().name)
    }

    @Test
    fun savedSourceDoc_toCreateMapExcludesDocumentIdKeyAndNullFields() {
        val m3u = Source.M3u(id = "src_abc", name = "My List", url = "https://example.com/list.m3u8")
        val m3uMap = SavedSourceDoc.toCreateMap("uid_1", m3u)
        assertFalse(m3uMap.containsKey("id"))
        assertFalse(m3uMap.containsKey("server"))
        assertEquals("m3u", m3uMap["type"])
        assertEquals("My List", m3uMap["name"])
        assertEquals("https://example.com/list.m3u8", m3uMap["url"])

        val xtream = Source.Xtream(id = "src_xyz", name = "SANAZ", server = "http://1.2.3.4:8080/", username = "u", password = "p")
        val xtMap = SavedSourceDoc.toCreateMap("uid_1", xtream)
        assertFalse(xtMap.containsKey("id"))
        assertFalse(xtMap.containsKey("url"))
        assertEquals("xtream", xtMap["type"])
        assertEquals("http://1.2.3.4:8080", xtMap["server"])
    }

    @Test
    fun appLang_providesRtlForArabicAndKurdishVariants() {
        assertFalse(AppLang.EN.isRtl)
        assertTrue(AppLang.KU.isRtl)
        assertTrue(AppLang.CKB.isRtl)
        assertFalse(AppLang.TR.isRtl)
        assertTrue(AppLang.AR.isRtl)
        assertEquals("BABLA", AppStringsTable.forLang(AppLang.EN).brandMain)
        assertEquals("BABLA", AppStringsTable.forLang(AppLang.TR).brandMain)
        assertEquals("بابلا", AppStringsTable.forLang(AppLang.KU).brandMain)
        assertEquals("تیڤی", AppStringsTable.forLang(AppLang.KU).brandSub)
        assertEquals("بابلا", AppStringsTable.forLang(AppLang.CKB).brandMain)
        assertEquals("تیڤی", AppStringsTable.forLang(AppLang.CKB).brandSub)
        assertEquals("بابلا", AppStringsTable.forLang(AppLang.AR).brandMain)
        assertEquals("تي في", AppStringsTable.forLang(AppLang.AR).brandSub)
        assertTrue(AppStringsTable.forLang(AppLang.TR).smart.isNotBlank())
        assertTrue(AppStringsTable.forLang(AppLang.KU).smart.isNotBlank())
        assertTrue(AppStringsTable.forLang(AppLang.CKB).smart.isNotBlank())
        assertTrue(AppStringsTable.forLang(AppLang.AR).smart.isNotBlank())
    }

    @Test
    fun playerManager_detectsHlsForExtensionlessLiveStreamsAndResolvesChunklistFallback() {
        assertTrue(com.example.player.BablaPlayerManager.shouldPreferHls("https://halabja88.short.gy/nrts", isLive = true))
        assertTrue(com.example.player.BablaPlayerManager.shouldPreferHls("https://hlspackager.akamaized.net/live/DB/NU_TV/HLS/NU_TV.m3u8", isLive = true))
        assertFalse(com.example.player.BablaPlayerManager.shouldPreferHls("https://cdn.example.com/movie/film.mkv", isLive = false))
        assertFalse(com.example.player.BablaPlayerManager.shouldPreferHls("https://cdn.example.com/video.mp4", isLive = false))
        assertFalse(com.example.player.BablaPlayerManager.shouldPreferHls("https://radio.host247.net/dgoran", isLive = true))
        assertFalse(com.example.player.BablaPlayerManager.shouldPreferHls("https://radio.rudaw.net/stream/live", isLive = true))
        assertFalse(com.example.player.BablaPlayerManager.shouldPreferHls("https://video1.getstreamhosting.com:8154/stream", isLive = true))
        assertFalse(com.example.player.BablaPlayerManager.shouldPreferHls("https://vs-cmaf-pushb-ww-live.akamaized.net/x=4/i=urn:bbc:pips:service:bbc_arabic_tv/pc_hd_abr_v2.mpd", isLive = true))

        assertEquals(
            "https://live.host247.net/gk/gksat/playlist.m3u8",
            com.example.player.BablaPlayerManager.resolvePlaylistFallbackUrl(
                "https://live.host247.net/gk/gksat/chunklist_w1044399986.m3u8"
            )
        )
        assertNull(
            com.example.player.BablaPlayerManager.resolvePlaylistFallbackUrl(
                "https://hlspackager.akamaized.net/live/DB/NU_TV/HLS/NU_TV.m3u8"
            )
        )
        assertEquals(
            "http://188.72.5.30:8080/live/ALSARD/555666/101.ts",
            com.example.player.BablaPlayerManager.resolveXtreamTsFallbackUrl(
                "http://188.72.5.30:8080/live/ALSARD/555666/101.m3u8"
            )
        )
        assertNull(
            com.example.player.BablaPlayerManager.resolveXtreamTsFallbackUrl(
                "https://live.rudaw.net/hls/rudaw-tv/master.m3u8"
            )
        )

        assertTrue(com.example.player.BablaPlayerManager.isPermanentHttpCode(530))
        assertTrue(com.example.player.BablaPlayerManager.isPermanentHttpCode(404))
        assertFalse(com.example.player.BablaPlayerManager.isPermanentHttpCode(502))
        assertTrue(
            com.example.player.BablaPlayerManager.shouldFailFastError(
                java.net.UnknownHostException("no network")
            )
        )
        assertTrue(
            com.example.player.BablaPlayerManager.formatHttpErrorMessage(530).contains("530")
        )
        assertTrue(
            com.example.player.BablaPlayerManager.formatHttpErrorMessage(404).contains("404")
        )
    }

    @Test
    fun m3uParser_mergesDuplicateKurdishChannelsIntoBackupServersWithoutFalseCollisions() {
        val m3u = """
            #EXTM3U
            #EXTINF:-1 tvg-logo="https://example.com/rudaw.png",Rudaw TV
            https://s1.example.com/rudaw.m3u8
            #EXTINF:-1,KU | RUDAW TV
            https://s2.example.com/rudaw-backup.m3u8
            #EXTINF:-1,Kurdsat HD
            https://s1.example.com/kurdsat.m3u8
            #EXTINF:-1,Kurdsat News
            https://s1.example.com/kurdsat-news.m3u8
            #EXTINF:-1,Stêrk TV
            https://s1.example.com/sterk.m3u8
            #EXTINF:-1,Sterk TV (Yedek)
            https://s2.example.com/sterk-alt.m3u8
            #EXTINF:-1,Afarin TV
            https://s1.example.com/afarin.m3u8
            #EXTINF:-1,Afarin TV (Yedek)
            https://s2.example.com/afarin2.m3u8
            #EXTINF:-1,AR | Al Jazeera
            https://s1.example.com/aljazeera.m3u8
        """.trimIndent()

        val parsed = M3uParser.parse(content = m3u, startingChannelNumber = 1, defaultCategory = "Kürtçe TV")
        assertEquals(6, parsed.size)

        val rudaw = parsed[0]
        assertEquals("Rudaw TV", rudaw.name)
        assertEquals("Kürtçe TV", rudaw.category)
        assertEquals(2, rudaw.serverCount)
        assertEquals(
            listOf("https://s1.example.com/rudaw.m3u8", "https://s2.example.com/rudaw-backup.m3u8"),
            rudaw.availableServers
        )

        assertEquals("Kurdsat HD", parsed[1].name)
        assertEquals(1, parsed[1].serverCount)
        assertEquals("Kurdsat News", parsed[2].name)
        assertEquals(1, parsed[2].serverCount)
        assertEquals(2, parsed[3].serverCount)
        assertEquals(2, parsed[4].serverCount)
        assertEquals("Al Jazeera", parsed[5].name)

        // NFKD superscript normalization and plus-sign aliases
        assertEquals(
            M3uParser.normalizeChannelMergeKey("TRT MUZIK ᴴᴰ"),
            M3uParser.normalizeChannelMergeKey("TRT MÜZİK")
        )
        assertEquals(
            M3uParser.normalizeChannelMergeKey("GK+ TV HD"),
            M3uParser.normalizeChannelMergeKey("GK PLUS ᴴᴰ")
        )
        assertTrue(
            M3uParser.normalizeChannelMergeKey("Sport 5 4K") !=
                M3uParser.normalizeChannelMergeKey("Sport 5")
        )

        // Switching server updates streamUrl and preserves full server list order
        val switched = rudaw.nextServer()
        assertEquals(1, switched.activeServerIndex)
        assertEquals("https://s2.example.com/rudaw-backup.m3u8", switched.streamUrl)
        assertEquals(2, switched.serverCount)

        val wrapped = switched.nextServer()
        assertEquals(0, wrapped.activeServerIndex)
        assertEquals("https://s1.example.com/rudaw.m3u8", wrapped.streamUrl)
    }

    @Test
    fun playerAutoFailover_cyclesUntriedBackupServersOnceAndStops() {
        // Single server channel -> no auto-failover
        assertNull(com.example.ui.screens.findNextAutoFailoverServer(activeIndex = 0, serverCount = 1, failedIndices = emptySet()))

        // 2-server channel: server 1 fails -> auto-switches to server 2; both fail -> stops (null)
        val firstBackup = com.example.ui.screens.findNextAutoFailoverServer(activeIndex = 0, serverCount = 2, failedIndices = emptySet())
        assertEquals(1, firstBackup)
        val afterAllFailed = com.example.ui.screens.findNextAutoFailoverServer(activeIndex = 1, serverCount = 2, failedIndices = setOf(0))
        assertNull(afterAllFailed)

        // 3-server channel: advances through all untried servers in order without looping
        assertEquals(1, com.example.ui.screens.findNextAutoFailoverServer(0, 3, emptySet()))
        assertEquals(2, com.example.ui.screens.findNextAutoFailoverServer(1, 3, setOf(0)))
        assertNull(com.example.ui.screens.findNextAutoFailoverServer(2, 3, setOf(0, 1)))
    }

    @Test
    fun satelliteSignal_scalesStrengthBarsAndFormattedSpeedFromInternetSpeed() {
        val offline = com.example.player.computeSatelliteSignal(speedBps = 5_000_000L, isOnline = false)
        assertEquals(0, offline.strengthPercent)
        assertEquals(0, offline.bars)
        assertEquals("0 Kbps", offline.formattedSpeed)

        val slow = com.example.player.computeSatelliteSignal(speedBps = 400_000L, isOnline = true)
        assertTrue(slow.strengthPercent in 15..30)
        assertEquals(2, slow.bars)
        assertEquals("400 Kbps", slow.formattedSpeed)

        val medium = com.example.player.computeSatelliteSignal(speedBps = 2_000_000L, isOnline = true)
        assertTrue(medium.strengthPercent in 48..65)
        assertEquals(3, medium.bars)
        assertEquals("2.0 Mbps", medium.formattedSpeed)

        val fast = com.example.player.computeSatelliteSignal(speedBps = 12_500_000L, isOnline = true)
        assertTrue(fast.strengthPercent >= 88)
        assertEquals(5, fast.bars)
        assertEquals("12.5 Mbps", fast.formattedSpeed)
    }

    @Test
    fun channelLogoResolver_resolvesOnlineM3uLogosSkipsSvgAndPopulatesSports() {
        val m3uSample = """
            #EXTM3U
            #EXTINF:-1 tvg-logo="https://cdn.example.com/vector.svg",Vector Channel
            https://stream.example.com/v.m3u8
            #EXTINF:-1 tvg-logo="data:image/png;base64,AAAA",Base64 Channel
            https://stream.example.com/b.m3u8
            #EXTINF:-1 tvg-logo="https://cdn.example.com/newtv.png",New TV HD
            https://stream.example.com/n.m3u8
        """.trimIndent()

        val parsed = ChannelLogoResolver.parseLogosFromM3uText(m3uSample)
        assertFalse(parsed.containsKey("vector"))
        assertFalse(parsed.containsKey("base64"))
        assertEquals("https://cdn.example.com/newtv.png", parsed["new"])

        assertEquals("https://i.imgur.com/dRVsB89.png", ChannelLogoResolver.findLogoForName("KU | Sport 5", parsed))
        assertEquals("https://i.imgur.com/Msfhpqd.png", ChannelLogoResolver.findLogoForName("Sport 5 4K", parsed))
        assertEquals("https://i.imgur.com/hYrP2P0.png", ChannelLogoResolver.findLogoForName("ONE 1", parsed))
        assertEquals("https://i.imgur.com/UAbSwYA.png", ChannelLogoResolver.findLogoForName("Kurdsat HD", parsed))
        assertEquals("https://i.imgur.com/o0eevnb.png", ChannelLogoResolver.findLogoForName("Zarok TV Sorani", parsed))
        assertEquals("https://i.imgur.com/iWJxDUm.png", ChannelLogoResolver.findLogoForName("Qatar TV 2", parsed))
        assertEquals("https://cdn.example.com/newtv.png", ChannelLogoResolver.findLogoForName("New TV", parsed))
        assertEquals("https://cdn.example.com/newtv.png", ChannelLogoResolver.findLogoForName("127 New TV", parsed))
        assertTrue(ChannelLogoResolver.findLogoForName("XSPORTS HD", parsed)?.endsWith(".png") == true)
        assertTrue(ChannelLogoResolver.findLogoForName("CAZETV HD", parsed)?.endsWith(".png") == true)
        assertTrue(ChannelLogoResolver.findLogoForName("BAND SPORTS HD", parsed)?.endsWith(".png") == true)
        assertTrue(ChannelLogoResolver.findLogoForName("NSPORTS HD", parsed)?.endsWith(".png") == true)
        assertTrue(ChannelLogoResolver.findLogoForName("TV BRASIL HD", parsed)?.endsWith(".png") == true)
        assertTrue(ChannelLogoResolver.findLogoForName("ESPN 6", parsed)?.endsWith(".png") == true)

        val sporLogos = SeedChannels.defaultChannels
            .filter { it.category == "Spor" }
            .mapNotNull { it.logoUrl }
        assertTrue(sporLogos.size >= 20)
        assertTrue(sporLogos.none { ChannelLogoResolver.isSvgUrl(it) })

        val nonNullLogos = SeedChannels.defaultChannels.mapNotNull { it.logoUrl }
        assertTrue(nonNullLogos.size >= 200)
        assertTrue(nonNullLogos.none { ChannelLogoResolver.isSvgUrl(it) })

        assertTrue(ChannelLogoResolver.isSvgUrl("https://static.wikia.nocookie.net/duck/images/Duck_TV.svg/revision/latest?cb=20191212111607"))
        assertFalse(ChannelLogoResolver.isSvgUrl("https://upload.wikimedia.org/wikipedia/commons/thumb/7/79/TRT_Kurd%C3%AE_logo.svg/960px-TRT_Kurd%C3%AE_logo.svg.png"))
        assertTrue(!ChannelLogoResolver.findLogoForName("Mr Bean Live Action", parsed).isNullOrBlank())
        assertTrue(!ChannelLogoResolver.findLogoForName("Duck tv", parsed).isNullOrBlank())
        assertTrue(!ChannelLogoResolver.findLogoForName("Nickelodeon (Germany)", parsed).isNullOrBlank())
        assertNull(ChannelLogoResolver.findLogoForName("Radyo YEK", parsed))
        assertTrue(!ChannelLogoResolver.findLogoForName("Rudaw FM", parsed).isNullOrBlank())
        assertTrue(!ChannelLogoResolver.findLogoForName("Arta Radio", parsed).isNullOrBlank())
        assertTrue(!ChannelLogoResolver.findLogoForName("Sumer FM", parsed).isNullOrBlank())
        assertTrue(!ChannelLogoResolver.findLogoForName("Radyo Rojava", parsed).isNullOrBlank())
        assertNull(SeedChannels.defaultChannels.first { it.name == "Speda FM" }.logoUrl)
        assertNull(SeedChannels.defaultChannels.first { it.name == "Dangi Gorran FM" }.logoUrl)
        assertTrue(!ChannelLogoResolver.findLogoForName("Media Haber", parsed).isNullOrBlank())
        assertTrue(!ChannelLogoResolver.findLogoForName("Ronahi TV", parsed).isNullOrBlank())
        assertEquals("Zaytoun Sport TV", M3uParser.cleanDisplayName("Zaytoun Sport TV."))
        assertEquals("Kur'an & Din", M3uParser.normalizeCuratedCategory("Ramazan Shkur Quran", "001 Al-Fatihah"))
        assertEquals("Kur'an & Din", M3uParser.normalizeCuratedCategory("Kurdish", "Ashti quarn"))
    }

    @Test
    fun m3uParser_sanitizesAdMacroBracketsAndUndefinedGroupsInApsatPlaylists() {
        val m3u = """
            #EXTM3U
            #EXTINF:-1 tvg-logo="https://example.com/journy.png" group-title="Undefined",106 JOURNY Español
            https://linear-1669.frequency.stream/dist/lg-ar/1669/hls/master/playlist.m3u8?ads.app_bundle=[APP_BUNDLE]&ads.lmt=[LMT]
            #EXTINF:-1 group-title="Uncategorized",Veja+
            https://stream.ads.ottera.tv/playlist.m3u8?did=[DEVICE_ID]
        """.trimIndent()

        val parsed = M3uParser.parse(
            content = m3u,
            startingChannelNumber = 1,
            defaultCategory = "DistroTV"
        )
        assertEquals(2, parsed.size)
        assertEquals("DistroTV", parsed[0].category)
        assertEquals("DistroTV", parsed[1].category)
        assertTrue(parsed[0].streamUrl.contains("%5BAPP_BUNDLE%5D"))
        assertFalse(parsed[0].streamUrl.contains("[APP_BUNDLE]"))
        assertTrue(M3uParser.isValidStreamUrl(parsed[0].streamUrl))
    }

    @Test
    fun m3uParser_classifiesHlsVodAndRadioGroupsByGroupTitle() {
        val m3u = """
            #EXTM3U
            #EXTINF:-1 group-title="Movies / General",Eight Below 2006
            http://classicvod.zinamedia.net/hls/Movie-A8000/Kurdish/Eight-Below/Eight-Below.mp4/index.m3u8
            #EXTINF:-1 group-title="Series / General",Einstein S1
            https://vz-436f3b70-ee3.b-cdn.net/33d84127-0d50-4fa7-9f57-fcadd4b8d373/playlist.m3u8
            #EXTINF:-1 group-title="Radio / Kurdish",Rudaw FM
            https://radio.rudaw.net/stream/live
        """.trimIndent()

        val items = M3uParser.parse(content = m3u, startingChannelNumber = 1)
        assertEquals(3, items.size)

        assertEquals(Channel.CONTENT_TYPE_MOVIE, items[0].contentType)
        assertFalse(items[0].isLive)

        assertEquals(Channel.CONTENT_TYPE_SERIES, items[1].contentType)
        assertFalse(items[1].isLive)

        assertEquals(Channel.CONTENT_TYPE_LIVE, items[2].contentType)
        assertTrue(items[2].isLive)
        assertEquals("Radyo • Canlı", items[2].programTitle)
    }

    @Test
    fun m3uParser_mergesZarokTvVariantsAndCategorizesBeinSportsCleanly() {
        val m3u = """
            #EXTM3U
            #EXTINF:-1 group-title="Kids;Education",Zarok TV
            https://s1.example.com/zarok.m3u8
            #EXTINF:-1 group-title="Kurdish",Zarok TV Sorani
            https://s2.example.com/zarok-sorani.m3u8
            #EXTINF:-1 group-title="Sports",beIN SPORTS 1 HD
            https://s1.example.com/bein1.m3u8
            #EXTINF:-1 group-title="General",beIN SPORT 1
            https://s2.example.com/bein1-backup.m3u8
            #EXTINF:-1 group-title="News;General",Rudaw Haber
            https://s1.example.com/rudaw-haber.m3u8
            #EXTINF:-1 group-title="Radio",Radio Javan TV
            https://s1.example.com/rjtv.m3u8
        """.trimIndent()

        val parsed = M3uParser.organizeChannelsByCategory(
            M3uParser.parse(
                content = m3u,
                startingChannelNumber = 1,
                defaultCategory = "Kürtçe TV"
            ),
            startingChannelNumber = 1
        )

        assertEquals(4, parsed.size)

        val bein = parsed.first { it.name.contains("beIN", ignoreCase = true) }
        assertEquals("Spor", bein.category)
        assertEquals(2, bein.serverCount)

        val rudaw = parsed.first { it.name.contains("Rudaw", ignoreCase = true) }
        assertEquals("Haber", rudaw.category)

        val zarok = parsed.first { it.name.contains("Zarok", ignoreCase = true) }
        assertEquals("Zarok TV", zarok.name)
        assertEquals("Çocuk", zarok.category)
        assertEquals(2, zarok.serverCount)

        val radioJavanTv = parsed.first { it.name.contains("Radio Javan", ignoreCase = true) }
        assertEquals("Farsça TV", radioJavanTv.category)

        // Verify curated seed list keeps Zarok TV + Zarok TV Sorani unified in Çocuk
        val zarokSeeds = SeedChannels.defaultChannels.filter {
            it.name.contains("Zarok", ignoreCase = true)
        }
        assertTrue(zarokSeeds.none { it.name.equals("Zarok TV Sorani", ignoreCase = true) })
        val unifiedZarok = zarokSeeds.first { it.id == "ch_zarok_tv" }
        assertEquals("Zarok TV", unifiedZarok.name)
        assertEquals("Çocuk", unifiedZarok.category)
        assertTrue(zarokSeeds.all { it.category == "Çocuk" })

        // Verify all beIN Sport channels are under Spor and none leaked to other categories
        val beinSportSeeds = SeedChannels.defaultChannels.filter {
            it.name.contains("beIN", ignoreCase = true) && it.name.contains("Sport", ignoreCase = true)
        }
        assertTrue(beinSportSeeds.isNotEmpty())
        assertTrue(beinSportSeeds.all { it.category == "Spor" })
    }

    @Test
    fun appStrings_localizesCategoriesAndUpdateInstallLabelsAcrossAllLanguages() {
        val en = AppStringsTable.forLang(AppLang.EN)
        val ku = AppStringsTable.forLang(AppLang.KU)
        val ckb = AppStringsTable.forLang(AppLang.CKB)
        val tr = AppStringsTable.forLang(AppLang.TR)
        val ar = AppStringsTable.forLang(AppLang.AR)

        assertEquals("Kurdish TV", en.categoryLabel("Kürtçe TV"))
        assertEquals("Iraq TV", en.categoryLabel("Irak TV"))
        assertEquals("Sports", en.categoryLabel("Spor"))
        assertEquals("News", en.categoryLabel("Haber"))
        assertEquals("Kids", en.categoryLabel("Çocuk"))
        assertEquals("Radio", en.categoryLabel("Radyo"))

        assertEquals("تیڤیێن کوردی", ku.categoryLabel("Kürtçe TV"))
        assertEquals("تیڤیێن عێراقێ", ku.categoryLabel("Irak TV"))
        assertEquals("وەرزش", ku.categoryLabel("Spor"))
        assertEquals("نووچە", ku.categoryLabel("Haber"))
        assertEquals("زارۆک", ku.categoryLabel("Çocuk"))

        assertEquals("کەناڵە کوردییەکان", ckb.categoryLabel("Kürtçe TV"))
        assertEquals("کەناڵە عێراقییەکان", ckb.categoryLabel("Irak TV"))
        assertEquals("هەواڵ", ckb.categoryLabel("Haber"))
        assertEquals("منداڵان", ckb.categoryLabel("Çocuk"))

        assertEquals("Kürtçe TV", tr.categoryLabel("Kürtçe TV"))
        assertEquals("Irak TV", tr.categoryLabel("Irak TV"))
        assertEquals("Spor", tr.categoryLabel("Spor"))
        assertEquals("Haber", tr.categoryLabel("Haber"))

        assertEquals("القنوات الكردية", ar.categoryLabel("Kürtçe TV"))
        assertEquals("قنوات العراق", ar.categoryLabel("Irak TV"))
        assertEquals("رياضة", ar.categoryLabel("Spor"))
        assertEquals("أخبار", ar.categoryLabel("Haber"))
        assertEquals("أطفال", ar.categoryLabel("Çocuk"))

        // Also normalizes English M3U/Xtream group titles into selected language
        assertEquals("Spor", tr.categoryLabel("Sports"))
        assertEquals("رياضة", ar.categoryLabel("Sports"))
        assertEquals("Iraq TV", en.categoryLabel("Iraq"))
        assertEquals("Custom VIP 4K", en.categoryLabel("Custom VIP 4K"))

        assertEquals("KHALID NAJEM SLEVANAY", en.developerName)
        assertEquals("KHALID NAJEM SLEVANAY", tr.developerName)
        assertEquals("خالد نجم سليفانى", ku.developerName)
        assertEquals("خالد نجم سليفانى", ckb.developerName)
        assertEquals("خالد نجم سليفانى", ar.developerName)

        listOf(en, ku, ckb, tr, ar).forEach { s ->
            assertTrue(s.updateApp.isNotBlank())
            assertTrue(s.updateChannelName.isNotBlank())
            assertTrue(s.updateChannelDesc.isNotBlank())
            assertTrue(s.updateAvailableTitle.isNotBlank())
            assertTrue(s.updateAvailableBody.isNotBlank())
            assertTrue(s.updateNow.isNotBlank())
            assertTrue(s.updateLater.isNotBlank())
            assertTrue(s.updateUpToDate.isNotBlank())
            assertTrue(s.currentVersionLabel.isNotBlank())
            assertTrue(s.newVersionLabel.isNotBlank())
            assertTrue(s.publishUpdateTitle.isNotBlank())
            assertTrue(s.publishUpdateDesc.isNotBlank())
            assertTrue(s.publishUpdateBtn.isNotBlank())
            assertTrue(s.publishingUpdate.isNotBlank())
            assertTrue(s.publishUpdateSuccess.isNotBlank())
            assertTrue(s.versionCodeLabel.isNotBlank())
            assertTrue(s.versionNameLabel.isNotBlank())
            assertTrue(s.downloadUrlLabel.isNotBlank())
            assertTrue(s.releaseNotesLabel.isNotBlank())
            assertTrue(s.forceUpdateLabel.isNotBlank())
            assertTrue(s.installsLabel.isNotBlank())
            assertTrue(s.developedByLabel.isNotBlank())
            assertTrue(s.cleanDeadChannels.isNotBlank())
            assertTrue(s.cleaningChannels.isNotBlank())
            assertTrue(s.deleteChannel.isNotBlank())
            assertTrue(s.allChannelsWorking.isNotBlank())
            assertTrue(s.removedDeadSuffix.isNotBlank())
            assertTrue(s.offlineError.isNotBlank())
        }
    }

    @Test
    fun appLang_resolvesSystemLocaleAndCodeOverridesCorrectly() {
        assertEquals(AppLang.TR, AppLang.fromSystemLocale(Locale.forLanguageTag("tr")))
        assertEquals(AppLang.AR, AppLang.fromSystemLocale(Locale.forLanguageTag("ar")))
        assertEquals(AppLang.KU, AppLang.fromSystemLocale(Locale.forLanguageTag("ku")))
        assertEquals(AppLang.KU, AppLang.fromSystemLocale(Locale.forLanguageTag("kmr")))
        assertEquals(AppLang.CKB, AppLang.fromSystemLocale(Locale.forLanguageTag("ckb")))
        assertEquals(AppLang.CKB, AppLang.fromSystemLocale(Locale.forLanguageTag("sdh")))
        assertEquals(AppLang.EN, AppLang.fromSystemLocale(Locale.ENGLISH))
        assertEquals(AppLang.EN, AppLang.fromSystemLocale(Locale.GERMAN))

        assertEquals(AppLang.TR, AppLang.fromCodeOrSystem(null, Locale.forLanguageTag("tr")))
        assertEquals(AppLang.CKB, AppLang.fromCodeOrSystem("", Locale.forLanguageTag("ckb")))
        assertEquals(AppLang.EN, AppLang.fromCodeOrSystem("en", Locale.forLanguageTag("tr")))
        assertEquals(AppLang.AR, AppLang.fromCodeOrSystem("ar", Locale.forLanguageTag("en")))
    }

    @Test
    fun appRelease_checksVersionAndBuildsRulesCompliantPublishPayload() {
        val release = AppRelease(
            latestVersionCode = 5,
            latestVersionName = "2.0",
            downloadUrl = "https://t.me/slvytv",
            releaseNotes = "Bug fixes",
            forceUpdate = true,
            updatedByUid = "admin_uid",
            updatedAtMillis = 1_700_000_000_000L
        )
        assertTrue(release.isNewerThan(4))
        assertFalse(release.isNewerThan(5))
        assertFalse(release.isNewerThan(6))

        val payload = AppReleaseRepository.buildPublishPayload(
            versionCode = 5,
            versionName = " 2.0 ",
            downloadUrl = "ftp://invalid.example.com/app.apk",
            releaseNotes = " Bug fixes ",
            forceUpdate = true,
            uid = "admin_uid"
        )
        assertEquals(5, payload["latestVersionCode"])
        assertEquals("2.0", payload["latestVersionName"])
        assertEquals(AppReleaseRepository.DEFAULT_UPDATE_URL, payload["downloadUrl"])
        assertEquals("Bug fixes", payload["releaseNotes"])
        assertEquals(true, payload["forceUpdate"])
        assertEquals("admin_uid", payload["updatedByUid"])
        assertTrue(payload["updatedAt"] is FieldValue)

        assertEquals(
            4,
            AppReleaseRepository.suggestedBroadcastVersionCode(
                currentVersionCode = 3,
                remoteVersionCode = null
            )
        )
        assertEquals(
            5,
            AppReleaseRepository.suggestedBroadcastVersionCode(
                currentVersionCode = 3,
                remoteVersionCode = 4
            )
        )

        assertFalse(
            AppReleaseRepository.shouldAutoSyncAdminBuild(
                currentVersionCode = 3,
                lookup = ReleaseLookupResult.Error
            )
        )
        assertTrue(
            AppReleaseRepository.shouldAutoSyncAdminBuild(
                currentVersionCode = 3,
                lookup = ReleaseLookupResult.Loaded(null)
            )
        )
        assertTrue(
            AppReleaseRepository.shouldAutoSyncAdminBuild(
                currentVersionCode = 3,
                lookup = ReleaseLookupResult.Loaded(release.copy(latestVersionCode = 2))
            )
        )
        assertFalse(
            AppReleaseRepository.shouldAutoSyncAdminBuild(
                currentVersionCode = 3,
                lookup = ReleaseLookupResult.Loaded(release.copy(latestVersionCode = 3))
            )
        )
        assertFalse(
            AppReleaseRepository.shouldAutoSyncAdminBuild(
                currentVersionCode = 3,
                lookup = ReleaseLookupResult.Loaded(release.copy(latestVersionCode = 5))
            )
        )
    }

    @Test
    fun m3uParser_filterOutDeadServersDropsDeadChannelsAndPreservesWorkingBackups() {
        val ch1 = Channel(
            id = "ch_1",
            channelNumber = 1,
            name = "Dead Channel",
            category = "Haber",
            streamUrl = "https://dead.example.com/1.m3u8"
        )
        val ch2 = Channel(
            id = "ch_2",
            channelNumber = 2,
            name = "Failover Channel",
            category = "Spor",
            streamUrl = "https://dead.example.com/primary.m3u8",
            streamUrls = listOf(
                "https://dead.example.com/primary.m3u8",
                "https://live.example.com/backup.m3u8"
            )
        )
        val ch3 = Channel(
            id = "ch_3",
            channelNumber = 3,
            name = "Healthy Channel",
            category = "Kürtçe TV",
            streamUrl = "https://live.example.com/healthy.m3u8"
        )

        val filtered = M3uParser.filterOutDeadServers(
            channels = listOf(ch1, ch2, ch3),
            deadUrls = setOf(
                "https://dead.example.com/1.m3u8",
                "https://dead.example.com/primary.m3u8"
            ),
            startingChannelNumber = 1
        )

        assertEquals(2, filtered.size)
        assertEquals("Failover Channel", filtered[0].name)
        assertEquals(1, filtered[0].channelNumber)
        assertEquals("https://live.example.com/backup.m3u8", filtered[0].streamUrl)
        assertEquals(1, filtered[0].serverCount)
        assertEquals("Healthy Channel", filtered[1].name)
        assertEquals(2, filtered[1].channelNumber)
    }

    @Test
    fun m3uParser_toM3uPlaylist_serializesAllSeedChannelsAndBackupsCleanly() {
        val m3u = M3uParser.toM3uPlaylist(SeedChannels.defaultChannels, includeBackupServers = true)
        assertTrue(m3u.startsWith("#EXTM3U\n"))
        assertTrue(m3u.contains("https://live.rudaw.net/hls/rudaw-tv/master.m3u8"))
        assertTrue(m3u.contains("https://lbgo.bozztv.com/ssh101/live/stv-oremar/playlist.m3u8"))
        assertFalse(m3u.contains("alwan", ignoreCase = true))

        val reparsed = M3uParser.parse(m3u, startingChannelNumber = 1)
        assertTrue(reparsed.size >= SeedChannels.defaultChannels.size)
    }
}
