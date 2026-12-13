package com.example.data.repository

import android.util.Log
import com.example.data.model.CompatibilityReport
import com.example.data.model.DeviceHardwareSpecs
import com.example.data.model.GameDossier
import com.example.data.model.GamePlatform
import com.example.data.model.ReleaseStatus
import com.example.data.network.GameArtworkResolver
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Locale

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val suggestedGameTitle: String? = null,
    val attachedDossier: GameDossier? = null,
    val isError: Boolean = false,
    val retryPrompt: String? = null
)

private const val TAG = "AiGameRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
    "google_search",
    "search grounding",
    "tool"
)

class AiGameRepository {

    private val gameDossierSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Official game title"),
            "subtitle" to Schema.string(description = "Short compelling 1-line tagline"),
            "developer" to Schema.string(description = "Developer or publisher studio"),
            "genre" to Schema.string(description = "Primary genre"),
            "platforms" to Schema.array(
                items = Schema.string(),
                description = "List of platforms from: ANDROID, IOS, PC, CONSOLE"
            ),
            "releaseYear" to Schema.integer(description = "Release or expected release year"),
            "isInDevelopment" to Schema.boolean(description = "True if game is still upcoming or in development"),
            "activePlayersText" to Schema.string(description = "Estimated active/monthly players or wishlist metric"),
            "revenueText" to Schema.string(description = "Estimated annual or monthly revenue or sales milestone"),
            "rating" to Schema.double(description = "Score from 1.0 to 5.0"),
            "summary" to Schema.string(description = "Comprehensive 2-3 sentence overview"),
            "awardsSummary" to Schema.string(description = "Notable awards and nominations"),
            "recordsSummary" to Schema.string(description = "Major player, download, or sales records"),
            "androidPackage" to Schema.string(description = "Known Android package ID if mobile game, else empty string"),
            "playStoreUrl" to Schema.string(description = "Official Google Play URL or empty if not on Android"),
            "appStoreUrl" to Schema.string(description = "Official Apple App Store URL or empty if not on iOS"),
            "officialWebUrl" to Schema.string(description = "Official game or studio website URL"),
            "altStoreUrl" to Schema.string(description = "Official TapTap / Steam / Huawei AppGallery URL"),
            "strategies" to Schema.array(
                items = Schema.string(),
                description = "4 actionable pro gameplay strategies or beginner-to-pro tips"
            ),
            "creatorsArab" to Schema.array(
                items = Schema.string(),
                description = "3-4 top Arab YouTube/Twitch/Kick creators known for this game"
            ),
            "creatorsGlobal" to Schema.array(
                items = Schema.string(),
                description = "3-4 top international creators known for this game"
            ),
            "journeyMilestones" to Schema.array(
                items = Schema.string(),
                description = "4-6 chronological timeline milestones from release year to today"
            ),
            "minRamGb" to Schema.integer(description = "Minimum RAM in GB needed"),
            "recommendedStorageGb" to Schema.integer(description = "Recommended storage in GB"),
            "appSizeText" to Schema.string(description = "Approximate download size like 350 MB or 12 GB"),
            "reviewHighlight" to Schema.string(description = "One concise sentence summarizing what players praise most"),
            "verifiedSource" to Schema.string(description = "Authoritative public sources used to verify these facts (e.g. Steam, Google Play, Apple App Store, Sensor Tower, Official Publisher)")
        )
    )

    private val compatibilitySchema = Schema.obj(
        properties = mapOf(
            "scorePercent" to Schema.integer(description = "Compatibility percentage 0 to 100"),
            "verdictTitle" to Schema.string(description = "Short verdict headline"),
            "expectedPerformance" to Schema.string(description = "Expected FPS & graphics preset"),
            "issues" to Schema.array(
                items = Schema.string(),
                description = "Potential bottlenecks or empty if device exceeds specs"
            ),
            "tips" to Schema.array(
                items = Schema.string(),
                description = "3 practical optimization tips for this exact device"
            )
        )
    )

    private fun gameModelConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = gameDossierSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun compatModelConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = compatibilitySchema
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryGameModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = gameModelConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackGameModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = gameModelConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryCompatModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = compatModelConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackCompatModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = compatModelConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun chatModelConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 768
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryChatModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            tools = listOf(Tool.googleSearch()),
            generationConfig = chatModelConfig(ThinkingLevel.LOW)
        )
    }

    // Fallback model runs without Google Search tool so tool/grounding rejections or latency never block chat
    private val fallbackChatModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = chatModelConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception, allowToolFallback: Boolean = false): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException || e is IOException) {
            return true
        }
        val message = e.message.orEmpty().lowercase()
        if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
            return false
        }
        if (e is ServerException) {
            if (allowToolFallback && "400" in message && ("tool" in message || "search" in message || "ground" in message)) {
                return true
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return (allowToolFallback && ("tool" in message || "google_search" in message || "ground" in message)) ||
            TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
            TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        allowToolFallback: Boolean = false,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e, allowToolFallback)) throw e
            Log.w(TAG, "Primary model hit recoverable error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun researchGameDossier(
        query: String,
        isArabic: Boolean,
        onStreamProgress: (Int) -> Unit = {}
    ): Result<GameDossier> {
        return try {
            val languageDirective = if (isArabic) {
                "Write all descriptive text (subtitle, genre, activePlayersText, revenueText, summary, awardsSummary, recordsSummary, strategies, journeyMilestones) in clear modern Arabic, while keeping official proper game/creator names recognizable."
            } else {
                "Write all descriptive text in crisp, authoritative English."
            }
            val prompt = """
                You are ZAVIO, a strict fact-checked global video game intelligence encyclopedia covering Android, iOS, PC, and Console games.
                Research the video game "$query" thoroughly and build a complete game dossier JSON.
                $languageDirective
                Strict Verification & Anti-Hallucination Rules:
                - NEVER fabricate fake numbers, made-up awards, fictional release dates, or guessed URLs.
                - Only state verified, well-documented metrics from official stores (Google Play, App Store, Steam), publisher announcements, or reputable market reports.
                - If exact monthly players or revenue are private/unannounced (especially for unreleased or indie games), explicitly state "Not publicly disclosed" (or "غير معلن رسمياً" in Arabic) or cite only confirmed milestones (e.g. "28.6M copies sold - official report").
                - Only include official store URLs you are confident are authentic; otherwise leave that URL field as an empty string "".
                - Include a concise `verifiedSource` attribution naming the official sources (e.g. "SteamDB • Official Publisher • Google Play").
                - Provide 4 practical pro strategies, 3-4 Arab content creators, 3-4 Global content creators, and 4-6 timeline journey milestones from release year to present.
                - For platforms, only use values from: ANDROID, IOS, PC, CONSOLE.
            """.trimIndent()

            val jsonString = runWithFallback(
                primary = primaryGameModel,
                fallback = fallbackGameModel
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text.orEmpty()
                    if (delta.isNotEmpty()) {
                        buffer.append(delta)
                        onStreamProgress(buffer.length)
                    }
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty response."))
            }

            val json = JSONObject(jsonString)
            val title = json.optString("title", query.trim()).ifBlank { query.trim() }
            val safeId = "ai_" + title.lowercase()
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { System.currentTimeMillis().toString() }

            val platformsJson = json.optJSONArray("platforms") ?: JSONArray()
            val platforms = (0 until platformsJson.length()).mapNotNull { idx ->
                when (platformsJson.optString(idx).trim().uppercase()) {
                    "ANDROID" -> GamePlatform.ANDROID
                    "IOS" -> GamePlatform.IOS
                    "PC" -> GamePlatform.PC
                    "CONSOLE" -> GamePlatform.CONSOLE
                    else -> null
                }
            }.distinct().ifEmpty { listOf(GamePlatform.ANDROID) }

            val releaseYear = json.optInt("releaseYear", 2024).coerceIn(1970, 2035)
            val inDev = json.optBoolean("isInDevelopment", false)
            val releaseStatus = when {
                inDev -> ReleaseStatus.IN_DEVELOPMENT
                releaseYear >= 2025 -> ReleaseStatus.NEW_RELEASE
                else -> ReleaseStatus.RELEASED
            }

            val strategies = json.optJSONArray("strategies").toStringList()
            val creatorsArab = json.optJSONArray("creatorsArab").toStringList()
            val creatorsGlobal = json.optJSONArray("creatorsGlobal").toStringList()
            val milestones = json.optJSONArray("journeyMilestones").toStringList()

            val subtitle = json.optString("subtitle", "")
            val genre = json.optString("genre", "Action")
            val activePlayersText = json.optString("activePlayersText", "Global Community")
            val revenueText = json.optString("revenueText", "Estimated Market Data")
            val summary = json.optString("summary", "")
            val awards = json.optString("awardsSummary", "")
            val records = json.optString("recordsSummary", "")

            val appSizeText = json.optString("appSizeText", "").ifBlank {
                "${json.optInt("recommendedStorageGb", 4).coerceIn(1, 200)} GB"
            }
            val reviewHighlight = json.optString("reviewHighlight", "")
            val verifiedSource = json.optString("verifiedSource", "").ifBlank {
                "Official Publisher & Public Store Data"
            }

            val baseDossier = GameDossier(
                id = safeId,
                title = title,
                titleAr = title,
                subtitle = subtitle,
                subtitleAr = subtitle,
                developer = json.optString("developer", "Game Studio"),
                genre = genre,
                genreAr = genre,
                platforms = platforms,
                releaseStatus = releaseStatus,
                releaseYear = releaseYear,
                activePlayersText = activePlayersText,
                activePlayersAr = activePlayersText,
                revenueText = revenueText,
                revenueAr = revenueText,
                rating = json.optDouble("rating", 4.5).coerceIn(0.0, 5.0),
                summary = summary,
                summaryAr = summary,
                awardsSummary = awards,
                awardsSummaryAr = awards,
                recordsSummary = records,
                recordsSummaryAr = records,
                androidPackage = json.optString("androidPackage", ""),
                playStoreUrl = json.optString("playStoreUrl", ""),
                appStoreUrl = json.optString("appStoreUrl", ""),
                officialWebUrl = json.optString("officialWebUrl", ""),
                altStoreUrl = json.optString("altStoreUrl", ""),
                appSizeText = appSizeText,
                reviewHighlight = reviewHighlight,
                reviewHighlightAr = reviewHighlight,
                strategies = strategies,
                strategiesAr = strategies,
                creatorsArab = creatorsArab,
                creatorsGlobal = creatorsGlobal,
                journeyMilestones = milestones,
                journeyMilestonesAr = milestones,
                minRamGb = json.optInt("minRamGb", 4).coerceIn(1, 32),
                recommendedStorageGb = json.optInt("recommendedStorageGb", 4).coerceIn(1, 200),
                aiGenerated = true,
                verifiedSource = verifiedSource,
                verifiedSourceAr = verifiedSource
            )
            val resolvedArtwork = runCatching { GameArtworkResolver.resolveForGame(baseDossier) }.getOrNull()
            val finalDossier = if (resolvedArtwork != null) {
                baseDossier.copy(
                    iconUrl = resolvedArtwork.iconUrl,
                    bannerUrl = resolvedArtwork.bannerUrl
                )
            } else {
                baseDossier
            }
            Result.success(finalDossier)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI game discovery timed out", e)
            Result.failure(Exception("AI search timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI game discovery failed", e)
            Result.failure(e)
        }
    }

    suspend fun chatAboutGaming(
        history: List<AiChatMessage>,
        userMessage: String,
        userName: String,
        isArabic: Boolean,
        onStreamDelta: (String) -> Unit
    ): Result<AiChatMessage> {
        return try {
            val cleanName = userName.trim().ifBlank { if (isArabic) "صديقي" else "Player" }
            val langInstruction = if (isArabic) {
                "Respond in friendly, natural Arabic and address the player directly by their name \"$cleanName\" (e.g. \"أهلاً يا $cleanName، ...\" or naturally inside the reply). Keep official English game titles recognizable."
            } else {
                "Respond in friendly, crisp English and address the player directly by their name \"$cleanName\" (e.g. \"Hey $cleanName, ...\")."
            }
            val recentHistory = history
                .filterNot { it.isError || it.text.isBlank() }
                .takeLast(6)
                .joinToString("\n") { msg ->
                    val speaker = if (msg.isUser) cleanName else "ZAVIO AI"
                    "$speaker: ${msg.text}"
                }
            val prompt = """
                You are ZAVIO AI, a concise, fact-checked gaming intelligence assistant inside a mobile chat.
                Player's name: $cleanName
                $langInstruction
                Strict Response Style & Accuracy Rules:
                - BE VERY CONCISE: Reply in 2 to 4 short sentences OR up to 3 ultra-brief bullet points max (under 65 words unless the player explicitly asks for full details).
                - Address the user naturally by their name "$cleanName".
                - Never invent fake stats, rumors as facts, or unconfirmed release dates. If something is unannounced, say so briefly.
                - Do NOT output raw JSON or long essays.
                - If your answer centers on one specific game title, add a final separate line formatted exactly as: [GAME: Official English Game Title] (otherwise omit it).

                Recent conversation:
                $recentHistory

                $cleanName: $userMessage
                ZAVIO AI:
            """.trimIndent()

            suspend fun streamFrom(model: GenerativeModel): String {
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text.orEmpty()
                    if (delta.isNotEmpty()) {
                        buffer.append(delta)
                        onStreamDelta(stripGameTag(buffer.toString()))
                    }
                }
                return buffer.toString()
            }

            var fullRaw = runWithFallback(
                primary = primaryChatModel,
                fallback = fallbackChatModel,
                allowToolFallback = true
            ) { model ->
                streamFrom(model)
            }

            if (fullRaw.isBlank()) {
                Log.w(TAG, "Primary stream yielded blank output; retrying directly on fallbackChatModel")
                fullRaw = withTimeout(FALLBACK_TIMEOUT_MS) { streamFrom(fallbackChatModel) }
            }

            if (fullRaw.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty response."))
            }

            val gameTagMatch = GAME_TAG_REGEX.find(fullRaw)
            val suggestedTitle = gameTagMatch?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
            val cleanText = stripGameTag(fullRaw)

            Result.success(
                AiChatMessage(
                    id = "ai_${System.currentTimeMillis()}",
                    isUser = false,
                    text = cleanText,
                    suggestedGameTitle = suggestedTitle
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI chat timed out", e)
            Result.failure(Exception(if (isArabic) "انتهت مهلة الرد. تأكد من الإنترنت وحاول مجدداً." else "AI chat timed out. Please check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI chat failed", e)
            Result.failure(e)
        }
    }

    private fun stripGameTag(raw: String): String {
        return raw.replace(GAME_TAG_REGEX, "").trim()
    }

    suspend fun analyzeDeviceCompatibility(
        game: GameDossier,
        specs: DeviceHardwareSpecs,
        isArabic: Boolean
    ): Result<CompatibilityReport> {
        return try {
            val langInstruction = if (isArabic) {
                "Respond strictly in clear Arabic."
            } else {
                "Respond strictly in clear English."
            }
            val prompt = """
                Analyze hardware compatibility for the game "${game.title}" (Platforms: ${game.platforms.joinToString()}, Min RAM: ${game.minRamGb}GB, Recommended Storage: ${game.recommendedStorageGb}GB)
                against this real Android device:
                - Model: ${specs.manufacturer} ${specs.deviceModel}
                - Android OS: ${specs.androidVersion} (SDK ${specs.sdkInt})
                - Total RAM: ${String.format(Locale.US, "%.1f", specs.totalRamGb)} GB (Available: ${String.format(Locale.US, "%.1f", specs.availableRamGb)} GB)
                - CPU Cores: ${specs.cpuCores} | ABI: ${specs.primaryAbi}
                - Free Storage: ${String.format(Locale.US, "%.1f", specs.freeStorageGb)} GB
                Note: If the game is PC/Console-only (not on Android), clearly set a low compatibility score for direct mobile play and explain cloud/console alternatives.
                $langInstruction
            """.trimIndent()

            val jsonString = runWithFallback(
                primary = primaryCompatModel,
                fallback = fallbackCompatModel
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty compatibility report."))
            }
            val json = JSONObject(jsonString)
            Result.success(
                CompatibilityReport(
                    scorePercent = json.optInt("scorePercent", 75).coerceIn(0, 100),
                    verdictTitle = json.optString("verdictTitle", "Compatible"),
                    expectedPerformance = json.optString("expectedPerformance", "60 FPS Medium-High"),
                    issues = json.optJSONArray("issues").toStringList(),
                    tips = json.optJSONArray("tips").toStringList(),
                    isAiVerified = true
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI device check timed out", e)
            Result.failure(Exception("Compatibility check timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI device check failed", e)
            Result.failure(e)
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { idx ->
            optString(idx).takeIf { it.isNotBlank() }
        }
    }

    private companion object {
        val GAME_TAG_REGEX = Regex("\\[GAME:\\s*([^\\]]+)\\]\\s*$")
    }
}
