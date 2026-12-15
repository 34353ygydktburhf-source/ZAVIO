package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToString
import com.example.data.catalog.GlobalGamesCatalog
import com.example.data.model.CommunityPost
import com.example.data.model.UserProfile
import com.example.i18n.AppLanguage
import com.example.i18n.CreatorRegion
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.components.ZavioSkeletonLedgerScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialFeedScreen
import com.example.ui.theme.GamePulseTheme
import com.example.ui.viewmodel.DataState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxxhdpi")
class MainActivityLaunchTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_rendersRealContentOnLaunch() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("raw_welcome_get_started").assertExists()
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxxhdpi")
class InteractiveScreensAuditTest {

    @get:Rule
    val composeRule = androidx.compose.ui.test.junit4.createComposeRule()

    @Test
    fun homeScreen_switchesAllTopSectionsWithoutCrashing() {
        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = true) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    HomeScreen(
                        games = GlobalGamesCatalog.games,
                        developerConfig = null,
                        isDeveloper = true,
                        onOpenSettings = {},
                        onOpenGameDetail = {},
                        onOpenAiSearch = {},
                        onOpenStoreSupport = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_section_discover").assertExists()
        composeRule.onNodeWithTag("home_section_charts").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_section_on_device").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_section_in_dev").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_section_gamelist").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun socialFeedScreen_rendersAll3SectionsAndPinnedPosts() {
        val sampleGames = GlobalGamesCatalog.games.take(5)
        val posts = listOf(
            CommunityPost(
                id = "p1",
                postSection = "PLAYER_POST",
                authorRole = "USER",
                authorName = "Ahmed",
                gameId = sampleGames[0].id,
                gameTitle = sampleGames[0].title,
                title = "Best loadout",
                body = "Try this strategy",
                pinned = true,
                commentsCount = 5L
            ),
            CommunityPost(
                id = "p2",
                postSection = "ADMIN_POST",
                authorRole = "DEVELOPER",
                authorName = "Abdullah Mustafa",
                gameId = sampleGames[1].id,
                gameTitle = sampleGames[1].title,
                title = "Update",
                body = "Official announcement",
                pinned = false,
                commentsCount = 2L
            ),
            CommunityPost(
                id = "p3",
                postSection = "ACCOUNT_LISTING",
                authorRole = "USER",
                authorName = "Seller",
                gameId = sampleGames[2].id,
                gameTitle = sampleGames[2].title,
                priceText = "1200 EGP",
                body = "Max account",
                listingStatus = "AVAILABLE",
                pinned = false,
                commentsCount = 3L
            )
        )
        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = true) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    SocialFeedScreen(
                        postsState = DataState.Success(posts),
                        likesState = DataState.Success(emptyList()),
                        commentsState = DataState.Success(emptyList()),
                        sellerContactsByPostId = emptyMap(),
                        catalogGames = sampleGames,
                        currentUserId = "u1",
                        isDeveloper = true,
                        tradeBadgeCount = 1,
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
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_post_p1").assertExists()
        composeRule.onNodeWithTag("community_section_admin").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_post_p2").assertExists()
        composeRule.onNodeWithTag("community_section_accounts").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("account_listing_card_p3").assertExists()
    }

    @Test
    fun settingsScreen_navigatesToMyProfileAndEditAccountCleanly() {
        val sampleGames = GlobalGamesCatalog.games.take(6)
        val profile = UserProfile(
            id = "u1",
            userId = "u1",
            displayName = "Abdullah Mustafa",
            bio = "Pro gamer",
            currentlyPlayingGameIds = listOf(sampleGames[0].id, sampleGames[1].id),
            favoritePlatforms = listOf("ANDROID", "PC"),
            favoriteGenres = listOf("Strategy")
        )
        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = true) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    SettingsScreen(
                        displayName = "Abdullah Mustafa",
                        email = "dev@zavio.app",
                        isDeveloper = true,
                        developerConfig = null,
                        creatorRegion = CreatorRegion.BOTH,
                        userProfile = profile,
                        allGames = sampleGames,
                        savedGameIds = setOf(sampleGames[0].id),
                        onLanguageChange = {},
                        onRegionChange = {},
                        onOpenDeveloperInbox = {},
                        onSignOut = {},
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("official_dev_collapsible_header").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("open_my_profile_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("open_edit_account_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("edit_account_name_input").assertExists()
    }

    @Test
    fun favoritesAndSkeletonLedger_renderCleanly() {
        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = true) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    ZavioSkeletonLedgerScreen(isOffline = true)
                    FavoritesScreen(
                        savedGamesState = DataState.Success(emptyList()),
                        catalogGames = GlobalGamesCatalog.games.take(4),
                        onOpenGameDetail = {},
                        onRemoveFavorite = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }
}
