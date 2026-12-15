package com.example.util

import android.content.Context
import android.util.Log
import com.example.data.model.GameDossier
import com.example.data.model.GamePlatform
import com.example.data.model.ReleaseStatus
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Local durable store inside app filesDir for:
 * 1) AI-discovered GameDossier objects so they remain permanently available in the app catalog offline.
 * 2) Per-user Favorite games mirror/cache so toggling Favorites responds immediately and never breaks offline.
 */
class LocalCatalogAndFavoritesStore(context: Context) {

    private val appContext = context.applicationContext
    private val discoveredFile = File(appContext.filesDir, "zavio_discovered_games_v1.json")
    private val prefs = appContext.getSharedPreferences("zavio_user_prefs_v1", Context.MODE_PRIVATE)

    private fun favoritesFile(uid: String): File {
        val safeUid = uid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
        return File(appContext.filesDir, "zavio_favorites_${safeUid}_v1.json")
    }

    fun isOnboardingCompleted(uid: String): Boolean {
        if (uid.isBlank()) return false
        return prefs.getBoolean("onboarding_completed_$uid", false)
    }

    fun setOnboardingCompleted(uid: String, completed: Boolean) {
        if (uid.isBlank()) return
        prefs.edit().putBoolean("onboarding_completed_$uid", completed).apply()
    }

    fun saveRechargeData(uid: String, gameTitle: String, info: String) {
        val clean = info.trim()
        if (uid.isBlank() || clean.isBlank()) return
        val key = normalizeGameKey(gameTitle)
        prefs.edit().apply {
            if (key.isNotBlank()) {
                putString("recharge_${uid}_$key", clean)
            }
            putString("recharge_last_$uid", clean)
        }.apply()
    }

    fun getSavedRechargeData(uid: String, gameTitle: String): String {
        if (uid.isBlank()) return ""
        val key = normalizeGameKey(gameTitle)
        val perGame = if (key.isNotBlank()) prefs.getString("recharge_${uid}_$key", null).orEmpty() else ""
        if (perGame.isNotBlank()) return perGame
        return prefs.getString("recharge_last_$uid", null).orEmpty()
    }

    private fun normalizeGameKey(gameTitle: String): String =
        gameTitle.trim().lowercase().replace(Regex("[^a-z0-9\\u0600-\\u06FF]+"), "_").take(64)

    @Synchronized
    fun loadDiscoveredGames(): List<GameDossier> = readGameList(discoveredFile)

    @Synchronized
    fun upsertDiscoveredGame(dossier: GameDossier) {
        val current = readGameList(discoveredFile).filterNot { it.id == dossier.id }
        writeGameList(discoveredFile, listOf(dossier) + current)
    }

    @Synchronized
    fun loadLocalFavorites(uid: String): List<GameDossier> = readGameList(favoritesFile(uid))

    @Synchronized
    fun upsertLocalFavorite(uid: String, dossier: GameDossier) {
        val file = favoritesFile(uid)
        val current = readGameList(file).filterNot { it.id == dossier.id }
        writeGameList(file, listOf(dossier) + current)
    }

    @Synchronized
    fun removeLocalFavorite(uid: String, gameId: String) {
        val file = favoritesFile(uid)
        val current = readGameList(file).filterNot { it.id == gameId }
        writeGameList(file, current)
    }

    private fun readGameList(file: File): List<GameDossier> {
        if (!file.exists()) return emptyList()
        return try {
            val raw = file.readText(Charsets.UTF_8)
            if (raw.isBlank()) return emptyList()
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    fromJson(obj)?.let { add(it) }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to read local store ${file.name}", e)
            emptyList()
        }
    }

    private fun writeGameList(file: File, games: List<GameDossier>) {
        try {
            val arr = JSONArray()
            games.forEach { arr.put(toJson(it)) }
            file.writeText(arr.toString(), Charsets.UTF_8)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to write local store ${file.name}", e)
        }
    }

    private fun toJson(game: GameDossier): JSONObject {
        return JSONObject().apply {
            put("id", game.id)
            put("title", game.title)
            put("titleAr", game.titleAr)
            put("subtitle", game.subtitle)
            put("subtitleAr", game.subtitleAr)
            put("developer", game.developer)
            put("genre", game.genre)
            put("genreAr", game.genreAr)
            put("platforms", JSONArray(game.platforms.map { it.name }))
            put("releaseStatus", game.releaseStatus.name)
            put("releaseYear", game.releaseYear)
            put("activePlayersText", game.activePlayersText)
            put("activePlayersAr", game.activePlayersAr)
            put("revenueText", game.revenueText)
            put("revenueAr", game.revenueAr)
            put("rating", game.rating)
            put("summary", game.summary)
            put("summaryAr", game.summaryAr)
            put("awardsSummary", game.awardsSummary)
            put("awardsSummaryAr", game.awardsSummaryAr)
            put("recordsSummary", game.recordsSummary)
            put("recordsSummaryAr", game.recordsSummaryAr)
            put("androidPackage", game.androidPackage)
            put("playStoreUrl", game.playStoreUrl)
            put("appStoreUrl", game.appStoreUrl)
            put("officialWebUrl", game.officialWebUrl)
            put("altStoreUrl", game.altStoreUrl)
            put("iconUrl", game.iconUrl)
            put("bannerUrl", game.bannerUrl)
            put("appSizeText", game.appSizeText)
            put("reviewHighlight", game.reviewHighlight)
            put("reviewHighlightAr", game.reviewHighlightAr)
            put("strategies", JSONArray(game.strategies))
            put("strategiesAr", JSONArray(game.strategiesAr))
            put("creatorsArab", JSONArray(game.creatorsArab))
            put("creatorsGlobal", JSONArray(game.creatorsGlobal))
            put("journeyMilestones", JSONArray(game.journeyMilestones))
            put("journeyMilestonesAr", JSONArray(game.journeyMilestonesAr))
            put("minRamGb", game.minRamGb)
            put("minAndroidSdk", game.minAndroidSdk)
            put("recommendedStorageGb", game.recommendedStorageGb)
            put("aiGenerated", game.aiGenerated)
            put("verifiedSource", game.verifiedSource)
            put("verifiedSourceAr", game.verifiedSourceAr)
        }
    }

    private fun fromJson(obj: JSONObject): GameDossier? {
        val id = obj.optString("id").takeIf { it.isNotBlank() } ?: return null
        val title = obj.optString("title").takeIf { it.isNotBlank() } ?: return null
        val platforms = obj.optJSONArray("platforms").toStringList().mapNotNull {
            runCatching { GamePlatform.valueOf(it) }.getOrNull()
        }.ifEmpty { listOf(GamePlatform.ANDROID) }
        val status = runCatching {
            ReleaseStatus.valueOf(obj.optString("releaseStatus", "RELEASED"))
        }.getOrDefault(ReleaseStatus.RELEASED)

        return GameDossier(
            id = id,
            title = title,
            titleAr = obj.optString("titleAr", title).ifBlank { title },
            subtitle = obj.optString("subtitle"),
            subtitleAr = obj.optString("subtitleAr", obj.optString("subtitle")),
            developer = obj.optString("developer"),
            genre = obj.optString("genre", "Action").ifBlank { "Action" },
            genreAr = obj.optString("genreAr", obj.optString("genre", "أكشن")),
            platforms = platforms,
            releaseStatus = status,
            releaseYear = obj.optInt("releaseYear", 2024),
            activePlayersText = obj.optString("activePlayersText"),
            activePlayersAr = obj.optString("activePlayersAr", obj.optString("activePlayersText")),
            revenueText = obj.optString("revenueText"),
            revenueAr = obj.optString("revenueAr", obj.optString("revenueText")),
            rating = obj.optDouble("rating", 4.5),
            summary = obj.optString("summary"),
            summaryAr = obj.optString("summaryAr", obj.optString("summary")),
            awardsSummary = obj.optString("awardsSummary"),
            awardsSummaryAr = obj.optString("awardsSummaryAr", obj.optString("awardsSummary")),
            recordsSummary = obj.optString("recordsSummary"),
            recordsSummaryAr = obj.optString("recordsSummaryAr", obj.optString("recordsSummary")),
            androidPackage = obj.optString("androidPackage"),
            playStoreUrl = obj.optString("playStoreUrl"),
            appStoreUrl = obj.optString("appStoreUrl"),
            officialWebUrl = obj.optString("officialWebUrl"),
            altStoreUrl = obj.optString("altStoreUrl"),
            iconUrl = obj.optString("iconUrl"),
            bannerUrl = obj.optString("bannerUrl"),
            appSizeText = obj.optString("appSizeText"),
            reviewHighlight = obj.optString("reviewHighlight"),
            reviewHighlightAr = obj.optString("reviewHighlightAr", obj.optString("reviewHighlight")),
            strategies = obj.optJSONArray("strategies").toStringList(),
            strategiesAr = obj.optJSONArray("strategiesAr").toStringList(),
            creatorsArab = obj.optJSONArray("creatorsArab").toStringList(),
            creatorsGlobal = obj.optJSONArray("creatorsGlobal").toStringList(),
            journeyMilestones = obj.optJSONArray("journeyMilestones").toStringList(),
            journeyMilestonesAr = obj.optJSONArray("journeyMilestonesAr").toStringList(),
            minRamGb = obj.optInt("minRamGb", 4),
            minAndroidSdk = obj.optInt("minAndroidSdk", 24),
            recommendedStorageGb = obj.optInt("recommendedStorageGb", 4),
            aiGenerated = obj.optBoolean("aiGenerated", true),
            verifiedSource = obj.optString("verifiedSource", "Official Publisher & Store Registry"),
            verifiedSourceAr = obj.optString("verifiedSourceAr", "موثق عبر المتاجر الرسمية")
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { idx ->
            optString(idx).takeIf { it.isNotBlank() }
        }
    }

    private companion object {
        const val TAG = "LocalCatalogStore"
    }
}
