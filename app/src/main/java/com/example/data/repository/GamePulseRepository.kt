package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.CommunityComment
import com.example.data.model.CommunityLike
import com.example.data.model.CommunityPost
import com.example.data.model.DeveloperConfig
import com.example.data.model.GameDossier
import com.example.data.model.SavedGame
import com.example.data.model.StoreItem
import com.example.data.model.SupportMessage
import com.example.data.model.SupportThread
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GamePulseRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun unwrapAndLogFlowError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // 1. Observe Official Developer Config Singleton (/app_config/developer)
    fun observeDeveloperConfig(expectedUid: String): Flow<DeveloperConfig?> = flow {
        requireUserId()
        val path = "app_config/developer"
        emitAll(
            db.collection("app_config").document("developer")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            DeveloperConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.GET, path, expectedUid)
                }
        )
    }

    // Claim developer singleton if /app_config/developer does not exist yet!
    // The VERY FIRST user to sign in automatically becomes the official developer.
    suspend fun ensureDeveloperConfigAndClaimIfFirst(
        defaultDeveloperName: String,
        defaultStoreTitle: String,
        defaultStoreSubtitle: String,
        defaultStoreUrl: String,
        defaultWhatsapp: String,
        defaultFacebookUrl: String,
        defaultInstagramUrl: String,
        defaultInstapayUrl: String
    ): Result<Boolean> {
        val path = "app_config/developer"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("app_config").document("developer")
            val existing = docRef.get().await()
            if (existing.exists()) {
                val devUid = existing.getString("developerUid").orEmpty()
                return Result.success(devUid == uid)
            }
            val payload = mapOf(
                "developerUid" to uid,
                "developerName" to defaultDeveloperName.take(80).ifBlank { "Abdullah Mustafa" },
                "storeTitle" to defaultStoreTitle.take(100),
                "storeSubtitle" to defaultStoreSubtitle.take(200),
                "storeUrl" to defaultStoreUrl.take(500),
                "whatsappNumber" to defaultWhatsapp.take(60),
                "facebookUrl" to defaultFacebookUrl.take(500),
                "instagramUrl" to defaultInstagramUrl.take(500),
                "instapayUrl" to defaultInstapayUrl.take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // If another user raced and claimed first, re-read safely
            try {
                val snap = db.collection("app_config").document("developer").get().await()
                if (snap.exists()) {
                    return Result.success(snap.getString("developerUid") == auth.currentUser?.uid)
                }
            } catch (_: Exception) {}
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDeveloperStoreConfig(
        developerName: String,
        storeTitle: String,
        storeSubtitle: String,
        storeUrl: String,
        whatsappNumber: String,
        facebookUrl: String,
        instagramUrl: String,
        instapayUrl: String
    ): Result<Unit> {
        val path = "app_config/developer"
        return try {
            requireUserId()
            require(developerName.trim().isNotEmpty()) { "Developer name required" }
            require(storeTitle.trim().isNotEmpty()) { "Store title required" }
            db.collection("app_config").document("developer").update(
                mapOf(
                    "developerName" to developerName.trim().take(80),
                    "storeTitle" to storeTitle.trim().take(100),
                    "storeSubtitle" to storeSubtitle.trim().take(200),
                    "storeUrl" to storeUrl.trim().take(500),
                    "whatsappNumber" to whatsappNumber.trim().take(60),
                    "facebookUrl" to facebookUrl.trim().take(500),
                    "instagramUrl" to instagramUrl.trim().take(500),
                    "instapayUrl" to instapayUrl.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // 2. User Profile (/users/{uid})
    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.GET, path, uid)
                }
        )
    }

    suspend fun saveOrUpdateUserProfile(
        displayName: String,
        preferredLanguage: String,
        creatorRegion: String,
        favoritePlatforms: List<String>,
        favoriteGenres: List<String>,
        onboardingCompleted: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val safeLang = if (preferredLanguage == "ar") "ar" else "en"
            val safeRegion = if (creatorRegion in listOf("arab", "global", "both")) creatorRegion else "both"
            val safeName = displayName.trim().take(80).ifBlank { "Player" }
            val safePlatforms = favoritePlatforms.take(6)
            val safeGenres = favoriteGenres.take(12)

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "preferredLanguage" to safeLang,
                        "creatorRegion" to safeRegion,
                        "favoritePlatforms" to safePlatforms,
                        "favoriteGenres" to safeGenres,
                        "onboardingCompleted" to onboardingCompleted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "preferredLanguage" to safeLang,
                        "creatorRegion" to safeRegion,
                        "favoritePlatforms" to safePlatforms,
                        "favoriteGenres" to safeGenres,
                        "onboardingCompleted" to onboardingCompleted,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun bootstrapUserProfileIfMissing(
        displayName: String,
        preferredLanguage: String,
        creatorRegion: String,
        favoritePlatforms: List<String>,
        favoriteGenres: List<String>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                return Result.success(Unit)
            }
            val safeLang = if (preferredLanguage == "ar") "ar" else "en"
            val safeRegion = if (creatorRegion in listOf("arab", "global", "both")) creatorRegion else "both"
            val safeName = displayName.trim().take(80).ifBlank { "Player" }
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "preferredLanguage" to safeLang,
                    "creatorRegion" to safeRegion,
                    "favoritePlatforms" to favoritePlatforms.take(6),
                    "favoriteGenres" to favoriteGenres.take(12),
                    "onboardingCompleted" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // 3. Saved & AI-Generated Games (/users/{uid}/saved_games/{gameId})
    fun observeSavedGames(uid: String): Flow<List<SavedGame>> = flow {
        requireUserId()
        val path = "users/$uid/saved_games"
        emitAll(
            db.collection("users").document(uid).collection("saved_games")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedGame::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, path, uid)
                }
        )
    }

    suspend fun saveGameDossier(dossier: GameDossier): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeDocId = dossier.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank {
            "game_${System.currentTimeMillis()}"
        }
        val path = "users/$uid/saved_games/$safeDocId"
        return try {
            val docRef = db.collection("users").document(uid).collection("saved_games").document(safeDocId)
            val existing = docRef.get().await()
            val platformsCsv = dossier.platforms.joinToString(",") { it.name }.take(160)
            val safeYear = dossier.releaseYear.coerceIn(1970, 2035).toLong()
            val safeRating = dossier.rating.coerceIn(0.0, 5.0)

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to dossier.title.take(120),
                        "subtitle" to dossier.subtitle.take(240),
                        "developer" to dossier.developer.take(120),
                        "genre" to dossier.genre.take(60),
                        "platformsCsv" to platformsCsv,
                        "releaseYear" to safeYear,
                        "activePlayersText" to dossier.activePlayersText.take(120),
                        "revenueText" to dossier.revenueText.take(120),
                        "rating" to safeRating,
                        "summary" to dossier.summary.take(3000),
                        "awardsSummary" to dossier.awardsSummary.take(1500),
                        "recordsSummary" to dossier.recordsSummary.take(1500),
                        "androidPackage" to dossier.androidPackage.take(160),
                        "playStoreUrl" to dossier.playStoreUrl.take(500),
                        "appStoreUrl" to dossier.appStoreUrl.take(500),
                        "officialWebUrl" to dossier.officialWebUrl.take(500),
                        "altStoreUrl" to dossier.altStoreUrl.take(500),
                        "iconUrl" to dossier.iconUrl.take(500),
                        "bannerUrl" to dossier.bannerUrl.take(500),
                        "appSizeText" to dossier.appSizeText.take(60),
                        "strategies" to dossier.strategies.take(15),
                        "creatorsArab" to dossier.creatorsArab.take(10),
                        "creatorsGlobal" to dossier.creatorsGlobal.take(10),
                        "journeyMilestones" to dossier.journeyMilestones.take(15),
                        "aiGenerated" to dossier.aiGenerated,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to dossier.title.take(120).ifBlank { "Untitled Game" },
                        "subtitle" to dossier.subtitle.take(240),
                        "developer" to dossier.developer.take(120),
                        "genre" to dossier.genre.take(60),
                        "platformsCsv" to platformsCsv,
                        "releaseYear" to safeYear,
                        "activePlayersText" to dossier.activePlayersText.take(120),
                        "revenueText" to dossier.revenueText.take(120),
                        "rating" to safeRating,
                        "summary" to dossier.summary.take(3000),
                        "awardsSummary" to dossier.awardsSummary.take(1500),
                        "recordsSummary" to dossier.recordsSummary.take(1500),
                        "androidPackage" to dossier.androidPackage.take(160),
                        "playStoreUrl" to dossier.playStoreUrl.take(500),
                        "appStoreUrl" to dossier.appStoreUrl.take(500),
                        "officialWebUrl" to dossier.officialWebUrl.take(500),
                        "altStoreUrl" to dossier.altStoreUrl.take(500),
                        "iconUrl" to dossier.iconUrl.take(500),
                        "bannerUrl" to dossier.bannerUrl.take(500),
                        "appSizeText" to dossier.appSizeText.take(60),
                        "strategies" to dossier.strategies.take(15),
                        "creatorsArab" to dossier.creatorsArab.take(10),
                        "creatorsGlobal" to dossier.creatorsGlobal.take(10),
                        "journeyMilestones" to dossier.journeyMilestones.take(15),
                        "aiGenerated" to dossier.aiGenerated,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(safeDocId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeSavedGame(gameId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeDocId = gameId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        val path = "users/$uid/saved_games/$safeDocId"
        return try {
            db.collection("users").document(uid).collection("saved_games").document(safeDocId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // 3B. Internal Official Store Items (/store_items/{itemId})
    fun observeStoreItems(expectedUid: String): Flow<List<StoreItem>> = flow {
        requireUserId()
        val path = "store_items"
        emitAll(
            db.collection("store_items")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StoreItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, path, expectedUid)
                }
        )
    }

    suspend fun upsertStoreItem(
        itemId: String?,
        title: String,
        gameTitle: String,
        category: String,
        priceText: String,
        description: String,
        accountProvider: String,
        inStock: Boolean
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeCategory = if (category in listOf("TOP_UP", "GAME_ACCOUNT", "GIFT_CARD", "SERVICE")) category else "TOP_UP"
        val cleanTitle = title.trim().take(120)
        val cleanGame = gameTitle.trim().take(120)
        val cleanPrice = priceText.trim().take(60)
        if (cleanTitle.isEmpty() || cleanGame.isEmpty() || cleanPrice.isEmpty()) {
            return Result.failure(IllegalArgumentException("Title, game and price are required"))
        }

        val docRef = if (itemId.isNullOrBlank()) {
            db.collection("store_items").document()
        } else {
            db.collection("store_items").document(itemId)
        }
        val path = "store_items/${docRef.id}"
        return try {
            if (itemId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "developerUid" to uid,
                        "title" to cleanTitle,
                        "gameTitle" to cleanGame,
                        "category" to safeCategory,
                        "priceText" to cleanPrice,
                        "description" to description.trim().take(1000),
                        "accountProvider" to accountProvider.trim().take(60),
                        "inStock" to inStock,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "gameTitle" to cleanGame,
                        "category" to safeCategory,
                        "priceText" to cleanPrice,
                        "description" to description.trim().take(1000),
                        "accountProvider" to accountProvider.trim().take(60),
                        "inStock" to inStock,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStoreItem(itemId: String): Result<Unit> {
        val path = "store_items/$itemId"
        return try {
            requireUserId()
            db.collection("store_items").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // 4. Support Threads & Developer Inbox (/support_threads/{threadId})
    // User query uses whereEqualTo("userId", uid) -> matches allow list rule!
    fun observeUserSupportThreads(uid: String): Flow<List<SupportThread>> = flow {
        requireUserId()
        val path = "support_threads"
        emitAll(
            db.collection("support_threads")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SupportThread::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, path, uid)
                }
        )
    }

    // Developer query uses whereEqualTo("developerUid", devUid) -> matches allow list rule without get()!
    fun observeDeveloperInboxThreads(developerUid: String): Flow<List<SupportThread>> = flow {
        requireUserId()
        val path = "support_threads"
        emitAll(
            db.collection("support_threads")
                .whereEqualTo("developerUid", developerUid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SupportThread::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, path, developerUid)
                }
        )
    }

    fun observeThreadMessages(
        threadId: String,
        currentUserId: String,
        isDeveloper: Boolean
    ): Flow<List<SupportMessage>> = flow {
        requireUserId()
        val path = "support_threads/$threadId/messages"
        val filterField = if (isDeveloper) "developerUid" else "threadOwnerId"
        emitAll(
            db.collection("support_threads").document(threadId).collection("messages")
                .whereEqualTo(filterField, currentUserId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SupportMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, path, currentUserId)
                }
        )
    }

    suspend fun createSupportThreadWithFirstMessage(
        developerUid: String,
        userName: String,
        category: String,
        subject: String,
        gameTitle: String,
        firstMessage: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeSubject = subject.trim().take(120)
        val safeBody = firstMessage.trim().take(2000)
        if (safeSubject.isEmpty() || safeBody.isEmpty()) {
            return Result.failure(IllegalArgumentException("Subject and message cannot be empty"))
        }
        val safeCategory = if (category in listOf("BUG_REPORT", "GAME_ISSUE", "STORE_INQUIRY", "GENERAL")) {
            category
        } else "GENERAL"

        val threadRef = db.collection("support_threads").document()
        val threadId = threadRef.id
        return try {
            val threadPayload = mapOf(
                "userId" to uid,
                "developerUid" to developerUid,
                "userName" to userName.trim().take(80).ifBlank { "Player" },
                "category" to safeCategory,
                "subject" to safeSubject,
                "gameTitle" to gameTitle.trim().take(120),
                "lastMessage" to safeBody.take(1000),
                "status" to "OPEN",
                "unreadByDeveloper" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            threadRef.set(threadPayload).await()

            val msgRef = threadRef.collection("messages").document()
            msgRef.set(
                mapOf(
                    "threadOwnerId" to uid,
                    "developerUid" to developerUid,
                    "senderUid" to uid,
                    "senderName" to userName.trim().take(80).ifBlank { "Player" },
                    "senderRole" to "USER",
                    "body" to safeBody,
                    "gameTitle" to gameTitle.trim().take(120),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(threadId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "support_threads/$threadId")
            Result.failure(e)
        }
    }

    suspend fun sendSupportReply(
        thread: SupportThread,
        senderName: String,
        isDeveloper: Boolean,
        body: String
    ): Result<Unit> = sendRichSupportMessage(
        thread = thread,
        senderName = senderName,
        isDeveloper = isDeveloper,
        body = body,
        messageType = "TEXT"
    )

    suspend fun sendRichSupportMessage(
        thread: SupportThread,
        senderName: String,
        isDeveloper: Boolean,
        body: String,
        messageType: String = "TEXT",
        imageBase64: String = "",
        sharedAppName: String = "",
        sharedAppPackage: String = "",
        sharedAppUrl: String = "",
        vaultProvider: String = "",
        vaultCiphertext: String = "",
        vaultSalt: String = "",
        vaultIv: String = "",
        vaultHint: String = ""
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeType = if (messageType in listOf("TEXT", "IMAGE", "APP_SHARE", "ACCOUNT_VAULT")) messageType else "TEXT"
        val safeBody = body.trim().take(2000).ifBlank {
            when (safeType) {
                "IMAGE" -> "[Photo]"
                "APP_SHARE" -> "[App: ${sharedAppName.take(60)}]"
                "ACCOUNT_VAULT" -> "[Encrypted Account: ${vaultProvider.take(40)}]"
                else -> ""
            }
        }
        if (safeBody.isEmpty()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty"))
        }
        if (safeType == "IMAGE" && imageBase64.length > 350_000) {
            return Result.failure(IllegalArgumentException("Image payload too large"))
        }

        val threadRef = db.collection("support_threads").document(thread.id)
        return try {
            val msgRef = threadRef.collection("messages").document()
            val payload = mutableMapOf<String, Any>(
                "threadOwnerId" to thread.userId,
                "developerUid" to thread.developerUid,
                "senderUid" to uid,
                "senderName" to senderName.trim().take(80).ifBlank { if (isDeveloper) "Developer" else "Player" },
                "senderRole" to if (isDeveloper) "DEVELOPER" else "USER",
                "body" to safeBody,
                "gameTitle" to thread.gameTitle.take(120),
                "messageType" to safeType,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (imageBase64.isNotBlank()) payload["imageBase64"] = imageBase64
            if (sharedAppName.isNotBlank()) payload["sharedAppName"] = sharedAppName.trim().take(120)
            if (sharedAppPackage.isNotBlank()) payload["sharedAppPackage"] = sharedAppPackage.trim().take(160)
            if (sharedAppUrl.isNotBlank()) payload["sharedAppUrl"] = sharedAppUrl.trim().take(500)
            if (vaultProvider.isNotBlank()) payload["vaultProvider"] = vaultProvider.trim().take(60)
            if (vaultCiphertext.isNotBlank()) payload["vaultCiphertext"] = vaultCiphertext.take(4000)
            if (vaultSalt.isNotBlank()) payload["vaultSalt"] = vaultSalt.take(200)
            if (vaultIv.isNotBlank()) payload["vaultIv"] = vaultIv.take(200)
            if (vaultHint.isNotBlank()) payload["vaultHint"] = vaultHint.trim().take(120)

            msgRef.set(payload).await()

            val previewText = when (safeType) {
                "IMAGE" -> if (body.isNotBlank()) "[Photo] $safeBody" else "[Photo]"
                "APP_SHARE" -> "[App] ${sharedAppName.ifBlank { safeBody }}"
                "ACCOUNT_VAULT" -> "[Vault] ${vaultProvider.ifBlank { "Account" }}"
                else -> safeBody
            }.take(1000)

            val threadUpdate = if (isDeveloper) {
                mapOf(
                    "lastMessage" to previewText,
                    "status" to if (thread.status == "OPEN") "IN_PROGRESS" else thread.status,
                    "unreadByDeveloper" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "lastMessage" to previewText,
                    "unreadByDeveloper" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            threadRef.update(threadUpdate).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "support_threads/${thread.id}/messages")
            Result.failure(e)
        }
    }

    suspend fun updateThreadStatus(threadId: String, newStatus: String): Result<Unit> {
        val path = "support_threads/$threadId"
        return try {
            requireUserId()
            val safeStatus = if (newStatus in listOf("OPEN", "IN_PROGRESS", "RESOLVED")) newStatus else "OPEN"
            db.collection("support_threads").document(threadId).update(
                mapOf(
                    "status" to safeStatus,
                    "unreadByDeveloper" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // 5. Community Social Feed (/community_posts, /community_likes, /comments)
    fun observeCommunityPosts(expectedUid: String): Flow<List<CommunityPost>> = flow {
        requireUserId()
        val path = "community_posts"
        emitAll(
            db.collection("community_posts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, path, expectedUid)
                }
        )
    }

    fun observeCommunityLikes(expectedUid: String): Flow<List<CommunityLike>> = flow {
        requireUserId()
        val path = "community_likes"
        emitAll(
            db.collection("community_likes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityLike::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, path, expectedUid)
                }
        )
    }

    fun observePostComments(postId: String, expectedUid: String): Flow<List<CommunityComment>> = flow {
        requireUserId()
        val path = "community_posts/$postId/comments"
        emitAll(
            db.collection("community_posts").document(postId).collection("comments")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, path, expectedUid)
                }
        )
    }

    suspend fun createCommunityPost(
        authorName: String,
        isDeveloper: Boolean,
        gameId: String,
        gameTitle: String,
        topic: String,
        body: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanBody = body.trim().take(1500)
        if (cleanBody.isEmpty()) {
            return Result.failure(IllegalArgumentException("Post body cannot be empty"))
        }
        val safeTopic = if (topic in listOf("REVIEW", "TIPS", "SQUAD", "HIGHLIGHT")) topic else "REVIEW"
        val docRef = db.collection("community_posts").document()
        val path = "community_posts/${docRef.id}"
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "authorName" to authorName.trim().take(80).ifBlank { "Player" },
                    "authorRole" to if (isDeveloper) "DEVELOPER" else "USER",
                    "gameId" to gameId.trim().take(120),
                    "gameTitle" to gameTitle.trim().take(120),
                    "topic" to safeTopic,
                    "body" to cleanBody,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> {
        val path = "community_posts/$postId"
        return try {
            requireUserId()
            db.collection("community_posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleCommunityLike(postId: String, currentlyLiked: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val likeId = "${postId}_$uid"
        val path = "community_likes/$likeId"
        return try {
            val docRef = db.collection("community_likes").document(likeId)
            if (currentlyLiked) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "postId" to postId,
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addCommunityComment(
        postId: String,
        authorName: String,
        isDeveloper: Boolean,
        body: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanBody = body.trim().take(600)
        if (cleanBody.isEmpty()) {
            return Result.failure(IllegalArgumentException("Comment cannot be empty"))
        }
        val docRef = db.collection("community_posts").document(postId).collection("comments").document()
        val path = "community_posts/$postId/comments/${docRef.id}"
        return try {
            docRef.set(
                mapOf(
                    "postId" to postId,
                    "userId" to uid,
                    "authorName" to authorName.trim().take(80).ifBlank { "Player" },
                    "authorRole" to if (isDeveloper) "DEVELOPER" else "USER",
                    "body" to cleanBody,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
