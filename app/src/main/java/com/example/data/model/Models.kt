package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object DeveloperDefaults {
    const val DEVELOPER_NAME = "Abdullah Mustafa"
    const val STORE_TITLE = "Alord Store"
    const val STORE_SUBTITLE = "In-App Game Top-Ups, Gift Cards & Verified Accounts"
    const val STORE_URL = "https://www.instagram.com/alord_store0?knvt=bnAzc2NyNXpleGN0"
    const val WHATSAPP_URL = "https://wa.me/201063006506"
    const val WHATSAPP_NUMBER = "201063006506"
    const val FACEBOOK_URL = "https://www.facebook.com/share/p/1U38UkuyTM/"
    const val INSTAGRAM_URL = "https://www.instagram.com/alord_store0?knvt=bnAzc2NyNXpleGN0"
    const val TIKTOK_URL = "https://www.tiktok.com/"
    const val TWITTER_URL = "https://x.com/"
    const val INSTAPAY_URL = "https://ipn.eg/S/abdullahmustafasaab/instapay/3rCqDi"
    const val CURRENT_CLAIM_EPOCH = 6L

    val VERIFIED_DEVELOPER_EMAILS = setOf(
        "34353ygydk@gmail.com",
        "abdullahmustafasaab@gmail.com"
    )
}

fun isAuthorizedDeveloperEmail(
    email: String?,
    isEmailVerified: Boolean,
    configDeveloperEmail: String? = null,
    authorizedEmails: List<String> = emptyList()
): Boolean {
    val normalized = email?.trim()?.lowercase().orEmpty()
    if (normalized.isEmpty()) return false
    if (isEmailVerified && normalized in DeveloperDefaults.VERIFIED_DEVELOPER_EMAILS) return true
    val configured = configDeveloperEmail?.trim()?.lowercase().orEmpty()
    if (isEmailVerified && configured.isNotEmpty() && normalized == configured) return true
    return isEmailVerified && authorizedEmails.any { it.trim().lowercase() == normalized }
}

fun DeveloperConfig?.resolvedDeveloperName(isArabic: Boolean = false): String {
    val raw = this?.developerName?.takeIf { it.isNotBlank() && it != "Official Developer" }
        ?: DeveloperDefaults.DEVELOPER_NAME
    return if (isArabic && raw == DeveloperDefaults.DEVELOPER_NAME) "عبد الله مصطفى" else raw
}

fun DeveloperConfig?.resolvedStoreTitle(): String =
    this?.storeTitle?.takeIf { it.isNotBlank() && it != "GamePulse Official Store" } ?: DeveloperDefaults.STORE_TITLE

fun DeveloperConfig?.resolvedStoreSubtitle(): String =
    this?.storeSubtitle?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.STORE_SUBTITLE

fun DeveloperConfig?.resolvedStoreUrl(): String =
    this?.storeUrl?.takeIf { it.isNotBlank() && it != "https://store.gamepulse.app" } ?: DeveloperDefaults.STORE_URL

fun DeveloperConfig?.resolvedWhatsappNumber(): String =
    this?.whatsappNumber?.takeIf { it.isNotBlank() && it != "201000000000" } ?: DeveloperDefaults.WHATSAPP_NUMBER

fun DeveloperConfig?.resolvedFacebookUrl(): String =
    this?.facebookUrl?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.FACEBOOK_URL

fun DeveloperConfig?.resolvedInstagramUrl(): String =
    this?.instagramUrl?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.INSTAGRAM_URL

fun DeveloperConfig?.resolvedTiktokUrl(): String =
    this?.tiktokUrl?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.TIKTOK_URL

fun DeveloperConfig?.resolvedTwitterUrl(): String =
    this?.twitterUrl?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.TWITTER_URL

fun DeveloperConfig?.resolvedInstapayUrl(): String =
    this?.instapayUrl?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.INSTAPAY_URL

@Keep
@IgnoreExtraProperties
data class StoreCategorySpec(
    val id: String = "",
    val labelAr: String = "",
    val labelEn: String = ""
)

fun defaultStoreCategorySpecs(): List<StoreCategorySpec> = listOf(
    StoreCategorySpec(id = "TOP_UP", labelAr = "شحن ألعاب", labelEn = "Top-Ups"),
    StoreCategorySpec(id = "MEMBERSHIP", labelAr = "عضويات وحزم شهرية", labelEn = "Monthly & Memberships"),
    StoreCategorySpec(id = "CLUB", labelAr = "بطاقات وأندية", labelEn = "Passes & Clubs"),
    StoreCategorySpec(id = "GAME_ACCOUNT", labelAr = "حسابات", labelEn = "Accounts"),
    StoreCategorySpec(id = "GIFT_CARD", labelAr = "بطاقات رقمية", labelEn = "Gift Cards"),
    StoreCategorySpec(id = "SERVICE", labelAr = "خدمات", labelEn = "Services")
)

fun DeveloperConfig?.resolvedStoreCategories(): List<StoreCategorySpec> {
    val custom = this?.storeCategories
        ?.filter { it.id.isNotBlank() && (it.labelAr.isNotBlank() || it.labelEn.isNotBlank()) }
        .orEmpty()
    if (custom.isEmpty()) return defaultStoreCategorySpecs()
    val merged = LinkedHashMap<String, StoreCategorySpec>()
    custom.forEach { merged[it.id] = it }
    return merged.values.toList()
}

@Keep
@IgnoreExtraProperties
data class StoreCustomGameSpec(
    val title: String = "",
    val iconUrl: String = ""
)

@Keep
@IgnoreExtraProperties
data class StoreGameDiscountSpec(
    val gameTitle: String = "",
    val discountPercent: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class DeveloperConfig(
    @DocumentId val id: String = "",
    val developerUid: String = "",
    val originalDeveloperUid: String = "",
    val authorizedUids: List<String> = emptyList(),
    val authorizedEmails: List<String> = emptyList(),
    val developerEmail: String = "",
    val developerName: String = "",
    val storeTitle: String = "",
    val storeSubtitle: String = "",
    val storeUrl: String = "",
    val whatsappNumber: String = "",
    val facebookUrl: String = "",
    val instagramUrl: String = "",
    val tiktokUrl: String = "",
    val twitterUrl: String = "",
    val instapayUrl: String = "",
    val storeCategories: List<StoreCategorySpec> = emptyList(),
    val storeBannerBase64: String = "",
    val storeBannerVisible: Boolean = true,
    val storeBannerScaleMode: String = "CROP",
    val storeGridColumns: Long = 3L,
    val storeShowPackageBadges: Boolean = true,
    val storeHiddenGames: List<String> = emptyList(),
    val storeFeaturedGames: List<String> = emptyList(),
    val storeCustomGames: List<StoreCustomGameSpec> = emptyList(),
    val storeGameDiscounts: List<StoreGameDiscountSpec> = emptyList(),
    val claimEpoch: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun DeveloperConfig?.isDeveloperUid(uid: String?): Boolean {
    if (this == null || uid.isNullOrBlank()) return false
    return developerUid == uid || originalDeveloperUid == uid || uid in authorizedUids
}

fun DeveloperConfig?.isPrimaryDeveloper(
    uid: String?,
    email: String? = null,
    isEmailVerified: Boolean = false
): Boolean {
    val normalized = email?.trim()?.lowercase().orEmpty()
    if (isEmailVerified && normalized in DeveloperDefaults.VERIFIED_DEVELOPER_EMAILS) return true
    if (this == null || uid.isNullOrBlank()) return false
    val primaryUid = originalDeveloperUid.ifBlank { developerUid }
    return primaryUid == uid
}

fun DeveloperConfig?.discountPercentForGame(
    gameTitle: String,
    matchedGame: GameDossier? = null
): Int {
    val clean = gameTitle.trim()
    if (clean.isEmpty() || this == null) return 0
    val hit = storeGameDiscounts.firstOrNull { spec ->
        val target = spec.gameTitle.trim()
        target.isNotEmpty() && (
            target.equals(clean, ignoreCase = true) ||
                target.contains(clean, ignoreCase = true) ||
                clean.contains(target, ignoreCase = true) ||
                (matchedGame != null && (
                    target.equals(matchedGame.title, ignoreCase = true) ||
                        target.equals(matchedGame.titleAr, ignoreCase = true)
                    ))
            )
    }
    return (hit?.discountPercent ?: 0L).toInt().coerceIn(0, 95)
}

@Keep
@IgnoreExtraProperties
data class StoreItem(
    @DocumentId val id: String = "",
    val developerUid: String = "",
    val title: String = "",
    val gameTitle: String = "",
    val gameIconUrl: String = "",
    val category: String = "TOP_UP", // TOP_UP, MEMBERSHIP, CLUB, GAME_ACCOUNT, GIFT_CARD, SERVICE, or custom section id
    val priceText: String = "",
    val discountPercent: Long = 0L, // Optional per-package discount percentage (0..95)
    val description: String = "",
    val accountProvider: String = "", // Optional label e.g. Google / Facebook / Riot
    val inStock: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun StoreItem.effectiveDiscountPercent(gameDiscountPercent: Int = 0): Int {
    val pkg = discountPercent.toInt().coerceIn(0, 95)
    return if (pkg > 0) pkg else gameDiscountPercent.coerceIn(0, 95)
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val bio: String = "",
    val photoBase64: String = "",
    val profileBannerBase64: String = "",
    val currentlyPlayingGameIds: List<String> = emptyList(),
    val preferredLanguage: String = "en",
    val creatorRegion: String = "both",
    val favoritePlatforms: List<String> = emptyList(),
    val favoriteGenres: List<String> = emptyList(),
    val onboardingCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedGame(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val developer: String = "",
    val genre: String = "",
    val platformsCsv: String = "",
    val releaseYear: Long = 2024L,
    val activePlayersText: String = "",
    val revenueText: String = "",
    val rating: Double = 4.5,
    val summary: String = "",
    val awardsSummary: String = "",
    val recordsSummary: String = "",
    val androidPackage: String = "",
    val playStoreUrl: String = "",
    val appStoreUrl: String = "",
    val officialWebUrl: String = "",
    val altStoreUrl: String = "",
    val iconUrl: String = "",
    val bannerUrl: String = "",
    val appSizeText: String = "",
    val strategies: List<String> = emptyList(),
    val creatorsArab: List<String> = emptyList(),
    val creatorsGlobal: List<String> = emptyList(),
    val journeyMilestones: List<String> = emptyList(),
    val aiGenerated: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportThread(
    @DocumentId val id: String = "",
    val userId: String = "",
    val developerUid: String = "",
    val userName: String = "",
    val category: String = "BUG_REPORT",
    val subject: String = "",
    val gameTitle: String = "",
    val lastMessage: String = "",
    val status: String = "OPEN",
    val unreadByDeveloper: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportMessage(
    @DocumentId val id: String = "",
    val threadOwnerId: String = "",
    val developerUid: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderRole: String = "USER",
    val body: String = "",
    val gameTitle: String = "",
    val messageType: String = "TEXT", // TEXT, IMAGE, APP_SHARE, ACCOUNT_VAULT
    val imageBase64: String = "",
    val sharedAppName: String = "",
    val sharedAppPackage: String = "",
    val sharedAppUrl: String = "",
    val vaultProvider: String = "",
    val vaultCiphertext: String = "",
    val vaultSalt: String = "",
    val vaultIv: String = "",
    val vaultHint: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val postSection: String = "ADMIN_POST", // ADMIN_POST, PLAYER_POST, ACCOUNT_LISTING
    val userId: String = "",
    val authorName: String = "",
    val authorPhotoBase64: String = "",
    val authorRole: String = "USER", // USER, DEVELOPER
    val gameId: String = "",
    val gameTitle: String = "",
    val gameIconUrl: String = "",
    val title: String = "",
    val topic: String = "REVIEW", // ANNOUNCEMENT, GUIDE, REVIEW, ACCOUNT_SALE
    val body: String = "",
    val priceText: String = "",
    val imageBase64: String = "",
    val imagesBase64: List<String> = emptyList(),
    val listingStatus: String = "AVAILABLE", // AVAILABLE, IN_ESCROW, SOLD
    val pinned: Boolean = false,
    val commentsCount: Long = 0L,
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun CommunityPost.resolvedImagesBase64(): List<String> =
    imagesBase64.filter { it.isNotBlank() }.ifEmpty {
        if (imageBase64.isNotBlank()) listOf(imageBase64) else emptyList()
    }.take(3)

@Keep
@IgnoreExtraProperties
data class SellerContactPrivate(
    @DocumentId val id: String = "",
    val sellerUid: String = "",
    val whatsappNumber: String = "",
    val facebookUrl: String = "",
    val otherContact: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityLike(
    @DocumentId val id: String = "",
    val postId: String = "",
    val userId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val userId: String = "",
    val authorName: String = "",
    val authorRole: String = "USER",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TradeChat(
    @DocumentId val id: String = "",
    val listingPostId: String = "",
    val gameTitle: String = "",
    val gameIconUrl: String = "",
    val priceText: String = "",
    val sellerUid: String = "",
    val sellerName: String = "",
    val buyerUid: String = "",
    val buyerName: String = "",
    val mediatorUid: String = "",
    val mediatorStatus: String = "NONE", // NONE, REQUESTED, JOINED, CLOSED
    val lastMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TradeMessage(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val buyerUid: String = "",
    val sellerUid: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderRole: String = "BUYER", // BUYER, SELLER, MEDIATOR
    val body: String = "",
    val messageType: String = "TEXT", // TEXT, SYSTEM
    val containsSensitiveInfo: Boolean = false,
    val piiStatus: String = "NONE", // NONE, HELD_FOR_MEDIATOR, APPROVED_BY_MEDIATOR
    val approvedText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HeldPiiRecord(
    @DocumentId val id: String = "",
    val messageId: String = "",
    val chatId: String = "",
    val senderUid: String = "",
    val buyerUid: String = "",
    val sellerUid: String = "",
    val rawText: String = "",
    val detectedReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class GamePlatform { ANDROID, IOS, PC, CONSOLE }
enum class ReleaseStatus { RELEASED, IN_DEVELOPMENT, NEW_RELEASE }

data class GameDossier(
    val id: String,
    val title: String,
    val titleAr: String,
    val subtitle: String,
    val subtitleAr: String,
    val developer: String,
    val genre: String,
    val genreAr: String,
    val platforms: List<GamePlatform>,
    val releaseStatus: ReleaseStatus,
    val releaseYear: Int,
    val activePlayersText: String,
    val activePlayersAr: String,
    val revenueText: String,
    val revenueAr: String,
    val rating: Double,
    val summary: String,
    val summaryAr: String,
    val awardsSummary: String,
    val awardsSummaryAr: String,
    val recordsSummary: String,
    val recordsSummaryAr: String,
    val androidPackage: String,
    val playStoreUrl: String,
    val appStoreUrl: String,
    val officialWebUrl: String,
    val altStoreUrl: String,
    val iconUrl: String = "",
    val bannerUrl: String = "",
    val appSizeText: String = "",
    val reviewHighlight: String = "",
    val reviewHighlightAr: String = "",
    val strategies: List<String>,
    val strategiesAr: List<String>,
    val creatorsArab: List<String>,
    val creatorsGlobal: List<String>,
    val journeyMilestones: List<String>,
    val journeyMilestonesAr: List<String>,
    val minRamGb: Int = 4,
    val minAndroidSdk: Int = 24,
    val recommendedStorageGb: Int = 4,
    val aiGenerated: Boolean = false,
    val verifiedSource: String = "Official Publisher & Store Registry",
    val verifiedSourceAr: String = "موثق من الناشر والمتاجر الرسمية"
)

data class GameNewsItem(
    val id: String,
    val title: String,
    val titleAr: String,
    val summary: String,
    val summaryAr: String,
    val tag: String,
    val tagAr: String,
    val linkedGameId: String,
    val timeAgo: String,
    val timeAgoAr: String
)

data class DeviceHardwareSpecs(
    val deviceModel: String,
    val manufacturer: String,
    val androidVersion: String,
    val sdkInt: Int,
    val totalRamGb: Double,
    val availableRamGb: Double,
    val cpuCores: Int,
    val primaryAbi: String,
    val freeStorageGb: Double
)

data class CompatibilityReport(
    val scorePercent: Int,
    val verdictTitle: String,
    val expectedPerformance: String,
    val issues: List<String>,
    val tips: List<String>,
    val isAiVerified: Boolean = false
)

fun SavedGame.toGameDossier(): GameDossier {
    val parsedPlatforms = platformsCsv.split(",").mapNotNull { raw ->
        when (raw.trim().uppercase()) {
            "ANDROID" -> GamePlatform.ANDROID
            "IOS" -> GamePlatform.IOS
            "PC" -> GamePlatform.PC
            "CONSOLE" -> GamePlatform.CONSOLE
            else -> null
        }
    }.ifEmpty { listOf(GamePlatform.ANDROID) }

    return GameDossier(
        id = id,
        title = title,
        titleAr = title,
        subtitle = subtitle,
        subtitleAr = subtitle,
        developer = developer,
        genre = genre,
        genreAr = genre,
        platforms = parsedPlatforms,
        releaseStatus = if (releaseYear > 2026) ReleaseStatus.IN_DEVELOPMENT else ReleaseStatus.RELEASED,
        releaseYear = releaseYear.toInt(),
        activePlayersText = activePlayersText,
        activePlayersAr = activePlayersText,
        revenueText = revenueText,
        revenueAr = revenueText,
        rating = rating,
        summary = summary,
        summaryAr = summary,
        awardsSummary = awardsSummary,
        awardsSummaryAr = awardsSummary,
        recordsSummary = recordsSummary,
        recordsSummaryAr = recordsSummary,
        androidPackage = androidPackage,
        playStoreUrl = playStoreUrl,
        appStoreUrl = appStoreUrl,
        officialWebUrl = officialWebUrl,
        altStoreUrl = altStoreUrl,
        iconUrl = iconUrl,
        bannerUrl = bannerUrl,
        appSizeText = appSizeText,
        strategies = strategies,
        strategiesAr = strategies,
        creatorsArab = creatorsArab,
        creatorsGlobal = creatorsGlobal,
        journeyMilestones = journeyMilestones,
        journeyMilestonesAr = journeyMilestones,
        aiGenerated = aiGenerated,
        verifiedSource = if (aiGenerated) "Google Search & Store Verification" else "Official Publisher & Store Registry",
        verifiedSourceAr = if (aiGenerated) "موثق عبر البحث والمتاجر الرسمية" else "موثق من الناشر والمتاجر الرسمية"
    )
}

fun compactGenreLabel(rawGenre: String): String {
    val g = rawGenre.trim().lowercase()
    if (g.isEmpty()) return "ACT"
    return when {
        "action rpg" in g || ("action" in g && "rpg" in g) || "mmorpg" in g -> "ARPG"
        "battle royale" in g || "battle" in g -> "BR"
        "open world" in g -> "OW"
        "metroidvania" in g -> "MV"
        "tactical" in g || "shooter" in g || "fps" in g -> "FPS"
        "moba" in g || "arena" in g -> "MOBA"
        "strategy" in g -> "STR"
        "sandbox" in g -> "SBX"
        "racing" in g -> "RACE"
        "sport" in g || "football" in g || "soccer" in g -> "SPT"
        "survival" in g || "horror" in g -> "SURV"
        "fighting" in g -> "FGT"
        "simulation" in g -> "SIM"
        "adventure" in g -> "ADV"
        "puzzle" in g -> "PZL"
        "card" in g -> "CARD"
        "rpg" in g || "role" in g -> "RPG"
        "action" in g -> "ACT"
        else -> rawGenre.trim().take(10)
    }
}

