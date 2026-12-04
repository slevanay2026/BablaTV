package com.example.data

import com.example.data.model.Channel
import java.io.BufferedReader
import java.io.StringReader
import java.net.URI
import java.text.Normalizer
import kotlin.math.abs

object M3uParser {
    const val DEFAULT_MAX_ENTRIES = 10_000

    private val groupTitleRegex = Regex("""group-title="([^"]*)"""")
    private val tvgLogoRegex = Regex("""tvg-logo="([^"]{1,600})"""")
    private val tvgNameRegex = Regex("""tvg-name="([^"]*)"""")
    private val resolutionRegex = Regex("""RESOLUTION=\d+x(\d+)""")
    private val leadingRegionPrefixRegex = Regex("""^(?:KU|KRD|AR|TR|EN|IQ|SY|FA|DE|FR|US|UK)\s*[|:/\-]\s*""", RegexOption.IGNORE_CASE)
    private val squareBracketTagRegex = Regex("""\[[^\]]*]""")
    private val parenTagRegex = Regex(
        """\(\s*(?:\d{3,4}p|4k|uhd|fhd|hd|sd|yedek|backup|mirror|alt|main|server\s*\d*|geo[- ]?blocked|not\s*24/7)\s*\)""",
        RegexOption.IGNORE_CASE
    )
    private val combiningMarksRegex = Regex("""\p{M}+""")
    private val separatorRegex = Regex("""[\s\-_•|:/]+""")
    private val trailingNoiseTokens = setOf(
        "hd", "fhd", "uhd", "sd",
        "2160p", "1080p", "720p", "576p", "480p", "360p", "240p",
        "yedek", "backup", "mirror", "alt", "media"
    )
    private val channelAliasMap = mapOf(
        "galikurdistan" to "gkkurdistan",
        "gawharsport" to "gewhersport",
        "zaroksorani" to "zarok",
        "zaroktvsorani" to "zarok",
        "zarokkurmanji" to "zaroktvkurmanji",
        "kidcokids" to "kidco",
        "nucha" to "nuce",
        "walla" to "wala",
        "waarmedia" to "waar",
        "trtnewshaber" to "trthaber",
        "trtmusic" to "trtmuzik",
        "mihrab" to "mihrabfm",
        "alsharqiyanews" to "sharqianews",
        "afarinbaxcha" to "afarin",
        "afarinkids" to "afarin",
        "mediahaber" to "medyahaber",
        "babagugur" to "babagurgur"
    )
    private val curatedCategoryOrder = listOf(
        "Kürtçe TV",
        "Spor",
        "Haber",
        "Çocuk",
        "Sinema & Dizi",
        "Türkçe TV",
        "Irak TV",
        "Arapça TV",
        "Farsça TV",
        "Belgesel & Genel",
        "Kur'an & Din",
        "Radyo",
        "Filmler",
        "Diziler"
    )

    private val badgePalette = longArrayOf(
        0xFFE1262D,
        0xFF1F9D55,
        0xFFF2C14E,
        0xFF2D9CDB,
        0xFF9B51E0,
        0xFFE55934
    )

    fun sanitizeStreamUrl(url: String): String {
        val trimmed = url.trim()
        val schemeIdx = trimmed.indexOf("://")
        if (schemeIdx < 0 || ('[' !in trimmed && ']' !in trimmed)) return trimmed
        val afterScheme = schemeIdx + 3
        val pathStart = trimmed.indexOf('/', afterScheme).let { if (it >= 0) it else trimmed.indexOf('?', afterScheme) }
        if (pathStart < 0) return trimmed
        val head = trimmed.substring(0, pathStart)
        val tail = trimmed.substring(pathStart)
            .replace("[", "%5B")
            .replace("]", "%5D")
        return head + tail
    }

    fun isValidStreamUrl(url: String): Boolean {
        val trimmed = sanitizeStreamUrl(url)
        if (trimmed.length > 2048) return false
        if (!trimmed.startsWith("http://", ignoreCase = true) &&
            !trimmed.startsWith("https://", ignoreCase = true)
        ) {
            return false
        }
        if (trimmed.any { it.isWhitespace() }) return false
        return runCatching {
            val uri = URI(trimmed)
            !uri.host.isNullOrBlank()
        }.getOrDefault(false)
    }

    fun cleanDisplayName(name: String): String {
        val stripped = leadingRegionPrefixRegex.replace(name.trim(), "").trim()
        val cleaned = stripped.trimEnd('.', ' ').trim()
        return cleaned.ifBlank { name.trim() }
    }

    fun parse(
        content: String,
        startingChannelNumber: Int,
        sourceUrl: String? = null,
        sourceLabel: String? = null,
        maxEntries: Int = DEFAULT_MAX_ENTRIES,
        markAsCustom: Boolean = true,
        defaultCategory: String? = null
    ): List<Channel> {
        if (content.isBlank()) return emptyList()
        return BufferedReader(StringReader(content)).use { reader ->
            parseStream(
                reader = reader,
                startingChannelNumber = startingChannelNumber,
                sourceUrl = sourceUrl,
                sourceLabel = sourceLabel,
                maxEntries = maxEntries,
                markAsCustom = markAsCustom,
                defaultCategory = defaultCategory
            )
        }
    }

    /**
     * Memory-efficient streaming parser suitable for multi-thousand-entry M3U files on TV Boxes.
     */
    fun parseStream(
        reader: BufferedReader,
        startingChannelNumber: Int,
        sourceUrl: String? = null,
        sourceLabel: String? = null,
        maxEntries: Int = DEFAULT_MAX_ENTRIES,
        markAsCustom: Boolean = true,
        defaultCategory: String? = null
    ): List<Channel> {
        val result = ArrayList<Channel>(256)
        val seenUrls = HashSet<String>(512)
        val headerLines = ArrayList<String>(16)

        var currentName: String? = null
        var currentGroup: String? = null
        var currentLogo: String? = null
        var nextNumber = startingChannelNumber
        var lineIndex = 0
        var hasExtInf = false

        while (true) {
            val rawLine = reader.readLine() ?: break
            val line = rawLine.trim()
            if (line.isEmpty()) continue

            if (lineIndex < 24) {
                headerLines.add(line)
            }
            lineIndex++

            if (line.startsWith("#EXTINF:", ignoreCase = true)) {
                hasExtInf = true
                currentGroup = groupTitleRegex.find(line)?.groupValues?.getOrNull(1)
                    ?.trim()
                    ?.takeIf {
                        it.isNotEmpty() &&
                            !it.equals("Undefined", ignoreCase = true) &&
                            !it.equals("Uncategorized", ignoreCase = true)
                    }

                // Skip multi-KB embedded base64/data URI logos to preserve SQLite memory & speed
                currentLogo = if (!line.contains("data:image", ignoreCase = true)) {
                    tvgLogoRegex.find(line)?.groupValues?.getOrNull(1)
                        ?.trim()
                        ?.let { sanitizeStreamUrl(it) }
                        ?.takeIf { isValidStreamUrl(it) }
                } else {
                    null
                }

                val tvgName = tvgNameRegex.find(line)?.groupValues?.getOrNull(1)
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
                val titleAfterComma = extractExtInfTitle(line)
                currentName = (titleAfterComma ?: tvgName)?.let { cleanDisplayName(it) }
            } else if (!line.startsWith("#")) {
                val safeUrl = sanitizeStreamUrl(line)
                if (isValidStreamUrl(safeUrl) && seenUrls.add(safeUrl)) {
                    val safeName = currentName ?: "Kanal $nextNumber"
                    val fallbackCat = defaultCategory?.takeIf { it.isNotBlank() } ?: "Özel Listem"
                    val safeCategory = currentGroup ?: fallbackCat
                    val idHash = abs(safeUrl.hashCode())
                    val color = badgePalette[idHash % badgePalette.size]
                    val (contentType, isLive, programLabel) = classifyStream(safeUrl, currentGroup, safeName)

                    result.add(
                        Channel(
                            id = "m3u_$idHash",
                            channelNumber = nextNumber++,
                            name = safeName,
                            category = safeCategory,
                            streamUrl = safeUrl,
                            logoUrl = currentLogo,
                            programTitle = programLabel,
                            badgeColorHex = color,
                            isLive = isLive,
                            contentType = contentType,
                            isCustom = markAsCustom,
                            sourceUrl = sourceUrl
                        )
                    )
                    if (result.size >= maxEntries) {
                        return result
                    }
                }
                currentName = null
                currentGroup = null
                currentLogo = null
            }
        }

        // If no #EXTINF entries were found, check if the fetched document is a direct HLS master/media playlist
        if (!hasExtInf && sourceUrl != null && isValidStreamUrl(sourceUrl)) {
            val headerBlock = headerLines.joinToString("\n")
            val isDirectHlsStream = headerBlock.contains("#EXT-X-STREAM-INF", ignoreCase = true) ||
                headerBlock.contains("#EXT-X-TARGETDURATION", ignoreCase = true) ||
                headerBlock.contains("#EXT-X-MEDIA-SEQUENCE", ignoreCase = true)
            if (isDirectHlsStream) {
                val maxHeight = resolutionRegex.findAll(headerBlock)
                    .mapNotNull { it.groupValues.getOrNull(1)?.toIntOrNull() }
                    .maxOrNull()
                val qualityBadge = when {
                    maxHeight != null && maxHeight >= 2160 -> "4K HLS"
                    maxHeight != null && maxHeight >= 720 -> "${maxHeight}p HLS"
                    else -> "HLS Canlı"
                }
                val derivedName = sourceLabel?.takeIf { it.isNotBlank() } ?: deriveLabelFromUrl(sourceUrl)
                val idHash = abs(sourceUrl.hashCode())
                return listOf(
                    Channel(
                        id = "m3u_$idHash",
                        channelNumber = startingChannelNumber,
                        name = derivedName,
                        category = defaultCategory?.takeIf { it.isNotBlank() } ?: "Özel Listem",
                        streamUrl = sourceUrl,
                        programTitle = "Canlı Yayın • $qualityBadge",
                        badgeColorHex = badgePalette[idHash % badgePalette.size],
                        isLive = true,
                        contentType = Channel.CONTENT_TYPE_LIVE,
                        isCustom = markAsCustom,
                        sourceUrl = sourceUrl
                    )
                )
            }
        }

        return mergeDuplicateChannels(result, startingChannelNumber)
    }

    fun normalizeChannelMergeKey(name: String): String {
        val withoutPrefix = cleanDisplayName(name)
        val withoutBrackets = squareBracketTagRegex.replace(withoutPrefix, " ")
        val withoutParenTags = parenTagRegex.replace(withoutBrackets, " ")
            .replace("+", " plus ")
        val decomposed = Normalizer.normalize(withoutParenTags, Normalizer.Form.NFKD)
        val asciiFolded = combiningMarksRegex.replace(decomposed, "")
            .lowercase()
            .replace('ı', 'i')
            .replace('ł', 'l')
        val tokens = separatorRegex.split(asciiFolded.trim())
            .map { tok -> tok.filter { it.isLetterOrDigit() } }
            .filter { it.isNotEmpty() }
            .map { tok -> if (tok == "sports") "sport" else tok }
            .toMutableList()

        while (tokens.size > 1) {
            val last = tokens.last()
            if (last in trailingNoiseTokens || last == "tv") {
                tokens.removeAt(tokens.lastIndex)
            } else {
                break
            }
        }
        val key = tokens.joinToString("")
        return channelAliasMap[key] ?: key
    }

    fun mergeDuplicateChannels(
        channels: List<Channel>,
        startingChannelNumber: Int = 1
    ): List<Channel> {
        if (channels.isEmpty()) return emptyList()

        val merged = ArrayList<Channel>(channels.size)
        val keyToIndex = HashMap<String, Int>(channels.size)
        val urlToIndex = HashMap<String, Int>(channels.size * 2)
        val seenNonLiveUrls = HashSet<String>(channels.size)

        for (item in channels) {
            if (item.contentType != Channel.CONTENT_TYPE_LIVE) {
                if (seenNonLiveUrls.add(item.streamUrl)) {
                    merged.add(item)
                }
                continue
            }

            val normName = normalizeChannelMergeKey(item.name)
            val mergeKey = if (normName.isNotEmpty()) {
                "${item.contentType}:$normName"
            } else {
                "url:${item.streamUrl}"
            }

            val existingIdx = keyToIndex[mergeKey]
                ?: urlToIndex[item.streamUrl]
            if (existingIdx == null) {
                val uniqueServers = item.availableServers
                merged.add(
                    item.copy(
                        streamUrl = uniqueServers.firstOrNull() ?: item.streamUrl,
                        streamUrls = uniqueServers.ifEmpty { listOf(item.streamUrl) },
                        activeServerIndex = 0
                    )
                )
                val newIdx = merged.lastIndex
                keyToIndex[mergeKey] = newIdx
                merged[newIdx].availableServers.forEach { urlToIndex[it] = newIdx }
            } else {
                val existing = merged[existingIdx]
                val combinedServers = (existing.availableServers + item.availableServers).distinct()
                val preferredLogo = existing.logoUrl?.takeIf { it.isNotBlank() }
                    ?: item.logoUrl?.takeIf { it.isNotBlank() }
                merged[existingIdx] = existing.copy(
                    streamUrls = combinedServers,
                    logoUrl = preferredLogo
                )
                keyToIndex.putIfAbsent(mergeKey, existingIdx)
                combinedServers.forEach { urlToIndex[it] = existingIdx }
            }
        }

        return merged.mapIndexed { idx, ch ->
            ch.copy(channelNumber = startingChannelNumber + idx)
        }
    }

    fun filterOutDeadServers(
        channels: List<Channel>,
        deadUrls: Set<String>,
        startingChannelNumber: Int = 1
    ): List<Channel> {
        if (deadUrls.isEmpty() || channels.isEmpty()) return channels
        val filtered = ArrayList<Channel>(channels.size)
        for (ch in channels) {
            if (ch.streamUrl.isBlank()) {
                filtered.add(ch)
                continue
            }
            val surviving = ch.availableServers.filterNot { it in deadUrls }
            if (surviving.isEmpty()) continue
            val nextActive = ch.activeServerIndex.coerceIn(0, surviving.lastIndex)
            filtered.add(
                if (surviving.size == ch.availableServers.size) {
                    ch
                } else {
                    ch.copy(
                        streamUrl = surviving[nextActive],
                        streamUrls = surviving,
                        activeServerIndex = nextActive
                    )
                }
            )
        }
        return filtered.mapIndexed { idx, ch ->
            ch.copy(channelNumber = startingChannelNumber + idx)
        }
    }

    fun normalizeCuratedCategory(
        rawCategory: String,
        channelName: String = "",
        contentType: String = Channel.CONTENT_TYPE_LIVE
    ): String {
        if (contentType == Channel.CONTENT_TYPE_MOVIE) return "Filmler"
        if (contentType == Channel.CONTENT_TYPE_SERIES) return "Diziler"

        val catLower = rawCategory.trim().lowercase()
        val nameLower = channelName.trim().lowercase()
        val isBein = "bein" in nameLower
        val isBeinCinema = isBein && ("movie" in nameLower || "film" in nameLower || "series" in nameLower || "drama" in nameLower)
        val isBeinKids = isBein && ("kids" in nameLower || "baraem" in nameLower || "jeem" in nameLower)
        val isBeinSport = isBein && !isBeinCinema && !isBeinKids

        val isRadioChannel = (catLower == "radyo" || catLower.contains("radyo") || catLower.contains("radio")) &&
            !nameLower.contains("radio javan") &&
            !nameLower.contains("radyotelekom")

        return when {
            isRadioChannel -> "Radyo"

            isBeinSport ||
                catLower == "spor" || catLower.contains("sport") || catLower.contains("spor") ||
                catLower.contains("football") || catLower.contains("futbol") ||
                nameLower.contains("sport") || nameLower.contains("spor") ||
                nameLower.contains("varzesh") || nameLower.contains("alkass") ||
                nameLower.contains("ssc ") || nameLower.startsWith("ssc") ||
                nameLower.contains("dazn") || nameLower == "one 1" || nameLower == "one 2" -> "Spor"

            isBeinKids ||
                catLower == "çocuk" || catLower == "cocuk" || catLower.contains("çocuk") ||
                catLower.contains("cocuk") || catLower.contains("kid") ||
                catLower.contains("child") || catLower.contains("animation") ||
                catLower.contains("cartoon") || catLower.contains("çizgi") ||
                nameLower.contains("zarok") || nameLower.contains("afarin") ||
                nameLower.contains("kidco") || nameLower.contains("minika") ||
                nameLower.contains("zoomoo") || nameLower.contains("baby shark") ||
                nameLower.contains("duck") || nameLower.contains("maraya kids") ||
                nameLower.contains("netflix kids") || nameLower.contains("mbc 3") ||
                nameLower.contains("mbc3") || nameLower.contains("gewher kids") ||
                nameLower.contains("spacetoon") || nameLower.contains("cartoon") -> "Çocuk"

            catLower == "kur'an & din" || catLower.contains("quran") || catLower.contains("kuran") ||
                catLower.contains("kur'an") || catLower.contains("quarn") || catLower.contains("relig") ||
                catLower.contains("islam") || catLower.contains("diyanet") ||
                nameLower.contains("quran") || nameLower.contains("quarn") || nameLower.contains("mihrab") ||
                nameLower.contains("amozhgary") || nameLower.contains("diyanet") ||
                nameLower.contains("iqra") || nameLower.contains("sunnah") ||
                nameLower.contains("imk quran") || nameLower.contains("bask") ||
                nameLower.contains("barin quran") -> "Kur'an & Din"

            isBeinCinema ||
                catLower == "sinema & dizi" || catLower.contains("sinema") ||
                catLower.contains("movie") || catLower.contains("cinema") ||
                catLower.contains("film") || catLower.contains("drama") ||
                nameLower.contains("cinema") || nameLower.contains("movie") ||
                nameLower.contains("drama") || nameLower.contains("bollywood") ||
                nameLower.contains("bbc first") || nameLower.contains("afra film") ||
                nameLower.contains("cafe film") ||
                (nameLower.contains("netflix") && !nameLower.contains("kids")) -> "Sinema & Dizi"

            catLower == "haber" || catLower.contains("haber") || catLower.contains("news") ||
                nameLower.contains("haber") || nameLower.contains("news") ||
                nameLower.contains("alghad") || nameLower.contains("aljazeera") ||
                nameLower.contains("al jazeera") || nameLower.contains("alarabiya") ||
                nameLower.contains("al arabiya") || nameLower.contains("hadath") ||
                nameLower.contains("bbc arabic") || nameLower == "cnn" ||
                nameLower.startsWith("dw ") || nameLower.contains("france 24") ||
                nameLower.contains("rt arabic") || nameLower.contains("kurdistan 24") ||
                nameLower.contains("halk tv") || nameLower.startsWith("ntv") ||
                nameLower.contains("iran international") || nameLower.contains("voa persian") -> "Haber"

            catLower == "belgesel & genel" || catLower.contains("belgesel") ||
                catLower.contains("documentary") || catLower.contains("docu") ||
                catLower.contains("science") || catLower.contains("nature") ||
                catLower.contains("history") || catLower.contains("wildlife") ||
                catLower.contains("/ general") ||
                nameLower.contains("documentary") || nameLower.contains("docu") ||
                nameLower.contains("nat geo") || nameLower.contains("national geo") ||
                nameLower.contains("alsharq discovery") || nameLower.contains("animal box") ||
                nameLower.contains("adventure earth") || nameLower.contains("bbc earth") ||
                nameLower.contains("wild") -> "Belgesel & Genel"

            catLower == "türkçe tv" || catLower.contains("türkçe") ||
                catLower.contains("turkce") || catLower.contains("turkish") -> "Türkçe TV"

            catLower == "irak tv" || catLower.contains("irak") ||
                catLower.contains("iraq") -> "Irak TV"

            catLower == "arapça tv" || catLower.contains("arapça") ||
                catLower.contains("arapca") || catLower.contains("arabic") -> "Arapça TV"

            catLower == "farsça tv" || catLower.contains("farsça") ||
                catLower.contains("farsca") || catLower.contains("persian") ||
                catLower.contains("farsi") || nameLower.contains("radio javan") -> "Farsça TV"

            else -> "Kürtçe TV"
        }
    }

    fun organizeChannelsByCategory(
        channels: List<Channel>,
        startingChannelNumber: Int = 1
    ): List<Channel> {
        if (channels.isEmpty()) return emptyList()
        val orderLookup = curatedCategoryOrder.withIndex().associate { it.value to it.index }
        val normalized = channels.map { ch ->
            val cleanCat = normalizeCuratedCategory(ch.category, ch.name, ch.contentType)
            if (cleanCat != ch.category) ch.copy(category = cleanCat) else ch
        }
        val sorted = normalized.sortedWith(
            compareBy<Channel>(
                { orderLookup[it.category] ?: Int.MAX_VALUE },
                { it.category.lowercase() }
            )
        )
        return sorted.mapIndexed { idx, ch ->
            ch.copy(channelNumber = startingChannelNumber + idx)
        }
    }

    /**
     * Extracts the display title after the first unquoted comma in an #EXTINF line
     * so titles containing commas (e.g. "10,000 BC (2008)") are preserved intact.
     */
    private fun extractExtInfTitle(line: String): String? {
        var inQuotes = false
        for (i in line.indices) {
            val ch = line[i]
            if (ch == '"') {
                inQuotes = !inQuotes
            } else if (ch == ',' && !inQuotes) {
                return if (i < line.lastIndex) {
                    line.substring(i + 1).trim().takeIf { it.isNotEmpty() }
                } else {
                    null
                }
            }
        }
        return null
    }

    private fun classifyStream(
        url: String,
        groupTitle: String? = null,
        channelName: String? = null
    ): Triple<String, Boolean, String> {
        val lower = url.lowercase()
        val groupLower = groupTitle?.trim()?.lowercase().orEmpty()
        val nameLower = channelName?.trim()?.lowercase().orEmpty()
        val isRadioException = nameLower.contains("radio javan") || nameLower.contains("radyotelekom")
        return when {
            groupLower.startsWith("movies") || groupLower.contains("/ movie") ||
                groupLower == "film" || groupLower.endsWith("/ film") ||
                lower.contains("/movie/") -> Triple(
                Channel.CONTENT_TYPE_MOVIE,
                false,
                "Film • VOD"
            )
            groupLower.startsWith("series") || groupLower.contains("/ series") ||
                lower.contains("/series/") -> Triple(
                Channel.CONTENT_TYPE_SERIES,
                false,
                "Dizi • VOD"
            )
            ((groupLower.startsWith("radio") || groupLower.contains("/ radio")) && !isRadioException) ||
                lower.endsWith(".mp3") || lower.endsWith(".aac") || lower.endsWith(".ogg") -> Triple(
                Channel.CONTENT_TYPE_LIVE,
                true,
                "Radyo • Canlı"
            )
            lower.contains("/live/") || lower.endsWith(".m3u8") || lower.contains(".m3u8?") -> Triple(
                Channel.CONTENT_TYPE_LIVE,
                true,
                "Canlı Yayın • HD"
            )
            lower.endsWith(".mkv") || lower.endsWith(".mp4") || lower.endsWith(".avi") -> Triple(
                Channel.CONTENT_TYPE_MOVIE,
                false,
                "Video • VOD"
            )
            else -> Triple(
                Channel.CONTENT_TYPE_LIVE,
                true,
                "Canlı Akış • M3U"
            )
        }
    }

    fun toM3uPlaylist(
        channels: List<Channel>,
        includeBackupServers: Boolean = true
    ): String {
        val sb = StringBuilder(channels.size * 160)
        sb.append("#EXTM3U\n")
        for (channel in channels) {
            val servers = if (includeBackupServers) {
                channel.availableServers
            } else {
                listOf(channel.streamUrl.trim()).filter { it.isNotEmpty() }
            }
            if (servers.isEmpty()) continue
            val safeId = channel.id.replace("\"", "").replace('\n', ' ').replace('\r', ' ').trim()
            val safeCategory = channel.category.replace("\"", "'").replace('\n', ' ').replace('\r', ' ').trim()
            val safeLogo = channel.logoUrl
                ?.replace("\"", "")
                ?.replace('\n', ' ')
                ?.replace('\r', ' ')
                ?.trim()
                ?.takeIf { it.isNotEmpty() }

            servers.forEachIndexed { idx, rawUrl ->
                val cleanUrl = sanitizeStreamUrl(rawUrl)
                if (!isValidStreamUrl(cleanUrl)) return@forEachIndexed
                val baseName = channel.name.replace("\"", "'").replace('\n', ' ').replace('\r', ' ').trim()
                val displayName = if (idx == 0) baseName else "$baseName (Yedek ${idx + 1})"
                sb.append("#EXTINF:-1")
                if (safeId.isNotEmpty()) sb.append(" tvg-id=\"").append(safeId).append('"')
                sb.append(" tvg-name=\"").append(displayName).append('"')
                if (safeLogo != null) sb.append(" tvg-logo=\"").append(safeLogo).append('"')
                if (safeCategory.isNotEmpty()) sb.append(" group-title=\"").append(safeCategory).append('"')
                sb.append(',').append(displayName).append('\n')
                sb.append(cleanUrl).append('\n')
            }
        }
        return sb.toString()
    }

    fun deriveLabelFromUrl(url: String): String {
        return runCatching {
            val uri = URI(url)
            val host = uri.host?.removePrefix("www.") ?: "M3U8 Liste"
            val lastSeg = uri.path
                ?.substringAfterLast('/')
                ?.substringBeforeLast('.')
                ?.takeIf { it.isNotBlank() && it.length <= 24 }
            if (lastSeg != null) "$host • $lastSeg" else host
        }.getOrDefault("M3U8 Liste")
    }
}
