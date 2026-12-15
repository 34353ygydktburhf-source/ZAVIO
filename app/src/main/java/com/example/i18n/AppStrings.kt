package com.example.i18n

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val code: String) {
    ARABIC("ar"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == "ar") ARABIC else ENGLISH
    }
}

enum class CreatorRegion(val code: String) {
    ARAB("arab"),
    GLOBAL("global"),
    BOTH("both");

    companion object {
        fun fromCode(code: String?): CreatorRegion = when (code) {
            "arab" -> ARAB
            "global" -> GLOBAL
            else -> BOTH
        }
    }
}

interface AppStrings {
    val isArabic: Boolean
    val appName: String
    val tagline: String
    // Auth & Multi-Step Onboarding
    val stepOf: (Int, Int) -> String
    val chooseLanguageTitle: String
    val chooseLanguageSubtitle: String
    val arabicLabel: String
    val englishLabel: String
    val chooseCreatorRegion: String
    val regionArab: String
    val regionGlobal: String
    val regionBoth: String
    val chooseInterestsTitle: String
    val chooseInterestsSubtitle: String
    val nextStep: String
    val backLabel: String
    val signInTitle: String
    val signInSubtitle: String
    val signInWithGoogle: String
    val signingIn: String
    // Welcome Pages (User vs Official Developer)
    val welcomeGamerTitle: String
    val welcomeGamerSubtitle: String
    val welcomeGamerFeature1: String
    val welcomeGamerFeature2: String
    val welcomeGamerFeature3: String
    val enterAppCta: String
    val welcomeDevBadge: String
    val welcomeDevTitle: String
    val welcomeDevSubtitle: String
    val devStoreTitleLabel: String
    val devStoreSubtitleLabel: String
    val devStoreUrlLabel: String
    val devWhatsappLabel: String
    val saveAndEnterConsole: String
    // Tabs
    val tabHome: String
    val tabCharts: String
    val tabCommunity: String
    val tabAiDiscovery: String
    val tabFavorites: String
    val tabStoreSupport: String
    val searchPlaceholder: String
    // TapTap Discover & Detail Labels
    val discoverTab: String
    val calendarTab: String
    val gamelistTab: String
    val editorPickChip: String
    val gameOfDayBadge: String
    val viewBtn: String
    val downloadBtn: String
    val alsoAvailableOn: String
    val wishlistBtn: String
    val ratingsReviewsTitle: String
    val playersAreSaying: String
    val shareGameLabel: String
    val favoritesEmptyTitle: String
    val favoritesEmptySubtitle: String
    val removeFromFavorites: String
    val filterOnDevice: String
    val playBtn: String
    val verifiedFactBadge: String
    val searchCategoriesTitle: String
    val emptyFilterTitle: String
    val emptyFilterSubtitle: String
    val resetFilterBtn: String
    val gamesForYouTitle: String
    // AI Conversational Chat
    val aiChatWelcome: String
    val aiChatHint: String
    val aiBuildCardBtn: String
    val aiViewCardBtn: String
    // In-App Top-Up & Accounts Store
    val inAppStoreTitle: String
    val inAppStoreSubtitle: String
    val addStoreOffer: String
    val storeCatTopUp: String
    val storeCatClub: String
    val storeCatAccount: String
    val storeCatGiftCard: String
    val storeCatService: String
    val ownerChatChip: String
    val rechargeGamesHeader: String
    val useSavedRechargePrompt: String
    val useSavedBtn: String
    val savedRechargeBadge: String
    val msgDeveloperAction: String
    val verifyDevAccessBtn: String
    val storeOfferTitleHint: String
    val storeOfferPriceHint: String
    val storeOfferDescHint: String
    val storeOfferProviderHint: String
    val orderNowBtn: String
    val enterPlayerIdHint: String
    val submitOrderBtn: String
    val noStoreOffersYet: String
    // Rich Chat Attachments & Encrypted Vault
    val attachImage: String
    val shareGameApp: String
    val addEncryptedAccount: String
    val accountVaultTitle: String
    val accountProviderLabel: String
    val accountEmailOrPhone: String
    val accountPassword: String
    val accountNotesHint: String
    val unlockCodeLabel: String
    val generateCode: String
    val sendEncryptedAccountBtn: String
    val unlockAccountBtn: String
    val enterUnlockCodeHint: String
    val invalidUnlockCode: String
    val copiedToClipboard: String
    val openSharedGameBtn: String
    // Home Screen
    val homeTitle: String
    val featuredEditorPick: String
    val exploreDossier: String
    val installedOnDeviceHeader: String
    val installedBadge: String
    val tapForStrategies: String
    val filterAll: String
    val filterNewReleases: String
    val filterInDevelopment: String
    val filterAndroid: String
    val filterIos: String
    val filterPc: String
    val filterConsole: String
    val worldNewsTitle: String
    val exploreCatalogTitle: String
    val storeAdBannerTitle: String
    val storeAdBannerSubtitle: String
    val openStoreAndChat: String
    // Charts Screen
    val chartsTitle: String
    val chartsSubtitle: String
    val activePlayersLabel: String
    val revenueLabel: String
    val ratingLabel: String
    val releaseYearLabel: String
    // AI Search & Library
    val aiDiscoveryTitle: String
    val aiDiscoverySubtitle: String
    val aiSearchHint: String
    val aiSearchButton: String
    val aiSearchingProgress: String
    val aiSavedLibraryTitle: String
    val aiSavedEmptyTip: String
    val aiCreatedBadge: String
    // Game Detail Hub
    val gameDetailOverview: String
    val gameJourneyBtn: String
    val deviceCheckBtn: String
    val officialInstallBtn: String
    val awardsAndRecordsTitle: String
    val awardsLabel: String
    val worldRecordsLabel: String
    val strategiesTitle: String
    val installedProTipHeader: String
    val creatorsTitle: String
    val arabCreatorsLabel: String
    val globalCreatorsLabel: String
    val saveToLibrary: String
    val savedInLibrary: String
    // Game Journey Page
    val journeyPageTitle: String
    val journeyPageSubtitle: String
    // Device Compatibility Page
    val deviceCheckTitle: String
    val deviceCheckSubtitle: String
    val yourHardwareTitle: String
    val compatibilityScoreLabel: String
    val expectedFpsLabel: String
    val potentialIssuesLabel: String
    val optimizationTipsLabel: String
    val runAiDeepCheck: String
    val runningAiCheck: String
    // Install Hub Page
    val installHubTitle: String
    val installHubSubtitle: String
    val googlePlayOfficial: String
    val appStoreOfficial: String
    val altStoresOfficial: String
    val officialWebsiteLabel: String
    val openLink: String
    // Store & Developer Support
    val storeSupportTitle: String
    val visitOfficialStore: String
    val chatOnWhatsapp: String
    val facebookLabel: String
    val instagramLabel: String
    val supportViaInstapay: String
    val developerProfileTitle: String
    val developerProfileSubtitle: String
    val devFacebookLabel: String
    val devInstagramLabel: String
    val devInstapayLabel: String
    val messageDeveloperInApp: String
    val openDeveloperInbox: String
    val editDeveloperStore: String
    val reportBugCta: String
    // Support Chat & Developer Inbox
    val supportTicketsTitle: String
    val newTicketTitle: String
    val developerInboxTitle: String
    val developerInboxSubtitle: String
    val ticketCategoryBug: String
    val ticketCategoryGame: String
    val ticketCategoryStore: String
    val ticketCategoryGeneral: String
    val ticketSubjectHint: String
    val ticketGameHint: String
    val ticketMessageHint: String
    val sendTicketBtn: String
    val sendViaWhatsappToo: String
    val replyHint: String
    val sendReply: String
    val markResolved: String
    val reopenTicket: String
    val statusOpen: String
    val statusInProgress: String
    val statusResolved: String
    val noTicketsYet: String
    // Settings / Profile & New UX Strings
    val settingsTitle: String
    val languageSection: String
    val creatorRegionSection: String
    val accountRoleDeveloper: String
    val accountRoleGamer: String
    val signOutLabel: String
    val openBtn: String
    val darkModeLabel: String
    val lightModeLabel: String
    val appearanceSection: String
    val switchLanguageBtn: String
    val editAccountTitle: String
    val displayNameLabel: String
    val saveChangesBtn: String
    val savedSuccessMsg: String
    val rawWelcomeTitle: String
    val rawWelcomeSubtitle: String
    val rawWelcomeGetStarted: String
    val rawWelcomeSignIn: String
    val chooseDownloadSource: String
    val creatorWatchYoutube: String
    val communityTitle: String
    val communitySubtitle: String
    val createPostBtn: String
    val postHint: String
    val pickGameOptional: String
    val noPostsTitle: String
    val noPostsSubtitle: String
    val commentsTitle: String
    val commentHint: String
    val topicAll: String
    val topicReview: String
    val topicTips: String
    val topicSquad: String
    val topicHighlight: String
    val publishPostBtn: String
    val infiniteLoadingMore: String
    val moreCategoryGamesTitle: String
    val termsCheckboxPrefix: String
    val termsLinkText: String
    val privacyCheckboxPrefix: String
    val privacyLinkText: String
    val agreeTermsWarning: String
    val termsModalBody: String
    val privacyModalBody: String
    val closeLabel: String
    // Community 3-Section Hub & Mediator Escrow Trade Chat
    val communitySectionPlayers: String
    val communitySectionAdmin: String
    val communitySectionAccounts: String
    val playerPostsEmptyTitle: String
    val playerPostsEmptySubtitle: String
    val adminPostsEmptyTitle: String
    val adminPostsEmptySubtitle: String
    val accountListingsEmptyTitle: String
    val accountListingsEmptySubtitle: String
    val publishPlayerPostBtn: String
    val publishAdminPostBtn: String
    val sellAccountBtn: String
    val accountGameNameLabel: String
    val accountGameNameHint: String
    val accountPriceLabel: String
    val accountPriceHint: String
    val accountDetailsLabel: String
    val accountDetailsHint: String
    val accountPhotoLabel: String
    val pickAccountPhotoBtn: String
    val resolvingGameIcon: String
    val resolvedGameIconBadge: String
    val sellerWhatsappPrivateLabel: String
    val sellerWhatsappPrivateHint: String
    val sellerFacebookPrivateHint: String
    val sellerOtherContactHint: String
    val sellerPrivatePrivacyNote: String
    val devOnlyPrivateContactHeader: String
    val openWhatsappChatBtn: String
    val listingStatusAvailable: String
    val listingStatusInEscrow: String
    val listingStatusSold: String
    val markAsSoldBtn: String
    val markAsAvailableBtn: String
    val startTradeChatBtn: String
    val tradeChatsTitle: String
    val tradeChatsSubtitle: String
    val noTradeChatsTitle: String
    val noTradeChatsSubtitle: String
    val requestMediatorBtn: String
    val mediatorRequestedBadge: String
    val mediatorJoinedBadge: String
    val mediatorClosedBadge: String
    val joinAsMediatorBtn: String
    val closeMediationSoldBtn: String
    val closeMediationCancelBtn: String
    val heldPiiMaskedNotice: String
    val heldPiiDevInspectTitle: String
    val approveHeldPiiBtn: String
    val tradeChatInputHint: String
    val tradeRoleBuyer: String
    val tradeRoleSeller: String
    val tradeRoleMediator: String
    val escrowSafetyNotice: String
    val postTitleHint: String
    // Redesigned Welcome Hero & Social Marketplace / PDA
    val welcomeHeroPrefix: String
    val welcomeHeroTagline: String
    val welcomeSignInBtn: String
    val welcomeFooterPrefix: String
    val welcomeFooterConnector: String
    val deletePostLabel: String
    val deleteConfirmTitle: String
    val deleteConfirmBody: String
    val confirmDeleteBtn: String
    val cancelBtn: String
    val noCommentsYet: String
    val inspectAccountBtn: String
    val readMoreLabel: String
    val accountSpecsHeader: String
    val openGamePageBtn: String
    val privateContactHint: String
    val tradeChatShortBtn: String
    val escrowVerifiedTag: String
    // Add New Game + AI Art + Store Availability + Developer Validation
    val addGameBtn: String
    val addNewGameTitle: String
    val addNewGameSubtitle: String
    val gameTitleFieldLabel: String
    val gameTitleFieldHint: String
    val generateWithAiAndArtBtn: String
    val generatingGameAndArtProgress: String
    val aiArtworkGeneratedBadge: String
    val aiArtworkErrorRetry: String
    val saveGameToCatalogBtn: String
    val gameSavedToCatalogMsg: String
    val autoIconMatchedLabel: String
    val inStockBadge: String
    val outOfStockBadge: String
    val tapToToggleStockHint: String
    val devWhatsappValidationError: String
    val devNameValidationError: String
    val storeTitleValidationError: String
    // Listing Inquire, Photo Lightbox, Store Game Sub-Page & Custom Sections
    val listingInquireBtn: String
    val viewFullPhotoDesc: String
    val storeCatMembership: String
    val storeManageSectionsBtn: String
    val storeManageSectionsTitle: String
    val addCustomSectionBtn: String
    val sectionNameArHint: String
    val sectionNameEnHint: String
    val storeSelectGameSubtitle: String
    val storePackagesCountLabel: (Int) -> String
    val storeAddPackageForGameBtn: String
    val storeNoPackagesForGameTitle: String
    val storePackagePresetLabel: String
    val storeAllGamesSectionTitle: String
    // Pinning, Ranking, Currency & Profile Showcase
    val pinPostLabel: String
    val unpinPostLabel: String
    val pinnedBadge: String
    val topDiscussedBadge: String
    val currencyEgpLabel: String
    val currencyUsdLabel: String
    val myProfileTitle: String
    val bioLabel: String
    val bioHint: String
    val currentlyPlayingTitle: String
    val currentlyPlayingEmpty: String
    val pickProfilePhotoBtn: String
    val removePhotoBtn: String
    val selectPlayingGamesHint: String
    val savedGamesStatLabel: String
    val playingGamesStatLabel: String
    val platformsStatLabel: String
    // Read Less, Quick Edit, App Info, Rights, About & Profile Platforms/Interests
    val readLessLabel: String
    val quickEditPostLabel: String
    val quickEditTitle: String
    val appInfoSectionTitle: String
    val appVersionLabel: String
    val copyrightNotice: String
    val aboutAppTitle: String
    val aboutAppSummary: String
    val supportDeveloperLabel: String
    val playerProfileTitle: String
    val platformsSectionLabel: String
    val interestsSectionLabel: String
    val noPlatformsSelected: String
    val noInterestsSelected: String
}

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.ARABIC) ArabicStrings else EnglishStrings

object ArabicStrings : AppStrings {
    override val isArabic = true
    override val appName = "ZAVIO"
    override val tagline = "نبض عالم الألعاب والذكاء الاصطناعي"
    override val stepOf: (Int, Int) -> String = { step, total -> "الخطوة $step من $total" }
    override val chooseLanguageTitle = "أهلاً بك في زافيو (ZAVIO)"
    override val chooseLanguageSubtitle = "اختر لغة التطبيق ومنطقة صناع المحتوى المفضلة لديك"
    override val arabicLabel = "العربية"
    override val englishLabel = "English"
    override val chooseCreatorRegion = "تفضيل صناع المحتوى والبث"
    override val regionArab = "صناع محتوى عرب"
    override val regionGlobal = "صناع محتوى عالميين"
    override val regionBoth = "عرب وعالميين معاً"
    override val chooseInterestsTitle = "تخصيص تجربتك"
    override val chooseInterestsSubtitle = "حدد منصاتك وأنواع الألعاب التي تتابعها"
    override val nextStep = "التالي"
    override val backLabel = "رجوع"
    override val signInTitle = "تسجيل الدخول الآمن"
    override val signInSubtitle = "سجّل دخولك بأمان عبر Google لحفظ ألعابك المفضلة، مزامنة بياناتك، والتواصل المباشر داخل التطبيق"
    override val signInWithGoogle = "المتابعة باستخدام Google"
    override val signingIn = "جارٍ التحقق من الحساب..."
    override val welcomeGamerTitle = "مرحباً بك أيها اللاعب!"
    override val welcomeGamerSubtitle = "عالم الألعاب الكامل في تطبيق هادئ وعصري يجمع الأخبار والذكاء الاصطناعي والمتجر"
    override val welcomeGamerFeature1 = "أخبار الألعاب الجديدة والتي قيد التطوير مع أكثر الألعاب مبيعاً وإنجازات المنصات"
    override val welcomeGamerFeature2 = "محادثة ذكاء اصطناعي فورية تجيب عن أي لعبة حول العالم مع استراتيجيات وصناع محتوى"
    override val welcomeGamerFeature3 = "فحص توافق جهازك قبل التحميل، روابط رسمية، ودعم مباشر داخل التطبيق"
    override val enterAppCta = "ابدأ الاستكشاف الآن"
    override val welcomeDevBadge = "تم التحقق: حساب المطور"
    override val welcomeDevTitle = "أهلاً بك في لوحة المطور!"
    override val welcomeDevSubtitle = "تم تفعيل بوابة المطور الخاصة بك لاستقبال الطلبات والرسائل وإدارة المتجر الداخلي."
    override val devStoreTitleLabel = "اسم متجرك الإلكتروني"
    override val devStoreSubtitleLabel = "وصف العرض الإعلاني للمتجر"
    override val devStoreUrlLabel = "رابط المتجر الرسمي"
    override val devWhatsappLabel = "رقم الواتساب للتواصل (بالكود الدولي)"
    override val saveAndEnterConsole = "حفظ الإعدادات والدخول"
    override val tabHome = "الرئيسية"
    override val tabCharts = "التصنيفات"
    override val tabCommunity = "المجتمع"
    override val tabAiDiscovery = "شات AI"
    override val tabFavorites = "المفضلة"
    override val tabStoreSupport = "المتجر"
    override val searchPlaceholder = "ابحث عن أي لعبة..."
    override val discoverTab = "اكتشف"
    override val calendarTab = "قيد التطوير"
    override val gamelistTab = "القائمة"
    override val editorPickChip = "اختيار المحررين"
    override val gameOfDayBadge = "لعبة اليوم"
    override val viewBtn = "عرض"
    override val downloadBtn = "تحميل"
    override val alsoAvailableOn = "متوفرة أيضاً على"
    override val wishlistBtn = "أضف للمفضلة"
    override val ratingsReviewsTitle = "التقييمات والمراجعات"
    override val playersAreSaying = "آراء اللاعبين..."
    override val shareGameLabel = "مشاركة اللعبة"
    override val favoritesEmptyTitle = "قائمة المفضلة فارغة"
    override val favoritesEmptySubtitle = "اضغط على أيقونة المفضلة داخل أي لعبة لحفظها هنا والوصول السريع لها."
    override val removeFromFavorites = "إزالة من المفضلة"
    override val filterOnDevice = "على جهازي"
    override val playBtn = "تشغيل"
    override val verifiedFactBadge = "بيانات موثقة من المتاجر الرسمية"
    override val searchCategoriesTitle = "تصفح الفئات والمنصات"
    override val emptyFilterTitle = "لا توجد نتائج مطابقة لهذا التصنيف"
    override val emptyFilterSubtitle = "جرّب عرض كل الألعاب أو اسأل زافيو للبحث الفوري."
    override val resetFilterBtn = "عرض كل الألعاب"
    override val gamesForYouTitle = "ألعاب مختارة لك"
    override val aiChatWelcome = "أهلاً بك! اسألني عن أي لعبة في العالم (نصائح احترافية، أرباح، لاعبين، متطلبات تشغيل، أو اقتراحات) وسأرد عليك مباشرة هنا."
    override val aiChatHint = "اسأل الذكاء الاصطناعي عن أي لعبة..."
    override val aiBuildCardBtn = "ملف اللعبة وخطة جهازك"
    override val aiViewCardBtn = "عرض ملف اللعبة"
    override val inAppStoreTitle = "المتجر"
    override val inAppStoreSubtitle = "باقات الشحن، النوادي، والبطاقات الرقمية داخل التطبيق"
    override val addStoreOffer = "إضافة باقة أو حساب للمتجر"
    override val storeCatTopUp = "شحن لعبة"
    override val storeCatClub = "أندية واشتراكات"
    override val storeCatAccount = "حساب لعبة"
    override val storeCatGiftCard = "بطاقة رقمية"
    override val storeCatService = "خدمة"
    override val ownerChatChip = "محادثات مع المالك"
    override val rechargeGamesHeader = "ألعاب الشحن"
    override val useSavedRechargePrompt = "استخدام بيانات الشحن المحفوظة لهذه اللعبة؟"
    override val useSavedBtn = "استخدام المحفوظة"
    override val savedRechargeBadge = "محفوظة"
    override val msgDeveloperAction = "رسالة لمطور"
    override val verifyDevAccessBtn = "تحديث التحقق من حساب المطور"
    override val storeOfferTitleHint = "اسم الباقة (مثال: 1800 شدة ببجي أو حساب لفل 80)"
    override val storeOfferPriceHint = "السعر (مثال: 450 جنيه أو 10$)"
    override val storeOfferDescHint = "تفاصيل الباقة أو مواصفات الحساب"
    override val storeOfferProviderHint = "نوع الربط إن وجد (Google / Facebook / Email)"
    override val orderNowBtn = "اطلب الآن"
    override val enterPlayerIdHint = "اكتب الـ ID الخاص بك أو ملاحظات الطلب"
    override val submitOrderBtn = "إرسال الطلب وبدء الشات"
    override val noStoreOffersYet = "لا توجد باقات شحن حالياً. سيضيف المطور العروض قريباً."
    override val attachImage = "إرسال صورة"
    override val shareGameApp = "مشاركة لعبة / تطبيق"
    override val addEncryptedAccount = "إرسال حساب مشفر بكود"
    override val accountVaultTitle = "حزمة حساب مشفرة"
    override val accountProviderLabel = "نوع الحساب"
    override val accountEmailOrPhone = "الإيميل أو رقم الهاتف / المعرف"
    override val accountPassword = "كلمة المرور"
    override val accountNotesHint = "ملاحظات إضافية (اختياري)"
    override val unlockCodeLabel = "كود فك التشفير"
    override val generateCode = "توليد كود"
    override val sendEncryptedAccountBtn = "تشفير وإرسال الحزمة"
    override val unlockAccountBtn = "فتح الحساب بالكود"
    override val enterUnlockCodeHint = "أدخل الكود المرسل من البائع"
    override val invalidUnlockCode = "الكود غير صحيح، تأكد من الكود وحاول مرة أخرى"
    override val copiedToClipboard = "تم النسخ إلى الحافظة"
    override val openSharedGameBtn = "فتح صفحة اللعبة"
    override val homeTitle = "ZAVIO"
    override val featuredEditorPick = "اختيار المحررين"
    override val exploreDossier = "عرض ملف اللعبة"
    override val installedOnDeviceHeader = "مثبتة على جهازك الآن"
    override val installedBadge = "مثبتة على جهازك"
    override val tapForStrategies = "اضغط لاستعراض الاستراتيجيات الاحترافية"
    override val filterAll = "الكل"
    override val filterNewReleases = "إصدارات جديدة"
    override val filterInDevelopment = "قيد التطوير"
    override val filterAndroid = "أندرويد"
    override val filterIos = "آيفون"
    override val filterPc = "كمبيوتر"
    override val filterConsole = "كونسول"
    override val worldNewsTitle = "أخبار الألعاب العالمية"
    override val exploreCatalogTitle = "مكتبة الألعاب الشاملة"
    override val storeAdBannerTitle = "إعلان المتجر الإلكتروني الرسمي"
    override val storeAdBannerSubtitle = "تسوّق البطاقات والإكسسوارات أو تواصل مباشرة مع المطور عبر واتساب أو الشات الداخلي"
    override val openStoreAndChat = "دخول المتجر والتواصل"
    override val chartsTitle = "الأكثر مبيعاً ونشاطاً"
    override val chartsSubtitle = "أرقام اللاعبين الحاليين، الأرباح التقديرية، وأعلى الجوائز"
    override val activePlayersLabel = "اللاعبون النشطون"
    override val revenueLabel = "الأرباح التقديرية"
    override val ratingLabel = "التقييم"
    override val releaseYearLabel = "سنة الإصدار"
    override val aiDiscoveryTitle = "باحث الذكاء الاصطناعي"
    override val aiDiscoverySubtitle = "ابحث عن أي لعبة غير موجودة هنا وسيقوم الذكاء الاصطناعي ببناء صفحتها الكاملة فوراً"
    override val aiSearchHint = "اكتب اسم أي لعبة (مثلاً: Elden Ring, Valorant, FIFA...)"
    override val aiSearchButton = "إنشاء صفحة اللعبة بالذكاء الاصطناعي"
    override val aiSearchingProgress = "جارٍ البحث وتجميع البيانات والاستراتيجيات ورحلة اللعبة..."
    override val aiSavedLibraryTitle = "مكتبتك الذكية المحفوظة"
    override val aiSavedEmptyTip = "ابحث عن أي لعبة بالأعلى لحفظ ملفها الكامل في مكتبتك السحابية."
    override val aiCreatedBadge = "تم الإنشاء بالذكاء الاصطناعي"
    override val gameDetailOverview = "نظرة عامة وإحصائيات"
    override val gameJourneyBtn = "رحلة اللعبة"
    override val deviceCheckBtn = "فحص التوافق"
    override val officialInstallBtn = "التحميل الرسمي"
    override val awardsAndRecordsTitle = "الأرقام القياسية والجوائز"
    override val awardsLabel = "الجوائز"
    override val worldRecordsLabel = "الأرقام القياسية"
    override val strategiesTitle = "الاستراتيجيات والنصائح"
    override val installedProTipHeader = "اللعبة موجودة على جهازك! إليك خطط الاحتراف:"
    override val creatorsTitle = "أبرز صناع المحتوى"
    override val arabCreatorsLabel = "صناع محتوى عرب"
    override val globalCreatorsLabel = "صناع محتوى أجانب"
    override val saveToLibrary = "إضافة للمفضلة"
    override val savedInLibrary = "في المفضلة"
    override val journeyPageTitle = "رحلة اللعبة عبر الزمن"
    override val journeyPageSubtitle = "التطور الكامل من سنة الإصدار وحتى اليوم"
    override val deviceCheckTitle = "فحص توافق جهازك"
    override val deviceCheckSubtitle = "تحليل حقيقي لمواصفات هاتفك مقابل متطلبات اللعبة"
    override val yourHardwareTitle = "مواصفات جهازك الحالية"
    override val compatibilityScoreLabel = "نسبة التوافق"
    override val expectedFpsLabel = "الأداء المتوقع"
    override val potentialIssuesLabel = "نقاط قد تؤثر على الأداء"
    override val optimizationTipsLabel = "توصيات التشغيل المثالي"
    override val runAiDeepCheck = "تحليل عميق بالذكاء الاصطناعي لجهازك"
    override val runningAiCheck = "جارٍ تحليل المعالج والرامات..."
    override val installHubTitle = "روابط التحميل الرسمية"
    override val installHubSubtitle = "روابط موثوقة مباشرة بدون تثبيت ملفات مجهولة"
    override val googlePlayOfficial = "متجر Google Play الرسمي"
    override val appStoreOfficial = "متجر Apple App Store الرسمي"
    override val altStoresOfficial = "متاجر رسمية بديلة (AppGallery / TapTap)"
    override val officialWebsiteLabel = "الموقع الرسمي للمطور"
    override val openLink = "فتح الرابط"
    override val storeSupportTitle = "المطور والمتجر والتواصل"
    override val visitOfficialStore = "زيارة المتجر الإلكتروني"
    override val chatOnWhatsapp = "واتساب"
    override val facebookLabel = "فيسبوك"
    override val instagramLabel = "إنستجرام"
    override val supportViaInstapay = "دعم المطور عبر InstaPay"
    override val developerProfileTitle = "المطور الرسمي للتطبيق"
    override val developerProfileSubtitle = "تواصل مباشر، متابعة الحسابات الرسمية، أو دعم تطوير التطبيق"
    override val devFacebookLabel = "رابط صفحة الفيسبوك"
    override val devInstagramLabel = "رابط حساب إنستجرام"
    override val devInstapayLabel = "رابط دعم InstaPay"
    override val messageDeveloperInApp = "إرسال بلاغ أو رسالة للمطور"
    override val openDeveloperInbox = "صندوق رسائل المطور (لوحة التحكم)"
    override val editDeveloperStore = "تعديل بيانات المتجر وحسابات المطور"
    override val reportBugCta = "إبلاغ عن باج أو مشكلة لعبة"
    override val supportTicketsTitle = "محادثاتي مع المطور"
    override val newTicketTitle = "رسالة جديدة للمطور"
    override val developerInboxTitle = "صندوق وارد المطور الرسمي"
    override val developerInboxSubtitle = "جميع بلاغات الباجات ومشاكل الألعاب ورسائل المتجر من المستخدمين"
    override val ticketCategoryBug = "بلاغ باج"
    override val ticketCategoryGame = "مشكلة لعبة"
    override val ticketCategoryStore = "استفسار متجر"
    override val ticketCategoryGeneral = "رسالة عامة"
    override val ticketSubjectHint = "عنوان المشكلة أو الموضوع"
    override val ticketGameHint = "اسم اللعبة (اختياري)"
    override val ticketMessageHint = "اكتب تفاصيل الباج أو رسالتك للمطور..."
    override val sendTicketBtn = "إرسال للمطور"
    override val sendViaWhatsappToo = "إرسال أيضاً عبر واتساب"
    override val replyHint = "اكتب ردك هنا..."
    override val sendReply = "إرسال"
    override val markResolved = "تم الحل"
    override val reopenTicket = "إعادة فتح"
    override val statusOpen = "مفتوحة"
    override val statusInProgress = "قيد المتابعة"
    override val statusResolved = "تم الحل"
    override val noTicketsYet = "لا توجد رسائل بعد. تواصل مع المطور لأي باج أو استفسار!"
    override val settingsTitle = "الحساب والإعدادات"
    override val languageSection = "لغة التطبيق"
    override val creatorRegionSection = "صناع المحتوى المفضلون"
    override val accountRoleDeveloper = "حساب المطور الرسمي"
    override val accountRoleGamer = "عضو لاعب"
    override val signOutLabel = "تسجيل الخروج"
    override val openBtn = "فتح"
    override val darkModeLabel = "الوضع الليلي"
    override val lightModeLabel = "الوضع النهاري"
    override val appearanceSection = "المظهر والوضع"
    override val switchLanguageBtn = "التبديل إلى English"
    override val editAccountTitle = "تعديل بيانات الحساب"
    override val displayNameLabel = "الاسم الظاهر"
    override val saveChangesBtn = "حفظ التعديلات"
    override val savedSuccessMsg = "تم حفظ التعديلات بنجاح"
    override val rawWelcomeTitle = "مرحباً بك في زافيو"
    override val rawWelcomeSubtitle = "دليلك الذكي للألعاب العالمية، توافق جهازك، صناع المحتوى، ومجتمع اللاعبين"
    override val rawWelcomeGetStarted = "ابدأ الآن"
    override val rawWelcomeSignIn = "تسجيل الدخول مباشرة"
    override val chooseDownloadSource = "اختر منصة التحميل الرسمية"
    override val creatorWatchYoutube = "يوتيوب"
    override val communityTitle = "مجتمع زافيو"
    override val communitySubtitle = "شارك تقييماتك، خططك، ومراجعاتك مع اللاعبين"
    override val createPostBtn = "مشاركة جديدة"
    override val postHint = "شارك رأيك في لعبة أو نصيحة احترافية..."
    override val pickGameOptional = "ربط بلعبة (اختياري)"
    override val noPostsTitle = "لا توجد منشورات بعد"
    override val noPostsSubtitle = "كن أول من يشارك مراجعة أو نصيحة في مجتمع زافيو!"
    override val commentsTitle = "التعليقات"
    override val commentHint = "أضف تعليقاً..."
    override val topicAll = "الكل"
    override val topicReview = "مراجعة"
    override val topicTips = "نصائح"
    override val topicSquad = "تكوين فريق"
    override val topicHighlight = "لقطات"
    override val publishPostBtn = "نشر في المجتمع"
    override val infiniteLoadingMore = "جارٍ تجهيز تصنيفات جديدة..."
    override val moreCategoryGamesTitle = "استكشافات جديدة"
    override val termsCheckboxPrefix = "أوافق على "
    override val termsLinkText = "شروط الاستخدام"
    override val privacyCheckboxPrefix = "أوافق على "
    override val privacyLinkText = "سياسة الخصوصية"
    override val agreeTermsWarning = "يرجى الموافقة على شروط الاستخدام وسياسة الخصوصية للمتابعة"
    override val termsModalBody = "باستخدام تطبيق زافيو (ZAVIO)، فإنك توافق على استخدام بيانات الألعاب والروابط الرسمية للأغراض الشخصية والمجتمعية بشكل قانوني ومسؤول، وعدم مشاركة حسابات مخالفة أو محتوى مسيء داخل المجتمع."
    override val privacyModalBody = "يحترم زافيو خصوصيتك: يتم حفظ تفضيلاتك وألعابك المفضلة بأمان في حسابك، ولا يشارك التطبيق بياناتك الشخصية مع أطراف خارجية. الفحص التقني للجهاز يتم محلياً على هاتفك فقط."
    override val closeLabel = "إغلاق"
    override val communitySectionPlayers = "اللاعبين"
    override val communitySectionAdmin = "الإدارة"
    override val communitySectionAccounts = "الحسابات"
    override val playerPostsEmptyTitle = "لا توجد منشورات بعد"
    override val playerPostsEmptySubtitle = "شارك لقطاتك أو رأيك أو ابحث عن فريق لعب مع مجتمع زافيو."
    override val adminPostsEmptyTitle = "لا توجد منشورات إدارة حالياً"
    override val adminPostsEmptySubtitle = "تابع أحدث الأخبار والإعلانات الرسمية من مطور التطبيق هنا."
    override val accountListingsEmptyTitle = "لا توجد حسابات معروضة حالياً"
    override val accountListingsEmptySubtitle = "كن أول لاعب يعرض حسابه بأمان مع أيقونة تلقائية ووساطة المطور."
    override val publishPlayerPostBtn = "منشور جديد"
    override val publishAdminPostBtn = "نشر إعلان إداري"
    override val sellAccountBtn = "بيع حساب"
    override val accountGameNameLabel = "اسم اللعبة (إلزامي)"
    override val accountGameNameHint = "اكتب اسم اللعبة (مثال: ببجي موبايل أو Valorant)"
    override val accountPriceLabel = "السعر المطلوب"
    override val accountPriceHint = "مثال: 650 جنيه أو 15$"
    override val accountDetailsLabel = "مواصفات الحساب"
    override val accountDetailsHint = "اكتب تفاصيل السكنات، المستوى، والربط المتاح..."
    override val accountPhotoLabel = "صورة الحساب (إلزامي)"
    override val pickAccountPhotoBtn = "اختيار صورة من المعرض"
    override val resolvingGameIcon = "جارٍ تحديد أيقونة اللعبة بالذكاء الاصطناعي..."
    override val resolvedGameIconBadge = "تم مطابقة الأيقونة تلقائياً"
    override val sellerWhatsappPrivateLabel = "رقم واتساب البائع (سري للمطور فقط)"
    override val sellerWhatsappPrivateHint = "مثال: 01063006506 (لا يظهر للمشترين أبداً)"
    override val sellerFacebookPrivateHint = "رابط فيسبوك للتواصل (اختياري للمطور فقط)"
    override val sellerOtherContactHint = "وسيلة تواصل بديلة (اختياري للمطور فقط)"
    override val sellerPrivatePrivacyNote = "رقم الواتساب وبيانات التواصل محمية ومشفرة: تظهر للمطور الرسمي فقط للوساطة ولا تظهر لأي لاعب آخر."
    override val devOnlyPrivateContactHeader = "بيانات البائع السرية (مرئية للمطور فقط)"
    override val openWhatsappChatBtn = "فتح واتساب البائع"
    override val listingStatusAvailable = "متاح للبيع"
    override val listingStatusInEscrow = "قيد الوساطة"
    override val listingStatusSold = "تم البيع"
    override val markAsSoldBtn = "تحديد كمباع"
    override val markAsAvailableBtn = "إعادة للإتاحة"
    override val startTradeChatBtn = "بدء محادثة شراء"
    override val tradeChatsTitle = "محادثات البيع والوساطة"
    override val tradeChatsSubtitle = "تفاوض آمن مع حجب بيانات التواصل وطلب المطور كوسيط"
    override val noTradeChatsTitle = "لا توجد محادثات صفقات"
    override val noTradeChatsSubtitle = "اضغط على أي حساب معروض لبدء محادثة تفاوض مع البائع."
    override val requestMediatorBtn = "طلب المطور / طلب الوسيط"
    override val mediatorRequestedBadge = "بانتظار دخول الوسيط"
    override val mediatorJoinedBadge = "الوسيط الرسمي متواجد"
    override val mediatorClosedBadge = "انتهت الوساطة"
    override val joinAsMediatorBtn = "انضمام كوسيط"
    override val closeMediationSoldBtn = "إنهاء وإتمام البيع"
    override val closeMediationCancelBtn = "إنهاء وإلغاء الصفقة"
    override val heldPiiMaskedNotice = "معلومات تواصل محجوبة لحين مراجعة الوسيط"
    override val heldPiiDevInspectTitle = "بيانات محجوبة للمراجعة:"
    override val approveHeldPiiBtn = "اعتماد وإظهار للطرفين"
    override val tradeChatInputHint = "اكتب رسالتك داخل المحادثة الآمنة..."
    override val tradeRoleBuyer = "مشتري"
    override val tradeRoleSeller = "بائع"
    override val tradeRoleMediator = "الوسيط الرسمي"
    override val escrowSafetyNotice = "لحماية الطرفين: يُمنع إرسال أرقام هواتف أو روابط خارجية إلا عبر الوسيط الرسمي."
    override val postTitleHint = "عنوان المنشور الإداري (اختياري)"
    override val welcomeHeroPrefix = "مرحباً بك في عالم"
    override val welcomeHeroTagline = "مجتمع الألعاب، متجر الألعاب، ومتجر حسابات في مكان واحد."
    override val welcomeSignInBtn = "تسجيل الدخول"
    override val welcomeFooterPrefix = "بالمتابعة، أنت توافق على "
    override val welcomeFooterConnector = " و"
    override val deletePostLabel = "حذف المنشور"
    override val deleteConfirmTitle = "تأكيد الحذف"
    override val deleteConfirmBody = "هل أنت متأكد من حذف هذا المنشور نهائياً؟"
    override val confirmDeleteBtn = "حذف"
    override val cancelBtn = "إلغاء"
    override val noCommentsYet = "لا توجد تعليقات بعد. كن أول من يعلّق!"
    override val inspectAccountBtn = "عرض التفاصيل"
    override val readMoreLabel = "عرض المزيد"
    override val accountSpecsHeader = "مواصفات الحساب المعروض"
    override val openGamePageBtn = "صفحة اللعبة"
    override val privateContactHint = "بيانات البائع السرية • اضغط للعرض"
    override val tradeChatShortBtn = "شراء / شات"
    override val escrowVerifiedTag = "وساطة آمنة"
    override val addGameBtn = "إضافة لعبة جديدة"
    override val addNewGameTitle = "إضافة لعبة جديدة للمكتبة"
    override val addNewGameSubtitle = "اكتب اسم اللعبة لتوليد صورتها الحقيقية وملفها الكامل بالذكاء الاصطناعي وتفعيل ربطها تلقائياً بالمتجر والمجتمع"
    override val gameTitleFieldLabel = "اسم اللعبة"
    override val gameTitleFieldHint = "مثال: Valorant Mobile أو Black Myth Wukong"
    override val generateWithAiAndArtBtn = "إنشاء البيانات وتوليد الصورة بالـ AI"
    override val generatingGameAndArtProgress = "جارٍ البحث وتوليد صورة اللعبة الحقيقية بالذكاء الاصطناعي..."
    override val aiArtworkGeneratedBadge = "تم توليد صورة اللعبة الحقيقية بالـ AI"
    override val aiArtworkErrorRetry = "تعذر توليد الصورة بالذكاء الاصطناعي. أعد المحاولة"
    override val saveGameToCatalogBtn = "حفظ اللعبة في نظام زافيو"
    override val gameSavedToCatalogMsg = "تمت إضافة اللعبة وربط أيقونتها بالمتجر والمكتبة بنجاح"
    override val autoIconMatchedLabel = "أيقونة اللعبة مرتبطة تلقائياً"
    override val inStockBadge = "متوفر الآن"
    override val outOfStockBadge = "غير متوفر"
    override val tapToToggleStockHint = "اضغط لتبديل حالة التوفر"
    override val devWhatsappValidationError = "يرجى إدخال رقم واتساب صحيح (4 أرقام على الأقل)"
    override val devNameValidationError = "يرجى إدخال اسم المطور"
    override val storeTitleValidationError = "يرجى إدخال اسم المتجر"
    override val listingInquireBtn = "استفسار"
    override val viewFullPhotoDesc = "معاينة الصورة بالحجم الكامل"
    override val storeCatMembership = "عضويات وحزم شهرية"
    override val storeManageSectionsBtn = "أقسام المتجر"
    override val storeManageSectionsTitle = "إدارة وتخصيص أقسام المتجر"
    override val addCustomSectionBtn = "إضافة قسم جديد"
    override val sectionNameArHint = "اسم القسم بالعربية (مثال: عروض VIP)"
    override val sectionNameEnHint = "اسم القسم بالإنجليزية (اختياري)"
    override val storeSelectGameSubtitle = "اضغط على أي لعبة لاستعراض باقاتها وعروضها"
    override val storePackagesCountLabel: (Int) -> String = { count -> "$count باقة" }
    override val storeAddPackageForGameBtn = "إضافة باقة لهذه اللعبة"
    override val storeNoPackagesForGameTitle = "لا توجد باقات مضافة لهذه اللعبة بعد"
    override val storePackagePresetLabel = "القسم أو نوع الباقة"
    override val storeAllGamesSectionTitle = "ألعاب المتجر"
    override val pinPostLabel = "تثبيت المنشور"
    override val unpinPostLabel = "إلغاء التثبيت"
    override val pinnedBadge = "مثبت"
    override val topDiscussedBadge = "الأكثر تفاعلاً"
    override val currencyEgpLabel = "ج.م (جنيه)"
    override val currencyUsdLabel = "$ (دولار)"
    override val myProfileTitle = "ملفي الشخصي"
    override val bioLabel = "نبذة عنك"
    override val bioHint = "اكتب وصفاً قصيراً عنك أو أسلوب لعبك..."
    override val currentlyPlayingTitle = "ألعابي الحالية والمفضلة"
    override val currentlyPlayingEmpty = "أضف الألعاب التي تلعبها الآن من تعديل الحساب"
    override val pickProfilePhotoBtn = "تغيير الصورة"
    override val removePhotoBtn = "إزالة الصورة"
    override val selectPlayingGamesHint = "اختر الألعاب التي تلعبها حالياً (حتى 8 ألعاب)"
    override val savedGamesStatLabel = "المفضلة"
    override val playingGamesStatLabel = "ألعبها الآن"
    override val platformsStatLabel = "المنصات"
    override val readLessLabel = "عرض أقل"
    override val quickEditPostLabel = "تعديل سريع"
    override val quickEditTitle = "تعديل سريع للمنشور"
    override val appInfoSectionTitle = "بيانات التطبيق والحقوق"
    override val appVersionLabel = "إصدار التطبيق"
    override val copyrightNotice = "محمي بموجب حقوق الملكية الفكرية وحقوق المطورين © ZAVIO. جميع الحقوق محفوظة."
    override val aboutAppTitle = "عن تطبيق ZAVIO"
    override val aboutAppSummary = "زافيو (ZAVIO) هو دليلك الذكي الشامل لعالم الألعاب: يجمع بين مكتبة الألعاب والتقييمات، فحص توافق جهازك بالذكاء الاصطناعي، مجتمع اللاعبين ووساطة الحسابات الآمنة، ومتجر الشحن الرسمي في تجربة واحدة متكاملة."
    override val supportDeveloperLabel = "دعم المطور"
    override val playerProfileTitle = "ملف اللاعب"
    override val platformsSectionLabel = "المنصات"
    override val interestsSectionLabel = "الاهتمامات والأصناف"
    override val noPlatformsSelected = "لم يتم اختيار منصات بعد"
    override val noInterestsSelected = "لم يتم اختيار اهتمامات بعد"
}

object EnglishStrings : AppStrings {
    override val isArabic = false
    override val appName = "ZAVIO"
    override val tagline = "Global Gaming Intelligence & AI Discovery"
    override val stepOf: (Int, Int) -> String = { step, total -> "Step $step of $total" }
    override val chooseLanguageTitle = "Welcome to ZAVIO"
    override val chooseLanguageSubtitle = "Choose your interface language and creator region preference"
    override val arabicLabel = "العربية"
    override val englishLabel = "English"
    override val chooseCreatorRegion = "Preferred Content Creators"
    override val regionArab = "Arab Creators"
    override val regionGlobal = "Global Creators"
    override val regionBoth = "Both Arab & Global"
    override val chooseInterestsTitle = "Personalize Your Hub"
    override val chooseInterestsSubtitle = "Pick the platforms and genres you follow closely"
    override val nextStep = "Continue"
    override val backLabel = "Back"
    override val signInTitle = "Secure Sign-In"
    override val signInSubtitle = "Sign in securely with Google to save your favorites, track global releases, and access in-app support."
    override val signInWithGoogle = "Continue with Google"
    override val signingIn = "Verifying your account..."
    override val welcomeGamerTitle = "Welcome, Player!"
    override val welcomeGamerSubtitle = "Your calm, modern global gaming hub with real-time AI chat, charts, and in-app store"
    override val welcomeGamerFeature1 = "Breaking global releases, in-development titles, top-grossing charts & live player stats"
    override val welcomeGamerFeature2 = "Conversational AI chat answers anything about any game worldwide with strategies & creators"
    override val welcomeGamerFeature3 = "Real hardware compatibility check, official store links & direct developer support"
    override val enterAppCta = "Enter ZAVIO"
    override val welcomeDevBadge = "Verified Developer Account"
    override val welcomeDevTitle = "Welcome to Developer Command"
    override val welcomeDevSubtitle = "Your developer portal is active for managing store offers, orders, and direct support."
    override val devStoreTitleLabel = "E-Commerce Store Title"
    override val devStoreSubtitleLabel = "Store Promo Tagline"
    override val devStoreUrlLabel = "Official Store URL"
    override val devWhatsappLabel = "WhatsApp Number (international digits)"
    override val saveAndEnterConsole = "Save & Launch Console"
    override val tabHome = "Home"
    override val tabCharts = "Charts"
    override val tabCommunity = "Community"
    override val tabAiDiscovery = "AI Chat"
    override val tabFavorites = "Favorites"
    override val tabStoreSupport = "Store"
    override val searchPlaceholder = "Search any game worldwide..."
    override val discoverTab = "Discover"
    override val calendarTab = "In Dev"
    override val gamelistTab = "Gamelist"
    override val editorPickChip = "Editors' choice"
    override val gameOfDayBadge = "Game of the Day"
    override val viewBtn = "View"
    override val downloadBtn = "Download"
    override val alsoAvailableOn = "Also available on"
    override val wishlistBtn = "Favorite"
    override val ratingsReviewsTitle = "Ratings & Reviews"
    override val playersAreSaying = "Players are saying..."
    override val shareGameLabel = "Share Game"
    override val favoritesEmptyTitle = "No Favorites Yet"
    override val favoritesEmptySubtitle = "Tap Favorite inside any game page to save it here for instant access."
    override val removeFromFavorites = "Remove"
    override val filterOnDevice = "On My Device"
    override val playBtn = "Play"
    override val verifiedFactBadge = "Verified Store & Publisher Data"
    override val searchCategoriesTitle = "Browse Categories"
    override val emptyFilterTitle = "No Matching Games Found"
    override val emptyFilterSubtitle = "Reset the active filter or ask ZAVIO to research any game worldwide."
    override val resetFilterBtn = "Show All Games"
    override val gamesForYouTitle = "Games for You"
    override val aiChatWelcome = "Hey gamer! Ask me anything about any game worldwide—strategies, active players, revenue, specs, or recommendations—and I will reply right here."
    override val aiChatHint = "Ask AI about any game..."
    override val aiBuildCardBtn = "Profile & Phone Plan"
    override val aiViewCardBtn = "Open Game Dossier"
    override val inAppStoreTitle = "Store"
    override val inAppStoreSubtitle = "Direct top-ups, clubs, gift cards & verified accounts"
    override val addStoreOffer = "Add Store Offer"
    override val storeCatTopUp = "Top-Up"
    override val storeCatClub = "Clubs & Passes"
    override val storeCatAccount = "Account"
    override val storeCatGiftCard = "Gift Card"
    override val storeCatService = "Service"
    override val ownerChatChip = "Chat with Owner"
    override val rechargeGamesHeader = "Top-Up Games"
    override val useSavedRechargePrompt = "Use saved recharge details for this game?"
    override val useSavedBtn = "Use Saved"
    override val savedRechargeBadge = "Saved"
    override val msgDeveloperAction = "Message Developer"
    override val verifyDevAccessBtn = "Verify Developer Access"
    override val storeOfferTitleHint = "Offer title (e.g. 1800 UC PUBG or TH16 Max Account)"
    override val storeOfferPriceHint = "Price (e.g. $12 / 450 EGP)"
    override val storeOfferDescHint = "Details or account specs"
    override val storeOfferProviderHint = "Link type if any (Google / Facebook / Email)"
    override val orderNowBtn = "Order Now"
    override val enterPlayerIdHint = "Enter your Player ID or order details"
    override val submitOrderBtn = "Confirm & Open Order Chat"
    override val noStoreOffersYet = "No store offers listed yet. Check back soon!"
    override val attachImage = "Send Photo"
    override val shareGameApp = "Share Game / App"
    override val addEncryptedAccount = "Send Encrypted Account"
    override val accountVaultTitle = "Encrypted Account Vault"
    override val accountProviderLabel = "Account Type"
    override val accountEmailOrPhone = "Email, Phone, or Username"
    override val accountPassword = "Password"
    override val accountNotesHint = "Extra notes (optional)"
    override val unlockCodeLabel = "Unlock Code"
    override val generateCode = "Generate"
    override val sendEncryptedAccountBtn = "Encrypt & Send Vault"
    override val unlockAccountBtn = "Unlock with Code"
    override val enterUnlockCodeHint = "Enter seller unlock code"
    override val invalidUnlockCode = "Incorrect unlock code. Please check and try again."
    override val copiedToClipboard = "Copied to clipboard"
    override val openSharedGameBtn = "Open Game"
    override val homeTitle = "ZAVIO"
    override val featuredEditorPick = "EDITOR'S CHOICE"
    override val exploreDossier = "Explore Dossier"
    override val installedOnDeviceHeader = "Installed on Your Device"
    override val installedBadge = "Installed"
    override val tapForStrategies = "Tap for pro strategies & tips"
    override val filterAll = "All"
    override val filterNewReleases = "New Releases"
    override val filterInDevelopment = "In Dev"
    override val filterAndroid = "Android"
    override val filterIos = "iOS"
    override val filterPc = "PC"
    override val filterConsole = "Console"
    override val worldNewsTitle = "Global Gaming News"
    override val exploreCatalogTitle = "Featured Games Library"
    override val storeAdBannerTitle = "Official E-Commerce Store"
    override val storeAdBannerSubtitle = "Shop pro gaming gear & cards or message the developer directly on WhatsApp or In-App Chat"
    override val openStoreAndChat = "Open Store & Support"
    override val chartsTitle = "Top Grossing & Active"
    override val chartsSubtitle = "Live player counts, estimated revenue & industry achievements"
    override val activePlayersLabel = "Active Players"
    override val revenueLabel = "Est. Revenue"
    override val ratingLabel = "Rating"
    override val releaseYearLabel = "Released"
    override val aiDiscoveryTitle = "AI Game Discovery"
    override val aiDiscoverySubtitle = "Search ANY game not listed here and AI will build its complete intelligence page"
    override val aiSearchHint = "Enter any game title (e.g., Elden Ring, Valorant, FIFA...)"
    override val aiSearchButton = "Generate Full Game Page with AI"
    override val aiSearchingProgress = "Researching stats, strategies, creators & timeline..."
    override val aiSavedLibraryTitle = "Your Saved AI Library"
    override val aiSavedEmptyTip = "Search any game above to generate and save its full dossier to your cloud library."
    override val aiCreatedBadge = "AI Generated"
    override val gameDetailOverview = "Live Intelligence & Metrics"
    override val gameJourneyBtn = "Game Journey"
    override val deviceCheckBtn = "Device Check"
    override val officialInstallBtn = "Official Links"
    override val awardsAndRecordsTitle = "Records & Awards"
    override val awardsLabel = "Awards"
    override val worldRecordsLabel = "World Records"
    override val strategiesTitle = "Strategies & Pro Coaching"
    override val installedProTipHeader = "Detected on your phone! Pro strategies unlocked:"
    override val creatorsTitle = "Top Content Creators"
    override val arabCreatorsLabel = "Arab Creators"
    override val globalCreatorsLabel = "Global Creators"
    override val saveToLibrary = "Add to Favorites"
    override val savedInLibrary = "Favorited"
    override val journeyPageTitle = "Game Journey Timeline"
    override val journeyPageSubtitle = "Evolution from launch year to the current era"
    override val deviceCheckTitle = "Device Compatibility Check"
    override val deviceCheckSubtitle = "Real Android hardware scan vs. game requirements"
    override val yourHardwareTitle = "Detected Device Hardware"
    override val compatibilityScoreLabel = "Compatibility"
    override val expectedFpsLabel = "Expected Output"
    override val potentialIssuesLabel = "Potential Bottlenecks"
    override val optimizationTipsLabel = "Optimization Tips"
    override val runAiDeepCheck = "Run AI Deep Hardware Analysis"
    override val runningAiCheck = "Analyzing CPU, RAM & GPU tier..."
    override val installHubTitle = "Official Download Links"
    override val installHubSubtitle = "Trusted official stores and portals only"
    override val googlePlayOfficial = "Google Play Official"
    override val appStoreOfficial = "Apple App Store Official"
    override val altStoresOfficial = "Official Alternative Stores (AppGallery / TapTap)"
    override val officialWebsiteLabel = "Official Developer Website"
    override val openLink = "Open"
    override val storeSupportTitle = "Developer & Store Hub"
    override val visitOfficialStore = "Visit Official Store"
    override val chatOnWhatsapp = "WhatsApp"
    override val facebookLabel = "Facebook"
    override val instagramLabel = "Instagram"
    override val supportViaInstapay = "Support Developer via InstaPay"
    override val developerProfileTitle = "Official App Developer"
    override val developerProfileSubtitle = "Direct contact, official channels, or support app development"
    override val devFacebookLabel = "Facebook Link"
    override val devInstagramLabel = "Instagram Link"
    override val devInstapayLabel = "InstaPay Support Link"
    override val messageDeveloperInApp = "Message Developer / Report Bug"
    override val openDeveloperInbox = "Developer Inbox Console"
    override val editDeveloperStore = "Edit Store & Developer Links"
    override val reportBugCta = "Report Bug or Game Issue"
    override val supportTicketsTitle = "My Developer Chats"
    override val newTicketTitle = "New Message to Developer"
    override val developerInboxTitle = "Official Developer Inbox"
    override val developerInboxSubtitle = "All incoming user bug reports, game issues & store inquiries"
    override val ticketCategoryBug = "Bug Report"
    override val ticketCategoryGame = "Game Issue"
    override val ticketCategoryStore = "Store Inquiry"
    override val ticketCategoryGeneral = "General"
    override val ticketSubjectHint = "Subject or issue summary"
    override val ticketGameHint = "Game title (optional)"
    override val ticketMessageHint = "Describe the bug or your message for the developer..."
    override val sendTicketBtn = "Send to Developer"
    override val sendViaWhatsappToo = "Also Open in WhatsApp"
    override val replyHint = "Write your reply..."
    override val sendReply = "Send"
    override val markResolved = "Mark Resolved"
    override val reopenTicket = "Reopen"
    override val statusOpen = "Open"
    override val statusInProgress = "In Progress"
    override val statusResolved = "Resolved"
    override val noTicketsYet = "No conversations yet. Message the developer about any bug or question!"
    override val settingsTitle = "Profile & Preferences"
    override val languageSection = "App Language"
    override val creatorRegionSection = "Creator Region Focus"
    override val accountRoleDeveloper = "Official Developer"
    override val accountRoleGamer = "Gamer Member"
    override val signOutLabel = "Sign Out"
    override val openBtn = "Open"
    override val darkModeLabel = "Dark Mode"
    override val lightModeLabel = "Light Mode"
    override val appearanceSection = "Appearance & Theme"
    override val switchLanguageBtn = "Switch to العربية"
    override val editAccountTitle = "Edit Account"
    override val displayNameLabel = "Display Name"
    override val saveChangesBtn = "Save Changes"
    override val savedSuccessMsg = "Changes saved successfully"
    override val rawWelcomeTitle = "Welcome to ZAVIO"
    override val rawWelcomeSubtitle = "Your smart hub for global games, hardware checks, top creators & player community"
    override val rawWelcomeGetStarted = "Get Started"
    override val rawWelcomeSignIn = "Sign In Directly"
    override val chooseDownloadSource = "Choose Official Download Source"
    override val creatorWatchYoutube = "YouTube"
    override val communityTitle = "ZAVIO Community"
    override val communitySubtitle = "Share game reviews, pro tips, squad invites & highlights"
    override val createPostBtn = "New Post"
    override val postHint = "Share a game review, strategy, or look for teammates..."
    override val pickGameOptional = "Tag a Game (Optional)"
    override val noPostsTitle = "No Community Posts Yet"
    override val noPostsSubtitle = "Be the first gamer to post a review or pro tip in ZAVIO!"
    override val commentsTitle = "Comments"
    override val commentHint = "Write a comment..."
    override val topicAll = "All"
    override val topicReview = "Review"
    override val topicTips = "Tips"
    override val topicSquad = "Squad"
    override val topicHighlight = "Highlight"
    override val publishPostBtn = "Publish Post"
    override val infiniteLoadingMore = "Generating fresh game shelves..."
    override val moreCategoryGamesTitle = "Fresh Picks"
    override val termsCheckboxPrefix = "I have read and agree to ZAVIO "
    override val termsLinkText = "Terms & Conditions"
    override val privacyCheckboxPrefix = "I have read and agree to ZAVIO "
    override val privacyLinkText = "Privacy Policy"
    override val agreeTermsWarning = "Please agree to the Terms & Conditions and Privacy Policy to continue."
    override val termsModalBody = "By using ZAVIO, you agree to browse official game storefronts, AI intelligence, and community spaces respectfully and responsibly without sharing unauthorized accounts or abusive content."
    override val privacyModalBody = "ZAVIO respects your privacy: your preferences and saved favorites are stored securely with your account, never sold to third parties, and hardware compatibility checks run locally on your device."
    override val closeLabel = "Close"
    override val communitySectionPlayers = "Players"
    override val communitySectionAdmin = "Admin"
    override val communitySectionAccounts = "Accounts"
    override val playerPostsEmptyTitle = "No Player Posts Yet"
    override val playerPostsEmptySubtitle = "Share your gaming moments, tips, or squad invites with the ZAVIO community."
    override val adminPostsEmptyTitle = "No Admin Posts Yet"
    override val adminPostsEmptySubtitle = "Official announcements and guides from the app developer appear here."
    override val accountListingsEmptyTitle = "No Player Accounts Listed"
    override val accountListingsEmptySubtitle = "List your game account safely with AI-matched game icons and official Mediator Escrow."
    override val publishPlayerPostBtn = "New Post"
    override val publishAdminPostBtn = "Publish Admin Post"
    override val sellAccountBtn = "Sell Account"
    override val accountGameNameLabel = "Game Name (Required)"
    override val accountGameNameHint = "Type the game title (e.g. PUBG Mobile or Valorant)"
    override val accountPriceLabel = "Asking Price"
    override val accountPriceHint = "e.g. $20 or 650 EGP"
    override val accountDetailsLabel = "Account Details"
    override val accountDetailsHint = "Describe skins, rank, level, and link type..."
    override val accountPhotoLabel = "Account Screenshot (Required)"
    override val pickAccountPhotoBtn = "Pick Screenshot"
    override val resolvingGameIcon = "Matching official game icon with AI..."
    override val resolvedGameIconBadge = "Game icon matched automatically"
    override val sellerWhatsappPrivateLabel = "Seller WhatsApp (Private to Developer Only)"
    override val sellerWhatsappPrivateHint = "e.g. 01063006506 (never visible to buyers)"
    override val sellerFacebookPrivateHint = "Facebook link (optional, developer-only)"
    override val sellerOtherContactHint = "Other contact info (optional, developer-only)"
    override val sellerPrivatePrivacyNote = "Your WhatsApp and contact details are strictly hidden from all players and visible only to the Official Developer."
    override val devOnlyPrivateContactHeader = "Private Seller Contact (Developer Only)"
    override val openWhatsappChatBtn = "Open Seller WhatsApp"
    override val listingStatusAvailable = "Available"
    override val listingStatusInEscrow = "In Escrow"
    override val listingStatusSold = "Sold"
    override val markAsSoldBtn = "Mark Sold"
    override val markAsAvailableBtn = "Mark Available"
    override val startTradeChatBtn = "Start Trade Chat"
    override val tradeChatsTitle = "Trade & Escrow Chats"
    override val tradeChatsSubtitle = "Protected negotiation with automatic PII filter and Developer Mediation"
    override val noTradeChatsTitle = "No Trade Chats Yet"
    override val noTradeChatsSubtitle = "Open any account listing to negotiate safely inside ZAVIO."
    override val requestMediatorBtn = "Request Developer / Mediator"
    override val mediatorRequestedBadge = "Mediator Requested"
    override val mediatorJoinedBadge = "Mediator Joined"
    override val mediatorClosedBadge = "Escrow Closed"
    override val joinAsMediatorBtn = "Join as Mediator"
    override val closeMediationSoldBtn = "Close & Mark Sold"
    override val closeMediationCancelBtn = "Close Without Sale"
    override val heldPiiMaskedNotice = "Contact info hidden pending Mediator review"
    override val heldPiiDevInspectTitle = "Held PII (Mediator View):"
    override val approveHeldPiiBtn = "Approve & Reveal"
    override val tradeChatInputHint = "Write a message in protected trade chat..."
    override val tradeRoleBuyer = "Buyer"
    override val tradeRoleSeller = "Seller"
    override val tradeRoleMediator = "Official Mediator"
    override val escrowSafetyNotice = "For deal safety, phone numbers, emails, and external links are held until the Mediator approves."
    override val postTitleHint = "Admin post headline (optional)"
    override val welcomeHeroPrefix = "Welcome to the world of"
    override val welcomeHeroTagline = "Gaming community, game store, and account marketplace in one place."
    override val welcomeSignInBtn = "Sign In"
    override val welcomeFooterPrefix = "By continuing, you agree to the "
    override val welcomeFooterConnector = " and "
    override val deletePostLabel = "Delete Post"
    override val deleteConfirmTitle = "Confirm Delete"
    override val deleteConfirmBody = "Are you sure you want to permanently delete this post?"
    override val confirmDeleteBtn = "Delete"
    override val cancelBtn = "Cancel"
    override val noCommentsYet = "No comments yet. Be the first to comment!"
    override val inspectAccountBtn = "Inspect"
    override val readMoreLabel = "Read more"
    override val accountSpecsHeader = "Account Specifications"
    override val openGamePageBtn = "Game Page"
    override val privateContactHint = "Protected seller contact • Tap to inspect"
    override val tradeChatShortBtn = "Trade"
    override val escrowVerifiedTag = "Escrow Protected"
    override val addGameBtn = "Add New Game"
    override val addNewGameTitle = "Add New Game to Catalog"
    override val addNewGameSubtitle = "Enter a game name to research its profile, generate real AI game artwork, and auto-link its icon across Store and Community"
    override val gameTitleFieldLabel = "Game Name"
    override val gameTitleFieldHint = "e.g. Valorant Mobile or Black Myth Wukong"
    override val generateWithAiAndArtBtn = "Generate Game Data & Real AI Image"
    override val generatingGameAndArtProgress = "Building dossier & generating real AI game artwork..."
    override val aiArtworkGeneratedBadge = "Real AI artwork generated"
    override val aiArtworkErrorRetry = "Could not generate AI artwork. Please retry"
    override val saveGameToCatalogBtn = "Save Game to ZAVIO System"
    override val gameSavedToCatalogMsg = "Game added & linked to Store and catalog!"
    override val autoIconMatchedLabel = "Game icon linked automatically"
    override val inStockBadge = "In Stock"
    override val outOfStockBadge = "Out of Stock"
    override val tapToToggleStockHint = "Tap badge to toggle stock status"
    override val devWhatsappValidationError = "Please enter a valid WhatsApp number (at least 4 characters)"
    override val devNameValidationError = "Please enter a developer name"
    override val storeTitleValidationError = "Please enter a store title"
    override val listingInquireBtn = "Inquire"
    override val viewFullPhotoDesc = "View full-size photo"
    override val storeCatMembership = "Monthly & Memberships"
    override val storeManageSectionsBtn = "Store Sections"
    override val storeManageSectionsTitle = "Manage & Customize Store Sections"
    override val addCustomSectionBtn = "Add Custom Section"
    override val sectionNameArHint = "Arabic section title (e.g. VIP Deals)"
    override val sectionNameEnHint = "English section title (optional)"
    override val storeSelectGameSubtitle = "Tap any game to browse its packages & offers"
    override val storePackagesCountLabel: (Int) -> String = { count -> if (count == 1) "1 package" else "$count packages" }
    override val storeAddPackageForGameBtn = "Add Package for This Game"
    override val storeNoPackagesForGameTitle = "No packages listed for this game yet"
    override val storePackagePresetLabel = "Package Section / Tier"
    override val storeAllGamesSectionTitle = "Store Games"
    override val pinPostLabel = "Pin Post"
    override val unpinPostLabel = "Unpin Post"
    override val pinnedBadge = "Pinned"
    override val topDiscussedBadge = "Top Discussed"
    override val currencyEgpLabel = "EGP (ج.م)"
    override val currencyUsdLabel = "USD ($)"
    override val myProfileTitle = "My Profile"
    override val bioLabel = "Bio / Description"
    override val bioHint = "Write a short bio about your playstyle or favorite games..."
    override val currentlyPlayingTitle = "Currently Playing & Favorites"
    override val currentlyPlayingEmpty = "Add games you play via Edit Profile"
    override val pickProfilePhotoBtn = "Change Photo"
    override val removePhotoBtn = "Remove Photo"
    override val selectPlayingGamesHint = "Pick games you currently play (up to 8)"
    override val savedGamesStatLabel = "Saved"
    override val playingGamesStatLabel = "Playing"
    override val platformsStatLabel = "Platforms"
    override val readLessLabel = "Show less"
    override val quickEditPostLabel = "Quick Edit"
    override val quickEditTitle = "Quick Edit Post"
    override val appInfoSectionTitle = "App Info & Rights"
    override val appVersionLabel = "App Version"
    override val copyrightNotice = "Protected under Intellectual Property & Developer Rights © ZAVIO. All rights reserved."
    override val aboutAppTitle = "About ZAVIO"
    override val aboutAppSummary = "ZAVIO is your all-in-one intelligent gaming hub combining curated game dossiers, AI device compatibility analysis, a moderated player community & account escrow marketplace, and the official top-up store."
    override val supportDeveloperLabel = "Support Developer"
    override val playerProfileTitle = "Player Profile"
    override val platformsSectionLabel = "Platforms"
    override val interestsSectionLabel = "Interests & Genres"
    override val noPlatformsSelected = "No platforms selected yet"
    override val noInterestsSelected = "No interests selected yet"
}

val LocalAppStrings = compositionLocalOf<AppStrings> { EnglishStrings }
val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }
