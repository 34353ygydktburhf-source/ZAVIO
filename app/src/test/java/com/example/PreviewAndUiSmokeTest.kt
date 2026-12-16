package com.example

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
import com.example.data.model.UserProfile
import com.example.ui.screens.AiDiscoveryScreen
import com.example.ui.screens.AuthOnboardingScreen
import com.example.ui.screens.DeveloperStoreSettingsScreen
import com.example.ui.screens.DeveloperWelcomeScreen
import com.example.ui.screens.GameDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyProfileShowcasePage
import com.example.ui.screens.NewUserWelcomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialFeedScreen
import com.example.ui.screens.StoreAndSupportScreen
import com.example.ui.screens.StoreControlSettingsScreen
import androidx.compose.ui.test.performTextInput
import com.example.data.model.DeveloperDefaults
import com.example.data.model.StoreItem
import com.example.data.model.SupportMessage
import com.example.data.model.SupportThread
import com.example.ui.screens.StorePaymentMethod
import com.example.ui.screens.StoreRechargeMode
import com.example.ui.screens.SupportThreadChatScreen
import com.example.ui.screens.encodeStoreOrderMessage
import com.example.ui.screens.parseStoreOrderMessage
import com.example.ui.theme.GamePulseTheme
import com.example.ui.viewmodel.DataState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
                        onSaveAndEnter = { _, _, _, _, _, _, _, _, _, _ -> }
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

    @Test
    fun communityReadMoreExpandsInPlace_andAuthorClickOpensProfile() {
        val sampleGames = GlobalGamesCatalog.games.take(3)
        val longBody = buildString {
            repeat(7) { idx ->
                append("السطر رقم ${idx + 1}: تفاصيل طويلة جداً للمنشور داخل مجتمع زاڤيو لاختبار ميزة عرض المزيد داخل البطاقة دون فتح التعليقات أو التداخل مع العناصر أسفلها.\n")
            }
        }.trim()
        val playerPost = CommunityPost(
            id = "long_post_1",
            postSection = "PLAYER_POST",
            userId = "player_77",
            authorRole = "USER",
            authorName = "أحمد اللاعب",
            gameId = sampleGames.first().id,
            gameTitle = sampleGames.first().title,
            title = "مراجعة تحديث الموسم",
            body = longBody,
            topic = "Discussion"
        )
        var commentsOpenedForId: String? = null
        var openedAuthorUid: String? = null

        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = false) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    SocialFeedScreen(
                        postsState = DataState.Success(listOf(playerPost)),
                        likesState = DataState.Success(emptyList()),
                        commentsState = DataState.Success(emptyList()),
                        sellerContactsByPostId = emptyMap(),
                        catalogGames = sampleGames,
                        currentUserId = "viewer_1",
                        isDeveloper = false,
                        tradeBadgeCount = 0,
                        onOpenTradeChatsInbox = {},
                        onCreatePlayerPost = { _, _, _, _, _, _, done -> done(true) },
                        onCreateAdminPost = { _, _, _, _, _, _, done -> done(true) },
                        onCreateAccountListing = { _, _, _, _, _, _, _, done -> done(true) },
                        onOpenAuthorProfile = { uid, _, _, _ -> openedAuthorUid = uid },
                        onResolveGameIcon = { _, _ -> },
                        onLoadSellerContact = {},
                        onStartTradeChat = {},
                        onUpdateListingStatus = { _, _ -> },
                        onToggleLike = { _, _ -> },
                        onTogglePinPost = { _, _ -> },
                        onDeletePost = {},
                        onSelectPostForComments = { commentsOpenedForId = it },
                        onAddComment = { _, _, done -> done() },
                        onOpenGameDetail = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Verify matte section tabs exist
        composeRule.onNodeWithTag("community_section_players").assertExists()
        composeRule.onNodeWithTag("community_section_admin").assertExists()
        composeRule.onNodeWithTag("community_section_accounts").assertExists()

        // Click "Read More" -> expands in-place, must NOT open comments!
        composeRule.onNodeWithTag("read_more_post_long_post_1").performClick()
        composeRule.waitForIdle()
        assertEquals(null, commentsOpenedForId)
        composeRule.onNodeWithText("عرض أقل").assertExists()

        // Click author header -> opens author's profile
        composeRule.onNodeWithTag("post_author_long_post_1").performClick()
        composeRule.waitForIdle()
        assertEquals("player_77", openedAuthorUid)
    }

    @Test
    fun settingsLightMode_developerPopupSocialsHeartDollar_andAboutDialogWork() {
        val sampleGames = GlobalGamesCatalog.games.take(3)
        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = false) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    SettingsScreen(
                        displayName = "سارة",
                        email = "sara@zavio.app",
                        isDeveloper = false,
                        developerConfig = null,
                        creatorRegion = CreatorRegion.ARAB,
                        userProfile = UserProfile(
                            userId = "u_sara",
                            displayName = "سارة",
                            favoritePlatforms = listOf("ANDROID", "PC"),
                            favoriteGenres = listOf("Strategy", "Action RPG")
                        ),
                        allGames = sampleGames,
                        isDarkTheme = false,
                        onThemeChange = {},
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

        // Expand Official Developer Profile moved below Preferences
        composeRule.onNodeWithTag("official_dev_collapsible_header").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dev_social_whatsapp_btn").assertExists()
        composeRule.onNodeWithTag("dev_social_facebook_btn").assertExists()
        composeRule.onNodeWithTag("dev_social_instagram_btn").assertExists()
        composeRule.onNodeWithTag("dev_support_heart_dollar_btn").assertExists()

        // Verify App Info card + About dialog reveals dynamic version badge on click
        composeRule.onNodeWithTag("app_info_card").performScrollTo().assertExists()
        composeRule.onNodeWithTag("about_app_info_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("app_version_badge").assertExists()
        composeRule.onNodeWithTag("about_app_dialog_close_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun publicVisitorProfile_hidesEditControls_andShowsRedesignedPlatforms() {
        val sampleGames = GlobalGamesCatalog.games.take(3)
        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = false) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    MyProfileShowcasePage(
                        displayName = "أحمد",
                        email = "hidden@zavio.app",
                        isDeveloper = false,
                        creatorRegion = CreatorRegion.ARAB,
                        userProfile = UserProfile(
                            userId = "player_77",
                            displayName = "أحمد",
                            bio = "لاعب استراتيجية",
                            favoritePlatforms = listOf("ANDROID", "CONSOLE"),
                            favoriteGenres = listOf("Strategy", "Open World")
                        ),
                        allGames = sampleGames,
                        savedGameIds = emptySet(),
                        isOwnProfile = false,
                        onOpenEditAccount = {},
                        onOpenGameDetail = {},
                        onRefreshDeveloperAccess = {},
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("open_edit_account_button").assertDoesNotExist()
        composeRule.onNodeWithTag("profile_card_edit_pill").assertDoesNotExist()
        composeRule.onNodeWithTag("profile_platforms_interests_card").performScrollTo().assertExists()
    }

    @Test
    fun storeControlAndDeveloperSettings_renderCleanlyAndStayIsolated() {
        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = true) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    StoreControlSettingsScreen(
                        developerConfig = null,
                        storeItemsState = DataState.Success(emptyList()),
                        onSaveStoreIdentity = { _, _, _, done -> done() },
                        onSaveStoreCategories = { _, done -> done() },
                        onSaveStoreItem = { _, _, _, _, _, _, _, _, _, done -> done() },
                        onToggleStoreItemStock = {},
                        onDeleteStoreItem = {},
                        onResolveGameIcon = { _, _ -> },
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        // Tab 1: Banner & Appearance
        composeRule.onNodeWithTag("store_control_hero_card").assertExists()
        composeRule.onNodeWithTag("store_control_upload_banner_btn").assertExists()
        composeRule.onNodeWithTag("store_control_banner_visible_switch").assertExists()

        // Tab 2: Store Games
        composeRule.onNodeWithTag("store_control_tab_games").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("store_control_add_custom_game_btn").assertExists()

        // Tab 3: Packages & Sections
        composeRule.onNodeWithTag("store_control_tab_packages").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("store_control_add_offer_btn").assertExists()
        composeRule.onNodeWithTag("store_control_manage_sections_btn").assertExists()
    }

    @Test
    fun developerSettingsScreen_rendersDeveloperOnlyFieldsCleanly() {
        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = true) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    DeveloperStoreSettingsScreen(
                        developerConfig = null,
                        onSaveDeveloperOnly = { _, _, _, _, _, _, _ -> },
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_dev_store_settings_btn").assertExists()
        composeRule.onNodeWithTag("store_control_title_input").assertDoesNotExist()
    }

    @Test
    fun storePackageCheckoutFlow_andChatOrderCard_workEndToEnd() {
        val sampleGames = GlobalGamesCatalog.games.take(3)
        val pubg = sampleGames.first { it.title.contains("PUBG", ignoreCase = true) }
        val items = (1..6).map { idx ->
            StoreItem(
                id = "pkg_$idx",
                developerUid = "dev_1",
                title = "${idx * 60} UC",
                gameTitle = pubg.title,
                category = "TOP_UP",
                priceText = "${idx * 50} EGP",
                inStock = true
            )
        }
        var capturedOrder: Triple<List<StoreItem>, StoreRechargeMode, Pair<String, StorePaymentMethod>>? = null

        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = true) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    StoreAndSupportScreen(
                        developerConfig = null,
                        storeItemsState = DataState.Success(items),
                        allGames = sampleGames,
                        isDeveloper = false,
                        unreadInboxCount = 0,
                        onSaveStoreItem = { _, _, _, _, _, _, _, _, _, done -> done() },
                        onDeleteStoreItem = {},
                        onPlaceOrder = { _, _ -> },
                        onPlaceGuidedOrder = { selected, mode, target, payment, _ ->
                            capturedOrder = Triple(selected, mode, target to payment)
                        },
                        onOpenMySupportChats = {},
                        onOpenNewTicket = {},
                        onOpenDeveloperInbox = {},
                        onOpenDeveloperSettings = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Open PUBG game store page
        val tagSuffix = pubg.title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        composeRule.onNodeWithTag("store_game_tile_$tagSuffix").performClick()
        composeRule.waitForIdle()

        // Verify sticky checkout bar + Show More button for > 5 items
        composeRule.onNodeWithTag("store_sticky_checkout_bar").assertExists()
        composeRule.onNodeWithTag("show_more_packages_button").performScrollTo().assertExists()

        // Check two packages via checkboxes & click Proceed to Payment
        composeRule.onNodeWithTag("package_checkbox_pkg_1").performScrollTo().performClick()
        composeRule.onNodeWithTag("package_checkbox_pkg_2").performScrollTo().performClick()
        composeRule.onNodeWithTag("proceed_to_payment_btn").performClick()
        composeRule.waitForIdle()

        // Step 1: enter Player ID & proceed to Step 2
        composeRule.onNodeWithTag("checkout_player_id_input").performTextInput("5192837465")
        composeRule.onNodeWithTag("checkout_step1_next_btn").performClick()
        composeRule.waitForIdle()

        // Step 2: select Vodafone Cash & confirm -> triggers order callback
        composeRule.onNodeWithTag("payment_method_vodafone_cash").performScrollTo().performClick()
        composeRule.onNodeWithTag("checkout_confirm_chat_btn").performClick()
        composeRule.waitForIdle()

        val result = capturedOrder
        assertNotNull(result)
        assertEquals(2, result!!.first.size)
        assertEquals(StoreRechargeMode.PLAYER_ID, result.second)
        assertEquals("5192837465", result.third.first)
        assertEquals(StorePaymentMethod.VODAFONE_CASH, result.third.second)

        // Verify structured message encoding & parsing
        val encoded = encodeStoreOrderMessage(
            gameTitle = pubg.title,
            items = result.first,
            totalPrice = "150 EGP",
            rechargeMode = result.second,
            targetValue = result.third.first,
            paymentMethod = result.third.second,
            extraNote = ""
        )
        val parsed = parseStoreOrderMessage(encoded)
        assertNotNull(parsed)
        assertEquals("Vodafone Cash", parsed!!.paymentMethod)
        assertEquals("5192837465", parsed.targetValue)
        assertEquals(DeveloperDefaults.CURRENT_CLAIM_EPOCH, 6L)
    }

    @Test
    fun supportChat_rendersVerifiedStoreOrderCardCleanly() {
        val sampleGames = GlobalGamesCatalog.games.take(3)
        val pubg = sampleGames.first { it.title.contains("PUBG", ignoreCase = true) }
        val encoded = encodeStoreOrderMessage(
            gameTitle = pubg.title,
            items = listOf(
                StoreItem(
                    id = "pkg_1",
                    developerUid = "dev_1",
                    title = "60 UC",
                    gameTitle = pubg.title,
                    category = "TOP_UP",
                    priceText = "50 EGP",
                    inStock = true
                )
            ),
            totalPrice = "50 EGP",
            rechargeMode = StoreRechargeMode.PLAYER_ID,
            targetValue = "5192837465",
            paymentMethod = StorePaymentMethod.VODAFONE_CASH,
            extraNote = ""
        )

        composeRule.setContent {
            GamePulseTheme(isArabic = true, isDarkTheme = true) {
                CompositionLocalProvider(
                    LocalAppStrings provides stringsFor(AppLanguage.ARABIC),
                    LocalAppLanguage provides AppLanguage.ARABIC
                ) {
                    SupportThreadChatScreen(
                        thread = SupportThread(
                            id = "t1",
                            userId = "u1",
                            developerUid = "dev1",
                            userName = "Player",
                            subject = "60 UC",
                            gameTitle = pubg.title
                        ),
                        messagesState = DataState.Success(
                            listOf(
                                SupportMessage(
                                    id = "m1",
                                    threadOwnerId = "u1",
                                    developerUid = "dev1",
                                    senderUid = "u1",
                                    senderName = "Player",
                                    senderRole = "USER",
                                    messageType = "TEXT",
                                    body = encoded
                                )
                            )
                        ),
                        allGames = sampleGames,
                        isDeveloper = false,
                        onSendText = { _, _, done -> done() },
                        onSendImage = { _, _, _, done -> done() },
                        onSendAppShare = { _, _, _, _, done -> done() },
                        onSendAccountVault = { _, _, _, _, _, _, done -> done() },
                        onOpenGameDetail = {},
                        onToggleStatus = {},
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("store_order_chat_card").assertExists()
    }
}
