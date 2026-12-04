package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppReleaseRepository
import com.example.data.AppStatsRepository
import com.example.data.UserSourcesRepository
import com.example.firebase.configureAppCheck
import com.example.player.BablaPlayerManager
import com.example.player.isCurrentlyOnline
import com.example.ui.CloudSyncState
import com.example.ui.CloudSyncViewModel
import com.example.ui.MainViewModel
import com.example.ui.components.BablaRoomBackdrop
import com.example.ui.components.FloatingLangPicker
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.components.attemptAutoSignIn
import com.example.ui.components.authStateFlow
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.AppStringsTable
import com.example.ui.i18n.LocalStrings
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BrowserScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.theme.BablaTvTheme
import com.example.update.AppUpdateNotifier
import com.example.update.UpdateCheckWorker
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val UPDATE_TELEGRAM_URL = "https://t.me/slvytv"

class MainActivity : ComponentActivity() {
    private var openUpdateFromIntent by mutableStateOf(false)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
        if (intent.getBooleanExtra(AppUpdateNotifier.EXTRA_OPEN_UPDATE_DIALOG, false)) {
            openUpdateFromIntent = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        if (intent?.getBooleanExtra(AppUpdateNotifier.EXTRA_OPEN_UPDATE_DIALOG, false) == true) {
            openUpdateFromIntent = true
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            BablaTvTheme {
                val context = LocalContext.current
                val app = context.applicationContext as BablaTvApp
                val scope = rememberCoroutineScope()

                val mainViewModel: MainViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            MainViewModel(
                                localStore = app.localStore,
                                xtreamClient = app.xtreamClient,
                                aiOrganizer = app.aiOrganizer,
                                logoResolver = app.logoResolver
                            )
                        }
                    }
                )

                val currentLang by mainViewModel.currentLang.collectAsStateWithLifecycle()
                val savedSources by mainViewModel.savedSources.collectAsStateWithLifecycle()
                val activeSource by mainViewModel.activeSource.collectAsStateWithLifecycle()
                val showAuthScreen by mainViewModel.showAuthScreen.collectAsStateWithLifecycle()
                val browserState by mainViewModel.browserState.collectAsStateWithLifecycle()
                val activeChannel by mainViewModel.activeChannel.collectAsStateWithLifecycle()
                val formState by mainViewModel.formState.collectAsStateWithLifecycle()

                val auth = remember { Firebase.auth }
                val currentUser by auth.authStateFlow()
                    .collectAsStateWithLifecycle(initialValue = auth.currentUser)

                val firestoreDb by produceState<FirebaseFirestore?>(initialValue = null, context) {
                    value = withContext(Dispatchers.IO) {
                        runCatching {
                            FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
                        }.getOrNull()
                    }
                }
                val statsRepo = remember(firestoreDb) {
                    firestoreDb?.let { AppStatsRepository(it) }
                }
                val installCount by remember(statsRepo) {
                    statsRepo?.observeInstallCount() ?: flowOf(null)
                }.collectAsStateWithLifecycle(initialValue = null)

                val releaseRepo = remember(firestoreDb) {
                    firestoreDb?.let { AppReleaseRepository(it) }
                }
                val latestRelease by remember(releaseRepo) {
                    releaseRepo?.observeLatestRelease() ?: flowOf(null)
                }.collectAsStateWithLifecycle(initialValue = null)

                var showUpdateDialog by remember { mutableStateOf(false) }
                var dismissedUpdateVersion by remember { mutableIntStateOf(0) }
                var hasNotifPermission by remember {
                    mutableStateOf(AppUpdateNotifier.hasNotificationPermission(context))
                }
                val hasNewUpdate = latestRelease?.isNewerThan(BuildConfig.VERSION_CODE) == true

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    hasNotifPermission = granted || AppUpdateNotifier.hasNotificationPermission(context)
                    scope.launch {
                        app.localStore.markNotificationPermissionAsked()
                    }
                }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !AppUpdateNotifier.hasNotificationPermission(context) &&
                        !app.localStore.hasAskedNotificationPermission()
                    ) {
                        app.localStore.markNotificationPermissionAsked()
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                LaunchedEffect(releaseRepo, currentUser?.uid, currentUser?.isEmailVerified) {
                    val repo = releaseRepo ?: return@LaunchedEffect
                    if (AppReleaseRepository.isAdminUser(currentUser)) {
                        repo.syncAdminBuildIfNewer(
                            currentVersionCode = BuildConfig.VERSION_CODE,
                            currentVersionName = BuildConfig.VERSION_NAME
                        )
                    }
                }

                LaunchedEffect(openUpdateFromIntent) {
                    if (openUpdateFromIntent) {
                        showUpdateDialog = true
                        openUpdateFromIntent = false
                    }
                }

                LaunchedEffect(latestRelease, hasNotifPermission) {
                    val release = latestRelease ?: return@LaunchedEffect
                    if (release.isNewerThan(BuildConfig.VERSION_CODE)) {
                        val lastNotified = app.localStore.getLastNotifiedVersion()
                        if (release.latestVersionCode > lastNotified) {
                            val posted = AppUpdateNotifier.showUpdateNotification(
                                context = context,
                                release = release,
                                systemLang = AppLang.fromSystemLocale()
                            )
                            if (posted) {
                                app.localStore.setLastNotifiedVersion(release.latestVersionCode)
                            }
                        }
                        if (dismissedUpdateVersion != release.latestVersionCode) {
                            showUpdateDialog = true
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    val credentialManager = withContext(Dispatchers.IO) {
                        CredentialManager.create(context)
                    }
                    attemptAutoSignIn(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope
                    )
                }

                LaunchedEffect(statsRepo) {
                    val repo = statsRepo ?: return@LaunchedEffect
                    if (!app.localStore.isInstallRecorded()) {
                        val installId = app.localStore.getOrCreateInstallId()
                        if (repo.registerInstallIfNeeded(installId).isSuccess) {
                            app.localStore.markInstallRecorded()
                        }
                    }
                }

                var cloudSyncVm by remember { mutableStateOf<CloudSyncViewModel?>(null) }
                var syncedCount by remember { mutableStateOf(0) }
                val user = currentUser
                val readyDb = firestoreDb

                if (user != null && readyDb != null) {
                    key(user.uid) {
                        val vm: CloudSyncViewModel = viewModel(
                            key = user.uid,
                            factory = viewModelFactory {
                                initializer {
                                    CloudSyncViewModel(
                                        repository = UserSourcesRepository(readyDb),
                                        currentUserId = user.uid
                                    )
                                }
                            }
                        )
                        DisposableEffect(vm) {
                            cloudSyncVm = vm
                            onDispose {
                                if (cloudSyncVm === vm) {
                                    cloudSyncVm = null
                                }
                            }
                        }

                        val syncState by vm.cloudSourcesState.collectAsStateWithLifecycle()
                        LaunchedEffect(syncState) {
                            if (syncState is CloudSyncState.Ready) {
                                val list = (syncState as CloudSyncState.Ready).sources
                                syncedCount = list.size
                                mainViewModel.updateCloudSources(list)
                            }
                        }

                        LaunchedEffect(user.uid, currentLang) {
                            vm.syncProfile(
                                displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "BABLA User",
                                preferredLang = currentLang
                            )
                        }
                    }
                } else {
                    LaunchedEffect(Unit) {
                        cloudSyncVm = null
                        syncedCount = 0
                        mainViewModel.updateCloudSources(emptyList())
                    }
                }

                val playerManager = remember { BablaPlayerManager(applicationContext) }
                val playerState by playerManager.state.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current
                val latestActiveChannel by rememberUpdatedState(activeChannel)

                DisposableEffect(lifecycleOwner, playerManager) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_STOP -> playerManager.pausePlayback()
                            Lifecycle.Event.ON_START -> {
                                UpdateCheckWorker.checkNow(applicationContext)
                                if (latestActiveChannel != null) {
                                    playerManager.resumePlaybackIfActive()
                                }
                            }
                            Lifecycle.Event.ON_DESTROY -> playerManager.release()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                        playerManager.release()
                    }
                }

                val strings = remember(currentLang) { AppStringsTable.forLang(currentLang) }
                val layoutDirection = if (currentLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

                CompositionLocalProvider(
                    LocalLayoutDirection provides layoutDirection,
                    LocalStrings provides strings
                ) {
                    val openUpdateUrl: () -> Unit = {
                        val targetUrl = latestRelease?.downloadUrl ?: UPDATE_TELEGRAM_URL
                        val launched = runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }.isSuccess
                        if (!launched && targetUrl != UPDATE_TELEGRAM_URL) {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(UPDATE_TELEGRAM_URL))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }.onFailure {
                                Toast.makeText(context, targetUrl, Toast.LENGTH_LONG).show()
                            }
                        } else if (!launched) {
                            Toast.makeText(context, targetUrl, Toast.LENGTH_LONG).show()
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        val playing = activeChannel
                        if (playing != null) {
                            PlayerScreen(
                                channel = playing,
                                channelList = browserState.filteredItems.ifEmpty { browserState.items },
                                playerManager = playerManager,
                                playerState = playerState,
                                onSelectChannel = { mainViewModel.playChannel(it) },
                                onSwitchServer = { serverIndex -> mainViewModel.switchServer(serverIndex) },
                                onZapNext = { mainViewModel.zapNext() },
                                onZapPrevious = { mainViewModel.zapPrevious() },
                                onToggleFavorite = { mainViewModel.toggleFavorite(playing) },
                                onRemoveDeadChannel = { deadCh -> mainViewModel.removeDeadChannel(deadCh) },
                                onBack = {
                                    playerManager.stop()
                                    mainViewModel.closePlayer()
                                }
                            )
                        } else {
                            BablaRoomBackdrop {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    val selectedSource = activeSource
                                    when {
                                        showAuthScreen -> {
                                            AuthScreen(
                                                currentUser = user,
                                                syncedSourceCount = syncedCount,
                                                onBack = mainViewModel::closeAuthScreen,
                                                latestRelease = latestRelease,
                                                onPublishRelease = releaseRepo?.let { repo ->
                                                    { code, name, url, notes, force ->
                                                        repo.publishRelease(code, name, url, notes, force)
                                                    }
                                                }
                                            )
                                        }
                                        selectedSource != null -> {
                                            BrowserScreen(
                                                source = selectedSource,
                                                uiState = browserState,
                                                currentLang = currentLang,
                                                onSelectKind = mainViewModel::selectKind,
                                                onSelectGroup = mainViewModel::selectGroup,
                                                onSearchChange = mainViewModel::updateSearchQuery,
                                                onOpenItem = mainViewModel::openItem,
                                                onExitSeries = mainViewModel::exitSeries,
                                                onToggleSmartOrganize = mainViewModel::toggleSmartOrganize,
                                                onRefreshLogos = {
                                                    mainViewModel.refreshChannelLogos {
                                                        BablaTvApp.clearLogoCaches(applicationContext)
                                                    }
                                                },
                                                onCleanDeadChannels = {
                                                    mainViewModel.cleanNonWorkingChannels(
                                                        isOnline = isCurrentlyOnline(applicationContext),
                                                        strings = strings
                                                    )
                                                },
                                                onExit = mainViewModel::exitSource
                                            )
                                        }
                                        else -> {
                                            SetupScreen(
                                                sources = savedSources,
                                                isSignedIn = user != null,
                                                installCount = installCount,
                                                formState = formState,
                                                onOpenSource = mainViewModel::openSource,
                                                onOpenAuth = mainViewModel::openAuthScreen,
                                                onAddXtream = { name, server, username, password ->
                                                    mainViewModel.addXtreamSource(
                                                        name = name,
                                                        server = server,
                                                        username = username,
                                                        password = password,
                                                        onSavedToCloud = { saved ->
                                                            cloudSyncVm?.saveSource(saved)
                                                        }
                                                    )
                                                },
                                                onAddM3u = { name, url ->
                                                    mainViewModel.addM3uSource(
                                                        name = name,
                                                        url = url,
                                                        onSavedToCloud = { saved ->
                                                            cloudSyncVm?.saveSource(saved)
                                                        }
                                                    )
                                                },
                                                onRemoveSource = { id ->
                                                    mainViewModel.removeSource(id) { removedId ->
                                                        cloudSyncVm?.deleteSource(removedId)
                                                    }
                                                },
                                                onClearError = mainViewModel::clearFormError,
                                                availableUpdate = latestRelease,
                                                onOpenUpdate = { showUpdateDialog = true }
                                            )
                                        }
                                    }

                                    FloatingLangPicker(
                                        currentLang = currentLang,
                                        onPickLang = mainViewModel::setLang,
                                        onUpdateClick = { showUpdateDialog = true },
                                        hasUpdate = hasNewUpdate,
                                        modifier = Modifier
                                            .align(AbsoluteAlignment.BottomLeft)
                                            .windowInsetsPadding(WindowInsets.navigationBars)
                                            .padding(16.dp)
                                    )
                                }
                            }
                        }

                        if (showUpdateDialog) {
                            val systemLang = AppLang.fromSystemLocale()
                            UpdateAvailableDialog(
                                release = latestRelease,
                                systemLang = systemLang,
                                systemStrings = AppStringsTable.forLang(systemLang),
                                onUpdateNow = openUpdateUrl,
                                onDismiss = {
                                    latestRelease?.latestVersionCode?.let { dismissedUpdateVersion = it }
                                    showUpdateDialog = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


