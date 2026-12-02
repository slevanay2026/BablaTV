package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.Channel
import com.example.data.model.MediaKind
import com.example.data.model.Source
import com.example.ui.BrowserUiState
import com.example.ui.components.BablaLogo
import com.example.ui.components.BablaLogoSize
import com.example.ui.components.SourceDynamicLogo
import com.example.ui.components.dpadTextFieldNavigation
import com.example.ui.components.rememberTvFocusVisuals
import com.example.ui.components.tvScale
import com.example.ui.i18n.AppLang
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BrowserScreen(
    source: Source,
    uiState: BrowserUiState,
    currentLang: AppLang,
    onSelectKind: (MediaKind) -> Unit,
    onSelectGroup: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenItem: (Channel) -> Unit,
    onExitSeries: () -> Unit,
    onToggleSmartOrganize: (AppLang) -> Unit,
    onRefreshLogos: () -> Unit = {},
    onCleanDeadChannels: () -> Unit = {},
    onExit: () -> Unit
) {
    val strings = LocalStrings.current
    var menuOpen by rememberSaveable { mutableStateOf(false) }

    val handleBack = {
        when {
            menuOpen -> menuOpen = false
            uiState.series != null -> onExitSeries()
            else -> onExit()
        }
    }
    BackHandler(onBack = handleBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Header bar
        Surface(
            color = BablaSurface.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = if (menuOpen) 12.dp else 8.dp)
                        .focusGroup()
                ) {
                    val menuFocus = rememberTvFocusVisuals(unfocusedBorderColor = Color.Transparent)
                    Surface(
                        onClick = { menuOpen = !menuOpen },
                        interactionSource = menuFocus.interactionSource,
                        shape = RoundedCornerShape(10.dp),
                        color = if (menuFocus.isFocused) BablaSurfaceFocused else Color.Transparent,
                        border = if (menuFocus.isFocused) BorderStroke(1.5.dp, BablaGold) else null,
                        modifier = Modifier
                            .tvScale(menuFocus.scale)
                            .testTag("browser_menu_toggle")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            BablaLogo(size = BablaLogoSize.SM)
                            Icon(
                                imageVector = if (menuOpen) Icons.Filled.Close else Icons.Filled.Menu,
                                contentDescription = if (menuOpen) strings.closeMenu else strings.openMenu,
                                tint = BablaTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    val backFocus = rememberTvFocusVisuals(unfocusedBorderColor = BablaOutline.copy(alpha = 0.5f))
                    Surface(
                        onClick = {
                            if (uiState.series != null) onExitSeries() else onExit()
                        },
                        interactionSource = backFocus.interactionSource,
                        shape = RoundedCornerShape(10.dp),
                        color = if (backFocus.isFocused) BablaSurfaceFocused else BablaSurfaceElevated,
                        border = backFocus.borderStroke,
                        modifier = Modifier
                            .size(48.dp)
                            .tvScale(backFocus.scale)
                            .testTag("browser_back_button")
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

                    if (!menuOpen) {
                        Spacer(modifier = Modifier.weight(1f))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SourceDynamicLogo(
                                source = source,
                                modifier = Modifier.size(width = 42.dp, height = 28.dp)
                            )
                            Text(
                                text = buildString {
                                    append(source.name)
                                    uiState.series?.let { append(" · ${it.name}") }
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = BablaTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val refreshFocus = rememberTvFocusVisuals(unfocusedBorderColor = BablaOutline.copy(alpha = 0.5f))
                            Surface(
                                onClick = onRefreshLogos,
                                enabled = !uiState.logosRefreshing && uiState.items.isNotEmpty(),
                                interactionSource = refreshFocus.interactionSource,
                                shape = RoundedCornerShape(10.dp),
                                color = if (refreshFocus.isFocused) BablaSurfaceFocused else BablaSurfaceElevated,
                                border = refreshFocus.borderStroke,
                                modifier = Modifier
                                    .size(48.dp)
                                    .tvScale(refreshFocus.scale)
                                    .testTag("browser_refresh_logos_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (uiState.logosRefreshing) {
                                        CircularProgressIndicator(
                                            color = BablaGold,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = strings.refreshLogos,
                                            tint = BablaTextPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                        val exitFocus = rememberTvFocusVisuals(unfocusedBorderColor = BablaOutline.copy(alpha = 0.5f))
                        Surface(
                            onClick = onExit,
                            interactionSource = exitFocus.interactionSource,
                            shape = RoundedCornerShape(10.dp),
                            color = if (exitFocus.isFocused) BablaSurfaceFocused else BablaSurfaceElevated,
                            border = exitFocus.borderStroke,
                            modifier = Modifier
                                .size(48.dp)
                                .tvScale(exitFocus.scale)
                                .testTag("browser_change_playlist_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = strings.changePlaylist,
                                    tint = BablaTextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                if (menuOpen) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            .focusGroup()
                    ) {
                        val tabs = listOf(
                            Triple(MediaKind.LIVE, strings.live, Icons.Filled.Radio),
                            Triple(MediaKind.MOVIE, strings.movies, Icons.Filled.Movie),
                            Triple(MediaKind.SERIES, strings.series, Icons.AutoMirrored.Filled.List)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            tabs.forEach { (kind, label, icon) ->
                                val selected = uiState.kind == kind && uiState.series == null
                                HeaderTabChip(
                                    label = label,
                                    icon = icon,
                                    selected = selected,
                                    onClick = { onSelectKind(kind) },
                                    testTag = "browser_tab_${kind.apiValue}"
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = BablaOutline.copy(alpha = 0.65f))
            }
        }

        // Body: Left category sidebar + Main content grid
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val isCompact = maxWidth < 600.dp
            val sidebarWidth = if (isCompact) 124.dp else 182.dp
            val isLiveCard = uiState.kind == MediaKind.LIVE && uiState.series == null

            Row(modifier = Modifier.fillMaxSize()) {
                // Left Category Sidebar
                Column(
                    modifier = Modifier
                        .width(sidebarWidth)
                        .fillMaxHeight()
                        .background(BablaSurface.copy(alpha = 0.55f))
                        .padding(horizontal = 10.dp, vertical = 12.dp)
                        .focusGroup()
                ) {
                    if (uiState.series != null) {
                        SidebarActionButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            label = strings.backSeries,
                            containerColor = BablaSurfaceElevated,
                            onClick = onExitSeries,
                            testTag = "sidebar_back_series"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    } else {
                        SidebarActionButton(
                            icon = Icons.Filled.AutoAwesome,
                            label = when {
                                uiState.aiPending -> strings.sorting
                                uiState.aiMap != null -> strings.original
                                else -> strings.smart
                            },
                            containerColor = BablaCrimson,
                            contentColor = BablaObsidianDeep,
                            enabled = !uiState.aiPending && uiState.basePool.isNotEmpty(),
                            isLoading = uiState.aiPending,
                            onClick = { onToggleSmartOrganize(currentLang) },
                            testTag = "sidebar_smart_organize"
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        SidebarActionButton(
                            icon = Icons.Filled.DeleteSweep,
                            label = if (uiState.deadCleanupPending) {
                                "${strings.cleaningChannels} ${uiState.deadCleanupProgress.orEmpty()}".trim()
                            } else {
                                strings.cleanDeadChannels
                            },
                            containerColor = BablaSurfaceElevated,
                            contentColor = BablaTextPrimary,
                            enabled = !uiState.deadCleanupPending && !uiState.loading && uiState.basePool.isNotEmpty(),
                            isLoading = uiState.deadCleanupPending,
                            onClick = onCleanDeadChannels,
                            testTag = "sidebar_clean_dead_channels"
                        )
                        uiState.deadCleanupMessage?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelSmall,
                                color = BablaGold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    uiState.aiError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.labelSmall,
                            color = BablaCrimson,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }

                    if (uiState.aiMap != null && uiState.series == null && uiState.basePool.size > 400) {
                        Text(
                            text = strings.first400,
                            style = MaterialTheme.typography.labelSmall,
                            color = BablaTextSecondary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(bottom = 72.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.groups, key = { it }) { groupKey ->
                            val selected = uiState.selectedGroup == groupKey
                            val catFocus = rememberTvFocusVisuals(
                                selected = selected,
                                unfocusedBorderColor = Color.Transparent
                            )
                            Surface(
                                onClick = { onSelectGroup(groupKey) },
                                interactionSource = catFocus.interactionSource,
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    selected -> BablaSurfaceElevated
                                    catFocus.isFocused -> BablaSurfaceFocused
                                    else -> Color.Transparent
                                },
                                border = if (catFocus.isFocused) BorderStroke(1.5.dp, BablaGold) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .tvScale(catFocus.scale)
                                    .testTag("category_item_$groupKey")
                            ) {
                                Text(
                                    text = if (groupKey == BrowserUiState.GROUP_ALL) {
                                        strings.all
                                    } else {
                                        strings.categoryLabel(groupKey)
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (selected) BablaTextPrimary else BablaTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }

                VerticalDivider(color = BablaOutline.copy(alpha = 0.65f))

                // Main Content Area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = if (isCompact) 10.dp else 18.dp, vertical = 12.dp)
                ) {
                    uiState.series?.let { series ->
                        Text(
                            text = series.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = BablaTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }

                    // Persistent search bar at the top of the channel list
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .focusGroup()
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = {
                                Text(
                                    text = strings.search,
                                    color = BablaTextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = strings.search,
                                    tint = if (uiState.searchQuery.isNotEmpty()) BablaGold else BablaTextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    Surface(
                                        onClick = { onSearchChange("") },
                                        shape = CircleShape,
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("browser_search_clear")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = strings.closeMenu,
                                                tint = BablaTextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BablaGold,
                                unfocusedBorderColor = BablaOutline.copy(alpha = 0.75f),
                                focusedContainerColor = BablaSurfaceElevated,
                                unfocusedContainerColor = BablaSurface.copy(alpha = 0.85f),
                                focusedTextColor = BablaTextPrimary,
                                unfocusedTextColor = BablaTextPrimary,
                                cursorColor = BablaGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .dpadTextFieldNavigation(allowHorizontalEscape = true)
                                .testTag("browser_search_input")
                        )

                        if (!uiState.loading && uiState.basePool.isNotEmpty()) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BablaSurfaceElevated.copy(alpha = 0.9f))
                                    .padding(horizontal = 10.dp, vertical = 14.dp)
                            ) {
                                Text(
                                    text = "${uiState.filteredItems.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (uiState.searchQuery.isNotBlank()) BablaGold else BablaTextSecondary
                                )
                            }
                        }
                    }

                    when {
                        uiState.loading -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = BablaCrimson)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = strings.loading,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BablaTextSecondary
                                    )
                                }
                            }
                        }
                        uiState.error.isNotBlank() -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = uiState.error,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BablaCrimson
                                )
                            }
                        }
                        uiState.shownItems.isEmpty() -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = strings.nothing,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BablaTextSecondary
                                )
                            }
                        }
                        else -> {
                            val minCell = if (isLiveCard) {
                                if (isCompact) 108.dp else 138.dp
                            } else {
                                if (isCompact) 104.dp else 132.dp
                            }
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = minCell),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 76.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .focusGroup()
                            ) {
                                items(
                                    items = uiState.shownItems,
                                    key = { "${it.contentType}_${it.id}_${it.streamUrl}" }
                                ) { item ->
                                    MediaPosterCard(
                                        item = item,
                                        isLiveCard = isLiveCard,
                                        logoRefreshTick = uiState.logoRefreshTick,
                                        onClick = { onOpenItem(item) }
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

@Composable
private fun HeaderTabChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val focus = rememberTvFocusVisuals(
        selected = selected,
        unfocusedBorderColor = Color.Transparent
    )
    Surface(
        onClick = onClick,
        interactionSource = focus.interactionSource,
        shape = RoundedCornerShape(12.dp),
        color = when {
            selected -> BablaCrimson
            focus.isFocused -> BablaSurfaceFocused
            else -> BablaSurfaceElevated
        },
        border = if (focus.isFocused) BorderStroke(1.5.dp, BablaGold) else null,
        modifier = Modifier
            .height(48.dp)
            .tvScale(focus.scale)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) BablaObsidianDeep else BablaTextPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) BablaObsidianDeep else BablaTextPrimary
            )
        }
    }
}

@Composable
private fun SidebarActionButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color = BablaTextPrimary,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    val focus = rememberTvFocusVisuals(unfocusedBorderColor = Color.Transparent)
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = focus.interactionSource,
        shape = RoundedCornerShape(10.dp),
        color = if (focus.isFocused) containerColor.copy(alpha = 0.95f) else containerColor,
        border = if (focus.isFocused) BorderStroke(2.dp, BablaGold) else null,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .tvScale(focus.scale)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = contentColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MediaPosterCard(
    item: Channel,
    isLiveCard: Boolean,
    logoRefreshTick: Int,
    onClick: () -> Unit
) {
    val focusVisuals = rememberTvFocusVisuals(unfocusedBorderColor = BablaOutline.copy(alpha = 0.45f))
    val accent = Color(item.badgeColorHex)
    val displayName = remember(item.name, isLiveCard) {
        if (isLiveCard) formatPrettyChannelName(item.name) else item.name
    }

    Surface(
        onClick = onClick,
        interactionSource = focusVisuals.interactionSource,
        shape = RoundedCornerShape(14.dp),
        color = if (focusVisuals.isFocused) BablaSurfaceFocused else BablaSurface.copy(alpha = 0.94f),
        border = focusVisuals.borderStroke,
        tonalElevation = if (focusVisuals.isFocused) 6.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .tvScale(focusVisuals.scale)
            .testTag("media_card_${item.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isLiveCard) Modifier.height(66.dp)
                        else Modifier.aspectRatio(2f / 3f)
                    )
                    .background(
                        if (isLiveCard) {
                            Brush.verticalGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.22f),
                                    BablaSurfaceElevated
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                colors = listOf(BablaSurfaceElevated, BablaSurfaceElevated)
                            )
                        }
                    )
            ) {
                if (isLiveCard) {
                    if (!item.logoUrl.isNullOrBlank()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .size(width = 84.dp, height = 46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BablaObsidianDeep.copy(alpha = 0.68f))
                                .border(0.6.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                                .padding(5.dp)
                        ) {
                            key(item.logoUrl, logoRefreshTick) {
                                SubcomposeAsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(item.logoUrl)
                                        .setParameter("logo_v", logoRefreshTick)
                                        .size(160)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = displayName,
                                    contentScale = ContentScale.Fit,
                                    error = {
                                        AppLauncherLogoImage(contentDescription = displayName)
                                    },
                                    loading = {
                                        AppLauncherLogoImage(contentDescription = displayName)
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    } else {
                        AppLauncherLogoBadge(contentDescription = displayName)
                    }

                    // Compact channel number pill (top-start)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(BablaObsidianDeep.copy(alpha = 0.72f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = item.channelNumber.toString().padStart(2, '0'),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                letterSpacing = 0.3.sp
                            ),
                            color = BablaGold
                        )
                    }

                    // Backup servers count pill (top-end)
                    if (item.serverCount > 1) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(5.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(BablaEmerald.copy(alpha = 0.88f))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "${item.serverCount}×",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    lineHeight = 11.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                } else {
                    if (!item.logoUrl.isNullOrBlank()) {
                        SubcomposeAsyncImage(
                            model = item.logoUrl,
                            contentDescription = displayName,
                            contentScale = ContentScale.Crop,
                            error = {
                                Icon(
                                    imageVector = Icons.Filled.LiveTv,
                                    contentDescription = null,
                                    tint = BablaTextMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.LiveTv,
                            contentDescription = null,
                            tint = BablaTextMuted,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp)
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.1.sp
                    ),
                    color = if (focusVisuals.isFocused) BablaCrimson else BablaTextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AppLauncherLogoBadge(contentDescription: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .size(width = 84.dp, height = 46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(BablaObsidianDeep)
            .border(0.75.dp, BablaGold.copy(alpha = 0.34f), RoundedCornerShape(10.dp))
            .padding(5.dp)
    ) {
        AppLauncherLogoImage(contentDescription = contentDescription)
    }
}

@Composable
private fun AppLauncherLogoImage(contentDescription: String) {
    Image(
        painter = painterResource(id = R.drawable.ic_launcher_logo),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize()
    )
}

private val bracketMetaRegex = Regex("""\[[^\]]*]""")
private val parenStreamTagRegex = Regex(
    """\(\s*(?:\d{3,4}p|4k|uhd|fhd|hd|sd|yedek|backup|mirror|alt|main|server\s*\d*|geo[- ]?blocked|not\s*24/7)\s*\)""",
    RegexOption.IGNORE_CASE
)
private val multiSpaceRegex = Regex("""\s+""")

internal fun formatPrettyChannelName(raw: String): String {
    val cleaned = parenStreamTagRegex.replace(bracketMetaRegex.replace(raw, " "), " ")
    return multiSpaceRegex.replace(cleaned, " ").trim().ifEmpty { raw.trim() }
}
