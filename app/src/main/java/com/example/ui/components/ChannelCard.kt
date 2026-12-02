package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.Channel
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BablaCrimson
import com.example.ui.theme.BablaEmerald
import com.example.ui.theme.BablaGold
import com.example.ui.theme.BablaObsidianDeep
import com.example.ui.theme.BablaSurface
import com.example.ui.theme.BablaSurfaceElevated
import com.example.ui.theme.BablaSurfaceFocused
import com.example.ui.theme.BablaTextMuted
import com.example.ui.theme.BablaTextPrimary
import com.example.ui.theme.BablaTextSecondary

@Composable
fun ChannelCard(
    channel: Channel,
    isActive: Boolean,
    onPlayClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDeleteCustom: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val cardFocus = rememberTvFocusVisuals(selected = isActive)
    val favFocus = rememberTvFocusVisuals(unfocusedBorderColor = Color.Transparent)
    val deleteFocus = rememberTvFocusVisuals(
        unfocusedBorderColor = Color.Transparent,
        focusedBorderColor = BablaCrimson
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .tvScale(cardFocus.scale)
    ) {
        Surface(
            onClick = onPlayClick,
            interactionSource = cardFocus.interactionSource,
            shape = RoundedCornerShape(16.dp),
            color = if (cardFocus.isFocused || isActive) BablaSurfaceFocused else BablaSurface.copy(alpha = 0.92f),
            border = cardFocus.borderStroke,
            tonalElevation = if (cardFocus.isFocused) 6.dp else 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("channel_card_${channel.id}")
        ) {
            Column(
                modifier = Modifier.padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        ChannelStationBadge(channel = channel)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${channel.channelNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BablaGold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                ChannelTypePillBadge(channel = channel)
                                if (channel.serverCount > 1) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BablaEmerald.copy(alpha = 0.16f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${channel.serverCount} ${strings.serversSuffix}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BablaEmerald
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = channel.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = BablaTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Play icon indicator on focus / active
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (cardFocus.isFocused || isActive) BablaCrimson else Color.White.copy(alpha = 0.08f)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = BablaTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = channel.programTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BablaTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.categoryLabel(channel.category),
                        style = MaterialTheme.typography.labelSmall,
                        color = BablaTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (channel.isCustom && channel.sourceUrl == null && onDeleteCustom != null) {
                            Surface(
                                onClick = onDeleteCustom,
                                interactionSource = deleteFocus.interactionSource,
                                shape = CircleShape,
                                color = if (deleteFocus.isFocused) BablaCrimson.copy(alpha = 0.24f) else Color.Transparent,
                                border = if (deleteFocus.isFocused) deleteFocus.borderStroke else null,
                                modifier = Modifier
                                    .size(48.dp)
                                    .tvScale(deleteFocus.scale)
                                    .testTag("delete_channel_${channel.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Kanalı sil",
                                        tint = if (deleteFocus.isFocused) BablaCrimson else BablaTextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = onToggleFavorite,
                            interactionSource = favFocus.interactionSource,
                            shape = CircleShape,
                            color = if (favFocus.isFocused) BablaGold.copy(alpha = 0.18f) else Color.Transparent,
                            border = if (favFocus.isFocused) favFocus.borderStroke else null,
                            modifier = Modifier
                                .size(48.dp)
                                .tvScale(favFocus.scale)
                                .testTag("favorite_btn_${channel.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (channel.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = stringResource(id = R.string.cd_favorite_toggle),
                                    tint = if (channel.isFavorite) BablaGold else if (favFocus.isFocused) BablaTextPrimary else BablaTextMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChannelStationBadge(
    channel: Channel,
    modifier: Modifier = Modifier
) {
    var logoLoadFailed by remember(channel.logoUrl) { mutableStateOf(false) }
    val showRemoteLogo = !channel.logoUrl.isNullOrBlank() && !logoLoadFailed

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(42.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(
                if (showRemoteLogo) {
                    BablaSurfaceElevated
                } else {
                    BablaObsidianDeep
                }
            )
            .border(
                width = 0.75.dp,
                color = if (showRemoteLogo) {
                    Color.White.copy(alpha = 0.16f)
                } else {
                    BablaGold.copy(alpha = 0.34f)
                },
                shape = RoundedCornerShape(11.dp)
            )
            .padding(4.dp)
    ) {
        if (showRemoteLogo) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(channel.logoUrl)
                    .size(128)
                    .crossfade(false)
                    .build(),
                contentDescription = channel.name,
                contentScale = ContentScale.Fit,
                onError = { logoLoadFailed = true },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_logo),
                contentDescription = channel.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun ChannelTypePillBadge(
    channel: Channel,
    modifier: Modifier = Modifier
) {
    when (channel.contentType) {
        Channel.CONTENT_TYPE_MOVIE -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(BablaGold.copy(alpha = 0.18f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.badge_movie),
                    style = MaterialTheme.typography.labelSmall,
                    color = BablaGold
                )
            }
        }
        Channel.CONTENT_TYPE_SERIES -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(BablaEmerald.copy(alpha = 0.18f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.badge_series),
                    style = MaterialTheme.typography.labelSmall,
                    color = BablaEmerald
                )
            }
        }
        else -> LivePillBadge(modifier = modifier)
    }
}

@Composable
fun LivePillBadge(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(BablaCrimson.copy(alpha = 0.18f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(BablaCrimson)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = stringResource(id = R.string.badge_live),
            style = MaterialTheme.typography.labelSmall,
            color = BablaCrimson
        )
    }
}
