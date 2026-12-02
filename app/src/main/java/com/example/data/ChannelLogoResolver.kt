package com.example.data

import com.example.data.model.Channel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.util.concurrent.TimeUnit

class ChannelLogoResolver(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {
    @Volatile
    private var cachedIndex: Map<String, String> = emptyMap()

    @Volatile
    private var lastFetchedAtMs: Long = 0L

    private val logoSourcesM3u = listOf(
        "https://iptv-org.github.io/iptv/languages/kur.m3u",
        "https://iptv-org.github.io/iptv/countries/iq.m3u",
        "https://iptv-org.github.io/iptv/countries/tr.m3u",
        "https://iptv-org.github.io/iptv/countries/il.m3u",
        "https://iptv-org.github.io/iptv/languages/ara.m3u",
        "https://iptv-org.github.io/iptv/countries/br.m3u",
        "https://iptv-org.github.io/iptv/categories/sports.m3u",
        "https://iptv-org.github.io/iptv/countries/us.m3u",
        "https://iptv-org.github.io/iptv/countries/uk.m3u",
        "https://iptv-org.github.io/iptv/categories/kids.m3u",
        "https://iptv-org.github.io/iptv/countries/ru.m3u"
    )

    private val halowRepoApi = "https://api.github.com/repos/HalowTV/Kurdish-Logo/contents"

    suspend fun enrichChannels(
        channels: List<Channel>,
        forceRefresh: Boolean = false
    ): List<Channel> = withContext(Dispatchers.IO) {
        if (channels.isEmpty()) return@withContext channels
        val remoteIndex = loadLogoIndex(forceRefresh = forceRefresh)
        val combinedIndex = LinkedHashMap<String, String>(remoteIndex.size + 512).apply {
            putAll(remoteIndex)
            channels.forEach { ch ->
                val existingLogo = ch.logoUrl?.trim()?.takeIf { it.isNotBlank() && !isSvgUrl(it) }
                if (existingLogo != null) {
                    val key = M3uParser.normalizeChannelMergeKey(ch.name)
                    if (key.isNotEmpty()) putIfAbsent(key, existingLogo)
                    val unnumbered = stripLeadingChannelNumber(ch.name)
                    if (unnumbered != null) {
                        val strippedKey = M3uParser.normalizeChannelMergeKey(unnumbered)
                        if (strippedKey.isNotEmpty()) putIfAbsent(strippedKey, existingLogo)
                    }
                }
            }
        }
        channels.map { ch ->
            val current = ch.logoUrl?.trim()?.takeIf { it.isNotBlank() && !isSvgUrl(it) }
            val resolved = findLogoForName(ch.name, combinedIndex)
            val chosen = if (forceRefresh) {
                resolved ?: current
            } else {
                current ?: resolved
            }
            if (chosen != ch.logoUrl) {
                ch.copy(logoUrl = chosen)
            } else {
                ch
            }
        }
    }

    suspend fun loadLogoIndex(forceRefresh: Boolean = false): Map<String, String> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (!forceRefresh && cachedIndex.isNotEmpty() && (now - lastFetchedAtMs) < 15 * 60 * 1000L) {
            return@withContext cachedIndex
        }

        val combined = LinkedHashMap<String, String>(2048)
        combined.putAll(curatedInternetLogos)

        coroutineScope {
            val m3uMaps = logoSourcesM3u.map { url ->
                async { fetchLogosFromM3u(url) }
            }
            val halowJob = async { fetchLogosFromHalowRepo() }

            m3uMaps.awaitAll().forEach { map ->
                map.forEach { (k, v) -> combined.putIfAbsent(k, v) }
            }
            halowJob.await().forEach { (k, v) -> combined.putIfAbsent(k, v) }
        }

        cachedIndex = combined
        lastFetchedAtMs = now
        combined
    }

    private fun fetchLogosFromM3u(url: String): Map<String, String> {
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "*/*")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyMap()
                val text = resp.body?.string().orEmpty()
                parseLogosFromM3uText(text)
            }
        }.getOrDefault(emptyMap())
    }

    private fun fetchLogosFromHalowRepo(): Map<String, String> {
        return runCatching {
            val req = Request.Builder()
                .url(halowRepoApi)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/vnd.github+json")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyMap()
                val arr = JSONArray(resp.body?.string().orEmpty())
                val out = LinkedHashMap<String, String>(arr.length())
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val fileName = obj.optString("name").trim()
                    val dlUrl = obj.optString("download_url").trim()
                    if (!fileName.lowercase().endsWith(".png") &&
                        !fileName.lowercase().endsWith(".jpg") &&
                        !fileName.lowercase().endsWith(".jpeg") &&
                        !fileName.lowercase().endsWith(".webp")
                    ) {
                        continue
                    }
                    if (!M3uParser.isValidStreamUrl(dlUrl)) continue
                    val baseName = fileName.substringBeforeLast('.')
                    val key = M3uParser.normalizeChannelMergeKey(baseName)
                    if (key.isNotEmpty()) {
                        out.putIfAbsent(key, dlUrl)
                    }
                }
                out
            }
        }.getOrDefault(emptyMap())
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

        private val tvgLogoRegex = Regex("""tvg-logo="([^"]{1,600})"""")
        private val tvgNameRegex = Regex("""tvg-name="([^"]*)"""")
        private val leadingChannelNumberRegex = Regex("""^\d{1,5}[\s.\-:|]+""")

        private fun stripLeadingChannelNumber(name: String): String? {
            val stripped = leadingChannelNumberRegex.replace(name.trim(), "").trim()
            return stripped.takeIf { it.isNotEmpty() && it != name.trim() }
        }

        fun isSvgUrl(url: String): Boolean {
            val lower = url.lowercase()
            return lower.endsWith(".svg") || ".svg?" in lower || ".svg/revision" in lower
        }

        fun parseLogosFromM3uText(content: String): Map<String, String> {
            val out = LinkedHashMap<String, String>(512)
            content.lineSequence().forEach { raw ->
                val line = raw.trim()
                if (!line.startsWith("#EXTINF:", ignoreCase = true)) return@forEach
                if (line.contains("data:image", ignoreCase = true)) return@forEach
                val logo = tvgLogoRegex.find(line)?.groupValues?.getOrNull(1)?.trim()
                    ?.let { M3uParser.sanitizeStreamUrl(it) }
                    ?.takeIf { M3uParser.isValidStreamUrl(it) && !isSvgUrl(it) }
                    ?: return@forEach
                val title = line.substringAfterLast(',', "").trim().takeIf { it.isNotEmpty() }
                val tvgName = tvgNameRegex.find(line)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
                listOfNotNull(title, tvgName).forEach { candidateName ->
                    val key = M3uParser.normalizeChannelMergeKey(candidateName)
                    if (key.isNotEmpty()) {
                        out.putIfAbsent(key, logo)
                    }
                    stripLeadingChannelNumber(candidateName)?.let { stripped ->
                        val strippedKey = M3uParser.normalizeChannelMergeKey(stripped)
                        if (strippedKey.isNotEmpty()) {
                            out.putIfAbsent(strippedKey, logo)
                        }
                    }
                }
            }
            return out
        }

        fun findLogoForName(name: String, index: Map<String, String>): String? {
            val key = M3uParser.normalizeChannelMergeKey(name)
            if (key.isEmpty()) return null
            if (key == "sport54k" || (key == "sport5" && name.contains("4k", ignoreCase = true))) {
                index["5sport4k"]?.let { return it }
                curatedInternetLogos["5sport4k"]?.let { return it }
            }
            index[key]?.let { return it }
            curatedInternetLogos[key]?.let { return it }

            stripLeadingChannelNumber(name)?.let { unnumbered ->
                val strippedKey = M3uParser.normalizeChannelMergeKey(unnumbered)
                if (strippedKey.isNotEmpty()) {
                    index[strippedKey]?.let { return it }
                    curatedInternetLogos[strippedKey]?.let { return it }
                }
            }

            // Handle common aliases (e.g. Sport 5 -> 5Sport, ONE 1 -> One, Netflix variants)
            val alias = when {
                key == "sport5" -> "5sport"
                key == "sport5plus" -> "5plus"
                key == "sport5stars" || key == "sport5starz" -> "5stars"
                key == "sport5gold" -> "5gold"
                key == "sport5live" -> "5live"
                key == "sport5max" -> "5max"
                key == "one1" -> "one"
                key == "one2" -> "one2"
                key == "qatartv2" -> "qatar2"
                key == "zarok" || key == "zaroktvsorani" || key == "zaroktvkurmanji" -> "zaroksorani"
                key.startsWith("netflix") -> "netflix"
                key == "alarabianews" || key == "alaraby" -> "alarabytv"
                key == "trtnewshaber" -> "trthaber"
                key == "trtmusic" -> "trtmuzik"
                key == "trtarabic" -> "trtarabi"
                key == "skynews" -> "skynewsarabia"
                key == "academyamozhgari" -> "amozhgary"
                key == "imkquran" -> "imk"
                key == "ksaquranradio" -> "ahlualqurantv"
                key == "avafamily" -> "ava"
                key == "gewherkids" -> "gewher"
                key == "sharqia" -> "alsharqiya"
                key == "sharqianews" -> "alsharqiyanews"
                key == "natgeo" -> "nationalgeographic"
                key == "espn1" -> "espn"
                key == "bandsport" -> "bandsports"
                key == "nsport" -> "nsports"
                key == "xsport" -> "xsports"
                key == "mediahaber" -> "medyahaber"
                key == "babagugur" -> "babagurgur"
                "mrbean" in key -> "mrbeanliveaction"
                "pbskids" in key -> "pbskidsalaska"
                "quran" in key || "quarn" in key || "surah" in key || "sura" in key -> "ahlualqurantv"
                else -> null
            }
            if (alias != null) {
                index[alias]?.let { return it }
                curatedInternetLogos[alias]?.let { return it }
            }
            return null
        }

        val curatedInternetLogos: Map<String, String> = mapOf(
            "rudaw" to "https://i.imgur.com/Zo3IWOn.png",
            "kurdsat" to "https://i.imgur.com/UAbSwYA.png",
            "kurdsatnews" to "https://i.imgur.com/F3XRwkt.png",
            "channel8" to "https://upload.wikimedia.org/wikipedia/commons/thumb/4/40/Channel8corp.png/960px-Channel8corp.png",
            "zaroksorani" to "https://i.imgur.com/o0eevnb.png",
            "zarokkurmanji" to "https://i.imgur.com/o0eevnb.png",
            "zagros24" to "https://i.imgur.com/9Mspf32.png",
            "nuce" to "https://yt3.googleusercontent.com/aOl6PGN84oiR4j0oaQh3_DV7Kb4pj6LrGLI1T3BlHmf-OCYZ1mj_KCNejmSrRi_eRMNHGqcONNk=s900-c-k-c0x00ffffff-no-rj",
            "ava" to "https://github.com/user-attachments/assets/a9259f18-b9f2-4aa0-86f0-8fba1f343e69",
            "avafamily" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/ava.png",
            "welat" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/wellat.jpg",
            "payam" to "https://i.imgur.com/qySEibb.png",
            "gkkurdistan" to "https://i.imgur.com/wOzNvyd.png",
            "gkplus" to "https://i.imgur.com/wOzNvyd.png",
            "kurdistan24" to "https://i.imgur.com/9QWs2ms.png",
            "kurdchannel" to "https://i.imgur.com/xPwzad9.png",
            "sterk" to "https://i.imgur.com/bIheNAI.png",
            "komala" to "https://i.imgur.com/D6KBLB8.png",
            "trtkurdi" to "https://upload.wikimedia.org/wikipedia/commons/thumb/7/79/TRT_Kurd%C3%AE_logo.svg/960px-TRT_Kurd%C3%AE_logo.svg.png",
            "avar" to "https://i.imgur.com/JazFBkW.jpeg",
            "afarin" to "https://i.imgur.com/6MnXD7g.png",
            "aliraqiakurdish" to "https://gateway.esite-lab.com/file-storage/api/v1/public/uploads/2025/3/8/7a8a2548d8e5850e87066d2e573796189.png",
            "rojava" to "https://i.imgur.com/42noysO.png",
            "cira" to "https://i.imgur.com/YFnmSLW.png",
            "waar" to "https://i.imgur.com/rK0y02d.png",
            "medmuzik" to "https://i.imgur.com/gtUFmCD.png",
            "kirkuk" to "https://i.imgur.com/SPslJS4.png",
            "shar" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/shartv.jpg",
            "4kurd" to "https://www.lyngsat.com/logo/tv/num/4kurd-fr.png",
            "jin" to "https://i.imgur.com/37ajg2j.png",
            "rehber" to "https://i.imgur.com/fpkaw78.png",
            "gewher" to "https://yt3.googleusercontent.com/NxtuERkrUQZUGN9LonfXrLU8-L_MP6TJPXhYH8c32si7YVqhoCArxR2hackzbpPrzmP2291D0g=s900-c-k-c0x00ffffff-no-rj",
            "gewherkids" to "https://yt3.googleusercontent.com/NxtuERkrUQZUGN9LonfXrLU8-L_MP6TJPXhYH8c32si7YVqhoCArxR2hackzbpPrzmP2291D0g=s900-c-k-c0x00ffffff-no-rj",
            "zoomoo" to "https://i.imgur.com/ciTJrnl.png",
            "ryanandfriends" to "https://i.imgur.com/jcIprmt.png",
            "abckids" to "https://upload.wikimedia.org/wikipedia/commons/0/05/ABC_Kids_%282020%29.png",
            "babyshark" to "https://i.imgur.com/SbBKr8L.png",
            "marayakids" to "https://shahid.mbc.net/mediaObject/d089a559-4f41-4def-a786-f98fcfbf0464?height=auto&width=288&croppingPoint=&version=1&type=png",
            "amozhgary" to "https://i.imgur.com/sseqFsO.png",
            "imk" to "https://yt3.googleusercontent.com/koPZ321EitYFa3saq6o-JvqIQBLI490ype_7MVCSeN3U1zkCfy4D10jI8vLaTftdNAU4U1mTb3w=s900-c-k-c0x00ffffff-no-rj",
            "mihrabfm" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/mihrab.png",
            "ahlualqurantv" to "https://i.imgur.com/lNifBER.png",
            "qatar" to "https://i.imgur.com/N5RB4sp.png",
            "qatar2" to "https://i.imgur.com/iWJxDUm.png",
            "watan" to "https://i.imgur.com/pZyKaUH.png",
            "alsharqiya" to "https://i.imgur.com/mJIG5IV.png",
            "alghad" to "https://i.imgur.com/ga6NXb9.png",
            "alsharqiyanews" to "https://i.imgur.com/PeAcXB9.png",
            "aljazeera" to "https://dtil.tmsimg.com/assets/s159135_ld_h15_aa.png?lock=720x540",
            "alarabytv" to "https://i.imgur.com/YMqWEe4.png",
            "mbc1" to "https://i.imgur.com/CiA3plN.png",
            "mbc3" to "https://i.imgur.com/PVt8OPN.png",
            "mbc4" to "https://i.imgur.com/BcXASJp.png",
            "mbc5" to "https://i.imgur.com/fRWaDyF.png",
            "mbcdrama" to "https://i.imgur.com/g5PWnqp.png",
            "mbcbollywood" to "https://i.imgur.com/TTAGFHG.png",
            "trt1" to "https://upload.wikimedia.org/wikipedia/commons/thumb/8/85/TRT_1_logo_%282021-%29.svg/960px-TRT_1_logo_%282021-%29.svg.png",
            "trthaber" to "https://upload.wikimedia.org/wikipedia/commons/thumb/7/72/TRT_Haber_Eyl%C3%BCl_2020_Logo.svg/960px-TRT_Haber_Eyl%C3%BCl_2020_Logo.svg.png",
            "trtmuzik" to "https://i.imgur.com/JgUzRH8.png",
            "trtarabi" to "https://i.imgur.com/dEfI2M9.png",
            "skynewsarabia" to "https://i.imgur.com/SvjU4h6.png",
            "actionhollywood" to "https://papaji.freetvindia.com/media/action_hollywood_movie.png",
            "netflix" to "https://images.ctfassets.net/4cd45et68cgf/Rx83JoRDMkYNlMC9MKzcB/2b14d5a59fc3937afd3f03191e19502d/Netflix-Symbol.png",
            "iraqianews" to "https://i.imgur.com/feQTXeZ.jpg",
            "nationalgeographic" to "https://upload.wikimedia.org/wikipedia/commons/thumb/f/fc/Natgeologo.svg/960px-Natgeologo.svg.png",
            "5sport" to "https://i.imgur.com/dRVsB89.png",
            "5plus" to "https://i.imgur.com/L3RA9Lv.png",
            "5stars" to "https://i.imgur.com/IQtAKIa.png",
            "5gold" to "https://i.imgur.com/zFLRfXh.png",
            "5live" to "https://i.imgur.com/0yr3yvd.png",
            "5max" to "https://i.postimg.cc/XNmh01pH/5sport-max-il.png",
            "5sport4k" to "https://i.imgur.com/Msfhpqd.png",
            "one" to "https://i.imgur.com/hYrP2P0.png",
            "one2" to "https://i.imgur.com/JQLhYEs.png",
            "xsports" to "https://upload.wikimedia.org/wikipedia/commons/3/3f/Xsports_logo.png",
            "cazetv" to "https://i.imgur.com/oJJ8AAI.png",
            "bandsports" to "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/brazil/band-sports-br.png",
            "nsports" to "https://upload.wikimedia.org/wikipedia/commons/5/54/Logo_NSports_Horizontal.png",
            "tvbrasil" to "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/brazil/tv-brasil-br.png",
            "espn" to "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/united-states/espn-us.png",
            "espn2" to "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/united-states/espn-2-us.png",
            "espn3" to "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/united-states/espn-3-us.png",
            "espn4" to "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/brazil/espn-4-br.png",
            "espn5" to "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/brazil/espn-5-br.png",
            "espn6" to "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/brazil/espn-extra-br.png",
            "foxsport2" to "https://imgx.fubo.tv/station_logos/fs2_c.png",
            // KurdishServer.m3u verified non-SVG online logos
            "medyahaber" to "https://i.imgur.com/l1E2Pha.png",
            "mediahaber" to "https://i.imgur.com/l1E2Pha.png",
            "ronahi" to "https://i.imgur.com/JSvJpD8.png",
            "voadangiamerica" to "https://i.imgur.com/rtRnlqN.png",
            "soranentertainment" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowTV.png",
            "barinquran" to "https://i.ibb.co/qjsV044/IMG-20230628-141804.jpg",
            "barinfamily" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/family.png",
            "newaction" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/action.png",
            "newmovies" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/movies.png",
            "newfamily" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/family.png",
            "barinmovies" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/movies.png",
            "infinity" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowTV.png",
            "ala" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowTV.png",
            "babagurgur" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowTV.png",
            "bask" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/BK4.png",
            "kurd7" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/kurdstan-tv.png",
            "zaytoun" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowTV.png",
            "zaytounsport" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowSportHD.png",
            "zaytounsportv1" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/HalowSportHD.png",
            "kurdmax" to "https://i.imgur.com/MAhJkK9.png",
            // Authentic radio station logos (stations without logos fall back to app logo in UI)
            "artaradio" to "https://i.imgur.com/mjQptpc.png",
            "radyorojava" to "https://i.imgur.com/42noysO.png",
            "dangigalikurdistan" to "https://raw.githubusercontent.com/HalowTV/Kurdish-Logo/main/GKkurdistan.png",
            "sumerfm" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQGQcxbpb0-5syrE1McPWbdyawNc7dNQtdIuVsJ1zAa-g&s=10",
            "rudawfm" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRwV0JqskV0LlPsKIRh4Mr6vpM-BFgTXvb-txHamHYrTQ&s",
            // Kids World online logos (verified non-SVG PNGs)
            "mrbeanliveaction" to "https://d2yv6y0n3qsl5c.cloudfront.net/MBEANP/MrBeanLiveAction-LG_LOGO_800x200.png",
            "mrbeananime" to "https://d2yv6y0n3qsl5c.cloudfront.net/MBEANP/MrBeanLiveAction-LG_LOGO_800x200.png",
            "bolajon" to "https://i.imgur.com/s7o0ifu.png",
            "diostevekids" to "https://i.imgur.com/GnZicVH.png",
            "duck" to "https://i.imgur.com/gRFQ35W.png",
            "duckkids" to "https://i.imgur.com/gRFQ35W.png",
            "luniortv" to "https://i.imgur.com/FBOJnfT.png",
            "lunior" to "https://i.imgur.com/FBOJnfT.png",
            "japanim" to "https://static-cdn.jtvnw.net/jtv_user_pictures/6b97e19f-4243-4d48-b794-ff8cf54d795f-profile_image-300x300.png",
            "kartoonchannel" to "https://i.imgur.com/1luzP3T.png",
            "kika" to "https://i.imgur.com/vZdNp5S.png",
            "knowledgenetwork" to "https://i.imgur.com/VfofmZZ.png",
            "kuriakoskids" to "https://i.imgur.com/SRX6EPY.png",
            "legochannel" to "https://i.imgur.com/xePwW13.png",
            "moonbugkids" to "https://i.imgur.com/vZHtxQb.png",
            "pbskidsalaska" to "https://i.imgur.com/ambc9le.png",
            "pbskidshawaii" to "https://i.imgur.com/ambc9le.png",
            "pbskidsmountain" to "https://i.imgur.com/ambc9le.png",
            "pbskidspacific" to "https://i.imgur.com/ambc9le.png",
            "persianajunior" to "https://i.imgur.com/zeKHZYG.png",
            "tinypop" to "https://i.imgur.com/zCTf71x.png",
            "thepetcollectiveaustralia" to "https://i.imgur.com/yH7n2dF.png",
            "thepetcollectiveaustralia720p" to "https://i.imgur.com/yH7n2dF.png",
            "toongoggles" to "https://i.imgur.com/JMnxswq.png",
            "toongoggles720p" to "https://i.imgur.com/JMnxswq.png",
            "nickelodeon" to "https://i.imgur.com/E84jnP8.png",
            "nickelodeongermany" to "https://i.imgur.com/E84jnP8.png",
            "радостьмоя" to "https://i.imgur.com/B5FA62o.png",
            "солнце" to "https://i.imgur.com/HCefxaK.png",
            "тамыруфа" to "https://i.imgur.com/Ia3acCB.png"
        )
    }
}
