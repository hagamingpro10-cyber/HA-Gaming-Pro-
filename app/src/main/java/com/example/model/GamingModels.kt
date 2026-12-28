package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class GameCategory(val label: String) {
    ANDROID("Android"),
    IOS("iOS"),
    PSP("PSP"),
    PS_VITA("PS Vita"),
    PS2("PS2"),
    PS3("PS3"),
    PC("PC"),
    NINTENDO("Nintendo"),
    DOLPHIN("Dolphin"),
    WINLATOR("Winlator"),
    GAMEHUB("Gamehub");

    companion object {
        fun fromLabel(raw: String): GameCategory =
            entries.firstOrNull {
                it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
            } ?: ANDROID
    }
}

enum class PlayMode(val label: String) {
    OFFLINE("Hors ligne"),
    ONLINE("En ligne"),
    HYBRID("Hors ligne & En ligne");

    companion object {
        fun fromRaw(raw: String): PlayMode =
            entries.firstOrNull { it.name.equals(raw, true) } ?: OFFLINE

        fun displayLabel(raw: String): String =
            entries.firstOrNull { it.name.equals(raw, true) }?.label ?: raw.ifBlank { OFFLINE.label }
    }
}

enum class EngagementActionType(val label: String) {
    DAILY_OPEN("Ouverture quotidienne"),
    LIKE_GAME("J'aime sur un jeu"),
    SHARE_GAME("Partage d'un jeu"),
    FAVORITE_GAME("Ajout aux favoris"),
    DOWNLOAD_GAME("Téléchargement"),
    REVIEW_GAME("Avis publié"),
    FORUM_POST("Sujet forum"),
    REWARDED_AD("Vidéo récompensée")
}

@Keep
@IgnoreExtraProperties
data class BadgeTierConfig(
    val title: String = "Débutant",
    val minPoints: Long = 0L,
    val colorHex: Long = 0xFF60A5FA
)

fun defaultBadgeTiers(): List<BadgeTierConfig> = listOf(
    BadgeTierConfig(title = "Débutant", minPoints = 0L, colorHex = 0xFF60A5FA),
    BadgeTierConfig(title = "Fans", minPoints = 100L, colorHex = 0xFF10B981),
    BadgeTierConfig(title = "Gamer Actif", minPoints = 300L, colorHex = 0xFF3B82F6),
    BadgeTierConfig(title = "Gaming Pro", minPoints = 700L, colorHex = 0xFFF59E0B),
    BadgeTierConfig(title = "Légende H.A", minPoints = 1500L, colorHex = 0xFFEF4444)
)

fun resolveLoyaltyBadge(points: Long, tiers: List<BadgeTierConfig>): BadgeTierConfig {
    val active = tiers.ifEmpty { defaultBadgeTiers() }
    return active.sortedBy { it.minPoints }.lastOrNull { points >= it.minPoints }
        ?: active.minByOrNull { it.minPoints }
        ?: BadgeTierConfig()
}

enum class VipTier(
    val label: String,
    val priceFcfa: Long,
    val periodLabel: String,
    val durationDays: Long,
    val rank: Int,
    val isAdFree: Boolean,
    val perks: List<String>
) {
    FREE(
        label = "Gratuit",
        priceFcfa = 0L,
        periodLabel = "Illimité",
        durationDays = 0L,
        rank = 0,
        isAdFree = false,
        perks = listOf(
            "Accès aux jeux gratuits et tutoriels de base",
            "Accès au forum communautaire et aux actualités",
            "Contient des bannières de recommandation"
        )
    ),
    STANDARD(
        label = "STANDARD",
        priceFcfa = 500L,
        periodLabel = "500 FCFA / semaine",
        durationDays = 7L,
        rank = 1,
        isAdFree = false,
        perks = listOf(
            "Accès aux téléchargements Standard & miroirs rapides",
            "Configurations optimisées Android / PSP / PS2",
            "Badge membre Standard (bannières promo présentes)"
        )
    ),
    PREMIUM(
        label = "PREMIUM",
        priceFcfa = 2000L,
        periodLabel = "2 000 FCFA / mois",
        durationDays = 30L,
        rank = 2,
        isAdFree = true,
        perks = listOf(
            "0 publicité dans toute l'application",
            "Bibliothèque PS Vita, Dolphin, Nintendo & PC + 60 FPS",
            "Assistant IA Pro & 7 Thèmes VIP (dont Mode sombre)"
        )
    ),
    PREMIUM_PLUS(
        label = "PREMIUM PLUS MAX",
        priceFcfa = 10000L,
        periodLabel = "10 000 FCFA / an",
        durationDays = 365L,
        rank = 3,
        isAdFree = true,
        perks = listOf(
            "0 publicité + accès complet dont PS3 & Winlator",
            "Contacter directement le propriétaire sur le Forum VIP",
            "7 Thèmes VIP (dont Mode sombre) + Assistant IA Pro + Accès anticipé"
        )
    );

    companion object {
        fun fromRaw(raw: String): VipTier =
            entries.firstOrNull { it.name == raw } ?: FREE
    }
}

enum class PaymentCountry(
    val label: String,
    val flagEmoji: String,
    val providers: List<PaymentProvider>
) {
    ALL_REGIONS(
        "Tous les moyens",
        "🌐",
        PaymentProvider.entries.filterNot { it == PaymentProvider.BANK_TRANSFER }
    ),
    COTE_DIVOIRE(
        "Côte d'Ivoire",
        "🇨🇮",
        listOf(
            PaymentProvider.ORANGE_MONEY,
            PaymentProvider.MTN_MOMO,
            PaymentProvider.MOOV_MONEY,
            PaymentProvider.WAVE,
            PaymentProvider.VISA_MASTERCARD,
            PaymentProvider.AMEX,
            PaymentProvider.PAYPAL,
            PaymentProvider.GOOGLE_PAY
        )
    ),
    SENEGAL(
        "Sénégal",
        "🇸🇳",
        listOf(
            PaymentProvider.ORANGE_MONEY,
            PaymentProvider.WAVE,
            PaymentProvider.VISA_MASTERCARD,
            PaymentProvider.PAYPAL,
            PaymentProvider.GOOGLE_PAY
        )
    ),
    CAMEROUN(
        "Cameroun",
        "🇨🇲",
        listOf(
            PaymentProvider.ORANGE_MONEY,
            PaymentProvider.MTN_MOMO,
            PaymentProvider.VISA_MASTERCARD,
            PaymentProvider.PAYPAL,
            PaymentProvider.GOOGLE_PAY
        )
    ),
    MALI_BF(
        "Mali / Burkina Faso",
        "🇲🇱",
        listOf(
            PaymentProvider.ORANGE_MONEY,
            PaymentProvider.MOOV_MONEY,
            PaymentProvider.WAVE,
            PaymentProvider.VISA_MASTERCARD,
            PaymentProvider.PAYPAL,
            PaymentProvider.GOOGLE_PAY
        )
    ),
    BENIN_TOGO(
        "Bénin / Togo",
        "🇧🇯",
        listOf(
            PaymentProvider.MTN_MOMO,
            PaymentProvider.MOOV_MONEY,
            PaymentProvider.WAVE,
            PaymentProvider.VISA_MASTERCARD,
            PaymentProvider.PAYPAL,
            PaymentProvider.GOOGLE_PAY
        )
    ),
    INTERNATIONAL(
        "International / Europe",
        "🌍",
        listOf(
            PaymentProvider.VISA_MASTERCARD,
            PaymentProvider.AMEX,
            PaymentProvider.PAYPAL,
            PaymentProvider.GOOGLE_PAY
        )
    );
}

enum class PaymentProvider(val label: String, val hint: String) {
    ORANGE_MONEY("Orange Money", "Numéro Orange Money (ex: +225 07...)"),
    MTN_MOMO("MTN Mobile Money", "Numéro MTN MoMo (ex: +225 05...)"),
    MOOV_MONEY("Moov Money", "Numéro Moov Money (ex: +225 01...)"),
    WAVE("Wave", "Numéro Wave Mobile"),
    VISA_MASTERCARD("Visa / Mastercard", "4 derniers chiffres ou référence carte"),
    AMEX("American Express", "4 derniers chiffres ou référence Amex"),
    PAYPAL("PayPal", "Adresse e-mail PayPal"),
    GOOGLE_PAY("Google Pay", "E-mail ou ID de transaction Google Pay"),
    BANK_TRANSFER("Virement bancaire", "Nom du titulaire / Référence du virement");

    companion object {
        fun fromRaw(raw: String): PaymentProvider =
            entries.firstOrNull { it.name == raw } ?: ORANGE_MONEY
    }
}

fun defaultPlanPaymentProviders(): List<String> = listOf(
    PaymentProvider.ORANGE_MONEY.name,
    PaymentProvider.MTN_MOMO.name,
    PaymentProvider.MOOV_MONEY.name,
    PaymentProvider.WAVE.name,
    PaymentProvider.VISA_MASTERCARD.name,
    PaymentProvider.AMEX.name,
    PaymentProvider.PAYPAL.name,
    PaymentProvider.GOOGLE_PAY.name
)

@Keep
@IgnoreExtraProperties
data class SubscriptionPlanConfig(
    val id: String = "",
    val label: String = "",
    val baseTier: String = VipTier.STANDARD.name,
    val priceFcfa: Long = 500L,
    val durationDays: Long = 7L,
    val enabledPaymentProviders: List<String> = defaultPlanPaymentProviders(),
    val unlockedPerks: List<String> = emptyList(),
    val limitedPerks: List<String> = emptyList(),
    val enabled: Boolean = true,
    val isBuiltIn: Boolean = false
) {
    fun resolvedBaseTier(): VipTier =
        VipTier.fromRaw(baseTier).takeIf { it != VipTier.FREE } ?: VipTier.STANDARD

    fun resolvedProviders(): List<PaymentProvider> =
        enabledPaymentProviders
            .mapNotNull { raw ->
                PaymentProvider.entries.firstOrNull { it.name == raw && it != PaymentProvider.BANK_TRANSFER }
            }
            .distinct()
            .ifEmpty { defaultPlanPaymentProviders().map { PaymentProvider.fromRaw(it) } }
}

fun defaultSubscriptionPlans(): List<SubscriptionPlanConfig> = listOf(
    SubscriptionPlanConfig(
        id = "STANDARD",
        label = "STANDARD",
        baseTier = VipTier.STANDARD.name,
        priceFcfa = 500L,
        durationDays = 7L,
        enabledPaymentProviders = defaultPlanPaymentProviders(),
        unlockedPerks = listOf(
            "Accès aux téléchargements Standard & miroirs rapides",
            "Configurations optimisées Android / PSP / PS2",
            "Assistant IA, Mini-Jeux & Quiz, Langues & Sonneries VIP",
            "Chat Live & Contact Administrateur dans le Forum"
        ),
        limitedPerks = listOf(
            "Bannières publicitaires toujours présentes",
            "Thèmes VIP exclusifs réservés à Premium & Plus Max",
            "Jeux PS3 & Winlator réservés à Premium Plus Max"
        ),
        enabled = true,
        isBuiltIn = true
    ),
    SubscriptionPlanConfig(
        id = "PREMIUM",
        label = "PREMIUM",
        baseTier = VipTier.PREMIUM.name,
        priceFcfa = 2000L,
        durationDays = 30L,
        enabledPaymentProviders = defaultPlanPaymentProviders(),
        unlockedPerks = listOf(
            "0 publicité dans toute l'application",
            "Bibliothèque PS Vita, Dolphin, Nintendo & PC + 60 FPS",
            "Assistant IA Pro & 7 Thèmes VIP (dont Mode sombre)",
            "Toutes les langues, sonneries, Mini-Jeux, Quiz & Chat Live"
        ),
        limitedPerks = listOf(
            "Catalogue PS3 & Winlator réservé à Premium Plus Max",
            "Accès anticipé exclusif réservé à Premium Plus Max"
        ),
        enabled = true,
        isBuiltIn = true
    ),
    SubscriptionPlanConfig(
        id = "PREMIUM_PLUS",
        label = "PREMIUM PLUS MAX",
        baseTier = VipTier.PREMIUM_PLUS.name,
        priceFcfa = 10000L,
        durationDays = 365L,
        enabledPaymentProviders = defaultPlanPaymentProviders(),
        unlockedPerks = listOf(
            "0 publicité + accès complet dont PS3 & Winlator",
            "Contacter directement le propriétaire sur le Forum VIP",
            "7 Thèmes VIP (dont Mode sombre) + Assistant IA Pro + Accès anticipé",
            "Toutes les langues, sonneries, Mini-Jeux, Quiz & Chat Live"
        ),
        limitedPerks = emptyList(),
        enabled = true,
        isBuiltIn = true
    )
)

fun isPaymentProviderConfigured(provider: PaymentProvider, config: AppPublicConfig): Boolean = when (provider) {
    PaymentProvider.ORANGE_MONEY -> config.orangeMoneyNumber.isNotBlank()
    PaymentProvider.MTN_MOMO -> config.mtnMomoNumber.isNotBlank()
    PaymentProvider.MOOV_MONEY -> config.moovMoneyNumber.isNotBlank()
    PaymentProvider.WAVE -> config.waveNumber.isNotBlank() || config.wavePaymentUrl.isNotBlank()
    PaymentProvider.VISA_MASTERCARD -> config.cardCheckoutUrl.isNotBlank()
    PaymentProvider.AMEX -> config.cardCheckoutUrl.isNotBlank()
    PaymentProvider.PAYPAL -> config.paypalPaymentUrl.isNotBlank()
    PaymentProvider.GOOGLE_PAY -> config.googlePayUrl.isNotBlank()
    PaymentProvider.BANK_TRANSFER -> false
}

enum class PaymentStatus(val label: String) {
    PENDING("En attente"),
    CONFIRMED("Confirmé"),
    REJECTED("Refusé"),
    EXPIRED("Expiré");

    companion object {
        fun fromRaw(raw: String): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class ForumTopicType(val label: String) {
    DISCUSSION("Discussion"),
    EXPERIENCE("Retour d'expérience"),
    SUPPORT("Aide technique"),
    BUG_REPORT("Signalement bug"),
    ADMIN_CONTACT("Contacter le propriétaire – VIP"),
    OFFICIAL_ANNOUNCEMENT("Annonce officielle");

    companion object {
        fun fromRaw(raw: String): ForumTopicType =
            entries.firstOrNull { it.name == raw } ?: DISCUSSION
    }
}

enum class ForumStatus(val label: String) {
    OPEN("Ouvert"),
    RESOLVED("Résolu"),
    PINNED("Épinglé");

    companion object {
        fun fromRaw(raw: String): ForumStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

enum class NewsCategory(val label: String) {
    SORTIE("Nouvelle sortie"),
    MISE_A_JOUR("Mise à jour"),
    TUTORIEL("Tutoriel"),
    EVENEMENT("Événement"),
    ANNONCE("Annonce");

    companion object {
        fun fromRaw(raw: String): NewsCategory =
            entries.firstOrNull { it.name == raw } ?: ANNONCE
    }
}

enum class TutorialCategory(val label: String) {
    ANDROID_INSTALL("Installer un jeu Android"),
    ISO_FILES("Utiliser des fichiers ISO"),
    PPSSPP_CONFIG("Configurer PPSSPP"),
    PS2_EMULATOR("Configurer émulateur PS2"),
    WINLATOR("Utiliser Winlator"),
    PC_GAMES("Installer jeux PC"),
    IOS_TUTORIALS("Tutoriels iOS"),
    ERROR_FIXES("Résoudre erreurs courantes"),
    TIPS_TRICKS("Astuces et conseils");

    companion object {
        fun fromRaw(raw: String): TutorialCategory =
            entries.firstOrNull { it.name == raw } ?: ANDROID_INSTALL
    }
}

enum class NotificationType(val label: String) {
    NEW_GAME("Nouveau jeu"),
    UPDATE("Mise à jour"),
    NEWS("Actualité"),
    ANNOUNCEMENT("Annonce"),
    VIP("Abonnement VIP"),
    ADMIN_MSG("Message admin"),
    TUTORIAL("Tutoriel"),
    FORUM_REPLY("Réponse forum");

    companion object {
        fun fromRaw(raw: String): NotificationType =
            entries.firstOrNull { it.name == raw } ?: ANNOUNCEMENT
    }
}

enum class ReportType(val label: String) {
    BROKEN_LINK("Lien défectueux"),
    FORUM_ABUSE("Contenu abusif forum"),
    TECHNICAL_ISSUE("Problème technique"),
    APP_RATING("Note de l'application"),
    ACCOUNT_APPEAL("Examen compte supprimé");

    companion object {
        fun fromRaw(raw: String): ReportType =
            entries.firstOrNull { it.name == raw } ?: TECHNICAL_ISSUE
    }
}

enum class ReportStatus(val label: String) {
    OPEN("Ouvert"),
    RESOLVED("Résolu"),
    DISMISSED("Classé");

    companion object {
        fun fromRaw(raw: String): ReportStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

enum class StoreItemType(val label: String) {
    APP("Applications"),
    EMULATOR("Émulateurs");

    companion object {
        fun fromRaw(raw: String): StoreItemType =
            entries.firstOrNull { it.name.equals(raw, true) || it.label.equals(raw, true) } ?: APP
    }
}

enum class WheelRewardType(val label: String) {
    ZERO("0 points (Pas de chance)"),
    POINTS("Points bonus"),
    NO_LUCK("PAS DE CHANCE"),
    VIP_1_WEEK("1 semaine VIP"),
    VIP_2_WEEKS("2 semaines VIP"),
    DOUBLE_TURN("2X double tourne");

    companion object {
        fun fromRaw(raw: String): WheelRewardType =
            entries.firstOrNull { it.name == raw } ?: NO_LUCK
    }
}

data class WheelSliceConfig(
    val index: Int,
    val title: String,
    val shortLabel: String,
    val rewardType: WheelRewardType,
    val baseValue: Long,
    val colorHex: Long,
    val weight: Int
)

object WheelCatalog {
    val slices: List<WheelSliceConfig> = listOf(
        WheelSliceConfig(0, "0 points — Pas de chance", "0 pts", WheelRewardType.ZERO, 0L, 0xFF1F2937, 14),
        WheelSliceConfig(1, "10 points", "10 pts", WheelRewardType.POINTS, 10L, 0xFF0EA5E9, 20),
        WheelSliceConfig(2, "25 points", "25 pts", WheelRewardType.POINTS, 25L, 0xFF2563EB, 16),
        WheelSliceConfig(3, "50 points", "50 pts", WheelRewardType.POINTS, 50L, 0xFF10B981, 12),
        WheelSliceConfig(4, "100 points", "100 pts", WheelRewardType.POINTS, 100L, 0xFFF59E0B, 8),
        WheelSliceConfig(5, "250 points", "250 pts", WheelRewardType.POINTS, 250L, 0xFFEC4899, 4),
        WheelSliceConfig(6, "PAS DE CHANCE", "PAS DE CHANCE", WheelRewardType.NO_LUCK, 0L, 0xFFEF4444, 14),
        WheelSliceConfig(7, "1 semaine VIP", "1 sem. VIP", WheelRewardType.VIP_1_WEEK, 7L, 0xFF8B5CF6, 4),
        WheelSliceConfig(8, "2 semaines VIP", "2 sem. VIP", WheelRewardType.VIP_2_WEEKS, 14L, 0xFF06B6D4, 2),
        WheelSliceConfig(9, "2X double tourne", "2X TOURNE", WheelRewardType.DOUBLE_TURN, 2L, 0xFF1D4ED8, 6)
    )

    fun pickWeightedSlice(): WheelSliceConfig {
        val totalWeight = slices.sumOf { it.weight }.coerceAtLeast(1)
        var roll = (0 until totalWeight).random()
        for (slice in slices) {
            roll -= slice.weight
            if (roll < 0) return slice
        }
        return slices[1]
    }
}

enum class PromoRewardType(val label: String) {
    POINTS("Points bonus"),
    VIP_DAYS("Jours VIP Premium"),
    EXTRA_SPINS("Tours de roue bonus");

    companion object {
        fun fromRaw(raw: String): PromoRewardType =
            entries.firstOrNull { it.name == raw } ?: POINTS
    }
}

@Keep
@IgnoreExtraProperties
data class GameDownloadLink(
    val label: String = "",
    val url: String = ""
)

@Keep
@IgnoreExtraProperties
data class AdminRoleEntry(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val role: String = "MODERATOR",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val username: String = "",
    val fullName: String = "",
    val country: String = "",
    val preferredCurrency: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val deviceModel: String? = null,
    val deviceSpecs: String? = null,
    val ramGb: Long? = null,
    val vipTier: String = VipTier.FREE.name,
    val vipExpiresAt: Timestamp? = null,
    val banned: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val profileCompleted: Boolean = false,
    val welcomeVipEligibleAtMs: Long = 0L,
    val welcomeVipGranted: Boolean = false,
    val totalVisits: Long = 0L,
    val totalViews: Long = 0L,
    val preferredPlatforms: List<String> = emptyList(),
    val preferredPlayMode: String = PlayMode.OFFLINE.name,
    val performancePreference: String = "Équilibré (60 FPS)",
    val bonusPoints: Long = 0L,
    val wheelWindowStart: Timestamp? = null,
    val wheelSpinsUsedInWindow: Long = 0L,
    val wheelExtraSpins: Long = 0L,
    val wheelDoubleNext: Boolean = false,
    val lastSpinId: String? = null,
    val lastPromoCode: String? = null,
    val lastPointEventId: String? = null,
    val fcmToken: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedTier(): VipTier {
        val tier = VipTier.fromRaw(vipTier)
        if (tier == VipTier.FREE) return VipTier.FREE
        val expires = vipExpiresAt?.toDate()?.time
        return if (expires != null && expires < System.currentTimeMillis()) VipTier.FREE else tier
    }

    fun isVipExpired(): Boolean {
        val tier = VipTier.fromRaw(vipTier)
        if (tier == VipTier.FREE) return false
        val expires = vipExpiresAt?.toDate()?.time ?: return false
        return expires < System.currentTimeMillis()
    }

    fun freeSpinsRemaining(maxFreePer24h: Long, nowMillis: Long = System.currentTimeMillis()): Int {
        val cap = maxFreePer24h.coerceIn(1L, 5L).toInt()
        val windowStartMs = wheelWindowStart?.toDate()?.time ?: return cap
        val windowDurationMs = 24L * 60L * 60L * 1000L
        if (nowMillis - windowStartMs >= windowDurationMs) return cap
        return (cap - wheelSpinsUsedInWindow.toInt()).coerceIn(0, cap)
    }

    fun millisUntilNextFreeSpin(nowMillis: Long = System.currentTimeMillis()): Long {
        val windowStartMs = wheelWindowStart?.toDate()?.time ?: return 0L
        val windowDurationMs = 24L * 60L * 60L * 1000L
        val elapsed = nowMillis - windowStartMs
        return if (elapsed >= windowDurationMs) 0L else (windowDurationMs - elapsed)
    }
}

@Keep
@IgnoreExtraProperties
data class GameCategoryItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val iconImageKey: String = "",
    val bannerImageKey: String = "",
    val orderIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MonthlyWinnersRecord(
    @DocumentId val id: String = "",
    val monthKey: String = "",
    val winnerUids: List<String> = emptyList(),
    val winnerNames: List<String> = emptyList(),
    val awardedBy: String = "",
    @ServerTimestamp val awardedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = GameCategory.ANDROID.label,
    val coverImageKey: String = "img_game_action",
    val bannerImageKey: String = "",
    val screenshotKeys: List<String> = emptyList(),
    val shortDescription: String = "",
    val fullDescription: String = "",
    val features: List<String> = emptyList(),
    val fileSize: String = "",
    val version: String = "",
    val minSpecs: String = "",
    val recommendedSpecs: String = "",
    val compatibility: String = "",
    val minRamGb: Long? = null,
    val recRamGb: Long? = null,
    val minAndroidSdk: Long? = null,
    val requiredStorageGb: Long? = null,
    val playMode: String = PlayMode.OFFLINE.name,
    val genre: String = "",
    val platformLabel: String = "",
    val downloadUrl: String = "",
    val downloadLinks: List<GameDownloadLink> = emptyList(),
    val archivePassword: String = "",
    val installVideoUrl: String = "",
    val installTutorial: String = "",
    val requiredTier: String = VipTier.FREE.name,
    val ratingAvg: Double = 0.0,
    val ratingCount: Long = 0L,
    val downloadCount: Long = 0L,
    val likesCount: Long = 0L,
    val sharesCount: Long = 0L,
    val viewsCount: Long = 0L,
    val featured: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedCategory(): GameCategory = GameCategory.fromLabel(category)
    fun resolvedPlayMode(): PlayMode = PlayMode.fromRaw(playMode)
    fun resolvedPlayModeLabel(): String = PlayMode.displayLabel(playMode)
    fun resolvedRequiredTier(): VipTier = VipTier.fromRaw(requiredTier)
    fun resolvedBannerImageKey(): String = bannerImageKey.ifBlank { coverImageKey }
    fun resolvedDownloadLinks(): List<GameDownloadLink> {
        val valid = downloadLinks.filter { it.url.isNotBlank() }.map {
            GameDownloadLink(label = it.label.ifBlank { "Lien de téléchargement" }, url = it.url.trim())
        }
        if (valid.isNotEmpty()) return valid
        return if (downloadUrl.isNotBlank()) {
            listOf(GameDownloadLink(label = "Téléchargement principal", url = downloadUrl.trim()))
        } else {
            emptyList()
        }
    }
}

@Keep
@IgnoreExtraProperties
data class StoreItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val itemType: String = StoreItemType.APP.name,
    val developer: String = "Équipe H.A Gaming Pro",
    val description: String = "",
    val version: String = "v1.0",
    val fileSize: String = "25 Mo",
    val compatibility: String = "Android 8+",
    val iconImageKey: String = "img_game_retro",
    val downloadUrl: String = "",
    val requiredTier: String = VipTier.FREE.name,
    val featured: Boolean = false,
    val downloadCount: Long = 0L,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedItemType(): StoreItemType = StoreItemType.fromRaw(itemType)
    fun resolvedRequiredTier(): VipTier = VipTier.fromRaw(requiredTier)
}

@Keep
@IgnoreExtraProperties
data class WheelSpinRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val rewardType: String = WheelRewardType.NO_LUCK.name,
    val rewardLabel: String = "",
    val pointsAwarded: Long = 0L,
    val vipDaysAwarded: Long = 0L,
    val multiplierApplied: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun resolvedRewardType(): WheelRewardType = WheelRewardType.fromRaw(rewardType)
}

@Keep
@IgnoreExtraProperties
data class PromoCode(
    @DocumentId val id: String = "",
    val code: String = "",
    val rewardType: String = PromoRewardType.POINTS.name,
    val rewardValue: Long = 50L,
    val maxUses: Long = 100L,
    val usedCount: Long = 0L,
    val active: Boolean = true,
    val description: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedRewardType(): PromoRewardType = PromoRewardType.fromRaw(rewardType)
}

@Keep
@IgnoreExtraProperties
data class GameReview(
    @DocumentId val id: String = "",
    val gameId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ForumPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val authorTier: String = VipTier.FREE.name,
    val authorVerified: Boolean = false,
    val topicType: String = ForumTopicType.DISCUSSION.name,
    val platformTag: String = "Android",
    val relatedGame: String? = null,
    val externalLink: String? = null,
    val pollQuestion: String? = null,
    val pollOptions: List<String> = emptyList(),
    val title: String = "",
    val content: String = "",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val viewsCount: Long = 0L,
    val status: String = ForumStatus.OPEN.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedTopicType(): ForumTopicType = ForumTopicType.fromRaw(topicType)
    fun resolvedStatus(): ForumStatus = ForumStatus.fromRaw(status)
    fun resolvedAuthorTier(): VipTier = VipTier.fromRaw(authorTier)
}

@Keep
@IgnoreExtraProperties
data class ForumComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val replyToName: String? = null,
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveChatMessage(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val authorTier: String = VipTier.FREE.name,
    val authorVerified: Boolean = false,
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun resolvedAuthorTier(): VipTier = VipTier.fromRaw(authorTier)
}

@Keep
@IgnoreExtraProperties
data class NewsArticle(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = NewsCategory.ANNONCE.name,
    val summary: String = "",
    val content: String = "",
    val coverImageKey: String = "img_hero_gaming",
    val externalUrl: String? = null,
    val authorName: String = "",
    val authorId: String = "",
    val viewsCount: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedCategory(): NewsCategory = NewsCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class TutorialItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = TutorialCategory.ANDROID_INSTALL.name,
    val description: String = "",
    val content: String = "",
    val coverImageKey: String = "img_game_retro",
    val youtubeUrl: String? = null,
    val authorId: String = "",
    val viewsCount: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedCategory(): TutorialCategory = TutorialCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = NotificationType.ANNOUNCEMENT.name,
    val targetUserId: String = "ALL",
    val targetRoute: String = "",
    val targetId: String = "",
    val targetUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun resolvedType(): NotificationType = NotificationType.fromRaw(type)
}

@Keep
@IgnoreExtraProperties
data class SubscriptionPayment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val userName: String = "",
    val planTier: String = VipTier.STANDARD.name,
    val amountFcfa: Long = 500L,
    val durationDays: Long = 7L,
    val provider: String = PaymentProvider.ORANGE_MONEY.name,
    val accountReference: String = "",
    val proofNote: String = "",
    val status: String = PaymentStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedTier(): VipTier = VipTier.fromRaw(planTier)
    fun resolvedProvider(): PaymentProvider = PaymentProvider.fromRaw(provider)
    fun resolvedStatus(): PaymentStatus = PaymentStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class AppReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val reportType: String = ReportType.TECHNICAL_ISSUE.name,
    val targetId: String = "",
    val targetTitle: String = "",
    val reason: String = "",
    val status: String = ReportStatus.OPEN.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedType(): ReportType = ReportType.fromRaw(reportType)
    fun resolvedStatus(): ReportStatus = ReportStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class UserFavorite(
    @DocumentId val id: String = "",
    val gameId: String = "",
    val title: String = "",
    val category: String = "Android",
    val coverImageKey: String = "img_game_action",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserDownloadRecord(
    @DocumentId val id: String = "",
    val gameId: String = "",
    val title: String = "",
    val category: String = "Android",
    val version: String = "",
    val downloadUrl: String = "",
    @ServerTimestamp val downloadedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomSocialLink(
    val id: String = "",
    val name: String = "",
    val url: String = ""
)

@Keep
@IgnoreExtraProperties
data class AccountAppeal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val identityHash: String = "",
    val identityDisplay: String = "",
    val reason: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppPublicConfig(
    @DocumentId val id: String = "public",
    val playStoreUrl: String = "",
    val appStoreUrl: String = "",
    val whatsappUrl: String = "https://wa.me/2250000000000",
    val facebookUrl: String = "https://www.facebook.com/",
    val telegramUrl: String = "https://t.me/",
    val whatsappChannelUrl: String = "https://whatsapp.com/channel/",
    val youtubeUrl: String = "https://www.youtube.com/",
    val tiktokUrl: String = "https://www.tiktok.com/",
    val discordUrl: String = "https://discord.com/",
    val instagramUrl: String = "https://www.instagram.com/",
    val customSocialLinks: List<CustomSocialLink> = emptyList(),
    val hiddenSocialPlatforms: List<String> = emptyList(),
    val supportEmail: String = "hagamingpro10@gmail.com",
    val bankName: String = "UBA / Banque Atlantique",
    val bankAccountHolder: String = "HA GAMING PRO",
    val bankIban: String = "CI93 CI03 4010 0100 0000 0000 0000",
    val orangeMoneyNumber: String = "",
    val orangeMoneyUssd: String = "#144#",
    val mtnMomoNumber: String = "",
    val mtnMomoUssd: String = "*133#",
    val moovMoneyNumber: String = "",
    val moovMoneyUssd: String = "*155#",
    val waveNumber: String = "",
    val wavePaymentUrl: String = "",
    val paypalPaymentUrl: String = "",
    val cardCheckoutUrl: String = "",
    val googlePayUrl: String = "",
    val guestModeEnabled: Boolean = true,
    val wheelEnabled: Boolean = true,
    val wheelSpinsPer24h: Long = 2L,
    val slackChannelLabel: String = "#ha-gaming-alerts",
    val slackPaymentsEnabled: Boolean = false,
    val slackNewUsersEnabled: Boolean = false,
    val slackReportsEnabled: Boolean = true,
    val slackNewGamesEnabled: Boolean = true,
    val adsEnabled: Boolean = false,
    val adNetworkProvider: String = "ADMOB",
    val admobBannerUnitId: String = "ca-app-pub-3940256099942544/9214589741",
    val adsterraEnabled: Boolean = false,
    val adsterraBannerCode: String = "",
    val adsterraNativeBannerCode: String = "",
    val adsterraSocialBarCode: String = "",
    val adsterraPopunderCode: String = "",
    val adsterraDirectLinkUrl: String = "",
    val adsterraRedirectOnClick: Boolean = true,
    val monetagEnabled: Boolean = false,
    val monetagBannerCode: String = "",
    val monetagNativeBannerCode: String = "",
    val monetagSocialBarCode: String = "",
    val monetagPopunderCode: String = "",
    val monetagDirectLinkUrl: String = "",
    val monetagRedirectOnClick: Boolean = true,
    val updateEnabled: Boolean = false,
    val recommendedVersion: String = "2.9.16",
    val updateUrl: String = "",
    val updateMessageMode: String = "AUTO",
    val updateCustomMessage: String = "",
    val pointsDailyOpen: Long = 5L,
    val pointsLikeGame: Long = 3L,
    val pointsShareGame: Long = 10L,
    val pointsFavoriteGame: Long = 5L,
    val pointsDownloadGame: Long = 10L,
    val pointsReviewGame: Long = 15L,
    val pointsForumPost: Long = 20L,
    val dailyLimitLikes: Long = 0L,
    val dailyLimitShares: Long = 0L,
    val dailyLimitAiQuestions: Long = 0L,
    val dailyLimitFavorites: Long = 0L,
    val dailyLimitDownloads: Long = 0L,
    val dailyLimitVisits: Long = 0L,
    val dailyLimitAppMinutes: Long = 0L,
    val badgeTiers: List<BadgeTierConfig> = defaultBadgeTiers(),
    val subscriptionPlans: List<SubscriptionPlanConfig> = emptyList(),
    val customPlayModes: List<String> = listOf("Hors ligne", "En ligne", "Hors ligne & En ligne", "Coop / Multijoueur"),
    val customGenres: List<String> = listOf("Action", "Aventure", "RPG", "Sport / Foot", "Course", "Combat", "Stratégie", "Horreur / Survie"),
    val customPlatforms: List<String> = listOf("Android", "iOS", "PSP", "PS Vita", "PS2", "PS3", "PC", "Nintendo", "Dolphin", "Winlator"),
    val draftGameIds: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedSubscriptionPlans(): List<SubscriptionPlanConfig> =
        if (subscriptionPlans.isNotEmpty()) subscriptionPlans else defaultSubscriptionPlans()
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val vipTier: String = VipTier.FREE.name,
    val points: Long = 0L,
    val bonusPoints: Long = 0L,
    val downloadsCount: Long = 0L,
    val reviewsCount: Long = 0L,
    val forumPostsCount: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedTier(): VipTier = VipTier.fromRaw(vipTier)
}

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val matchedGameIds: List<String> = emptyList()
)

data class AiConversationSummary(
    val id: String,
    val title: String,
    val updatedAtMillis: Long,
    val messages: List<ChatMessage>
)
