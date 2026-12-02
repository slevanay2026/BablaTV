package com.example.data

import com.example.data.model.Channel
import com.example.data.model.MediaKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.URI
import java.net.URLEncoder
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.SSLException
import kotlin.math.abs

enum class StreamHealth { WORKING, DEAD, TIMEOUT }

class XtreamClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {
    private val probeClient: OkHttpClient by lazy {
        httpClient.newBuilder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .callTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    private val compatProbeClient: OkHttpClient by lazy {
        httpClient.newBuilder()
            .protocols(listOf(Protocol.HTTP_1_1))
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .callTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    private val verifiedExtraCache = ConcurrentHashMap<String, Pair<Long, List<Channel>>>()
    companion object {
        private const val BROWSER_UA =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Mobile Safari/537.36"
        private const val VLC_UA = "VLC/3.0.20 LibVLC/3.0.20"

        private val badgePalette = longArrayOf(
            0xFFE1262D, 0xFF1F9D55, 0xFFF2C14E, 0xFF2D9CDB, 0xFF9B51E0, 0xFFE55934
        )

        fun normalizeServer(raw: String): String = raw.trim().trimEnd('/')

        fun buildPlayerApiUrl(
            server: String,
            username: String,
            password: String,
            action: String? = null,
            extraParams: Map<String, String> = emptyMap()
        ): String {
            val base = normalizeServer(server)
            val u = URLEncoder.encode(username.trim(), "UTF-8")
            val p = URLEncoder.encode(password, "UTF-8")
            val sb = StringBuilder("$base/player_api.php?username=$u&password=$p")
            if (!action.isNullOrBlank()) {
                sb.append("&action=").append(URLEncoder.encode(action, "UTF-8"))
            }
            extraParams.forEach { (k, v) ->
                sb.append('&').append(URLEncoder.encode(k, "UTF-8"))
                    .append('=').append(URLEncoder.encode(v, "UTF-8"))
            }
            return sb.toString()
        }

        fun buildStreamUrl(
            server: String,
            username: String,
            password: String,
            streamId: String,
            kind: MediaKind,
            extension: String? = null
        ): String {
            val base = normalizeServer(server)
            val ext = extension?.trim()?.trimStart('.')?.takeIf { it.isNotEmpty() }
            return when (kind) {
                MediaKind.LIVE -> "$base/live/$username/$password/$streamId.${ext ?: "m3u8"}"
                MediaKind.MOVIE -> "$base/movie/$username/$password/$streamId.${ext ?: "mp4"}"
                MediaKind.SERIES -> "$base/series/$username/$password/$streamId.${ext ?: "mp4"}"
            }
        }
    }

    suspend fun login(server: String, username: String, password: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val normalized = normalizeServer(server)
                require(normalized.startsWith("http://", true) || normalized.startsWith("https://", true)) {
                    "Enter a server URL starting with http:// or https://"
                }
                require(username.isNotBlank()) { "Username is required" }

                val body = fetchText(buildPlayerApiUrl(normalized, username, password))
                val root = JSONObject(body)
                val userInfo = root.optJSONObject("user_info")
                    ?: throw IllegalStateException("Invalid Xtream server response")
                val authVal = userInfo.opt("auth")
                val isAuth = when (authVal) {
                    is Number -> authVal.toInt() == 1
                    is String -> authVal == "1" || authVal.equals("true", ignoreCase = true)
                    is Boolean -> authVal
                    null -> false
                    else -> false
                }
                if (!isAuth) {
                    val message = userInfo.optString("message").takeIf { it.isNotBlank() }
                        ?: "Sign in failed: invalid credentials"
                    throw IllegalStateException(message)
                }
                val status = userInfo.optString("status")
                if (status.isNotBlank() && !status.equals("Active", ignoreCase = true)) {
                    throw IllegalStateException("Account status: $status")
                }
            }
        }

    suspend fun fetchCatalog(
        server: String,
        username: String,
        password: String,
        kind: MediaKind
    ): Result<List<Channel>> = withContext(Dispatchers.IO) {
        runCatching {
            val normalized = normalizeServer(server)
            val catAction = when (kind) {
                MediaKind.LIVE -> "get_live_categories"
                MediaKind.MOVIE -> "get_vod_categories"
                MediaKind.SERIES -> "get_series_categories"
            }
            val streamAction = when (kind) {
                MediaKind.LIVE -> "get_live_streams"
                MediaKind.MOVIE -> "get_vod_streams"
                MediaKind.SERIES -> "get_series"
            }

            val categoriesMap = runCatching {
                val catText = fetchText(buildPlayerApiUrl(normalized, username, password, catAction))
                parseCategories(catText)
            }.getOrDefault(emptyMap())

            val itemsText = fetchText(buildPlayerApiUrl(normalized, username, password, streamAction))
            val array = JSONArray(itemsText)
            val channels = ArrayList<Channel>(array.length())

            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val name = obj.optString("name").trim()
                if (name.isEmpty()) continue

                val categoryId = obj.optString("category_id").trim()
                val categoryName = categoriesMap[categoryId]
                    ?: obj.optString("category_name").trim().takeIf { it.isNotEmpty() }
                    ?: when (kind) {
                        MediaKind.LIVE -> "Live"
                        MediaKind.MOVIE -> "Movies"
                        MediaKind.SERIES -> "Series"
                    }

                when (kind) {
                    MediaKind.LIVE -> {
                        val streamId = obj.optString("stream_id").ifBlank { obj.optInt("stream_id", -1).toString() }
                        if (streamId.isBlank() || streamId == "-1") continue
                        val url = buildStreamUrl(normalized, username, password, streamId, MediaKind.LIVE, "m3u8")
                        val logo = obj.optString("stream_icon").trim().takeIf { M3uParser.isValidStreamUrl(it) }
                        channels.add(
                            Channel(
                                id = "xt_live_$streamId",
                                channelNumber = i + 1,
                                name = name,
                                category = categoryName,
                                streamUrl = url,
                                logoUrl = logo,
                                programTitle = "Live • HD",
                                badgeColorHex = badgePalette[abs(streamId.hashCode()) % badgePalette.size],
                                isLive = true,
                                contentType = Channel.CONTENT_TYPE_LIVE
                            )
                        )
                    }
                    MediaKind.MOVIE -> {
                        val streamId = obj.optString("stream_id").ifBlank { obj.optInt("stream_id", -1).toString() }
                        if (streamId.isBlank() || streamId == "-1") continue
                        val ext = obj.optString("container_extension").trim().ifBlank { "mp4" }
                        val url = buildStreamUrl(normalized, username, password, streamId, MediaKind.MOVIE, ext)
                        val logo = obj.optString("stream_icon").trim().takeIf { M3uParser.isValidStreamUrl(it) }
                        channels.add(
                            Channel(
                                id = "xt_movie_$streamId",
                                channelNumber = i + 1,
                                name = name,
                                category = categoryName,
                                streamUrl = url,
                                logoUrl = logo,
                                programTitle = "VOD • ${ext.uppercase()}",
                                badgeColorHex = badgePalette[abs(streamId.hashCode()) % badgePalette.size],
                                isLive = false,
                                contentType = Channel.CONTENT_TYPE_MOVIE
                            )
                        )
                    }
                    MediaKind.SERIES -> {
                        val seriesId = obj.optString("series_id").ifBlank { obj.optInt("series_id", -1).toString() }
                        if (seriesId.isBlank() || seriesId == "-1") continue
                        val cover = obj.optString("cover").trim().takeIf { M3uParser.isValidStreamUrl(it) }
                        channels.add(
                            Channel(
                                id = seriesId,
                                channelNumber = i + 1,
                                name = name,
                                category = categoryName,
                                streamUrl = "",
                                logoUrl = cover,
                                programTitle = "Series",
                                badgeColorHex = badgePalette[abs(seriesId.hashCode()) % badgePalette.size],
                                isLive = false,
                                contentType = Channel.CONTENT_TYPE_SERIES
                            )
                        )
                    }
                }
            }
            channels
        }
    }

    suspend fun fetchEpisodes(
        server: String,
        username: String,
        password: String,
        seriesId: String
    ): Result<List<Channel>> = withContext(Dispatchers.IO) {
        runCatching {
            val normalized = normalizeServer(server)
            val body = fetchText(
                buildPlayerApiUrl(
                    server = normalized,
                    username = username,
                    password = password,
                    action = "get_series_info",
                    extraParams = mapOf("series_id" to seriesId)
                )
            )
            val root = JSONObject(body)
            val infoCover = root.optJSONObject("info")?.optString("cover")?.trim()
                ?.takeIf { M3uParser.isValidStreamUrl(it) }
            val episodesObj = root.optJSONObject("episodes") ?: return@runCatching emptyList()

            val seasonKeys = episodesObj.keys().asSequence().toList()
                .sortedWith(compareBy({ it.toIntOrNull() ?: Int.MAX_VALUE }, { it }))

            val list = ArrayList<Channel>()
            var index = 1
            for (seasonKey in seasonKeys) {
                val epArray = episodesObj.optJSONArray(seasonKey) ?: continue
                val seasonLabel = "Season $seasonKey"
                for (i in 0 until epArray.length()) {
                    val ep = epArray.optJSONObject(i) ?: continue
                    val epId = ep.optString("id").ifBlank { ep.optInt("id", -1).toString() }
                    if (epId.isBlank() || epId == "-1") continue
                    val ext = ep.optString("container_extension").trim().ifBlank { "mp4" }
                    val epNum = ep.optInt("episode_num", i + 1)
                    val epTitle = ep.optString("title").trim().ifBlank { "Episode $epNum" }
                    val displayName = "S${seasonKey.padStart(2, '0')}E${epNum.toString().padStart(2, '0')} · $epTitle"
                    val thumb = ep.optJSONObject("info")?.optString("movie_image")?.trim()
                        ?.takeIf { M3uParser.isValidStreamUrl(it) } ?: infoCover
                    val url = buildStreamUrl(normalized, username, password, epId, MediaKind.SERIES, ext)
                    list.add(
                        Channel(
                            id = "xt_ep_$epId",
                            channelNumber = index++,
                            name = displayName,
                            category = seasonLabel,
                            streamUrl = url,
                            logoUrl = thumb,
                            programTitle = "$seasonLabel • ${ext.uppercase()}",
                            badgeColorHex = badgePalette[abs(epId.hashCode()) % badgePalette.size],
                            isLive = false,
                            contentType = Channel.CONTENT_TYPE_SERIES
                        )
                    )
                }
            }
            list
        }
    }

    suspend fun loadRemoteM3u(
        url: String,
        extra: List<Channel>,
        defaultCategory: String? = null,
        organizeCategories: Boolean = false,
        verifyRemoteStreams: Boolean = false
    ): Result<List<Channel>> = loadRemoteM3u(
        url = url,
        extraProvider = { extra },
        defaultCategory = defaultCategory,
        organizeCategories = organizeCategories,
        verifyRemoteStreams = verifyRemoteStreams
    )

    suspend fun loadRemoteM3u(
        url: String,
        extraProvider: () -> List<Channel>,
        defaultCategory: String? = null,
        organizeCategories: Boolean = false,
        verifyRemoteStreams: Boolean = false
    ): Result<List<Channel>> =
        withContext(Dispatchers.IO) {
            val extra = extraProvider()
            fun finalize(items: List<Channel>): List<Channel> {
                val merged = M3uParser.mergeDuplicateChannels(items, startingChannelNumber = 1)
                return if (organizeCategories) {
                    M3uParser.organizeChannelsByCategory(merged, startingChannelNumber = 1)
                } else {
                    merged
                }
            }

            if (url.isBlank() && extra.isNotEmpty()) {
                return@withContext Result.success(finalize(extra))
            }
            val fetchResult = runCatching {
                fetchAndParseM3u(
                    url = url,
                    startingChannelNumber = extra.size + 1,
                    defaultCategory = defaultCategory
                )
            }

            fetchResult.fold(
                onSuccess = { remoteItems ->
                    val filteredRemote = if (verifyRemoteStreams && remoteItems.isNotEmpty()) {
                        val knownWorkingUrls = extra.flatMapTo(HashSet()) { it.availableServers }
                        filterPlayableChannels(remoteItems, knownWorkingUrls)
                    } else {
                        remoteItems
                    }
                    Result.success(finalize(extra + filteredRemote))
                },
                onFailure = { err ->
                    if (extra.isNotEmpty()) {
                        Result.success(finalize(extra))
                    } else {
                        Result.failure(err)
                    }
                }
            )
        }

    suspend fun loadVerifiedExtraM3u(
        urls: List<String>,
        baseChannels: List<Channel>,
        verifyStreams: Boolean,
        defaultCategory: String? = null,
        organizeCategories: Boolean = false,
        playlistDefaultCategories: Map<String, String> = emptyMap()
    ): List<Channel> = withContext(Dispatchers.IO) {
        if (urls.isEmpty()) return@withContext baseChannels

        val knownWorkingUrls = baseChannels.flatMapTo(HashSet()) { it.availableServers }
        val now = System.currentTimeMillis()
        val cacheTtlMs = 10 * 60 * 1000L
        val fetchSemaphore = Semaphore(12)

        val fetchedPerPlaylist = coroutineScope {
            urls.mapIndexed { idx, url ->
                async(Dispatchers.IO) {
                    val playlistCategory = playlistDefaultCategories[url] ?: defaultCategory
                    val cacheKey = "$url::${playlistCategory.orEmpty()}"
                    val cached = verifiedExtraCache[cacheKey]
                    if (cached != null && (now - cached.first) < cacheTtlMs) {
                        cached.second
                    } else {
                        val parsed = fetchSemaphore.withPermit {
                            runCatching {
                                fetchAndParseM3u(
                                    url = url,
                                    startingChannelNumber = baseChannels.size + idx * 500 + 1,
                                    defaultCategory = playlistCategory
                                )
                            }.getOrDefault(emptyList())
                        }

                        val filtered = if (verifyStreams && parsed.isNotEmpty()) {
                            filterPlayableChannels(parsed, knownWorkingUrls)
                        } else {
                            parsed
                        }
                        if (filtered.isNotEmpty()) {
                            verifiedExtraCache[cacheKey] = now to filtered
                        }
                        filtered
                    }
                }
            }.awaitAll()
        }

        val collected = fetchedPerPlaylist.flatten()
        if (collected.isEmpty()) return@withContext baseChannels
        val merged = M3uParser.mergeDuplicateChannels(baseChannels + collected, startingChannelNumber = 1)
        if (organizeCategories) {
            M3uParser.organizeChannelsByCategory(merged, startingChannelNumber = 1)
        } else {
            merged
        }
    }

    private fun fetchAndParseM3u(
        url: String,
        startingChannelNumber: Int,
        defaultCategory: String?
    ): List<Channel> {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
            .header("Accept", "*/*")
            .build()

        return httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("HTTP ${resp.code}")
            }
            val body = resp.body ?: throw IllegalStateException("Empty response")
            BufferedReader(InputStreamReader(body.byteStream(), Charsets.UTF_8)).use { reader ->
                M3uParser.parseStream(
                    reader = reader,
                    startingChannelNumber = startingChannelNumber,
                    sourceUrl = url,
                    maxEntries = 10_000,
                    markAsCustom = true,
                    defaultCategory = defaultCategory
                )
            }
        }
    }

    private suspend fun filterPlayableChannels(
        channels: List<Channel>,
        knownWorkingUrls: Set<String>
    ): List<Channel> = coroutineScope {
        val semaphore = Semaphore(16)
        channels.map { channel ->
            async(Dispatchers.IO) {
                val workingServers = channel.availableServers.filter { serverUrl ->
                    if (serverUrl in knownWorkingUrls) {
                        true
                    } else {
                        semaphore.withPermit { isStreamPlayable(serverUrl) }
                    }
                }
                if (workingServers.isEmpty()) {
                    null
                } else {
                    channel.copy(
                        streamUrl = workingServers.first(),
                        streamUrls = workingServers,
                        activeServerIndex = 0
                    )
                }
            }
        }.awaitAll().filterNotNull()
    }

    suspend fun findDeadStreamUrls(
        channels: List<Channel>,
        onProgress: (checked: Int, total: Int) -> Unit = { _, _ -> }
    ): Pair<Set<String>, Int> = withContext(Dispatchers.IO) {
        val urls = channels.asSequence()
            .flatMap { it.availableServers.asSequence() }
            .map { it.trim() }
            .filter {
                it.startsWith("http://", ignoreCase = true) ||
                    it.startsWith("https://", ignoreCase = true)
            }
            .distinct()
            .toList()
        if (urls.isEmpty()) return@withContext emptySet<String>() to 0

        val total = urls.size
        val checked = AtomicInteger(0)
        val working = AtomicInteger(0)
        val deadOrTimeout = ConcurrentHashMap.newKeySet<String>()
        val semaphore = Semaphore(20)

        coroutineScope {
            urls.map { url ->
                async(Dispatchers.IO) {
                    val health = semaphore.withPermit { checkStreamHealth(url) }
                    when (health) {
                        StreamHealth.WORKING -> working.incrementAndGet()
                        StreamHealth.DEAD, StreamHealth.TIMEOUT -> deadOrTimeout.add(url)
                    }
                    val done = checked.incrementAndGet()
                    if (done == total || done % 8 == 0) {
                        onProgress(done, total)
                    }
                }
            }.awaitAll()
        }

        val workingCount = working.get()
        if (workingCount == 0) {
            // Safety: device appears offline or network-blocked; never delete channels
            emptySet<String>() to 0
        } else {
            deadOrTimeout.toSet() to workingCount
        }
    }

    fun isStreamPlayable(url: String): Boolean =
        checkStreamHealth(url) == StreamHealth.WORKING

    fun checkStreamHealth(url: String): StreamHealth {
        val primary = probeEndpointHealth(url, probeClient, BROWSER_UA)
        if (primary == StreamHealth.WORKING) return StreamHealth.WORKING
        val compat = probeEndpointHealth(url, compatProbeClient, VLC_UA)
        if (compat == StreamHealth.WORKING) return StreamHealth.WORKING
        return if (primary == StreamHealth.DEAD || compat == StreamHealth.DEAD) {
            StreamHealth.DEAD
        } else {
            StreamHealth.TIMEOUT
        }
    }

    private fun probeEndpointHealth(
        url: String,
        client: OkHttpClient,
        userAgent: String
    ): StreamHealth {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Accept", "*/*")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use StreamHealth.DEAD
                val finalUrl = resp.request.url.toString()
                val contentType = resp.header("Content-Type")?.lowercase().orEmpty()
                val body = resp.body ?: return@use StreamHealth.DEAD
                val bytes = ByteArray(16 * 1024)
                val readCount = body.byteStream().use { stream ->
                    var total = 0
                    while (total < bytes.size) {
                        val n = stream.read(bytes, total, bytes.size - total)
                        if (n <= 0) break
                        total += n
                    }
                    total
                }
                if (readCount <= 0) return@use StreamHealth.DEAD

                // Raw MPEG-TS transport stream sync byte
                if ((bytes[0] == 0x47.toByte() && readCount >= 188) ||
                    contentType.contains("video/mp2t")
                ) {
                    return@use StreamHealth.WORKING
                }

                val text = String(bytes, 0, readCount, Charsets.UTF_8)
                val lower = text.lowercase()
                if ("<html" in lower || "<!doctype" in lower || "<head" in lower) {
                    return@use StreamHealth.DEAD
                }

                // Direct radio / Quran MP3 / AAC / OGG / MP4 media streams
                val pathLower = finalUrl.substringBefore('?').lowercase()
                val isMediaContentType = contentType.startsWith("audio/") ||
                    contentType.startsWith("video/") ||
                    contentType.contains("application/ogg")
                val isMediaExtension = pathLower.endsWith(".mp3") ||
                    pathLower.endsWith(".aac") ||
                    pathLower.endsWith(".ogg") ||
                    pathLower.endsWith(".flac") ||
                    pathLower.endsWith(".m4a") ||
                    pathLower.endsWith(".mp4") ||
                    pathLower.endsWith(".mkv")
                if (isMediaContentType || (isMediaExtension && !contentType.contains("text/html"))) {
                    return@use StreamHealth.WORKING
                }

                if (!text.contains("#EXTM3U", ignoreCase = true)) {
                    return@use StreamHealth.DEAD
                }

                if (finalUrl.contains("cnn_slate", ignoreCase = true)) {
                    return@use StreamHealth.DEAD
                }

                val subLines = text.lineSequence()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && !it.startsWith("#") }
                    .toList()
                if (subLines.isEmpty()) return@use StreamHealth.DEAD

                if (text.contains("#EXT-X-STREAM-INF", ignoreCase = true)) {
                    for (rel in subLines.take(3)) {
                        val childUrl = runCatching { URI(finalUrl).resolve(rel).toString() }.getOrNull()
                            ?: continue
                        val childReq = Request.Builder()
                            .url(childUrl)
                            .header("User-Agent", userAgent)
                            .header("Accept", "*/*")
                            .build()
                        val childOk = runCatching {
                            client.newCall(childReq).execute().use { childResp ->
                                if (!childResp.isSuccessful) return@use false
                                val childBody = childResp.body?.string().orEmpty()
                                childBody.contains("#EXTM3U", ignoreCase = true) &&
                                    childBody.lineSequence().any { l ->
                                        val t = l.trim()
                                        t.isNotEmpty() && !t.startsWith("#")
                                    }
                            }
                        }.getOrDefault(false)
                        if (childOk) return@use StreamHealth.WORKING
                    }
                    return@use StreamHealth.DEAD
                }
                StreamHealth.WORKING
            }
        } catch (_: UnknownHostException) {
            StreamHealth.DEAD
        } catch (_: ConnectException) {
            StreamHealth.DEAD
        } catch (_: SSLException) {
            StreamHealth.DEAD
        } catch (_: SocketTimeoutException) {
            StreamHealth.TIMEOUT
        } catch (_: Exception) {
            StreamHealth.DEAD
        }
    }

    private fun parseCategories(jsonText: String): Map<String, String> {
        val arr = JSONArray(jsonText)
        val map = HashMap<String, String>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("category_id").trim()
            val name = obj.optString("category_name").trim()
            if (id.isNotEmpty() && name.isNotEmpty()) {
                map[id] = name
            }
        }
        return map
    }

    private fun fetchText(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "BABLA-TV/1.0")
            .header("Accept", "application/json,text/plain,*/*")
            .build()
        httpClient.newCall(req).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Server returned HTTP ${response.code}")
            }
            return response.body?.string() ?: throw IllegalStateException("Empty server response")
        }
    }
}
