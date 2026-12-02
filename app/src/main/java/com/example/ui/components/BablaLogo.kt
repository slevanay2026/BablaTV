package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BablaCrimson
import com.example.ui.theme.BablaEmerald
import com.example.ui.theme.BablaGold
import com.example.ui.theme.BablaObsidian
import com.example.ui.theme.BablaObsidianDeep
import com.example.ui.theme.BablaSurfaceElevated
import com.example.ui.theme.BablaTextPrimary
import com.example.ui.theme.OutfitFontFamily

enum class BablaLogoSize {
    BIG, MD, SM
}

@Composable
fun BablaLogo(
    size: BablaLogoSize = BablaLogoSize.MD,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val fontFamily = if (isRtl) FontFamily.SansSerif else OutfitFontFamily
    val mainTracking = if (isRtl) 0.sp else 0.6.sp
    val subTracking = if (isRtl) 0.sp else 1.4.sp

    val mainFontSize = when (size) {
        BablaLogoSize.BIG -> 38.sp
        BablaLogoSize.MD -> 26.sp
        BablaLogoSize.SM -> 17.sp
    }
    val subFontSize = when (size) {
        BablaLogoSize.BIG -> 14.sp
        BablaLogoSize.MD -> 11.sp
        BablaLogoSize.SM -> 9.sp
    }
    val hPad = when (size) {
        BablaLogoSize.BIG -> 13.dp
        BablaLogoSize.MD -> 10.dp
        BablaLogoSize.SM -> 8.dp
    }
    val vPad = when (size) {
        BablaLogoSize.BIG -> 3.dp
        BablaLogoSize.MD -> 3.dp
        BablaLogoSize.SM -> 2.dp
    }
    val subHPad = when (size) {
        BablaLogoSize.BIG -> 10.dp
        BablaLogoSize.MD -> 9.dp
        BablaLogoSize.SM -> 6.dp
    }
    val subVPad = when (size) {
        BablaLogoSize.BIG -> 5.dp
        BablaLogoSize.MD -> 4.dp
        BablaLogoSize.SM -> 3.dp
    }
    val dotSize = when (size) {
        BablaLogoSize.BIG -> 6.dp
        BablaLogoSize.MD -> 5.dp
        BablaLogoSize.SM -> 4.dp
    }
    val gap = if (size == BablaLogoSize.SM) 6.dp else 9.dp

    val transition = rememberInfiniteTransition(label = "babla_logo_dynamic")
    val sheenProgress by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "babla_sheen"
    )
    val beaconPulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "babla_beacon"
    )

    val cornerRadius = if (size == BablaLogoSize.SM) 8.dp else 14.dp

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(gap),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(cornerRadius))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFDF5D),
                            BablaCrimson,
                            Color(0xFFE0A800)
                        )
                    )
                )
                .drawBehind {
                    val centerX = this.size.width * sheenProgress
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            start = Offset(centerX - this.size.width * 0.16f, 0f),
                            end = Offset(centerX + this.size.width * 0.16f, this.size.height)
                        ),
                        start = Offset(centerX - this.size.width * 0.18f, -this.size.height * 0.2f),
                        end = Offset(centerX + this.size.width * 0.06f, this.size.height * 1.2f),
                        strokeWidth = this.size.width * 0.24f
                    )
                }
                .padding(horizontal = hPad, vertical = vPad)
        ) {
            Text(
                text = strings.brandMain,
                fontFamily = fontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = mainFontSize,
                color = BablaObsidianDeep,
                letterSpacing = mainTracking
            )
        }

        // Dynamic broadcast-capsule sub-emblem (preserves exact existing palette)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            BablaSurfaceElevated,
                            BablaObsidianDeep.copy(alpha = 0.92f)
                        )
                    )
                )
                .border(
                    width = if (size == BablaLogoSize.SM) 1.dp else 1.4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            BablaCrimson.copy(alpha = 0.65f + 0.30f * beaconPulse),
                            BablaGold.copy(alpha = 0.35f + 0.35f * (1f - beaconPulse))
                        )
                    ),
                    shape = RoundedCornerShape(50)
                )
                .padding(horizontal = subHPad, vertical = subVPad)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(dotSize)
                    .drawBehind {
                        drawCircle(
                            color = BablaEmerald.copy(alpha = 0.45f * (1f - beaconPulse * 0.55f)),
                            radius = (this.size.minDimension / 2f) * (1.2f + 0.9f * beaconPulse)
                        )
                    }
                    .graphicsLayer {
                        val s = 0.92f + 0.22f * beaconPulse
                        scaleX = s
                        scaleY = s
                    }
                    .clip(CircleShape)
                    .background(BablaEmerald)
            ) {}
            Spacer(modifier = Modifier.width(if (size == BablaLogoSize.SM) 4.dp else 6.dp))
            Text(
                text = strings.brandSub,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = subFontSize,
                color = BablaTextPrimary,
                letterSpacing = subTracking
            )
        }
    }
}

@Composable
fun BablaRoomBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BablaObsidianDeep)
    ) {
        val context = LocalContext.current
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(R.drawable.img_babla_wallpaper)
                .crossfade(180)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.85f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BablaObsidianDeep.copy(alpha = 0.36f),
                            BablaObsidian.copy(alpha = 0.50f),
                            BablaObsidianDeep.copy(alpha = 0.68f)
                        )
                    )
                )
        )
        content()
    }
}
