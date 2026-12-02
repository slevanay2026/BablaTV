package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.ui.components.BablaLogo
import com.example.ui.components.BablaLogoSize
import com.example.ui.components.onGoogleSignInClicked
import com.example.ui.components.rememberTvFocusVisuals
import com.example.ui.components.signOutUser
import com.example.ui.components.tvScale
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BablaCrimson
import com.example.ui.theme.BablaEmerald
import com.example.ui.theme.BablaGold
import com.example.ui.theme.BablaObsidianDeep
import com.example.ui.theme.BablaOutline
import com.example.ui.theme.BablaSurface
import com.example.ui.theme.BablaSurfaceElevated
import com.example.ui.theme.BablaSurfaceFocused
import com.example.ui.theme.BablaTextPrimary
import com.example.ui.theme.BablaTextSecondary
import com.google.firebase.auth.FirebaseUser

@Composable
fun AuthScreen(
    currentUser: FirebaseUser?,
    syncedSourceCount: Int,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(24.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = BablaSurface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, BablaOutline),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.padding(28.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val backFocus = rememberTvFocusVisuals(unfocusedBorderColor = BablaOutline)
                    Surface(
                        onClick = onBack,
                        interactionSource = backFocus.interactionSource,
                        shape = RoundedCornerShape(10.dp),
                        color = if (backFocus.isFocused) BablaSurfaceFocused else BablaSurfaceElevated,
                        border = backFocus.borderStroke,
                        modifier = Modifier
                            .size(48.dp)
                            .tvScale(backFocus.scale)
                            .testTag("auth_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.back,
                                tint = BablaTextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    BablaLogo(size = BablaLogoSize.SM)
                }

                Text(
                    text = strings.signInTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = BablaTextPrimary
                )

                if (currentUser == null) {
                    Text(
                        text = strings.signInSubtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = BablaTextSecondary
                    )

                    errorMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BablaCrimson
                        )
                    }

                    val signInFocus = rememberTvFocusVisuals(focusedBorderColor = BablaGold)
                    Button(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    isLoading = false
                                    onBack()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        enabled = !isLoading,
                        interactionSource = signInFocus.interactionSource,
                        shape = RoundedCornerShape(14.dp),
                        border = if (signInFocus.isFocused) BorderStroke(2.dp, BablaGold) else null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BablaCrimson,
                            contentColor = BablaObsidianDeep
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .tvScale(signInFocus.scale)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = BablaObsidianDeep,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = strings.signInWithGoogle,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BablaSurfaceElevated,
                        border = BorderStroke(1.dp, BablaOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = strings.signedInAs,
                                style = MaterialTheme.typography.labelLarge,
                                color = BablaTextSecondary
                            )
                            Text(
                                text = currentUser.displayName?.takeIf { it.isNotBlank() }
                                    ?: currentUser.email
                                    ?: currentUser.uid,
                                style = MaterialTheme.typography.titleLarge,
                                color = BablaTextPrimary
                            )
                            currentUser.email?.takeIf { it.isNotBlank() }?.let { email ->
                                Text(
                                    text = email,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BablaTextSecondary
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = BablaEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${strings.syncedPlaylists}: $syncedSourceCount",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BablaEmerald
                                )
                            }
                        }
                    }

                    val signOutFocus = rememberTvFocusVisuals(focusedBorderColor = BablaGold)
                    OutlinedButton(
                        onClick = {
                            isLoading = true
                            signOutUser(credentialManager, scope) {
                                isLoading = false
                                onBack()
                            }
                        },
                        enabled = !isLoading,
                        interactionSource = signOutFocus.interactionSource,
                        shape = RoundedCornerShape(14.dp),
                        border = signOutFocus.borderStroke,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .tvScale(signOutFocus.scale)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            tint = BablaCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.signOut,
                            style = MaterialTheme.typography.titleMedium,
                            color = BablaCrimson
                        )
                    }
                }
            }
        }
    }
}
