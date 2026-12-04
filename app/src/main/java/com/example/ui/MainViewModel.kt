package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiOrganizerRepository
import com.example.data.ChannelLogoResolver
import com.example.data.LocalPreferencesStore
import com.example.data.M3uParser
import com.example.data.UserSourcesRepository
import com.example.data.XtreamClient
import com.example.data.model.BuiltInSources
import com.example.data.model.Channel
import com.example.data.model.MediaKind
import com.example.data.model.Source
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.BablaStrings
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URI

data class SeriesState(
    val id: String,
    val name: String,
    val items: List<Channel>
)

data class BrowserUiState(
    val kind: MediaKind = MediaKind.LIVE,
    val items: List<Channel> = emptyList(),
    val loading: Boolean = false,
    val error: String = "",
    val selectedGroup: String = GROUP_ALL,
    val searchQuery: String = "",
    val series: SeriesState? = null,
    val aiMap: Map<String, String>? = null,
    val aiPending: Boolean = false,
    val aiError: String? = null,
    val logosRefreshing: Boolean = false,
    val logoRefreshTick: Int = 0,
    val deadCleanupPending: Boolean = false,
    val deadCleanupProgress: String? = null,
    val deadCleanupMessage: String? = null
) {
    val basePool: List<Channel>
        get() = when {
            series != null -> series.items
            else -> items.filter { item ->
                when (kind) {
                    MediaKind.LIVE -> item.contentType == Channel.CONTENT_TYPE_LIVE
                    MediaKind.MOVIE -> item.contentType == Channel.CONTENT_TYPE_MOVIE
                    MediaKind.SERIES -> item.contentType == Channel.CONTENT_TYPE_SERIES
                }
            }
        }

    val organizedPool: List<Channel>
        get() {
            val map = aiMap
            return if (map != null && series == null) {
                basePool.map { item -> item.copy(category = map[item.name] ?: "Other") }
            } else {
                basePool
            }
        }

    val groups: List<String>
        get() = listOf(GROUP_ALL) + organizedPool.map { it.category }.distinct()

    val filteredItems: List<Channel>
        get() {
            val q = searchQuery.trim()
            return organizedPool.asSequence()
                .filter { (selectedGroup == GROUP_ALL || it.category == selectedGroup) }
                .filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) }
                .toList()
        }

    val shownItems: List<Channel>
        get() = filteredItems.take(1000)

    companion object {
        const val GROUP_ALL = "__ALL__"
    }
}

data class AddSourceFormState(
    val isPending: Boolean = false,
    val error: String? = null
)

class MainViewModel(
    private val localStore: LocalPreferencesStore,
    private val xtreamClient: XtreamClient = XtreamClient(),
    private val aiOrganizer: AiOrganizerRepository = AiOrganizerRepository(),
    private val logoResolver: ChannelLogoResolver = ChannelLogoResolver()
) : ViewModel() {

    val currentLang: StateFlow<AppLang> = localStore.selectedLang
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), AppLang.fromSystemLocale())

    private val cloudSources = MutableStateFlow<List<Source>>(emptyList())

    val savedSources: StateFlow<List<Source>> = combine(
        localStore.localSources,
        cloudSources
    ) { local, cloud ->
        val customById = LinkedHashMap<String, Source>()
        local.forEach { customById[it.id] = it }
        cloud.forEach { customById[it.id] = it }
        BuiltInSources.list + customById.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), BuiltInSources.list)

    private val _activeSource = MutableStateFlow<Source?>(null)
    val activeSource: StateFlow<Source?> = _activeSource.asStateFlow()

    private val _showAuthScreen = MutableStateFlow(false)
    val showAuthScreen: StateFlow<Boolean> = _showAuthScreen.asStateFlow()

    private val _browserState = MutableStateFlow(BrowserUiState())
    val browserState: StateFlow<BrowserUiState> = _browserState.asStateFlow()

    private val _activeChannel = MutableStateFlow<Channel?>(null)
    val activeChannel: StateFlow<Channel?> = _activeChannel.asStateFlow()

    private val _formState = MutableStateFlow(AddSourceFormState())
    val formState: StateFlow<AddSourceFormState> = _formState.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private val deadStreamUrls: StateFlow<Set<String>> = localStore.deadStreamUrls
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private var loadJob: Job? = null
    private var aiJob: Job? = null
    private var logoJob: Job? = null
    private var cleanupJob: Job? = null

    fun setLang(lang: AppLang) {
        viewModelScope.launch {
            localStore.setLang(lang)
        }
    }

    fun updateCloudSources(sources: List<Source>) {
        cloudSources.value = sources
    }

    fun openAuthScreen() {
        _showAuthScreen.value = true
    }

    fun closeAuthScreen() {
        _showAuthScreen.value = false
    }

    fun openSource(source: Source) {
        _activeSource.value = source
        _activeChannel.value = null
        _browserState.value = BrowserUiState(kind = MediaKind.LIVE, loading = true)
        loadCatalogFor(source, MediaKind.LIVE)
    }

    fun exitSource() {
        loadJob?.cancel()
        aiJob?.cancel()
        logoJob?.cancel()
        cleanupJob?.cancel()
        _activeChannel.value = null
        _activeSource.value = null
        _browserState.value = BrowserUiState()
    }

    fun selectKind(kind: MediaKind) {
        val source = _activeSource.value ?: return
        if (_browserState.value.kind == kind && _browserState.value.series == null) return
        aiJob?.cancel()
        if (source is Source.M3u && _browserState.value.items.isNotEmpty()) {
            _browserState.update {
                it.copy(
                    kind = kind,
                    loading = false,
                    error = "",
                    selectedGroup = BrowserUiState.GROUP_ALL,
                    series = null,
                    aiMap = null,
                    aiPending = false,
                    aiError = null
                )
            }
            return
        }
        _browserState.update {
            it.copy(
                kind = kind,
                loading = true,
                error = "",
                selectedGroup = BrowserUiState.GROUP_ALL,
                series = null,
                aiMap = null,
                aiPending = false,
                aiError = null
            )
        }
        loadCatalogFor(source, kind)
    }

    private fun loadCatalogFor(source: Source, kind: MediaKind) {
        loadJob?.cancel()
        cleanupJob?.cancel()
        loadJob = viewModelScope.launch {
            val result = when (source) {
                is Source.M3u -> xtreamClient.loadRemoteM3u(
                    url = source.url,
                    extraProvider = { source.extra },
                    defaultCategory = source.defaultCategory,
                    organizeCategories = source.organizeCategories,
                    verifyRemoteStreams = source.verifyExtraStreams
                )
                is Source.Xtream -> xtreamClient.fetchCatalog(
                    server = source.server,
                    username = source.username,
                    password = source.password,
                    kind = kind
                )
            }
            result.fold(
                onSuccess = { rawLoaded ->
                    val deadSnapshot = deadStreamUrls.value
                    val loaded = M3uParser.filterOutDeadServers(rawLoaded, deadSnapshot)
                    _browserState.update {
                        it.copy(items = loaded, loading = false, error = "")
                    }
                    var latestList = loaded
                    if (source is Source.M3u && source.extraUrls.isNotEmpty()) {
                        val mergedWithExtras = M3uParser.filterOutDeadServers(
                            xtreamClient.loadVerifiedExtraM3u(
                                urls = source.extraUrls,
                                baseChannels = loaded,
                                verifyStreams = source.verifyExtraStreams,
                                defaultCategory = source.defaultCategory,
                                organizeCategories = source.organizeCategories,
                                playlistDefaultCategories = source.extraPlaylistCategories
                            ),
                            deadStreamUrls.value
                        )
                        if (mergedWithExtras != loaded && _activeSource.value?.id == source.id) {
                            latestList = mergedWithExtras
                            _browserState.update {
                                it.copy(items = mergedWithExtras)
                            }
                        }
                    }
                    if (_activeSource.value?.id == source.id && latestList.isNotEmpty()) {
                        val enriched = logoResolver.enrichChannels(latestList, forceRefresh = false)
                        if (enriched != latestList && _activeSource.value?.id == source.id) {
                            _browserState.update {
                                it.copy(
                                    items = enriched,
                                    logoRefreshTick = it.logoRefreshTick + 1
                                )
                            }
                        }
                    }
                },
                onFailure = { err ->
                    _browserState.update {
                        it.copy(
                            items = emptyList(),
                            loading = false,
                            error = err.localizedMessage ?: "Could not load"
                        )
                    }
                }
            )
        }
    }

    fun refreshChannelLogos(onClearImageCache: () -> Unit = {}) {
        val source = _activeSource.value ?: return
        val currentItems = _browserState.value.items
        if (currentItems.isEmpty() || _browserState.value.logosRefreshing) return

        logoJob?.cancel()
        _browserState.update { it.copy(logosRefreshing = true) }
        onClearImageCache()
        logoJob = viewModelScope.launch {
            runCatching {
                logoResolver.enrichChannels(currentItems, forceRefresh = true)
            }.onSuccess { enriched ->
                if (_activeSource.value?.id == source.id) {
                    _browserState.update {
                        it.copy(
                            items = enriched,
                            logosRefreshing = false,
                            logoRefreshTick = it.logoRefreshTick + 1
                        )
                    }
                }
            }.onFailure {
                _browserState.update {
                    it.copy(
                        logosRefreshing = false,
                        logoRefreshTick = it.logoRefreshTick + 1
                    )
                }
            }
        }
    }

    fun cleanNonWorkingChannels(isOnline: Boolean, strings: BablaStrings) {
        val source = _activeSource.value ?: return
        val currentState = _browserState.value
        if (currentState.deadCleanupPending) return
        val targets = currentState.basePool.filter { it.streamUrl.isNotBlank() }
        if (targets.isEmpty()) return

        if (!isOnline) {
            _browserState.update { it.copy(deadCleanupMessage = strings.offlineError) }
            return
        }

        val totalUrls = targets.asSequence()
            .flatMap { it.availableServers.asSequence() }
            .distinct()
            .count()

        cleanupJob?.cancel()
        _browserState.update {
            it.copy(
                deadCleanupPending = true,
                deadCleanupProgress = "0/$totalUrls",
                deadCleanupMessage = null
            )
        }

        cleanupJob = viewModelScope.launch {
            val (deadUrls, workingCount) = xtreamClient.findDeadStreamUrls(targets) { checked, total ->
                if (_activeSource.value?.id == source.id) {
                    _browserState.update { it.copy(deadCleanupProgress = "$checked/$total") }
                }
            }
            if (_activeSource.value?.id != source.id) return@launch

            if (workingCount == 0) {
                _browserState.update {
                    it.copy(
                        deadCleanupPending = false,
                        deadCleanupProgress = null,
                        deadCleanupMessage = strings.offlineError
                    )
                }
                return@launch
            }

            if (deadUrls.isNotEmpty()) {
                localStore.addDeadStreamUrls(deadUrls)
            }

            val latestItems = _browserState.value.items
            val beforeCount = latestItems.size
            val cleaned = M3uParser.filterOutDeadServers(latestItems, deadUrls)
            val removedChannels = (beforeCount - cleaned.size).coerceAtLeast(0)

            _browserState.update { state ->
                val groupStillExists = state.selectedGroup == BrowserUiState.GROUP_ALL ||
                    cleaned.any { it.category == state.selectedGroup }
                state.copy(
                    items = cleaned,
                    selectedGroup = if (groupStillExists) state.selectedGroup else BrowserUiState.GROUP_ALL,
                    deadCleanupPending = false,
                    deadCleanupProgress = null,
                    deadCleanupMessage = if (removedChannels > 0) {
                        "$removedChannels ${strings.removedDeadSuffix}"
                    } else {
                        strings.allChannelsWorking
                    }
                )
            }
        }
    }

    fun removeDeadChannel(channel: Channel) {
        val urlsToBlock = channel.availableServers.toSet()
        if (urlsToBlock.isEmpty()) return

        val beforeList = _browserState.value.filteredItems
        val idx = beforeList.indexOfFirst {
            it.id == channel.id && (it.streamUrl == channel.streamUrl || channel.streamUrl in it.availableServers)
        }
        val nextChannel = when {
            beforeList.size <= 1 -> null
            idx < 0 || idx >= beforeList.lastIndex -> beforeList.firstOrNull { it.id != channel.id }
            else -> beforeList.getOrNull(idx + 1)
        }

        viewModelScope.launch {
            localStore.addDeadStreamUrls(urlsToBlock)
        }

        _browserState.update { state ->
            val cleaned = M3uParser.filterOutDeadServers(state.items, urlsToBlock)
            val groupStillExists = state.selectedGroup == BrowserUiState.GROUP_ALL ||
                cleaned.any { it.category == state.selectedGroup }
            state.copy(
                items = cleaned,
                selectedGroup = if (groupStillExists) state.selectedGroup else BrowserUiState.GROUP_ALL
            )
        }

        if (nextChannel != null) {
            playChannel(nextChannel)
        } else {
            _activeChannel.value = null
        }
    }

    fun selectGroup(group: String) {
        _browserState.update { it.copy(selectedGroup = group) }
    }

    fun updateSearchQuery(query: String) {
        _browserState.update { it.copy(searchQuery = query) }
    }

    fun exitSeries() {
        _browserState.update {
            it.copy(series = null, selectedGroup = BrowserUiState.GROUP_ALL, searchQuery = "")
        }
    }

    fun openItem(item: Channel) {
        val source = _activeSource.value ?: return
        if (item.contentType == Channel.CONTENT_TYPE_SERIES &&
            _browserState.value.series == null &&
            source is Source.Xtream
        ) {
            loadJob?.cancel()
            _browserState.update { it.copy(loading = true, error = "") }
            loadJob = viewModelScope.launch {
                val res = xtreamClient.fetchEpisodes(
                    server = source.server,
                    username = source.username,
                    password = source.password,
                    seriesId = item.id
                )
                res.fold(
                    onSuccess = { eps ->
                        _browserState.update {
                            it.copy(
                                loading = false,
                                series = SeriesState(id = item.id, name = item.name, items = eps),
                                selectedGroup = BrowserUiState.GROUP_ALL,
                                searchQuery = ""
                            )
                        }
                    },
                    onFailure = { err ->
                        _browserState.update {
                            it.copy(
                                loading = false,
                                error = err.localizedMessage ?: "Failed to load episodes"
                            )
                        }
                    }
                )
            }
        } else if (item.streamUrl.isNotBlank()) {
            val isFav = item.id in _favoriteIds.value
            _activeChannel.value = item.copy(isFavorite = isFav)
        }
    }

    fun toggleSmartOrganize(lang: AppLang) {
        val current = _browserState.value
        if (current.aiMap != null) {
            aiJob?.cancel()
            _browserState.update {
                it.copy(
                    aiMap = null,
                    aiPending = false,
                    aiError = null,
                    selectedGroup = BrowserUiState.GROUP_ALL
                )
            }
            return
        }
        val names = current.basePool.map { it.name }.distinct().take(400)
        if (names.isEmpty()) return

        aiJob?.cancel()
        _browserState.update { it.copy(aiPending = true, aiError = null) }
        aiJob = viewModelScope.launch {
            val res = aiOrganizer.organizeNames(names, lang.englishName)
            res.fold(
                onSuccess = { mapping ->
                    _browserState.update {
                        it.copy(
                            aiMap = mapping,
                            aiPending = false,
                            aiError = null,
                            selectedGroup = BrowserUiState.GROUP_ALL
                        )
                    }
                },
                onFailure = { err ->
                    _browserState.update {
                        it.copy(
                            aiPending = false,
                            aiError = err.localizedMessage ?: "Smart Organize failed"
                        )
                    }
                }
            )
        }
    }

    fun playChannel(channel: Channel) {
        _activeChannel.value = channel.copy(isFavorite = channel.id in _favoriteIds.value)
    }

    fun closePlayer() {
        _activeChannel.value = null
    }

    fun toggleFavorite(channel: Channel) {
        _favoriteIds.update { prev ->
            if (channel.id in prev) prev - channel.id else prev + channel.id
        }
        _activeChannel.update { cur ->
            if (cur?.id == channel.id) cur.copy(isFavorite = !cur.isFavorite) else cur
        }
    }

    fun switchServer(serverIndex: Int? = null) {
        _activeChannel.update { current ->
            if (current == null || current.serverCount <= 1) return@update current
            if (serverIndex != null) {
                current.withServerIndex(serverIndex)
            } else {
                current.nextServer()
            }
        }
    }

    fun zapNext() {
        val list = _browserState.value.filteredItems
        val current = _activeChannel.value ?: return
        if (list.isEmpty()) return
        val idx = list.indexOfFirst {
            it.id == current.id && (it.streamUrl == current.streamUrl || current.streamUrl in it.availableServers)
        }
        val next = if (idx < 0 || idx >= list.lastIndex) list.first() else list[idx + 1]
        playChannel(next)
    }

    fun zapPrevious() {
        val list = _browserState.value.filteredItems
        val current = _activeChannel.value ?: return
        if (list.isEmpty()) return
        val idx = list.indexOfFirst {
            it.id == current.id && (it.streamUrl == current.streamUrl || current.streamUrl in it.availableServers)
        }
        val prev = if (idx <= 0) list.last() else list[idx - 1]
        playChannel(prev)
    }

    fun clearFormError() {
        _formState.update { it.copy(error = null) }
    }

    fun addM3uSource(
        name: String,
        url: String,
        onSavedToCloud: (Source) -> Unit
    ) {
        val trimmedUrl = url.trim()
        if (!M3uParser.isValidStreamUrl(trimmedUrl)) {
            _formState.value = AddSourceFormState(
                isPending = false,
                error = "Enter a valid playlist link starting with http:// or https://"
            )
            return
        }
        val source = Source.M3u(
            id = "src_${java.lang.Long.toString(System.currentTimeMillis(), 36)}",
            name = name.trim().ifBlank { "My playlist" }.take(120),
            url = trimmedUrl
        )
        viewModelScope.launch {
            _formState.value = AddSourceFormState(isPending = true, error = null)
            localStore.addLocalSource(source)
            onSavedToCloud(source)
            _formState.value = AddSourceFormState(isPending = false, error = null)
            openSource(source)
        }
    }

    fun addXtreamSource(
        name: String,
        server: String,
        username: String,
        password: String,
        onSavedToCloud: (Source) -> Unit
    ) {
        val normalizedServer = XtreamClient.normalizeServer(server)
        val trimmedUser = username.trim()
        viewModelScope.launch {
            _formState.value = AddSourceFormState(isPending = true, error = null)
            val loginResult = xtreamClient.login(normalizedServer, trimmedUser, password)
            loginResult.fold(
                onSuccess = {
                    val hostFallback = runCatching { URI(normalizedServer).host }.getOrNull()
                    val displayName = name.trim().ifBlank { hostFallback ?: "Xtream" }.take(120)
                    val source = Source.Xtream(
                        id = "src_${java.lang.Long.toString(System.currentTimeMillis(), 36)}",
                        name = displayName,
                        server = normalizedServer,
                        username = trimmedUser,
                        password = password
                    )
                    localStore.addLocalSource(source)
                    onSavedToCloud(source)
                    _formState.value = AddSourceFormState(isPending = false, error = null)
                    openSource(source)
                },
                onFailure = { err ->
                    _formState.value = AddSourceFormState(
                        isPending = false,
                        error = err.localizedMessage ?: "Sign in failed"
                    )
                }
            )
        }
    }

    fun removeSource(sourceId: String, onDeleteFromCloud: (String) -> Unit) {
        if (sourceId.startsWith("builtin-")) return
        viewModelScope.launch {
            localStore.removeLocalSource(sourceId)
            onDeleteFromCloud(sourceId)
        }
    }
}

sealed interface CloudSyncState {
    data object Loading : CloudSyncState
    data class Ready(val sources: List<Source>) : CloudSyncState
    data class Error(val message: String) : CloudSyncState
}

/**
 * Auth-gated ViewModel instantiated strictly inside `key(uid)` when `currentUser != null`.
 */
class CloudSyncViewModel(
    private val repository: UserSourcesRepository,
    private val currentUserId: String
) : ViewModel() {

    val cloudSourcesState: StateFlow<CloudSyncState> = repository.observeUserSources(currentUserId)
        .map<List<Source>, CloudSyncState> { CloudSyncState.Ready(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing cloud sources", rootError)
            emit(CloudSyncState.Error(rootError.message ?: "Failed to sync playlists"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = CloudSyncState.Loading
        )

    fun syncProfile(displayName: String, preferredLang: AppLang) {
        viewModelScope.launch {
            repository.upsertUserProfile(currentUserId, displayName, preferredLang)
        }
    }

    fun saveSource(source: Source) {
        if (source.isBuiltIn) return
        viewModelScope.launch {
            repository.saveUserSource(currentUserId, source)
        }
    }

    fun deleteSource(sourceId: String) {
        if (sourceId.startsWith("builtin-")) return
        viewModelScope.launch {
            repository.deleteUserSource(currentUserId, sourceId)
        }
    }

    private companion object {
        const val TAG = "CloudSyncVM"
    }
}
