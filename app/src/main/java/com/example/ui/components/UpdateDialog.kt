package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.data.AppRelease
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.AppStringsTable
import com.example.ui.i18n.BablaStrings
import com.example.ui.theme.BablaCrimson
import com.example.ui.theme.BablaEmerald
import com.example.ui.theme.BablaGold
import com.example.ui.theme.BablaObsidianDeep
import com.example.ui.theme.BablaOutline
import com.example.ui.theme.BablaSurface
import com.example.ui.theme.BablaSurfaceElevated
import com.example.ui.theme.BablaTextPrimary
import com.example.ui.theme.BablaTextSecondary

@Composable
fun UpdateAvailableDialog(
    release: AppRelease?,
    currentVersionName: String = BuildConfig.VERSION_NAME,
    currentVersionCode: Int = BuildConfig.VERSION_CODE,
    systemLang: AppLang = AppLang.fromSystemLocale(),
    systemStrings: BablaStrings = AppStringsTable.forLang(systemLang),
    onUpdateNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val hasNewer = release != null && release.isNewerThan(currentVersionCode)
    val isForce = hasNewer && release.forceUpdate
    val systemDirection = if (systemLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    Dialog(
        onDismissRequest = { if (!isForce) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isForce,
            dismissOnClickOutside = !isForce,
            usePlatformDefaultWidth = false
        )
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides systemDirection) {
            BackHandler(enabled = !isForce) {
                onDismiss()
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(24.dp)
                    .testTag("update_dialog_overlay")
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = BablaSurface,
                    border = BorderStroke(1.2.dp, BablaGold.copy(alpha = 0.55f)),
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(BablaGold.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = systemStrings.updateApp,
                            tint = BablaGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (hasNewer) {
                                systemStrings.updateAvailableTitle
                            } else {
                                systemStrings.updateUpToDate
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = BablaTextPrimary
                        )
                        Text(
                            text = "${systemStrings.brandMain} ${systemStrings.brandSub}",
                            style = MaterialTheme.typography.labelLarge,
                            color = BablaGold
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    VersionChip(
                        label = systemStrings.currentVersionLabel,
                        value = "v$currentVersionName",
                        accent = BablaTextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    if (hasNewer) {
                        VersionChip(
                            label = systemStrings.newVersionLabel,
                            value = "v${release.latestVersionName}",
                            accent = BablaEmerald,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                val bodyText = if (hasNewer) {
                    release.releaseNotes.ifBlank { systemStrings.updateAvailableBody }
                } else {
                    systemStrings.updateAvailableBody
                }

                Text(
                    text = bodyText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = BablaTextSecondary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (!isForce) {
                        val laterFocus = rememberTvFocusVisuals(unfocusedBorderColor = BablaOutline)
                        OutlinedButton(
                            onClick = onDismiss,
                            interactionSource = laterFocus.interactionSource,
                            shape = RoundedCornerShape(14.dp),
                            border = laterFocus.borderStroke,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .tvScale(laterFocus.scale)
                                .testTag("update_dialog_later_button")
                        ) {
                            Text(
                                text = systemStrings.updateLater,
                                style = MaterialTheme.typography.titleSmall,
                                color = BablaTextPrimary
                            )
                        }
                    }

                    val updateFocus = rememberTvFocusVisuals(focusedBorderColor = BablaGold)
                    Button(
                        onClick = onUpdateNow,
                        interactionSource = updateFocus.interactionSource,
                        shape = RoundedCornerShape(14.dp),
                        border = if (updateFocus.isFocused) BorderStroke(2.dp, BablaGold) else null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BablaCrimson,
                            contentColor = BablaObsidianDeep
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .tvScale(updateFocus.scale)
                            .testTag("update_dialog_confirm_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = systemStrings.updateNow,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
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
private fun VersionChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = BablaSurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = BablaTextSecondary,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
        }
    }
}
