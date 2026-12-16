package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.GlobalGamesCatalog
import com.example.data.model.CommunityComment
import com.example.data.model.CommunityLike
import com.example.data.model.CommunityPost
import com.example.data.model.CompatibilityReport
import com.example.data.model.DeveloperConfig
import com.example.data.model.DeveloperDefaults
import com.example.data.model.DeviceHardwareSpecs
import com.example.data.model.GameDossier
import com.example.data.model.HeldPiiRecord
import com.example.data.model.SavedGame
import com.example.data.model.SellerContactPrivate
import com.example.data.model.StoreCustomGameSpec
import com.example.data.model.StoreItem
import com.example.data.model.SupportMessage
import com.example.data.model.SupportThread
import com.example.data.model.TradeChat
import com.example.data.model.TradeMessage
import com.example.data.model.UserProfile
import com.example.data.model.isAuthorizedDeveloperEmail
import com.example.data.model.isDeveloperUid
import com.example.data.model.toGameDossier
import com.example.data.network.OnlineGameDiscoveryService
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AiGameRepository
import com.example.data.repository.GamePulseRepository
import com.example.data.repository.ResolvedGameIcon
import com.example.i18n.AppLanguage
import com.example.i18n.CreatorRegion
import com.example.util.ChatModerationHelper
import com.example.util.LocalCatalogAndFavoritesStore
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}

sealed interface AiCompatUiState {
    data object Idle : AiCompatUiState
    data object Analyzing : AiCompatUiState
    data class Success(val report: CompatibilityReport) : AiCompatUiState
    data class Error(val message: String) : AiCompatUiState
}

sealed interface DevGameDraftUiState {
    data object Idle : DevGameDraftUiState
    data object Generating : DevGameDraftUiState
    data class Ready(
        val dossier: GameDossier,
        val artGeneratedByAi: Boolean,
        val artworkError: String? = null,
        val isRegeneratingArt: Boolean = false
    ) : DevGameDraftUiState
    data class Error(val message: String) : DevGameDraftUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class GamePulseViewModel(
    private val repository: GamePulseRepository,
    private val aiRepository: AiGameRepository,
    private val localStore: LocalCatalogAndFavoritesStore,
    private val currentUserId: String,
    private val currentUserDisplayName: String,
    private val currentUserEmail: String,
    private val isEmailVerified: Boolean,
    initialLanguage: AppLanguage,
    initialRegion: CreatorRegion,
    initialPlatforms: List<String>,
    initialGenres: List<String>
) : ViewModel() {

    private val _language = MutableStateFlow(initialLanguage)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _creatorRegion = MutableStateFlow(initialRegion)
    val creatorRegion: StateFlow<CreatorRegion> = _creatorRegion.asStateFlow()

    private val _isBootstrapping = MutableStateFlow(true)
    val isBootstrapping: StateFlow<Boolean> = _isBootstrapping.asStateFlow()

    private val _welcomeDismissed = MutableStateFlow(localStore.isOnboardingCompleted(currentUserId))
    val welcomeDismissed: StateFlow<Boolean> = _welcomeDismissed.asStateFlow()

    private val _resolvedEmail = MutableStateFlow(currentUserEmail.trim().lowercase())
    val resolvedEmail: StateFlow<String> = _resolvedEmail.asStateFlow()

    private val _resolvedEmailVerified = MutableStateFlow(isEmailVerified)
    private val _claimedDeveloperLocally = MutableStateFlow(false)

    private val recentAiTimestampsMs = ArrayDeque<Long>()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _aiCompatState = MutableStateFlow<AiCompatUiState>(AiCompatUiState.Idle)
    val aiCompatState: StateFlow<AiCompatUiState> = _aiCompatState.asStateFlow()

    private val _activeThreadId = MutableStateFlow<String?>(null)
    private val _activeTradeChatId = MutableStateFlow<String?>(null)
    private val _activePostIdForComments = MutableStateFlow<String?>(null)

    private val _persistedDiscoveredGames = MutableStateFlow(localStore.loadDiscoveredGames())
    private val _onlineDiscoveredGames = MutableStateFlow<List<GameDossier>>(emptyList())
    private val _isDiscoveringOnlineGames = MutableStateFlow(false)
    val isDiscoveringOnlineGames: StateFlow<Boolean> = _isDiscoveringOnlineGames.asStateFlow()
    private var onlineDiscoveryPage = 0
    private val _localFavorites = MutableStateFlow(localStore.loadLocalFavorites(currentUserId))
    private val _optimisticSavedOverrides = MutableStateFlow<Map<String, Boolean>>(emptyMap())

    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private val _isAiChatReplying = MutableStateFlow(false)
    val isAiChatReplying: StateFlow<Boolean> = _isAiChatReplying.asStateFlow()

    private val _buildingCardForMessageId = MutableStateFlow<String?>(null)
    val buildingCardForMessageId: StateFlow<String?> = _buildingCardForMessageId.asStateFlow()

    private val _sellerContactsByPostId = MutableStateFlow<Map<String, SellerContactPrivate?>>(emptyMap())
    val sellerContactsByPostId: StateFlow<Map<String, SellerContactPrivate?>> = _sellerContactsByPostId.asStateFlow()

    private val _devGameDraftState = MutableStateFlow<DevGameDraftUiState>(DevGameDraftUiState.Idle)
    val devGameDraftState: StateFlow<DevGameDraftUiState> = _devGameDraftState.asStateFlow()

    private val _isSavingDevConfig = MutableStateFlow(false)
    val isSavingDevConfig: StateFlow<Boolean> = _isSavingDevConfig.asStateFlow()

    private val _viewedAuthorProfileState = MutableStateFlow<DataState<UserProfile?>>(DataState.Loading)
    val viewedAuthorProfileState: StateFlow<DataState<UserProfile?>> = _viewedAuthorProfileState.asStateFlow()

    private var lastSyncedDevKey: String? = null
    private val _streamRetryTrigger = MutableStateFlow(0)

    fun retryFailedStreams() {
        _streamRetryTrigger.value += 1
    }

    private fun <T> Flow<T>.toResilientDataState(
        streamName: String,
        fallbackErrorMessage: String,
        refreshAuthOnPermissionDenied: Boolean = false
    ): Flow<DataState<T>> = this
        .map<T, DataState<T>> { DataState.Success(it) }
        .retryWhen { cause, attempt ->
            val fsErr = unwrapFirestoreError(cause)
            val isRecoverable = fsErr != null && fsErr.code in setOf(
                FirebaseFirestoreException.Code.UNAVAILABLE,
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
                FirebaseFirestoreException.Code.ABORTED,
                FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED,
                FirebaseFirestoreException.Code.PERMISSION_DENIED
            )
            if (isRecoverable && attempt < 3) {
                delay(650L * (attempt + 1))
                if (refreshAuthOnPermissionDenied && fsErr.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    runCatching { syncAuthClaimsAndDeveloperConfig(forceRefreshToken = false) }
                }
                true
            } else {
                false
            }
        }
        .catch { error ->
            val fsErr = unwrapFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            Log.w(TAG, "Error observing $streamName", root)
            emit(DataState.Error(root.message ?: fallbackErrorMessage))
        }

    val developerConfigState: StateFlow<DataState<DeveloperConfig?>> =
        _streamRetryTrigger.flatMapLatest {
            repository.observeDeveloperConfig(currentUserId)
                .toResilientDataState("developer config", "Failed to load developer configuration")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val isDeveloperState: StateFlow<Boolean> = combine(
        developerConfigState,
        _resolvedEmail,
        _resolvedEmailVerified,
        _claimedDeveloperLocally
    ) { state, email, verified, claimedLocally ->
        val devCfg = (state as? DataState.Success)?.data
        claimedLocally ||
            devCfg.isDeveloperUid(currentUserId) ||
            isAuthorizedDeveloperEmail(email, verified, devCfg?.developerEmail)
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        isAuthorizedDeveloperEmail(currentUserEmail, isEmailVerified)
    )

    val userProfileState: StateFlow<DataState<UserProfile?>> =
        _streamRetryTrigger.flatMapLatest {
            repository.observeUserProfile(currentUserId)
                .map { profile ->
                    if (profile != null) {
                        _language.value = AppLanguage.fromCode(profile.preferredLanguage)
                        _creatorRegion.value = CreatorRegion.fromCode(profile.creatorRegion)
                        if (profile.onboardingCompleted) {
                            localStore.setOnboardingCompleted(currentUserId, true)
                            _welcomeDismissed.value = true
                        }
                    }
                    profile
                }
                .toResilientDataState("user profile", "Failed to load profile")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val savedGamesState: StateFlow<DataState<List<SavedGame>>> =
        _streamRetryTrigger.flatMapLatest {
            repository.observeSavedGames(currentUserId)
                .toResilientDataState("saved games", "Failed to load saved games")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val effectiveSavedIds: StateFlow<Set<String>> = combine(
        savedGamesState,
        _localFavorites,
        _optimisticSavedOverrides
    ) { savedState, localFavs, overrides ->
        val merged = LinkedHashSet<String>()
        (savedState as? DataState.Success)?.data?.forEach { merged.add(it.id) }
        localFavs.forEach { merged.add(it.id) }
        overrides.forEach { (id, isSaved) ->
            if (isSaved) merged.add(id) else merged.remove(id)
        }
        merged.toSet()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val storeItemsState: StateFlow<DataState<List<StoreItem>>> =
        _streamRetryTrigger.flatMapLatest {
            repository.observeStoreItems(currentUserId)
                .toResilientDataState("store items", "Failed to load store offers")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val catalogGamesState: StateFlow<DataState<List<SavedGame>>> =
        _streamRetryTrigger.flatMapLatest {
            repository.observeCatalogGames(currentUserId)
                .map<List<SavedGame>, DataState<List<SavedGame>>> { DataState.Success(it) }
                .catch { error ->
                    val fsErr = unwrapFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing global catalog_games", fsErr ?: error)
                    emit(DataState.Success(emptyList()))
                }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val allCatalogGames: StateFlow<List<GameDossier>> = combine(
        savedGamesState,
        catalogGamesState,
        _localFavorites,
        _persistedDiscoveredGames,
        _onlineDiscoveredGames
    ) { savedState, catalogState, localFavs, discovered, onlineDiscovered ->
        val savedList = (savedState as? DataState.Success)?.data.orEmpty().map { it.toGameDossier() }
        val devCatalogList = (catalogState as? DataState.Success)?.data.orEmpty().map { it.toGameDossier() }
        val merged = LinkedHashMap<String, GameDossier>()
        // 1. Curated catalog authoritative entries first
        GlobalGamesCatalog.games.forEach { merged[it.id] = it }
        // 2. Global Developer-added / updated games (/catalog_games) — authoritative shared source!
        devCatalogList.forEach { catGame ->
            val existing = merged[catGame.id]
            if (existing == null) {
                merged[catGame.id] = catGame
            } else {
                merged[catGame.id] = existing.copy(
                    iconUrl = catGame.iconUrl.ifBlank { existing.iconUrl },
                    bannerUrl = catGame.bannerUrl.ifBlank { existing.bannerUrl },
                    subtitle = catGame.subtitle.ifBlank { existing.subtitle },
                    summary = catGame.summary.ifBlank { existing.summary }
                )
            }
        }
        // 3. Permanently persisted AI-discovered games
        discovered.forEach { if (!merged.containsKey(it.id)) merged[it.id] = it }
        // 4. Local & cloud Favorites
        localFavs.forEach { if (!merged.containsKey(it.id)) merged[it.id] = it }
        savedList.forEach { saved ->
            val existing = merged[saved.id]
            if (existing == null) {
                merged[saved.id] = saved
            } else if ((existing.iconUrl.isBlank() && saved.iconUrl.isNotBlank()) ||
                (existing.bannerUrl.isBlank() && saved.bannerUrl.isNotBlank())
            ) {
                merged[saved.id] = existing.copy(
                    iconUrl = existing.iconUrl.ifBlank { saved.iconUrl },
                    bannerUrl = existing.bannerUrl.ifBlank { saved.bannerUrl }
                )
            }
        }
        // 5. Continuously discovered real online games
        onlineDiscovered.forEach { if (!merged.containsKey(it.id)) merged[it.id] = it }
        merged.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), GlobalGamesCatalog.games)

    val userThreadsState: StateFlow<DataState<List<SupportThread>>> =
        _streamRetryTrigger.flatMapLatest {
            repository.observeUserSupportThreads(currentUserId)
                .toResilientDataState("user threads", "Failed to load support messages")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val developerInboxState: StateFlow<DataState<List<SupportThread>>> =
        combine(isDeveloperState, _isBootstrapping, _streamRetryTrigger) { isDev, bootstrapping, _ ->
            Pair(isDev, bootstrapping)
        }.flatMapLatest { (isDev, bootstrapping) ->
            when {
                isDev && bootstrapping -> flowOf(DataState.Loading)
                isDev -> repository.observeDeveloperInboxThreads(currentUserId)
                    .toResilientDataState(
                        streamName = "developer inbox",
                        fallbackErrorMessage = "Failed to load developer inbox",
                        refreshAuthOnPermissionDenied = true
                    )
                else -> flowOf(DataState.Success(emptyList()))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val activeThreadMessagesState: StateFlow<DataState<List<SupportMessage>>> =
        combine(_activeThreadId, isDeveloperState) { threadId, isDev ->
            Pair(threadId, isDev)
        }.flatMapLatest { (threadId, isDev) ->
            if (threadId.isNullOrBlank()) {
                flowOf(DataState.Success(emptyList()))
            } else {
                repository.observeThreadMessages(threadId, currentUserId, isDev)
                    .toResilientDataState("thread messages", "Failed to load messages")
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val communityPostsState: StateFlow<DataState<List<CommunityPost>>> =
        _streamRetryTrigger.flatMapLatest {
            repository.observeCommunityPosts(currentUserId)
                .toResilientDataState("community posts", "Failed to load community feed")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val communityLikesState: StateFlow<DataState<List<CommunityLike>>> =
        _streamRetryTrigger.flatMapLatest {
            repository.observeCommunityLikes(currentUserId)
                .toResilientDataState("community likes", "Failed to load likes")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val activePostCommentsState: StateFlow<DataState<List<CommunityComment>>> =
        _activePostIdForComments.flatMapLatest { postId ->
            if (postId.isNullOrBlank()) {
                flowOf(DataState.Success(emptyList()))
            } else {
                repository.observePostComments(postId, currentUserId)
                    .toResilientDataState("post comments", "Failed to load comments")
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val tradeChatsState: StateFlow<DataState<List<TradeChat>>> =
        combine(isDeveloperState, _isBootstrapping, _streamRetryTrigger) { isDev, bootstrapping, _ ->
            Pair(isDev, bootstrapping)
        }.flatMapLatest { (isDev, bootstrapping) ->
            if (bootstrapping) {
                flowOf(DataState.Loading)
            } else {
                val flowSource = if (isDev) {
                    repository.observeDeveloperTradeChats(currentUserId)
                } else {
                    repository.observeUserTradeChats(currentUserId)
                }
                flowSource.toResilientDataState(
                    streamName = "trade chats",
                    fallbackErrorMessage = "Failed to load trade chats",
                    refreshAuthOnPermissionDenied = isDev
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val activeTradeChatMessagesState: StateFlow<DataState<List<TradeMessage>>> =
        combine(_activeTradeChatId, isDeveloperState) { chatId, isDev ->
            Pair(chatId, isDev)
        }.flatMapLatest { (chatId, isDev) ->
            if (chatId.isNullOrBlank()) {
                flowOf(DataState.Success(emptyList()))
            } else {
                repository.observeTradeMessages(chatId, currentUserId, isDev)
                    .map<List<TradeMessage>, DataState<List<TradeMessage>>> { DataState.Success(it) }
                    .catch { error ->
                        val fsErr = unwrapFirestoreError(error)
                        if (fsErr == null && error is CancellationException) throw error
                        val root = fsErr ?: error
                        Log.w(TAG, "Error observing trade chat messages", root)
                        emit(DataState.Error(root.message ?: "Failed to load trade messages"))
                    }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val activeHeldPiiState: StateFlow<Map<String, HeldPiiRecord>> =
        combine(_activeTradeChatId, isDeveloperState) { chatId, isDev ->
            Pair(chatId, isDev)
        }.flatMapLatest { (chatId, isDev) ->
            if (chatId.isNullOrBlank() || !isDev) {
                flowOf(emptyMap())
            } else {
                repository.observeHeldPiiRecords(chatId, currentUserId)
                    .map { list -> list.associateBy { it.messageId.ifBlank { it.id } } }
                    .catch { emit(emptyMap()) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    init {
        viewModelScope.launch {
            try {
                withTimeoutOrNull(6_000L) {
                    syncAuthClaimsAndDeveloperConfig(forceRefreshToken = false)
                    repository.bootstrapUserProfileIfMissing(
                        displayName = currentUserDisplayName.ifBlank { "Player" },
                        preferredLanguage = initialLanguage.code,
                        creatorRegion = initialRegion.code,
                        favoritePlatforms = initialPlatforms,
                        favoriteGenres = initialGenres
                    )
                }
            } finally {
                _isBootstrapping.value = false
            }
        }
        viewModelScope.launch {
            combine(developerConfigState, _resolvedEmail, _resolvedEmailVerified) { state, email, verified ->
                Triple(state, email, verified)
            }.collect { (state, email, verified) ->
                if (state is DataState.Success) {
                    val devCfg = state.data
                    val needsFirstClaim = devCfg == null || devCfg.claimEpoch < DeveloperDefaults.CURRENT_CLAIM_EPOCH
                    val isEmailMatch = devCfg != null &&
                        !devCfg.isDeveloperUid(currentUserId) &&
                        isAuthorizedDeveloperEmail(email, verified, devCfg.developerEmail)
                    if (needsFirstClaim || isEmailMatch) {
                        val syncKey = "$email|$verified|${devCfg?.developerEmail.orEmpty()}|${devCfg?.claimEpoch ?: -1}|${devCfg?.authorizedUids?.size ?: 0}"
                        if (lastSyncedDevKey != syncKey) {
                            val claimRes = repository.ensureDeveloperConfigAndClaimIfFirst(
                                userEmail = email,
                                isEmailVerified = verified,
                                defaultDeveloperName = currentUserDisplayName.ifBlank { DeveloperDefaults.DEVELOPER_NAME },
                                defaultStoreTitle = DeveloperDefaults.STORE_TITLE,
                                defaultStoreSubtitle = DeveloperDefaults.STORE_SUBTITLE,
                                defaultStoreUrl = DeveloperDefaults.STORE_URL,
                                defaultWhatsapp = DeveloperDefaults.WHATSAPP_NUMBER,
                                defaultFacebookUrl = DeveloperDefaults.FACEBOOK_URL,
                                defaultInstagramUrl = DeveloperDefaults.INSTAGRAM_URL,
                                defaultInstapayUrl = DeveloperDefaults.INSTAPAY_URL
                            )
                            if (claimRes.isSuccess) {
                                lastSyncedDevKey = syncKey
                            }
                            if (claimRes.getOrNull() == true) {
                                _claimedDeveloperLocally.value = true
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun syncAuthClaimsAndDeveloperConfig(forceRefreshToken: Boolean): Boolean {
        val user = Firebase.auth.currentUser
        if (user != null) {
            runCatching { user.reload().await() }
            val tokenResult = runCatching { user.getIdToken(forceRefreshToken).await() }.getOrNull()
            val claimsEmail = (tokenResult?.claims?.get("email") as? String)?.trim()?.lowercase().orEmpty()
            val providerEmail = user.providerData
                .firstOrNull { !it.email.isNullOrBlank() }
                ?.email?.trim()?.lowercase().orEmpty()
            val freshEmail = claimsEmail
                .ifBlank { user.email?.trim()?.lowercase().orEmpty() }
                .ifBlank { providerEmail }
                .ifBlank { currentUserEmail.trim().lowercase() }
            val claimsVerified = tokenResult?.claims?.get("email_verified") as? Boolean == true
            val hasGoogleProvider = user.providerData.any {
                it.providerId == "google.com" && it.email?.trim()?.equals(freshEmail, ignoreCase = true) == true
            }
            val freshVerified = user.isEmailVerified || claimsVerified || (hasGoogleProvider && freshEmail.isNotBlank())

            _resolvedEmail.value = freshEmail
            _resolvedEmailVerified.value = freshVerified
        }

        val emailNow = _resolvedEmail.value
        val verifiedNow = _resolvedEmailVerified.value
        val claimRes = repository.ensureDeveloperConfigAndClaimIfFirst(
            userEmail = emailNow,
            isEmailVerified = verifiedNow,
            defaultDeveloperName = currentUserDisplayName.ifBlank { DeveloperDefaults.DEVELOPER_NAME },
            defaultStoreTitle = DeveloperDefaults.STORE_TITLE,
            defaultStoreSubtitle = DeveloperDefaults.STORE_SUBTITLE,
            defaultStoreUrl = DeveloperDefaults.STORE_URL,
            defaultWhatsapp = DeveloperDefaults.WHATSAPP_NUMBER,
            defaultFacebookUrl = DeveloperDefaults.FACEBOOK_URL,
            defaultInstagramUrl = DeveloperDefaults.INSTAGRAM_URL,
            defaultInstapayUrl = DeveloperDefaults.INSTAPAY_URL
        )
        val claimedNow = claimRes.getOrNull() == true
        if (claimedNow) {
            _claimedDeveloperLocally.value = true
        }
        val devCfg = (developerConfigState.value as? DataState.Success)?.data
        return claimedNow ||
            devCfg.isDeveloperUid(currentUserId) ||
            isAuthorizedDeveloperEmail(emailNow, verifiedNow, devCfg?.developerEmail)
    }

    fun refreshDeveloperAccess() {
        viewModelScope.launch {
            val verifiedNow = syncAuthClaimsAndDeveloperConfig(forceRefreshToken = true)
            val isAr = _language.value == AppLanguage.ARABIC
            val emailNow = _resolvedEmail.value
            _statusMessage.value = if (verifiedNow) {
                if (isAr) "تم التحقق من صلاحية المطور الرسمي" else "Official Developer access verified"
            } else {
                if (isAr) {
                    "الحساب الحالي ($emailNow) ليس ضمن صلاحيات المطور"
                } else {
                    "Signed-in account ($emailNow) is a standard player account"
                }
            }
        }
    }

    fun isOfficialDeveloper(): Boolean = isDeveloperState.value

    fun findGameById(gameId: String): GameDossier? {
        return allCatalogGames.value.firstOrNull { it.id == gameId }
            ?: GlobalGamesCatalog.findById(gameId)
    }

    fun findCatalogGameByTitle(queryTitle: String): GameDossier? {
        val norm = normalizeTitleKey(queryTitle)
        if (norm.isBlank()) return null
        val catalog = allCatalogGames.value
        return catalog.firstOrNull {
            normalizeTitleKey(it.title) == norm ||
                normalizeTitleKey(it.titleAr) == norm ||
                normalizeTitleKey(it.id.replace("_", " ")) == norm
        } ?: catalog.firstOrNull {
            val t = normalizeTitleKey(it.title)
            val tAr = normalizeTitleKey(it.titleAr)
            (t.length >= 4 && (norm.contains(t) || t.contains(norm))) ||
                (tAr.length >= 4 && (norm.contains(tAr) || tAr.contains(norm)))
        }
    }

    private fun normalizeTitleKey(raw: String): String {
        return raw.trim()
            .lowercase()
            .replace(Regex("[\\p{Punct}\\s]+"), " ")
            .trim()
    }

    fun setLanguage(newLang: AppLanguage) {
        _language.value = newLang
        val existingProfile = (userProfileState.value as? DataState.Success)?.data
        viewModelScope.launch {
            repository.saveOrUpdateUserProfile(
                displayName = existingProfile?.displayName ?: currentUserDisplayName.ifBlank { "Player" },
                preferredLanguage = newLang.code,
                creatorRegion = existingProfile?.creatorRegion ?: _creatorRegion.value.code,
                favoritePlatforms = existingProfile?.favoritePlatforms ?: emptyList(),
                favoriteGenres = existingProfile?.favoriteGenres ?: emptyList(),
                onboardingCompleted = existingProfile?.onboardingCompleted ?: true
            )
        }
    }

    fun setCreatorRegion(newRegion: CreatorRegion) {
        _creatorRegion.value = newRegion
        val existingProfile = (userProfileState.value as? DataState.Success)?.data
        viewModelScope.launch {
            repository.saveOrUpdateUserProfile(
                displayName = existingProfile?.displayName ?: currentUserDisplayName.ifBlank { "Player" },
                preferredLanguage = existingProfile?.preferredLanguage ?: _language.value.code,
                creatorRegion = newRegion.code,
                favoritePlatforms = existingProfile?.favoritePlatforms ?: emptyList(),
                favoriteGenres = existingProfile?.favoriteGenres ?: emptyList(),
                onboardingCompleted = existingProfile?.onboardingCompleted ?: true
            )
        }
    }

    fun updateUserAccountDetails(
        displayName: String,
        creatorRegion: CreatorRegion,
        favoritePlatforms: List<String>,
        favoriteGenres: List<String>,
        bio: String? = null,
        photoBase64: String? = null,
        profileBannerBase64: String? = null,
        currentlyPlayingGameIds: List<String>? = null,
        onDone: () -> Unit = {}
    ) {
        _creatorRegion.value = creatorRegion
        val existingProfile = (userProfileState.value as? DataState.Success)?.data
        viewModelScope.launch {
            val res = repository.saveOrUpdateUserProfile(
                displayName = displayName.trim().ifBlank {
                    existingProfile?.displayName ?: currentUserDisplayName.ifBlank { "Player" }
                },
                preferredLanguage = _language.value.code,
                creatorRegion = creatorRegion.code,
                favoritePlatforms = favoritePlatforms,
                favoriteGenres = favoriteGenres,
                onboardingCompleted = existingProfile?.onboardingCompleted ?: true,
                bio = bio,
                photoBase64 = photoBase64,
                profileBannerBase64 = profileBannerBase64,
                currentlyPlayingGameIds = currentlyPlayingGameIds
            )
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "تم حفظ تعديلات الحساب"
                } else {
                    "Account details updated"
                }
                onDone()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update account"
            }
        }
    }

    fun completeUserWelcome() {
        localStore.setOnboardingCompleted(currentUserId, true)
        _welcomeDismissed.value = true
        val existingProfile = (userProfileState.value as? DataState.Success)?.data
        viewModelScope.launch {
            repository.saveOrUpdateUserProfile(
                displayName = existingProfile?.displayName ?: currentUserDisplayName.ifBlank { "Player" },
                preferredLanguage = _language.value.code,
                creatorRegion = _creatorRegion.value.code,
                favoritePlatforms = existingProfile?.favoritePlatforms ?: emptyList(),
                favoriteGenres = existingProfile?.favoriteGenres ?: emptyList(),
                onboardingCompleted = true
            )
        }
    }

    fun saveDeveloperWelcomeConfig(
        devName: String,
        storeTitle: String,
        storeSubtitle: String,
        storeUrl: String,
        whatsappNumber: String,
        facebookUrl: String,
        instagramUrl: String,
        tiktokUrl: String = "",
        twitterUrl: String = "",
        instapayUrl: String,
        onDone: () -> Unit
    ) {
        val isAr = _language.value == AppLanguage.ARABIC
        if (devName.trim().isEmpty()) {
            _statusMessage.value = if (isAr) "يرجى إدخال اسم المطور" else "Please enter developer name"
            return
        }
        if (storeTitle.trim().isEmpty()) {
            _statusMessage.value = if (isAr) "يرجى إدخال اسم المتجر" else "Please enter store title"
            return
        }
        if (whatsappNumber.trim().length < 4) {
            _statusMessage.value = if (isAr) "يرجى إدخال رقم واتساب صحيح (4 أرقام على الأقل)" else "Please enter a valid WhatsApp number (at least 4 characters)"
            return
        }
        if (_isSavingDevConfig.value) return
        _isSavingDevConfig.value = true
        viewModelScope.launch {
            try {
                // Ensure current claimEpoch is established before saving developer config
                syncAuthClaimsAndDeveloperConfig(forceRefreshToken = false)
                val existingEmail = (developerConfigState.value as? DataState.Success)?.data?.developerEmail.orEmpty()
                val resolvedDevEmail = _resolvedEmail.value.ifBlank { existingEmail }
                val res = repository.updateDeveloperStoreConfig(
                    developerEmail = resolvedDevEmail,
                    developerName = devName,
                    storeTitle = storeTitle,
                    storeSubtitle = storeSubtitle,
                    storeUrl = storeUrl,
                    whatsappNumber = whatsappNumber,
                    facebookUrl = facebookUrl,
                    instagramUrl = instagramUrl,
                    tiktokUrl = tiktokUrl,
                    twitterUrl = twitterUrl,
                    instapayUrl = instapayUrl
                )
                if (res.isSuccess) {
                    completeUserWelcome()
                    _statusMessage.value = if (isAr) {
                        "تم حفظ إعدادات المطور والمتجر"
                    } else {
                        "Developer & Store settings saved"
                    }
                    onDone()
                } else {
                    _statusMessage.value = res.exceptionOrNull()?.localizedMessage
                        ?: if (isAr) "تعذر حفظ بيانات المطور" else "Failed to update settings"
                }
            } finally {
                _isSavingDevConfig.value = false
            }
        }
    }

    /** Updates ONLY Store identity fields while leaving Developer profile & official links untouched. */
    fun saveStoreSettingsOnly(
        storeTitle: String,
        storeSubtitle: String,
        storeUrl: String,
        onDone: () -> Unit
    ) {
        val isAr = _language.value == AppLanguage.ARABIC
        if (storeTitle.trim().isEmpty()) {
            _statusMessage.value = if (isAr) "يرجى إدخال اسم المتجر" else "Please enter store title"
            return
        }
        if (_isSavingDevConfig.value) return
        _isSavingDevConfig.value = true
        viewModelScope.launch {
            try {
                syncAuthClaimsAndDeveloperConfig(forceRefreshToken = false)
                val current = (developerConfigState.value as? DataState.Success)?.data
                val resolvedDevEmail = _resolvedEmail.value.ifBlank { current?.developerEmail.orEmpty() }
                val res = repository.updateDeveloperStoreConfig(
                    developerEmail = resolvedDevEmail,
                    developerName = current?.developerName?.takeIf { it.isNotBlank() }
                        ?: DeveloperDefaults.DEVELOPER_NAME,
                    storeTitle = storeTitle,
                    storeSubtitle = storeSubtitle,
                    storeUrl = storeUrl,
                    whatsappNumber = current?.whatsappNumber?.takeIf { it.length >= 4 }
                        ?: DeveloperDefaults.WHATSAPP_NUMBER,
                    facebookUrl = current?.facebookUrl ?: DeveloperDefaults.FACEBOOK_URL,
                    instagramUrl = current?.instagramUrl ?: DeveloperDefaults.INSTAGRAM_URL,
                    tiktokUrl = current?.tiktokUrl ?: DeveloperDefaults.TIKTOK_URL,
                    twitterUrl = current?.twitterUrl ?: DeveloperDefaults.TWITTER_URL,
                    instapayUrl = current?.instapayUrl ?: DeveloperDefaults.INSTAPAY_URL
                )
                if (res.isSuccess) {
                    _statusMessage.value = if (isAr) {
                        "تم حفظ إعدادات المتجر"
                    } else {
                        "Store settings saved"
                    }
                    onDone()
                } else {
                    _statusMessage.value = res.exceptionOrNull()?.localizedMessage
                        ?: if (isAr) "تعذر حفظ إعدادات المتجر" else "Failed to save store settings"
                }
            } finally {
                _isSavingDevConfig.value = false
            }
        }
    }

    /** Updates Store banner, visibility, scale mode, grid columns, and package badges. */
    fun saveStoreDisplaySettings(
        storeBannerBase64: String? = null,
        storeBannerVisible: Boolean? = null,
        storeBannerScaleMode: String? = null,
        storeGridColumns: Int? = null,
        storeShowPackageBadges: Boolean? = null,
        onDone: () -> Unit = {}
    ) {
        val isAr = _language.value == AppLanguage.ARABIC
        if (_isSavingDevConfig.value) return
        _isSavingDevConfig.value = true
        viewModelScope.launch {
            try {
                syncAuthClaimsAndDeveloperConfig(forceRefreshToken = false)
                val res = repository.updateStoreDisplaySettings(
                    storeBannerBase64 = storeBannerBase64,
                    storeBannerVisible = storeBannerVisible,
                    storeBannerScaleMode = storeBannerScaleMode,
                    storeGridColumns = storeGridColumns,
                    storeShowPackageBadges = storeShowPackageBadges
                )
                if (res.isSuccess) {
                    _statusMessage.value = if (isAr) {
                        "تم تحديث مظهر وبنر المتجر"
                    } else {
                        "Store banner & appearance updated"
                    }
                    onDone()
                } else {
                    _statusMessage.value = res.exceptionOrNull()?.localizedMessage
                        ?: if (isAr) "تعذر حفظ إعدادات مظهر المتجر" else "Failed to save store appearance"
                }
            } finally {
                _isSavingDevConfig.value = false
            }
        }
    }

    /** Updates Store games visibility (hidden), pinned/featured order, and custom store-only games. */
    fun saveStoreGamesSettings(
        hiddenGames: List<String>,
        featuredGames: List<String>,
        customGames: List<StoreCustomGameSpec>,
        onDone: () -> Unit = {}
    ) {
        val isAr = _language.value == AppLanguage.ARABIC
        viewModelScope.launch {
            syncAuthClaimsAndDeveloperConfig(forceRefreshToken = false)
            val res = repository.updateStoreGamesSettings(
                hiddenGames = hiddenGames,
                featuredGames = featuredGames,
                customGames = customGames
            )
            if (res.isSuccess) {
                _statusMessage.value = if (isAr) {
                    "تم تحديث إعدادات ألعاب المتجر"
                } else {
                    "Store games settings saved"
                }
                onDone()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage
                    ?: if (isAr) "تعذر حفظ إعدادات ألعاب المتجر" else "Failed to update store games"
            }
        }
    }

    /** Duplicates an existing store package/bundle so developer can create tiers rapidly. */
    fun duplicateStoreItem(item: StoreItem) {
        val isAr = _language.value == AppLanguage.ARABIC
        val copySuffix = if (isAr) " (نسخة)" else " (Copy)"
        val copyTitle = (item.title.trim() + copySuffix).take(120)
        viewModelScope.launch {
            val res = repository.upsertStoreItem(
                itemId = null,
                title = copyTitle,
                gameTitle = item.gameTitle,
                gameIconUrl = item.gameIconUrl,
                category = item.category,
                priceText = item.priceText,
                description = item.description,
                accountProvider = item.accountProvider,
                inStock = item.inStock
            )
            _statusMessage.value = if (res.isSuccess) {
                if (isAr) "تم نسخ الحزمة بنجاح" else "Package duplicated"
            } else {
                res.exceptionOrNull()?.localizedMessage
                    ?: if (isAr) "تعذر نسخ الحزمة" else "Failed to duplicate package"
            }
        }
    }

    /** Bulk-updates stock availability for a filtered list of store packages. */
    fun setStoreItemsStockBulk(items: List<StoreItem>, inStock: Boolean) {
        val targets = items.filter { it.inStock != inStock }
        if (targets.isEmpty()) return
        val isAr = _language.value == AppLanguage.ARABIC
        viewModelScope.launch {
            var updated = 0
            targets.forEach { item ->
                val res = repository.upsertStoreItem(
                    itemId = item.id,
                    title = item.title,
                    gameTitle = item.gameTitle,
                    gameIconUrl = item.gameIconUrl,
                    category = item.category,
                    priceText = item.priceText,
                    description = item.description,
                    accountProvider = item.accountProvider,
                    inStock = inStock
                )
                if (res.isSuccess) updated++
            }
            _statusMessage.value = if (isAr) {
                if (inStock) "تم تفعيل توفر $updated حزمة" else "تم إيقاف توفر $updated حزمة"
            } else {
                if (inStock) "Enabled stock for $updated packages" else "Paused stock for $updated packages"
            }
        }
    }

    /** Updates ONLY Developer profile & official social/support links while leaving Store settings untouched. */
    fun saveDeveloperProfileOnly(
        devName: String,
        whatsappNumber: String,
        facebookUrl: String,
        instagramUrl: String,
        tiktokUrl: String,
        twitterUrl: String,
        instapayUrl: String,
        onDone: () -> Unit
    ) {
        val isAr = _language.value == AppLanguage.ARABIC
        if (devName.trim().isEmpty()) {
            _statusMessage.value = if (isAr) "يرجى إدخال اسم المطور" else "Please enter developer name"
            return
        }
        if (whatsappNumber.trim().length < 4) {
            _statusMessage.value = if (isAr) "يرجى إدخال رقم واتساب صحيح (4 أرقام على الأقل)" else "Please enter a valid WhatsApp number (at least 4 characters)"
            return
        }
        if (_isSavingDevConfig.value) return
        _isSavingDevConfig.value = true
        viewModelScope.launch {
            try {
                syncAuthClaimsAndDeveloperConfig(forceRefreshToken = false)
                val current = (developerConfigState.value as? DataState.Success)?.data
                val resolvedDevEmail = _resolvedEmail.value.ifBlank { current?.developerEmail.orEmpty() }
                val res = repository.updateDeveloperStoreConfig(
                    developerEmail = resolvedDevEmail,
                    developerName = devName,
                    storeTitle = current?.storeTitle?.takeIf { it.isNotBlank() }
                        ?: DeveloperDefaults.STORE_TITLE,
                    storeSubtitle = current?.storeSubtitle ?: DeveloperDefaults.STORE_SUBTITLE,
                    storeUrl = current?.storeUrl ?: DeveloperDefaults.STORE_URL,
                    whatsappNumber = whatsappNumber,
                    facebookUrl = facebookUrl,
                    instagramUrl = instagramUrl,
                    tiktokUrl = tiktokUrl,
                    twitterUrl = twitterUrl,
                    instapayUrl = instapayUrl
                )
                if (res.isSuccess) {
                    _statusMessage.value = if (isAr) {
                        "تم حفظ إعدادات المطور"
                    } else {
                        "Developer settings saved"
                    }
                    onDone()
                } else {
                    _statusMessage.value = res.exceptionOrNull()?.localizedMessage
                        ?: if (isAr) "تعذر حفظ بيانات المطور" else "Failed to update developer settings"
                }
            } finally {
                _isSavingDevConfig.value = false
            }
        }
    }

    fun generateNewGameDraftWithAi(rawGameName: String) {
        if (!isOfficialDeveloper()) return
        val clean = rawGameName.trim()
        if (clean.isEmpty()) return
        _devGameDraftState.value = DevGameDraftUiState.Generating
        viewModelScope.launch {
            val isAr = _language.value == AppLanguage.ARABIC
            val res = aiRepository.buildDeveloperCatalogDraft(
                gameName = clean,
                isArabic = isAr
            )
            res.fold(
                onSuccess = { draft ->
                    _devGameDraftState.value = DevGameDraftUiState.Ready(
                        dossier = draft.dossier,
                        artGeneratedByAi = draft.artGeneratedByAi,
                        artworkError = draft.artworkError
                    )
                },
                onFailure = { err ->
                    _devGameDraftState.value = DevGameDraftUiState.Error(
                        err.localizedMessage ?: if (isAr) "تعذر إنشاء اللعبة بالذكاء الاصطناعي" else "AI game creation failed"
                    )
                }
            )
        }
    }

    fun regenerateDraftArtwork(gameTitle: String, genre: String) {
        val currentReady = _devGameDraftState.value as? DevGameDraftUiState.Ready ?: return
        if (currentReady.isRegeneratingArt) return
        _devGameDraftState.value = currentReady.copy(isRegeneratingArt = true, artworkError = null)
        viewModelScope.launch {
            val artRes = aiRepository.generateGameArtwork(gameTitle = gameTitle, genre = genre)
            artRes.fold(
                onSuccess = { dataUri ->
                    val updatedDossier = currentReady.dossier.copy(
                        iconUrl = dataUri,
                        bannerUrl = currentReady.dossier.bannerUrl.ifBlank { dataUri }
                    )
                    _devGameDraftState.value = DevGameDraftUiState.Ready(
                        dossier = updatedDossier,
                        artGeneratedByAi = true,
                        artworkError = null,
                        isRegeneratingArt = false
                    )
                },
                onFailure = { err ->
                    _devGameDraftState.value = currentReady.copy(
                        isRegeneratingArt = false,
                        artworkError = err.localizedMessage ?: "AI image generation failed"
                    )
                }
            )
        }
    }

    fun saveDeveloperCatalogGame(dossier: GameDossier, onDone: () -> Unit) {
        if (!isOfficialDeveloper()) return
        val isAr = _language.value == AppLanguage.ARABIC
        viewModelScope.launch {
            val res = repository.upsertCatalogGame(dossier)
            if (res.isSuccess) {
                localStore.upsertDiscoveredGame(dossier)
                _persistedDiscoveredGames.value = listOf(dossier) +
                    _persistedDiscoveredGames.value.filterNot { it.id == dossier.id }
                _statusMessage.value = if (isAr) {
                    "تمت إضافة اللعبة وربط أيقونتها بنظام زافيو"
                } else {
                    "Game added and linked across ZAVIO"
                }
                _devGameDraftState.value = DevGameDraftUiState.Idle
                onDone()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage
                    ?: if (isAr) "تعذر حفظ اللعبة" else "Failed to save game"
            }
        }
    }

    fun resetDevGameDraft() {
        _devGameDraftState.value = DevGameDraftUiState.Idle
    }

    fun resolvedPlayerDisplayName(): String {
        val profileName = (userProfileState.value as? DataState.Success)?.data?.displayName.orEmpty().trim()
        return profileName.ifBlank { currentUserDisplayName.trim() }
            .ifBlank { if (_language.value == AppLanguage.ARABIC) "صديقي" else "Player" }
    }

    fun launchAiDiscoveryFromSearch(
        query: String,
        specs: DeviceHardwareSpecs
    ) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty() || _isAiChatReplying.value) return
        val isAr = _language.value == AppLanguage.ARABIC
        val promptText = if (isAr) {
            "ابحث لي عن لعبة $cleanQuery واعرض ملفها"
        } else {
            "Tell me about the game $cleanQuery and build its profile"
        }
        sendAiChatMessage(
            rawText = promptText,
            autoBuildTitleFallback = cleanQuery,
            autoBuildSpecs = specs
        )
    }

    fun sendAiChatMessage(
        rawText: String,
        replacingErrorId: String? = null,
        autoBuildTitleFallback: String? = null,
        autoBuildSpecs: DeviceHardwareSpecs? = null
    ) {
        val rawTrimmed = rawText.trim()
        if (rawTrimmed.isEmpty() || _isAiChatReplying.value) return
        val isAr = _language.value == AppLanguage.ARABIC

        // Client-side abuse guard 1: max character length (500 chars)
        if (rawTrimmed.length > MAX_AI_MESSAGE_CHARS) {
            _statusMessage.value = if (isAr) {
                "الرسالة طويلة جداً (الحد الأقصى $MAX_AI_MESSAGE_CHARS حرفاً)."
            } else {
                "Message is too long (maximum $MAX_AI_MESSAGE_CHARS characters)."
            }
            return
        }

        // Client-side abuse guard 2: sliding window rate limit (max 8 messages / minute)
        if (replacingErrorId == null) {
            val nowMs = System.currentTimeMillis()
            while (recentAiTimestampsMs.isNotEmpty() && nowMs - recentAiTimestampsMs.first() > 60_000L) {
                recentAiTimestampsMs.removeFirst()
            }
            if (recentAiTimestampsMs.size >= MAX_AI_MESSAGES_PER_MIN) {
                _statusMessage.value = if (isAr) {
                    "أرسلت الكثير من الرسائل بسرعة، انتظر لحظة وحاول مجدداً."
                } else {
                    "You're sending messages too quickly. Please wait a moment."
                }
                return
            }
            recentAiTimestampsMs.addLast(nowMs)
        }

        val cleanText = rawTrimmed
        val baseHistory = if (replacingErrorId != null) {
            _aiChatMessages.value.filterNot { it.id == replacingErrorId }
        } else {
            _aiChatMessages.value
        }

        val streamingId = "ai_stream_${System.currentTimeMillis()}"
        if (replacingErrorId != null) {
            _aiChatMessages.value = baseHistory + AiChatMessage(
                id = streamingId,
                isUser = false,
                text = ""
            )
        } else {
            val userMsg = AiChatMessage(
                id = "user_${System.currentTimeMillis()}",
                isUser = true,
                text = cleanText
            )
            _aiChatMessages.value = baseHistory + userMsg + AiChatMessage(
                id = streamingId,
                isUser = false,
                text = ""
            )
        }
        _isAiChatReplying.value = true

        val playerName = resolvedPlayerDisplayName()
        viewModelScope.launch {
            val result = aiRepository.chatAboutGaming(
                history = baseHistory,
                userMessage = cleanText,
                userName = playerName,
                isArabic = _language.value == AppLanguage.ARABIC,
                onStreamDelta = { partial ->
                    _aiChatMessages.value = _aiChatMessages.value.map { m ->
                        if (m.id == streamingId) m.copy(text = partial) else m
                    }
                }
            )
            result.fold(
                onSuccess = { finalMsg ->
                    val resolvedTitle = finalMsg.suggestedGameTitle ?: autoBuildTitleFallback
                    val updatedMsg = finalMsg.copy(
                        id = streamingId,
                        suggestedGameTitle = resolvedTitle
                    )
                    _aiChatMessages.value = _aiChatMessages.value.map { m ->
                        if (m.id == streamingId) updatedMsg else m
                    }
                    _isAiChatReplying.value = false
                    if (!autoBuildTitleFallback.isNullOrBlank() && autoBuildSpecs != null) {
                        buildInlineGameDossierInChat(
                            messageId = streamingId,
                            gameTitle = resolvedTitle ?: autoBuildTitleFallback,
                            specs = autoBuildSpecs,
                            isInstalled = false
                        )
                    }
                },
                onFailure = { err ->
                    val detail = err.localizedMessage.orEmpty()
                    val isAppCheck = "app check" in detail.lowercase() || "403" in detail
                    val errText = if (_language.value == AppLanguage.ARABIC) {
                        if (isAppCheck) {
                            "تعذر التحقق من أمان التطبيق (App Check) على هذا التثبيت."
                        } else {
                            "تعذر الاتصال بالمساعد الذكي حالياً: ${detail.ifBlank { "تحقق من الإنترنت وحاول مجدداً" }}"
                        }
                    } else {
                        if (isAppCheck) {
                            "App Check attestation failed for this install."
                        } else {
                            "Could not reach AI assistant: ${detail.ifBlank { "Check your connection and retry" }}"
                        }
                    }
                    _aiChatMessages.value = _aiChatMessages.value.map { m ->
                        if (m.id == streamingId) {
                            m.copy(
                                text = errText,
                                isError = true,
                                retryPrompt = cleanText
                            )
                        } else m
                    }
                    _isAiChatReplying.value = false
                }
            )
        }
    }

    fun buildInlineGameDossierInChat(
        messageId: String,
        gameTitle: String,
        specs: DeviceHardwareSpecs,
        isInstalled: Boolean
    ) {
        val clean = gameTitle.trim()
        if (clean.isEmpty() || _buildingCardForMessageId.value != null) return
        val isAr = _language.value == AppLanguage.ARABIC
        val hwSummary = "${specs.deviceModel} • ${String.format(Locale.US, "%.0f", specs.totalRamGb)}GB RAM"
        val existingCatalogGame = findCatalogGameByTitle(clean)

        _buildingCardForMessageId.value = messageId
        viewModelScope.launch {
            if (existingCatalogGame != null) {
                localStore.upsertDiscoveredGame(existingCatalogGame)
                _aiChatMessages.value = _aiChatMessages.value.map { m ->
                    if (m.id == messageId) {
                        m.copy(
                            attachedDossier = existingCatalogGame,
                            hardwareBadge = hwSummary
                        )
                    } else m
                }
                val strategyRes = aiRepository.generateDeviceTailoredStrategy(
                    game = existingCatalogGame,
                    specs = specs,
                    isInstalled = isInstalled,
                    isArabic = isAr
                )
                val strategyText = strategyRes.getOrElse {
                    buildFallbackDeviceStrategy(existingCatalogGame, specs, isInstalled, isAr)
                }
                _aiChatMessages.value = _aiChatMessages.value.map { m ->
                    if (m.id == messageId) {
                        m.copy(
                            attachedDossier = existingCatalogGame,
                            hardwareBadge = hwSummary,
                            deviceStrategyNote = strategyText
                        )
                    } else m
                }
            } else {
                val result = aiRepository.researchGameDossier(
                    query = clean,
                    isArabic = isAr
                )
                result.fold(
                    onSuccess = { dossier ->
                        localStore.upsertDiscoveredGame(dossier)
                        _persistedDiscoveredGames.value = listOf(dossier) +
                            _persistedDiscoveredGames.value.filterNot { it.id == dossier.id }
                        _aiChatMessages.value = _aiChatMessages.value.map { m ->
                            if (m.id == messageId) {
                                m.copy(
                                    attachedDossier = dossier,
                                    hardwareBadge = hwSummary
                                )
                            } else m
                        }
                        val strategyRes = aiRepository.generateDeviceTailoredStrategy(
                            game = dossier,
                            specs = specs,
                            isInstalled = isInstalled,
                            isArabic = isAr
                        )
                        val strategyText = strategyRes.getOrElse {
                            buildFallbackDeviceStrategy(dossier, specs, isInstalled, isAr)
                        }
                        _aiChatMessages.value = _aiChatMessages.value.map { m ->
                            if (m.id == messageId) {
                                m.copy(
                                    attachedDossier = dossier,
                                    hardwareBadge = hwSummary,
                                    deviceStrategyNote = strategyText
                                )
                            } else m
                        }
                    },
                    onFailure = {
                        _statusMessage.value = if (isAr) {
                            "تعذر إنشاء ملف اللعبة حالياً، حاول مجدداً"
                        } else {
                            "Could not build game profile right now. Please retry."
                        }
                    }
                )
            }
            _buildingCardForMessageId.value = null
        }
    }

    private fun buildFallbackDeviceStrategy(
        game: GameDossier,
        specs: DeviceHardwareSpecs,
        isInstalled: Boolean,
        isArabic: Boolean
    ): String {
        val ramOk = specs.totalRamGb >= game.minRamGb
        val topTip = (if (isArabic) game.strategiesAr else game.strategies).firstOrNull().orEmpty()
        return if (isArabic) {
            buildString {
                if (ramOk) {
                    append("• جاهز للتشغيل بسلاسة على ${specs.deviceModel} (${String.format(Locale.US, "%.1f", specs.totalRamGb)}GB RAM) على إعدادات متوسطة-عالية 60 FPS.")
                } else {
                    append("• يُنصح بإعدادات منخفضة-متوسطة وإغلاق التطبيقات بالخلفية لأن الحد الأدنى المطلوب ${game.minRamGb}GB RAM.")
                }
                if (isInstalled) {
                    append("\n• اللعبة مثبتة على هاتفك حالياً — جاهزة للتطبيق المباشر.")
                }
                if (topTip.isNotBlank()) {
                    append("\n• $topTip")
                }
            }
        } else {
            buildString {
                if (ramOk) {
                    append("• Runs smoothly on ${specs.deviceModel} (${String.format(Locale.US, "%.1f", specs.totalRamGb)}GB RAM) at Balanced/High 60 FPS.")
                } else {
                    append("• Use Low-Medium graphics and close background apps (minimum required: ${game.minRamGb}GB RAM).")
                }
                if (isInstalled) {
                    append("\n• Detected installed on your phone for immediate play.")
                }
                if (topTip.isNotBlank()) {
                    append("\n• $topTip")
                }
            }
        }
    }

    fun saveGameToLibrary(dossier: GameDossier) {
        _optimisticSavedOverrides.value = _optimisticSavedOverrides.value + (dossier.id to true)
        localStore.upsertLocalFavorite(currentUserId, dossier)
        _localFavorites.value = localStore.loadLocalFavorites(currentUserId)
        _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
            "تم حفظ اللعبة في المفضلة"
        } else {
            "Added to favorites"
        }
        viewModelScope.launch {
            val res = repository.saveGameDossier(dossier)
            if (res.isFailure) {
                Log.w(TAG, "Cloud favorites sync deferred/failed; kept locally", res.exceptionOrNull())
            }
            _optimisticSavedOverrides.value = _optimisticSavedOverrides.value - dossier.id
        }
    }

    fun removeGameFromLibrary(gameId: String) {
        _optimisticSavedOverrides.value = _optimisticSavedOverrides.value + (gameId to false)
        localStore.removeLocalFavorite(currentUserId, gameId)
        _localFavorites.value = localStore.loadLocalFavorites(currentUserId)
        _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
            "تمت الإزالة من المفضلة"
        } else {
            "Removed from favorites"
        }
        viewModelScope.launch {
            val res = repository.removeSavedGame(gameId)
            if (res.isFailure) {
                Log.w(TAG, "Cloud favorites remove deferred/failed", res.exceptionOrNull())
            }
            _optimisticSavedOverrides.value = _optimisticSavedOverrides.value - gameId
        }
    }

    fun saveStoreItem(
        itemId: String?,
        title: String,
        gameTitle: String,
        gameIconUrl: String = "",
        category: String,
        priceText: String,
        description: String,
        accountProvider: String,
        inStock: Boolean,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val resolvedIcon = if (gameIconUrl.isNotBlank()) {
                gameIconUrl
            } else {
                findCatalogGameByTitle(gameTitle)?.iconUrl
                    ?: aiRepository.resolveGameIconByName(gameTitle, allCatalogGames.value).iconUrl
            }
            val res = repository.upsertStoreItem(
                itemId = itemId,
                title = title,
                gameTitle = gameTitle,
                gameIconUrl = resolvedIcon,
                category = category,
                priceText = priceText,
                description = description,
                accountProvider = accountProvider,
                inStock = inStock
            )
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "تم حفظ عرض المتجر الداخلي"
                } else {
                    "Store offer saved"
                }
                onDone()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save store offer"
            }
        }
    }

    fun toggleStoreItemInStock(item: StoreItem) {
        if (!isOfficialDeveloper()) return
        val nextStock = !item.inStock
        viewModelScope.launch {
            val res = repository.toggleStoreItemStock(item.id, nextStock)
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    if (nextStock) "تم تحديث الحالة: متوفر الآن" else "تم تحديث الحالة: غير متوفر"
                } else {
                    if (nextStock) "Marked In Stock" else "Marked Out of Stock"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update stock status"
            }
        }
    }

    fun deleteStoreItem(itemId: String) {
        viewModelScope.launch {
            val res = repository.deleteStoreItem(itemId)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete offer"
            }
        }
    }

    fun saveDeveloperStoreCategories(
        categories: List<com.example.data.model.StoreCategorySpec>,
        onDone: () -> Unit
    ) {
        if (!isOfficialDeveloper()) return
        val isAr = _language.value == AppLanguage.ARABIC
        viewModelScope.launch {
            val res = repository.updateDeveloperStoreCategories(categories)
            if (res.isSuccess) {
                _statusMessage.value = if (isAr) {
                    "تم تحديث أقسام المتجر بنجاح"
                } else {
                    "Store sections updated"
                }
                onDone()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage
                    ?: if (isAr) "تعذر تحديث أقسام المتجر" else "Failed to update store sections"
            }
        }
    }

    fun getSavedRechargeData(gameTitle: String): String =
        localStore.getSavedRechargeData(currentUserId, gameTitle)

    fun placeStoreOrder(
        item: StoreItem,
        playerIdOrNote: String,
        onThreadCreated: (String) -> Unit
    ) {
        val cleanNote = playerIdOrNote.trim()
        if (cleanNote.isNotBlank()) {
            localStore.saveRechargeData(currentUserId, item.gameTitle, cleanNote)
        }
        val devUid = (developerConfigState.value as? DataState.Success)?.data?.developerUid
        if (devUid.isNullOrBlank()) {
            _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                "متجر المطور غير مهيأ بعد"
            } else {
                "Developer store is not initialized yet."
            }
            return
        }
        val senderName = resolvedPlayerDisplayName()
        val orderText = buildString {
            append(if (_language.value == AppLanguage.ARABIC) "طلب داخلي جديد:\n" else "New In-App Store Order:\n")
            append("• ${item.title} (${item.priceText})\n")
            append("• ${item.gameTitle}\n")
            if (item.accountProvider.isNotBlank()) {
                append("• Link: ${item.accountProvider}\n")
            }
            if (cleanNote.isNotBlank()) {
                append(if (_language.value == AppLanguage.ARABIC) "• بيانات اللاعب/ملاحظة: " else "• Player ID / Note: ")
                append(cleanNote)
            }
        }
        viewModelScope.launch {
            val res = repository.createSupportThreadWithFirstMessage(
                developerUid = devUid,
                userName = senderName,
                category = "STORE_INQUIRY",
                subject = "${item.title} • ${item.priceText}".take(120),
                gameTitle = item.gameTitle.take(120),
                firstMessage = orderText
            )
            res.fold(
                onSuccess = { threadId ->
                    _activeThreadId.value = threadId
                    onThreadCreated(threadId)
                },
                onFailure = { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to submit order"
                }
            )
        }
    }

    fun placeGuidedStoreOrder(
        items: List<StoreItem>,
        rechargeMode: com.example.ui.screens.StoreRechargeMode,
        targetValue: String,
        paymentMethod: com.example.ui.screens.StorePaymentMethod,
        extraNote: String,
        onThreadCreated: (String) -> Unit
    ) {
        if (items.isEmpty()) return
        val firstItem = items.first()
        val cleanTarget = targetValue.trim()
        if (rechargeMode == com.example.ui.screens.StoreRechargeMode.PLAYER_ID && cleanTarget.isNotBlank()) {
            localStore.saveRechargeData(currentUserId, firstItem.gameTitle, cleanTarget)
        }
        val devUid = (developerConfigState.value as? DataState.Success)?.data?.developerUid
        if (devUid.isNullOrBlank()) {
            _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                "متجر المطور غير مهيأ بعد"
            } else {
                "Developer store is not initialized yet."
            }
            return
        }
        val isAr = _language.value == AppLanguage.ARABIC
        val totalText = com.example.ui.screens.formatSelectedStoreTotal(items, isAr)
        val senderName = resolvedPlayerDisplayName()
        val encodedOrder = com.example.ui.screens.encodeStoreOrderMessage(
            gameTitle = firstItem.gameTitle,
            items = items,
            totalPrice = totalText,
            rechargeMode = rechargeMode,
            targetValue = cleanTarget,
            paymentMethod = paymentMethod,
            extraNote = extraNote
        )
        val subjectText = if (items.size == 1) {
            "${firstItem.title} • ${paymentMethod.displayName}".take(120)
        } else {
            "${firstItem.gameTitle} (${items.size}) • $totalText".take(120)
        }
        val previewSummary = if (isAr) {
            "طلب شحن: ${firstItem.gameTitle} • ${paymentMethod.displayName} • $totalText"
        } else {
            "Store Order: ${firstItem.gameTitle} • ${paymentMethod.displayName} • $totalText"
        }
        viewModelScope.launch {
            val res = repository.createSupportThreadWithFirstMessage(
                developerUid = devUid,
                userName = senderName,
                category = "STORE_INQUIRY",
                subject = subjectText,
                gameTitle = firstItem.gameTitle.take(120),
                firstMessage = encodedOrder,
                lastMessagePreview = previewSummary
            )
            res.fold(
                onSuccess = { threadId ->
                    _activeThreadId.value = threadId
                    onThreadCreated(threadId)
                },
                onFailure = { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to submit order"
                }
            )
        }
    }

    fun runAiCompatibilityAnalysis(game: GameDossier, specs: DeviceHardwareSpecs) {
        viewModelScope.launch {
            _aiCompatState.value = AiCompatUiState.Analyzing
            val result = aiRepository.analyzeDeviceCompatibility(
                game = game,
                specs = specs,
                isArabic = _language.value == AppLanguage.ARABIC
            )
            result.fold(
                onSuccess = { report -> _aiCompatState.value = AiCompatUiState.Success(report) },
                onFailure = { err ->
                    _aiCompatState.value = AiCompatUiState.Error(
                        err.localizedMessage ?: "AI analysis failed"
                    )
                }
            )
        }
    }

    fun resetAiCompatState() {
        _aiCompatState.value = AiCompatUiState.Idle
    }

    fun selectThread(threadId: String) {
        _activeThreadId.value = threadId
    }

    fun createSupportThread(
        category: String,
        subject: String,
        gameTitle: String,
        message: String,
        onCreated: (String) -> Unit
    ) {
        val devUid = (developerConfigState.value as? DataState.Success)?.data?.developerUid
        if (devUid.isNullOrBlank()) {
            _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                "حساب المطور غير مهيأ بعد"
            } else {
                "Developer account is not initialized yet."
            }
            return
        }
        val senderName = resolvedPlayerDisplayName()
        viewModelScope.launch {
            val res = repository.createSupportThreadWithFirstMessage(
                developerUid = devUid,
                userName = senderName,
                category = category,
                subject = subject,
                gameTitle = gameTitle,
                firstMessage = message
            )
            res.fold(
                onSuccess = { threadId ->
                    _activeThreadId.value = threadId
                    onCreated(threadId)
                },
                onFailure = { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to send message"
                }
            )
        }
    }

    fun sendReply(thread: SupportThread, body: String, onSent: () -> Unit) {
        sendRichReply(
            thread = thread,
            body = body,
            messageType = "TEXT",
            onSent = onSent
        )
    }

    fun sendRichReply(
        thread: SupportThread,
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
        vaultHint: String = "",
        onSent: () -> Unit
    ) {
        val isDev = isOfficialDeveloper()
        val senderName = if (isDev) {
            (developerConfigState.value as? DataState.Success)?.data?.developerName ?: DeveloperDefaults.DEVELOPER_NAME
        } else {
            resolvedPlayerDisplayName()
        }
        viewModelScope.launch {
            val res = repository.sendRichSupportMessage(
                thread = thread,
                senderName = senderName,
                isDeveloper = isDev,
                body = body,
                messageType = messageType,
                imageBase64 = imageBase64,
                sharedAppName = sharedAppName,
                sharedAppPackage = sharedAppPackage,
                sharedAppUrl = sharedAppUrl,
                vaultProvider = vaultProvider,
                vaultCiphertext = vaultCiphertext,
                vaultSalt = vaultSalt,
                vaultIv = vaultIv,
                vaultHint = vaultHint
            )
            if (res.isSuccess) {
                onSent()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to send message"
            }
        }
    }

    fun toggleThreadStatus(thread: SupportThread) {
        val nextStatus = if (thread.status == "RESOLVED") "OPEN" else "RESOLVED"
        viewModelScope.launch {
            val res = repository.updateThreadStatus(thread.id, nextStatus)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update status"
            }
        }
    }

    // Community Section 1 (Admin Posts) & Section 2 (Player Account Marketplace)
    fun selectPostForComments(postId: String?) {
        _activePostIdForComments.value = postId
    }

    fun resolveGameIconForListing(
        rawGameName: String,
        onResult: (ResolvedGameIcon) -> Unit
    ) {
        viewModelScope.launch {
            val resolved = aiRepository.resolveGameIconByName(rawGameName, allCatalogGames.value)
            onResult(resolved)
        }
    }

    fun loadPublicUserProfile(uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank() || cleanUid.startsWith("preview_")) {
            _viewedAuthorProfileState.value = DataState.Success(null)
            return
        }
        if (cleanUid == currentUserId) {
            val own = (userProfileState.value as? DataState.Success)?.data
            _viewedAuthorProfileState.value = DataState.Success(own)
            return
        }
        _viewedAuthorProfileState.value = DataState.Loading
        viewModelScope.launch {
            val res = repository.fetchUserProfileById(cleanUid)
            res.fold(
                onSuccess = { profile -> _viewedAuthorProfileState.value = DataState.Success(profile) },
                onFailure = { err ->
                    _viewedAuthorProfileState.value = DataState.Error(
                        err.localizedMessage ?: "Failed to load player profile"
                    )
                }
            )
        }
    }

    fun createAdminPost(
        gameId: String,
        gameTitle: String,
        title: String,
        topic: String,
        body: String,
        imagesBase64: List<String> = emptyList(),
        onResult: (Boolean) -> Unit
    ) {
        val isDev = isOfficialDeveloper()
        if (!isDev) {
            onResult(false)
            return
        }
        val authorName = (developerConfigState.value as? DataState.Success)?.data?.developerName
            ?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.DEVELOPER_NAME
        val authorPhoto = (userProfileState.value as? DataState.Success)?.data?.photoBase64.orEmpty()
        val trimmedGameTitle = gameTitle.trim()
        val matched = if (trimmedGameTitle.isNotBlank()) findCatalogGameByTitle(trimmedGameTitle) else null
        val cleanImages = imagesBase64.filter { it.isNotBlank() }.take(3)
        viewModelScope.launch {
            val resolved = if (trimmedGameTitle.isNotBlank() && matched == null) {
                aiRepository.resolveGameIconByName(trimmedGameTitle, allCatalogGames.value)
            } else {
                null
            }
            val finalGameId = gameId.ifBlank { matched?.id ?: resolved?.gameId.orEmpty() }
            val finalGameTitle = when {
                trimmedGameTitle.isBlank() -> "ZAVIO"
                matched != null -> trimmedGameTitle
                else -> resolved?.canonicalTitle?.ifBlank { trimmedGameTitle } ?: trimmedGameTitle
            }
            val finalGameIconUrl = matched?.iconUrl ?: resolved?.iconUrl.orEmpty()
            val res = repository.createCommunityPost(
                postSection = "ADMIN_POST",
                authorName = authorName,
                authorPhotoBase64 = authorPhoto,
                isDeveloper = true,
                gameId = finalGameId,
                gameTitle = finalGameTitle,
                gameIconUrl = finalGameIconUrl,
                title = title,
                topic = topic,
                body = body,
                imageBase64 = cleanImages.firstOrNull().orEmpty(),
                imagesBase64 = cleanImages
            )
            if (res.isSuccess) {
                onResult(true)
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to publish admin post"
                onResult(false)
            }
        }
    }

    fun createPlayerPost(
        gameId: String,
        gameTitle: String,
        title: String,
        topic: String,
        body: String,
        imagesBase64: List<String> = emptyList(),
        onResult: (Boolean) -> Unit
    ) {
        val isDev = isOfficialDeveloper()
        val authorName = if (isDev) {
            (developerConfigState.value as? DataState.Success)?.data?.developerName
                ?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.DEVELOPER_NAME
        } else {
            resolvedPlayerDisplayName()
        }
        val authorPhoto = (userProfileState.value as? DataState.Success)?.data?.photoBase64.orEmpty()
        val trimmedGameTitle = gameTitle.trim()
        val matched = if (trimmedGameTitle.isNotBlank()) findCatalogGameByTitle(trimmedGameTitle) else null
        val cleanImages = imagesBase64.filter { it.isNotBlank() }.take(3)
        viewModelScope.launch {
            val resolved = if (trimmedGameTitle.isNotBlank() && matched == null) {
                aiRepository.resolveGameIconByName(trimmedGameTitle, allCatalogGames.value)
            } else {
                null
            }
            val finalGameId = gameId.ifBlank { matched?.id ?: resolved?.gameId.orEmpty() }
            val finalGameTitle = when {
                trimmedGameTitle.isBlank() -> "ZAVIO"
                matched != null -> trimmedGameTitle
                else -> resolved?.canonicalTitle?.ifBlank { trimmedGameTitle } ?: trimmedGameTitle
            }
            val finalGameIconUrl = matched?.iconUrl ?: resolved?.iconUrl.orEmpty()
            val res = repository.createCommunityPost(
                postSection = "PLAYER_POST",
                authorName = authorName,
                authorPhotoBase64 = authorPhoto,
                isDeveloper = isDev,
                gameId = finalGameId,
                gameTitle = finalGameTitle,
                gameIconUrl = finalGameIconUrl,
                title = title,
                topic = topic,
                body = body,
                imageBase64 = cleanImages.firstOrNull().orEmpty(),
                imagesBase64 = cleanImages
            )
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "تم نشر منشورك في المجتمع"
                } else {
                    "Your post is live in the community"
                }
                onResult(true)
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to publish post"
                onResult(false)
            }
        }
    }

    fun createAccountListing(
        rawGameName: String,
        priceText: String,
        details: String,
        imagesBase64: List<String>,
        whatsappNumber: String,
        facebookUrl: String,
        otherContact: String,
        onResult: (Boolean) -> Unit
    ) {
        val isDev = isOfficialDeveloper()
        val authorName = resolvedPlayerDisplayName()
        val authorPhoto = (userProfileState.value as? DataState.Success)?.data?.photoBase64.orEmpty()
        val cleanImages = imagesBase64.filter { it.isNotBlank() }.take(3)
        viewModelScope.launch {
            val resolved = aiRepository.resolveGameIconByName(rawGameName, allCatalogGames.value)
            val res = repository.createCommunityPost(
                postSection = "ACCOUNT_LISTING",
                authorName = authorName,
                authorPhotoBase64 = authorPhoto,
                isDeveloper = isDev,
                gameId = resolved.gameId,
                gameTitle = resolved.canonicalTitle.ifBlank { rawGameName },
                gameIconUrl = resolved.iconUrl,
                title = "${resolved.canonicalTitle.ifBlank { rawGameName }} • $priceText".take(150),
                topic = "ACCOUNT_SALE",
                body = details,
                priceText = priceText,
                imageBase64 = cleanImages.firstOrNull().orEmpty(),
                imagesBase64 = cleanImages,
                whatsappNumber = whatsappNumber,
                facebookUrl = facebookUrl,
                otherContact = otherContact
            )
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "تم نشر عرض الحساب مع حماية بياناتك الخاصة"
                } else {
                    "Account listing published with private contact protection"
                }
                onResult(true)
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to publish listing"
                onResult(false)
            }
        }
    }

    fun quickEditCommunityPost(
        postId: String,
        title: String,
        body: String,
        topic: String? = null,
        priceText: String? = null,
        imagesBase64: List<String>? = null,
        onResult: (Boolean) -> Unit
    ) {
        val authorPhoto = (userProfileState.value as? DataState.Success)?.data?.photoBase64
        viewModelScope.launch {
            val res = repository.updateCommunityPost(
                postId = postId,
                title = title,
                body = body,
                topic = topic,
                priceText = priceText,
                imagesBase64 = imagesBase64,
                authorPhotoBase64 = authorPhoto?.takeIf { it.isNotBlank() }
            )
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "تم تحديث المنشور بنجاح"
                } else {
                    "Post updated successfully"
                }
                onResult(true)
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update post"
                onResult(false)
            }
        }
    }

    fun loadSellerContactForPost(postId: String) {
        viewModelScope.launch {
            val res = repository.fetchPrivateSellerContact(postId)
            res.onSuccess { contact ->
                _sellerContactsByPostId.value = _sellerContactsByPostId.value + (postId to contact)
            }
        }
    }

    fun updateListingStatus(postId: String, newStatus: String) {
        viewModelScope.launch {
            val res = repository.updateAccountListingStatus(postId, newStatus)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update status"
            }
        }
    }

    fun toggleCommunityLike(postId: String, currentlyLiked: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleCommunityLike(postId, currentlyLiked)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update like"
            }
        }
    }

    fun togglePinCommunityPost(postId: String, currentlyPinned: Boolean) {
        if (!isOfficialDeveloper()) return
        val nextPinned = !currentlyPinned
        viewModelScope.launch {
            val res = repository.togglePinCommunityPost(postId, nextPinned)
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    if (nextPinned) "تم تثبيت المنشور في الأعلى" else "تم إلغاء تثبيت المنشور"
                } else {
                    if (nextPinned) "Post pinned to the top" else "Post unpinned"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update pin status"
            }
        }
    }

    fun deleteCommunityPost(postId: String) {
        viewModelScope.launch {
            val res = repository.deleteCommunityPost(postId)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete post"
            }
        }
    }

    fun addCommunityComment(postId: String, body: String, onAdded: () -> Unit) {
        val isDev = isOfficialDeveloper()
        val authorName = if (isDev) {
            (developerConfigState.value as? DataState.Success)?.data?.developerName
                ?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.DEVELOPER_NAME
        } else {
            resolvedPlayerDisplayName()
        }
        viewModelScope.launch {
            val res = repository.addCommunityComment(
                postId = postId,
                authorName = authorName,
                isDeveloper = isDev,
                body = body
            )
            if (res.isSuccess) {
                onAdded()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to post comment"
            }
        }
    }

    // Trade Chats & Mediator Escrow
    fun selectTradeChat(chatId: String?) {
        _activeTradeChatId.value = chatId
    }

    fun startOrOpenTradeChat(
        listing: CommunityPost,
        onOpened: (String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.getOrCreateTradeChat(listing, resolvedPlayerDisplayName())
            res.fold(
                onSuccess = { chatId ->
                    _activeTradeChatId.value = chatId
                    onOpened(chatId)
                },
                onFailure = { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to open trade chat"
                }
            )
        }
    }

    fun sendTradeChatMessage(
        chat: TradeChat,
        rawBody: String,
        onSent: () -> Unit
    ) {
        if (ChatModerationHelper.containsProfanity(rawBody)) {
            _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                "ممنوع إرسال ألفاظ مسيئة داخل الدردشة"
            } else {
                "Offensive language is not allowed in trade chat"
            }
            return
        }
        val isDev = isOfficialDeveloper()
        val senderName = if (isDev && currentUserId != chat.buyerUid && currentUserId != chat.sellerUid) {
            (developerConfigState.value as? DataState.Success)?.data?.developerName
                ?.takeIf { it.isNotBlank() } ?: resolvedPlayerDisplayName()
        } else {
            resolvedPlayerDisplayName()
        }
        viewModelScope.launch {
            val res = repository.sendTradeMessage(
                chat = chat,
                senderName = senderName,
                isDeveloper = isDev,
                rawBody = rawBody
            )
            res.fold(
                onSuccess = { piiStatus ->
                    if (piiStatus == "HELD_FOR_MEDIATOR") {
                        _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                            "تم حجب بيانات التواصل تلقائياً لحماية الصفقة ولن تظهر للطرف الآخر إلا بموافقة الوسيط"
                        } else {
                            "Contact details were held automatically for Mediator approval."
                        }
                    }
                    onSent()
                },
                onFailure = { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to send message"
                }
            )
        }
    }

    fun requestMediatorForChat(chat: TradeChat) {
        viewModelScope.launch {
            val res = repository.requestMediator(chat.id, chat.listingPostId)
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "تم إرسال طلب وساطة إلى المطور الرسمي"
                } else {
                    "Mediation request sent to the Official Developer"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to request mediator"
            }
        }
    }

    fun joinTradeAsMediator(chat: TradeChat) {
        if (!isOfficialDeveloper()) return
        val devName = (developerConfigState.value as? DataState.Success)?.data?.developerName
            ?.takeIf { it.isNotBlank() } ?: DeveloperDefaults.DEVELOPER_NAME
        viewModelScope.launch {
            val res = repository.joinAsMediator(chat, devName)
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "انضممت الآن كوسيط رسمي في الصفقة"
                } else {
                    "Joined trade chat as Official Mediator"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to join as mediator"
            }
        }
    }

    fun approveHeldPii(chatId: String, messageId: String, rawText: String) {
        if (!isOfficialDeveloper()) return
        viewModelScope.launch {
            val res = repository.approveHeldPiiMessage(chatId, messageId, rawText)
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "تم اعتماد وإظهار الرسالة للطرفين"
                } else {
                    "Held contact message approved"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to approve message"
            }
        }
    }

    fun closeMediation(chat: TradeChat, markListingSold: Boolean) {
        if (!isOfficialDeveloper()) return
        viewModelScope.launch {
            val res = repository.closeMediation(chat, markListingSold)
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "تم إنهاء جلسة الوساطة"
                } else {
                    "Mediation closed"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to close mediation"
            }
        }
    }

    fun loadMoreOnlineGames() {
        if (_isDiscoveringOnlineGames.value) return
        _isDiscoveringOnlineGames.value = true
        viewModelScope.launch {
            try {
                val currentGames = allCatalogGames.value
                val existingIds = currentGames.map { it.id }.toSet()
                val existingTitles = currentGames.map {
                    it.title.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
                }.toSet()
                val pageToFetch = onlineDiscoveryPage
                onlineDiscoveryPage += 1
                val freshBatch = OnlineGameDiscoveryService.discoverNextBatch(
                    page = pageToFetch,
                    existingIds = existingIds,
                    existingNormalizedTitles = existingTitles,
                    batchSize = 10
                )
                if (freshBatch.isNotEmpty()) {
                    val currentOnline = _onlineDiscoveredGames.value
                    val seen = currentOnline.map { it.id }.toHashSet()
                    val toAdd = freshBatch.filter { it.id !in seen }
                    if (toAdd.isNotEmpty()) {
                        _onlineDiscoveredGames.value = currentOnline + toAdd
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Online game discovery batch failed", e)
            } finally {
                _isDiscoveringOnlineGames.value = false
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? {
        return generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
    }

    private companion object {
        const val TAG = "GamePulseVM"
        const val MAX_AI_MESSAGE_CHARS = 500
        const val MAX_AI_MESSAGES_PER_MIN = 8
    }
}
