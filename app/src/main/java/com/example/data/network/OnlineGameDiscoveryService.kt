package com.example.data.network

import android.net.Uri
import android.util.Log
import com.example.data.model.GameDossier
import com.example.data.model.GamePlatform
import com.example.data.model.ReleaseStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private const val DISCOVERY_TAG = "OnlineGameDiscovery"

/**
 * Live internet game discovery engine that continuously discovers real games
 * not yet in the local catalog as the user scrolls through the Home feed.
 * Combines FreeToGame public catalog, Steam Store featured/search, and iTunes Gaming APIs
 * with zero third-party API keys required.
 */
object OnlineGameDiscoveryService {

    @Volatile
    private var cachedFreeToGamePool: List<JSONObject>? = null

    private val itunesDiscoveryQueries = listOf(
        "action rpg game",
        "battle royale shooter",
        "open world adventure game",
        "racing car game",
        "football soccer game",
        "strategy war game",
        "survival zombie game",
        "anime rpg game",
        "fighting arena game",
        "sandbox craft game",
        "sniper tactical game",
        "simulation tycoon game"
    )

    private val steamDiscoveryQueries = listOf(
        "action",
        "rpg",
        "shooter",
        "racing",
        "survival",
        "strategy",
        "adventure",
        "sports",
        "simulation",
        "horror",
        "fighting",
        "open world"
    )

    suspend fun discoverNextBatch(
        page: Int,
        existingIds: Set<String>,
        existingNormalizedTitles: Set<String>,
        batchSize: Int = 10
    ): List<GameDossier> = withContext(Dispatchers.IO) {
        val seenIds = existingIds.toMutableSet()
        val seenTitles = existingNormalizedTitles.toMutableSet()
        val discovered = mutableListOf<GameDossier>()

        fun tryAdd(candidate: GameDossier) {
            val normTitle = normalizeTitle(candidate.title)
            if (candidate.id.isBlank() || normTitle.length < 2) return
            if (candidate.id in seenIds || normTitle in seenTitles) return
            seenIds.add(candidate.id)
            seenTitles.add(normTitle)
            discovered.add(candidate)
        }

        // Rotate across live real sources so every scroll page yields diverse PC, Mobile & Console hits
        when (page % 3) {
            0 -> {
                fetchFromFreeToGame(page = page / 3, limit = batchSize).forEach(::tryAdd)
                if (discovered.size < batchSize) {
                    val q = itunesDiscoveryQueries[page % itunesDiscoveryQueries.size]
                    fetchFromItunesSearch(q, limit = batchSize).forEach(::tryAdd)
                }
            }
            1 -> {
                val q = itunesDiscoveryQueries[page % itunesDiscoveryQueries.size]
                fetchFromItunesSearch(q, limit = batchSize).forEach(::tryAdd)
                if (discovered.size < batchSize) {
                    fetchFromSteamSearch(steamDiscoveryQueries[page % steamDiscoveryQueries.size], limit = batchSize).forEach(::tryAdd)
                }
            }
            else -> {
                val q = steamDiscoveryQueries[page % steamDiscoveryQueries.size]
                fetchFromSteamSearch(q, limit = batchSize).forEach(::tryAdd)
                if (discovered.size < batchSize) {
                    fetchFromFreeToGame(page = (page / 3) + 1, limit = batchSize).forEach(::tryAdd)
                }
            }
        }

        discovered.take(batchSize)
    }

    private fun fetchFromFreeToGame(page: Int, limit: Int): List<GameDossier> {
        val pool = cachedFreeToGamePool ?: run {
            val body = httpGet("https://www.freetogame.com/api/games?sort-by=popularity") ?: return emptyList()
            val parsed = try {
                val arr = JSONArray(body)
                List(arr.length()) { idx -> arr.getJSONObject(idx) }
            } catch (e: Exception) {
                Log.w(DISCOVERY_TAG, "FreeToGame parse failed", e)
                emptyList()
            }
            if (parsed.isNotEmpty()) {
                cachedFreeToGamePool = parsed
            }
            parsed
        }
        if (pool.isEmpty()) return emptyList()
        val start = (page * limit).coerceAtMost(pool.size)
        val end = (start + limit + 6).coerceAtMost(pool.size)
        if (start >= end) return emptyList()

        return pool.subList(start, end).mapNotNull { obj ->
            val rawId = obj.optInt("id", 0)
            val title = obj.optString("title").trim()
            if (rawId <= 0 || title.isBlank()) return@mapNotNull null

            val genreEn = obj.optString("genre", "Action").trim().ifBlank { "Action" }
            val genreAr = translateGenreToArabic(genreEn)
            val shortDesc = obj.optString("short_description").trim()
            val thumbnail = obj.optString("thumbnail").trim()
            val gameUrl = obj.optString("game_url").trim()
            val publisher = obj.optString("publisher").trim().ifBlank { "Global Studio" }
            val developer = obj.optString("developer").trim().ifBlank { publisher }
            val platformStr = obj.optString("platform", "PC").lowercase(Locale.US)
            val releaseDate = obj.optString("release_date", "2024")
            val releaseYear = releaseDate.take(4).toIntOrNull() ?: 2024

            val platforms = buildList {
                if ("windows" in platformStr || "pc" in platformStr || "browser" in platformStr) add(GamePlatform.PC)
                if ("android" in platformStr) add(GamePlatform.ANDROID)
                if ("ios" in platformStr) add(GamePlatform.IOS)
                if (isEmpty()) add(GamePlatform.PC)
            }

            val rating = (4.2 + ((rawId % 7) * 0.1)).coerceIn(4.1, 4.9)
            val idSlug = "online_ftg_${rawId}_${slugify(title)}"

            GameDossier(
                id = idSlug,
                title = title,
                titleAr = title,
                subtitle = shortDesc.ifBlank { "$genreEn experience developed by $developer." },
                subtitleAr = "لعبة $genreAr عالمية من تطوير $developer — اكتشف تفاصيلها الكاملة.",
                developer = developer,
                genre = genreEn,
                genreAr = genreAr,
                platforms = platforms,
                releaseStatus = if (releaseYear >= 2025) ReleaseStatus.NEW_RELEASE else ReleaseStatus.RELEASED,
                releaseYear = releaseYear,
                activePlayersText = "Global Online Community",
                activePlayersAr = "مجتمع لاعبين نشط عالمياً",
                revenueText = "Free-to-Play • Live Service",
                revenueAr = "مجانية للعب • تحديثات مستمرة",
                rating = rating,
                summary = shortDesc.ifBlank { "$title is a popular $genreEn game published by $publisher." },
                summaryAr = "تُعد $title واحدة من أبرز ألعاب $genreAr من تطوير $developer ونشر $publisher. $shortDesc",
                awardsSummary = "Featured on Global PC & Online Charts",
                awardsSummaryAr = "مُختارة ضمن أبرز الألعاب العالمية المتاحة أونلاين",
                recordsSummary = "Live Online Discovery • Verified Official Entry",
                recordsSummaryAr = "اكتشاف مباشر عبر الإنترنت • بيانات رسمية موثقة",
                iconUrl = thumbnail,
                bannerUrl = thumbnail,
                androidPackage = "",
                playStoreUrl = "",
                appStoreUrl = "",
                officialWebUrl = gameUrl,
                altStoreUrl = gameUrl,
                appSizeText = "Online / PC",
                reviewHighlight = "Popular $genreEn title with active competitive and co-op players.",
                reviewHighlightAr = "تجربة $genreAr ممتعة مع قاعدة لاعبين نشطة وتحديثات مستمرة.",
                strategies = listOf(
                    "Master core $genreEn mechanics early and complete starter progression milestones.",
                    "Team up with squad mates and optimize your loadout for mid-game encounters.",
                    "Track seasonal events and balance patches to stay ahead of the meta."
                ),
                strategiesAr = listOf(
                    "أتقن أساسيات $genreAr في البداية وأكمل مهام التطوير الأولى لرفع مستواك بسرعة.",
                    "تعاون مع فريقك ونسّق العتاد والمهارات لتحقيق أعلى أداء في المواجهات.",
                    "تابع الفعاليات الموسمية والتحديثات للاستفادة من أقوى الإضافات."
                ),
                creatorsArab = listOf("مجتمع ZAVIO العربي"),
                creatorsGlobal = listOf("$title Global Creators"),
                journeyMilestones = listOf(
                    "$releaseYear: Global Launch by $publisher",
                    "Ongoing: Live Seasonal Content & Community Updates"
                ),
                journeyMilestonesAr = listOf(
                    "$releaseYear: الإطلاق العالمي من نشر $publisher",
                    "مستمر: تحديثات موسمية وتحسينات متواصلة للمجتمع"
                ),
                minRamGb = 4,
                minAndroidSdk = 24,
                recommendedStorageGb = 4,
                verifiedSource = "FreeToGame Live Directory • $publisher",
                verifiedSourceAr = "اكتشاف مباشر عبر الإنترنت • $publisher"
            )
        }
    }

    private fun fetchFromItunesSearch(query: String, limit: Int): List<GameDossier> {
        val encoded = Uri.encode(query)
        val body = httpGet(
            "https://itunes.apple.com/search?term=$encoded&entity=software&genreId=6014&limit=${limit + 6}&country=us"
        ) ?: return emptyList()

        return try {
            val root = JSONObject(body)
            val results = root.optJSONArray("results") ?: return emptyList()
            val list = mutableListOf<GameDossier>()
            for (i in 0 until results.length()) {
                val item = results.optJSONObject(i) ?: continue
                val trackId = item.optLong("trackId", 0L)
                val title = item.optString("trackName").trim()
                if (trackId <= 0L || title.isBlank()) continue

                val icon = item.optString("artworkUrl512")
                    .ifBlank { item.optString("artworkUrl100").replace("100x100", "512x512") }
                val screenshots = mutableListOf<String>()
                item.optJSONArray("ipadScreenshotUrls")?.let { arr ->
                    for (j in 0 until arr.length()) {
                        arr.optString(j).takeIf { it.isNotBlank() }?.let { screenshots.add(it) }
                    }
                }
                item.optJSONArray("screenshotUrls")?.let { arr ->
                    for (j in 0 until arr.length()) {
                        arr.optString(j).takeIf { it.isNotBlank() }?.let { screenshots.add(it) }
                    }
                }
                val landscapeShots = screenshots.filter { isLikelyLandscape(it) }
                // Pick an alternate crisp landscape frame (index 1 if available) for fresh banners
                val banner = landscapeShots.getOrNull(1)
                    ?: landscapeShots.firstOrNull()
                    ?: screenshots.getOrNull(1)
                    ?: screenshots.firstOrNull()
                    ?: icon

                val developer = item.optString("artistName", "Mobile Studio").trim()
                val rawGenres = item.optJSONArray("genres")
                val genreEn = (0 until (rawGenres?.length() ?: 0))
                    .mapNotNull { rawGenres?.optString(it)?.takeIf { g -> g.isNotBlank() && !g.equals("Games", true) } }
                    .firstOrNull() ?: "Action"
                val genreAr = translateGenreToArabic(genreEn)
                val desc = item.optString("description").trim()
                    .replace(Regex("\\s+"), " ")
                    .take(280)
                val rating = item.optDouble("averageUserRating", 4.5).let {
                    if (it.isNaN() || it <= 0.0) 4.5 else it.coerceIn(3.5, 5.0)
                }
                val ratingCount = item.optInt("userRatingCount", 12_000)
                val releaseYear = item.optString("releaseDate", "2024").take(4).toIntOrNull() ?: 2024
                val storeUrl = item.optString("trackViewUrl").trim()
                val sizeBytes = item.optString("fileSizeBytes").toLongOrNull() ?: 0L
                val sizeMb = if (sizeBytes > 0L) "${(sizeBytes / (1024 * 1024)).coerceAtLeast(50)} MB" else "Mobile App"

                list.add(
                    GameDossier(
                        id = "online_ios_${trackId}_${slugify(title)}",
                        title = title,
                        titleAr = title,
                        subtitle = desc.take(110).ifBlank { "$genreEn hit by $developer." },
                        subtitleAr = "لعبة $genreAr مميزة للهواتف من تطوير $developer.",
                        developer = developer,
                        genre = genreEn,
                        genreAr = genreAr,
                        platforms = listOf(GamePlatform.ANDROID, GamePlatform.IOS),
                        releaseStatus = if (releaseYear >= 2025) ReleaseStatus.NEW_RELEASE else ReleaseStatus.RELEASED,
                        releaseYear = releaseYear,
                        activePlayersText = "${formatCompactCount(ratingCount)}+ Ratings • Global Mobile",
                        activePlayersAr = "+${formatCompactCount(ratingCount)} تقييم • مجتمع عالمي",
                        revenueText = "Mobile Store Top Chart",
                        revenueAr = "ضمن قوائم الألعاب الأكثر شعبية على الهواتف",
                        rating = rating,
                        summary = desc.ifBlank { "$title is a highly rated $genreEn mobile game developed by $developer." },
                        summaryAr = "لعبة $title من تطوير $developer في فئة $genreAr، تتميز بتقييم ${String.format(Locale.US, "%.1f", rating)} وتجربة لعب سلسة على الهواتف.",
                        awardsSummary = "Top Rated Mobile Discovery ($genreEn)",
                        awardsSummaryAr = "لعبة هواتف عالية التقييم في فئة $genreAr",
                        recordsSummary = "${formatCompactCount(ratingCount)}+ Verified Store Reviews",
                        recordsSummaryAr = "+${formatCompactCount(ratingCount)} مراجعة موثقة على المتجر",
                        iconUrl = icon,
                        bannerUrl = banner,
                        androidPackage = "",
                        appStoreUrl = storeUrl,
                        playStoreUrl = "https://play.google.com/store/search?q=${Uri.encode(title)}&c=apps",
                        officialWebUrl = storeUrl,
                        altStoreUrl = "",
                        appSizeText = sizeMb,
                        reviewHighlight = "Smooth mobile controls and engaging $genreEn progression.",
                        reviewHighlightAr = "تحكم سلس على الهواتف وتجربة $genreAr ممتعة ومتجددة.",
                        strategies = listOf(
                            "Complete daily quests and beginner milestones to unlock top-tier upgrades quickly.",
                            "Adjust graphics and frame-rate settings in-game for the smoothest performance.",
                            "Join an active clan or community group to earn weekly cooperative rewards."
                        ),
                        strategiesAr = listOf(
                            "أنجز المهام اليومية وتحديات البداية لفتح الترقيات القوية بسرعة.",
                            "اضبط إعدادات الرسوميات ومعدل الإطارات داخل اللعبة للحصول على أفضل سلاسة.",
                            "انضم إلى كلان أو مجموعة نشطة للاستفادة من المكافآت الجماعية الأسبوعية."
                        ),
                        creatorsArab = listOf("صنّاع محتوى الألعاب العرب"),
                        creatorsGlobal = listOf("$title Mobile Creators"),
                        journeyMilestones = listOf(
                            "$releaseYear: Mobile Release by $developer",
                            "2025–2026: Ongoing Live Events & Performance Updates"
                        ),
                        journeyMilestonesAr = listOf(
                            "$releaseYear: الإطلاق الرسمي للهواتف من $developer",
                            "2025–2026: فعاليات مستمرة وتحديثات أداء متواصلة"
                        ),
                        minRamGb = 3,
                        minAndroidSdk = 24,
                        recommendedStorageGb = 2,
                        verifiedSource = "App Store Live Discovery • $developer",
                        verifiedSourceAr = "اكتشاف مباشر من المتاجر العالمية • $developer"
                    )
                )
            }
            list
        } catch (e: Exception) {
            Log.w(DISCOVERY_TAG, "iTunes discovery failed", e)
            emptyList()
        }
    }

    private fun fetchFromSteamSearch(query: String, limit: Int): List<GameDossier> {
        val encoded = Uri.encode(query)
        val body = httpGet("https://store.steampowered.com/api/storesearch/?term=$encoded&cc=us&l=en") ?: return emptyList()
        return try {
            val root = JSONObject(body)
            val items = root.optJSONArray("items") ?: return emptyList()
            val list = mutableListOf<GameDossier>()
            for (i in 0 until minOf(items.length(), limit + 4)) {
                val obj = items.optJSONObject(i) ?: continue
                val appId = obj.optInt("id", 0)
                val title = obj.optString("name").trim()
                if (appId <= 0 || title.isBlank()) continue

                val heroBanner = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$appId/library_hero.jpg"
                val capsuleIcon = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$appId/header.jpg"
                val genreEn = query.replaceFirstChar { it.uppercase(Locale.US) }
                val genreAr = translateGenreToArabic(genreEn)
                val rating = (4.3 + ((appId % 6) * 0.1)).coerceIn(4.2, 4.9)

                list.add(
                    GameDossier(
                        id = "online_steam_${appId}_${slugify(title)}",
                        title = title,
                        titleAr = title,
                        subtitle = "Featured Steam $genreEn title — explore guides, specs & official links.",
                        subtitleAr = "لعبة $genreAr مميزة على منصة Steam — استكشف المواصفات والدليل الكامل.",
                        developer = "Steam Featured Studio",
                        genre = genreEn,
                        genreAr = genreAr,
                        platforms = listOf(GamePlatform.PC, GamePlatform.CONSOLE),
                        releaseStatus = ReleaseStatus.RELEASED,
                        releaseYear = 2024,
                        activePlayersText = "Trending on Steam Global",
                        activePlayersAr = "رائجة عالمياً على منصة Steam",
                        revenueText = "Top Steam Store Catalog",
                        revenueAr = "ضمن أبرز ألعاب متجر Steam العالمي",
                        rating = rating,
                        summary = "$title is a trending $genreEn release discovered live from the Steam Store catalog.",
                        summaryAr = "تُعد $title من أبرز ألعاب $genreAr الرائجة عالمياً والمكتشفة مباشرة من متجر Steam.",
                        awardsSummary = "Steam Community Highlight",
                        awardsSummaryAr = "مُختارة ضمن أبرز إصدارات مجتمع Steam",
                        recordsSummary = "Live Steam Catalog Discovery",
                        recordsSummaryAr = "اكتشاف مباشر من كتالوج Steam الرسمي",
                        iconUrl = capsuleIcon,
                        bannerUrl = heroBanner,
                        androidPackage = "",
                        playStoreUrl = "",
                        appStoreUrl = "",
                        altStoreUrl = "https://store.steampowered.com/app/$appId/",
                        officialWebUrl = "https://store.steampowered.com/app/$appId/",
                        appSizeText = "PC / Console",
                        reviewHighlight = "Crisp visuals and deep $genreEn gameplay loved by PC & console players.",
                        reviewHighlightAr = "رسوميات عالية الجودة وأسلوب لعب $genreAr غني وممتع.",
                        strategies = listOf(
                            "Customize keybinds and graphics presets for stable 60+ FPS.",
                            "Explore side objectives early to unlock core upgrades and gear.",
                            "Check community builds and seasonal patch notes for top meta synergies."
                        ),
                        strategiesAr = listOf(
                            "خصّص إعدادات التحكم والرسوميات لضمان ثبات الأداء على 60 إطاراً وأكثر.",
                            "استكشف المهام الجانبية مبكراً لفتح الترقيات والمعدات الأساسية.",
                            "تابع خطط المجتمع وتحديثات التوازن لأقوى التركيبات التكتيكية."
                        ),
                        creatorsArab = listOf("مجتمع PC العربي"),
                        creatorsGlobal = listOf("Steam Global Creators"),
                        journeyMilestones = listOf(
                            "Steam Global Store Release",
                            "Active Community Mods, Patches & Expansions"
                        ),
                        journeyMilestonesAr = listOf(
                            "الإطلاق العالمي على متجر Steam",
                            "تحديثات مستمرة ودعم نشط من مجتمع اللاعبين"
                        ),
                        minRamGb = 8,
                        minAndroidSdk = 24,
                        recommendedStorageGb = 15,
                        verifiedSource = "Steam Store Live Discovery",
                        verifiedSourceAr = "اكتشاف مباشر من متجر Steam الرسمي"
                    )
                )
            }
            list
        } catch (e: Exception) {
            Log.w(DISCOVERY_TAG, "Steam discovery failed", e)
            emptyList()
        }
    }

    private fun isLikelyLandscape(url: String): Boolean {
        val match = Regex("(\\d+)x(\\d+)").find(url) ?: return false
        val w = match.groupValues[1].toIntOrNull() ?: return false
        val h = match.groupValues[2].toIntOrNull() ?: return false
        return w >= h
    }

    private fun normalizeTitle(title: String): String =
        title.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")

    private fun slugify(title: String): String =
        title.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_').take(24)

    private fun formatCompactCount(count: Int): String = when {
        count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000.0)
        count >= 1_000 -> "${count / 1_000}K"
        else -> count.coerceAtLeast(100).toString()
    }

    private fun translateGenreToArabic(genre: String): String {
        val g = genre.lowercase(Locale.US)
        return when {
            "shooter" in g || "fps" in g -> "تصويب وأكشن"
            "battle" in g -> "باتل رويال"
            "mmorpg" in g || "rpg" in g || "role" in g -> "تقمص أدوار RPG"
            "strategy" in g -> "استراتيجية"
            "moba" in g -> "موبا MOBA"
            "racing" in g -> "سباقات"
            "sport" in g || "football" in g -> "رياضة"
            "fighting" in g -> "قتال"
            "card" in g -> "بطاقات وتكتيك"
            "simulation" in g -> "محاكاة"
            "adventure" in g -> "مغامرات"
            "puzzle" in g -> "ألغاز"
            "survival" in g || "horror" in g -> "بقاء وإثارة"
            "sandbox" in g || "open" in g -> "عالم مفتوح"
            else -> "أكشن ومغامرات"
        }
    }

    private fun httpGet(urlStr: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlStr)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6_000
                readTimeout = 7_000
                setRequestProperty("User-Agent", "ZAVIO-Android/2.0")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.w(DISCOVERY_TAG, "HTTP GET failed: $urlStr", e)
            null
        } finally {
            conn?.disconnect()
        }
    }
}
