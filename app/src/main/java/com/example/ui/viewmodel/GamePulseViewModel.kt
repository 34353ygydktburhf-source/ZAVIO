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
import com.example.data.model.SavedGame
import com.example.data.model.StoreItem
import com.example.data.model.SupportMessage
import com.example.data.model.SupportThread
import com.example.data.model.UserProfile
import com.example.data.model.toGameDossier
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AiGameRepository
import com.example.data.repository.GamePulseRepository
import com.example.i18n.AppLanguage
import com.example.i18n.CreatorRegion
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

sealed interface DataState<out T> {
    data object Loading : DataState<Nothing>
    data class Success<T>(val data: T) : DataState<T>
    data class Error(val message: String) : DataState<Nothing>
}

sealed interface AiSearchUiState {
    data object Idle : AiSearchUiState
    data class Searching(val charsReceived: Int) : AiSearchUiState
    data class Success(val game: GameDossier) : AiSearchUiState
    data class Error(val message: String) : AiSearchUiState
}

sealed interface AiCompatUiState {
    data object Idle : AiCompatUiState
    data object Analyzing : AiCompatUiState
    data class Success(val report: CompatibilityReport) : AiCompatUiState
    data class Error(val message: String) : AiCompatUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class GamePulseViewModel(
    private val repository: GamePulseRepository,
    private val aiRepository: AiGameRepository,
    private val currentUserId: String,
    private val currentUserDisplayName: String,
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

    private val _welcomeDismissed = MutableStateFlow(false)
    val welcomeDismissed: StateFlow<Boolean> = _welcomeDismissed.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _aiSearchState = MutableStateFlow<AiSearchUiState>(AiSearchUiState.Idle)
    val aiSearchState: StateFlow<AiSearchUiState> = _aiSearchState.asStateFlow()

    private val _aiCompatState = MutableStateFlow<AiCompatUiState>(AiCompatUiState.Idle)
    val aiCompatState: StateFlow<AiCompatUiState> = _aiCompatState.asStateFlow()

    private val _activeThreadId = MutableStateFlow<String?>(null)
    private val _activePostIdForComments = MutableStateFlow<String?>(null)

    private val _transientDiscoveredGames = MutableStateFlow<List<GameDossier>>(emptyList())

    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private val _isAiChatReplying = MutableStateFlow(false)
    val isAiChatReplying: StateFlow<Boolean> = _isAiChatReplying.asStateFlow()

    private val _buildingCardForMessageId = MutableStateFlow<String?>(null)
    val buildingCardForMessageId: StateFlow<String?> = _buildingCardForMessageId.asStateFlow()

    val developerConfigState: StateFlow<DataState<DeveloperConfig?>> =
        repository.observeDeveloperConfig(currentUserId)
            .map<DeveloperConfig?, DataState<DeveloperConfig?>> { DataState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing developer config", root)
                emit(DataState.Error(root.message ?: "Failed to load developer configuration"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val userProfileState: StateFlow<DataState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, DataState<UserProfile?>> { profile ->
                if (profile != null) {
                    _language.value = AppLanguage.fromCode(profile.preferredLanguage)
                    _creatorRegion.value = CreatorRegion.fromCode(profile.creatorRegion)
                }
                DataState.Success(profile)
            }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing user profile", root)
                emit(DataState.Error(root.message ?: "Failed to load profile"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val savedGamesState: StateFlow<DataState<List<SavedGame>>> =
        repository.observeSavedGames(currentUserId)
            .map<List<SavedGame>, DataState<List<SavedGame>>> { DataState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing saved games", root)
                emit(DataState.Error(root.message ?: "Failed to load saved games"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val storeItemsState: StateFlow<DataState<List<StoreItem>>> =
        repository.observeStoreItems(currentUserId)
            .map<List<StoreItem>, DataState<List<StoreItem>>> { DataState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing store items", root)
                emit(DataState.Error(root.message ?: "Failed to load store offers"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val allCatalogGames: StateFlow<List<GameDossier>> = combine(
        savedGamesState,
        _transientDiscoveredGames
    ) { savedState, transient ->
        val savedList = (savedState as? DataState.Success)?.data.orEmpty().map { it.toGameDossier() }
        val merged = LinkedHashMap<String, GameDossier>()
        GlobalGamesCatalog.games.forEach { merged[it.id] = it }
        savedList.forEach { merged[it.id] = it }
        transient.forEach { if (!merged.containsKey(it.id)) merged[it.id] = it }
        merged.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), GlobalGamesCatalog.games)

    val userThreadsState: StateFlow<DataState<List<SupportThread>>> =
        repository.observeUserSupportThreads(currentUserId)
            .map<List<SupportThread>, DataState<List<SupportThread>>> { DataState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing user threads", root)
                emit(DataState.Error(root.message ?: "Failed to load support messages"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val developerInboxState: StateFlow<DataState<List<SupportThread>>> =
        developerConfigState.flatMapLatest { devState ->
            val config = (devState as? DataState.Success)?.data
            if (config != null && config.developerUid == currentUserId) {
                repository.observeDeveloperInboxThreads(currentUserId)
                    .map<List<SupportThread>, DataState<List<SupportThread>>> { DataState.Success(it) }
                    .catch { error ->
                        val fsErr = unwrapFirestoreError(error)
                        if (fsErr == null && error is CancellationException) throw error
                        val root = fsErr ?: error
                        Log.w(TAG, "Error observing developer inbox", root)
                        emit(DataState.Error(root.message ?: "Failed to load developer inbox"))
                    }
            } else {
                flowOf(DataState.Success(emptyList()))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val activeThreadMessagesState: StateFlow<DataState<List<SupportMessage>>> =
        combine(_activeThreadId, developerConfigState) { threadId, devState ->
            val isDev = (devState as? DataState.Success)?.data?.developerUid == currentUserId
            Pair(threadId, isDev)
        }.flatMapLatest { (threadId, isDev) ->
            if (threadId.isNullOrBlank()) {
                flowOf(DataState.Success(emptyList()))
            } else {
                repository.observeThreadMessages(threadId, currentUserId, isDev)
                    .map<List<SupportMessage>, DataState<List<SupportMessage>>> { DataState.Success(it) }
                    .catch { error ->
                        val fsErr = unwrapFirestoreError(error)
                        if (fsErr == null && error is CancellationException) throw error
                        val root = fsErr ?: error
                        Log.w(TAG, "Error observing thread messages", root)
                        emit(DataState.Error(root.message ?: "Failed to load messages"))
                    }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val communityPostsState: StateFlow<DataState<List<CommunityPost>>> =
        repository.observeCommunityPosts(currentUserId)
            .map<List<CommunityPost>, DataState<List<CommunityPost>>> { DataState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing community posts", root)
                emit(DataState.Error(root.message ?: "Failed to load community feed"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val communityLikesState: StateFlow<DataState<List<CommunityLike>>> =
        repository.observeCommunityLikes(currentUserId)
            .map<List<CommunityLike>, DataState<List<CommunityLike>>> { DataState.Success(it) }
            .catch { error ->
                val fsErr = unwrapFirestoreError(error)
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing community likes", root)
                emit(DataState.Error(root.message ?: "Failed to load likes"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    val activePostCommentsState: StateFlow<DataState<List<CommunityComment>>> =
        _activePostIdForComments.flatMapLatest { postId ->
            if (postId.isNullOrBlank()) {
                flowOf(DataState.Success(emptyList()))
            } else {
                repository.observePostComments(postId, currentUserId)
                    .map<List<CommunityComment>, DataState<List<CommunityComment>>> { DataState.Success(it) }
                    .catch { error ->
                        val fsErr = unwrapFirestoreError(error)
                        if (fsErr == null && error is CancellationException) throw error
                        val root = fsErr ?: error
                        Log.w(TAG, "Error observing post comments", root)
                        emit(DataState.Error(root.message ?: "Failed to load comments"))
                    }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataState.Loading)

    init {
        viewModelScope.launch {
            try {
                withTimeoutOrNull(4_000L) {
                    // Claim /app_config/developer if this is the very first signed-in user
                    repository.ensureDeveloperConfigAndClaimIfFirst(
                        defaultDeveloperName = currentUserDisplayName.ifBlank { DeveloperDefaults.DEVELOPER_NAME },
                        defaultStoreTitle = DeveloperDefaults.STORE_TITLE,
                        defaultStoreSubtitle = DeveloperDefaults.STORE_SUBTITLE,
                        defaultStoreUrl = DeveloperDefaults.STORE_URL,
                        defaultWhatsapp = DeveloperDefaults.WHATSAPP_NUMBER,
                        defaultFacebookUrl = DeveloperDefaults.FACEBOOK_URL,
                        defaultInstagramUrl = DeveloperDefaults.INSTAGRAM_URL,
                        defaultInstapayUrl = DeveloperDefaults.INSTAPAY_URL
                    )
                    // Bootstrap initial user profile ONLY if missing so returning users keep their saved preferences & onboardingCompleted state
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
    }

    fun isOfficialDeveloper(): Boolean {
        val devCfg = (developerConfigState.value as? DataState.Success)?.data
        return devCfg?.developerUid == currentUserId
    }

    fun findGameById(gameId: String): GameDossier? {
        return allCatalogGames.value.firstOrNull { it.id == gameId }
            ?: GlobalGamesCatalog.findById(gameId)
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
                onboardingCompleted = existingProfile?.onboardingCompleted ?: true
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
        instapayUrl: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.updateDeveloperStoreConfig(
                developerName = devName,
                storeTitle = storeTitle,
                storeSubtitle = storeSubtitle,
                storeUrl = storeUrl,
                whatsappNumber = whatsappNumber,
                facebookUrl = facebookUrl,
                instagramUrl = instagramUrl,
                instapayUrl = instapayUrl
            )
            if (res.isSuccess) {
                completeUserWelcome()
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "تم حفظ إعدادات المطور والمتجر"
                } else {
                    "Developer & Store settings saved"
                }
                onDone()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update settings"
            }
        }
    }

    fun searchGameWithAi(query: String, onGameReady: (String) -> Unit) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return
        viewModelScope.launch {
            _aiSearchState.value = AiSearchUiState.Searching(0)
            val result = aiRepository.researchGameDossier(
                query = cleanQuery,
                isArabic = _language.value == AppLanguage.ARABIC,
                onStreamProgress = { chars ->
                    _aiSearchState.value = AiSearchUiState.Searching(chars)
                }
            )
            result.fold(
                onSuccess = { dossier ->
                    _transientDiscoveredGames.value = listOf(dossier) + _transientDiscoveredGames.value
                    val saveResult = repository.saveGameDossier(dossier)
                    val finalId = saveResult.getOrDefault(dossier.id)
                    val savedDossier = dossier.copy(id = finalId)
                    _aiSearchState.value = AiSearchUiState.Success(savedDossier)
                    onGameReady(finalId)
                },
                onFailure = { err ->
                    _aiSearchState.value = AiSearchUiState.Error(
                        err.localizedMessage ?: "AI research failed. Please try again."
                    )
                }
            )
        }
    }

    fun resetAiSearchState() {
        _aiSearchState.value = AiSearchUiState.Idle
    }

    fun resolvedPlayerDisplayName(): String {
        val profileName = (userProfileState.value as? DataState.Success)?.data?.displayName.orEmpty().trim()
        return profileName.ifBlank { currentUserDisplayName.trim() }
            .ifBlank { if (_language.value == AppLanguage.ARABIC) "صديقي" else "Player" }
    }

    fun sendAiChatMessage(rawText: String, replacingErrorId: String? = null) {
        val cleanText = rawText.trim()
        if (cleanText.isEmpty() || _isAiChatReplying.value) return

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
                    _aiChatMessages.value = _aiChatMessages.value.map { m ->
                        if (m.id == streamingId) finalMsg.copy(id = streamingId) else m
                    }
                },
                onFailure = { err ->
                    val detail = err.localizedMessage.orEmpty()
                    val isAppCheck = "app check" in detail.lowercase() || "403" in detail
                    val errText = if (_language.value == AppLanguage.ARABIC) {
                        if (isAppCheck) {
                            "تعذر التحقق من أمان التطبيق (App Check) على هذا التثبيت. تأكد من الاتصال أو استخدام النسخة الموقعة الرسمية."
                        } else {
                            "تعذر الاتصال بالمساعد الذكي حالياً: ${detail.ifBlank { "تحقق من الإنترنت وحاول مجدداً" }}"
                        }
                    } else {
                        if (isAppCheck) {
                            "App Check attestation failed for this debug install. Please ensure internet access or use the signed build."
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
                }
            )
            _isAiChatReplying.value = false
        }
    }

    fun buildInlineGameDossierInChat(messageId: String, gameTitle: String) {
        val clean = gameTitle.trim()
        if (clean.isEmpty() || _buildingCardForMessageId.value != null) return
        _buildingCardForMessageId.value = messageId
        viewModelScope.launch {
            val result = aiRepository.researchGameDossier(
                query = clean,
                isArabic = _language.value == AppLanguage.ARABIC
            )
            result.fold(
                onSuccess = { dossier ->
                    val savedId = repository.saveGameDossier(dossier).getOrDefault(dossier.id)
                    val finalDossier = dossier.copy(id = savedId)
                    _transientDiscoveredGames.value = listOf(finalDossier) +
                        _transientDiscoveredGames.value.filterNot { it.id == savedId }
                    _aiChatMessages.value = _aiChatMessages.value.map { m ->
                        if (m.id == messageId) m.copy(attachedDossier = finalDossier) else m
                    }
                },
                onFailure = { err ->
                    _statusMessage.value = err.localizedMessage ?: "Failed to build game dossier"
                }
            )
            _buildingCardForMessageId.value = null
        }
    }

    fun saveGameToLibrary(dossier: GameDossier) {
        viewModelScope.launch {
            val res = repository.saveGameDossier(dossier)
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "تم حفظ اللعبة في المفضلة"
                } else {
                    "Saved to your favorites"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save"
            }
        }
    }

    fun removeGameFromLibrary(gameId: String) {
        viewModelScope.launch {
            val res = repository.removeSavedGame(gameId)
            if (res.isSuccess) {
                _statusMessage.value = if (_language.value == AppLanguage.ARABIC) {
                    "تمت الإزالة من المفضلة"
                } else {
                    "Removed from favorites"
                }
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to remove"
            }
        }
    }

    fun saveStoreItem(
        itemId: String?,
        title: String,
        gameTitle: String,
        category: String,
        priceText: String,
        description: String,
        accountProvider: String,
        inStock: Boolean,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.upsertStoreItem(
                itemId = itemId,
                title = title,
                gameTitle = gameTitle,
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

    fun deleteStoreItem(itemId: String) {
        viewModelScope.launch {
            val res = repository.deleteStoreItem(itemId)
            if (res.isFailure) {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to delete offer"
            }
        }
    }

    fun placeStoreOrder(
        item: StoreItem,
        playerIdOrNote: String,
        onThreadCreated: (String) -> Unit
    ) {
        val devUid = (developerConfigState.value as? DataState.Success)?.data?.developerUid
        if (devUid.isNullOrBlank()) {
            _statusMessage.value = "Developer store is not initialized yet."
            return
        }
        val senderName = (userProfileState.value as? DataState.Success)?.data?.displayName
            ?: currentUserDisplayName.ifBlank { "Player" }
        val orderText = buildString {
            append(if (_language.value == AppLanguage.ARABIC) "طلب داخلي جديد:\n" else "New In-App Store Order:\n")
            append("• ${item.title} (${item.priceText})\n")
            append("• ${item.gameTitle}\n")
            if (item.accountProvider.isNotBlank()) {
                append("• Link: ${item.accountProvider}\n")
            }
            if (playerIdOrNote.isNotBlank()) {
                append(if (_language.value == AppLanguage.ARABIC) "• بيانات اللاعب/ملاحظة: " else "• Player ID / Note: ")
                append(playerIdOrNote.trim())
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
            _statusMessage.value = "Developer account is not initialized yet."
            return
        }
        val senderName = (userProfileState.value as? DataState.Success)?.data?.displayName
            ?: currentUserDisplayName.ifBlank { "Player" }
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
            (developerConfigState.value as? DataState.Success)?.data?.developerName ?: "Official Developer"
        } else {
            (userProfileState.value as? DataState.Success)?.data?.displayName
                ?: currentUserDisplayName.ifBlank { "Player" }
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

    fun selectPostForComments(postId: String?) {
        _activePostIdForComments.value = postId
    }

    fun createCommunityPost(
        gameId: String,
        gameTitle: String,
        topic: String,
        body: String,
        onCreated: () -> Unit
    ) {
        val isDev = isOfficialDeveloper()
        val authorName = if (isDev) {
            (developerConfigState.value as? DataState.Success)?.data?.developerName
                ?.takeIf { it.isNotBlank() } ?: currentUserDisplayName.ifBlank { "Developer" }
        } else {
            (userProfileState.value as? DataState.Success)?.data?.displayName
                ?.takeIf { it.isNotBlank() } ?: currentUserDisplayName.ifBlank { "Player" }
        }
        viewModelScope.launch {
            val res = repository.createCommunityPost(
                authorName = authorName,
                isDeveloper = isDev,
                gameId = gameId,
                gameTitle = gameTitle,
                topic = topic,
                body = body
            )
            if (res.isSuccess) {
                onCreated()
            } else {
                _statusMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to publish post"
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
                ?.takeIf { it.isNotBlank() } ?: currentUserDisplayName.ifBlank { "Developer" }
        } else {
            (userProfileState.value as? DataState.Success)?.data?.displayName
                ?.takeIf { it.isNotBlank() } ?: currentUserDisplayName.ifBlank { "Player" }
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
    }
}
