package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.extractFirestoreErrorMessage
import com.example.data.ForumRepository
import com.example.data.GameRepository
import com.example.data.NewsAndNotificationRepository
import com.example.data.PromoRedeemOutcome
import com.example.data.SubscriptionRepository
import com.example.data.TutorialAndConfigRepository
import com.example.data.UserRepository
import com.example.data.WheelAndStoreRepository
import com.example.data.WheelSpinOutcome
import com.example.model.AccountAppeal
import com.example.model.AdminRoleEntry
import com.example.model.AppNotification
import com.example.model.AppPublicConfig
import com.example.model.AppReport
import com.example.model.EngagementActionType
import com.example.model.ForumComment
import com.example.model.ForumPost
import com.example.model.ForumStatus
import com.example.model.ForumTopicType
import com.example.model.GameCategory
import com.example.model.GameCategoryItem
import com.example.model.GameDownloadLink
import com.example.model.GameItem
import com.example.model.GameReview
import com.example.model.LeaderboardEntry
import com.example.model.LiveChatMessage
import com.example.model.MonthlyWinnersRecord
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import com.example.model.NotificationType
import com.example.model.PaymentProvider
import com.example.model.PlayMode
import com.example.model.PromoCode
import com.example.model.PromoRewardType
import com.example.model.ReportStatus
import com.example.model.ReportType
import com.example.model.StoreItem
import com.example.model.StoreItemType
import com.example.model.SubscriptionPayment
import com.example.model.TutorialCategory
import com.example.model.TutorialItem
import com.example.model.UiState
import com.example.model.UserDownloadRecord
import com.example.model.UserFavorite
import com.example.model.UserProfile
import com.example.model.VipTier
import com.example.model.WheelSliceConfig
import com.example.model.WheelSpinRecord
import com.google.firebase.auth.FirebaseUser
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val currentUserId: String,
    private val firebaseUser: FirebaseUser,
    private val userRepository: UserRepository,
    private val gameRepository: GameRepository,
    private val forumRepository: ForumRepository,
    private val newsRepo: NewsAndNotificationRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val tutorialConfigRepo: TutorialAndConfigRepository,
    private val wheelAndStoreRepo: WheelAndStoreRepository
) : ViewModel() {

    companion object {
        private const val TAG = "MainViewModel"
        private const val STOP_TIMEOUT_MS = 60_000L
        private const val REFRESH_COOLDOWN_MS = 30_000L
    }

    private val _isAdmin = MutableStateFlow(userRepository.isPrimaryAdminImmediate(firebaseUser))
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _likedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val likedPostIds: StateFlow<Set<String>> = _likedPostIds.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _deletingGameIds = MutableStateFlow<Set<String>>(emptySet())
    val deletingGameIds: StateFlow<Set<String>> = _deletingGameIds.asStateFlow()

    private val _refreshTrigger = MutableStateFlow(0)
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()
    private var lastRefreshAtMs: Long = 0L

    fun refreshAll(force: Boolean = false) {
        if (_isRefreshing.value) return
        val now = System.currentTimeMillis()
        if (!force && lastRefreshAtMs > 0L && (now - lastRefreshAtMs) < REFRESH_COOLDOWN_MS) {
            _statusMessage.value = "Données déjà actualisées récemment (mode économie de quota)."
            return
        }
        viewModelScope.launch {
            _isRefreshing.value = true
            lastRefreshAtMs = now
            try {
                _refreshTrigger.update { it + 1 }
                delay(650L)
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    private val _gameViewFloors = MutableStateFlow<Map<String, Long>>(emptyMap())
    private val _newsViewFloors = MutableStateFlow<Map<String, Long>>(emptyMap())
    private val _tutorialViewFloors = MutableStateFlow<Map<String, Long>>(emptyMap())
    private val _forumViewFloors = MutableStateFlow<Map<String, Long>>(emptyMap())

    init {
        viewModelScope.launch {
            userRepository.observeIsAdmin(firebaseUser)
                .catch {
                    if (userRepository.isPrimaryAdminImmediate(firebaseUser)) emit(true)
                }
                .collect { admin ->
                    val resolved = admin || userRepository.isPrimaryAdminImmediate(firebaseUser)
                    _isAdmin.value = resolved
                }
        }
        viewModelScope.launch {
            if (!firebaseUser.isAnonymous && !userRepository.isPrimaryAdminImmediate(firebaseUser)) {
                val blocked = userRepository.checkIdentityBlocked(firebaseUser.email ?: firebaseUser.phoneNumber)
                _isCurrentUserBlocked.value = blocked
                if (blocked) return@launch
            }
            userRepository.ensureUserProfile(firebaseUser)
                .onFailure { err ->
                    _statusMessage.value = err.localizedMessage ?: "Erreur d'initialisation du profil"
                }
            if (!firebaseUser.isAnonymous) {
                userRepository.syncLeaderboardProfile(firebaseUser)
            }
        }
    }

    private val _isCurrentUserBlocked = MutableStateFlow(false)
    val isCurrentUserBlocked: StateFlow<Boolean> = _isCurrentUserBlocked.asStateFlow()

    private fun <T> Flow<T>.toUiStateFlow(errorFallback: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val msg = extractFirestoreErrorMessage(error, errorFallback)
                Log.w(TAG, "Stream error: $msg", firestoreError ?: error)
                emit(UiState.Error(msg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        _refreshTrigger.flatMapLatest { userRepository.observeUserProfile(currentUserId) }
            .toUiStateFlow("Impossible de charger le profil.")

    val games: StateFlow<UiState<List<GameItem>>> =
        combine(
            _refreshTrigger.flatMapLatest { gameRepository.observeGames() },
            _gameViewFloors
        ) { list, floors ->
            list.map { item ->
                val floor = floors[item.id]
                if (floor != null && floor > item.viewsCount) item.copy(viewsCount = floor) else item
            }
        }.toUiStateFlow("Impossible de charger les jeux.")

    val gameCategories: StateFlow<UiState<List<GameCategoryItem>>> =
        _refreshTrigger.flatMapLatest { gameRepository.observeCategories() }
            .toUiStateFlow("Impossible de charger les catégories.")

    val storeItems: StateFlow<UiState<List<StoreItem>>> =
        _refreshTrigger.flatMapLatest { wheelAndStoreRepo.observePublishedStoreItems() }
            .toUiStateFlow("Impossible de charger le Store.")

    val wheelSpins: StateFlow<UiState<List<WheelSpinRecord>>> =
        _refreshTrigger.flatMapLatest { wheelAndStoreRepo.observeUserWheelSpins(currentUserId) }
            .toUiStateFlow("Impossible de charger l'historique de la roue.")

    val forumPosts: StateFlow<UiState<List<ForumPost>>> =
        combine(
            _refreshTrigger.flatMapLatest { forumRepository.observePosts() },
            _forumViewFloors
        ) { list, floors ->
            list.map { item ->
                val floor = floors[item.id]
                if (floor != null && floor > item.viewsCount) item.copy(viewsCount = floor) else item
            }
        }.toUiStateFlow("Impossible de charger le forum.")

    val liveChatMessages: StateFlow<UiState<List<LiveChatMessage>>> =
        _refreshTrigger.flatMapLatest { forumRepository.observeLiveChatMessages() }
            .toUiStateFlow("Impossible de charger le Chat Live.")

    val news: StateFlow<UiState<List<NewsArticle>>> =
        combine(
            _refreshTrigger.flatMapLatest { newsRepo.observePublishedNews() },
            _newsViewFloors
        ) { list, floors ->
            list.map { item ->
                val floor = floors[item.id]
                if (floor != null && floor > item.viewsCount) item.copy(viewsCount = floor) else item
            }
        }.toUiStateFlow("Impossible de charger les actualités.")

    val tutorials: StateFlow<UiState<List<TutorialItem>>> =
        combine(
            _refreshTrigger.flatMapLatest { tutorialConfigRepo.observePublishedTutorials() },
            _tutorialViewFloors
        ) { list, floors ->
            list.map { item ->
                val floor = floors[item.id]
                if (floor != null && floor > item.viewsCount) item.copy(viewsCount = floor) else item
            }
        }.toUiStateFlow("Impossible de charger les tutoriels.")

    val notifications: StateFlow<UiState<List<AppNotification>>> =
        _refreshTrigger.flatMapLatest { newsRepo.observeNotifications(currentUserId) }
            .toUiStateFlow("Impossible de charger les notifications.")

    val userPayments: StateFlow<UiState<List<SubscriptionPayment>>> =
        _refreshTrigger.flatMapLatest { subscriptionRepository.observeUserPayments(currentUserId) }
            .toUiStateFlow("Impossible de charger les paiements.")

    val favorites: StateFlow<UiState<List<UserFavorite>>> =
        _refreshTrigger.flatMapLatest { tutorialConfigRepo.observeFavorites(currentUserId) }
            .toUiStateFlow("Impossible de charger vos favoris.")

    val likedGameIds: StateFlow<Set<String>> =
        _refreshTrigger.flatMapLatest { gameRepository.observeLikedGameIds(currentUserId) }
            .catch { emit(emptySet()) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptySet()
            )

    val downloadHistory: StateFlow<UiState<List<UserDownloadRecord>>> =
        _refreshTrigger.flatMapLatest { tutorialConfigRepo.observeDownloadHistory(currentUserId) }
            .toUiStateFlow("Impossible de charger l'historique.")

    val leaderboard: StateFlow<UiState<List<LeaderboardEntry>>> =
        _refreshTrigger.flatMapLatest { userRepository.observeLeaderboard() }
            .toUiStateFlow("Impossible de charger le classement.")

    val monthlyWinners: StateFlow<UiState<List<MonthlyWinnersRecord>>> =
        _refreshTrigger.flatMapLatest { userRepository.observeMonthlyWinners() }
            .toUiStateFlow("Impossible de charger les gagnants du mois.")

    val appConfig: StateFlow<AppPublicConfig> =
        _refreshTrigger.flatMapLatest { tutorialConfigRepo.observePublicConfig() }
            .catch { emit(AppPublicConfig()) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = AppPublicConfig()
            )

    val adminUsers: StateFlow<UiState<List<UserProfile>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) userRepository.observeAllUsersAdmin().map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
            else flowOf(UiState.Success(emptyList()))
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(extractFirestoreErrorMessage(error, "Erreur chargement utilisateurs")))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminRoles: StateFlow<UiState<List<AdminRoleEntry>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) userRepository.observeAdminsAdmin().map<List<AdminRoleEntry>, UiState<List<AdminRoleEntry>>> { UiState.Success(it) }
            else flowOf(UiState.Success(emptyList()))
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(extractFirestoreErrorMessage(error, "Erreur chargement rôles")))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminAllPayments: StateFlow<UiState<List<SubscriptionPayment>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) subscriptionRepository.observeAllPaymentsAdmin().map<List<SubscriptionPayment>, UiState<List<SubscriptionPayment>>> { UiState.Success(it) }
            else flowOf(UiState.Success(emptyList()))
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(extractFirestoreErrorMessage(error, "Erreur chargement paiements")))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminAllNews: StateFlow<UiState<List<NewsArticle>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) newsRepo.observeAllNewsAdmin().map<List<NewsArticle>, UiState<List<NewsArticle>>> { UiState.Success(it) }
            else flowOf(UiState.Success(emptyList()))
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(extractFirestoreErrorMessage(error, "Erreur chargement articles")))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminAllTutorials: StateFlow<UiState<List<TutorialItem>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) tutorialConfigRepo.observeAllTutorialsAdmin().map<List<TutorialItem>, UiState<List<TutorialItem>>> { UiState.Success(it) }
            else flowOf(UiState.Success(emptyList()))
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(extractFirestoreErrorMessage(error, "Erreur chargement tutoriels")))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminAllReports: StateFlow<UiState<List<AppReport>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) tutorialConfigRepo.observeAllReportsAdmin().map<List<AppReport>, UiState<List<AppReport>>> { UiState.Success(it) }
            else flowOf(UiState.Success(emptyList()))
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(extractFirestoreErrorMessage(error, "Erreur chargement signalements")))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminAllStoreItems: StateFlow<UiState<List<StoreItem>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) wheelAndStoreRepo.observeAllStoreItemsAdmin().map<List<StoreItem>, UiState<List<StoreItem>>> { UiState.Success(it) }
            else flowOf(UiState.Success(emptyList()))
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(extractFirestoreErrorMessage(error, "Erreur chargement Store")))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminPromoCodes: StateFlow<UiState<List<PromoCode>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) wheelAndStoreRepo.observeAllPromoCodesAdmin().map<List<PromoCode>, UiState<List<PromoCode>>> { UiState.Success(it) }
            else flowOf(UiState.Success(emptyList()))
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(extractFirestoreErrorMessage(error, "Erreur chargement codes promo")))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminAccountAppeals: StateFlow<UiState<List<AccountAppeal>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) userRepository.observeAccountAppealsAdmin().map<List<AccountAppeal>, UiState<List<AccountAppeal>>> { UiState.Success(it) }
            else flowOf(UiState.Success(emptyList()))
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(extractFirestoreErrorMessage(error, "Erreur chargement examens 24h")))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    fun observeGameReviews(gameId: String): Flow<List<GameReview>> =
        gameRepository.observeReviews(gameId).catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }

    fun observePostComments(postId: String): Flow<List<ForumComment>> =
        forumRepository.observeComments(postId).catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun recordDownload(game: GameItem, chosenUrl: String = game.downloadUrl) {
        viewModelScope.launch {
            gameRepository.recordDownload(game, chosenUrl)
                .onSuccess { userRepository.syncLeaderboardProfile(firebaseUser, addDownload = true) }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun recordStoreDownload(item: StoreItem) {
        viewModelScope.launch {
            wheelAndStoreRepo.recordStoreDownload(item)
                .onSuccess { userRepository.syncLeaderboardProfile(firebaseUser, addDownload = true) }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun toggleFavorite(game: GameItem, currentlyFavorite: Boolean) {
        val pts = appConfig.value.pointsFavoriteGame
        viewModelScope.launch {
            tutorialConfigRepo.toggleFavorite(game, currentlyFavorite)
                .onSuccess {
                    if (!currentlyFavorite && !firebaseUser.isAnonymous && pts > 0L) {
                        val awarded = userRepository.awardEngagementPoints(
                            eventId = "fav_${game.id}",
                            actionType = EngagementActionType.FAVORITE_GAME,
                            pointsAwarded = pts,
                            targetId = game.id
                        ).getOrDefault(0L)
                        _statusMessage.value = if (awarded > 0L) {
                            "Ajouté aux favoris ! +$awarded pts bonus"
                        } else {
                            "Ajouté aux favoris !"
                        }
                    } else {
                        _statusMessage.value = if (currentlyFavorite) "Retiré des favoris." else "Ajouté aux favoris !"
                    }
                }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun toggleGameLike(game: GameItem, currentlyLiked: Boolean) {
        if (firebaseUser.isAnonymous) {
            _statusMessage.value = "Connecte-toi pour aimer un jeu et gagner des points !"
            return
        }
        val pts = appConfig.value.pointsLikeGame
        viewModelScope.launch {
            gameRepository.toggleGameLike(game, currentlyLiked)
                .onSuccess { nowLiked ->
                    if (nowLiked && pts > 0L) {
                        val awarded = userRepository.awardEngagementPoints(
                            eventId = "like_${game.id}",
                            actionType = EngagementActionType.LIKE_GAME,
                            pointsAwarded = pts,
                            targetId = game.id
                        ).getOrDefault(0L)
                        _statusMessage.value = if (awarded > 0L) {
                            "J'aime enregistré ! +$awarded pts bonus"
                        } else {
                            "J'aime enregistré !"
                        }
                    }
                }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun recordGameShare(game: GameItem, dayKey: String) {
        if (firebaseUser.isAnonymous) return
        val pts = appConfig.value.pointsShareGame
        viewModelScope.launch {
            gameRepository.recordGameShare(game)
            if (pts > 0L) {
                val awarded = userRepository.awardEngagementPoints(
                    eventId = "share_${game.id}_$dayKey",
                    actionType = EngagementActionType.SHARE_GAME,
                    pointsAwarded = pts,
                    targetId = game.id
                ).getOrDefault(0L)
                if (awarded > 0L) {
                    _statusMessage.value = "Merci pour le partage ! +$awarded pts gagnés"
                }
            }
        }
    }

    suspend fun claimDailyOpenPoints(dayKey: String, pts: Long): Long {
        if (firebaseUser.isAnonymous || pts <= 0L) return 0L
        return userRepository.awardEngagementPoints(
            eventId = "daily_$dayKey",
            actionType = EngagementActionType.DAILY_OPEN,
            pointsAwarded = pts,
            targetId = dayKey
        ).onSuccess { awarded ->
            if (awarded > 0L) {
                _statusMessage.value = "Connexion quotidienne : +$awarded pts gagnés !"
            }
        }.getOrDefault(0L)
    }

    suspend fun awardRewardedAdPoints(points: Long = 25L): Result<Long> {
        if (firebaseUser.isAnonymous) {
            return Result.failure(IllegalStateException("Connexion requise pour recevoir la récompense."))
        }
        val safePoints = points.coerceIn(1L, 100L)
        val eventId = "rewarded_ad_${System.currentTimeMillis()}"
        return userRepository.awardEngagementPoints(
            eventId = eventId,
            actionType = EngagementActionType.REWARDED_AD,
            pointsAwarded = safePoints,
            targetId = "admob_rewarded"
        ).onSuccess { awarded ->
            if (awarded > 0L) {
                _statusMessage.value = "Récompense reçue : +$awarded pts bonus !"
            }
        }
    }

    fun removeFavoriteById(gameId: String) {
        viewModelScope.launch {
            tutorialConfigRepo.removeFavoriteById(gameId)
                .onSuccess { _statusMessage.value = "Retiré des favoris." }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    suspend fun spinWheelVerified(
        slice: WheelSliceConfig,
        maxFreeSpinsPer24h: Long
    ): Result<WheelSpinOutcome> {
        val result = wheelAndStoreRepo.spinWheelVerified(slice, maxFreeSpinsPer24h)
        result.onSuccess {
            if (!firebaseUser.isAnonymous) {
                userRepository.syncLeaderboardProfile(firebaseUser)
            }
        }.onFailure { err ->
            _statusMessage.value = err.localizedMessage ?: "Tirage impossible."
        }
        return result
    }

    suspend fun redeemPromoCode(rawCode: String): Result<PromoRedeemOutcome> {
        _isBusy.value = true
        val result = wheelAndStoreRepo.redeemPromoCode(rawCode)
        result.onSuccess { outcome ->
            if (!firebaseUser.isAnonymous) {
                userRepository.syncLeaderboardProfile(firebaseUser)
            }
            _statusMessage.value = "Code ${outcome.code} activé : ${outcome.rewardLabel} !"
        }.onFailure { err ->
            _statusMessage.value = err.localizedMessage ?: "Code promo refusé."
        }
        _isBusy.value = false
        return result
    }

    fun submitGameReview(game: GameItem, rating: Int, comment: String) {
        viewModelScope.launch {
            _isBusy.value = true
            gameRepository.submitReview(game, rating, comment)
                .onSuccess {
                    userRepository.syncLeaderboardProfile(firebaseUser, addReview = true)
                    _statusMessage.value = "Évaluation publiée avec succès !"
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Échec de publication." }
            _isBusy.value = false
        }
    }

    fun submitReport(
        reportType: ReportType,
        targetId: String,
        targetTitle: String,
        reason: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            tutorialConfigRepo.submitReport(reportType, targetId, targetTitle, reason)
                .onSuccess { _statusMessage.value = "Signalement envoyé à l'équipe H.A Gaming Pro." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Échec d'envoi du signalement." }
            _isBusy.value = false
        }
    }

    fun createForumPost(
        title: String,
        content: String,
        topicType: ForumTopicType,
        platformTag: String,
        authorTier: VipTier = VipTier.FREE,
        authorVerified: Boolean = false,
        relatedGame: String = "",
        externalLink: String = "",
        pollQuestion: String = "",
        pollOptions: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            forumRepository.createPost(
                title = title,
                content = content,
                topicType = topicType,
                platformTag = platformTag,
                authorTier = authorTier,
                authorVerified = authorVerified,
                relatedGame = relatedGame,
                externalLink = externalLink,
                pollQuestion = pollQuestion,
                pollOptions = pollOptions
            )
                .onSuccess {
                    userRepository.syncLeaderboardProfile(firebaseUser, addForumPost = true)
                    _statusMessage.value = "Sujet publié sur le forum."
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Impossible de publier." }
            _isBusy.value = false
        }
    }

    private val _sessionViewedKeys = MutableStateFlow<Set<String>>(emptySet())

    fun incrementForumPostViews(postId: String, localCheck: suspend () -> Boolean = { true }) {
        if (postId.isBlank()) return
        val key = "forum_$postId"
        if (_sessionViewedKeys.value.contains(key)) return
        _sessionViewedKeys.update { it + key }
        val currentCount = (forumPosts.value as? UiState.Success)?.data
            ?.firstOrNull { it.id == postId }?.viewsCount ?: 0L
        _forumViewFloors.update { map ->
            val current = map[postId] ?: 0L
            map + (postId to maxOf(current, currentCount + 1L))
        }
        viewModelScope.launch {
            if (firebaseUser.isAnonymous) return@launch
            val result = forumRepository.incrementViews(postId)
            if (result.isSuccess) {
                userRepository.recordView()
            } else {
                Log.w(TAG, "Failed to increment forum views for $postId", result.exceptionOrNull())
                _sessionViewedKeys.update { it - key }
            }
        }
    }

    fun incrementGameViews(game: GameItem, localCheck: suspend () -> Boolean = { true }) {
        if (game.id.isBlank()) return
        val key = "game_${game.id}"
        if (_sessionViewedKeys.value.contains(key)) return
        _sessionViewedKeys.update { it + key }
        val nextCount = game.viewsCount + 1L
        _gameViewFloors.update { map ->
            val current = map[game.id] ?: 0L
            map + (game.id to maxOf(current, nextCount))
        }
        viewModelScope.launch {
            if (firebaseUser.isAnonymous) return@launch
            val result = gameRepository.incrementGameViews(game.id)
            if (result.isSuccess) {
                userRepository.recordView()
            } else {
                Log.w(TAG, "Failed to increment game views for ${game.id}", result.exceptionOrNull())
                _sessionViewedKeys.update { it - key }
            }
        }
    }

    fun incrementNewsViews(article: NewsArticle, localCheck: suspend () -> Boolean = { true }) {
        if (article.id.isBlank()) return
        val key = "news_${article.id}"
        if (_sessionViewedKeys.value.contains(key)) return
        _sessionViewedKeys.update { it + key }
        val nextCount = article.viewsCount + 1L
        _newsViewFloors.update { map ->
            val current = map[article.id] ?: 0L
            map + (article.id to maxOf(current, nextCount))
        }
        viewModelScope.launch {
            if (firebaseUser.isAnonymous) return@launch
            val result = newsRepo.incrementNewsViews(article.id)
            if (result.isSuccess) {
                userRepository.recordView()
            } else {
                Log.w(TAG, "Failed to increment news views for ${article.id}", result.exceptionOrNull())
                _sessionViewedKeys.update { it - key }
            }
        }
    }

    fun incrementTutorialViews(tutorial: TutorialItem, localCheck: suspend () -> Boolean = { true }) {
        if (tutorial.id.isBlank()) return
        val key = "tutorial_${tutorial.id}"
        if (_sessionViewedKeys.value.contains(key)) return
        _sessionViewedKeys.update { it + key }
        val nextCount = tutorial.viewsCount + 1L
        _tutorialViewFloors.update { map ->
            val current = map[tutorial.id] ?: 0L
            map + (tutorial.id to maxOf(current, nextCount))
        }
        viewModelScope.launch {
            if (firebaseUser.isAnonymous) return@launch
            val result = tutorialConfigRepo.incrementTutorialViews(tutorial.id)
            if (result.isSuccess) {
                userRepository.recordView()
            } else {
                Log.w(TAG, "Failed to increment tutorial views for ${tutorial.id}", result.exceptionOrNull())
                _sessionViewedKeys.update { it - key }
            }
        }
    }

    fun recordUserVisit() {
        if (firebaseUser.isAnonymous) return
        viewModelScope.launch {
            userRepository.recordVisit()
        }
    }

    fun completeMandatoryProfile(
        username: String,
        fullName: String,
        country: String,
        preferredCurrency: String,
        deviceModel: String,
        deviceSpecs: String,
        ramGb: Long,
        photoUrl: String,
        onCompleted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            userRepository.completeMandatoryProfile(
                username = username,
                fullName = fullName,
                country = country,
                preferredCurrency = preferredCurrency,
                deviceModel = deviceModel,
                deviceSpecs = deviceSpecs,
                ramGb = ramGb,
                photoUrl = photoUrl
            ).onSuccess {
                _statusMessage.value = "Profil enregistré ! Bienvenue sur H.A Gaming Pro (1 sem. STANDARD VIP dans 1h)."
                onCompleted()
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Erreur lors de l'enregistrement du profil."
            }
            _isBusy.value = false
        }
    }

    fun checkAndGrantDelayedWelcomeVip(profile: UserProfile) {
        viewModelScope.launch {
            val res = userRepository.grantDelayedWelcomeStandardVipIfEligible(profile)
            if (res.getOrDefault(false)) {
                _statusMessage.value = "🎉 Cadeau activé : 1 semaine d'abonnement STANDARD VIP offerte !"
            }
        }
    }

    fun toggleForumLike(postId: String) {
        val currentlyLiked = _likedPostIds.value.contains(postId)
        _likedPostIds.value = if (currentlyLiked) {
            _likedPostIds.value - postId
        } else {
            _likedPostIds.value + postId
        }
        viewModelScope.launch {
            forumRepository.toggleLike(postId, currentlyLiked)
                .onFailure {
                    _likedPostIds.value = if (currentlyLiked) {
                        _likedPostIds.value + postId
                    } else {
                        _likedPostIds.value - postId
                    }
                    _statusMessage.value = it.localizedMessage
                }
        }
    }

    fun addForumComment(postId: String, content: String, replyToName: String? = null) {
        viewModelScope.launch {
            _isBusy.value = true
            forumRepository.addComment(postId, content, replyToName)
                .onSuccess { _statusMessage.value = "Réponse ajoutée." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Échec de l'envoi." }
            _isBusy.value = false
        }
    }

    fun deleteForumPost(postId: String) {
        viewModelScope.launch {
            forumRepository.deletePost(postId)
                .onSuccess { _statusMessage.value = "Publication supprimée." }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminUpdateForumStatus(postId: String, status: ForumStatus) {
        viewModelScope.launch {
            forumRepository.adminUpdateStatus(postId, status)
                .onSuccess { _statusMessage.value = "Statut mis à jour : ${status.label}" }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun sendLiveChatMessage(
        content: String,
        authorTier: VipTier = VipTier.FREE,
        authorVerified: Boolean = false
    ) {
        if (firebaseUser.isAnonymous) {
            _statusMessage.value = "Connectez-vous pour discuter en direct."
            return
        }
        viewModelScope.launch {
            forumRepository.sendLiveChatMessage(content, authorTier, authorVerified)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Échec d'envoi du message." }
        }
    }

    fun deleteLiveChatMessage(messageId: String) {
        viewModelScope.launch {
            forumRepository.deleteLiveChatMessage(messageId)
                .onSuccess { _statusMessage.value = "Message supprimé." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Impossible de supprimer ce message." }
        }
    }

    fun updateUserProfile(
        displayName: String,
        deviceModel: String,
        ramGb: Long,
        notificationsEnabled: Boolean,
        photoUrl: String? = null,
        preferredPlatforms: List<String>? = null,
        preferredPlayMode: String? = null,
        performancePreference: String? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            userRepository.updateProfile(
                displayName = displayName,
                deviceModel = deviceModel,
                ramGb = ramGb,
                notificationsEnabled = notificationsEnabled,
                photoUrl = photoUrl,
                preferredPlatforms = preferredPlatforms,
                preferredPlayMode = preferredPlayMode,
                performancePreference = performancePreference
            )
                .onSuccess { _statusMessage.value = "Profil et préférences mis à jour." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur mise à jour profil." }
            _isBusy.value = false
        }
    }

    fun syncFcmToken(token: String, currentSavedToken: String?) {
        val clean = token.trim().take(512)
        if (clean.isEmpty() || clean == currentSavedToken) return
        viewModelScope.launch {
            userRepository.updateFcmToken(clean)
        }
    }

    fun showStatus(message: String) {
        _statusMessage.value = message
    }

    fun submitSubscriptionOrder(
        tier: VipTier,
        provider: PaymentProvider,
        accountReference: String,
        proofNote: String = "",
        customAmountFcfa: Long? = null,
        customDurationDays: Long? = null,
        customPlanLabel: String? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            subscriptionRepository.createSubscriptionOrder(
                tier = tier,
                provider = provider,
                accountReference = accountReference,
                proofNote = proofNote,
                customAmountFcfa = customAmountFcfa,
                customDurationDays = customDurationDays,
                customPlanLabel = customPlanLabel
            )
                .onSuccess {
                    val label = customPlanLabel?.takeIf { it.isNotBlank() } ?: tier.label
                    _statusMessage.value = "Demande $label (${provider.label}) enregistrée. Activation automatique dès confirmation !"
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur lors de la commande." }
            _isBusy.value = false
        }
    }

    fun adminSaveCategory(
        existingId: String?,
        name: String,
        iconImageKey: String,
        bannerImageKey: String,
        orderIndex: Long
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            gameRepository.adminSaveCategory(existingId, name, iconImageKey, bannerImageKey, orderIndex)
                .onSuccess { _statusMessage.value = "Catégorie enregistrée !" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur catégorie." }
            _isBusy.value = false
        }
    }

    fun adminDeleteCategory(categoryId: String) {
        viewModelScope.launch {
            gameRepository.adminDeleteCategory(categoryId)
                .onSuccess { _statusMessage.value = "Catégorie supprimée." }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminSaveGame(
        existingId: String?,
        title: String,
        categoryName: String,
        coverImageKey: String,
        bannerImageKey: String = "",
        screenshotKeys: List<String> = emptyList(),
        shortDescription: String,
        fullDescription: String,
        features: List<String>,
        fileSize: String,
        version: String,
        minSpecs: String,
        recommendedSpecs: String,
        compatibility: String,
        minRamGb: Long? = null,
        recRamGb: Long? = null,
        minAndroidSdk: Long? = null,
        requiredStorageGb: Long? = null,
        playMode: PlayMode,
        playModeRaw: String = playMode.name,
        genre: String = "",
        platformLabel: String = "",
        downloadUrl: String,
        downloadLinks: List<GameDownloadLink> = emptyList(),
        archivePassword: String = "",
        installVideoUrl: String = "",
        installTutorial: String,
        requiredTier: VipTier,
        featured: Boolean,
        published: Boolean = true
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            gameRepository.adminSaveGame(
                existingId = existingId,
                title = title,
                categoryName = categoryName,
                coverImageKey = coverImageKey,
                bannerImageKey = bannerImageKey,
                screenshotKeys = screenshotKeys,
                shortDescription = shortDescription,
                fullDescription = fullDescription,
                features = features,
                fileSize = fileSize,
                version = version,
                minSpecs = minSpecs,
                recommendedSpecs = recommendedSpecs,
                compatibility = compatibility,
                minRamGb = minRamGb,
                recRamGb = recRamGb,
                minAndroidSdk = minAndroidSdk,
                requiredStorageGb = requiredStorageGb,
                playMode = playMode,
                playModeRaw = playModeRaw,
                genre = genre,
                platformLabel = platformLabel,
                downloadUrl = downloadUrl,
                downloadLinks = downloadLinks,
                archivePassword = archivePassword,
                installVideoUrl = installVideoUrl,
                installTutorial = installTutorial,
                requiredTier = requiredTier,
                featured = featured,
                published = published
            ).onSuccess { savedId ->
                val current = appConfig.value
                val wasDraft = current.draftGameIds.contains(savedId)
                var draftSyncError: String? = null
                if (published && wasDraft) {
                    tutorialConfigRepo.adminSavePublicConfig(current.copy(draftGameIds = current.draftGameIds.filterNot { it == savedId }))
                        .onFailure { draftSyncError = it.localizedMessage }
                } else if (!published && !wasDraft) {
                    tutorialConfigRepo.adminSavePublicConfig(current.copy(draftGameIds = (current.draftGameIds + savedId).distinct()))
                        .onFailure { draftSyncError = it.localizedMessage }
                }
                _statusMessage.value = when {
                    draftSyncError != null -> "Jeu sauvegardé, mais erreur statut brouillon : $draftSyncError"
                    published -> "Jeu publié dans le catalogue !"
                    else -> "Jeu enregistré en brouillon (masqué de l'application)."
                }
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Erreur enregistrement jeu."
            }
            _isBusy.value = false
        }
    }

    fun adminSetGamePublished(gameId: String, published: Boolean) {
        viewModelScope.launch {
            val current = appConfig.value
            val updatedDrafts = if (published) {
                current.draftGameIds.filterNot { it == gameId }
            } else {
                (current.draftGameIds + gameId).distinct()
            }
            tutorialConfigRepo.adminSavePublicConfig(current.copy(draftGameIds = updatedDrafts))
                .onSuccess {
                    _statusMessage.value = if (published) "Jeu publié !" else "Jeu mis en brouillon."
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Erreur changement de statut."
                }
        }
    }

    fun adminDeleteGame(gameId: String) {
        val cleanId = gameId.trim()
        if (cleanId.isEmpty()) {
            _statusMessage.value = "Impossible de supprimer : identifiant du jeu manquant."
            return
        }
        if (_deletingGameIds.value.contains(cleanId)) return
        viewModelScope.launch {
            _deletingGameIds.update { it + cleanId }
            _isBusy.value = true
            try {
                gameRepository.adminDeleteGame(cleanId)
                    .onSuccess {
                        val current = appConfig.value
                        if (current.draftGameIds.contains(cleanId)) {
                            tutorialConfigRepo.adminSavePublicConfig(
                                current.copy(draftGameIds = current.draftGameIds.filterNot { it == cleanId })
                            )
                        }
                        _statusMessage.value = "Jeu supprimé avec succès !"
                    }
                    .onFailure {
                        _statusMessage.value = "Erreur suppression jeu : ${it.localizedMessage ?: "Permission refusée ou réseau indisponible."}"
                    }
            } finally {
                _deletingGameIds.update { it - cleanId }
                _isBusy.value = false
            }
        }
    }

    fun adminDeleteSeedGames() {
        viewModelScope.launch {
            _isBusy.value = true
            val knownIds = (games.value as? UiState.Success)?.data?.map { it.id }.orEmpty()
            gameRepository.adminDeleteSeedGames(knownIds)
                .onSuccess { count ->
                    _statusMessage.value = if (count > 0) {
                        "$count jeu(x) démo supprimé(s). Tes jeux personnels n'ont pas été touchés."
                    } else {
                        "Aucun jeu démo trouvé sur le serveur."
                    }
                }
                .onFailure {
                    _statusMessage.value = "Erreur suppression jeux démo : ${extractFirestoreErrorMessage(it, "Permission refusée ou réseau indisponible.")}"
                }
            _isBusy.value = false
        }
    }

    fun adminDeleteAllGames() {
        viewModelScope.launch {
            _isBusy.value = true
            val knownIds = (games.value as? UiState.Success)?.data?.map { it.id }.orEmpty()
            gameRepository.adminDeleteAllGames(knownIds)
                .onSuccess { count ->
                    val current = appConfig.value
                    if (current.draftGameIds.isNotEmpty()) {
                        tutorialConfigRepo.adminSavePublicConfig(current.copy(draftGameIds = emptyList()))
                    }
                    _statusMessage.value = if (count > 0) {
                        "$count jeu(x) supprimé(s) du catalogue."
                    } else {
                        "Aucun jeu à supprimer sur le serveur."
                    }
                }
                .onFailure {
                    _statusMessage.value = "Erreur suppression totale : ${extractFirestoreErrorMessage(it, "Permission refusée ou réseau indisponible.")}"
                }
            _isBusy.value = false
        }
    }

    fun verifyGamesOnServer() {
        viewModelScope.launch {
            _isBusy.value = true
            gameRepository.verifyGamesOnServer()
                .onSuccess { (realCount, demoCount) ->
                    _statusMessage.value = "Serveur Firestore : $realCount jeu(x) réel(s) + $demoCount jeu(x) démo."
                }
                .onFailure {
                    _statusMessage.value = extractFirestoreErrorMessage(it, "Serveur Firestore injoignable (vérifie ta connexion).")
                }
            _isBusy.value = false
        }
    }

    fun adminSeedCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            val gamesRes = gameRepository.adminSeedCatalogIfEmpty()
            val storeRes = wheelAndStoreRepo.adminSeedStoreAndPromosIfEmpty()
            val seededAny = (gamesRes.getOrNull() == true) || (storeRes.getOrNull() == true)
            if (gamesRes.isFailure && storeRes.isFailure) {
                _statusMessage.value = gamesRes.exceptionOrNull()?.localizedMessage
            } else {
                _statusMessage.value = if (seededAny) {
                    "Catalogue, Tutoriels, Store & Codes promo initiaux publiés !"
                } else {
                    "Le catalogue, le Store et les codes promo sont déjà prêts."
                }
            }
            _isBusy.value = false
        }
    }

    fun adminRestoreMissingCategories() {
        viewModelScope.launch {
            _isBusy.value = true
            gameRepository.adminRestoreMissingCategories()
                .onSuccess { count ->
                    _statusMessage.value = if (count > 0) {
                        "$count plateforme(s) / bannière(s) restaurée(s) (PS3, PS2, Winlator, PC, iOS, PS Vita, Nintendo, Dolphin…) !"
                    } else {
                        "Toutes les plateformes par défaut sont déjà présentes avec leurs fonds."
                    }
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Erreur lors de la restauration des plateformes."
                }
            _isBusy.value = false
        }
    }

    fun adminSaveStoreItem(
        existingId: String?,
        title: String,
        itemType: StoreItemType,
        developer: String,
        description: String,
        version: String,
        fileSize: String,
        compatibility: String,
        iconImageKey: String,
        downloadUrl: String,
        requiredTier: VipTier,
        featured: Boolean,
        published: Boolean = true
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            wheelAndStoreRepo.adminSaveStoreItem(
                existingId, title, itemType, developer, description, version,
                fileSize, compatibility, iconImageKey, downloadUrl, requiredTier, featured, published
            ).onSuccess { _statusMessage.value = "Élément du Store enregistré !" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur Store." }
            _isBusy.value = false
        }
    }

    fun adminDeleteStoreItem(itemId: String) {
        viewModelScope.launch {
            wheelAndStoreRepo.adminDeleteStoreItem(itemId)
                .onSuccess { _statusMessage.value = "Élément retiré du Store." }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminSavePromoCode(
        rawCode: String,
        rewardType: PromoRewardType,
        rewardValue: Long,
        maxUses: Long,
        active: Boolean,
        description: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            wheelAndStoreRepo.adminSavePromoCode(rawCode, rewardType, rewardValue, maxUses, active, description)
                .onSuccess { _statusMessage.value = "Code promo enregistré !" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur code promo." }
            _isBusy.value = false
        }
    }

    fun adminDeletePromoCode(codeId: String) {
        viewModelScope.launch {
            wheelAndStoreRepo.adminDeletePromoCode(codeId)
                .onSuccess { _statusMessage.value = "Code promo supprimé." }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminPublishNews(
        title: String,
        category: NewsCategory,
        summary: String,
        content: String,
        coverImageKey: String,
        externalUrl: String = "",
        published: Boolean = true
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            newsRepo.adminPublishNews(title, category, summary, content, coverImageKey, externalUrl, published)
                .onSuccess {
                    _statusMessage.value = if (published) "Article publié !" else "Article enregistré en brouillon."
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur publication." }
            _isBusy.value = false
        }
    }

    fun adminSetNewsPublished(articleId: String, published: Boolean) {
        viewModelScope.launch {
            newsRepo.adminSetNewsPublished(articleId, published)
                .onSuccess {
                    _statusMessage.value = if (published) "Article publié !" else "Article mis en brouillon."
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur changement de statut." }
        }
    }

    fun adminDeleteNews(articleId: String) {
        viewModelScope.launch {
            newsRepo.adminDeleteNews(articleId)
                .onSuccess { _statusMessage.value = "Article supprimé." }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminSaveTutorial(
        existingId: String?,
        title: String,
        category: TutorialCategory,
        description: String,
        content: String,
        coverImageKey: String,
        youtubeUrl: String,
        published: Boolean = true
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            tutorialConfigRepo.adminSaveTutorial(
                existingId, title, category, description, content, coverImageKey, youtubeUrl, published
            ).onSuccess { _statusMessage.value = "Tutoriel enregistré !" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur enregistrement tutoriel." }
            _isBusy.value = false
        }
    }

    fun adminDeleteTutorial(tutorialId: String) {
        viewModelScope.launch {
            tutorialConfigRepo.adminDeleteTutorial(tutorialId)
                .onSuccess { _statusMessage.value = "Tutoriel supprimé." }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminSendNotification(
        title: String,
        body: String,
        type: NotificationType,
        targetUserId: String = "ALL",
        targetRoute: String = "",
        targetId: String = "",
        targetUrl: String = ""
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            newsRepo.adminSendNotification(title, body, type, targetUserId, targetRoute, targetId, targetUrl)
                .onSuccess { _statusMessage.value = "Notification envoyée aux utilisateurs." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur envoi notification." }
            _isBusy.value = false
        }
    }

    fun adminAwardMonthlyTop3Vip(monthKey: String, top3Entries: List<LeaderboardEntry>) {
        viewModelScope.launch {
            _isBusy.value = true
            userRepository.adminAwardMonthlyTop3Vip(monthKey, top3Entries)
                .onSuccess {
                    _statusMessage.value = "1 semaine VIP offerte aux Top 3 joueurs du mois ($monthKey) !"
                }
                .onFailure {
                    _statusMessage.value = it.localizedMessage ?: "Impossible d'attribuer les récompenses VIP."
                }
            _isBusy.value = false
        }
    }

    fun adminConfirmPayment(payment: SubscriptionPayment) {
        viewModelScope.launch {
            _isBusy.value = true
            subscriptionRepository.adminConfirmPayment(payment)
                .onSuccess { _statusMessage.value = "Paiement confirmé et pass ${payment.resolvedTier().label} activé !" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur confirmation." }
            _isBusy.value = false
        }
    }

    fun adminRejectPayment(paymentId: String) {
        viewModelScope.launch {
            subscriptionRepository.adminRejectPayment(paymentId)
                .onSuccess { _statusMessage.value = "Paiement refusé." }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminUpdateUserVip(targetUserId: String, tier: VipTier, durationDays: Long) {
        viewModelScope.launch {
            userRepository.adminUpdateUserVip(targetUserId, tier, durationDays)
                .onSuccess { _statusMessage.value = "Abonnement utilisateur mis à jour." }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminSetUserBanned(targetUserId: String, banned: Boolean) {
        viewModelScope.launch {
            userRepository.adminSetUserBanned(targetUserId, banned)
                .onSuccess {
                    _statusMessage.value = if (banned) "Utilisateur suspendu." else "Utilisateur réactivé."
                }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminSetRole(targetUser: UserProfile, role: String) {
        viewModelScope.launch {
            userRepository.adminSetRole(targetUser, role)
                .onSuccess { _statusMessage.value = "Rôle $role attribué à ${targetUser.displayName}." }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminRemoveRole(targetUserId: String) {
        viewModelScope.launch {
            userRepository.adminRemoveRole(targetUserId)
                .onSuccess { _statusMessage.value = "Rôle admin/modérateur retiré." }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminContactUser(targetUserId: String, subject: String, message: String) {
        viewModelScope.launch {
            _isBusy.value = true
            userRepository.adminContactUser(targetUserId, subject, message)
                .onSuccess { _statusMessage.value = "Message envoyé dans les notifications de l'utilisateur !" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Échec d'envoi du message." }
            _isBusy.value = false
        }
    }

    fun adminDeleteAndBlockUser(targetUser: UserProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            userRepository.adminDeleteAndBlockUser(targetUser)
                .onSuccess { _statusMessage.value = "Utilisateur supprimé et identifiants bloqués." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Impossible de supprimer ce compte." }
            _isBusy.value = false
        }
    }

    fun submitAccountAppeal(reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val email = firebaseUser.email.orEmpty()
            val display = com.example.ui.auth.parseSyntheticPhoneFromEmail(email) ?: email.ifBlank { firebaseUser.uid }
            userRepository.submitAccountAppeal(display, email, reason)
                .onSuccess { _statusMessage.value = "Demande d'examen 24h envoyée à l'administrateur." }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Échec d'envoi de la demande." }
            _isBusy.value = false
        }
    }

    fun adminResolveAccountAppeal(appeal: AccountAppeal, approve: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            userRepository.adminResolveAccountAppeal(appeal, approve)
                .onSuccess {
                    _statusMessage.value = if (approve) "Compte débloqué avec succès !" else "Demande d'examen refusée."
                }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur traitement de la demande." }
            _isBusy.value = false
        }
    }

    fun adminUpdateReportStatus(reportId: String, status: ReportStatus) {
        viewModelScope.launch {
            tutorialConfigRepo.adminUpdateReportStatus(reportId, status)
                .onSuccess { _statusMessage.value = "Signalement marqué : ${status.label}" }
                .onFailure { _statusMessage.value = it.localizedMessage }
        }
    }

    fun adminSaveAppConfig(config: AppPublicConfig) {
        viewModelScope.launch {
            _isBusy.value = true
            tutorialConfigRepo.adminSavePublicConfig(config)
                .onSuccess { _statusMessage.value = "Configuration globale mise à jour !" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Erreur configuration." }
            _isBusy.value = false
        }
    }
}
