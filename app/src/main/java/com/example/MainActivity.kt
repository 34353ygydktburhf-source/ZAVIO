package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.findActivity
import com.example.data.firebase.signOutUser
import com.example.data.repository.AiGameRepository
import com.example.data.repository.GamePulseRepository
import com.example.i18n.AppLanguage
import com.example.i18n.CreatorRegion
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.components.AmbientLiquidGlassBackground
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.MainNavTab
import com.example.ui.components.MinimalBottomStatusIcon
import com.example.ui.components.ZavioSkeletonLedgerScreen
import com.example.ui.screens.AiDiscoveryScreen
import com.example.ui.screens.AuthOnboardingScreen
import com.example.ui.screens.DeveloperGameEditorSheet
import com.example.ui.screens.DeveloperStoreSettingsScreen
import com.example.ui.screens.DeveloperWelcomeScreen
import com.example.ui.screens.DeviceCompatibilityScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GameDetailScreen
import com.example.ui.screens.GameJourneyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NewSupportTicketScreen
import com.example.ui.screens.NewUserWelcomeScreen
import com.example.ui.screens.OfficialInstallScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialFeedScreen
import com.example.ui.screens.StoreAndSupportScreen
import com.example.ui.screens.StoreControlSettingsScreen
import com.example.ui.screens.SupportThreadChatScreen
import com.example.ui.screens.SupportTicketsScreen
import com.example.ui.screens.TradeChatRoomScreen
import com.example.ui.screens.TradeChatsInboxScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GamePulseTheme
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.GamePulseViewModel
import com.example.util.DeviceAnalyzer
import com.example.util.LocalCatalogAndFavoritesStore
import com.example.util.NetworkObserver
import com.example.util.ThemePreferences
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch Intent before UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        WindowCompat.getInsetsController(window, window.decorView)
            .show(WindowInsetsCompat.Type.statusBars())
        setContent {
            GamePulseRootApp()
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun GamePulseRootApp() {
    if (LocalInspectionMode.current) {
        GamePulseTheme(isArabic = true, isDarkTheme = true) {
            CompositionLocalProvider(
                LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                LocalAppLanguage provides AppLanguage.ARABIC
            ) {
                AuthOnboardingScreen(
                    selectedLanguage = AppLanguage.ARABIC,
                    selectedRegion = CreatorRegion.BOTH,
                    onLanguageChange = {},
                    onRegionChange = {},
                    onPlatformsGenresConfirmed = { _, _ -> },
                    onAuthSuccess = {}
                )
            }
        }
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDarkTheme by ThemePreferences.observeIsDarkMode(context)
        .collectAsStateWithLifecycle(initialValue = true)
    val savedLangCode by ThemePreferences.observeAppLanguage(context)
        .collectAsStateWithLifecycle(initialValue = AppLanguage.ARABIC.code)
    val persistedLanguage = remember(savedLangCode) { AppLanguage.fromCode(savedLangCode) }

    var pendingLanguage by remember(persistedLanguage) { mutableStateOf(persistedLanguage) }
    var pendingRegion by remember { mutableStateOf(CreatorRegion.BOTH) }
    var pendingPlatforms by remember { mutableStateOf(listOf("ANDROID", "PC")) }
    var pendingGenres by remember { mutableStateOf(listOf("Strategy", "Action RPG")) }

    val auth = remember(context) {
        runCatching {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            Firebase.auth
        }.getOrNull()
    }
    val authFlow = remember(auth) { auth?.authStateFlow() ?: flowOf(null) }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth?.currentUser)

    val hostActivity = remember(context) { context.findActivity() as? ComponentActivity }
    DisposableEffect(hostActivity, isDarkTheme) {
        if (hostActivity != null) {
            WindowCompat.getInsetsController(hostActivity.window, hostActivity.window.decorView).apply {
                show(WindowInsetsCompat.Type.statusBars())
                isAppearanceLightStatusBars = !isDarkTheme
                isAppearanceLightNavigationBars = !isDarkTheme
            }
        }
        onDispose {}
    }

    GamePulseTheme(
        isArabic = pendingLanguage == AppLanguage.ARABIC,
        isDarkTheme = isDarkTheme
    ) {
        val user = currentUser
        if (user == null) {
            CompositionLocalProvider(
                LocalAppStrings provides stringsFor(pendingLanguage),
                LocalAppLanguage provides pendingLanguage
            ) {
                AuthOnboardingScreen(
                    selectedLanguage = pendingLanguage,
                    selectedRegion = pendingRegion,
                    onLanguageChange = { lang ->
                        pendingLanguage = lang
                        scope.launch {
                            ThemePreferences.setAppLanguage(context, lang.code)
                        }
                    },
                    onRegionChange = { pendingRegion = it },
                    onPlatformsGenresConfirmed = { platforms, genres ->
                        pendingPlatforms = platforms
                        pendingGenres = genres
                    },
                    onAuthSuccess = {}
                )
            }
        } else {
            val uid = user.uid
            key(uid) {
                AuthenticatedGamePulseShell(
                    currentUser = user,
                    initialLanguage = pendingLanguage,
                    initialRegion = pendingRegion,
                    initialPlatforms = pendingPlatforms,
                    initialGenres = pendingGenres,
                    isDarkTheme = isDarkTheme,
                    onThemeChange = { dark ->
                        scope.launch {
                            ThemePreferences.setDarkMode(context, dark)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedGamePulseShell(
    currentUser: FirebaseUser,
    initialLanguage: AppLanguage,
    initialRegion: CreatorRegion,
    initialPlatforms: List<String>,
    initialGenres: List<String>,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    val uid = currentUser.uid
    val displayName = currentUser.displayName.orEmpty().ifBlank { "Player" }
    val email = currentUser.email?.takeIf { it.isNotBlank() }
        ?: currentUser.providerData.firstOrNull { !it.email.isNullOrBlank() }?.email.orEmpty()
    val emailVerified = currentUser.isEmailVerified

    LaunchedEffect(uid) {
        runCatching { currentUser.reload().await() }
    }

    val viewModel: GamePulseViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GamePulseViewModel(
                    repository = GamePulseRepository(db),
                    aiRepository = AiGameRepository(),
                    localStore = LocalCatalogAndFavoritesStore(app),
                    currentUserId = uid,
                    currentUserDisplayName = displayName,
                    currentUserEmail = email,
                    isEmailVerified = emailVerified,
                    initialLanguage = initialLanguage,
                    initialRegion = initialRegion,
                    initialPlatforms = initialPlatforms,
                    initialGenres = initialGenres
                )
            }
        }
    )

    val language by viewModel.language.collectAsStateWithLifecycle()
    val creatorRegion by viewModel.creatorRegion.collectAsStateWithLifecycle()
    val devConfigState by viewModel.developerConfigState.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val allGames by viewModel.allCatalogGames.collectAsStateWithLifecycle()
    val isDiscoveringOnlineGames by viewModel.isDiscoveringOnlineGames.collectAsStateWithLifecycle()
    val savedGamesState by viewModel.savedGamesState.collectAsStateWithLifecycle()
    val storeItemsState by viewModel.storeItemsState.collectAsStateWithLifecycle()
    val aiChatMessages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
    val isAiChatReplying by viewModel.isAiChatReplying.collectAsStateWithLifecycle()
    val buildingCardMessageId by viewModel.buildingCardForMessageId.collectAsStateWithLifecycle()
    val aiCompatState by viewModel.aiCompatState.collectAsStateWithLifecycle()
    val userThreadsState by viewModel.userThreadsState.collectAsStateWithLifecycle()
    val developerInboxState by viewModel.developerInboxState.collectAsStateWithLifecycle()
    val activeMessagesState by viewModel.activeThreadMessagesState.collectAsStateWithLifecycle()
    val communityPostsState by viewModel.communityPostsState.collectAsStateWithLifecycle()
    val communityLikesState by viewModel.communityLikesState.collectAsStateWithLifecycle()
    val activePostCommentsState by viewModel.activePostCommentsState.collectAsStateWithLifecycle()
    val sellerContactsByPostId by viewModel.sellerContactsByPostId.collectAsStateWithLifecycle()
    val tradeChatsState by viewModel.tradeChatsState.collectAsStateWithLifecycle()
    val activeTradeChatMessagesState by viewModel.activeTradeChatMessagesState.collectAsStateWithLifecycle()
    val activeHeldPiiState by viewModel.activeHeldPiiState.collectAsStateWithLifecycle()
    val isBootstrapping by viewModel.isBootstrapping.collectAsStateWithLifecycle()
    val welcomeDismissed by viewModel.welcomeDismissed.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isDeveloper by viewModel.isDeveloperState.collectAsStateWithLifecycle()
    val isSavingDevConfig by viewModel.isSavingDevConfig.collectAsStateWithLifecycle()
    val devGameDraftState by viewModel.devGameDraftState.collectAsStateWithLifecycle()
    val resolvedEmail by viewModel.resolvedEmail.collectAsStateWithLifecycle()
    val savedIds by viewModel.effectiveSavedIds.collectAsStateWithLifecycle()
    val viewedAuthorProfileState by viewModel.viewedAuthorProfileState.collectAsStateWithLifecycle()
    var showDevAddGameSheet by remember { mutableStateOf(false) }
    var viewedAuthorFallbackName by remember { mutableStateOf("") }
    var viewedAuthorFallbackIsDev by remember { mutableStateOf(false) }
    var viewedAuthorFallbackPhoto by remember { mutableStateOf("") }

    val strings = stringsFor(language)
    val layoutDirection = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val isOnline by NetworkObserver.observeIsOnline(context)
        .collectAsStateWithLifecycle(initialValue = NetworkObserver.isCurrentlyOnline(context))
    var skeletonRetryTick by remember { mutableIntStateOf(0) }
    var allowOfflineCacheView by remember { mutableStateOf(false) }

    var wasOffline by remember { mutableStateOf(!isOnline) }
    LaunchedEffect(isOnline) {
        if (isOnline) {
            allowOfflineCacheView = false
            if (wasOffline) {
                wasOffline = false
                viewModel.retryFailedStreams()
            }
        } else {
            wasOffline = true
        }
    }

    val devConfig = (devConfigState as? DataState.Success)?.data
    val userProfile = (userProfileState as? DataState.Success)?.data
    val resolvedPlayerName = userProfile?.displayName?.trim()?.ifBlank { displayName } ?: displayName

    val unreadDevCount = remember(developerInboxState, isDeveloper) {
        if (!isDeveloper) 0
        else (developerInboxState as? DataState.Success)?.data?.count { it.unreadByDeveloper } ?: 0
    }
    val tradeBadgeCount = remember(tradeChatsState, isDeveloper) {
        val chats = (tradeChatsState as? DataState.Success)?.data.orEmpty()
        if (isDeveloper) {
            chats.count { it.mediatorStatus == "REQUESTED" }
        } else {
            chats.count { it.mediatorStatus == "JOINED" }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    var bootstrapTimedOut by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(2_500L)
        bootstrapTimedOut = true
    }

    val hasCodeError = remember(
        isOnline,
        isBootstrapping,
        devConfigState,
        userProfileState,
        communityPostsState,
        storeItemsState,
        savedGamesState,
        userThreadsState,
        tradeChatsState
    ) {
        isOnline && !isBootstrapping && (
            devConfigState is DataState.Error ||
                userProfileState is DataState.Error ||
                communityPostsState is DataState.Error ||
                storeItemsState is DataState.Error ||
                savedGamesState is DataState.Error ||
                userThreadsState is DataState.Error ||
                tradeChatsState is DataState.Error
            )
    }

    GamePulseTheme(
        isArabic = language == AppLanguage.ARABIC,
        isDarkTheme = isDarkTheme
    ) {
        CompositionLocalProvider(
            LocalAppStrings provides strings,
            LocalAppLanguage provides language,
            LocalLayoutDirection provides layoutDirection
        ) {
            val isStillBootstrapping =
                (isBootstrapping || devConfigState is DataState.Loading || userProfileState is DataState.Loading) &&
                    !bootstrapTimedOut

            if (!isOnline) {
                // App-wide offline skeleton shimmer (never displays pre-cached content while offline)
                ZavioSkeletonLedgerScreen(
                    isOffline = true,
                    retryTick = skeletonRetryTick
                )
            } else if (isStillBootstrapping && !welcomeDismissed) {
                ZavioSkeletonLedgerScreen(
                    isOffline = false,
                    retryTick = skeletonRetryTick
                )
            } else if (!welcomeDismissed && userProfile?.onboardingCompleted != true) {
                if (isDeveloper) {
                    DeveloperWelcomeScreen(
                        developerConfig = devConfig,
                        isSaving = isSavingDevConfig,
                        onSaveAndEnter = { devName, storeTitle, storeSubtitle, storeUrl, whatsapp, fb, ig, tiktok, twitter, instapay ->
                            viewModel.saveDeveloperWelcomeConfig(
                                devName = devName,
                                storeTitle = storeTitle,
                                storeSubtitle = storeSubtitle,
                                storeUrl = storeUrl,
                                whatsappNumber = whatsapp,
                                facebookUrl = fb,
                                instagramUrl = ig,
                                tiktokUrl = tiktok,
                                twitterUrl = twitter,
                                instapayUrl = instapay,
                                onDone = {}
                            )
                        }
                    )
                } else {
                    NewUserWelcomeScreen(
                        userName = resolvedPlayerName,
                        developerConfig = devConfig,
                        onContinue = { viewModel.completeUserWelcome() }
                    )
                }
            } else {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: MainNavTab.HOME.route

                val topLevelRoutes = remember {
                    MainNavTab.entries.map { it.route }.toSet() + "store_support"
                }
                val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                val showFloatingNavBar = currentRoute in topLevelRoutes && !isImeVisible

                val tabLabels = mapOf(
                    MainNavTab.HOME to strings.tabHome,
                    MainNavTab.COMMUNITY to strings.tabCommunity,
                    MainNavTab.AI_HUB to strings.tabAiDiscovery,
                    MainNavTab.FAVORITES to strings.tabFavorites
                )

                val backdropLayer = rememberGraphicsLayer()
                var backdropOriginInRoot by remember { mutableStateOf(Offset.Zero) }
                var hasRecordedBackdrop by remember { mutableStateOf(false) }
                var backdropTick by remember { mutableIntStateOf(0) }
                var isNavBarCompact by remember { mutableStateOf(false) }
                var scrollAccum by remember { mutableFloatStateOf(0f) }

                LaunchedEffect(currentRoute, showFloatingNavBar) {
                    isNavBarCompact = false
                    scrollAccum = 0f
                    delay(180L)
                    backdropTick += 1
                    delay(360L)
                    backdropTick += 1
                }

                val navBarNestedScroll = remember {
                    object : NestedScrollConnection {
                        override fun onPostScroll(
                            consumed: Offset,
                            available: Offset,
                            source: NestedScrollSource
                        ): Offset {
                            if (consumed.y != 0f || consumed.x != 0f) {
                                backdropTick += 1
                            }
                            if (source == NestedScrollSource.UserInput) {
                                val dy = when {
                                    consumed.y != 0f -> consumed.y
                                    isNavBarCompact && available.y > 0f -> available.y
                                    else -> 0f
                                }
                                if (dy != 0f) {
                                    if ((scrollAccum < 0f && dy > 0f) || (scrollAccum > 0f && dy < 0f)) {
                                        scrollAccum = 0f
                                    }
                                    scrollAccum += dy
                                    if (scrollAccum < -24f && !isNavBarCompact) {
                                        isNavBarCompact = true
                                        scrollAccum = 0f
                                    } else if (scrollAccum > 24f && isNavBarCompact) {
                                        isNavBarCompact = false
                                        scrollAccum = 0f
                                    }
                                }
                            }
                            return Offset.Zero
                        }
                    }
                }

                AmbientLiquidGlassBackground {
                    Scaffold(
                        containerColor = Color.Transparent,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (showFloatingNavBar) {
                                FloatingGlassNavBar(
                                    currentRoute = currentRoute,
                                    tabLabels = tabLabels,
                                    storeLabel = strings.tabStoreSupport,
                                    unreadDeveloperCount = unreadDevCount,
                                    isStoreSelected = currentRoute == "store_support",
                                    isCompact = isNavBarCompact,
                                    backdropLayer = backdropLayer,
                                    backdropOriginInRoot = backdropOriginInRoot,
                                    hasRecordedBackdrop = hasRecordedBackdrop,
                                    backdropTickProvider = { backdropTick },
                                    onTabSelected = { tab ->
                                        if (currentRoute != tab.route) {
                                            navController.navigate(tab.route) {
                                                popUpTo(MainNavTab.HOME.route) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        } else if (isNavBarCompact) {
                                            isNavBarCompact = false
                                        }
                                    },
                                    onStoreClick = {
                                        if (currentRoute != "store_support") {
                                            navController.navigate("store_support") {
                                                popUpTo(MainNavTab.HOME.route) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        } else if (isNavBarCompact) {
                                            isNavBarCompact = false
                                        }
                                    }
                                )
                            }
                        }
                    ) { _ ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(navBarNestedScroll)
                                .onGloballyPositioned { backdropOriginInRoot = it.positionInRoot() }
                                .drawWithContent {
                                    backdropLayer.record {
                                        this@drawWithContent.drawContent()
                                    }
                                    if (!hasRecordedBackdrop) {
                                        hasRecordedBackdrop = true
                                    }
                                    drawLayer(backdropLayer)
                                }
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = MainNavTab.HOME.route,
                                enterTransition = {
                                    if (targetState.destination.route in topLevelRoutes &&
                                        initialState.destination.route in topLevelRoutes
                                    ) {
                                        fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                                            scaleIn(
                                                initialScale = 0.965f,
                                                animationSpec = tween(220, easing = FastOutSlowInEasing)
                                            ) +
                                            slideInVertically(
                                                animationSpec = tween(220, easing = FastOutSlowInEasing)
                                            ) { it / 28 }
                                    } else {
                                        fadeIn(tween(200)) +
                                            slideInHorizontally(
                                                animationSpec = tween(230, easing = FastOutSlowInEasing)
                                            ) {
                                                if (layoutDirection == LayoutDirection.Rtl) -it / 6 else it / 6
                                            }
                                    }
                                },
                                exitTransition = {
                                    if (targetState.destination.route in topLevelRoutes &&
                                        initialState.destination.route in topLevelRoutes
                                    ) {
                                        fadeOut(tween(140)) +
                                            scaleOut(
                                                targetScale = 0.975f,
                                                animationSpec = tween(160)
                                            )
                                    } else {
                                        fadeOut(tween(150)) +
                                            scaleOut(
                                                targetScale = 0.97f,
                                                animationSpec = tween(180)
                                            )
                                    }
                                },
                                popEnterTransition = {
                                    fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                                        scaleIn(
                                            initialScale = 0.97f,
                                            animationSpec = tween(200, easing = FastOutSlowInEasing)
                                        )
                                },
                                popExitTransition = {
                                    fadeOut(tween(150)) +
                                        slideOutHorizontally(
                                            animationSpec = tween(210, easing = FastOutSlowInEasing)
                                        ) {
                                            if (layoutDirection == LayoutDirection.Rtl) -it / 5 else it / 5
                                        }
                                },
                                modifier = Modifier.fillMaxSize()
                            ) {
                            composable(MainNavTab.HOME.route) {
                                HomeScreen(
                                    games = allGames,
                                    developerConfig = devConfig,
                                    isDeveloper = isDeveloper,
                                    isOnline = isOnline,
                                    isLoadingMoreOnlineGames = isDiscoveringOnlineGames,
                                    onLoadMoreOnlineGames = { viewModel.loadMoreOnlineGames() },
                                    onOpenSettings = { navController.navigate("settings") },
                                    onOpenGameDetail = { gameId ->
                                        navController.navigate("game_detail/$gameId")
                                    },
                                    onOpenAiSearch = { searchTerm ->
                                        if (searchTerm.isNotBlank()) {
                                            val specs = DeviceAnalyzer.inspectHardware(context)
                                            viewModel.launchAiDiscoveryFromSearch(searchTerm, specs)
                                        }
                                        navController.navigate(MainNavTab.AI_HUB.route) {
                                            popUpTo(MainNavTab.HOME.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onOpenStoreSupport = {
                                        navController.navigate("store_support") {
                                            popUpTo(MainNavTab.HOME.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }

                            composable(MainNavTab.COMMUNITY.route) {
                                SocialFeedScreen(
                                    postsState = communityPostsState,
                                    likesState = communityLikesState,
                                    commentsState = activePostCommentsState,
                                    sellerContactsByPostId = sellerContactsByPostId,
                                    catalogGames = allGames,
                                    currentUserId = uid,
                                    currentUserPhotoBase64 = userProfile?.photoBase64.orEmpty(),
                                    isDeveloper = isDeveloper,
                                    tradeBadgeCount = tradeBadgeCount,
                                    onOpenTradeChatsInbox = { navController.navigate("trade_chats") },
                                    onCreatePlayerPost = { gameId, gameTitle, title, topic, body, imagesB64, onResult ->
                                        viewModel.createPlayerPost(gameId, gameTitle, title, topic, body, imagesB64, onResult)
                                    },
                                    onCreateAdminPost = { gameId, gameTitle, title, topic, body, imagesB64, onResult ->
                                        viewModel.createAdminPost(gameId, gameTitle, title, topic, body, imagesB64, onResult)
                                    },
                                    onCreateAccountListing = { rawGame, price, details, imagesB64, wa, fb, other, onResult ->
                                        viewModel.createAccountListing(
                                            rawGameName = rawGame,
                                            priceText = price,
                                            details = details,
                                            imagesBase64 = imagesB64,
                                            whatsappNumber = wa,
                                            facebookUrl = fb,
                                            otherContact = other,
                                            onResult = onResult
                                        )
                                    },
                                    onQuickEditPost = { postId, title, body, topic, price, imagesB64, onResult ->
                                        viewModel.quickEditCommunityPost(
                                            postId = postId,
                                            title = title,
                                            body = body,
                                            topic = topic,
                                            priceText = price,
                                            imagesBase64 = imagesB64,
                                            onResult = onResult
                                        )
                                    },
                                    onOpenAuthorProfile = { authorUid, authorName, isDevAuthor, photoB64 ->
                                        if (authorUid.isNotBlank()) {
                                            viewedAuthorFallbackName = authorName
                                            viewedAuthorFallbackIsDev = isDevAuthor
                                            viewedAuthorFallbackPhoto = photoB64
                                            viewModel.loadPublicUserProfile(authorUid)
                                            navController.navigate("user_profile/$authorUid")
                                        }
                                    },
                                    onResolveGameIcon = { rawGameName, onResult ->
                                        viewModel.resolveGameIconForListing(rawGameName, onResult)
                                    },
                                    onLoadSellerContact = { postId ->
                                        viewModel.loadSellerContactForPost(postId)
                                    },
                                    onStartTradeChat = { listing ->
                                        viewModel.startOrOpenTradeChat(listing) { chatId ->
                                            navController.navigate("trade_chat/$chatId")
                                        }
                                    },
                                    onUpdateListingStatus = { postId, newStatus ->
                                        viewModel.updateListingStatus(postId, newStatus)
                                    },
                                    onToggleLike = { postId, liked ->
                                        viewModel.toggleCommunityLike(postId, liked)
                                    },
                                    onTogglePinPost = { postId, currentlyPinned ->
                                        viewModel.togglePinCommunityPost(postId, currentlyPinned)
                                    },
                                    onDeletePost = { postId ->
                                        viewModel.deleteCommunityPost(postId)
                                    },
                                    onSelectPostForComments = { postId ->
                                        viewModel.selectPostForComments(postId)
                                    },
                                    onAddComment = { postId, body, onDone ->
                                        viewModel.addCommunityComment(postId, body, onDone)
                                    },
                                    onOpenGameDetail = { gameId ->
                                        navController.navigate("game_detail/$gameId")
                                    }
                                )
                            }

                            composable(
                                route = "user_profile/{uid}",
                                arguments = listOf(navArgument("uid") { type = NavType.StringType })
                            ) { backStack ->
                                val targetUid = backStack.arguments?.getString("uid").orEmpty()
                                val isOwn = targetUid == uid
                                LaunchedEffect(targetUid) {
                                    if (!isOwn && targetUid.isNotBlank()) {
                                        viewModel.loadPublicUserProfile(targetUid)
                                    }
                                }
                                val targetProfile = if (isOwn) {
                                    userProfile
                                } else {
                                    (viewedAuthorProfileState as? DataState.Success)?.data
                                }
                                val isLoadingTarget = !isOwn && viewedAuthorProfileState is DataState.Loading
                                val targetIsDev = if (isOwn) {
                                    isDeveloper
                                } else {
                                    viewedAuthorFallbackIsDev ||
                                        devConfig?.developerUid == targetUid ||
                                        devConfig?.originalDeveloperUid == targetUid ||
                                        (devConfig?.authorizedUids?.contains(targetUid) == true)
                                }
                                val targetRegion = if (isOwn) {
                                    creatorRegion
                                } else {
                                    when (targetProfile?.creatorRegion?.uppercase()) {
                                        "ARAB" -> CreatorRegion.ARAB
                                        "GLOBAL" -> CreatorRegion.GLOBAL
                                        else -> CreatorRegion.BOTH
                                    }
                                }
                                com.example.ui.screens.MyProfileShowcasePage(
                                    displayName = if (isOwn) resolvedPlayerName else targetProfile?.displayName.orEmpty(),
                                    email = if (isOwn) resolvedEmail.ifBlank { email } else "",
                                    isDeveloper = targetIsDev,
                                    creatorRegion = targetRegion,
                                    userProfile = targetProfile,
                                    allGames = allGames,
                                    savedGameIds = if (isOwn) savedIds else emptySet(),
                                    isOwnProfile = isOwn,
                                    isLoadingProfile = isLoadingTarget,
                                    fallbackDisplayName = viewedAuthorFallbackName,
                                    fallbackPhotoBase64 = viewedAuthorFallbackPhoto,
                                    onOpenEditAccount = {
                                        if (isOwn) {
                                            navController.navigate("settings?page=edit_account")
                                        }
                                    },
                                    onOpenGameDetail = { gameId ->
                                        navController.navigate("game_detail/$gameId")
                                    },
                                    onRefreshDeveloperAccess = {
                                        if (isOwn) viewModel.refreshDeveloperAccess()
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("trade_chats") {
                                TradeChatsInboxScreen(
                                    chatsState = tradeChatsState,
                                    isDeveloper = isDeveloper,
                                    currentUserId = uid,
                                    onOpenTradeChat = { chatId ->
                                        viewModel.selectTradeChat(chatId)
                                        navController.navigate("trade_chat/$chatId")
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = "trade_chat/{chatId}",
                                arguments = listOf(navArgument("chatId") { type = NavType.StringType })
                            ) { backStack ->
                                val chatId = backStack.arguments?.getString("chatId").orEmpty()
                                LaunchedEffect(chatId) { viewModel.selectTradeChat(chatId) }
                                val chat = (tradeChatsState as? DataState.Success)?.data
                                    ?.firstOrNull { it.id == chatId }
                                TradeChatRoomScreen(
                                    chat = chat,
                                    messagesState = activeTradeChatMessagesState,
                                    heldPiiByMessageId = activeHeldPiiState,
                                    currentUserId = uid,
                                    isDeveloper = isDeveloper,
                                    onRequestMediator = { target -> viewModel.requestMediatorForChat(target) },
                                    onJoinAsMediator = { target -> viewModel.joinTradeAsMediator(target) },
                                    onApproveHeldPii = { cId, mId, raw -> viewModel.approveHeldPii(cId, mId, raw) },
                                    onCloseMediation = { target, sold -> viewModel.closeMediation(target, sold) },
                                    onSendMessage = { target, body, onSent ->
                                        viewModel.sendTradeChatMessage(target, body, onSent)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(MainNavTab.AI_HUB.route) {
                                AiDiscoveryScreen(
                                    messages = aiChatMessages,
                                    isReplying = isAiChatReplying,
                                    buildingCardMessageId = buildingCardMessageId,
                                    userName = resolvedPlayerName,
                                    resolveKnownGame = { title -> viewModel.findCatalogGameByTitle(title) },
                                    onSendMessage = { text -> viewModel.sendAiChatMessage(text) },
                                    onRetryMessage = { msgId, prompt ->
                                        viewModel.sendAiChatMessage(prompt, replacingErrorId = msgId)
                                    },
                                    onBuildInlineDossier = { msgId, gameTitle ->
                                        val specs = DeviceAnalyzer.inspectHardware(context)
                                        val known = viewModel.findCatalogGameByTitle(gameTitle)
                                        val installed = known != null &&
                                            DeviceAnalyzer.isPackageInstalled(context, known.androidPackage)
                                        viewModel.buildInlineGameDossierInChat(
                                            messageId = msgId,
                                            gameTitle = gameTitle,
                                            specs = specs,
                                            isInstalled = installed
                                        )
                                    },
                                    onOpenGameDetail = { gameId ->
                                        navController.navigate("game_detail/$gameId")
                                    }
                                )
                            }

                            composable(MainNavTab.FAVORITES.route) {
                                FavoritesScreen(
                                    savedGamesState = savedGamesState,
                                    catalogGames = allGames,
                                    onOpenGameDetail = { gameId ->
                                        navController.navigate("game_detail/$gameId")
                                    },
                                    onRemoveFavorite = { gameId ->
                                        viewModel.removeGameFromLibrary(gameId)
                                    }
                                )
                            }

                            composable("store_support") {
                                StoreAndSupportScreen(
                                    developerConfig = devConfig,
                                    storeItemsState = storeItemsState,
                                    allGames = allGames,
                                    isDeveloper = isDeveloper,
                                    unreadInboxCount = unreadDevCount,
                                    onSaveStoreItem = { itemId, title, gameTitle, gameIconUrl, category, priceText, description, accountProvider, inStock, done ->
                                        viewModel.saveStoreItem(
                                            itemId = itemId,
                                            title = title,
                                            gameTitle = gameTitle,
                                            gameIconUrl = gameIconUrl,
                                            category = category,
                                            priceText = priceText,
                                            description = description,
                                            accountProvider = accountProvider,
                                            inStock = inStock,
                                            onDone = done
                                        )
                                    },
                                    onSaveStoreCategories = { categories, done ->
                                        viewModel.saveDeveloperStoreCategories(categories, done)
                                    },
                                    onToggleStoreItemStock = { item ->
                                        viewModel.toggleStoreItemInStock(item)
                                    },
                                    onDeleteStoreItem = { itemId -> viewModel.deleteStoreItem(itemId) },
                                    onPlaceOrder = { item, note ->
                                        viewModel.placeStoreOrder(item, note) { threadId ->
                                            navController.navigate("support_chat/$threadId")
                                        }
                                    },
                                    onPlaceGuidedOrder = { items, mode, target, payment, note ->
                                        viewModel.placeGuidedStoreOrder(
                                            items = items,
                                            rechargeMode = mode,
                                            targetValue = target,
                                            paymentMethod = payment,
                                            extraNote = note
                                        ) { threadId ->
                                            navController.navigate("support_chat/$threadId")
                                        }
                                    },
                                    onGetSavedRechargeData = { gameTitle ->
                                        viewModel.getSavedRechargeData(gameTitle)
                                    },
                                    onResolveGameIcon = { rawGameName, onResult ->
                                        viewModel.resolveGameIconForListing(rawGameName, onResult)
                                    },
                                    onOpenAddDeveloperGame = {
                                        viewModel.resetDevGameDraft()
                                        showDevAddGameSheet = true
                                    },
                                    onOpenMySupportChats = { navController.navigate("support_tickets") },
                                    onOpenNewTicket = { navController.navigate("new_ticket") },
                                    onOpenDeveloperInbox = { navController.navigate("developer_inbox") },
                                    onOpenDeveloperSettings = { navController.navigate("store_control_settings") }
                                )
                            }

                            composable(
                                route = "game_detail/{gameId}",
                                arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                            ) { backStack ->
                                val gameId = backStack.arguments?.getString("gameId").orEmpty()
                                val game = viewModel.findGameById(gameId)
                                if (game != null) {
                                    val isSaved = game.id in savedIds
                                    GameDetailScreen(
                                        game = game,
                                        isSaved = isSaved,
                                        creatorRegion = creatorRegion,
                                        onRegionChange = { viewModel.setCreatorRegion(it) },
                                        onSaveGame = {
                                            if (isSaved) {
                                                viewModel.removeGameFromLibrary(game.id)
                                            } else {
                                                viewModel.saveGameToLibrary(game)
                                            }
                                        },
                                        onOpenJourney = { navController.navigate("game_journey/${game.id}") },
                                        onOpenDeviceCheck = {
                                            viewModel.resetAiCompatState()
                                            navController.navigate("device_check/${game.id}")
                                        },
                                        onOpenInstallHub = { navController.navigate("install_hub/${game.id}") },
                                        onBack = { navController.popBackStack() }
                                    )
                                } else {
                                    MissingGameFallback(
                                        isLoading = savedGamesState is DataState.Loading,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }

                            composable(
                                route = "game_journey/{gameId}",
                                arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                            ) { backStack ->
                                val gameId = backStack.arguments?.getString("gameId").orEmpty()
                                val game = viewModel.findGameById(gameId)
                                if (game != null) {
                                    GameJourneyScreen(
                                        game = game,
                                        onBack = { navController.popBackStack() }
                                    )
                                } else {
                                    MissingGameFallback(
                                        isLoading = savedGamesState is DataState.Loading,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }

                            composable(
                                route = "device_check/{gameId}",
                                arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                            ) { backStack ->
                                val gameId = backStack.arguments?.getString("gameId").orEmpty()
                                val game = viewModel.findGameById(gameId)
                                if (game != null) {
                                    DeviceCompatibilityScreen(
                                        game = game,
                                        aiCompatState = aiCompatState,
                                        onRunAiCheck = { specs ->
                                            viewModel.runAiCompatibilityAnalysis(game, specs)
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                } else {
                                    MissingGameFallback(
                                        isLoading = savedGamesState is DataState.Loading,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }

                            composable(
                                route = "install_hub/{gameId}",
                                arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                            ) { backStack ->
                                val gameId = backStack.arguments?.getString("gameId").orEmpty()
                                val game = viewModel.findGameById(gameId)
                                if (game != null) {
                                    OfficialInstallScreen(
                                        game = game,
                                        onBack = { navController.popBackStack() }
                                    )
                                } else {
                                    MissingGameFallback(
                                        isLoading = savedGamesState is DataState.Loading,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }

                            composable("support_tickets") {
                                SupportTicketsScreen(
                                    threadsState = userThreadsState,
                                    isDeveloperInbox = false,
                                    onOpenThread = { threadId ->
                                        viewModel.selectThread(threadId)
                                        navController.navigate("support_chat/$threadId")
                                    },
                                    onOpenNewTicket = { navController.navigate("new_ticket") },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("developer_inbox") {
                                SupportTicketsScreen(
                                    threadsState = developerInboxState,
                                    isDeveloperInbox = true,
                                    onOpenThread = { threadId ->
                                        viewModel.selectThread(threadId)
                                        navController.navigate("support_chat/$threadId")
                                    },
                                    onOpenNewTicket = null,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("new_ticket") {
                                NewSupportTicketScreen(
                                    whatsappNumber = devConfig?.whatsappNumber.orEmpty(),
                                    onCreateTicket = { cat, subject, gameTitle, msg ->
                                        viewModel.createSupportThread(cat, subject, gameTitle, msg) { newId ->
                                            navController.navigate("support_chat/$newId") {
                                                popUpTo("new_ticket") { inclusive = true }
                                            }
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = "support_chat/{threadId}",
                                arguments = listOf(navArgument("threadId") { type = NavType.StringType })
                            ) { backStack ->
                                val threadId = backStack.arguments?.getString("threadId").orEmpty()
                                LaunchedEffect(threadId) { viewModel.selectThread(threadId) }
                                val allThreads = ((developerInboxState as? DataState.Success)?.data.orEmpty() +
                                    (userThreadsState as? DataState.Success)?.data.orEmpty())
                                val thread = allThreads.firstOrNull { it.id == threadId }
                                SupportThreadChatScreen(
                                    thread = thread,
                                    messagesState = activeMessagesState,
                                    allGames = allGames,
                                    isDeveloper = isDeveloper,
                                    onSendText = { t, body, done ->
                                        viewModel.sendRichReply(
                                            thread = t,
                                            body = body,
                                            messageType = "TEXT",
                                            onSent = done
                                        )
                                    },
                                    onSendImage = { t, caption, imageB64, done ->
                                        viewModel.sendRichReply(
                                            thread = t,
                                            body = caption,
                                            messageType = "IMAGE",
                                            imageBase64 = imageB64,
                                            onSent = done
                                        )
                                    },
                                    onSendAppShare = { t, appName, appPkg, appUrl, done ->
                                        viewModel.sendRichReply(
                                            thread = t,
                                            body = appName,
                                            messageType = "APP_SHARE",
                                            sharedAppName = appName,
                                            sharedAppPackage = appPkg,
                                            sharedAppUrl = appUrl,
                                            onSent = done
                                        )
                                    },
                                    onSendAccountVault = { t, provider, cipher, salt, iv, hint, done ->
                                        viewModel.sendRichReply(
                                            thread = t,
                                            body = "$provider Account Packet",
                                            messageType = "ACCOUNT_VAULT",
                                            vaultProvider = provider,
                                            vaultCiphertext = cipher,
                                            vaultSalt = salt,
                                            vaultIv = iv,
                                            vaultHint = hint,
                                            onSent = done
                                        )
                                    },
                                    onOpenGameDetail = { gid ->
                                        navController.navigate("game_detail/$gid")
                                    },
                                    onToggleStatus = { t -> viewModel.toggleThreadStatus(t) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("store_control_settings") {
                                StoreControlSettingsScreen(
                                    developerConfig = devConfig,
                                    storeItemsState = storeItemsState,
                                    allGames = allGames,
                                    isSaving = isSavingDevConfig,
                                    onSaveStoreIdentity = { title, sub, url, done ->
                                        viewModel.saveStoreSettingsOnly(
                                            storeTitle = title,
                                            storeSubtitle = sub,
                                            storeUrl = url,
                                            onDone = done
                                        )
                                    },
                                    onSaveStoreDisplaySettings = { bannerB64, visible, scaleMode, cols, badges, done ->
                                        viewModel.saveStoreDisplaySettings(
                                            storeBannerBase64 = bannerB64,
                                            storeBannerVisible = visible,
                                            storeBannerScaleMode = scaleMode,
                                            storeGridColumns = cols,
                                            storeShowPackageBadges = badges,
                                            onDone = done
                                        )
                                    },
                                    onSaveStoreGamesSettings = { hidden, featured, custom, done ->
                                        viewModel.saveStoreGamesSettings(
                                            hiddenGames = hidden,
                                            featuredGames = featured,
                                            customGames = custom,
                                            onDone = done
                                        )
                                    },
                                    onSaveStoreCategories = { categories, done ->
                                        viewModel.saveDeveloperStoreCategories(categories, done)
                                    },
                                    onSaveStoreItem = { itemId, title, gameTitle, gameIconUrl, category, priceText, description, accountProvider, inStock, done ->
                                        viewModel.saveStoreItem(
                                            itemId = itemId,
                                            title = title,
                                            gameTitle = gameTitle,
                                            gameIconUrl = gameIconUrl,
                                            category = category,
                                            priceText = priceText,
                                            description = description,
                                            accountProvider = accountProvider,
                                            inStock = inStock,
                                            onDone = done
                                        )
                                    },
                                    onToggleStoreItemStock = { item ->
                                        viewModel.toggleStoreItemInStock(item)
                                    },
                                    onDuplicateStoreItem = { item ->
                                        viewModel.duplicateStoreItem(item)
                                    },
                                    onSetStoreItemsStockBulk = { items, inStock ->
                                        viewModel.setStoreItemsStockBulk(items, inStock)
                                    },
                                    onDeleteStoreItem = { itemId ->
                                        viewModel.deleteStoreItem(itemId)
                                    },
                                    onResolveGameIcon = { rawGameName, onResult ->
                                        viewModel.resolveGameIconForListing(rawGameName, onResult)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("developer_settings") {
                                DeveloperStoreSettingsScreen(
                                    developerConfig = devConfig,
                                    isSaving = isSavingDevConfig,
                                    onSaveDeveloperOnly = { name, wa, fb, ig, tiktok, twitter, instapay ->
                                        viewModel.saveDeveloperProfileOnly(
                                            devName = name,
                                            whatsappNumber = wa,
                                            facebookUrl = fb,
                                            instagramUrl = ig,
                                            tiktokUrl = tiktok,
                                            twitterUrl = twitter,
                                            instapayUrl = instapay
                                        ) {
                                            navController.popBackStack()
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = "settings?page={page}",
                                arguments = listOf(
                                    navArgument("page") {
                                        type = NavType.StringType
                                        defaultValue = "hub"
                                    }
                                )
                            ) { backStack ->
                                val initialSettingsPage = backStack.arguments?.getString("page") ?: "hub"
                                SettingsScreen(
                                    initialPage = initialSettingsPage,
                                    displayName = userProfile?.displayName ?: displayName,
                                    email = resolvedEmail.ifBlank { email },
                                    isDeveloper = isDeveloper,
                                    developerConfig = devConfig,
                                    creatorRegion = creatorRegion,
                                    userProfile = userProfile,
                                    allGames = allGames,
                                    savedGameIds = savedIds,
                                    isDarkTheme = isDarkTheme,
                                    onThemeChange = onThemeChange,
                                    onLanguageChange = { lang ->
                                        viewModel.setLanguage(lang)
                                        scope.launch {
                                            ThemePreferences.setAppLanguage(context, lang.code)
                                        }
                                    },
                                    onRegionChange = { viewModel.setCreatorRegion(it) },
                                    onUpdateAccount = { newName, newRegion, platforms, genres, bio, photoB64, bannerB64, playingIds, done ->
                                        viewModel.updateUserAccountDetails(
                                            displayName = newName,
                                            creatorRegion = newRegion,
                                            favoritePlatforms = platforms,
                                            favoriteGenres = genres,
                                            bio = bio,
                                            photoBase64 = photoB64,
                                            profileBannerBase64 = bannerB64,
                                            currentlyPlayingGameIds = playingIds,
                                            onDone = done
                                        )
                                    },
                                    onOpenGameDetail = { gameId ->
                                        navController.navigate("game_detail/$gameId")
                                    },
                                    onOpenDeveloperInbox = { navController.navigate("developer_inbox") },
                                    onSignOut = {
                                        signOutUser(credentialManager, scope)
                                    },
                                    onBack = { navController.popBackStack() },
                                    unreadInboxCount = unreadDevCount,
                                    onOpenDeveloperSettings = { navController.navigate("developer_settings") },
                                    onOpenAddDeveloperGame = {
                                        viewModel.resetDevGameDraft()
                                        showDevAddGameSheet = true
                                    },
                                    onOpenSupportChats = { navController.navigate("support_tickets") },
                                    onOpenNewDeveloperMessage = { navController.navigate("new_ticket") },
                                    onRefreshDeveloperAccess = { viewModel.refreshDeveloperAccess() }
                                )
                            }
                        }
                        }
                    }

                    if (hasCodeError) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding()
                                .padding(bottom = if (showFloatingNavBar) 92.dp else 18.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            MinimalBottomStatusIcon(
                                isOffline = false,
                                hasCodeError = true,
                                onClick = { viewModel.retryFailedStreams() }
                            )
                        }
                    }

                    if (showDevAddGameSheet && isDeveloper) {
                        DeveloperGameEditorSheet(
                            draftState = devGameDraftState,
                            onResolveGameIcon = { rawName, onRes ->
                                viewModel.resolveGameIconForListing(rawName, onRes)
                            },
                            onGenerateWithAi = { rawName ->
                                viewModel.generateNewGameDraftWithAi(rawName)
                            },
                            onRegenerateArtwork = { title, genre ->
                                viewModel.regenerateDraftArtwork(title, genre)
                            },
                            onSaveGame = { dossier, onDone ->
                                viewModel.saveDeveloperCatalogGame(dossier, onDone)
                            },
                            onDismiss = {
                                showDevAddGameSheet = false
                                viewModel.resetDevGameDraft()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MissingGameFallback(
    isLoading: Boolean,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = ElectricCyan)
        } else {
            androidx.compose.material3.Button(onClick = onBack) {
                androidx.compose.material3.Text(strings.backLabel)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun GamePulseRootAppPreview() {
    GamePulseRootApp()
}
