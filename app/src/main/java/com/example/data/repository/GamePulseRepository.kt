package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.CommunityComment
import com.example.data.model.CommunityLike
import com.example.data.model.CommunityPost
import com.example.data.model.DeveloperConfig
import com.example.data.model.DeveloperDefaults
import com.example.data.model.GameDossier
import com.example.data.model.HeldPiiRecord
import com.example.data.model.SavedGame
import com.example.data.model.SellerContactPrivate
import com.example.data.model.StoreCategorySpec
import com.example.data.model.StoreCustomGameSpec
import com.example.data.model.StoreGameDiscountSpec
import com.example.data.model.StoreItem
import com.example.data.model.SupportMessage
import com.example.data.model.SupportThread
import com.example.data.model.TradeChat
import com.example.data.model.TradeMessage
import com.example.data.model.UserProfile
import com.example.data.model.isAuthorizedDeveloperEmail
import com.example.util.ChatModerationHelper
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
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

    // Claim developer singleton if /app_config/developer does not exist yet, OR authorize
    // additional verified developer accounts in authorizedUids WITHOUT ever locking out originalDeveloperUid.
    suspend fun ensureDeveloperConfigAndClaimIfFirst(
        userEmail: String,
        isEmailVerified: Boolean,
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
        val normalizedEmail = userEmail.trim().lowercase().take(160)
        return try {
            val uid = requireUserId()
            val docRef = db.collection("app_config").document("developer")
            val existing = docRef.get().await()
            if (existing.exists()) {
                val devUid = existing.getString("developerUid").orEmpty()
                val originalUid = existing.getString("originalDeveloperUid").orEmpty().ifBlank { devUid }
                val rawAuthUids = (existing.get("authorizedUids") as? List<*>)
                    ?.mapNotNull { it as? String }
                    .orEmpty()
                val rawAuthEmails = (existing.get("authorizedEmails") as? List<*>)
                    ?.mapNotNull { (it as? String)?.trim()?.lowercase() }
                    ?.filter { it.isNotBlank() }
                    .orEmpty()
                val devEmail = existing.getString("developerEmail").orEmpty()
                val isPrimaryVerifiedEmail = isEmailVerified &&
                    normalizedEmail in DeveloperDefaults.VERIFIED_DEVELOPER_EMAILS
                val isAuthorizedEmail = isAuthorizedDeveloperEmail(
                    email = normalizedEmail,
                    isEmailVerified = isEmailVerified,
                    configDeveloperEmail = devEmail,
                    authorizedEmails = rawAuthEmails
                )
                val mergedUids = (listOf(originalUid, devUid) + rawAuthUids)
                    .filter { it.isNotBlank() }
                    .distinct()
                    .take(20)
                val isAlreadyRecognizedUid = uid == devUid || uid == originalUid || uid in mergedUids

                // Primary Abdullah Mustafa verified account ALWAYS retains and can restore primary ownership.
                if (isPrimaryVerifiedEmail) {
                    val needsRestore = originalUid != uid || devUid != uid || uid !in rawAuthUids || devEmail.lowercase() != normalizedEmail
                    if (needsRestore) {
                        val updatedAuthUids = (listOf(uid) + rawAuthUids)
                            .filter { it.isNotBlank() }
                            .distinct()
                            .take(20)
                        val restorePatch = mutableMapOf<String, Any>(
                            "developerUid" to uid,
                            "originalDeveloperUid" to uid,
                            "authorizedUids" to updatedAuthUids,
                            "developerEmail" to normalizedEmail,
                            "developerName" to (existing.getString("developerName")?.trim()?.take(80)?.takeIf { it.isNotBlank() }
                                ?: DeveloperDefaults.DEVELOPER_NAME),
                            "whatsappNumber" to (existing.getString("whatsappNumber")?.trim()?.take(60)?.takeIf { it.length >= 4 }
                                ?: DeveloperDefaults.WHATSAPP_NUMBER),
                            "storeUrl" to (existing.getString("storeUrl")?.trim()?.take(500)
                                ?: DeveloperDefaults.STORE_URL),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        docRef.set(restorePatch, SetOptions.merge()).await()
                    }
                    return Result.success(true)
                }

                if (isAlreadyRecognizedUid) {
                    val patch = mutableMapOf<String, Any>()
                    if (existing.getString("originalDeveloperUid").isNullOrBlank() && originalUid.isNotBlank()) {
                        patch["originalDeveloperUid"] = originalUid
                    }
                    if (rawAuthUids.isEmpty() || uid !in rawAuthUids) {
                        patch["authorizedUids"] = (mergedUids + uid).distinct().take(20)
                    }
                    if (isAuthorizedEmail && devEmail.isBlank() && normalizedEmail.isNotBlank()) {
                        patch["developerEmail"] = normalizedEmail
                    }
                    if (patch.isNotEmpty()) {
                        patch["updatedAt"] = FieldValue.serverTimestamp()
                        runCatching { docRef.update(patch).await() }
                    }
                    return Result.success(true)
                }

                // Co-developer explicitly delegated via authorizedEmails or configured developerEmail:
                // adds UID to authorizedUids WITHOUT modifying originalDeveloperUid or primary developerUid.
                if (isAuthorizedEmail) {
                    val updatedAuthUids = (listOf(originalUid, devUid) + rawAuthUids + uid)
                        .filter { it.isNotBlank() }
                        .distinct()
                        .take(20)
                    val preservedDevUid = devUid.ifBlank { originalUid.ifBlank { uid } }
                    val claimMap = mutableMapOf<String, Any>(
                        "developerUid" to preservedDevUid,
                        "originalDeveloperUid" to originalUid.ifBlank { preservedDevUid },
                        "authorizedUids" to updatedAuthUids,
                        "developerEmail" to devEmail.ifBlank { normalizedEmail },
                        "developerName" to (existing.getString("developerName")?.takeIf { it.isNotBlank() } ?: defaultDeveloperName.take(80).ifBlank { DeveloperDefaults.DEVELOPER_NAME }),
                        "whatsappNumber" to (existing.getString("whatsappNumber")?.takeIf { it.length >= 4 } ?: defaultWhatsapp.take(60)),
                        "storeUrl" to (existing.getString("storeUrl") ?: defaultStoreUrl.take(500)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    docRef.set(claimMap, SetOptions.merge()).await()
                    return Result.success(true)
                }
                return Result.success(false)
            }
            val payload = mutableMapOf<String, Any>(
                "developerUid" to uid,
                "originalDeveloperUid" to uid,
                "authorizedUids" to listOf(uid),
                "authorizedEmails" to emptyList<String>(),
                "claimEpoch" to DeveloperDefaults.CURRENT_CLAIM_EPOCH,
                "developerName" to defaultDeveloperName.take(80).ifBlank { DeveloperDefaults.DEVELOPER_NAME },
                "storeTitle" to defaultStoreTitle.take(100),
                "storeSubtitle" to defaultStoreSubtitle.take(200),
                "storeUrl" to defaultStoreUrl.take(500),
                "whatsappNumber" to defaultWhatsapp.take(60),
                "facebookUrl" to defaultFacebookUrl.take(500),
                "instagramUrl" to defaultInstagramUrl.take(500),
                "tiktokUrl" to DeveloperDefaults.TIKTOK_URL.take(500),
                "twitterUrl" to DeveloperDefaults.TWITTER_URL.take(500),
                "instapayUrl" to defaultInstapayUrl.take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (normalizedEmail.isNotBlank()) {
                payload["developerEmail"] = normalizedEmail
            }
            docRef.set(payload).await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            try {
                val uid = auth.currentUser?.uid
                val snap = db.collection("app_config").document("developer").get().await()
                if (snap.exists() && uid != null) {
                    val devUid = snap.getString("developerUid").orEmpty()
                    val originalUid = snap.getString("originalDeveloperUid").orEmpty().ifBlank { devUid }
                    val rawAuthUids = (snap.get("authorizedUids") as? List<*>)
                        ?.mapNotNull { it as? String }
                        .orEmpty()
                    val rawAuthEmails = (snap.get("authorizedEmails") as? List<*>)
                        ?.mapNotNull { (it as? String)?.trim()?.lowercase() }
                        ?.filter { it.isNotBlank() }
                        .orEmpty()
                    val devEmail = snap.getString("developerEmail").orEmpty()
                    val isAuthorized = isAuthorizedDeveloperEmail(
                        email = normalizedEmail,
                        isEmailVerified = isEmailVerified,
                        configDeveloperEmail = devEmail,
                        authorizedEmails = rawAuthEmails
                    )
                    if (uid == devUid || uid == originalUid || uid in rawAuthUids) return Result.success(true)
                    if (isAuthorized) {
                        val updatedAuthUids = (listOf(originalUid, devUid) + rawAuthUids + uid)
                            .filter { it.isNotBlank() }
                            .distinct()
                            .take(20)
                        db.collection("app_config").document("developer").set(
                            mapOf(
                                "developerUid" to devUid.ifBlank { uid },
                                "originalDeveloperUid" to originalUid,
                                "authorizedUids" to updatedAuthUids,
                                "developerEmail" to devEmail.ifBlank { normalizedEmail },
                                "developerName" to (snap.getString("developerName")?.takeIf { it.isNotBlank() } ?: defaultDeveloperName.take(80).ifBlank { DeveloperDefaults.DEVELOPER_NAME }),
                                "whatsappNumber" to (snap.getString("whatsappNumber")?.takeIf { it.length >= 4 } ?: defaultWhatsapp.take(60)),
                                "storeUrl" to (snap.getString("storeUrl") ?: defaultStoreUrl.take(500)),
                                "updatedAt" to FieldValue.serverTimestamp()
                            ),
                            SetOptions.merge()
                        ).await()
                        return Result.success(true)
                    }
                    return Result.success(false)
                }
            } catch (_: Exception) {}
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDeveloperStoreConfig(
        developerEmail: String = "",
        developerName: String,
        storeTitle: String,
        storeSubtitle: String,
        storeUrl: String,
        whatsappNumber: String,
        facebookUrl: String,
        instagramUrl: String,
        tiktokUrl: String = "",
        twitterUrl: String = "",
        instapayUrl: String
    ): Result<Unit> {
        val path = "app_config/developer"
        return try {
            val uid = requireUserId()
            val cleanDevName = developerName.trim().take(80)
            val cleanStoreTitle = storeTitle.trim().take(100)
            val cleanWhatsapp = whatsappNumber.trim().take(60)
            require(cleanDevName.isNotEmpty()) { "Developer name required" }
            require(cleanStoreTitle.isNotEmpty()) { "Store title required" }
            require(cleanWhatsapp.length >= 4) { "WhatsApp number must be at least 4 characters" }

            val docRef = db.collection("app_config").document("developer")
            val existing = runCatching { docRef.get().await() }.getOrNull()
            val cleanEmail = developerEmail.trim().lowercase().take(160)
            val originalUid = existing?.getString("originalDeveloperUid").orEmpty()
                .ifBlank { existing?.getString("developerUid").orEmpty() }
                .ifBlank { uid }
            val rawAuthUids = (existing?.get("authorizedUids") as? List<*>)
                ?.mapNotNull { it as? String }
                .orEmpty()
            val updates = mutableMapOf<String, Any>(
                "developerUid" to (existing?.getString("developerUid")?.takeIf { it.isNotBlank() } ?: uid),
                "originalDeveloperUid" to originalUid,
                "authorizedUids" to (listOf(originalUid) + rawAuthUids + uid).filter { it.isNotBlank() }.distinct().take(20),
                "claimEpoch" to (existing?.getLong("claimEpoch")?.coerceAtLeast(DeveloperDefaults.CURRENT_CLAIM_EPOCH)
                    ?: DeveloperDefaults.CURRENT_CLAIM_EPOCH),
                "developerName" to cleanDevName,
                "storeTitle" to cleanStoreTitle,
                "storeSubtitle" to storeSubtitle.trim().take(200),
                "storeUrl" to storeUrl.trim().take(500),
                "whatsappNumber" to cleanWhatsapp,
                "facebookUrl" to facebookUrl.trim().take(500),
                "instagramUrl" to instagramUrl.trim().take(500),
                "tiktokUrl" to tiktokUrl.trim().take(500),
                "twitterUrl" to twitterUrl.trim().take(500),
                "instapayUrl" to instapayUrl.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanEmail.isNotBlank()) {
                updates["developerEmail"] = cleanEmail
            }
            if (existing == null || !existing.exists() || existing.get("createdAt") == null) {
                updates["createdAt"] = FieldValue.serverTimestamp()
            }
            docRef.set(updates, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDeveloperStoreCategories(
        categories: List<StoreCategorySpec>
    ): Result<Unit> {
        val path = "app_config/developer"
        return try {
            val uid = requireUserId()
            val cleanList = categories
                .mapNotNull { spec ->
                    val ar = spec.labelAr.trim().take(60)
                    val en = spec.labelEn.trim().take(60)
                    val cleanId = spec.id.trim().uppercase().replace(Regex("[^A-Z0-9_]"), "_").take(40)
                    if (cleanId.isBlank() || (ar.isBlank() && en.isBlank())) {
                        null
                    } else {
                        mapOf(
                            "id" to cleanId,
                            "labelAr" to ar.ifBlank { en },
                            "labelEn" to en.ifBlank { ar }
                        )
                    }
                }
                .distinctBy { it["id"] }
                .take(20)

            val docRef = db.collection("app_config").document("developer")
            val existing = runCatching { docRef.get().await() }.getOrNull()
            val originalUid = existing?.getString("originalDeveloperUid").orEmpty()
                .ifBlank { existing?.getString("developerUid").orEmpty() }
                .ifBlank { uid }
            val rawAuthUids = (existing?.get("authorizedUids") as? List<*>)
                ?.mapNotNull { it as? String }
                .orEmpty()
            val updates = mutableMapOf<String, Any>(
                "developerUid" to (existing?.getString("developerUid")?.takeIf { it.isNotBlank() } ?: uid),
                "originalDeveloperUid" to originalUid,
                "authorizedUids" to (listOf(originalUid) + rawAuthUids + uid).filter { it.isNotBlank() }.distinct().take(20),
                "developerName" to (existing?.getString("developerName")?.takeIf { it.isNotBlank() } ?: "Abdullah Mustafa"),
                "whatsappNumber" to (existing?.getString("whatsappNumber")?.takeIf { it.length >= 4 } ?: "201063006506"),
                "storeUrl" to (existing?.getString("storeUrl") ?: ""),
                "storeCategories" to cleanList,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(updates, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStoreDisplaySettings(
        storeBannerBase64: String? = null,
        storeBannerVisible: Boolean? = null,
        storeBannerScaleMode: String? = null,
        storeGridColumns: Int? = null,
        storeShowPackageBadges: Boolean? = null
    ): Result<Unit> {
        val path = "app_config/developer"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("app_config").document("developer")
            val existing = runCatching { docRef.get().await() }.getOrNull()
            val originalUid = existing?.getString("originalDeveloperUid").orEmpty()
                .ifBlank { existing?.getString("developerUid").orEmpty() }
                .ifBlank { uid }
            val rawAuthUids = (existing?.get("authorizedUids") as? List<*>)
                ?.mapNotNull { it as? String }
                .orEmpty()
            val updates = mutableMapOf<String, Any>(
                "developerUid" to (existing?.getString("developerUid")?.takeIf { it.isNotBlank() } ?: uid),
                "originalDeveloperUid" to originalUid,
                "authorizedUids" to (listOf(originalUid) + rawAuthUids + uid).filter { it.isNotBlank() }.distinct().take(20),
                "developerName" to (existing?.getString("developerName")?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.DEVELOPER_NAME),
                "whatsappNumber" to (existing?.getString("whatsappNumber")?.takeIf { it.length >= 4 } ?: DeveloperDefaults.WHATSAPP_NUMBER),
                "storeUrl" to (existing?.getString("storeUrl") ?: DeveloperDefaults.STORE_URL),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (storeBannerBase64 != null) {
                val safeBanner = storeBannerBase64.trim()
                require(safeBanner.length <= 360_000) { "Store banner image is too large" }
                updates["storeBannerBase64"] = safeBanner
            }
            if (storeBannerVisible != null) {
                updates["storeBannerVisible"] = storeBannerVisible
            }
            if (storeBannerScaleMode != null) {
                val safeScale = if (storeBannerScaleMode.uppercase() == "FIT") "FIT" else "CROP"
                updates["storeBannerScaleMode"] = safeScale
            }
            if (storeGridColumns != null) {
                updates["storeGridColumns"] = storeGridColumns.coerceIn(2, 4).toLong()
            }
            if (storeShowPackageBadges != null) {
                updates["storeShowPackageBadges"] = storeShowPackageBadges
            }
            docRef.set(updates, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStoreGamesSettings(
        hiddenGames: List<String>,
        featuredGames: List<String>,
        customGames: List<StoreCustomGameSpec>,
        gameDiscounts: List<StoreGameDiscountSpec>? = null
    ): Result<Unit> {
        val path = "app_config/developer"
        return try {
            val uid = requireUserId()
            val cleanHidden = hiddenGames
                .map { it.trim().lowercase().take(120) }
                .filter { it.isNotBlank() }
                .distinct()
                .take(60)
            val cleanFeatured = featuredGames
                .map { it.trim().lowercase().take(120) }
                .filter { it.isNotBlank() }
                .distinct()
                .take(30)
            val cleanCustom = customGames
                .mapNotNull { g ->
                    val title = g.title.trim().take(120)
                    if (title.isBlank()) null else mapOf(
                        "title" to title,
                        "iconUrl" to g.iconUrl.trim().take(250_000)
                    )
                }
                .distinctBy { it["title"]?.lowercase() }
                .take(40)

            val docRef = db.collection("app_config").document("developer")
            val existing = runCatching { docRef.get().await() }.getOrNull()
            val originalUid = existing?.getString("originalDeveloperUid").orEmpty()
                .ifBlank { existing?.getString("developerUid").orEmpty() }
                .ifBlank { uid }
            val rawAuthUids = (existing?.get("authorizedUids") as? List<*>)
                ?.mapNotNull { it as? String }
                .orEmpty()
            val updates = mutableMapOf<String, Any>(
                "developerUid" to (existing?.getString("developerUid")?.takeIf { it.isNotBlank() } ?: uid),
                "originalDeveloperUid" to originalUid,
                "authorizedUids" to (listOf(originalUid) + rawAuthUids + uid).filter { it.isNotBlank() }.distinct().take(20),
                "developerName" to (existing?.getString("developerName")?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.DEVELOPER_NAME),
                "whatsappNumber" to (existing?.getString("whatsappNumber")?.takeIf { it.length >= 4 } ?: DeveloperDefaults.WHATSAPP_NUMBER),
                "storeUrl" to (existing?.getString("storeUrl") ?: DeveloperDefaults.STORE_URL),
                "storeHiddenGames" to cleanHidden,
                "storeFeaturedGames" to cleanFeatured,
                "storeCustomGames" to cleanCustom,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (gameDiscounts != null) {
                val cleanDiscounts = gameDiscounts
                    .mapNotNull { spec ->
                        val title = spec.gameTitle.trim().take(120)
                        val pct = spec.discountPercent.coerceIn(0L, 95L)
                        if (title.isBlank() || pct <= 0L) null else mapOf(
                            "gameTitle" to title,
                            "discountPercent" to pct
                        )
                    }
                    .distinctBy { (it["gameTitle"] as? String)?.lowercase() }
                    .take(50)
                updates["storeGameDiscounts"] = cleanDiscounts
            }
            docRef.set(updates, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAuthorizedDevelopers(
        authorizedEmails: List<String>
    ): Result<Unit> {
        val path = "app_config/developer"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("app_config").document("developer")
            val existing = runCatching { docRef.get().await() }.getOrNull()
            val originalUid = existing?.getString("originalDeveloperUid").orEmpty()
                .ifBlank { existing?.getString("developerUid").orEmpty() }
                .ifBlank { uid }
            val rawAuthUids = (existing?.get("authorizedUids") as? List<*>)
                ?.mapNotNull { it as? String }
                .orEmpty()
            val cleanEmails = authorizedEmails
                .map { it.trim().lowercase().take(160) }
                .filter { it.isNotBlank() && it.contains("@") }
                .distinct()
                .take(20)
            val updates = mutableMapOf<String, Any>(
                "developerUid" to (existing?.getString("developerUid")?.takeIf { it.isNotBlank() } ?: originalUid),
                "originalDeveloperUid" to originalUid,
                "authorizedUids" to (listOf(originalUid) + rawAuthUids).filter { it.isNotBlank() }.distinct().take(20),
                "authorizedEmails" to cleanEmails,
                "developerName" to (existing?.getString("developerName")?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.DEVELOPER_NAME),
                "whatsappNumber" to (existing?.getString("whatsappNumber")?.takeIf { it.length >= 4 } ?: DeveloperDefaults.WHATSAPP_NUMBER),
                "storeUrl" to (existing?.getString("storeUrl") ?: DeveloperDefaults.STORE_URL),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(updates, SetOptions.merge()).await()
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

    suspend fun fetchUserProfileById(uid: String): Result<UserProfile?> {
        val cleanUid = uid.trim()
        if (cleanUid.isEmpty()) return Result.success(null)
        val path = "users/$cleanUid"
        return try {
            requireUserId()
            val snap = db.collection("users").document(cleanUid).get().await()
            val profile = if (snap.exists()) {
                snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun saveOrUpdateUserProfile(
        displayName: String,
        preferredLanguage: String,
        creatorRegion: String,
        favoritePlatforms: List<String>,
        favoriteGenres: List<String>,
        onboardingCompleted: Boolean,
        bio: String? = null,
        photoBase64: String? = null,
        profileBannerBase64: String? = null,
        currentlyPlayingGameIds: List<String>? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = runCatching { docRef.get().await() }.getOrNull()
            val safeLang = if (preferredLanguage == "ar") "ar" else "en"
            val safeRegion = if (creatorRegion in listOf("arab", "global", "both")) creatorRegion else "both"
            val safeName = displayName.trim().take(80).ifBlank { "Player" }
            val safePlatforms = favoritePlatforms.take(6)
            val safeGenres = favoriteGenres.take(12)

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "displayName" to safeName,
                "preferredLanguage" to safeLang,
                "creatorRegion" to safeRegion,
                "favoritePlatforms" to safePlatforms,
                "favoriteGenres" to safeGenres,
                "onboardingCompleted" to onboardingCompleted,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (bio != null) {
                payload["bio"] = bio.trim().take(240)
            }
            if (photoBase64 != null) {
                val safePhoto = photoBase64.trim()
                if (safePhoto.length <= 180_000) {
                    payload["photoBase64"] = safePhoto
                }
            }
            if (profileBannerBase64 != null) {
                val safeBanner = profileBannerBase64.trim()
                if (safeBanner.length <= 300_000) {
                    payload["profileBannerBase64"] = safeBanner
                }
            }
            if (currentlyPlayingGameIds != null) {
                payload["currentlyPlayingGameIds"] = currentlyPlayingGameIds
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .take(12)
            }
            if (existing == null || !existing.exists() || existing.get("createdAt") == null) {
                payload["createdAt"] = FieldValue.serverTimestamp()
            }
            docRef.set(payload, SetOptions.merge()).await()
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
            val platformsCsv = dossier.platforms.joinToString(",") { it.name }.ifBlank { "ANDROID" }.take(160)
            val safeYear = dossier.releaseYear.coerceIn(1970, 2035).toLong()
            val safeRating = dossier.rating.coerceIn(0.0, 5.0)
            val safeTitle = dossier.title.trim().take(120)
                .ifBlank { dossier.titleAr.trim().take(120) }
                .ifBlank { "Untitled Game" }
            val safeGenre = dossier.genre.trim().ifBlank { "Action" }.take(60)
            val safeStrategies = dossier.strategies.filter { it.isNotBlank() }.map { it.take(300) }.take(15)
            val safeCreatorsArab = dossier.creatorsArab.filter { it.isNotBlank() }.map { it.take(100) }.take(10)
            val safeCreatorsGlobal = dossier.creatorsGlobal.filter { it.isNotBlank() }.map { it.take(100) }.take(10)
            val safeMilestones = dossier.journeyMilestones.filter { it.isNotBlank() }.map { it.take(240) }.take(15)

            // Write directly via merge so Favorites saving never blocks or fails on a pre-read get().
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "subtitle" to dossier.subtitle.take(240),
                    "developer" to dossier.developer.take(120),
                    "genre" to safeGenre,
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
                    "iconUrl" to dossier.iconUrl.take(250_000),
                    "bannerUrl" to dossier.bannerUrl.take(350_000),
                    "appSizeText" to dossier.appSizeText.take(60),
                    "strategies" to safeStrategies,
                    "creatorsArab" to safeCreatorsArab,
                    "creatorsGlobal" to safeCreatorsGlobal,
                    "journeyMilestones" to safeMilestones,
                    "aiGenerated" to dossier.aiGenerated,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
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
        gameIconUrl: String = "",
        category: String,
        priceText: String,
        description: String,
        accountProvider: String,
        inStock: Boolean,
        discountPercent: Int = 0
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeCategory = category.trim().uppercase().replace(Regex("[^A-Z0-9_]"), "_").take(60).ifBlank { "TOP_UP" }
        val cleanTitle = title.trim().take(120)
        val cleanGame = gameTitle.trim().take(120)
        val cleanIcon = gameIconUrl.trim().take(250_000)
        val cleanPrice = priceText.trim().take(60)
        val cleanDiscount = discountPercent.coerceIn(0, 95).toLong()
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
                        "gameIconUrl" to cleanIcon,
                        "category" to safeCategory,
                        "priceText" to cleanPrice,
                        "discountPercent" to cleanDiscount,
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
                        "gameIconUrl" to cleanIcon,
                        "category" to safeCategory,
                        "priceText" to cleanPrice,
                        "discountPercent" to cleanDiscount,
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

    suspend fun toggleStoreItemStock(itemId: String, newInStock: Boolean): Result<Unit> {
        val path = "store_items/$itemId"
        return try {
            requireUserId()
            db.collection("store_items").document(itemId).update(
                mapOf(
                    "inStock" to newInStock,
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

    // 3C. Shared Developer-Added Catalog Games (/catalog_games/{gameId})
    fun observeCatalogGames(expectedUid: String): Flow<List<SavedGame>> = flow {
        requireUserId()
        val path = "catalog_games"
        emitAll(
            db.collection("catalog_games")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedGame::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, path, expectedUid)
                }
        )
    }

    suspend fun upsertCatalogGame(dossier: GameDossier): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeDocId = dossier.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank {
            "cat_${System.currentTimeMillis()}"
        }
        val path = "catalog_games/$safeDocId"
        return try {
            val docRef = db.collection("catalog_games").document(safeDocId)
            val platformsCsv = dossier.platforms.joinToString(",") { it.name }.ifBlank { "ANDROID" }.take(160)
            val safeYear = dossier.releaseYear.coerceIn(1970, 2035).toLong()
            val safeRating = dossier.rating.coerceIn(0.0, 5.0)
            val safeTitle = dossier.title.trim().take(120)
                .ifBlank { dossier.titleAr.trim().take(120) }
                .ifBlank { "Untitled Game" }
            val safeGenre = dossier.genre.trim().ifBlank { "Action" }.take(60)
            val safeStrategies = dossier.strategies.filter { it.isNotBlank() }.map { it.take(300) }.take(15)
            val safeCreatorsArab = dossier.creatorsArab.filter { it.isNotBlank() }.map { it.take(100) }.take(10)
            val safeCreatorsGlobal = dossier.creatorsGlobal.filter { it.isNotBlank() }.map { it.take(100) }.take(10)
            val safeMilestones = dossier.journeyMilestones.filter { it.isNotBlank() }.map { it.take(240) }.take(15)

            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "subtitle" to dossier.subtitle.take(240),
                    "developer" to dossier.developer.take(120),
                    "genre" to safeGenre,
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
                    "iconUrl" to dossier.iconUrl.take(250_000),
                    "bannerUrl" to dossier.bannerUrl.take(350_000),
                    "appSizeText" to dossier.appSizeText.take(60),
                    "strategies" to safeStrategies,
                    "creatorsArab" to safeCreatorsArab,
                    "creatorsGlobal" to safeCreatorsGlobal,
                    "journeyMilestones" to safeMilestones,
                    "aiGenerated" to dossier.aiGenerated,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            Result.success(safeDocId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCatalogGame(gameId: String): Result<Unit> {
        val safeDocId = gameId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        val path = "catalog_games/$safeDocId"
        return try {
            requireUserId()
            db.collection("catalog_games").document(safeDocId).delete().await()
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

    // Any verified developer identity can observe all support threads (even across original/email UIDs)
    fun observeDeveloperInboxThreads(developerUid: String): Flow<List<SupportThread>> = flow {
        requireUserId()
        val path = "support_threads"
        emitAll(
            db.collection("support_threads")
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
        val collectionRef = db.collection("support_threads").document(threadId).collection("messages")
        val query = if (isDeveloper) {
            collectionRef
        } else {
            collectionRef.whereEqualTo("threadOwnerId", currentUserId)
        }
        emitAll(
            query.snapshots()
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
        firstMessage: String,
        lastMessagePreview: String? = null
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
                "lastMessage" to (lastMessagePreview?.trim()?.take(1000)?.ifBlank { null } ?: safeBody.take(1000)),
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
        postSection: String = "ADMIN_POST",
        authorName: String,
        authorPhotoBase64: String = "",
        isDeveloper: Boolean,
        gameId: String,
        gameTitle: String,
        gameIconUrl: String = "",
        title: String = "",
        topic: String,
        body: String,
        priceText: String = "",
        imageBase64: String = "",
        imagesBase64: List<String> = emptyList(),
        whatsappNumber: String = "",
        facebookUrl: String = "",
        otherContact: String = ""
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanBody = body.trim().take(2000)
        if (cleanBody.isEmpty()) {
            return Result.failure(IllegalArgumentException("Post body cannot be empty"))
        }
        val cleanGameTitle = gameTitle.trim().take(120).ifBlank { "ZAVIO" }
        val safeSection = when (postSection) {
            "ACCOUNT_LISTING" -> "ACCOUNT_LISTING"
            "PLAYER_POST" -> "PLAYER_POST"
            else -> "ADMIN_POST"
        }
        val cleanImages = imagesBase64.filter { it.isNotBlank() }.take(3).ifEmpty {
            if (imageBase64.isNotBlank()) listOf(imageBase64) else emptyList()
        }
        val primaryImage = cleanImages.firstOrNull().orEmpty()
        if (cleanImages.any { it.length > 180_000 } || cleanImages.sumOf { it.length } > 500_000) {
            return Result.failure(IllegalArgumentException("Image payload too large"))
        }
        val safeAuthorPhoto = authorPhotoBase64.trim().takeIf { it.length <= 180_000 }.orEmpty()
        val safeTopic = when {
            safeSection == "ACCOUNT_LISTING" -> "ACCOUNT_SALE"
            topic in listOf("ANNOUNCEMENT", "GUIDE", "REVIEW", "TIPS", "SQUAD", "HIGHLIGHT", "DISCUSSION") -> topic
            safeSection == "PLAYER_POST" -> "DISCUSSION"
            else -> "ANNOUNCEMENT"
        }

        val docRef = db.collection("community_posts").document()
        val path = "community_posts/${docRef.id}"
        return try {
            val payload = mutableMapOf<String, Any>(
                "postSection" to safeSection,
                "userId" to uid,
                "authorName" to authorName.trim().take(80).ifBlank { "Player" },
                "authorRole" to if (isDeveloper) "DEVELOPER" else "USER",
                "gameId" to gameId.trim().take(120),
                "gameTitle" to cleanGameTitle,
                "gameIconUrl" to gameIconUrl.trim().take(250_000),
                "title" to title.trim().take(160),
                "topic" to safeTopic,
                "body" to cleanBody,
                "priceText" to priceText.trim().take(60),
                "listingStatus" to "AVAILABLE",
                "pinned" to false,
                "commentsCount" to 0L,
                "likesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (safeAuthorPhoto.isNotBlank()) {
                payload["authorPhotoBase64"] = safeAuthorPhoto
            }
            if (primaryImage.isNotBlank()) {
                payload["imageBase64"] = primaryImage
            }
            if (cleanImages.isNotEmpty()) {
                payload["imagesBase64"] = cleanImages
            }
            docRef.set(payload).await()

            if (safeSection == "ACCOUNT_LISTING" && whatsappNumber.trim().isNotBlank()) {
                docRef.collection("seller_contact").document("private").set(
                    mapOf(
                        "sellerUid" to uid,
                        "whatsappNumber" to whatsappNumber.trim().take(40),
                        "facebookUrl" to facebookUrl.trim().take(300),
                        "otherContact" to otherContact.trim().take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchPrivateSellerContact(postId: String): Result<SellerContactPrivate?> {
        val path = "community_posts/$postId/seller_contact/private"
        return try {
            requireUserId()
            val snap = db.collection("community_posts")
                .document(postId)
                .collection("seller_contact")
                .document("private")
                .get()
                .await()
            val contact = if (snap.exists()) snap.toObject(SellerContactPrivate::class.java) else null
            Result.success(contact)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun updateAccountListingStatus(postId: String, newStatus: String): Result<Unit> {
        val path = "community_posts/$postId"
        return try {
            requireUserId()
            val safe = if (newStatus in listOf("AVAILABLE", "IN_ESCROW", "SOLD")) newStatus else "AVAILABLE"
            db.collection("community_posts").document(postId).update(
                mapOf(
                    "listingStatus" to safe,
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

    suspend fun updateCommunityPost(
        postId: String,
        title: String,
        body: String,
        topic: String? = null,
        priceText: String? = null,
        imagesBase64: List<String>? = null,
        authorPhotoBase64: String? = null
    ): Result<Unit> {
        val path = "community_posts/$postId"
        val cleanBody = body.trim().take(2000)
        if (cleanBody.isEmpty()) {
            return Result.failure(IllegalArgumentException("Post body cannot be empty"))
        }
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "title" to title.trim().take(160),
                "body" to cleanBody,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (topic != null && topic in listOf("ANNOUNCEMENT", "GUIDE", "REVIEW", "TIPS", "SQUAD", "HIGHLIGHT", "DISCUSSION", "ACCOUNT_SALE")) {
                updates["topic"] = topic
            }
            if (priceText != null) {
                updates["priceText"] = priceText.trim().take(60)
            }
            if (imagesBase64 != null) {
                val cleanImages = imagesBase64.filter { it.isNotBlank() }.take(3)
                if (cleanImages.any { it.length > 180_000 } || cleanImages.sumOf { it.length } > 500_000) {
                    return Result.failure(IllegalArgumentException("Image payload too large"))
                }
                updates["imagesBase64"] = cleanImages
                updates["imageBase64"] = cleanImages.firstOrNull().orEmpty()
            }
            if (authorPhotoBase64 != null && authorPhotoBase64.length <= 180_000) {
                updates["authorPhotoBase64"] = authorPhotoBase64.trim()
            }
            db.collection("community_posts").document(postId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePinCommunityPost(postId: String, pinned: Boolean): Result<Unit> {
        val path = "community_posts/$postId"
        return try {
            requireUserId()
            db.collection("community_posts").document(postId).update(
                mapOf(
                    "pinned" to pinned,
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
            runCatching {
                db.collection("community_posts").document(postId).update(
                    mapOf(
                        "commentsCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // 6. Account Marketplace Trade Chats & Developer Mediator Escrow (/trade_chats)
    fun observeUserTradeChats(uid: String): Flow<List<TradeChat>> = flow {
        requireUserId()
        val buyerFlow = db.collection("trade_chats").whereEqualTo("buyerUid", uid).snapshots()
        val sellerFlow = db.collection("trade_chats").whereEqualTo("sellerUid", uid).snapshots()
        emitAll(
            combine(buyerFlow, sellerFlow) { buyerSnap, sellerSnap ->
                val map = LinkedHashMap<String, TradeChat>()
                buyerSnap.toObjects(TradeChat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .forEach { map[it.id] = it }
                sellerSnap.toObjects(TradeChat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .forEach { map[it.id] = it }
                map.values.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }.catch { error ->
                unwrapAndLogFlowError(error, OperationType.LIST, "trade_chats", uid)
            }
        )
    }

    fun observeDeveloperTradeChats(expectedUid: String): Flow<List<TradeChat>> = flow {
        requireUserId()
        emitAll(
            db.collection("trade_chats")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TradeChat::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, "trade_chats", expectedUid)
                }
        )
    }

    fun observeTradeMessages(
        chatId: String,
        viewerUid: String,
        isDeveloper: Boolean
    ): Flow<List<TradeMessage>> = flow {
        requireUserId()
        val ref = db.collection("trade_chats").document(chatId).collection("messages")
        emitAll(
            ref.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TradeMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { msg ->
                        isDeveloper || msg.buyerUid == viewerUid || msg.sellerUid == viewerUid
                    }.sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, "trade_chats/$chatId/messages", viewerUid)
                }
        )
    }

    fun observeHeldPiiRecords(chatId: String, viewerUid: String): Flow<List<HeldPiiRecord>> = flow {
        requireUserId()
        emitAll(
            db.collection("trade_chats").document(chatId).collection("held_pii")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HeldPiiRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    unwrapAndLogFlowError(error, OperationType.LIST, "trade_chats/$chatId/held_pii", viewerUid)
                }
        )
    }

    suspend fun getOrCreateTradeChat(
        listing: CommunityPost,
        buyerName: String
    ): Result<String> {
        val buyerUid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (listing.userId == buyerUid) {
            return Result.failure(IllegalArgumentException("Cannot start trade chat on your own listing"))
        }
        val chatId = "${listing.id}_$buyerUid".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "trade_chats/$chatId"
        return try {
            val docRef = db.collection("trade_chats").document(chatId)
            val existing = runCatching { docRef.get().await() }.getOrNull()
            if (existing?.exists() == true) {
                return Result.success(chatId)
            }
            docRef.set(
                mapOf(
                    "listingPostId" to listing.id,
                    "gameTitle" to listing.gameTitle.trim().take(120).ifBlank { "Account Trade" },
                    "gameIconUrl" to listing.gameIconUrl.trim().take(250_000),
                    "priceText" to listing.priceText.trim().take(60),
                    "sellerUid" to listing.userId,
                    "sellerName" to listing.authorName.trim().take(80).ifBlank { "Seller" },
                    "buyerUid" to buyerUid,
                    "buyerName" to buyerName.trim().take(80).ifBlank { "Buyer" },
                    "mediatorUid" to "",
                    "mediatorStatus" to "NONE",
                    "lastMessage" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendTradeMessage(
        chat: TradeChat,
        senderName: String,
        isDeveloper: Boolean,
        rawBody: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanBody = rawBody.trim().take(1500)
        if (cleanBody.isEmpty()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty"))
        }
        val role = when {
            isDeveloper && uid != chat.buyerUid && uid != chat.sellerUid -> "MEDIATOR"
            uid == chat.sellerUid -> "SELLER"
            else -> "BUYER"
        }
        val sensitivity = ChatModerationHelper.detectSensitiveInfo(cleanBody)
        val shouldHoldPii = sensitivity.containsSensitiveInfo &&
            role != "MEDIATOR" &&
            chat.mediatorStatus != "JOINED"

        val publicBody = if (shouldHoldPii) {
            "[معلومات تواصل محجوبة لحين مراجعة الوسيط / Contact info held for Mediator review]"
        } else {
            cleanBody
        }
        val piiStatus = if (shouldHoldPii) "HELD_FOR_MEDIATOR" else "NONE"
        val chatRef = db.collection("trade_chats").document(chat.id)
        val msgRef = chatRef.collection("messages").document()
        return try {
            msgRef.set(
                mapOf(
                    "chatId" to chat.id,
                    "buyerUid" to chat.buyerUid,
                    "sellerUid" to chat.sellerUid,
                    "senderUid" to uid,
                    "senderName" to senderName.trim().take(80).ifBlank { "User" },
                    "senderRole" to role,
                    "body" to publicBody,
                    "messageType" to "TEXT",
                    "containsSensitiveInfo" to sensitivity.containsSensitiveInfo,
                    "piiStatus" to piiStatus,
                    "approvedText" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (shouldHoldPii) {
                chatRef.collection("held_pii").document(msgRef.id).set(
                    mapOf(
                        "messageId" to msgRef.id,
                        "chatId" to chat.id,
                        "senderUid" to uid,
                        "buyerUid" to chat.buyerUid,
                        "sellerUid" to chat.sellerUid,
                        "rawText" to cleanBody,
                        "detectedReason" to sensitivity.reasonCode,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            chatRef.update(
                mapOf(
                    "lastMessage" to publicBody.take(250),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(piiStatus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "trade_chats/${chat.id}/messages")
            Result.failure(e)
        }
    }

    suspend fun requestMediator(chatId: String, listingPostId: String): Result<Unit> {
        val path = "trade_chats/$chatId"
        return try {
            requireUserId()
            db.collection("trade_chats").document(chatId).update(
                mapOf(
                    "mediatorStatus" to "REQUESTED",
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

    suspend fun joinAsMediator(chat: TradeChat, mediatorName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val chatRef = db.collection("trade_chats").document(chat.id)
        return try {
            chatRef.update(
                mapOf(
                    "mediatorUid" to uid,
                    "mediatorStatus" to "JOINED",
                    "lastMessage" to "Mediator joined / انضم الوسيط الرسمي",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            chatRef.collection("messages").document().set(
                mapOf(
                    "chatId" to chat.id,
                    "buyerUid" to chat.buyerUid,
                    "sellerUid" to chat.sellerUid,
                    "senderUid" to uid,
                    "senderName" to mediatorName.trim().take(80).ifBlank { "Official Developer" },
                    "senderRole" to "MEDIATOR",
                    "body" to "انضم المطور الرسمي كوسيط لإتمام العملية بأمان.",
                    "messageType" to "SYSTEM",
                    "containsSensitiveInfo" to false,
                    "piiStatus" to "NONE",
                    "approvedText" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (chat.listingPostId.isNotBlank()) {
                runCatching {
                    db.collection("community_posts").document(chat.listingPostId).update(
                        mapOf(
                            "listingStatus" to "IN_ESCROW",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "trade_chats/${chat.id}")
            Result.failure(e)
        }
    }

    suspend fun approveHeldPiiMessage(chatId: String, messageId: String, rawText: String): Result<Unit> {
        val path = "trade_chats/$chatId/messages/$messageId"
        return try {
            requireUserId()
            db.collection("trade_chats").document(chatId)
                .collection("messages").document(messageId)
                .update(
                    mapOf(
                        "piiStatus" to "APPROVED_BY_MEDIATOR",
                        "approvedText" to rawText.trim().take(1500),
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

    suspend fun closeMediation(chat: TradeChat, markListingSold: Boolean): Result<Unit> {
        val path = "trade_chats/${chat.id}"
        return try {
            requireUserId()
            db.collection("trade_chats").document(chat.id).update(
                mapOf(
                    "mediatorStatus" to "CLOSED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (chat.listingPostId.isNotBlank()) {
                runCatching {
                    db.collection("community_posts").document(chat.listingPostId).update(
                        mapOf(
                            "listingStatus" to if (markListingSold) "SOLD" else "AVAILABLE",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
