package com.example.player

import android.content.Context
import android.net.TrafficStats
import android.os.Process
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.ParserException
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.ForwardingAudioSink
import androidx.media3.exoplayer.hls.DefaultHlsExtractorFactory
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.source.UnrecognizedInputFormatException
import androidx.media3.exoplayer.trackselection.AdaptiveTrackSelection
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory
import androidx.media3.ui.AspectRatioFrameLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import java.net.SocketTimeoutException
import java.net.URI
import java.net.UnknownHostException
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException

enum class AspectRatioOption(val resizeMode: Int, val label: String) {
    FIT(AspectRatioFrameLayout.RESIZE_MODE_FIT, "Sığdır"),
    FILL(AspectRatioFrameLayout.RESIZE_MODE_ZOOM, "Doldur"),
    STRETCH(AspectRatioFrameLayout.RESIZE_MODE_FILL, "16:9 Geniş")
}

data class SatelliteSignalInfo(
    val speedBps: Long,
    val strengthPercent: Int,
    val bars: Int,
    val formattedSpeed: String
)

fun computeSatelliteSignal(speedBps: Long, isOnline: Boolean): SatelliteSignalInfo {
    if (!isOnline || speedBps <= 0L) {
        return SatelliteSignalInfo(
            speedBps = 0L,
            strengthPercent = 0,
            bars = 0,
            formattedSpeed = "0 Kbps"
        )
    }
    val mbps = speedBps / 1_000_000.0
    val percent = when {
        mbps < 0.5 -> (10 + (mbps / 0.5) * 18).toInt()
        mbps < 1.5 -> (28 + ((mbps - 0.5) / 1.0) * 20).toInt()
        mbps < 4.0 -> (48 + ((mbps - 1.5) / 2.5) * 22).toInt()
        mbps < 10.0 -> (70 + ((mbps - 4.0) / 6.0) * 18).toInt()
        else -> (88 + ((mbps - 10.0).coerceAtMost(20.0) / 20.0) * 11).toInt()
    }.coerceIn(5, 99)

    val bars = when {
        percent >= 80 -> 5
        percent >= 62 -> 4
        percent >= 42 -> 3
        percent >= 22 -> 2
        else -> 1
    }

    val formatted = if (speedBps >= 1_000_000L) {
        String.format(Locale.US, "%.1f Mbps", mbps)
    } else {
        "${(speedBps / 1_000L).coerceAtLeast(1L)} Kbps"
    }

    return SatelliteSignalInfo(
        speedBps = speedBps,
        strengthPercent = percent,
        bars = bars,
        formattedSpeed = formatted
    )
}

data class PlayerUiState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isMuted: Boolean = false,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val currentSpeedBps: Long = 0L,
    val errorMessage: String? = null,
    val isPermanentError: Boolean = false,
    val aspectRatio: AspectRatioOption = AspectRatioOption.FIT
) {
    val qualityLabel: String
        get() = when {
            videoHeight >= 2160 -> "4K UHD"
            videoHeight >= 1080 -> "1080p HD"
            videoHeight >= 720 -> "720p HD"
            videoHeight > 0 -> "${videoHeight}p"
            else -> "HD"
        }
}

@OptIn(UnstableApi::class)
class BablaPlayerManager(context: Context) {
    companion object {
        private const val TAG = "BablaPlayerManager"
        private const val BROWSER_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Mobile Safari/537.36"
        private const val VLC_USER_AGENT = "VLC/3.0.20 LibVLC/3.0.20"

        private const val MAX_AUTO_RETRIES = 3
        private const val MAX_AUDIO_RECOVERIES = 3

        private val NON_HLS_EXTENSIONS = listOf(
            ".mp4", ".mkv", ".avi", ".mov", ".webm", ".flv",
            ".mp3", ".aac", ".ogg", ".flac", ".m4a", ".pls", ".mpd"
        )
        private val RADIO_URL_HINTS = listOf(
            "/stream", "/listen/", "radio.", "fm.", "radioking.", "zeno.fm",
            "asurahosting.", "getstreamhosting.", "itwaudio", "tarat.com"
        )
        private val CHUNKLIST_REGEX = Regex("""chunklist_[^/?]+\.m3u8""", RegexOption.IGNORE_CASE)
        private val XTREAM_LIVE_M3U8_REGEX = Regex(
            """^(https?://[^/]+/live/[^/]+/[^/]+/\d+)\.m3u8(\?.*)?$""",
            RegexOption.IGNORE_CASE
        )

        fun formatHttpErrorMessage(responseCode: Int): String = when (responseCode) {
            401 -> "Yayın sunucusu erişim yetkisi vermedi (HTTP 401). M3U hesap süresi dolmuş, IP kısıtlı veya bağlantı limiti dolu olabilir."
            403 -> "Yayın kaynağı erişimi engelledi (HTTP 403). Sonraki kanalı deneyin."
            404 -> "Yayın adresi şu anda bulunamadı (HTTP 404)."
            410 -> "Yayın bağlantısının süresi dolmuş (HTTP 410)."
            429 -> "Sunucu çok fazla istek nedeniyle geçici sınır uyguladı (HTTP 429)."
            530 -> "Yayın sunucusuna şu anda ulaşılamıyor (HTTP 530). Yedek sunucuyu veya sonraki kanalı deneyin."
            in 500..599 -> "Yayın sunucusu geçici hata veriyor (HTTP $responseCode)."
            else -> "Sunucu hatası (HTTP $responseCode)."
        }

        fun resolvePlaylistFallbackUrl(url: String): String? {
            if (!CHUNKLIST_REGEX.containsMatchIn(url)) return null
            val pathPart = url.substringBefore('?')
            return CHUNKLIST_REGEX.replace(pathPart, "playlist.m3u8")
        }

        fun resolveXtreamTsFallbackUrl(url: String): String? {
            val match = XTREAM_LIVE_M3U8_REGEX.matchEntire(url.trim()) ?: return null
            return "${match.groupValues[1]}.ts${match.groupValues[2]}"
        }

        fun shouldPreferHls(url: String, isLive: Boolean): Boolean {
            val lower = url.substringBefore('?').lowercase()
            if (NON_HLS_EXTENSIONS.any { lower.endsWith(it) }) return false
            if (lower.endsWith(".ts")) return false
            if (lower.contains(".m3u8") || lower.contains("/hls/") ||
                lower.contains("playlist") || lower.contains("chunklist")
            ) {
                return true
            }
            if (RADIO_URL_HINTS.any { lower.contains(it) }) return false
            // Live IPTV shortlinks / extensionless streams (e.g. short.gy) are usually HLS
            return isLive
        }

        private fun findCause(root: Throwable?): Sequence<Throwable> =
            generateSequence(root) { it.cause }

        fun isPermanentHttpCode(code: Int): Boolean =
            code == 401 || code == 403 || code == 404 || code == 410 || code == 530

        fun shouldFailFastError(error: Throwable?): Boolean {
            val causes = findCause(error).toList()
            val httpCause = causes
                .filterIsInstance<HttpDataSource.InvalidResponseCodeException>()
                .firstOrNull()
            if (httpCause != null && isPermanentHttpCode(httpCause.responseCode)) {
                return true
            }
            return causes.any {
                it is UnknownHostException ||
                    it is UnrecognizedInputFormatException ||
                    it is ParserException
            }
        }
    }

    private enum class SourceMode { HLS, PROGRESSIVE, AUTO }
    private enum class NetworkProfile { PRIMARY, COMPAT_HTTP1_VLC }
    private data class PreflightOutcome(
        val playableUrl: String? = null,
        val useCompatProfile: Boolean = false,
        val useProgressiveMode: Boolean = false,
        val errorMessage: String? = null,
        val isPermanent: Boolean = false
    )

    private val appContext = context.applicationContext
    private val playerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var preflightJob: Job? = null
    private var retryJob: Job? = null
    private var speedMonitorJob: Job? = null
    private var autoRetryCount = 0
    private var audioRecoveryCount = 0
    private var lastAudioRecoveryAtMs = 0L

    private val bandwidthMeter: DefaultBandwidthMeter by lazy {
        DefaultBandwidthMeter.Builder(appContext).build()
    }

    // Primary HTTP/2 + HTTP/1.1 keep-alive client
    private val primaryHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectionPool(ConnectionPool(10, 45, TimeUnit.SECONDS))
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    // Compatibility HTTP/1.1 client for legacy IPTV / Wowza / Nimble panels rejecting HTTP/2 or Chrome UA
    private val compatHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .protocols(listOf(Protocol.HTTP_1_1))
            .connectionPool(ConnectionPool(4, 20, TimeUnit.SECONDS))
            .connectTimeout(14, TimeUnit.SECONDS)
            .readTimeout(24, TimeUnit.SECONDS)
            .writeTimeout(14, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val primaryDataSourceFactory: DefaultDataSource.Factory by lazy {
        val httpFactory = OkHttpDataSource.Factory(primaryHttpClient)
            .setUserAgent(BROWSER_USER_AGENT)
            .setDefaultRequestProperties(mapOf("Accept" to "*/*"))
            .setTransferListener(bandwidthMeter)
        DefaultDataSource.Factory(appContext, httpFactory)
    }

    private val compatDataSourceFactory: DefaultDataSource.Factory by lazy {
        val httpFactory = OkHttpDataSource.Factory(compatHttpClient)
            .setUserAgent(VLC_USER_AGENT)
            .setDefaultRequestProperties(mapOf("Accept" to "*/*"))
            .setTransferListener(bandwidthMeter)
        DefaultDataSource.Factory(appContext, httpFactory)
    }

    private val preflightPrimaryClient: OkHttpClient by lazy {
        primaryHttpClient.newBuilder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .callTimeout(7, TimeUnit.SECONDS)
            .build()
    }

    private val preflightCompatClient: OkHttpClient by lazy {
        compatHttpClient.newBuilder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .callTimeout(7, TimeUnit.SECONDS)
            .build()
    }

    private val loadErrorHandlingPolicy: LoadErrorHandlingPolicy by lazy {
        object : DefaultLoadErrorHandlingPolicy(5) {
            override fun getRetryDelayMsFor(loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo): Long {
                if (shouldFailFastError(loadErrorInfo.exception)) {
                    return C.TIME_UNSET
                }
                val exp = (loadErrorInfo.errorCount - 1).coerceAtLeast(0).coerceAtMost(3)
                return (400L shl exp).coerceAtMost(2_500L)
            }

            override fun getFallbackSelectionFor(
                fallbackOptions: LoadErrorHandlingPolicy.FallbackOptions,
                loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo
            ): LoadErrorHandlingPolicy.FallbackSelection? {
                if (shouldFailFastError(loadErrorInfo.exception)) {
                    return null
                }
                return super.getFallbackSelectionFor(fallbackOptions, loadErrorInfo)
            }
        }
    }

    private fun createHlsMediaSourceFactory(
        dataSourceFactory: DefaultDataSource.Factory,
        allowChunklessPreparation: Boolean
    ): HlsMediaSource.Factory {
        // Keep FLAG_ALLOW_NON_IDR_KEYFRAMES without FLAG_DETECT_ACCESS_UNITS so H.264 TS streams
        // lacking AUD NAL units still emit frames reliably.
        val tsFlags = DefaultTsPayloadReaderFactory.FLAG_ALLOW_NON_IDR_KEYFRAMES
        return HlsMediaSource.Factory(dataSourceFactory)
            .setAllowChunklessPreparation(allowChunklessPreparation)
            .setExtractorFactory(DefaultHlsExtractorFactory(tsFlags, true))
            .setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
    }

    private fun createProgressiveMediaSourceFactory(
        dataSourceFactory: DefaultDataSource.Factory
    ): ProgressiveMediaSource.Factory {
        val extractorsFactory = DefaultExtractorsFactory()
            .setTsExtractorFlags(DefaultTsPayloadReaderFactory.FLAG_ALLOW_NON_IDR_KEYFRAMES)
        return ProgressiveMediaSource.Factory(dataSourceFactory, extractorsFactory)
            .setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
    }

    private val primaryHlsFactory: HlsMediaSource.Factory by lazy {
        createHlsMediaSourceFactory(primaryDataSourceFactory, allowChunklessPreparation = true)
    }

    private val compatHlsFactory: HlsMediaSource.Factory by lazy {
        createHlsMediaSourceFactory(compatDataSourceFactory, allowChunklessPreparation = false)
    }

    private val primaryProgressiveFactory: ProgressiveMediaSource.Factory by lazy {
        createProgressiveMediaSourceFactory(primaryDataSourceFactory)
    }

    private val compatProgressiveFactory: ProgressiveMediaSource.Factory by lazy {
        createProgressiveMediaSourceFactory(compatDataSourceFactory)
    }

    private val primaryAutoFactory: DefaultMediaSourceFactory by lazy {
        DefaultMediaSourceFactory(primaryDataSourceFactory)
            .setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
    }

    private val compatAutoFactory: DefaultMediaSourceFactory by lazy {
        DefaultMediaSourceFactory(compatDataSourceFactory)
            .setLoadErrorHandlingPolicy(loadErrorHandlingPolicy)
    }

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private var requestedUrl: String? = null
    private var activeStreamUrl: String? = null
    private var currentIsLive: Boolean = true
    private var currentSourceMode: SourceMode = SourceMode.HLS
    private var currentNetworkProfile: NetworkProfile = NetworkProfile.PRIMARY
    private var triedProgressiveFallback = false
    private var triedHlsFallback = false
    private var triedChunklistFallback = false
    private var triedXtreamTsFallback = false
    private var exoPlayer: ExoPlayer? = null

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            val player = exoPlayer
            val dur = player?.duration?.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L
            val pos = player?.currentPosition?.coerceAtLeast(0L) ?: 0L
            if (playbackState == Player.STATE_READY) {
                autoRetryCount = 0
                audioRecoveryCount = 0
            } else if (playbackState == Player.STATE_ENDED && currentIsLive) {
                val url = activeStreamUrl
                if (url != null && autoRetryCount < MAX_AUTO_RETRIES) {
                    autoRetryCount++
                    _state.update { it.copy(isBuffering = true, isPlaying = false, errorMessage = null) }
                    retryJob?.cancel()
                    retryJob = playerScope.launch {
                        delay(700L)
                        if (activeStreamUrl == url) {
                            prepareMediaSource(url, currentSourceMode, currentNetworkProfile)
                        }
                    }
                    return
                }
            }
            _state.update {
                it.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    errorMessage = if (playbackState == Player.STATE_READY) null else it.errorMessage,
                    isPermanentError = if (playbackState == Player.STATE_READY) false else it.isPermanentError,
                    durationMs = dur,
                    currentPositionMs = pos
                )
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) {
                autoRetryCount = 0
            }
            _state.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.width > 0 && videoSize.height > 0) {
                _state.update {
                    it.copy(videoWidth = videoSize.width, videoHeight = videoSize.height)
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val player = exoPlayer
            if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW && player != null) {
                _state.update { it.copy(isBuffering = true, errorMessage = null) }
                player.seekToDefaultPosition()
                player.prepare()
                player.playWhenReady = true
                return
            }

            // Recover smoothly from live TS/HLS audio timestamp discontinuities or audio sink resets
            val isAudioDiscontinuity = findCause(error).any { it is AudioSink.UnexpectedDiscontinuityException }
            val isAudioSinkError = isAudioDiscontinuity ||
                error.errorCode == PlaybackException.ERROR_CODE_AUDIO_TRACK_WRITE_FAILED ||
                error.errorCode == PlaybackException.ERROR_CODE_AUDIO_TRACK_INIT_FAILED
            if (isAudioSinkError && player != null) {
                val now = System.currentTimeMillis()
                if (now - lastAudioRecoveryAtMs > 10_000L) {
                    audioRecoveryCount = 0
                }
                if (audioRecoveryCount < MAX_AUDIO_RECOVERIES) {
                    audioRecoveryCount++
                    lastAudioRecoveryAtMs = now
                    Log.w(TAG, "Recovering from audio sink error (${error.errorCodeName}), attempt $audioRecoveryCount")
                    _state.update { it.copy(isBuffering = true, errorMessage = null) }
                    if (currentIsLive) {
                        player.seekToDefaultPosition()
                    } else {
                        player.seekTo(player.currentPosition.coerceAtLeast(0L))
                    }
                    player.prepare()
                    player.playWhenReady = true
                    return
                }
            }

            val url = activeStreamUrl ?: return
            val httpCause = findCause(error)
                .filterIsInstance<HttpDataSource.InvalidResponseCodeException>()
                .firstOrNull()

            // 1. Recover expired Wowza/Nimble chunklist_w*.m3u8 links by falling back to playlist.m3u8 (probed first)
            if (!triedChunklistFallback && (httpCause?.responseCode == 404 || httpCause?.responseCode == 410)) {
                val fallbackUrl = resolvePlaylistFallbackUrl(url)
                if (fallbackUrl != null) {
                    triedChunklistFallback = true
                    _state.update { it.copy(isBuffering = true, isPlaying = false, errorMessage = null) }
                    preflightJob?.cancel()
                    preflightJob = playerScope.launch {
                        val outcome = withContext(Dispatchers.IO) { preflightHlsUrl(fallbackUrl) }
                        if (!isActive || activeStreamUrl != url) return@launch
                        if (outcome.playableUrl != null) {
                            activeStreamUrl = outcome.playableUrl
                            currentSourceMode = if (outcome.useProgressiveMode) SourceMode.PROGRESSIVE else SourceMode.HLS
                            if (outcome.useCompatProfile) currentNetworkProfile = NetworkProfile.COMPAT_HTTP1_VLC
                            prepareMediaSource(outcome.playableUrl, currentSourceMode, currentNetworkProfile)
                        } else {
                            _state.update {
                                it.copy(
                                    isBuffering = false,
                                    isPlaying = false,
                                    errorMessage = outcome.errorMessage ?: formatHttpErrorMessage(httpCause.responseCode),
                                    isPermanentError = true
                                )
                            }
                        }
                    }
                    return
                }
            }

            val isUnknownHost = findCause(error).any { it is UnknownHostException }
            val isManifestMalformed = findCause(error).any { it is ParserException } ||
                error.errorCode == PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED
            val isFormatError = findCause(error).any { it is UnrecognizedInputFormatException } ||
                error.errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED ||
                isManifestMalformed

            // 2. Switch to HTTP/1.1 + VLC UA + chunk-read HLS prep first when servers reject Browser UA
            // or return a non-#EXTM3U response to Chrome/HTTP2 requests (skip on DNS failure, 404, or 530)
            if (currentNetworkProfile == NetworkProfile.PRIMARY &&
                !isUnknownHost &&
                httpCause?.responseCode != 404 &&
                httpCause?.responseCode != 410 &&
                httpCause?.responseCode != 530 &&
                (httpCause?.responseCode == 403 || httpCause?.responseCode == 406 || httpCause?.responseCode == 400 ||
                    isManifestMalformed || httpCause == null)
            ) {
                currentNetworkProfile = NetworkProfile.COMPAT_HTTP1_VLC
                _state.update { it.copy(isBuffering = true, isPlaying = false, errorMessage = null) }
                retryJob?.cancel()
                retryJob = playerScope.launch {
                    delay(200L)
                    if (activeStreamUrl == url) {
                        prepareMediaSource(url, currentSourceMode, currentNetworkProfile)
                    }
                }
                return
            }

            // 3. Xtream live panels often fail .m3u8 with HTML/404 when .ts works directly (probe first to avoid 2nd 404)
            if (!triedXtreamTsFallback &&
                (isFormatError || httpCause?.responseCode == 404 || httpCause?.responseCode == 410)
            ) {
                val tsFallbackUrl = resolveXtreamTsFallbackUrl(url)
                if (tsFallbackUrl != null) {
                    triedXtreamTsFallback = true
                    triedProgressiveFallback = true
                    _state.update { it.copy(isBuffering = true, isPlaying = false, errorMessage = null) }
                    preflightJob?.cancel()
                    preflightJob = playerScope.launch {
                        val reachable = withContext(Dispatchers.IO) { isFallbackReachable(tsFallbackUrl, useCompat = true) }
                        if (!isActive || activeStreamUrl != url) return@launch
                        if (reachable) {
                            activeStreamUrl = tsFallbackUrl
                            currentSourceMode = SourceMode.PROGRESSIVE
                            currentNetworkProfile = NetworkProfile.COMPAT_HTTP1_VLC
                            prepareMediaSource(tsFallbackUrl, SourceMode.PROGRESSIVE, NetworkProfile.COMPAT_HTTP1_VLC)
                        } else {
                            val code = httpCause?.responseCode
                            val msg = if (code != null) formatHttpErrorMessage(code)
                            else "Bu yayın akışı şu anda bozuk veya yanıt vermiyor."
                            _state.update {
                                it.copy(
                                    isBuffering = false,
                                    isPlaying = false,
                                    errorMessage = msg,
                                    isPermanentError = true
                                )
                            }
                        }
                    }
                    return
                }
            }

            // 4. Recover HLS <-> raw MPEG-TS/Progressive mismatch using ProgressiveMediaSource directly
            // (so .m3u8 URLs serving raw TS bytes bypass HlsPlaylistParser instead of looping back into HLS)
            if (isFormatError && currentSourceMode == SourceMode.HLS && !triedProgressiveFallback) {
                triedProgressiveFallback = true
                currentSourceMode = SourceMode.PROGRESSIVE
                _state.update { it.copy(isBuffering = true, isPlaying = false, errorMessage = null) }
                prepareMediaSource(url, SourceMode.PROGRESSIVE, currentNetworkProfile)
                return
            }
            if (isFormatError && currentSourceMode == SourceMode.AUTO && !triedProgressiveFallback) {
                triedProgressiveFallback = true
                currentSourceMode = SourceMode.PROGRESSIVE
                _state.update { it.copy(isBuffering = true, isPlaying = false, errorMessage = null) }
                prepareMediaSource(url, SourceMode.PROGRESSIVE, currentNetworkProfile)
                return
            }
            if (isFormatError && !triedHlsFallback) {
                triedHlsFallback = true
                currentSourceMode = SourceMode.HLS
                _state.update { it.copy(isBuffering = true, isPlaying = false, errorMessage = null) }
                prepareMediaSource(url, SourceMode.HLS, currentNetworkProfile)
                return
            }

            // 5. Transient network retries (skip when DNS failed, HTTP is permanent/530, or manifest is malformed)
            val isPermanent = isUnknownHost || (httpCause != null && isPermanentHttpCode(httpCause.responseCode))
            if (!isPermanent && !isFormatError && autoRetryCount < MAX_AUTO_RETRIES) {
                autoRetryCount++
                val backoffMs = autoRetryCount * 800L
                _state.update { it.copy(isBuffering = true, isPlaying = false, errorMessage = null) }
                retryJob?.cancel()
                retryJob = playerScope.launch {
                    delay(backoffMs)
                    if (activeStreamUrl == url) {
                        prepareMediaSource(url, currentSourceMode, currentNetworkProfile)
                    }
                }
                return
            }

            val readableMessage = when {
                httpCause != null -> formatHttpErrorMessage(httpCause.responseCode)
                findCause(error).any { it is UnknownHostException } ->
                    "Yayın sunucusu çözümlenemedi. İnternet bağlantısını kontrol edin."
                findCause(error).any { it is SocketTimeoutException } ->
                    "Yayın sunucusu zaman aşımına uğradı. Tekrar deneyin."
                findCause(error).any { it is SSLException } ->
                    "Güvenli bağlantı (SSL) kurulamadı."
                isFormatError ->
                    "Bu yayın akışı şu anda bozuk veya desteklenmeyen biçimde. Yedek sunucuyu ya da sonraki kanalı deneyin."
                else -> "Yayın akışı şu anda yanıt vermiyor (${error.errorCodeName})."
            }

            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = readableMessage,
                    isPermanentError = isPermanent || isFormatError
                )
            }
        }
    }

    fun getOrCreatePlayer(): ExoPlayer {
        exoPlayer?.let { return it }

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 15_000,
                /* maxBufferMs = */ 45_000,
                /* bufferForPlaybackMs = */ 2_000,
                /* bufferForPlaybackAfterRebufferMs = */ 4_000
            )
            .setTargetBufferBytes(C.LENGTH_UNSET)
            .setPrioritizeTimeOverSizeThresholds(true)
            .setBackBuffer(8_000, false)
            .build()

        val trackSelector = DefaultTrackSelector(
            appContext,
            AdaptiveTrackSelection.Factory(
                /* minDurationForQualityIncreaseMs = */ 6_000,
                /* maxDurationForQualityDecreaseMs = */ 14_000,
                /* minDurationToRetainAfterDiscardMs = */ 14_000,
                /* bandwidthFraction = */ 0.75f
            )
        ).apply {
            parameters = buildUponParameters()
                .setMaxVideoSize(1920, 1080)
                .setAllowVideoMixedMimeTypeAdaptiveness(true)
                .setAllowAudioMixedMimeTypeAdaptiveness(true)
                .setAllowVideoNonSeamlessAdaptiveness(true)
                .setExceedVideoConstraintsIfNecessary(true)
                .setExceedAudioConstraintsIfNecessary(true)
                .setExceedRendererCapabilitiesIfNecessary(false)
                .build()
        }

        val renderersFactory = object : DefaultRenderersFactory(appContext) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink? {
                val delegate = super.buildAudioSink(
                    context,
                    enableFloatOutput,
                    enableAudioTrackPlaybackParams
                ) ?: return null
                return object : ForwardingAudioSink(delegate) {
                    override fun setListener(listener: AudioSink.Listener) {
                        super.setListener(object : AudioSink.Listener by listener {
                            override fun onAudioSinkError(audioSinkError: Exception) {
                                if (audioSinkError is AudioSink.UnexpectedDiscontinuityException) {
                                    // Live IPTV encoders frequently emit PTS discontinuities without
                                    // #EXT-X-DISCONTINUITY; DefaultAudioSink already resyncs timing,
                                    // so notify position discontinuity instead of surfacing an error.
                                    Log.w(TAG, "Resynced live audio timestamp jump: ${audioSinkError.message}")
                                    listener.onPositionDiscontinuity()
                                } else {
                                    listener.onAudioSinkError(audioSinkError)
                                }
                            }
                        })
                    }
                }
            }
        }.setEnableDecoderFallback(true)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        return ExoPlayer.Builder(appContext, renderersFactory)
            .setBandwidthMeter(bandwidthMeter)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(primaryAutoFactory)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
            .apply {
                addListener(playerListener)
                playWhenReady = true
                exoPlayer = this
            }
    }

    private fun readAppRxBytes(): Long {
        val uidBytes = TrafficStats.getUidRxBytes(Process.myUid())
        if (uidBytes != TrafficStats.UNSUPPORTED.toLong() && uidBytes >= 0L) return uidBytes
        val totalBytes = TrafficStats.getTotalRxBytes()
        return if (totalBytes != TrafficStats.UNSUPPORTED.toLong() && totalBytes >= 0L) totalBytes else -1L
    }

    private fun startSpeedMonitor() {
        if (speedMonitorJob?.isActive == true) return
        speedMonitorJob = playerScope.launch {
            var lastBytes = readAppRxBytes()
            var lastTimeMs = System.currentTimeMillis()
            var smoothedRxBps = 0L
            while (activeStreamUrl != null) {
                delay(1_000L)
                val nowMs = System.currentTimeMillis()
                val elapsedMs = (nowMs - lastTimeMs).coerceAtLeast(250L)
                val currentBytes = readAppRxBytes()
                val instantRxBps = if (lastBytes >= 0L && currentBytes >= lastBytes) {
                    ((currentBytes - lastBytes) * 8L * 1000L) / elapsedMs
                } else {
                    0L
                }
                if (currentBytes >= 0L) {
                    lastBytes = currentBytes
                }
                lastTimeMs = nowMs

                smoothedRxBps = if (smoothedRxBps == 0L) {
                    instantRxBps
                } else {
                    ((smoothedRxBps * 0.55) + (instantRxBps * 0.45)).toLong()
                }

                val exoEstimate = bandwidthMeter.bitrateEstimate
                    .takeIf { it > 0L } ?: 0L
                val online = isCurrentlyOnline(appContext)
                val effectiveBps = when {
                    !online -> 0L
                    smoothedRxBps > 0L && exoEstimate > 0L ->
                        ((smoothedRxBps * 0.40) + (exoEstimate * 0.60)).toLong()
                    exoEstimate > 0L -> exoEstimate
                    else -> smoothedRxBps
                }

                if (_state.value.currentSpeedBps != effectiveBps) {
                    _state.update { it.copy(currentSpeedBps = effectiveBps) }
                }
            }
        }
    }

    fun playStream(url: String, isLive: Boolean = true) {
        requestedUrl = url
        activeStreamUrl = url
        currentIsLive = isLive
        autoRetryCount = 0
        audioRecoveryCount = 0
        val preferHls = shouldPreferHls(url, isLive)
        triedProgressiveFallback = false
        triedHlsFallback = preferHls
        triedChunklistFallback = false
        triedXtreamTsFallback = false
        currentNetworkProfile = NetworkProfile.PRIMARY
        currentSourceMode = if (preferHls) SourceMode.HLS else SourceMode.AUTO
        preflightJob?.cancel()
        retryJob?.cancel()

        val player = getOrCreatePlayer()
        player.stop()
        player.clearMediaItems()

        _state.update {
            it.copy(
                isBuffering = true,
                isPlaying = false,
                errorMessage = null,
                isPermanentError = false,
                videoWidth = 0,
                videoHeight = 0,
                currentPositionMs = 0L,
                durationMs = 0L
            )
        }

        startSpeedMonitor()

        val isHttpUrl = url.startsWith("http://", ignoreCase = true) ||
            url.startsWith("https://", ignoreCase = true)
        if (preferHls && isHttpUrl) {
            preflightJob = playerScope.launch {
                val outcome = withContext(Dispatchers.IO) { preflightHlsUrl(url) }
                if (!isActive || activeStreamUrl != url) return@launch
                if (outcome.playableUrl != null) {
                    val resolvedUrl = outcome.playableUrl
                    activeStreamUrl = resolvedUrl
                    currentNetworkProfile = if (outcome.useCompatProfile) {
                        NetworkProfile.COMPAT_HTTP1_VLC
                    } else {
                        NetworkProfile.PRIMARY
                    }
                    currentSourceMode = when {
                        outcome.useProgressiveMode -> {
                            triedProgressiveFallback = true
                            SourceMode.PROGRESSIVE
                        }
                        else -> SourceMode.HLS
                    }
                    prepareMediaSource(resolvedUrl, currentSourceMode, currentNetworkProfile)
                } else {
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = outcome.errorMessage
                                ?: "Bu yayın akışı şu anda yanıt vermiyor.",
                            isPermanentError = outcome.isPermanent
                        )
                    }
                }
            }
        } else {
            prepareMediaSource(url, currentSourceMode, currentNetworkProfile)
        }
    }

    private fun preflightHlsUrl(url: String): PreflightOutcome {
        val primaryResult = probeHlsEndpoint(url, useCompat = false)
        if (primaryResult.playableUrl != null) {
            return primaryResult.toOutcome()
        }

        // If browser UA/HTTP2 was rejected (400/403/406) or returned HTML, test HTTP/1.1 + VLC UA
        if (primaryResult.shouldTryCompat) {
            val compatResult = probeHlsEndpoint(url, useCompat = true)
            if (compatResult.playableUrl != null) {
                return compatResult.copy(useCompatProfile = true).toOutcome()
            }
        }

        // Check chunklist -> playlist fallback if 404/410
        if (primaryResult.httpCode == 404 || primaryResult.httpCode == 410) {
            resolvePlaylistFallbackUrl(url)?.let { playlistFallback ->
                val fb = probeHlsEndpoint(playlistFallback, useCompat = false)
                if (fb.playableUrl != null) return fb.toOutcome()
            }
            resolveXtreamTsFallbackUrl(url)?.let { tsFallback ->
                if (isFallbackReachable(tsFallback, useCompat = true)) {
                    return PreflightOutcome(
                        playableUrl = tsFallback,
                        useCompatProfile = true,
                        useProgressiveMode = true
                    )
                }
            }
        }

        return PreflightOutcome(
            errorMessage = primaryResult.errorMessage ?: "Yayın kaynağı şu anda ulaşılamıyor.",
            isPermanent = true
        )
    }

    private data class EndpointProbeResult(
        val playableUrl: String? = null,
        val useCompatProfile: Boolean = false,
        val useProgressiveMode: Boolean = false,
        val shouldTryCompat: Boolean = false,
        val httpCode: Int? = null,
        val errorMessage: String? = null
    ) {
        fun toOutcome() = PreflightOutcome(
            playableUrl = playableUrl,
            useCompatProfile = useCompatProfile,
            useProgressiveMode = useProgressiveMode,
            errorMessage = errorMessage,
            isPermanent = playableUrl == null
        )
    }

    private fun probeHlsEndpoint(url: String, useCompat: Boolean): EndpointProbeResult {
        val client = if (useCompat) preflightCompatClient else preflightPrimaryClient
        val ua = if (useCompat) VLC_USER_AGENT else BROWSER_USER_AGENT
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", ua)
                .header("Accept", "*/*")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val code = resp.code
                    return EndpointProbeResult(
                        httpCode = code,
                        shouldTryCompat = !useCompat && (code == 400 || code == 403 || code == 406),
                        errorMessage = formatHttpErrorMessage(code)
                    )
                }
                val finalUrl = resp.request.url.toString()
                val contentType = resp.header("Content-Type")?.lowercase().orEmpty()
                val body = resp.body ?: return EndpointProbeResult(playableUrl = url, useCompatProfile = useCompat)
                val bytes = ByteArray(12 * 1024)
                val readCount = body.byteStream().use { stream ->
                    var total = 0
                    while (total < bytes.size) {
                        val n = stream.read(bytes, total, bytes.size - total)
                        if (n <= 0) break
                        total += n
                    }
                    total
                }
                if (readCount <= 0) {
                    return EndpointProbeResult(
                        shouldTryCompat = !useCompat,
                        errorMessage = "Yayın akışı boş yanıt döndürdü."
                    )
                }

                // Raw MPEG-TS bytes served on an .m3u8 URL
                if ((bytes[0] == 0x47.toByte() && readCount >= 188) || contentType.contains("video/mp2t")) {
                    return EndpointProbeResult(
                        playableUrl = url,
                        useCompatProfile = useCompat,
                        useProgressiveMode = true
                    )
                }

                val text = String(bytes, 0, readCount, Charsets.UTF_8)
                val lower = text.lowercase()
                if ("<html" in lower || "<!doctype" in lower || "<head" in lower) {
                    return EndpointProbeResult(
                        shouldTryCompat = !useCompat,
                        errorMessage = "Bu yayın akışı şu anda bozuk veya desteklenmeyen biçimde."
                    )
                }

                // If master playlist points to child playlists, verify at least one child is not 404/410/530
                if (text.contains("#EXT-X-STREAM-INF", ignoreCase = true)) {
                    val childUris = text.lineSequence()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() && !it.startsWith("#") }
                        .take(3)
                        .toList()
                    if (childUris.isNotEmpty()) {
                        var lastChildCode: Int? = null
                        var anyReachable = false
                        for (rel in childUris) {
                            val resolvedChild = runCatching { URI(finalUrl).resolve(rel).toString() }.getOrNull()
                                ?: continue
                            val childCode = checkHttpStatus(resolvedChild, client, ua)
                            if (childCode != null && childCode in 200..299) {
                                anyReachable = true
                                break
                            }
                            if (childCode != null) {
                                lastChildCode = childCode
                            }
                        }
                        if (!anyReachable && lastChildCode != null && isPermanentHttpCode(lastChildCode)) {
                            return EndpointProbeResult(
                                httpCode = lastChildCode,
                                errorMessage = formatHttpErrorMessage(lastChildCode)
                            )
                        }
                    }
                }

                EndpointProbeResult(playableUrl = url, useCompatProfile = useCompat)
            }
        } catch (_: UnknownHostException) {
            EndpointProbeResult(
                errorMessage = "Yayın sunucusu çözümlenemedi. İnternet bağlantısını kontrol edin."
            )
        } catch (_: SocketTimeoutException) {
            // Let ExoPlayer handle slow streams on direct playback rather than rejecting prematurely on timeout
            EndpointProbeResult(playableUrl = url, useCompatProfile = useCompat)
        } catch (_: SSLException) {
            EndpointProbeResult(
                errorMessage = "Güvenli bağlantı (SSL) kurulamadı."
            )
        } catch (_: Exception) {
            EndpointProbeResult(playableUrl = url, useCompatProfile = useCompat)
        }
    }

    private fun checkHttpStatus(url: String, client: OkHttpClient, ua: String): Int? {
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", ua)
                .header("Accept", "*/*")
                .build()
            client.newCall(req).execute().use { resp -> resp.code }
        }.getOrNull()
    }

    private fun isFallbackReachable(url: String, useCompat: Boolean): Boolean {
        val client = if (useCompat) preflightCompatClient else preflightPrimaryClient
        val ua = if (useCompat) VLC_USER_AGENT else BROWSER_USER_AGENT
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", ua)
                .header("Accept", "*/*")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use false
                val ct = resp.header("Content-Type")?.lowercase().orEmpty()
                !ct.contains("text/html")
            }
        }.getOrDefault(false)
    }

    private fun prepareMediaSource(
        url: String,
        sourceMode: SourceMode,
        networkProfile: NetworkProfile
    ) {
        val player = getOrCreatePlayer()
        val itemBuilder = MediaItem.Builder().setUri(url)
        if (sourceMode == SourceMode.HLS) {
            itemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
        }
        val mediaItem = itemBuilder.build()

        val mediaSource = when (sourceMode) {
            SourceMode.HLS -> when (networkProfile) {
                NetworkProfile.PRIMARY -> primaryHlsFactory.createMediaSource(mediaItem)
                NetworkProfile.COMPAT_HTTP1_VLC -> compatHlsFactory.createMediaSource(mediaItem)
            }
            SourceMode.PROGRESSIVE -> when (networkProfile) {
                NetworkProfile.PRIMARY -> primaryProgressiveFactory.createMediaSource(mediaItem)
                NetworkProfile.COMPAT_HTTP1_VLC -> compatProgressiveFactory.createMediaSource(mediaItem)
            }
            SourceMode.AUTO -> when (networkProfile) {
                NetworkProfile.PRIMARY -> primaryAutoFactory.createMediaSource(mediaItem)
                NetworkProfile.COMPAT_HTTP1_VLC -> compatAutoFactory.createMediaSource(mediaItem)
            }
        }

        player.setMediaSource(mediaSource)
        player.prepare()
        player.playWhenReady = true
    }

    fun retry() {
        (requestedUrl ?: activeStreamUrl)?.let { playStream(it, currentIsLive) }
    }

    fun prepareForServerSwitch() {
        preflightJob?.cancel()
        retryJob?.cancel()
        _state.update { it.copy(isBuffering = true, isPlaying = false, errorMessage = null) }
    }

    fun refreshProgress() {
        val player = exoPlayer ?: return
        val dur = player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L
        val pos = player.currentPosition.coerceAtLeast(0L)
        if (dur != _state.value.durationMs || pos != _state.value.currentPositionMs) {
            _state.update { it.copy(durationMs = dur, currentPositionMs = pos) }
        }
    }

    fun seekTo(positionMs: Long) {
        val player = exoPlayer ?: return
        val dur = player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: return
        val clamped = positionMs.coerceIn(0L, dur)
        player.seekTo(clamped)
        _state.update { it.copy(currentPositionMs = clamped, durationMs = dur) }
    }

    fun seekBy(deltaMs: Long) {
        val player = exoPlayer ?: return
        val dur = player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: return
        val target = (player.currentPosition + deltaMs).coerceIn(0L, dur)
        player.seekTo(target)
        _state.update { it.copy(currentPositionMs = target, durationMs = dur) }
    }

    fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_IDLE || player.playbackState == Player.STATE_ENDED) {
                activeStreamUrl?.let { prepareMediaSource(it, currentSourceMode, currentNetworkProfile) }
                    ?: player.prepare()
            } else {
                player.play()
            }
        }
    }

    fun toggleMute() {
        val player = exoPlayer ?: return
        val nextMuted = !_state.value.isMuted
        player.volume = if (nextMuted) 0f else 1f
        _state.update { it.copy(isMuted = nextMuted) }
    }

    fun cycleAspectRatio() {
        val entries = AspectRatioOption.entries
        val nextIdx = (entries.indexOf(_state.value.aspectRatio) + 1) % entries.size
        _state.update { it.copy(aspectRatio = entries[nextIdx]) }
    }

    fun pausePlayback() {
        exoPlayer?.pause()
    }

    fun resumePlaybackIfActive() {
        val url = activeStreamUrl ?: return
        val player = exoPlayer ?: return
        if (player.playbackState == Player.STATE_IDLE || player.playbackState == Player.STATE_ENDED) {
            prepareMediaSource(url, currentSourceMode, currentNetworkProfile)
        } else {
            player.play()
        }
    }

    fun stop() {
        requestedUrl = null
        activeStreamUrl = null
        autoRetryCount = 0
        preflightJob?.cancel()
        retryJob?.cancel()
        speedMonitorJob?.cancel()
        exoPlayer?.stop()
        exoPlayer?.clearMediaItems()
        _state.update {
            PlayerUiState(aspectRatio = it.aspectRatio, isMuted = it.isMuted)
        }
    }

    fun release() {
        requestedUrl = null
        activeStreamUrl = null
        autoRetryCount = 0
        preflightJob?.cancel()
        retryJob?.cancel()
        speedMonitorJob?.cancel()
        playerScope.cancel()
        exoPlayer?.removeListener(playerListener)
        exoPlayer?.release()
        exoPlayer = null
    }
}
