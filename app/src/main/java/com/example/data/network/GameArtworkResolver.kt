package com.example.data.network

import android.net.Uri
import android.util.Log
import com.example.data.model.GameDossier
import com.example.data.model.GamePlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "GameArtworkResolver"

/** Cache revision bumped so every existing game resolves a brand-new high-res widescreen banner. */
const val ARTWORK_BANNER_VERSION = "v3_fresh_banners"

data class GameArtwork(
    val iconUrl: String = "",
    val bannerUrl: String = "",
    val screenshots: List<String> = emptyList()
)

object GameArtworkResolver {
    private val cache = ConcurrentHashMap<String, GameArtwork>()

    fun cacheKeyFor(game: GameDossier): String =
        "${ARTWORK_BANNER_VERSION}_${game.id}_${game.title}".lowercase()

    fun getCached(cacheKey: String): GameArtwork? = cache[cacheKey]

    suspend fun resolveForGame(game: GameDossier): GameArtwork {
        val key = cacheKeyFor(game)
        cache[key]?.let { existing ->
            if (existing.iconUrl.isNotBlank() && existing.bannerUrl.isNotBlank()) {
                return existing
            }
        }
        // Preserve custom developer-uploaded / base64 / live-discovered banners directly
        val hasCustomUploadedBanner = game.bannerUrl.startsWith("data:image", ignoreCase = true) ||
            game.id.startsWith("online_") ||
            game.aiGenerated
        if (hasCustomUploadedBanner && game.iconUrl.isNotBlank() && game.bannerUrl.isNotBlank()) {
            val direct = GameArtwork(game.iconUrl, game.bannerUrl)
            cache[key] = direct
            return direct
        }

        val resolved = withContext(Dispatchers.IO) {
            var icon = game.iconUrl
            var banner = if (hasCustomUploadedBanner) game.bannerUrl else ""
            val shots = mutableListOf<String>()

            // 1. Steam CDN + full-HD screenshots (prioritize library_hero & alternate full-res screenshot #2/#3)
            val steamId = extractSteamAppId(game.altStoreUrl) ?: extractSteamAppId(game.officialWebUrl)
            if (steamId != null) {
                val steamHero = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$steamId/library_hero.jpg"
                val steamHeader = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$steamId/header.jpg"
                val steamArt = fetchSteamAppDetails(steamId)
                if (steamArt != null) {
                    if (banner.isBlank()) {
                        // Pick alternate full-HD screenshot (index 1 or 2) instead of old index 0 thumbnail, or library_hero
                        banner = steamArt.screenshots.getOrNull(1)
                            ?: steamArt.screenshots.getOrNull(2)
                            ?: steamHero
                    }
                    if (icon.isBlank()) icon = steamArt.iconUrl.ifBlank { steamHeader }
                    shots.addAll(steamArt.screenshots)
                } else {
                    if (banner.isBlank()) banner = steamHero
                    if (icon.isBlank()) icon = steamHeader
                }
            }

            // 2. Apple App Store exact lookup — pick alternate crisp landscape screenshot (index 1 / 2) to replace old banners
            val appleId = extractAppleAppId(game.appStoreUrl)
            if (appleId != null && (icon.isBlank() || banner.isBlank() || shots.isEmpty())) {
                val itunesArt = fetchItunesLookup(appleId)
                if (itunesArt != null) {
                    if (icon.isBlank()) icon = itunesArt.iconUrl
                    if (banner.isBlank()) banner = itunesArt.bannerUrl
                    shots.addAll(itunesArt.screenshots)
                }
            }

            // 3. Cross-check Steam Store by title for fresh widescreen PC/Console cinematic artwork
            if (banner.isBlank() || icon.isBlank()) {
                val steamSearch = searchSteam(game.title)
                if (steamSearch != null) {
                    if (banner.isBlank()) banner = steamSearch.bannerUrl
                    if (icon.isBlank()) icon = steamSearch.iconUrl
                    shots.addAll(steamSearch.screenshots)
                }
            }

            // 4. Fallback search by title on iTunes (picks alternate landscape frame)
            if (icon.isBlank() || banner.isBlank()) {
                val mobilePreferred = GamePlatform.ANDROID in game.platforms || GamePlatform.IOS in game.platforms
                if (mobilePreferred) {
                    val itunesSearch = searchItunes(game.title)
                    if (itunesSearch != null) {
                        if (icon.isBlank()) icon = itunesSearch.iconUrl
                        if (banner.isBlank()) banner = itunesSearch.bannerUrl
                        shots.addAll(itunesSearch.screenshots)
                    }
                }
            }

            // 5. Fallback Wikipedia official artwork (great for unreleased console titles like GTA VI)
            if (banner.isBlank() || icon.isBlank()) {
                val wikiArt = fetchWikipediaImage(game.title)
                if (wikiArt != null) {
                    if (banner.isBlank()) banner = wikiArt.bannerUrl
                    if (icon.isBlank()) icon = wikiArt.iconUrl
                }
            }

            val finalBanner = banner.ifBlank { game.bannerUrl }.ifBlank { icon }
            val finalIcon = icon.ifBlank { game.iconUrl }.ifBlank { finalBanner }

            GameArtwork(
                iconUrl = finalIcon,
                bannerUrl = finalBanner,
                screenshots = shots.distinct()
            )
        }

        if (resolved.iconUrl.isNotBlank() || resolved.bannerUrl.isNotBlank()) {
            cache[key] = resolved
        }
        return resolved
    }

    private fun extractAppleAppId(url: String): String? {
        val match = Regex("/id(\\d+)").find(url) ?: return null
        return match.groupValues.getOrNull(1)
    }

    private fun extractSteamAppId(url: String): String? {
        val match = Regex("store\\.steampowered\\.com/app/(\\d+)").find(url) ?: return null
        return match.groupValues.getOrNull(1)
    }

    private fun fetchItunesLookup(appId: String): GameArtwork? {
        val body = httpGet("https://itunes.apple.com/lookup?id=$appId&country=us") ?: return null
        return parseItunesResponse(body)
    }

    private fun searchItunes(title: String): GameArtwork? {
        val encoded = Uri.encode(title)
        val body = httpGet("https://itunes.apple.com/search?term=$encoded&entity=software&limit=3&country=us") ?: return null
        return parseItunesResponse(body)
    }

    private fun parseItunesResponse(body: String): GameArtwork? {
        return try {
            val root = JSONObject(body)
            val results = root.optJSONArray("results") ?: return null
            if (results.length() == 0) return null
            val first = results.getJSONObject(0)
            val icon = first.optString("artworkUrl512")
                .ifBlank { first.optString("artworkUrl100").replace("100x100", "512x512") }
            val screenshots = mutableListOf<String>()
            val ipadShots = first.optJSONArray("ipadScreenshotUrls")
            if (ipadShots != null) {
                for (i in 0 until ipadShots.length()) {
                    ipadShots.optString(i).takeIf { it.isNotBlank() }?.let { screenshots.add(it) }
                }
            }
            val phoneShots = first.optJSONArray("screenshotUrls")
            if (phoneShots != null) {
                for (i in 0 until phoneShots.length()) {
                    phoneShots.optString(i).takeIf { it.isNotBlank() }?.let { screenshots.add(it) }
                }
            }
            val landscapeShots = screenshots.filter { isLikelyLandscape(it) }
            // Deliberately select fresh alternate landscape frame (index 2 or 1 instead of old index 0)
            val banner = landscapeShots.getOrNull(2)
                ?: landscapeShots.getOrNull(1)
                ?: screenshots.getOrNull(2)
                ?: screenshots.getOrNull(1)
                ?: landscapeShots.firstOrNull()
                ?: screenshots.firstOrNull()
                ?: icon
            GameArtwork(iconUrl = icon, bannerUrl = banner, screenshots = screenshots)
        } catch (e: Exception) {
            Log.w(TAG, "iTunes parse error", e)
            null
        }
    }

    private fun isLikelyLandscape(url: String): Boolean {
        val match = Regex("(\\d+)x(\\d+)").find(url) ?: return false
        val w = match.groupValues[1].toIntOrNull() ?: return false
        val h = match.groupValues[2].toIntOrNull() ?: return false
        return w >= h
    }

    private fun searchSteam(title: String): GameArtwork? {
        val encoded = Uri.encode(title)
        val body = httpGet("https://store.steampowered.com/api/storesearch/?term=$encoded&cc=us&l=en") ?: return null
        return try {
            val root = JSONObject(body)
            val items = root.optJSONArray("items") ?: return null
            if (items.length() == 0) return null
            val id = items.getJSONObject(0).optInt("id", 0)
            if (id <= 0) return null
            val hero = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$id/library_hero.jpg"
            val header = "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$id/header.jpg"
            val details = fetchSteamAppDetails(id.toString())
            val freshBanner = details?.screenshots?.getOrNull(1)
                ?: details?.screenshots?.getOrNull(2)
                ?: hero
            GameArtwork(
                iconUrl = details?.iconUrl?.ifBlank { header } ?: header,
                bannerUrl = freshBanner,
                screenshots = details?.screenshots.orEmpty()
            )
        } catch (e: Exception) {
            Log.w(TAG, "Steam search parse error", e)
            null
        }
    }

    private fun fetchSteamAppDetails(appId: String): GameArtwork? {
        val body = httpGet("https://store.steampowered.com/api/appdetails?appids=$appId") ?: return null
        return try {
            val root = JSONObject(body)
            val entry = root.optJSONObject(appId) ?: return null
            if (!entry.optBoolean("success", false)) return null
            val data = entry.optJSONObject("data") ?: return null
            val header = data.optString("header_image", "")
            val shots = mutableListOf<String>()
            val arr = data.optJSONArray("screenshots")
            if (arr != null) {
                for (i in 0 until minOf(arr.length(), 6)) {
                    // Use full-HD path_full instead of low-res path_thumbnail!
                    val shotObj = arr.optJSONObject(i)
                    val shot = shotObj?.optString("path_full").orEmpty()
                        .ifBlank { shotObj?.optString("path_thumbnail").orEmpty() }
                    if (shot.isNotBlank()) shots.add(shot)
                }
            }
            val heroBanner = shots.getOrNull(1)
                ?: shots.getOrNull(2)
                ?: "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/$appId/library_hero.jpg"
            GameArtwork(
                iconUrl = header,
                bannerUrl = heroBanner,
                screenshots = shots
            )
        } catch (e: Exception) {
            Log.w(TAG, "Steam details parse error", e)
            null
        }
    }

    private fun fetchWikipediaImage(title: String): GameArtwork? {
        val encoded = Uri.encode(title.replace(" ", "_"))
        val body = httpGet("https://en.wikipedia.org/api/rest_v1/page/summary/$encoded") ?: return null
        return try {
            val root = JSONObject(body)
            val original = root.optJSONObject("originalimage")?.optString("source").orEmpty()
            val thumb = root.optJSONObject("thumbnail")?.optString("source").orEmpty()
            val img = original.ifBlank { thumb }
            if (img.isBlank()) null else GameArtwork(iconUrl = thumb.ifBlank { img }, bannerUrl = img)
        } catch (e: Exception) {
            Log.w(TAG, "Wikipedia image parse error", e)
            null
        }
    }

    private fun httpGet(urlStr: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlStr)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6_000
                readTimeout = 6_000
                setRequestProperty("User-Agent", "ZAVIO-Android/2.0")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "HTTP GET failed for $urlStr", e)
            null
        } finally {
            conn?.disconnect()
        }
    }
}
