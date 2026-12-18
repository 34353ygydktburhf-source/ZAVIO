package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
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
import com.example.ui.components.ZavioReturningLaunchSplash
import com.example.ui.components.ZavioSkeletonLedgerScreen
import com.example.ui.screens.AiDiscoveryScreen
import com.example.ui.screens.AuthOnboardingScreen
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
import com.example.ui.screens.SupportThreadChatScreen
import com.example.ui.screens.SupportTicketsScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GamePulseTheme
import com.example.ui.viewmodel.DataState
import com.example.ui.viewmodel.GamePulseViewModel
import com.example.util.NetworkObserver
import com.example.util.ThemePreferences
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch Intent before UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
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
            AuthOnboardingScreen(
                selectedLanguage = AppLanguage.ARABIC,
                selectedRegion = CreatorRegion.BOTH,
                onLanguageChange = {},
                onRegionChange = {},
                onPlatformsGenresConfirmed = { _, _ -> },
                onAuthSuccess = {},
                initialWelcomePhase = 2
            )
        }
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDarkTheme by ThemePreferences.observeIsDarkMode(context)
        .collectAsStateWithLifecycle(initialValue = true)

    var pendingLanguage by remember { mutableStateOf(AppLanguage.ARABIC) }
    var pendingRegion by remember { mutableStateOf(CreatorRegion.BOTH) }
    var pendingPlatforms by remember { mutableStateOf(listOf("ANDROID", "PC")) }
    var pendingGenres by remember { mutableStateOf(listOf("Strategy", "Action RPG")) }

    val auth = remember { Firebase.auth }
    val startedSignedIn = remember { auth.currentUser != null }
    var returningSplashDone by rememberSaveable { mutableStateOf(false) }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    GamePulseTheme(
        isArabic = pendingLanguage == AppLanguage.ARABIC,
        isDarkTheme = isDarkTheme
    ) {
        val user = currentUser
        if (user == null) {
            AuthOnboardingScreen(
                selectedLanguage = pendingLanguage,
                selectedRegion = pendingRegion,
                onLanguageChange = { pendingLanguage = it },
                onRegionChange = { pendingRegion = it },
                onPlatformsGenresConfirmed = { platforms, genres ->
                    pendingPlatforms = platforms
                    pendingGenres = genres
                },
                onAuthSuccess = {}
            )
        } else {
            val uid = user.uid
            Box(modifier = Modifier.fillMaxSize()) {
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

                // Every cold launch by an already signed-in user plays fullscreen ZAVIO character -> shrink into Home
                if (startedSignedIn && !returningSplashDone) {
                    ZavioReturningLaunchSplash(
                        onFinished = { returningSplashDone = true }
                    )
                }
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
    val email = currentUser.email.orEmpty()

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
                    currentUserId = uid,
                    currentUserDisplayName = displayName,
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
    val isBootstrapping by viewModel.isBootstrapping.collectAsStateWithLifecycle()
    val welcomeDismissed by viewModel.welcomeDismissed.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val strings = stringsFor(language)
    val layoutDirection = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val isOnline by NetworkObserver.observeIsOnline(context)
        .collectAsStateWithLifecycle(initialValue = NetworkObserver.isCurrentlyOnline(context))
    var skeletonRetryTick by remember { mutableIntStateOf(0) }
    var allowOfflineCacheView by remember { mutableStateOf(false) }

    LaunchedEffect(isOnline) {
        if (isOnline) {
            allowOfflineCacheView = false
        }
    }

    val devConfig = (devConfigState as? DataState.Success)?.data
    val userProfile = (userProfileState as? DataState.Success)?.data
    val resolvedPlayerName = userProfile?.displayName?.trim()?.ifBlank { displayName } ?: displayName
    val isDeveloper = devConfig?.developerUid == uid

    val unreadDevCount = remember(developerInboxState, isDeveloper) {
        if (!isDeveloper) 0
        else (developerInboxState as? DataState.Success)?.data?.count { it.unreadByDeveloper } ?: 0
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
        delay(4_500L)
        bootstrapTimedOut = true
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

            if (isStillBootstrapping && !welcomeDismissed) {
                AmbientLiquidGlassBackground {
                    ZavioSkeletonLedgerScreen(
                        isOffline = !isOnline,
                        retryTick = skeletonRetryTick,
                        onRetry = { skeletonRetryTick += 1 }
                    )
                }
            } else if (!welcomeDismissed && userProfile?.onboardingCompleted != true) {
                if (isDeveloper) {
                    DeveloperWelcomeScreen(
                        developerConfig = devConfig,
                        onSaveAndEnter = { devName, storeTitle, storeSubtitle, storeUrl, whatsapp, fb, ig, instapay ->
                            viewModel.saveDeveloperWelcomeConfig(
                                devName = devName,
                                storeTitle = storeTitle,
                                storeSubtitle = storeSubtitle,
                                storeUrl = storeUrl,
                                whatsappNumber = whatsapp,
                                facebookUrl = fb,
                                instagramUrl = ig,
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
                                    onTabSelected = { tab ->
                                        if (currentRoute != tab.route) {
                                            navController.navigate(tab.route) {
                                                popUpTo(MainNavTab.HOME.route) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    onStoreClick = {
                                        if (currentRoute != "store_support") {
                                            navController.navigate("store_support") {
                                                popUpTo(MainNavTab.HOME.route) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    ) { _ ->
                        NavHost(
                            navController = navController,
                            startDestination = MainNavTab.HOME.route,
                            enterTransition = { fadeIn() },
                            exitTransition = { fadeOut() },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(MainNavTab.HOME.route) {
                                if (!isOnline && !allowOfflineCacheView) {
                                    ZavioSkeletonLedgerScreen(
                                        isOffline = true,
                                        retryTick = skeletonRetryTick,
                                        onRetry = { skeletonRetryTick += 1 },
                                        onViewOfflineCache = { allowOfflineCacheView = true }
                                    )
                                } else {
                                    HomeScreen(
                                        games = allGames,
                                        developerConfig = devConfig,
                                        isDeveloper = isDeveloper,
                                        onOpenSettings = { navController.navigate("settings") },
                                        onOpenGameDetail = { gameId ->
                                            navController.navigate("game_detail/$gameId")
                                        },
                                        onOpenAiSearch = {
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
                            }

                            composable(MainNavTab.COMMUNITY.route) {
                                SocialFeedScreen(
                                    postsState = communityPostsState,
                                    likesState = communityLikesState,
                                    commentsState = activePostCommentsState,
                                    catalogGames = allGames,
                                    currentUserId = uid,
                                    isDeveloper = isDeveloper,
                                    onCreatePost = { gameId, gameTitle, topic, body, onDone ->
                                        viewModel.createCommunityPost(gameId, gameTitle, topic, body, onDone)
                                    },
                                    onToggleLike = { postId, liked ->
                                        viewModel.toggleCommunityLike(postId, liked)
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

                            composable(MainNavTab.AI_HUB.route) {
                                AiDiscoveryScreen(
                                    messages = aiChatMessages,
                                    isReplying = isAiChatReplying,
                                    buildingCardMessageId = buildingCardMessageId,
                                    userName = resolvedPlayerName,
                                    onSendMessage = { text -> viewModel.sendAiChatMessage(text) },
                                    onRetryMessage = { msgId, prompt ->
                                        viewModel.sendAiChatMessage(prompt, replacingErrorId = msgId)
                                    },
                                    onBuildInlineDossier = { msgId, gameTitle ->
                                        viewModel.buildInlineGameDossierInChat(msgId, gameTitle)
                                    },
                                    onOpenGameDetail = { gameId ->
                                        navController.navigate("game_detail/$gameId")
                                    }
                                )
                            }

                            composable(MainNavTab.FAVORITES.route) {
                                FavoritesScreen(
                                    savedGamesState = savedGamesState,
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
                                    onSaveStoreItem = { itemId, title, gameTitle, category, priceText, description, accountProvider, inStock, done ->
                                        viewModel.saveStoreItem(
                                            itemId = itemId,
                                            title = title,
                                            gameTitle = gameTitle,
                                            category = category,
                                            priceText = priceText,
                                            description = description,
                                            accountProvider = accountProvider,
                                            inStock = inStock,
                                            onDone = done
                                        )
                                    },
                                    onDeleteStoreItem = { itemId -> viewModel.deleteStoreItem(itemId) },
                                    onPlaceOrder = { item, note ->
                                        viewModel.placeStoreOrder(item, note) { threadId ->
                                            navController.navigate("support_chat/$threadId")
                                        }
                                    },
                                    onOpenMySupportChats = { navController.navigate("support_tickets") },
                                    onOpenNewTicket = { navController.navigate("new_ticket") },
                                    onOpenDeveloperInbox = { navController.navigate("developer_inbox") },
                                    onOpenDeveloperSettings = { navController.navigate("developer_settings") }
                                )
                            }

                            composable(
                                route = "game_detail/{gameId}",
                                arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                            ) { backStack ->
                                val gameId = backStack.arguments?.getString("gameId").orEmpty()
                                val game = viewModel.findGameById(gameId)
                                val savedIds = (savedGamesState as? DataState.Success)?.data
                                    ?.map { it.id }?.toSet().orEmpty()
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

                            composable("developer_settings") {
                                DeveloperStoreSettingsScreen(
                                    developerConfig = devConfig,
                                    onSave = { name, title, sub, url, wa, fb, ig, instapay ->
                                        viewModel.saveDeveloperWelcomeConfig(
                                            devName = name,
                                            storeTitle = title,
                                            storeSubtitle = sub,
                                            storeUrl = url,
                                            whatsappNumber = wa,
                                            facebookUrl = fb,
                                            instagramUrl = ig,
                                            instapayUrl = instapay
                                        ) {
                                            navController.popBackStack()
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("settings") {
                                SettingsScreen(
                                    displayName = userProfile?.displayName ?: displayName,
                                    email = email,
                                    isDeveloper = isDeveloper,
                                    developerConfig = devConfig,
                                    creatorRegion = creatorRegion,
                                    userProfile = userProfile,
                                    isDarkTheme = isDarkTheme,
                                    onThemeChange = onThemeChange,
                                    onLanguageChange = { viewModel.setLanguage(it) },
                                    onRegionChange = { viewModel.setCreatorRegion(it) },
                                    onUpdateAccount = { newName, newRegion, platforms, genres, done ->
                                        viewModel.updateUserAccountDetails(
                                            displayName = newName,
                                            creatorRegion = newRegion,
                                            favoritePlatforms = platforms,
                                            favoriteGenres = genres,
                                            onDone = done
                                        )
                                    },
                                    onOpenDeveloperInbox = { navController.navigate("developer_inbox") },
                                    onSignOut = {
                                        signOutUser(credentialManager, scope)
                                    },
                                    onBack = { navController.popBackStack() },
                                    unreadInboxCount = unreadDevCount,
                                    onOpenDeveloperSettings = { navController.navigate("developer_settings") },
                                    onOpenSupportChats = { navController.navigate("support_tickets") }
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
