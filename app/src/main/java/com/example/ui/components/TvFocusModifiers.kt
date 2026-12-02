package com.example.ui.components

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BablaGold
import com.example.ui.theme.BablaOutline

fun isTelevisionDevice(context: Context): Boolean {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    return uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
}

@Composable
fun rememberTvFocusVisuals(
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    selected: Boolean = false,
    unfocusedBorderColor: Color = BablaOutline.copy(alpha = 0.65f),
    focusedBorderColor: Color = BablaGold
): TvFocusVisuals {
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.035f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "tv_focus_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused -> focusedBorderColor
            selected -> BablaGold.copy(alpha = 0.65f)
            else -> unfocusedBorderColor
        },
        animationSpec = tween(durationMillis = 120),
        label = "tv_focus_border"
    )
    val borderWidth = if (isFocused) 2.dp else if (selected) 1.5.dp else 1.dp
    return TvFocusVisuals(
        interactionSource = interactionSource,
        isFocused = isFocused,
        scale = scale,
        borderStroke = BorderStroke(borderWidth, borderColor)
    )
}

data class TvFocusVisuals(
    val interactionSource: MutableInteractionSource,
    val isFocused: Boolean,
    val scale: Float,
    val borderStroke: BorderStroke
)

fun Modifier.tvScale(scale: Float): Modifier = composed {
    this
        .minimumInteractiveComponentSize()
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
}

fun Modifier.dpadTextFieldNavigation(allowHorizontalEscape: Boolean = false): Modifier = composed {
    val focusManager = LocalFocusManager.current
    onPreviewKeyEvent { keyEvent ->
        if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
        when (keyEvent.nativeKeyEvent.keyCode) {
            AndroidKeyEvent.KEYCODE_DPAD_DOWN -> focusManager.moveFocus(FocusDirection.Down)
            AndroidKeyEvent.KEYCODE_DPAD_UP -> focusManager.moveFocus(FocusDirection.Up)
            AndroidKeyEvent.KEYCODE_DPAD_LEFT -> {
                if (allowHorizontalEscape) focusManager.moveFocus(FocusDirection.Left) else false
            }
            AndroidKeyEvent.KEYCODE_DPAD_RIGHT -> {
                if (allowHorizontalEscape) focusManager.moveFocus(FocusDirection.Right) else false
            }
            else -> false
        }
    }
}
