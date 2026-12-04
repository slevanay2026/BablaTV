package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BablaCrimson
import com.example.ui.theme.BablaGold
import com.example.ui.theme.BablaObsidianDeep
import com.example.ui.theme.BablaOutline
import com.example.ui.theme.BablaSurface
import com.example.ui.theme.BablaSurfaceFocused
import com.example.ui.theme.BablaTextPrimary
import com.example.ui.theme.BablaTextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LangFlagIcon(
    lang: AppLang,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .border(0.75.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(3.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (lang) {
                AppLang.EN -> drawUkFlag()
                AppLang.KU, AppLang.CKB -> drawKurdishFlag()
                AppLang.TR -> drawTurkishFlag()
                AppLang.AR -> drawIraqFlag()
            }
        }
    }
}

private fun DrawScope.drawUkFlag() {
    val w = size.width
    val h = size.height
    drawRect(color = Color(0xFF012169))
    drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.22f)
    drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.22f)
    drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.1f)
    drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.1f)
    drawRect(Color.White, topLeft = Offset(0f, h * 0.34f), size = Size(w, h * 0.32f))
    drawRect(Color.White, topLeft = Offset(w * 0.40f, 0f), size = Size(w * 0.20f, h))
    drawRect(Color(0xFFC8102E), topLeft = Offset(0f, h * 0.40f), size = Size(w, h * 0.20f))
    drawRect(Color(0xFFC8102E), topLeft = Offset(w * 0.435f, 0f), size = Size(w * 0.13f, h))
}

private fun DrawScope.drawKurdishFlag() {
    val w = size.width
    val h = size.height
    val stripeH = h / 3f
    drawRect(Color(0xFFED2939), Offset(0f, 0f), Size(w, stripeH))
    drawRect(Color.White, Offset(0f, stripeH), Size(w, stripeH))
    drawRect(Color(0xFF278E43), Offset(0f, stripeH * 2f), Size(w, stripeH))

    val cx = w / 2f
    val cy = h / 2f
    val outerR = h * 0.28f
    val innerR = h * 0.15f
    val sunColor = Color(0xFFFECC00)
    val rays = 21
    val sunPath = Path()
    for (i in 0 until rays * 2) {
        val angle = (i * PI / rays) - PI / 2.0
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) sunPath.moveTo(x, y) else sunPath.lineTo(x, y)
    }
    sunPath.close()
    drawPath(sunPath, color = sunColor)
}

private fun DrawScope.drawTurkishFlag() {
    val w = size.width
    val h = size.height
    drawRect(color = Color(0xFFE30A17))
    val cx = w * 0.38f
    val cy = h * 0.5f
    drawCircle(color = Color.White, radius = h * 0.26f, center = Offset(cx, cy))
    drawCircle(color = Color(0xFFE30A17), radius = h * 0.205f, center = Offset(cx + h * 0.065f, cy))

    val sx = w * 0.64f
    val sy = cy
    val outer = h * 0.14f
    val inner = h * 0.056f
    val starPath = Path()
    for (i in 0 until 10) {
        val angle = (i * PI / 5.0) - PI
        val r = if (i % 2 == 0) outer else inner
        val x = sx + (r * cos(angle)).toFloat()
        val y = sy + (r * sin(angle)).toFloat()
        if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
    }
    starPath.close()
    drawPath(starPath, color = Color.White)
}

private fun DrawScope.drawIraqFlag() {
    val w = size.width
    val h = size.height
    val stripeH = h / 3f
    drawRect(Color(0xFFCE1126), Offset(0f, 0f), Size(w, stripeH))
    drawRect(Color.White, Offset(0f, stripeH), Size(w, stripeH))
    drawRect(Color.Black, Offset(0f, stripeH * 2f), Size(w, stripeH))
    // Green script-style bars representing the emblem in the center white band
    val green = Color(0xFF007A3D)
    drawRect(green, Offset(w * 0.28f, h * 0.45f), Size(w * 0.18f, h * 0.10f))
    drawRect(green, Offset(w * 0.52f, h * 0.45f), Size(w * 0.20f, h * 0.10f))
}

@Composable
fun FloatingLangPicker(
    currentLang: AppLang,
    onPickLang: (AppLang) -> Unit,
    onUpdateClick: (() -> Unit)? = null,
    hasUpdate: Boolean = false,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    var open by remember { mutableStateOf(false) }

    if (open) {
        BackHandler { open = false }
    }

    if (!open) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = BablaSurface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, BablaOutline),
            modifier = modifier.focusGroup()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(3.dp)
            ) {
                if (onUpdateClick != null) {
                    val updateFocus = rememberTvFocusVisuals(unfocusedBorderColor = Color.Transparent)
                    Surface(
                        onClick = onUpdateClick,
                        interactionSource = updateFocus.interactionSource,
                        shape = RoundedCornerShape(11.dp),
                        color = if (updateFocus.isFocused) BablaSurfaceFocused else Color.Transparent,
                        border = if (updateFocus.isFocused) BorderStroke(1.5.dp, BablaGold) else null,
                        modifier = Modifier
                            .height(48.dp)
                            .tvScale(updateFocus.scale)
                            .testTag("setup_update_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Box {
                                Icon(
                                    imageVector = Icons.Filled.SystemUpdate,
                                    contentDescription = strings.updateApp,
                                    tint = BablaGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                if (hasUpdate) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .align(Alignment.TopEnd)
                                            .clip(CircleShape)
                                            .background(BablaCrimson)
                                    )
                                }
                            }
                            Text(
                                text = strings.updateApp,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (hasUpdate) BablaGold else BablaTextPrimary
                            )
                        }
                    }

                    VerticalDivider(
                        color = BablaOutline.copy(alpha = 0.7f),
                        modifier = Modifier
                            .height(24.dp)
                            .padding(horizontal = 2.dp)
                    )
                }

                val langFocus = rememberTvFocusVisuals(unfocusedBorderColor = Color.Transparent)
                Surface(
                    onClick = { open = true },
                    interactionSource = langFocus.interactionSource,
                    shape = RoundedCornerShape(11.dp),
                    color = if (langFocus.isFocused) BablaSurfaceFocused else Color.Transparent,
                    border = if (langFocus.isFocused) BorderStroke(1.5.dp, BablaGold) else null,
                    modifier = Modifier
                        .height(48.dp)
                        .tvScale(langFocus.scale)
                        .semantics { contentDescription = strings.language }
                        .testTag("lang_picker_toggle")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 11.dp)
                    ) {
                        LangFlagIcon(
                            lang = currentLang,
                            modifier = Modifier.size(width = 26.dp, height = 18.dp)
                        )
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = strings.language,
                            tint = BablaTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = BablaSurface.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, BablaOutline),
            modifier = modifier
                .focusGroup()
                .testTag("lang_picker_menu")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(6.dp)
            ) {
                val closeFocus = rememberTvFocusVisuals(unfocusedBorderColor = Color.Transparent)
                Surface(
                    onClick = { open = false },
                    interactionSource = closeFocus.interactionSource,
                    shape = RoundedCornerShape(10.dp),
                    color = if (closeFocus.isFocused) BablaSurfaceFocused else Color.Transparent,
                    border = if (closeFocus.isFocused) BorderStroke(1.5.dp, BablaGold) else null,
                    modifier = Modifier
                        .size(48.dp)
                        .tvScale(closeFocus.scale)
                        .testTag("lang_picker_close")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.back,
                            tint = BablaTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                AppLang.entries.forEach { lang ->
                    val selected = lang == currentLang
                    val itemFocus = rememberTvFocusVisuals(
                        selected = selected,
                        unfocusedBorderColor = Color.Transparent
                    )
                    Surface(
                        onClick = {
                            onPickLang(lang)
                            open = false
                        },
                        interactionSource = itemFocus.interactionSource,
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            selected -> BablaCrimson
                            itemFocus.isFocused -> BablaSurfaceFocused
                            else -> Color.Transparent
                        },
                        border = if (itemFocus.isFocused) BorderStroke(1.5.dp, BablaGold) else null,
                        modifier = Modifier
                            .height(48.dp)
                            .tvScale(itemFocus.scale)
                            .testTag("lang_option_${lang.code}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            LangFlagIcon(
                                lang = lang,
                                modifier = Modifier.size(width = 24.dp, height = 16.dp)
                            )
                            Text(
                                text = lang.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) BablaObsidianDeep else BablaTextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
