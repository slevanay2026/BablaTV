package com.example.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.model.Channel
import com.example.player.BablaPlayerManager
import com.example.player.PlayerUiState
import com.example.player.SatelliteSignalInfo
import com.example.player.computeSatelliteSignal
import com.example.player.isCurrentlyOnline
import com.example.player.observeIsOnline
import com.example.ui.components.ChannelStationBadge
import com.example.ui.components.ChannelTypePillBadge
import com.example.ui.components.rememberTvFocusVisuals
import com.example.ui.components.tvScale
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BablaCrimson
import com.example.ui.theme.BablaEmerald
import com.example.ui.theme.BablaGold
import com.example.ui.theme.BablaObsidianDeep
import com.example.ui.theme.BablaOutline
import com.example.ui.theme.BablaSurface
import com.example.ui.theme.BablaSurfaceFocused
import com.example.ui.theme.BablaTextPrimary
import com.example.ui.theme.BablaTextSecondary
import kotlinx.coroutines.delay

@kotlin.OptIn(ExperimentalLayoutApi::class)
@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    channel: Channel,
    channelList: List<Channel>,
    playerManager: BablaPlayerManager,
    playerState: PlayerUiState,
    onSelectChannel: (Channel) -> Unit,
    onSwitchServer: (Int?) -> Unit = {},
    onZapNext: () -> Unit,
    onZapPrevious: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRemoveDeadChannel: ((Channel) -> Unit)? = null,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val initialOnline = remember(context) { isCurrentlyOnline(context) }
    val isOnline by remember(context) { observeIsOnline(context) }
        .collectAsStateWithLifecycle(initialValue = initialOnline)
    val snackbarHostState = remember { SnackbarHostState() }
    var wasOffline by remember { mutableStateOf(false) }

    val orderIndex = remember(channel.id, channel.streamUrl, channelList) {
        channelList.indexOfFirst {
            it.id == channel.id && (it.streamUrl == channel.streamUrl || channel.streamUrl in it.availableServers)
        }
    }
    val displayChannelNumber = if (orderIndex >= 0) orderIndex + 1 else channel.channelNumber
    val displayNumberText = displayChannelNumber.toString().padStart(2, '0')
    val prettyChannelName = remember(channel.name) { formatPrettyChannelName(channel.name) }
    val isRadioStation = remember(channel.category, channel.programTitle) {
        channel.category.startsWith("Radyo", ignoreCase = true) ||
            channel.category.startsWith("Radio", ignoreCase = true) ||
            channel.programTitle.contains("Radyo", ignoreCase = true)
    }
    val signalInfo = remember(playerState.currentSpeedBps, isOnline) {
        computeSatelliteSignal(playerState.currentSpeedBps, isOnline)
    }

    var showControls by remember { mutableStateOf(true) }
    var controlsInteractiveFocus by remember { mutableStateOf(false) }
    var showChannelDrawer by remember { mutableStateOf(false) }
    var drawerSearch by remember { mutableStateOf("") }
    var lastInteractionMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var autoFailedServers by remember(channel.id) { mutableStateOf(emptySet<Int>()) }
    var failoverBannerText by remember(channel.id) { mutableStateOf<String?>(null) }

    val rootFocusRequester = remember { FocusRequester() }
    val playPauseFocusRequester = remember { FocusRequester() }
    val retryFocusRequester = remember { FocusRequester() }
    val switchServerErrorFocusRequester = remember { FocusRequester() }
    val drawerSelectedFocusRequester = remember { FocusRequester() }

    fun markInteraction() {
        lastInteractionMillis = System.currentTimeMillis()
    }

    // Monitor network connectivity while watching and notify via Snackbar
    LaunchedEffect(isOnline, strings.networkLostMessage, strings.networkRestoredMessage) {
        if (!isOnline) {
            wasOffline = true
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = strings.networkLostMessage,
                duration = SnackbarDuration.Indefinite
            )
        } else if (wasOffline) {
            wasOffline = false
            snackbarHostState.currentSnackbarData?.dismiss()
            if (playerState.errorMessage != null) {
                playerManager.retry()
            }
            snackbarHostState.showSnackbar(
                message = strings.networkRestoredMessage,
                duration = SnackbarDuration.Short
            )
        }
    }

    // Start playing whenever active channel or selected server changes
    LaunchedEffect(channel.id, channel.streamUrl, channel.isLive) {
        playerManager.playStream(channel.streamUrl, channel.isLive)
        if (!showChannelDrawer) {
            showControls = true
            controlsInteractiveFocus = false
        }
        markInteraction()
    }

    // Automatically switch to the next backup server when the active server fails
    LaunchedEffect(playerState.errorMessage, channel.id, channel.activeServerIndex, channel.serverCount) {
        if (playerState.errorMessage != null && channel.serverCount > 1) {
            val nextIdx = findNextAutoFailoverServer(
                activeIndex = channel.activeServerIndex,
                serverCount = channel.serverCount,
                failedIndices = autoFailedServers
            )
            if (nextIdx != null) {
                autoFailedServers = autoFailedServers + channel.activeServerIndex
                failoverBannerText =
                    "${strings.serverShort} ${channel.activeServerIndex + 1} -> ${strings.switchingBackupServer} (${nextIdx + 1}/${channel.serverCount})"
                playerManager.prepareForServerSwitch()
                onSwitchServer(nextIdx)
            }
        }
    }

    // Also auto-failover if a broken server stalls indefinitely in buffering state
    LaunchedEffect(
        channel.id,
        channel.activeServerIndex,
        channel.serverCount,
        playerState.isBuffering,
        playerState.isPlaying,
        playerState.errorMessage
    ) {
        if (channel.serverCount > 1 &&
            playerState.isBuffering &&
            !playerState.isPlaying &&
            playerState.errorMessage == null
        ) {
            delay(10_000L)
            val nextIdx = findNextAutoFailoverServer(
                activeIndex = channel.activeServerIndex,
                serverCount = channel.serverCount,
                failedIndices = autoFailedServers
            )
            if (nextIdx != null) {
                autoFailedServers = autoFailedServers + channel.activeServerIndex
                failoverBannerText =
                    "${strings.serverShort} ${channel.activeServerIndex + 1} -> ${strings.switchingBackupServer} (${nextIdx + 1}/${channel.serverCount})"
                playerManager.prepareForServerSwitch()
                onSwitchServer(nextIdx)
            }
        }
    }

    // Auto-dismiss the failover notice shortly after switching
    LaunchedEffect(failoverBannerText) {
        if (failoverBannerText != null) {
            delay(3_500L)
            failoverBannerText = null
        }
    }

    // Auto-hide OSD controls, signal bar, channel name, and server bar after 3s of inactivity while playing
    LaunchedEffect(
        showControls,
        lastInteractionMillis,
        playerState.isPlaying,
        showChannelDrawer,
        playerState.errorMessage
    ) {
        if (showControls && playerState.isPlaying && !showChannelDrawer && playerState.errorMessage == null) {
            delay(3_000L)
            showControls = false
            controlsInteractiveFocus = false
        }
    }

    // Poll VOD playback progress only while OSD controls are visible
    LaunchedEffect(showControls, channel.id, channel.isLive) {
        if (showControls && !channel.isLive) {
            while (true) {
                playerManager.refreshProgress()
                delay(500)
            }
        }
    }

    // Coordinate TV remote focus across Error Overlay, Channel Drawer, OSD Controls, and Video Root
    LaunchedEffect(
        showControls,
        controlsInteractiveFocus,
        showChannelDrawer,
        playerState.errorMessage,
        channel.id,
        channel.serverCount
    ) {
        when {
            showChannelDrawer -> {
                delay(60)
                runCatching { drawerSelectedFocusRequester.requestFocus() }
            }
            playerState.errorMessage != null -> {
                delay(40)
                if (channel.serverCount > 1) {
                    runCatching { switchServerErrorFocusRequester.requestFocus() }
                } else {
                    runCatching { retryFocusRequester.requestFocus() }
                }
            }
            showControls && controlsInteractiveFocus -> {
                delay(40)
                runCatching { playPauseFocusRequester.requestFocus() }
            }
            else -> {
                runCatching { rootFocusRequester.requestFocus() }
            }
        }
    }

    // Clean back handling for TV remote and Android system back
    BackHandler {
        when {
            showChannelDrawer -> {
                showChannelDrawer = false
                controlsInteractiveFocus = false
                runCatching { rootFocusRequester.requestFocus() }
            }
            showControls -> {
                showControls = false
                controlsInteractiveFocus = false
                runCatching { rootFocusRequester.requestFocus() }
            }
            else -> onBack()
        }
    }

    val player = remember(playerManager) { playerManager.getOrCreatePlayer() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                markInteraction()
                when (keyEvent.nativeKeyEvent.keyCode) {
                    AndroidKeyEvent.KEYCODE_CHANNEL_UP,
                    AndroidKeyEvent.KEYCODE_PAGE_UP -> {
                        onZapNext()
                        true
                    }
                    AndroidKeyEvent.KEYCODE_CHANNEL_DOWN,
                    AndroidKeyEvent.KEYCODE_PAGE_DOWN -> {
                        onZapPrevious()
                        true
                    }
                    AndroidKeyEvent.KEYCODE_MEDIA_NEXT -> {
                        onZapNext()
                        true
                    }
                    AndroidKeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                        onZapPrevious()
                        true
                    }
                    AndroidKeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                        playerManager.togglePlayPause()
                        showControls = true
                        controlsInteractiveFocus = true
                        true
                    }
                    AndroidKeyEvent.KEYCODE_MEDIA_PLAY -> {
                        playerManager.resumePlaybackIfActive()
                        showControls = true
                        controlsInteractiveFocus = true
                        true
                    }
                    AndroidKeyEvent.KEYCODE_MEDIA_PAUSE -> {
                        playerManager.pausePlayback()
                        showControls = true
                        controlsInteractiveFocus = true
                        true
                    }
                    AndroidKeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                        if (!channel.isLive) {
                            playerManager.seekBy(10_000L)
                            showControls = true
                            controlsInteractiveFocus = true
                            true
                        } else {
                            false
                        }
                    }
                    AndroidKeyEvent.KEYCODE_MEDIA_REWIND -> {
                        if (!channel.isLive) {
                            playerManager.seekBy(-10_000L)
                            showControls = true
                            controlsInteractiveFocus = true
                            true
                        } else {
                            false
                        }
                    }
                    AndroidKeyEvent.KEYCODE_VOLUME_MUTE,
                    AndroidKeyEvent.KEYCODE_MUTE -> {
                        playerManager.toggleMute()
                        showControls = true
                        controlsInteractiveFocus = false
                        true
                    }
                    AndroidKeyEvent.KEYCODE_MENU,
                    AndroidKeyEvent.KEYCODE_INFO -> {
                        if (showChannelDrawer) {
                            showChannelDrawer = false
                            controlsInteractiveFocus = false
                        } else {
                            val nextVisible = !showControls
                            showControls = nextVisible
                            controlsInteractiveFocus = nextVisible
                        }
                        true
                    }
                    AndroidKeyEvent.KEYCODE_GUIDE -> {
                        showControls = false
                        controlsInteractiveFocus = false
                        showChannelDrawer = !showChannelDrawer
                        true
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_UP -> {
                        if (!showChannelDrawer && playerState.errorMessage == null && (!showControls || !controlsInteractiveFocus)) {
                            onZapPrevious()
                            true
                        } else {
                            false
                        }
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_DOWN -> {
                        if (!showChannelDrawer && playerState.errorMessage == null && (!showControls || !controlsInteractiveFocus)) {
                            onZapNext()
                            true
                        } else {
                            false
                        }
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (!showChannelDrawer && playerState.errorMessage == null && (!showControls || !controlsInteractiveFocus)) {
                            showControls = false
                            controlsInteractiveFocus = false
                            showChannelDrawer = true
                            true
                        } else {
                            false
                        }
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (showChannelDrawer) {
                            showChannelDrawer = false
                            controlsInteractiveFocus = false
                            runCatching { rootFocusRequester.requestFocus() }
                            true
                        } else if (playerState.errorMessage == null && (!showControls || !controlsInteractiveFocus)) {
                            showControls = true
                            controlsInteractiveFocus = true
                            true
                        } else {
                            false
                        }
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_CENTER,
                    AndroidKeyEvent.KEYCODE_ENTER,
                    AndroidKeyEvent.KEYCODE_NUMPAD_ENTER,
                    AndroidKeyEvent.KEYCODE_BUTTON_A,
                    AndroidKeyEvent.KEYCODE_SPACE -> {
                        if (!showChannelDrawer && playerState.errorMessage == null && (!showControls || !controlsInteractiveFocus)) {
                            showControls = false
                            controlsInteractiveFocus = false
                            showChannelDrawer = true
                            true
                        } else {
                            false
                        }
                    }
                    else -> false
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                markInteraction()
                if (showChannelDrawer) {
                    showChannelDrawer = false
                    controlsInteractiveFocus = false
                } else {
                    val nextVisible = !showControls
                    showControls = nextVisible
                    controlsInteractiveFocus = nextVisible
                }
            }
            .testTag("player_screen_root")
    ) {
        // Hardware-accelerated Media3 SurfaceView PlayerView (lowest memory, crispest TV rendering)
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    keepScreenOn = true
                    setKeepContentOnPlayerReset(false)
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                    this.player = player
                }
            },
            update = { view ->
                if (view.player !== player) {
                    view.player = player
                }
                view.resizeMode = playerState.aspectRatio.resizeMode
            },
            onRelease = { view ->
                view.player = null
            },
            modifier = Modifier.fillMaxSize()
        )

        // Radio Now-Playing Center Visual when playing audio-only radio streams
        if (isRadioStation &&
            playerState.videoWidth == 0 &&
            playerState.videoHeight == 0 &&
            playerState.errorMessage == null &&
            !playerState.isBuffering
        ) {
            val stationAccent = Color(channel.badgeColorHex)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                stationAccent.copy(alpha = 0.24f),
                                BablaObsidianDeep
                            )
                        )
                    )
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BablaSurface.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, stationAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .padding(24.dp)
                        .widthIn(max = 360.dp)
                        .testTag("player_radio_visual")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(stationAccent.copy(alpha = 0.18f))
                                .border(1.5.dp, stationAccent.copy(alpha = 0.65f), CircleShape)
                        ) {
                            ChannelStationBadge(channel = channel, modifier = Modifier.size(56.dp))
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(BablaEmerald.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Radio,
                                contentDescription = null,
                                tint = BablaEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = channel.programTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = BablaEmerald
                            )
                        }
                        Text(
                            text = prettyChannelName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = BablaTextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$displayNumberText • ${strings.categoryLabel(channel.category)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BablaTextSecondary
                        )
                    }
                }
            }
        }

        // Buffering Indicator
        if (playerState.isBuffering && playerState.errorMessage == null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BablaObsidianDeep.copy(alpha = 0.82f))
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                CircularProgressIndicator(
                    color = BablaGold,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (channel.serverCount > 1) {
                        "${strings.buffering} (${strings.serverShort} ${channel.activeServerIndex + 1}/${channel.serverCount})"
                    } else {
                        strings.buffering
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = BablaTextPrimary
                )
                if (channel.serverCount > 1) {
                    val nextNum = ((channel.activeServerIndex + 1) % channel.serverCount) + 1
                    val bufServerFocus = rememberTvFocusVisuals(focusedBorderColor = BablaGold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        onClick = {
                            markInteraction()
                            onSwitchServer(null)
                        },
                        interactionSource = bufServerFocus.interactionSource,
                        shape = RoundedCornerShape(20.dp),
                        color = if (bufServerFocus.isFocused) BablaCrimson else BablaSurface,
                        border = BorderStroke(1.dp, BablaCrimson.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .height(48.dp)
                            .tvScale(bufServerFocus.scale)
                            .testTag("player_buffering_switch_server")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = strings.switchServer,
                                tint = if (bufServerFocus.isFocused) BablaObsidianDeep else BablaCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${strings.switchServer} ($nextNum/${channel.serverCount})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (bufServerFocus.isFocused) BablaObsidianDeep else BablaTextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Auto-failover status notice banner
        AnimatedVisibility(
            visible = failoverBannerText != null && playerState.errorMessage == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 74.dp, start = 16.dp, end = 16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BablaObsidianDeep.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, BablaCrimson.copy(alpha = 0.8f)),
                modifier = Modifier.testTag("player_failover_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = null,
                        tint = BablaCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = failoverBannerText.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = BablaTextPrimary
                    )
                }
            }
        }

        // Stream Error Overlay with quick Switch Server, Retry & Next Channel
        playerState.errorMessage?.let { errorMsg ->
            val retryFocus = rememberTvFocusVisuals(focusedBorderColor = BablaGold)
            val switchServerFocus = rememberTvFocusVisuals(focusedBorderColor = BablaGold)
            val nextFocus = rememberTvFocusVisuals(
                unfocusedBorderColor = BablaGold.copy(alpha = 0.7f),
                focusedBorderColor = BablaGold
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BablaSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, BablaCrimson.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .focusGroup()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = strings.playerErrorTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = BablaTextPrimary
                    )
                    if (channel.serverCount > 1) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${strings.serverShort} ${channel.activeServerIndex + 1} / ${channel.serverCount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = BablaCrimson
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BablaTextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (channel.serverCount > 1) {
                            val nextServerNum = ((channel.activeServerIndex + 1) % channel.serverCount) + 1
                            Button(
                                onClick = {
                                    markInteraction()
                                    onSwitchServer(null)
                                },
                                interactionSource = switchServerFocus.interactionSource,
                                border = if (switchServerFocus.isFocused) BorderStroke(2.dp, BablaGold) else null,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (switchServerFocus.isFocused) BablaCrimson else BablaCrimson.copy(alpha = 0.92f),
                                    contentColor = BablaObsidianDeep
                                ),
                                modifier = Modifier
                                    .focusRequester(switchServerErrorFocusRequester)
                                    .tvScale(switchServerFocus.scale)
                                    .testTag("player_error_switch_server_button")
                            ) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${strings.switchServer} ($nextServerNum/${channel.serverCount})")
                            }

                            OutlinedButton(
                                onClick = { playerManager.retry() },
                                interactionSource = retryFocus.interactionSource,
                                border = retryFocus.borderStroke,
                                modifier = Modifier
                                    .focusRequester(retryFocusRequester)
                                    .tvScale(retryFocus.scale)
                                    .testTag("player_retry_button")
                            ) {
                                Icon(
                                    Icons.Filled.Refresh,
                                    contentDescription = null,
                                    tint = BablaTextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.retry, color = BablaTextPrimary)
                            }
                        } else {
                            Button(
                                onClick = { playerManager.retry() },
                                interactionSource = retryFocus.interactionSource,
                                border = if (retryFocus.isFocused) BorderStroke(2.dp, BablaGold) else null,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (retryFocus.isFocused) BablaCrimson else BablaCrimson.copy(alpha = 0.9f),
                                    contentColor = BablaObsidianDeep
                                ),
                                modifier = Modifier
                                    .focusRequester(retryFocusRequester)
                                    .tvScale(retryFocus.scale)
                                    .testTag("player_retry_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.retry)
                            }
                        }

                        OutlinedButton(
                            onClick = onZapNext,
                            interactionSource = nextFocus.interactionSource,
                            border = nextFocus.borderStroke,
                            modifier = Modifier
                                .tvScale(nextFocus.scale)
                                .testTag("player_error_next_button")
                        ) {
                            Text(
                                text = strings.nextChannel,
                                color = if (nextFocus.isFocused) BablaTextPrimary else BablaGold
                            )
                        }

                        if (onRemoveDeadChannel != null) {
                            val deleteFocus = rememberTvFocusVisuals(
                                unfocusedBorderColor = BablaCrimson.copy(alpha = 0.65f),
                                focusedBorderColor = BablaCrimson
                            )
                            OutlinedButton(
                                onClick = { onRemoveDeadChannel(channel) },
                                interactionSource = deleteFocus.interactionSource,
                                border = deleteFocus.borderStroke,
                                modifier = Modifier
                                    .tvScale(deleteFocus.scale)
                                    .testTag("player_error_delete_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = strings.deleteChannel,
                                    tint = BablaCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.deleteChannel,
                                    color = BablaCrimson
                                )
                            }
                        }
                    }
                }
            }
        }

        // Top & Bottom OSD Controls
        AnimatedVisibility(
            visible = showControls && !showChannelDrawer && playerState.errorMessage == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .focusGroup()
                    .onFocusChanged { if (it.hasFocus) markInteraction() }
            ) {
                // Top Scrim & Header Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
                            )
                        )
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusGroup()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            OsdIconButton(
                                icon = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(id = R.string.cd_back),
                                onClick = onBack,
                                testTag = "player_back_button"
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            ChannelStationBadge(channel = channel, modifier = Modifier.size(38.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "$displayNumberText • $prettyChannelName",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BablaTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ChannelTypePillBadge(channel = channel)
                                    Text(
                                        text = strings.categoryLabel(channel.category),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BablaTextSecondary
                                    )
                                    Text(
                                        text = playerState.qualityLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BablaEmerald,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BablaEmerald.copy(alpha = 0.16f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (channelList.size > 1) {
                                OsdLabeledButton(
                                    icon = Icons.AutoMirrored.Filled.List,
                                    label = strings.channelsLabel,
                                    onClick = {
                                        markInteraction()
                                        showChannelDrawer = true
                                    },
                                    testTag = "player_top_channels_button"
                                )
                            }
                            OsdIconButton(
                                icon = if (channel.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = stringResource(id = R.string.cd_favorite_toggle),
                                tint = if (channel.isFavorite) BablaGold else BablaTextPrimary,
                                onClick = {
                                    markInteraction()
                                    onToggleFavorite()
                                },
                                testTag = "player_favorite_button"
                            )
                        }
                    }
                }

                // Bottom Scrim & Transport Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                            )
                        )
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .focusGroup()
                ) {
                    if (!channel.isLive && playerState.durationMs > 0L) {
                        val sliderInteraction = remember { MutableInteractionSource() }
                        val sliderFocused by sliderInteraction.collectIsFocusedAsState()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (sliderFocused) {
                                        Modifier.border(1.5.dp, BablaGold, RoundedCornerShape(12.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = formatDurationMs(playerState.currentPositionMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = BablaTextPrimary
                            )
                            Slider(
                                value = playerState.currentPositionMs.toFloat(),
                                onValueChange = { pos ->
                                    markInteraction()
                                    playerManager.seekTo(pos.toLong())
                                },
                                valueRange = 0f..playerState.durationMs.toFloat().coerceAtLeast(1f),
                                interactionSource = sliderInteraction,
                                colors = SliderDefaults.colors(
                                    thumbColor = BablaGold,
                                    activeTrackColor = BablaCrimson,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .onPreviewKeyEvent { keyEvent ->
                                        if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                        when (keyEvent.nativeKeyEvent.keyCode) {
                                            AndroidKeyEvent.KEYCODE_DPAD_LEFT -> {
                                                markInteraction()
                                                playerManager.seekBy(-10_000L)
                                                true
                                            }
                                            AndroidKeyEvent.KEYCODE_DPAD_RIGHT -> {
                                                markInteraction()
                                                playerManager.seekBy(10_000L)
                                                true
                                            }
                                            else -> false
                                        }
                                    }
                                    .testTag("player_vod_slider")
                            )
                            Text(
                                text = formatDurationMs(playerState.durationMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = BablaTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (channel.serverCount > 1) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .focusGroup()
                        ) {
                            repeat(channel.serverCount) { srvIdx ->
                                val isCurrentServer = srvIdx == channel.activeServerIndex
                                val srvFocus = rememberTvFocusVisuals(
                                    selected = isCurrentServer,
                                    unfocusedBorderColor = BablaOutline.copy(alpha = 0.5f)
                                )
                                Surface(
                                    onClick = {
                                        markInteraction()
                                        if (!isCurrentServer) {
                                            onSwitchServer(srvIdx)
                                        }
                                    },
                                    interactionSource = srvFocus.interactionSource,
                                    shape = RoundedCornerShape(18.dp),
                                    color = when {
                                        isCurrentServer -> BablaCrimson
                                        srvFocus.isFocused -> BablaSurfaceFocused
                                        else -> BablaSurface.copy(alpha = 0.85f)
                                    },
                                    border = if (isCurrentServer && !srvFocus.isFocused) null else srvFocus.borderStroke,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .tvScale(srvFocus.scale)
                                        .testTag("player_server_chip_$srvIdx")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.SwapHoriz,
                                            contentDescription = "${strings.serverShort} ${srvIdx + 1}",
                                            tint = if (isCurrentServer) BablaObsidianDeep else BablaTextPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${strings.serverShort} ${srvIdx + 1}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isCurrentServer) BablaObsidianDeep else BablaTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SatelliteSignalMeterStrip(
                        channelNumberText = displayNumberText,
                        totalChannels = channelList.size,
                        channelName = prettyChannelName,
                        signalInfo = signalInfo,
                        isOnline = isOnline,
                        signalLabel = strings.signalLabel,
                        noSignalLabel = strings.noSignal
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusGroup()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OsdIconButton(
                                icon = Icons.Filled.SkipPrevious,
                                contentDescription = stringResource(id = R.string.cd_prev_channel),
                                onClick = {
                                    markInteraction()
                                    onZapPrevious()
                                },
                                testTag = "player_prev_button"
                            )
                            if (!channel.isLive) {
                                OsdIconButton(
                                    icon = Icons.Filled.Replay10,
                                    contentDescription = "10 saniye geri sar",
                                    onClick = {
                                        markInteraction()
                                        playerManager.seekBy(-10_000L)
                                    },
                                    testTag = "player_replay_10_button"
                                )
                            }
                            OsdIconButton(
                                icon = if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = stringResource(id = R.string.cd_play_pause),
                                containerColor = BablaCrimson,
                                tint = BablaObsidianDeep,
                                onClick = {
                                    markInteraction()
                                    playerManager.togglePlayPause()
                                },
                                modifier = Modifier.focusRequester(playPauseFocusRequester),
                                testTag = "player_play_pause_button"
                            )
                            if (!channel.isLive) {
                                OsdIconButton(
                                    icon = Icons.Filled.Forward10,
                                    contentDescription = "10 saniye ileri sar",
                                    onClick = {
                                        markInteraction()
                                        playerManager.seekBy(10_000L)
                                    },
                                    testTag = "player_forward_10_button"
                                )
                            }
                            OsdIconButton(
                                icon = Icons.Filled.SkipNext,
                                contentDescription = stringResource(id = R.string.cd_next_channel),
                                onClick = {
                                    markInteraction()
                                    onZapNext()
                                },
                                testTag = "player_next_button"
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OsdLabeledButton(
                                icon = Icons.Filled.AspectRatio,
                                label = playerState.aspectRatio.label,
                                onClick = {
                                    markInteraction()
                                    playerManager.cycleAspectRatio()
                                },
                                testTag = "player_aspect_button"
                            )
                            OsdIconButton(
                                icon = if (playerState.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(id = R.string.cd_mute),
                                onClick = {
                                    markInteraction()
                                    playerManager.toggleMute()
                                },
                                testTag = "player_mute_button"
                            )
                            OsdLabeledButton(
                                icon = Icons.AutoMirrored.Filled.List,
                                label = strings.channelsLabel,
                                onClick = {
                                    markInteraction()
                                    showChannelDrawer = true
                                },
                                testTag = "player_channels_button"
                            )
                        }
                    }
                }
            }
        }

        // OSD auto-hides completely after 3 seconds so video playback remains unobstructed

        // Quick Channel List Sidebar (available anytime while playback continues)
        AnimatedVisibility(
            visible = showChannelDrawer,
            enter = slideInHorizontally { -it } + fadeIn(),
            exit = slideOutHorizontally { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            val filteredChannels = remember(channelList, drawerSearch, strings) {
                val q = drawerSearch.trim()
                if (q.isEmpty()) channelList
                else channelList.filter {
                    it.name.contains(q, ignoreCase = true) ||
                        it.category.contains(q, ignoreCase = true) ||
                        strings.categoryLabel(it.category).contains(q, ignoreCase = true)
                }
            }

            Surface(
                color = BablaObsidianDeep.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, BablaOutline),
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .widthIn(max = 320.dp)
                    .fillMaxHeight()
                    .focusGroup()
                    .testTag("player_channel_drawer")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${strings.channelsLabel} (${filteredChannels.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = BablaGold
                        )
                        OsdIconButton(
                            icon = Icons.Filled.Close,
                            contentDescription = strings.closeMenu,
                            onClick = {
                                showChannelDrawer = false
                                runCatching { rootFocusRequester.requestFocus() }
                            },
                            testTag = "player_close_drawer_button"
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = drawerSearch,
                        onValueChange = { drawerSearch = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = strings.search,
                                color = BablaTextSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = BablaTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (drawerSearch.isNotEmpty()) {
                                Surface(
                                    onClick = { drawerSearch = "" },
                                    shape = CircleShape,
                                    color = Color.Transparent,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = strings.search,
                                            tint = BablaTextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BablaGold,
                            unfocusedBorderColor = BablaOutline,
                            focusedContainerColor = BablaSurface,
                            unfocusedContainerColor = BablaSurface,
                            focusedTextColor = BablaTextPrimary,
                            unfocusedTextColor = BablaTextPrimary,
                            cursorColor = BablaGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_drawer_search")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val drawerListState = rememberLazyListState()
                    LaunchedEffect(showChannelDrawer, channel.id, channel.streamUrl) {
                        if (showChannelDrawer) {
                            val activeIdx = filteredChannels.indexOfFirst {
                                it.id == channel.id && (it.streamUrl == channel.streamUrl || channel.streamUrl in it.availableServers)
                            }
                            if (activeIdx >= 0) {
                                drawerListState.scrollToItem(activeIdx)
                            }
                        }
                    }

                    if (filteredChannels.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Text(
                                text = strings.nothing,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BablaTextSecondary
                            )
                        }
                    } else {
                        LazyColumn(
                            state = drawerListState,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .focusGroup()
                        ) {
                            itemsIndexed(
                                items = filteredChannels,
                                key = { idx, item -> "zap_${idx}_${item.id}" }
                            ) { idx, item ->
                                val isSelected = item.id == channel.id &&
                                    (item.streamUrl == channel.streamUrl || channel.streamUrl in item.availableServers)
                                val focusVisuals = rememberTvFocusVisuals(selected = isSelected)
                                val prettyDrawerName = remember(item.name) { formatPrettyChannelName(item.name) }
                                val listOrderNum = remember(item.id, item.streamUrl, channelList) {
                                    val pos = channelList.indexOfFirst {
                                        it.id == item.id && (it.streamUrl == item.streamUrl || item.streamUrl in it.availableServers)
                                    }
                                    if (pos >= 0) pos + 1 else idx + 1
                                }
                                Surface(
                                    onClick = {
                                        markInteraction()
                                        onSelectChannel(item)
                                    },
                                    interactionSource = focusVisuals.interactionSource,
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected || focusVisuals.isFocused) BablaSurfaceFocused else BablaSurface,
                                    border = focusVisuals.borderStroke,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (isSelected) Modifier.focusRequester(drawerSelectedFocusRequester)
                                            else Modifier
                                        )
                                        .tvScale(focusVisuals.scale)
                                        .testTag("zap_item_${item.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        ChannelStationBadge(
                                            channel = item,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${listOrderNum.toString().padStart(2, '0')}. $prettyDrawerName",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontSize = 13.sp,
                                                    lineHeight = 16.sp
                                                ),
                                                color = if (isSelected) BablaCrimson else BablaTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = strings.categoryLabel(item.category),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    color = BablaTextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (item.serverCount > 1) {
                                                    Text(
                                                        text = "• ${item.serverCount} ${strings.serversSuffix}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                        color = BablaEmerald
                                                    )
                                                }
                                            }
                                        }
                                        if (item.isFavorite) {
                                            Icon(
                                                Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = BablaGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Network connectivity Snackbar overlay (visible above bottom controls/HUD when offline/restored)
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 16.dp, end = 16.dp, bottom = 74.dp)
                .testTag("player_network_snackbar")
        ) { data ->
            Snackbar(
                shape = RoundedCornerShape(16.dp),
                containerColor = BablaObsidianDeep.copy(alpha = 0.95f),
                contentColor = BablaTextPrimary,
                modifier = Modifier.border(
                    width = 1.dp,
                    color = if (!isOnline) BablaCrimson else BablaEmerald,
                    shape = RoundedCornerShape(16.dp)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isOnline) {
                        Icon(
                            imageVector = Icons.Filled.WifiOff,
                            contentDescription = null,
                            tint = BablaCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BablaTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun OsdIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = BablaTextPrimary,
    containerColor: Color = BablaSurface.copy(alpha = 0.8f),
    testTag: String
) {
    val focusVisuals = rememberTvFocusVisuals(unfocusedBorderColor = BablaOutline.copy(alpha = 0.5f))
    Surface(
        onClick = onClick,
        interactionSource = focusVisuals.interactionSource,
        shape = CircleShape,
        color = if (focusVisuals.isFocused) BablaSurfaceFocused else containerColor,
        border = focusVisuals.borderStroke,
        modifier = modifier
            .size(48.dp)
            .tvScale(focusVisuals.scale)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (focusVisuals.isFocused) BablaTextPrimary else tint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun OsdLabeledButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val focusVisuals = rememberTvFocusVisuals(unfocusedBorderColor = BablaOutline.copy(alpha = 0.5f))
    Surface(
        onClick = onClick,
        interactionSource = focusVisuals.interactionSource,
        shape = RoundedCornerShape(24.dp),
        color = if (focusVisuals.isFocused) BablaSurfaceFocused else BablaSurface.copy(alpha = 0.8f),
        border = focusVisuals.borderStroke,
        modifier = Modifier
            .height(48.dp)
            .tvScale(focusVisuals.scale)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = BablaTextPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = BablaTextPrimary
            )
        }
    }
}

private fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSec / 3600L
    val minutes = (totalSec % 3600L) / 60L
    val seconds = totalSec % 60L
    return if (hours > 0L) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}

internal fun findNextAutoFailoverServer(
    activeIndex: Int,
    serverCount: Int,
    failedIndices: Set<Int>
): Int? {
    if (serverCount <= 1) return null
    val updatedFailed = failedIndices + activeIndex
    for (offset in 1 until serverCount) {
        val candidate = (activeIndex + offset) % serverCount
        if (candidate !in updatedFailed) return candidate
    }
    return null
}

@Composable
private fun signalAccentColor(bars: Int, isOnline: Boolean): Color {
    val target = when {
        !isOnline || bars <= 0 -> BablaCrimson
        bars <= 2 -> BablaCrimson
        bars == 3 -> BablaGold
        else -> BablaEmerald
    }
    val animated by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 320),
        label = "signal_color"
    )
    return animated
}

@Composable
private fun SatelliteDishIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(16.dp)) {
        val stroke = 1.6.dp.toPx()
        // Dish parabola arc
        drawArc(
            color = tint,
            startAngle = 125f,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = Offset(size.width * 0.08f, size.height * 0.14f),
            size = Size(size.width * 0.7f, size.height * 0.7f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // LNB arm + receiver dot
        drawLine(
            color = tint,
            start = Offset(size.width * 0.36f, size.height * 0.56f),
            end = Offset(size.width * 0.68f, size.height * 0.34f),
            strokeWidth = stroke * 0.85f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = tint,
            radius = stroke * 0.9f,
            center = Offset(size.width * 0.70f, size.height * 0.32f)
        )
        // Base stand
        drawLine(
            color = tint,
            start = Offset(size.width * 0.24f, size.height * 0.88f),
            end = Offset(size.width * 0.54f, size.height * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Signal arcs radiating from LNB
        drawArc(
            color = tint.copy(alpha = 0.8f),
            startAngle = -55f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(size.width * 0.60f, size.height * 0.14f),
            size = Size(size.width * 0.34f, size.height * 0.34f),
            style = Stroke(width = stroke * 0.75f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun SatelliteSignalBars(
    bars: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val activeBars by animateFloatAsState(
        targetValue = bars.toFloat(),
        animationSpec = tween(durationMillis = 300),
        label = "signal_bars"
    )
    Canvas(modifier = modifier.size(width = 22.dp, height = 14.dp)) {
        val count = 5
        val gap = 2.dp.toPx()
        val barWidth = (size.width - gap * (count - 1)) / count
        for (i in 0 until count) {
            val fraction = (i + 1) / count.toFloat()
            val barHeight = size.height * (0.28f + 0.72f * fraction)
            val isLit = (i + 1) <= activeBars + 0.2f
            val left = i * (barWidth + gap)
            val top = size.height - barHeight
            drawRoundRect(
                color = if (isLit) accentColor else Color.White.copy(alpha = 0.22f),
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx())
            )
        }
    }
}

@Composable
private fun SatelliteLedMeter(
    strengthPercent: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val animatedPct by animateFloatAsState(
        targetValue = strengthPercent.coerceIn(0, 100) / 100f,
        animationSpec = tween(durationMillis = 350),
        label = "led_meter"
    )
    Canvas(modifier = modifier.size(width = 78.dp, height = 10.dp)) {
        val segments = 10
        val gap = 2.dp.toPx()
        val segWidth = (size.width - gap * (segments - 1)) / segments
        val litCount = (animatedPct * segments).toInt()
        for (i in 0 until segments) {
            val isLit = i < litCount
            val segColor = when {
                !isLit -> Color.White.copy(alpha = 0.16f)
                i < 3 -> BablaCrimson
                i < 6 -> BablaGold
                else -> accentColor
            }
            drawRoundRect(
                color = segColor,
                topLeft = Offset(i * (segWidth + gap), 0f),
                size = Size(segWidth, size.height),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
            )
        }
    }
}

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SatelliteSignalMeterStrip(
    channelNumberText: String,
    totalChannels: Int,
    channelName: String,
    signalInfo: SatelliteSignalInfo,
    isOnline: Boolean,
    signalLabel: String,
    noSignalLabel: String
) {
    val accent = signalAccentColor(signalInfo.bars, isOnline)
    val speedStatus = if (!isOnline || signalInfo.strengthPercent == 0) {
        noSignalLabel
    } else {
        "${signalInfo.strengthPercent}% • ${signalInfo.formattedSpeed}"
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = BablaObsidianDeep.copy(alpha = 0.80f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("player_satellite_osd_meter")
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                SatelliteDishIcon(tint = accent)
                Text(
                    text = signalLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = accent
                )
                SatelliteLedMeter(strengthPercent = signalInfo.strengthPercent, accentColor = accent)
                SatelliteSignalBars(bars = signalInfo.bars, accentColor = accent)
                Text(
                    text = speedStatus,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = BablaTextPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(BablaGold.copy(alpha = 0.18f))
                        .border(0.8.dp, BablaGold.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (totalChannels > 1) "$channelNumberText/$totalChannels" else channelNumberText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = BablaGold
                    )
                }
                Text(
                    text = channelName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = BablaTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
