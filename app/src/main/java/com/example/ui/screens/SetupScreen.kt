package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SystemUpdate
import java.text.NumberFormat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.AppRelease
import com.example.data.model.Source
import com.example.ui.AddSourceFormState
import com.example.ui.components.BablaLogo
import com.example.ui.components.BablaLogoSize
import com.example.ui.components.SourceDynamicLogo
import com.example.ui.components.dpadTextFieldNavigation
import com.example.ui.components.rememberTvFocusVisuals
import com.example.ui.components.tvScale
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.AppStringsTable
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BablaCrimson
import com.example.ui.theme.BablaEmerald
import com.example.ui.theme.BablaGold
import com.example.ui.theme.BablaObsidianDeep
import com.example.ui.theme.BablaOutline
import com.example.ui.theme.BablaSurface
import com.example.ui.theme.BablaSurfaceElevated
import com.example.ui.theme.BablaSurfaceFocused
import com.example.ui.theme.BablaTextMuted
import com.example.ui.theme.BablaTextPrimary
import com.example.ui.theme.BablaTextSecondary

private enum class SourceTab { XTREAM, M3U }

@Composable
fun SetupScreen(
    sources: List<Source>,
    isSignedIn: Boolean,
    installCount: Long? = null,
    formState: AddSourceFormState,
    onOpenSource: (Source) -> Unit,
    onOpenAuth: () -> Unit,
    onAddXtream: (name: String, server: String, username: String, password: String) -> Unit,
    onAddM3u: (name: String, url: String) -> Unit,
    onRemoveSource: (String) -> Unit,
    onClearError: () -> Unit,
    availableUpdate: AppRelease? = null,
    onOpenUpdate: () -> Unit = {}
) {
    val strings = LocalStrings.current
    var formOpen by rememberSaveable { mutableStateOf(false) }
    var activeTab by rememberSaveable { mutableStateOf(SourceTab.XTREAM) }

    var nameInput by rememberSaveable { mutableStateOf("") }
    var urlInput by rememberSaveable { mutableStateOf("") }
    var serverInput by rememberSaveable { mutableStateOf("") }
    var usernameInput by rememberSaveable { mutableStateOf("") }
    var passwordInput by rememberSaveable { mutableStateOf("") }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        val isWide = maxWidth >= 820.dp
        val canDockCreditRight = maxWidth >= 720.dp
        val viewportHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = viewportHeight)
                    .padding(horizontal = if (isWide) 40.dp else 20.dp)
                    .padding(top = 24.dp, bottom = if (canDockCreditRight) 16.dp else 78.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1120.dp)
                ) {
                if (isWide && formOpen) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(36.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SetupLeftColumn(
                            sources = sources,
                            isSignedIn = isSignedIn,
                            installCount = installCount,
                            availableUpdate = availableUpdate,
                            onOpenUpdate = onOpenUpdate,
                            formOpen = formOpen,
                            onToggleForm = { formOpen = !formOpen },
                            onOpenSource = onOpenSource,
                            onOpenAuth = onOpenAuth,
                            onRemoveSource = onRemoveSource,
                            modifier = Modifier.weight(1f)
                        )
                        AddSourceFormCard(
                            activeTab = activeTab,
                            onTabChange = {
                                activeTab = it
                                onClearError()
                            },
                            name = nameInput,
                            onNameChange = { nameInput = it },
                            url = urlInput,
                            onUrlChange = { urlInput = it },
                            server = serverInput,
                            onServerChange = { serverInput = it },
                            username = usernameInput,
                            onUsernameChange = { usernameInput = it },
                            password = passwordInput,
                            onPasswordChange = { passwordInput = it },
                            formState = formState,
                            onSubmit = {
                                if (activeTab == SourceTab.M3U) {
                                    onAddM3u(nameInput, urlInput)
                                } else {
                                    onAddXtream(nameInput, serverInput, usernameInput, passwordInput)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 620.dp)
                            .align(Alignment.Center)
                    ) {
                        SetupLeftColumn(
                            sources = sources,
                            isSignedIn = isSignedIn,
                            installCount = installCount,
                            availableUpdate = availableUpdate,
                            onOpenUpdate = onOpenUpdate,
                            formOpen = formOpen,
                            onToggleForm = { formOpen = !formOpen },
                            onOpenSource = onOpenSource,
                            onOpenAuth = onOpenAuth,
                            onRemoveSource = onRemoveSource,
                            modifier = Modifier.fillMaxWidth()
                        )
                        AnimatedVisibility(visible = formOpen) {
                            AddSourceFormCard(
                                activeTab = activeTab,
                                onTabChange = {
                                    activeTab = it
                                    onClearError()
                                },
                                name = nameInput,
                                onNameChange = { nameInput = it },
                                url = urlInput,
                                onUrlChange = { urlInput = it },
                                server = serverInput,
                                onServerChange = { serverInput = it },
                                username = usernameInput,
                                onUsernameChange = { usernameInput = it },
                                password = passwordInput,
                                onPasswordChange = { passwordInput = it },
                                formState = formState,
                                onSubmit = {
                                    if (activeTab == SourceTab.M3U) {
                                        onAddM3u(nameInput, urlInput)
                                    } else {
                                        onAddXtream(nameInput, serverInput, usernameInput, passwordInput)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1120.dp)
                        .padding(top = 24.dp)
                ) {
                    DeveloperCreditFooter(
                        label = strings.developedByLabel,
                        name = strings.developerName,
                        modifier = Modifier
                            .align(if (canDockCreditRight) AbsoluteAlignment.CenterRight else Alignment.Center)
                            .testTag("setup_developer_credit")
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupLeftColumn(
    sources: List<Source>,
    isSignedIn: Boolean,
    installCount: Long?,
    availableUpdate: AppRelease?,
    onOpenUpdate: () -> Unit,
    formOpen: Boolean,
    onToggleForm: () -> Unit,
    onOpenSource: (Source) -> Unit,
    onOpenAuth: () -> Unit,
    onRemoveSource: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current

    Column(modifier = modifier.focusGroup()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InstallCountBadge(
                installCount = installCount,
                label = strings.installsLabel,
                modifier = Modifier.testTag("setup_install_count_badge")
            )

            val authFocus = rememberTvFocusVisuals(unfocusedBorderColor = BablaOutline)
            Surface(
                onClick = onOpenAuth,
                interactionSource = authFocus.interactionSource,
                shape = RoundedCornerShape(14.dp),
                color = if (authFocus.isFocused) BablaSurfaceFocused else BablaSurfaceElevated.copy(alpha = 0.88f),
                border = authFocus.borderStroke,
                modifier = Modifier
                    .tvScale(authFocus.scale)
                    .testTag("setup_auth_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = if (isSignedIn) strings.account else strings.signIn,
                        tint = BablaTextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isSignedIn) strings.account else strings.signIn,
                        style = MaterialTheme.typography.titleSmall,
                        color = BablaTextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val logoFocus = rememberTvFocusVisuals(
            unfocusedBorderColor = Color.Transparent,
            focusedBorderColor = BablaGold
        )
        Surface(
            onClick = onToggleForm,
            interactionSource = logoFocus.interactionSource,
            shape = RoundedCornerShape(16.dp),
            color = if (logoFocus.isFocused) BablaSurface.copy(alpha = 0.45f) else Color.Transparent,
            border = if (logoFocus.isFocused) logoFocus.borderStroke else null,
            modifier = Modifier
                .tvScale(logoFocus.scale)
                .testTag("setup_logo_toggle")
        ) {
            Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                BablaLogo(size = BablaLogoSize.BIG)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = strings.tagline,
            style = MaterialTheme.typography.titleLarge,
            color = BablaTextSecondary
        )

        if (!formOpen) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.touchLogo,
                style = MaterialTheme.typography.titleSmall,
                color = BablaCrimson,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onToggleForm
                    )
                    .padding(vertical = 4.dp)
            )
        }

        if (availableUpdate != null && availableUpdate.isNewerThan(BuildConfig.VERSION_CODE)) {
            val systemLang = AppLang.fromSystemLocale()
            val sysStrings = remember(systemLang) { AppStringsTable.forLang(systemLang) }
            val updateBannerFocus = rememberTvFocusVisuals(
                unfocusedBorderColor = BablaGold.copy(alpha = 0.55f),
                focusedBorderColor = BablaGold
            )
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                onClick = onOpenUpdate,
                interactionSource = updateBannerFocus.interactionSource,
                shape = RoundedCornerShape(16.dp),
                color = if (updateBannerFocus.isFocused) {
                    BablaSurfaceFocused
                } else {
                    BablaSurfaceElevated.copy(alpha = 0.92f)
                },
                border = updateBannerFocus.borderStroke,
                modifier = Modifier
                    .fillMaxWidth()
                    .tvScale(updateBannerFocus.scale)
                    .testTag("setup_update_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BablaGold.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = sysStrings.updateAvailableTitle,
                            tint = BablaGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "${sysStrings.updateAvailableTitle} • v${availableUpdate.latestVersionName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BablaGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = availableUpdate.releaseNotes.ifBlank { sysStrings.updateAvailableBody },
                            style = MaterialTheme.typography.bodySmall,
                            color = BablaTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BablaCrimson)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = sysStrings.updateNow,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = BablaObsidianDeep
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = strings.saved.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = BablaTextMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (sources.isEmpty()) {
            Text(
                text = strings.nothingSaved,
                style = MaterialTheme.typography.bodyLarge,
                color = BablaTextSecondary
            )
        } else {
            val featuredSources = sources.filter { it.isBuiltIn }
            val customSources = sources.filterNot { it.isBuiltIn }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (featuredSources.isNotEmpty()) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        if (maxWidth < 420.dp) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                featuredSources.forEach { source ->
                                    FeaturedSourceCard(
                                        source = source,
                                        onOpen = { onOpenSource(source) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(98.dp)
                                    )
                                }
                            }
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                featuredSources.forEach { source ->
                                    FeaturedSourceCard(
                                        source = source,
                                        onOpen = { onOpenSource(source) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(108.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                customSources.forEach { source ->
                    SourceRow(
                        source = source,
                        onOpen = { onOpenSource(source) },
                        onDelete = { onRemoveSource(source.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedSourceCard(
    source: Source,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardFocus = rememberTvFocusVisuals(
        unfocusedBorderColor = Color.Transparent,
        focusedBorderColor = BablaGold
    )
    val isSanaz = source.id == "builtin-sanaz"
    val badgeAccent = if (isSanaz) BablaGold else BablaEmerald

    Surface(
        onClick = onOpen,
        interactionSource = cardFocus.interactionSource,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = if (cardFocus.isFocused) cardFocus.borderStroke else null,
        modifier = modifier
            .tvScale(cardFocus.scale)
            .testTag("source_item_${source.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            SourceDynamicLogo(
                source = source,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom frosted dark scrim so source name & type pill stay legible without hiding the emblem
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                BablaObsidianDeep.copy(alpha = 0.82f),
                                BablaObsidianDeep.copy(alpha = 0.94f)
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = source.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = BablaTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(BablaObsidianDeep.copy(alpha = 0.78f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (source is Source.Xtream) "XTREAM" else "M3U",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceRow(
    source: Source,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalStrings.current
    val rowFocus = rememberTvFocusVisuals(unfocusedBorderColor = BablaOutline.copy(alpha = 0.6f))

    val isSanaz = source.id == "builtin-sanaz"
    val isKurdish = source.id == "builtin-kurdish"
    val cardAccent = when {
        isSanaz -> BablaGold
        isKurdish -> BablaEmerald
        else -> BablaCrimson
    }
    val cardGradient = when {
        rowFocus.isFocused -> Brush.horizontalGradient(
            colors = listOf(BablaSurfaceFocused, BablaSurfaceElevated)
        )
        isSanaz -> Brush.horizontalGradient(
            colors = listOf(Color(0xFF231B12).copy(alpha = 0.92f), BablaSurface.copy(alpha = 0.92f))
        )
        isKurdish -> Brush.horizontalGradient(
            colors = listOf(Color(0xFF102219).copy(alpha = 0.92f), BablaSurface.copy(alpha = 0.92f))
        )
        else -> Brush.horizontalGradient(
            colors = listOf(BablaSurface.copy(alpha = 0.90f), BablaSurface.copy(alpha = 0.90f))
        )
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            onClick = onOpen,
            interactionSource = rowFocus.interactionSource,
            shape = RoundedCornerShape(18.dp),
            color = Color.Transparent,
            border = if (rowFocus.isFocused) {
                rowFocus.borderStroke
            } else {
                BorderStroke(1.dp, cardAccent.copy(alpha = if (isSanaz || isKurdish) 0.35f else 0.18f))
            },
            modifier = Modifier
                .weight(1f)
                .height(74.dp)
                .tvScale(rowFocus.scale)
                .testTag("source_item_${source.id}")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .background(cardGradient)
                    .padding(horizontal = 16.dp)
            ) {
                SourceDynamicLogo(
                    source = source,
                    modifier = Modifier.size(46.dp)
                )
                Text(
                    text = source.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BablaTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(cardAccent.copy(alpha = 0.16f))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (source is Source.Xtream) "XTREAM" else "M3U",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = cardAccent
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (rowFocus.isFocused) BablaGold else BablaTextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        if (!source.isBuiltIn) {
            val delFocus = rememberTvFocusVisuals(
                unfocusedBorderColor = BablaOutline.copy(alpha = 0.6f),
                focusedBorderColor = BablaCrimson
            )
            Surface(
                onClick = onDelete,
                interactionSource = delFocus.interactionSource,
                shape = RoundedCornerShape(18.dp),
                color = if (delFocus.isFocused) BablaCrimson.copy(alpha = 0.25f) else BablaSurface.copy(alpha = 0.90f),
                border = delFocus.borderStroke,
                modifier = Modifier
                    .width(60.dp)
                    .height(74.dp)
                    .tvScale(delFocus.scale)
                    .testTag("delete_source_${source.id}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "${strings.remove} ${source.name}",
                        tint = BablaCrimson,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AddSourceFormCard(
    activeTab: SourceTab,
    onTabChange: (SourceTab) -> Unit,
    name: String,
    onNameChange: (String) -> Unit,
    url: String,
    onUrlChange: (String) -> Unit,
    server: String,
    onServerChange: (String) -> Unit,
    username: String,
    onUsernameChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    formState: AddSourceFormState,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = BablaSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, BablaOutline),
        modifier = modifier
            .focusGroup()
            .testTag("setup_add_source_form")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            // Segmented Tab Switcher (Xtream | M3U)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(BablaSurfaceElevated)
                    .padding(4.dp)
            ) {
                SourceTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val tabFocus = rememberTvFocusVisuals(
                        selected = selected,
                        unfocusedBorderColor = Color.Transparent
                    )
                    Surface(
                        onClick = { onTabChange(tab) },
                        interactionSource = tabFocus.interactionSource,
                        shape = RoundedCornerShape(8.dp),
                        color = when {
                            selected -> BablaCrimson
                            tabFocus.isFocused -> BablaSurfaceFocused
                            else -> Color.Transparent
                        },
                        border = if (tabFocus.isFocused) BorderStroke(1.5.dp, BablaGold) else null,
                        modifier = Modifier
                            .height(48.dp)
                            .tvScale(tabFocus.scale)
                            .testTag("tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(
                                imageVector = if (tab == SourceTab.XTREAM) Icons.Filled.LiveTv else Icons.AutoMirrored.Filled.List,
                                contentDescription = null,
                                tint = BablaTextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (tab == SourceTab.XTREAM) "Xtream" else "M3U",
                                style = MaterialTheme.typography.labelLarge,
                                color = BablaTextPrimary
                            )
                        }
                    }
                }
            }

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BablaGold,
                unfocusedBorderColor = BablaOutline,
                focusedContainerColor = BablaSurfaceElevated,
                unfocusedContainerColor = BablaSurfaceElevated.copy(alpha = 0.7f),
                focusedTextColor = BablaTextPrimary,
                unfocusedTextColor = BablaTextPrimary,
                cursorColor = BablaGold
            )

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                placeholder = { Text(strings.name, color = BablaTextMuted) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier
                    .fillMaxWidth()
                    .dpadTextFieldNavigation()
                    .testTag("input_source_name")
            )

            if (activeTab == SourceTab.M3U) {
                OutlinedTextField(
                    value = url,
                    onValueChange = onUrlChange,
                    placeholder = { Text(strings.playlistLink, color = BablaTextMuted) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .dpadTextFieldNavigation()
                        .testTag("input_m3u_url")
                )
            } else {
                OutlinedTextField(
                    value = server,
                    onValueChange = onServerChange,
                    placeholder = { Text(strings.server, color = BablaTextMuted) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .dpadTextFieldNavigation()
                        .testTag("input_xtream_server")
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = onUsernameChange,
                    placeholder = { Text(strings.username, color = BablaTextMuted) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier
                        .fillMaxWidth()
                        .dpadTextFieldNavigation()
                        .testTag("input_xtream_username")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    placeholder = { Text(strings.password, color = BablaTextMuted) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .dpadTextFieldNavigation()
                        .testTag("input_xtream_password")
                )
            }

            formState.error?.let { errMsg ->
                Text(
                    text = errMsg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BablaCrimson
                )
            }

            val submitFocus = rememberTvFocusVisuals(focusedBorderColor = BablaGold)
            Button(
                onClick = onSubmit,
                enabled = !formState.isPending,
                interactionSource = submitFocus.interactionSource,
                shape = RoundedCornerShape(14.dp),
                border = if (submitFocus.isFocused) BorderStroke(2.dp, BablaGold) else null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BablaCrimson,
                    contentColor = BablaObsidianDeep
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .tvScale(submitFocus.scale)
                    .testTag("submit_add_source")
            ) {
                if (formState.isPending) {
                    CircularProgressIndicator(
                        color = BablaObsidianDeep,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.connecting,
                        style = MaterialTheme.typography.titleMedium
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.addWatch,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun InstallCountBadge(
    installCount: Long?,
    label: String,
    modifier: Modifier = Modifier
) {
    val formatted = remember(installCount) {
        installCount?.let { NumberFormat.getIntegerInstance().format(it) } ?: "—"
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BablaSurfaceElevated.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, BablaEmerald.copy(alpha = 0.45f)),
        modifier = modifier.semantics(mergeDescendants = true) {}
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.People,
                contentDescription = label,
                tint = BablaEmerald,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = formatted,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = BablaTextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DeveloperCreditFooter(
    label: String,
    name: String,
    modifier: Modifier = Modifier
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val borderBrush = Brush.horizontalGradient(
        colors = listOf(
            BablaCrimson.copy(alpha = 0.55f),
            BablaGold.copy(alpha = 0.90f),
            BablaEmerald.copy(alpha = 0.55f)
        )
    )
    val surfaceBrush = Brush.horizontalGradient(
        colors = listOf(
            BablaCrimson.copy(alpha = 0.10f),
            BablaGold.copy(alpha = 0.12f),
            BablaEmerald.copy(alpha = 0.10f)
        )
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = BablaObsidianDeep.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, borderBrush),
        shadowElevation = 6.dp,
        modifier = modifier.semantics(mergeDescendants = true) {}
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .background(surfaceBrush)
                .padding(horizontal = 14.dp, vertical = 9.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(BablaGold.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = BablaGold,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = BablaGold.copy(alpha = 0.92f),
                    letterSpacing = if (isRtl) 0.sp else 0.7.sp,
                    maxLines = 1
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = BablaTextPrimary,
                    letterSpacing = if (isRtl) 0.sp else 0.55.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

