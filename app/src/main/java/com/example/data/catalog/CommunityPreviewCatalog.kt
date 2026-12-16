package com.example.data.catalog

import com.example.data.model.CommunityComment
import com.example.data.model.CommunityPost
import com.example.data.model.GameDossier
import com.example.data.model.SellerContactPrivate
import com.google.firebase.Timestamp

/**
 * Built-in test/preview showcase items for the Community screen so all 3 sections
 * (Player Posts, Admin Posts, and Account Listings) can be visually inspected immediately.
 * Every sample item uses the `preview_` ID prefix and stays strictly interactive in-memory
 * without polluting Firestore.
 */
object CommunityPreviewCatalog {

    fun isPreviewId(id: String): Boolean = id.startsWith("preview_")

    fun buildPreviewPosts(
        catalogGames: List<GameDossier>,
        isArabic: Boolean
    ): List<CommunityPost> {
        fun gameFor(id: String): GameDossier? =
            catalogGames.firstOrNull { it.id == id } ?: GlobalGamesCatalog.games.firstOrNull { it.id == id }

        val pubg = gameFor("pubg_mobile")
        val genshin = gameFor("genshin_impact")
        val coc = gameFor("clash_of_clans")
        val valorant = gameFor("valorant_mobile")
        val brawl = gameFor("brawl_stars")

        val nowSec = (System.currentTimeMillis() / 1000L)

        return if (isArabic) {
            listOf(
                // 1) Player Posts (3 varied cards)
                CommunityPost(
                    id = "preview_player_1",
                    postSection = "PLAYER_POST",
                    userId = "preview_user_omar",
                    authorName = "عمر القناص",
                    authorRole = "USER",
                    gameId = pubg?.id ?: "pubg_mobile",
                    gameTitle = pubg?.title ?: "PUBG Mobile",
                    gameIconUrl = pubg?.iconUrl.orEmpty(),
                    title = "مراجعة تحديث 120 فريم + أفضل إعدادات حساسية",
                    topic = "REVIEW",
                    body = "بعد تجربة التحديث الجديد لمدة أسبوع كامل، سلاسة الحركة في المواجهات القريبة فرقت جداً على المعالجات المتوسطة.\n" +
                        "نصيحة مهمة: قلّل حساسية الـ ADS لسكوب 3 و4 بنسبة 8% عشان الثبات في المسافات المتوسطة، واستخدم منظور الشخص الثالث على 84 للحصول على زاوية رؤية أوسع.\n" +
                        "كمان وضع الفريمات المستقر بيقلل السخونة بشكل واضح لو فعلت توفير الطاقة الذكي داخل اللعبة.",
                    likesCount = 19L,
                    commentsCount = 4L,
                    createdAt = Timestamp(nowSec - 1800, 0),
                    updatedAt = Timestamp(nowSec - 1800, 0)
                ),
                CommunityPost(
                    id = "preview_player_2",
                    postSection = "PLAYER_POST",
                    userId = "preview_user_sara",
                    authorName = "سارة جيمر",
                    authorRole = "USER",
                    gameId = genshin?.id ?: "genshin_impact",
                    gameTitle = genshin?.title ?: "Genshin Impact",
                    gameIconUrl = genshin?.iconUrl.orEmpty(),
                    title = "دليل بناء فريق التفاعلات بأقل تكلفة",
                    topic = "TIPS",
                    body = "لو لسه بتجمع موارد ومش معاك شخصيات 5 نجوم كتير، تقدر تعتمد على تفاعل Hyperbloom مع شخصية 4 نجوم مجانية، الأداء في الـ Abyss ممتاز وبيوفر عليك الـ Primogems.",
                    likesCount = 12L,
                    commentsCount = 2L,
                    createdAt = Timestamp(nowSec - 5400, 0),
                    updatedAt = Timestamp(nowSec - 5400, 0)
                ),
                CommunityPost(
                    id = "preview_player_3",
                    postSection = "PLAYER_POST",
                    userId = "preview_user_karim",
                    authorName = "كريم تكتيك",
                    authorRole = "USER",
                    gameId = valorant?.id ?: "valorant_mobile",
                    gameTitle = valorant?.title ?: "Valorant Mobile",
                    gameIconUrl = valorant?.iconUrl.orEmpty(),
                    title = "مطلوب سكواد مرتب للعب التنافسي بالليل",
                    topic = "SQUAD",
                    body = "بنلعب يومياً الساعة 10 مساءً بتوقيت القاهرة. محتاجين لاعب Sentinel ولاعب Smoke للتنسيق بالمايك والصعود للرانك الأعلى.",
                    likesCount = 7L,
                    commentsCount = 1L,
                    createdAt = Timestamp(nowSec - 9600, 0),
                    updatedAt = Timestamp(nowSec - 9600, 0)
                ),

                // 2) Admin / Developer Posts (2 varied official cards)
                CommunityPost(
                    id = "preview_admin_1",
                    postSection = "ADMIN_POST",
                    userId = "preview_dev_official",
                    authorName = "عبد الله مصطفى • ZAVIO",
                    authorRole = "DEVELOPER",
                    gameId = pubg?.id ?: "pubg_mobile",
                    gameTitle = pubg?.title ?: "PUBG Mobile",
                    gameIconUrl = pubg?.iconUrl.orEmpty(),
                    title = "إعلان رسمي: تفعيل نظام الوساطة الموثق وتحديث الواجهة",
                    topic = "ANNOUNCEMENT",
                    body = "أهلاً بكل لاعبي ZAVIO! تم تفعيل الشريط الزجاجي التفاعلي مع نظام الوساطة المحمي داخل سوق الحسابات لحماية البائع والمشتري في كل صفقة.\n" +
                        "تأكد دائماً من طلب تدخل الوسيط الرسمي داخل الدردشة قبل مشاركة أي بيانات.",
                    pinned = true,
                    likesCount = 36L,
                    commentsCount = 6L,
                    createdAt = Timestamp(nowSec - 1200, 0),
                    updatedAt = Timestamp(nowSec - 1200, 0)
                ),
                CommunityPost(
                    id = "preview_admin_2",
                    postSection = "ADMIN_POST",
                    userId = "preview_dev_official",
                    authorName = "عبد الله مصطفى • ZAVIO",
                    authorRole = "DEVELOPER",
                    gameId = coc?.id ?: "clash_of_clans",
                    gameTitle = coc?.title ?: "Clash of Clans",
                    gameIconUrl = coc?.iconUrl.orEmpty(),
                    title = "دليل الشحن السريع والباقات الرسمية لهذا الأسبوع",
                    topic = "GUIDE",
                    body = "تمت إضافة باقات التذكرة الذهبية والـ Gems في قسم المتجر بتسليم فوري ودعم متابعة مباشر عبر تذاكر الدعم.",
                    pinned = false,
                    likesCount = 21L,
                    commentsCount = 3L,
                    createdAt = Timestamp(nowSec - 7200, 0),
                    updatedAt = Timestamp(nowSec - 7200, 0)
                ),

                // 3) Account Marketplace Listings (3 cards covering AVAILABLE, IN_ESCROW, SOLD)
                CommunityPost(
                    id = "preview_account_1",
                    postSection = "ACCOUNT_LISTING",
                    userId = "preview_seller_1",
                    authorName = "يوسف الموثق",
                    authorRole = "USER",
                    gameId = pubg?.id ?: "pubg_mobile",
                    gameTitle = pubg?.title ?: "PUBG Mobile",
                    gameIconUrl = pubg?.iconUrl.orEmpty(),
                    title = "حساب كونكر لفل 78 + 4 أسلحة مطورة",
                    topic = "ACCOUNT_SALE",
                    body = "ربط إيميل أساسي نظيف قابل للتغيير بالكامل، M4 الثلجي لفل 5 + بدلة ميثيك + 140 سكن، التسليم عن طريق وسيط ZAVIO الرسمي فقط.",
                    priceText = "1,450 EGP",
                    listingStatus = "AVAILABLE",
                    likesCount = 15L,
                    commentsCount = 3L,
                    createdAt = Timestamp(nowSec - 2100, 0),
                    updatedAt = Timestamp(nowSec - 2100, 0)
                ),
                CommunityPost(
                    id = "preview_account_2",
                    postSection = "ACCOUNT_LISTING",
                    userId = "preview_seller_2",
                    authorName = "زياد ستور",
                    authorRole = "USER",
                    gameId = coc?.id ?: "clash_of_clans",
                    gameTitle = coc?.title ?: "Clash of Clans",
                    gameIconUrl = coc?.iconUrl.orEmpty(),
                    title = "تاون هول 15 شبه ماكس + 6 عمال",
                    topic = "ACCOUNT_SALE",
                    body = "أبطال مستوى عالي جداً، دفاعات وسور ماكس، مربوط Supercell ID جاهز للنقل الفوري مع حماية الوساطة.",
                    priceText = "920 EGP",
                    listingStatus = "IN_ESCROW",
                    likesCount = 9L,
                    commentsCount = 2L,
                    createdAt = Timestamp(nowSec - 4800, 0),
                    updatedAt = Timestamp(nowSec - 4800, 0)
                ),
                CommunityPost(
                    id = "preview_account_3",
                    postSection = "ACCOUNT_LISTING",
                    userId = "preview_seller_3",
                    authorName = "مروان برو",
                    authorRole = "USER",
                    gameId = brawl?.id ?: "brawl_stars",
                    gameTitle = brawl?.title ?: "Brawl Stars",
                    gameIconUrl = brawl?.iconUrl.orEmpty(),
                    title = "حساب 52,000 كأس + 78 براولر ماكس",
                    topic = "ACCOUNT_SALE",
                    body = "سكنات حصرية ومواسم قديمة كاملة. تمت الصفقة بنجاح عبر وسيط ZAVIO.",
                    priceText = "780 EGP",
                    listingStatus = "SOLD",
                    likesCount = 24L,
                    commentsCount = 5L,
                    createdAt = Timestamp(nowSec - 11000, 0),
                    updatedAt = Timestamp(nowSec - 11000, 0)
                )
            )
        } else {
            listOf(
                // 1) Player Posts
                CommunityPost(
                    id = "preview_player_1",
                    postSection = "PLAYER_POST",
                    userId = "preview_user_omar",
                    authorName = "OmarSniper",
                    authorRole = "USER",
                    gameId = pubg?.id ?: "pubg_mobile",
                    gameTitle = pubg?.title ?: "PUBG Mobile",
                    gameIconUrl = pubg?.iconUrl.orEmpty(),
                    title = "120 FPS Update Review + Sensitivity Setup",
                    topic = "REVIEW",
                    body = "After a full week testing the latest update, close-range tracking feels much smoother on mid-tier chipsets.\n" +
                        "Pro tip: trim your 3x and 4x ADS sensitivity by 8% for rock-solid mid-range sprays and keep TPP FOV at 84.\n" +
                        "Thermal throttling also drops noticeably with balanced frame pacing enabled.",
                    likesCount = 19L,
                    commentsCount = 4L,
                    createdAt = Timestamp(nowSec - 1800, 0),
                    updatedAt = Timestamp(nowSec - 1800, 0)
                ),
                CommunityPost(
                    id = "preview_player_2",
                    postSection = "PLAYER_POST",
                    userId = "preview_user_sara",
                    authorName = "SaraPlays",
                    authorRole = "USER",
                    gameId = genshin?.id ?: "genshin_impact",
                    gameTitle = genshin?.title ?: "Genshin Impact",
                    gameIconUrl = genshin?.iconUrl.orEmpty(),
                    title = "F2P Hyperbloom Team Clear Guide",
                    topic = "TIPS",
                    body = "If you are saving Primogems, a 4-star Hyperbloom core clears Floor 12 cleanly with minimal resin investment.",
                    likesCount = 12L,
                    commentsCount = 2L,
                    createdAt = Timestamp(nowSec - 5400, 0),
                    updatedAt = Timestamp(nowSec - 5400, 0)
                ),
                CommunityPost(
                    id = "preview_player_3",
                    postSection = "PLAYER_POST",
                    userId = "preview_user_karim",
                    authorName = "KarimTactics",
                    authorRole = "USER",
                    gameId = valorant?.id ?: "valorant_mobile",
                    gameTitle = valorant?.title ?: "Valorant Mobile",
                    gameIconUrl = valorant?.iconUrl.orEmpty(),
                    title = "LFG Ranked Squad for Night Sessions",
                    topic = "SQUAD",
                    body = "Running daily comp lobbies at 10 PM. Looking for a solid Sentinel and Controller main with comms.",
                    likesCount = 7L,
                    commentsCount = 1L,
                    createdAt = Timestamp(nowSec - 9600, 0),
                    updatedAt = Timestamp(nowSec - 9600, 0)
                ),

                // 2) Admin / Developer Posts
                CommunityPost(
                    id = "preview_admin_1",
                    postSection = "ADMIN_POST",
                    userId = "preview_dev_official",
                    authorName = "Abdullah Mustafa • ZAVIO",
                    authorRole = "DEVELOPER",
                    gameId = pubg?.id ?: "pubg_mobile",
                    gameTitle = pubg?.title ?: "PUBG Mobile",
                    gameIconUrl = pubg?.iconUrl.orEmpty(),
                    title = "Official Update: Escrow Protection & Liquid Glass UI",
                    topic = "ANNOUNCEMENT",
                    body = "Welcome ZAVIO players! Protected account escrow mediation and our compact liquid-glass navigation bar are now live.\n" +
                        "Always request the official mediator inside trade chat before sharing credentials.",
                    pinned = true,
                    likesCount = 36L,
                    commentsCount = 6L,
                    createdAt = Timestamp(nowSec - 1200, 0),
                    updatedAt = Timestamp(nowSec - 1200, 0)
                ),
                CommunityPost(
                    id = "preview_admin_2",
                    postSection = "ADMIN_POST",
                    userId = "preview_dev_official",
                    authorName = "Abdullah Mustafa • ZAVIO",
                    authorRole = "DEVELOPER",
                    gameId = coc?.id ?: "clash_of_clans",
                    gameTitle = coc?.title ?: "Clash of Clans",
                    gameIconUrl = coc?.iconUrl.orEmpty(),
                    title = "Weekly Store Recharge & Gold Pass Guide",
                    topic = "GUIDE",
                    body = "Fresh instant top-up packs and Gold Passes are now available in the Store tab with live order ticket tracking.",
                    pinned = false,
                    likesCount = 21L,
                    commentsCount = 3L,
                    createdAt = Timestamp(nowSec - 7200, 0),
                    updatedAt = Timestamp(nowSec - 7200, 0)
                ),

                // 3) Account Marketplace Listings
                CommunityPost(
                    id = "preview_account_1",
                    postSection = "ACCOUNT_LISTING",
                    userId = "preview_seller_1",
                    authorName = "YoussefVerified",
                    authorRole = "USER",
                    gameId = pubg?.id ?: "pubg_mobile",
                    gameTitle = pubg?.title ?: "PUBG Mobile",
                    gameIconUrl = pubg?.iconUrl.orEmpty(),
                    title = "Conqueror Lv.78 + 4 Upgradeable Guns",
                    topic = "ACCOUNT_SALE",
                    body = "Clean single-mail bind ready for full transfer, Glacier M416 Lv.5 + Mythic outfits. Official ZAVIO Escrow only.",
                    priceText = "$29",
                    listingStatus = "AVAILABLE",
                    likesCount = 15L,
                    commentsCount = 3L,
                    createdAt = Timestamp(nowSec - 2100, 0),
                    updatedAt = Timestamp(nowSec - 2100, 0)
                ),
                CommunityPost(
                    id = "preview_account_2",
                    postSection = "ACCOUNT_LISTING",
                    userId = "preview_seller_2",
                    authorName = "ZiadMarket",
                    authorRole = "USER",
                    gameId = coc?.id ?: "clash_of_clans",
                    gameTitle = coc?.title ?: "Clash of Clans",
                    gameIconUrl = coc?.iconUrl.orEmpty(),
                    title = "TH15 Near Max + 6 Builders",
                    topic = "ACCOUNT_SALE",
                    body = "High-level heroes, maxed walls and defenses, clean Supercell ID transfer protected by Escrow.",
                    priceText = "$19",
                    listingStatus = "IN_ESCROW",
                    likesCount = 9L,
                    commentsCount = 2L,
                    createdAt = Timestamp(nowSec - 4800, 0),
                    updatedAt = Timestamp(nowSec - 4800, 0)
                ),
                CommunityPost(
                    id = "preview_account_3",
                    postSection = "ACCOUNT_LISTING",
                    userId = "preview_seller_3",
                    authorName = "MarwanPro",
                    authorRole = "USER",
                    gameId = brawl?.id ?: "brawl_stars",
                    gameTitle = brawl?.title ?: "Brawl Stars",
                    gameIconUrl = brawl?.iconUrl.orEmpty(),
                    title = "52,000 Trophies + 78 Max Brawlers",
                    topic = "ACCOUNT_SALE",
                    body = "Exclusive seasonal skins unlocked. Completed safely through ZAVIO Mediator Escrow.",
                    priceText = "$16",
                    listingStatus = "SOLD",
                    likesCount = 24L,
                    commentsCount = 5L,
                    createdAt = Timestamp(nowSec - 11000, 0),
                    updatedAt = Timestamp(nowSec - 11000, 0)
                )
            )
        }
    }

    fun buildPreviewComments(postId: String, isArabic: Boolean): List<CommunityComment> =
        if (isArabic) {
            listOf(
                CommunityComment(
                    id = "${postId}_c1",
                    userId = "preview_dev_official",
                    authorName = "عبد الله مصطفى • ZAVIO",
                    authorRole = "DEVELOPER",
                    body = "تصميم البطاقة وتنسيق التفاعل يظهر هنا مباشرة للمعاينة والتجربة."
                ),
                CommunityComment(
                    id = "${postId}_c2",
                    userId = "preview_user_tariq",
                    authorName = "طارق الجيمر",
                    authorRole = "USER",
                    body = "تجربة ممتازة وتنسيق واضح جداً!"
                )
            )
        } else {
            listOf(
                CommunityComment(
                    id = "${postId}_c1",
                    userId = "preview_dev_official",
                    authorName = "Abdullah Mustafa • ZAVIO",
                    authorRole = "DEVELOPER",
                    body = "Sample preview comment thread so you can inspect the card & sheet layout."
                ),
                CommunityComment(
                    id = "${postId}_c2",
                    userId = "preview_user_tariq",
                    authorName = "TariqGamer",
                    authorRole = "USER",
                    body = "Super clean layout and spacing!"
                )
            )
        }

    fun samplePrivateContact(post: CommunityPost): SellerContactPrivate = SellerContactPrivate(
        id = post.id,
        sellerUid = post.userId,
        whatsappNumber = "+20 100 000 0000 (Preview)",
        facebookUrl = "https://zavio.preview/seller",
        otherContact = "Mediator Escrow Preview"
    )
}
