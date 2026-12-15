package com.example

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.GlobalGamesCatalog
import com.example.data.model.CommunityPost
import com.example.i18n.AppLanguage
import com.example.i18n.CreatorRegion
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.MainNavTab
import com.example.ui.screens.AiDiscoveryScreen
import com.example.ui.screens.AuthOnboardingScreen
import com.example.ui.screens.DeveloperWelcomeScreen
import com.example.ui.screens.GameDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NewUserWelcomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialFeedScreen
import com.example.ui.screens.StoreAndSupportScreen
import com.example.ui.theme.GamePulseTheme
import com.example.ui.viewmodel.DataState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxxhdpi")
class PreviewAndUiSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun nodpiDrawables_doNotUpscaleOnXxxhdpi() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val heroBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.img_welcome_hero_bg)
        assertTrue(heroBitmap != null)
        assertEquals(852, heroBitmap.width)
        assertEquals(1846, heroBitmap.height)
    }

    @Test
    fun mainActivity_launchesWithoutCrashing_onXxxhdpi() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        assert(activity != null)
        controller.pause().stop().destroy()
    }

    @Test
    fun gamePulseRootApp_inspectionPreviewMode_rendersCleanly() {
        composeRule.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                GamePulseRootApp()
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("raw_welcome_get_started").assertExists()
    }

    @Test
    fun authOnboarding_steps_renderCleanly_onCompactAndStandardHeights() {
        composeRule.setContent {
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
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("raw_welcome_get_started").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("google_sign_in_button").assertExists()
    }

    @Test
    fun allCoreScreens_renderCleanly() {
        val sampleGames = GlobalGamesCatalog.games.take(6)
        val samplePosts = listOf(
            CommunityPost(
                id = "post_1",
                postSection = "ADMIN_POST",
                authorRole = "DEVELOPER",
                authorName = "ZAVIO",
                gameId = sampleGames.first().id,
                gameTitle = sampleGames.first().title,
                title = "New Tournament",
                body = "Welcome to season 1",
                topic = "News"
            ),
            CommunityPost(
                id = "post_2",
                postSection = "ACCOUNT_LISTING",
                authorRole = "PLAYER",
                authorName = "ProPlayer",
                gameId = sampleGames.first().id,
                gameTitle = sampleGames.first().title,
                priceText = "500 EGP",
                body = "Max level account",
                listingStatus = "AVAILABLE"
            )
        )

        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = true) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    HomeScreen(
                        games = sampleGames,
                        developerConfig = null,
                        isDeveloper = false,
                        onOpenSettings = {},
                        onOpenGameDetail = {},
                        onOpenAiSearch = {},
                        onOpenStoreSupport = {}
                    )
                    SocialFeedScreen(
                        postsState = DataState.Success(samplePosts),
                        likesState = DataState.Success(emptyList()),
                        commentsState = DataState.Success(emptyList()),
                        sellerContactsByPostId = emptyMap(),
                        catalogGames = sampleGames,
                        currentUserId = "u1",
                        isDeveloper = false,
                        tradeBadgeCount = 0,
                        onOpenTradeChatsInbox = {},
                        onCreatePlayerPost = { _, _, _, _, _, _, done -> done(true) },
                        onCreateAdminPost = { _, _, _, _, _, _, done -> done(true) },
                        onCreateAccountListing = { _, _, _, _, _, _, _, done -> done(true) },
                        onResolveGameIcon = { _, _ -> },
                        onLoadSellerContact = {},
                        onStartTradeChat = {},
                        onUpdateListingStatus = { _, _ -> },
                        onToggleLike = { _, _ -> },
                        onTogglePinPost = { _, _ -> },
                        onDeletePost = {},
                        onSelectPostForComments = {},
                        onAddComment = { _, _, done -> done() },
                        onOpenGameDetail = {}
                    )
                    AiDiscoveryScreen(
                        messages = emptyList(),
                        isReplying = false,
                        buildingCardMessageId = null,
                        userName = "لاعب",
                        onSendMessage = {},
                        onBuildInlineDossier = { _, _ -> },
                        onOpenGameDetail = {}
                    )
                    StoreAndSupportScreen(
                        developerConfig = null,
                        storeItemsState = DataState.Success(emptyList()),
                        allGames = sampleGames,
                        isDeveloper = true,
                        unreadInboxCount = 0,
                        onSaveStoreItem = { _, _, _, _, _, _, _, _, _, done -> done() },
                        onDeleteStoreItem = {},
                        onPlaceOrder = { _, _ -> },
                        onOpenMySupportChats = {},
                        onOpenNewTicket = {},
                        onOpenDeveloperInbox = {},
                        onOpenDeveloperSettings = {}
                    )
                    GameDetailScreen(
                        game = sampleGames.first(),
                        isSaved = false,
                        creatorRegion = CreatorRegion.BOTH,
                        onRegionChange = {},
                        onSaveGame = {},
                        onOpenJourney = {},
                        onOpenDeviceCheck = {},
                        onOpenInstallHub = {},
                        onBack = {}
                    )
                    SettingsScreen(
                        displayName = "Dev",
                        email = "dev@zavio.app",
                        isDeveloper = true,
                        developerConfig = null,
                        creatorRegion = CreatorRegion.BOTH,
                        onLanguageChange = {},
                        onRegionChange = {},
                        onOpenDeveloperInbox = {},
                        onSignOut = {},
                        onBack = {}
                    )
                    NewUserWelcomeScreen(
                        userName = "Player",
                        developerConfig = null,
                        onContinue = {}
                    )
                    DeveloperWelcomeScreen(
                        developerConfig = null,
                        onSaveAndEnter = { _, _, _, _, _, _, _, _ -> }
                    )
                    FloatingGlassNavBar(
                        currentRoute = MainNavTab.HOME.route,
                        tabLabels = mapOf(
                            MainNavTab.HOME to "Home",
                            MainNavTab.COMMUNITY to "Community",
                            MainNavTab.AI_HUB to "AI",
                            MainNavTab.FAVORITES to "Fav"
                        ),
                        storeLabel = "Store",
                        onTabSelected = {},
                        onStoreClick = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }
}
