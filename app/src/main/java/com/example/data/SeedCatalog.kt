package com.example.data

import com.example.model.GameCategory
import com.example.model.GameCategoryItem
import com.example.model.GameDownloadLink
import com.example.model.GameItem
import com.example.model.NewsArticle
import com.example.model.PromoRewardType
import com.example.model.StoreItem
import com.example.model.StoreItemType
import com.example.model.TutorialItem
import com.google.firebase.firestore.FieldValue

object SeedCatalog {
    fun defaultIconKeyForCategory(name: String): String {
        val clean = name.trim().lowercase()
        return when {
            clean.contains("gamehub") -> "img_cat_gamehub"
            clean.contains("winlator") -> "img_cat_winlator"
            clean.contains("dolphin") || clean.contains("wii") || clean.contains("gamecube") -> "img_cat_dolphin"
            clean == "pc" || clean == "jeux de pc" || clean.contains("windows") -> "img_cat_pc"
            else -> ""
        }
    }

    fun defaultBannerKeyForCategory(name: String): String {
        val clean = name.trim().lowercase()
        return when {
            clean.contains("gamehub") -> "img_cat_gamehub_banner"
            clean.contains("winlator") -> "img_cat_winlator"
            clean.contains("dolphin") || clean.contains("wii") || clean.contains("gamecube") -> "img_cat_dolphin_banner"
            clean == "pc" || clean == "jeux de pc" || clean.contains("windows") -> "img_cat_pc_banner"
            clean.contains("psp") -> "img_cat_psp_banner"
            clean.contains("vita") || clean.contains("ps3") -> "img_cat_ps_banner"
            clean.contains("ps2") -> "img_cat_ps2_banner"
            clean.contains("nintendo") || clean.contains("switch") -> "img_cat_nintendo_banner"
            clean.contains("android") || clean.contains("ios") || clean.contains("mobile") -> "img_cat_mobile_banner"
            else -> "img_hero_gaming"
        }
    }

    fun buildInitialGameCategories(): List<Pair<String, Map<String, Any>>> =
        GameCategory.entries.mapIndexed { index, cat ->
            val docId = "cat_${cat.name.lowercase()}"
            docId to mapOf(
                "name" to cat.label,
                "iconImageKey" to defaultIconKeyForCategory(cat.label),
                "bannerImageKey" to defaultBannerKeyForCategory(cat.label),
                "orderIndex" to index.toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        }

    fun previewCategoriesForGuest(): List<GameCategoryItem> =
        GameCategory.entries.mapIndexed { index, cat ->
            GameCategoryItem(
                id = "cat_${cat.name.lowercase()}",
                name = cat.label,
                iconImageKey = defaultIconKeyForCategory(cat.label),
                bannerImageKey = defaultBannerKeyForCategory(cat.label),
                orderIndex = index.toLong()
            )
        }

    fun buildInitialGames(adminUid: String): List<Pair<String, Map<String, Any>>> = listOf(
        "seed_android_genshin" to mapOf(
            "title" to "Genshin Impact — Édition Mobile",
            "category" to "Android",
            "coverImageKey" to "img_game_action",
            "screenshotKeys" to listOf("img_game_action", "img_hero_gaming"),
            "shortDescription" to "Action-RPG en monde ouvert optimisé pour Snapdragon & Dimensity.",
            "fullDescription" to "Explorez Teyvat avec des graphismes console sur Android, support complet manette Bluetooth et profils thermiques H.A Gaming Pro.",
            "features" to listOf("Monde ouvert 60 FPS", "Support manette Xbox/PS", "Cross-save cloud", "Pack textures optimisées"),
            "fileSize" to "28.4 Go",
            "version" to "v5.3.0",
            "minSpecs" to "Android 9+, 6 Go RAM, Snapdragon 720G / Helio G99",
            "recommendedSpecs" to "Android 13+, 12 Go RAM, Snapdragon 8 Gen 2+",
            "compatibility" to "Android ARM64 (95% appareils récents)",
            "minRamGb" to 6L,
            "recRamGb" to 12L,
            "minAndroidSdk" to 28L,
            "requiredStorageGb" to 29L,
            "playMode" to "ONLINE",
            "downloadUrl" to "https://play.google.com/store/apps/details?id=com.miHoYo.GenshinImpact",
            "installTutorial" to "1. Téléchargez le package officiel.\n2. Libérez 32 Go de stockage interne.\n3. Activez le mode Performance dans Game Turbo.\n4. Lancez et téléchargez les ressources vocales.",
            "requiredTier" to "FREE",
            "ratingAvg" to 4.8,
            "ratingCount" to 24L,
            "downloadCount" to 1420L,
            "featured" to true,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "seed_ios_re4" to mapOf(
            "title" to "Resident Evil 4 Remake Mobile",
            "category" to "iOS",
            "coverImageKey" to "img_game_action",
            "screenshotKeys" to listOf("img_game_action", "img_hero_gaming"),
            "shortDescription" to "Survival-horror AAA natif iOS avec MetalFX Upscaling.",
            "fullDescription" to "Version optimisée pour iPhone 15 Pro / iPad M1+ avec prise en charge HDR, manettes Backbone et réglages 60 FPS stables.",
            "features" to listOf("MetalFX Upscaling", "Audio spatial 3D", "Support manette MFi", "Sauvegarde iCloud"),
            "fileSize" to "31.0 Go",
            "version" to "v1.4.2",
            "minSpecs" to "iOS 17+, puce A17 Pro ou M1, 8 Go RAM",
            "recommendedSpecs" to "iOS 18+, puce M2 / A18 Pro, refroidisseur actif",
            "compatibility" to "iPhone 15 Pro / 16 Pro & iPad série M",
            "minRamGb" to 8L,
            "recRamGb" to 8L,
            "minAndroidSdk" to 34L,
            "requiredStorageGb" to 32L,
            "playMode" to "OFFLINE",
            "downloadUrl" to "https://apps.apple.com/",
            "installTutorial" to "1. Vérifiez votre modèle iOS compatible Metal 3.\n2. Connectez votre manette Bluetooth.\n3. Réglez la résolution sur Performance dans les options.",
            "requiredTier" to "STANDARD",
            "ratingAvg" to 4.9,
            "ratingCount" to 18L,
            "downloadCount" to 890L,
            "featured" to false,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "seed_psp_gow" to mapOf(
            "title" to "God of War: Chains of Olympus HD",
            "category" to "PSP",
            "coverImageKey" to "img_game_retro",
            "screenshotKeys" to listOf("img_game_retro", "img_hero_gaming"),
            "shortDescription" to "Classique culte PSP avec pack textures HD 4x et patch 60 FPS.",
            "fullDescription" to "Incarnez Kratos dans une préquelle mythologique intense, pré-configurée pour tourner à 60 FPS constants sur PPSSPP sans saccades.",
            "features" to listOf("Patch 60 FPS inclus", "Pack textures HD", "Rendu Vulkan", "Sauvegardes rapides"),
            "fileSize" to "1.45 Go",
            "version" to "v2.1 HD",
            "minSpecs" to "Android 7+, 3 Go RAM, Snapdragon 665",
            "recommendedSpecs" to "Android 11+, 6 Go RAM, Vulkan activé",
            "compatibility" to "PPSSPP 1.17+ (Android, iOS, PC)",
            "minRamGb" to 3L,
            "recRamGb" to 6L,
            "minAndroidSdk" to 24L,
            "requiredStorageGb" to 2L,
            "playMode" to "OFFLINE",
            "downloadUrl" to "https://www.ppsspp.org/",
            "installTutorial" to "1. Installez PPSSPP depuis la section Outils.\n2. Placez l'ISO dans /PSP/GAME/.\n3. Activez Backend Vulkan + Résolution 3x PSP.\n4. Importez le fichier cheats.db pour le mode 60 FPS.",
            "requiredTier" to "FREE",
            "ratingAvg" to 4.9,
            "ratingCount" to 52L,
            "downloadCount" to 3120L,
            "featured" to true,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "seed_vita_persona4" to mapOf(
            "title" to "Persona 4 Golden — Profil Vita3K",
            "category" to "PS Vita",
            "coverImageKey" to "img_game_retro",
            "screenshotKeys" to listOf("img_game_retro"),
            "shortDescription" to "J-RPG légendaire PS Vita calibré pour Vita3K Android.",
            "fullDescription" to "Guide complet et profil de compatibilité Vita3K avec drivers Turnip pour profiter de Persona 4 Golden sans artefact graphique.",
            "features" to listOf("Profil Vita3K v12", "Support Turnip Adreno", "1080p Docked", "Sous-titres FR/EN"),
            "fileSize" to "3.2 Go",
            "version" to "v1.04",
            "minSpecs" to "Android 10+, 6 Go RAM, Snapdragon 778G",
            "recommendedSpecs" to "Android 13+, 8 Go RAM, Snapdragon 870+ & Turnip",
            "compatibility" to "Vita3K Android Build 12+",
            "minRamGb" to 6L,
            "recRamGb" to 8L,
            "minAndroidSdk" to 29L,
            "requiredStorageGb" to 4L,
            "playMode" to "OFFLINE",
            "downloadUrl" to "https://vita3k.org/",
            "installTutorial" to "1. Installez le firmware PS Vita officiel dans Vita3K.\n2. Ajoutez le driver GPU Mesa Turnip si vous avez un Adreno.\n3. Installez le package et réglez l'échelle à 1.5x.",
            "requiredTier" to "PREMIUM",
            "ratingAvg" to 4.7,
            "ratingCount" to 19L,
            "downloadCount" to 640L,
            "featured" to false,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "seed_ps2_colossus" to mapOf(
            "title" to "Shadow of the Colossus — Config AetherSX2",
            "category" to "PS2",
            "coverImageKey" to "img_game_retro",
            "screenshotKeys" to listOf("img_game_retro", "img_game_action"),
            "shortDescription" to "Chef-d'oeuvre PS2 avec réglages NetherSX2 anti-lag.",
            "fullDescription" to "Affrontez les 16 colosses sur smartphone avec les meilleurs réglages EE Cycle Rate et Vulkan pour maintenir 100% de vitesse.",
            "features" to listOf("Widescreen 16:9 Patch", "No-Interlacing Patch", "Profil NetherSX2", "Manette tactile/Bluetooth"),
            "fileSize" to "2.6 Go",
            "version" to "v1.5 Patch FR",
            "minSpecs" to "Android 9+, 6 Go RAM, Snapdragon 855",
            "recommendedSpecs" to "Android 12+, 8 Go RAM, Snapdragon 8 Gen 1+",
            "compatibility" to "AetherSX2 / NetherSX2 1.8+",
            "minRamGb" to 6L,
            "recRamGb" to 8L,
            "minAndroidSdk" to 28L,
            "requiredStorageGb" to 3L,
            "playMode" to "OFFLINE",
            "downloadUrl" to "https://github.com/Trixarian/NetherSX2-patch",
            "installTutorial" to "1. Importez votre BIOS PS2 légal dans NetherSX2.\n2. Sélectionnez GPU Vulkan.\n3. Activez EE Cycle Rate à 75% si nécessaire pour garder 60 Hz.",
            "requiredTier" to "STANDARD",
            "ratingAvg" to 4.8,
            "ratingCount" to 31L,
            "downloadCount" to 1580L,
            "featured" to false,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "seed_ps3_demons" to mapOf(
            "title" to "Demon's Souls — Profil RPCS3",
            "category" to "PS3",
            "coverImageKey" to "img_game_retro",
            "screenshotKeys" to listOf("img_game_retro", "img_game_action"),
            "shortDescription" to "Action-RPG PS3 avec patch 60 FPS et SPU LLVM optimisé.",
            "fullDescription" to "Profil complet RPCS3 pour PC et appareils compatibles avec correctifs d'éclairage et multiplicateur de framerate.",
            "features" to listOf("Patch 60 FPS RPCS3", "Résolution 1440p", "Shaders pré-compilés", "Multijoueur privé Archstones"),
            "fileSize" to "7.8 Go",
            "version" to "v1.04 RPCS3",
            "minSpecs" to "CPU 6 cœurs AVX2, 16 Go RAM, GPU Vulkan 1.2",
            "recommendedSpecs" to "CPU 8 cœurs Zen 4 / i7, 32 Go RAM, RTX 3060+",
            "compatibility" to "RPCS3 v0.0.34+ (Windows / Linux)",
            "minRamGb" to 16L,
            "recRamGb" to 32L,
            "minAndroidSdk" to 33L,
            "requiredStorageGb" to 10L,
            "playMode" to "HYBRID",
            "downloadUrl" to "https://rpcs3.net/",
            "installTutorial" to "1. Installez le firmware PS3 officiel 4.91 dans RPCS3.\n2. Activez SPU Block Size = Safe et Write Color Buffers.\n3. Cochez le patch 60 FPS dans Manage > Game Patches.",
            "requiredTier" to "PREMIUM_PLUS",
            "ratingAvg" to 4.9,
            "ratingCount" to 14L,
            "downloadCount" to 430L,
            "featured" to false,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "seed_pc_cyber" to mapOf(
            "title" to "Cyberpunk 2077: Phantom Pack",
            "category" to "PC",
            "coverImageKey" to "img_game_action",
            "screenshotKeys" to listOf("img_game_action", "img_hero_gaming"),
            "shortDescription" to "Pack d'optimisation DLSS/FSR3 et guide mods Night City.",
            "fullDescription" to "Configuration complète PC gaming pour gagner jusqu'à +35% de FPS tout en conservant le Ray Reconstruction et la netteté des textures.",
            "features" to listOf("Profil FSR 3 Frame Gen", "Preset graphique optimisé", "Support DualSense", "Guide mods essentiels"),
            "fileSize" to "68.5 Go",
            "version" to "v2.20",
            "minSpecs" to "Core i7-6700 / Ryzen 5 1600, 12 Go RAM, GTX 1060 6Go",
            "recommendedSpecs" to "Ryzen 7 7800X3D, 16 Go RAM, RTX 3070 / RX 6800 XT",
            "compatibility" to "Windows 10/11 64-bit & SteamOS",
            "minRamGb" to 12L,
            "recRamGb" to 16L,
            "minAndroidSdk" to 31L,
            "requiredStorageGb" to 70L,
            "playMode" to "OFFLINE",
            "downloadUrl" to "https://store.steampowered.com/app/1091500/Cyberpunk_2077/",
            "installTutorial" to "1. Mettez à jour vos pilotes GPU.\n2. Appliquez le preset Qualité Volumétrique Moyenne.\n3. Activez DLSS/FSR Qualité et limitez le TDP si sur portable.",
            "requiredTier" to "PREMIUM",
            "ratingAvg" to 4.7,
            "ratingCount" to 28L,
            "downloadCount" to 960L,
            "featured" to true,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "seed_nintendo_mk8" to mapOf(
            "title" to "Mario Kart 8 Deluxe — Guide Performance",
            "category" to "Nintendo",
            "coverImageKey" to "img_hero_gaming",
            "screenshotKeys" to listOf("img_hero_gaming", "img_game_retro"),
            "shortDescription" to "Course arcade 60 FPS avec shaders optimisés mobile & console.",
            "fullDescription" to "Tous les circuits Booster Course Pass avec réglages GPU NCE pour jouer fluidement à 60 images par seconde avec manette.",
            "features" to listOf("60 FPS constants", "96 circuits inclus", "Mode multijoueur local", "Drivers Turnip R18"),
            "fileSize" to "11.2 Go",
            "version" to "v3.0.3",
            "minSpecs" to "Android 11+, 8 Go RAM, Snapdragon 870",
            "recommendedSpecs" to "Android 13+, 12 Go RAM, Snapdragon 8 Gen 2/3",
            "compatibility" to "Appareils ARM64 avec NCE & drivers Turnip",
            "minRamGb" to 8L,
            "recRamGb" to 12L,
            "minAndroidSdk" to 30L,
            "requiredStorageGb" to 12L,
            "playMode" to "HYBRID",
            "downloadUrl" to "https://www.nintendo.com/",
            "installTutorial" to "1. Activez le backend NCE dans les paramètres CPU.\n2. Chargez le driver Mesa Turnip le plus récent.\n3. Réglez la résolution à 0.75x sur 8 Go RAM ou 1x sur 12 Go RAM.",
            "requiredTier" to "PREMIUM",
            "ratingAvg" to 4.8,
            "ratingCount" to 22L,
            "downloadCount" to 1150L,
            "featured" to false,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "seed_dolphin_zelda" to mapOf(
            "title" to "Zelda: Twilight Princess HD — Dolphin",
            "category" to "Dolphin",
            "coverImageKey" to "img_game_retro",
            "screenshotKeys" to listOf("img_game_retro", "img_hero_gaming"),
            "shortDescription" to "Aventure GameCube/Wii avec pack textures 4K Dolphin.",
            "fullDescription" to "Configuration Dolphin Emulator anti-stutter (Hyrule Field Speed Hack activé) et mapping manette complet pour Android.",
            "features" to listOf("Hyrule Field Speed Hack", "Textures HD 1080p", "Rendu Vulkan", "Profil manette Xbox/PS"),
            "fileSize" to "1.9 Go",
            "version" to "v2409-HD",
            "minSpecs" to "Android 9+, 4 Go RAM, Snapdragon 720G",
            "recommendedSpecs" to "Android 12+, 8 Go RAM, Snapdragon 865+",
            "compatibility" to "Dolphin Emulator Official 2409+",
            "minRamGb" to 4L,
            "recRamGb" to 8L,
            "minAndroidSdk" to 28L,
            "requiredStorageGb" to 3L,
            "playMode" to "OFFLINE",
            "downloadUrl" to "https://dolphin-emu.org/",
            "installTutorial" to "1. Téléchargez Dolphin Emulator officiel.\n2. Activez Ubershaders Hybrides pour éliminer les micro-freezes.\n3. Copiez le pack de textures dans /dolphin-emu/Load/Textures/GZ2E01/.",
            "requiredTier" to "FREE",
            "ratingAvg" to 4.9,
            "ratingCount" to 37L,
            "downloadCount" to 2040L,
            "featured" to true,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "seed_winlator_gtav" to mapOf(
            "title" to "GTA V — Conteneur Winlator Pro",
            "category" to "Winlator",
            "coverImageKey" to "img_game_action",
            "screenshotKeys" to listOf("img_game_action", "img_hero_gaming"),
            "shortDescription" to "Profil Box64 + Turnip + DXVK pour jeux PC sur Android.",
            "fullDescription" to "Tutoriel d'optimisation Winlator 8.0 : variables d'environnement DXVK, profil Box64 Performance et preset VRAM 4096 Mo sur Snapdragon.",
            "features" to listOf("Box64 0.3.2 Performance", "DXVK 2.4 Async", "Turnip 24.3 Adreno", "Commandes tactiles personnalisées"),
            "fileSize" to "112 Go (jeu PC)",
            "version" to "Winlator 8.0",
            "minSpecs" to "Android 12+, 8 Go RAM, Snapdragon 870",
            "recommendedSpecs" to "Android 14+, 12/16 Go RAM, Snapdragon 8 Gen 2 / Gen 3",
            "compatibility" to "Winlator 8.0 / Winlator Frost (GPU Adreno)",
            "minRamGb" to 8L,
            "recRamGb" to 12L,
            "minAndroidSdk" to 31L,
            "requiredStorageGb" to 115L,
            "playMode" to "OFFLINE",
            "downloadUrl" to "https://github.com/brunodev85/winlator/releases",
            "installTutorial" to "1. Créez un conteneur 1280x720 dans Winlator 8.0.\n2. Sélectionnez Turnip (Adreno) + DXVK 2.4.1.\n3. Dans Box64 Preset choisissez Performance.\n4. Activez les cœurs CPU 4 à 7 et lancez le jeu en mode fenêtré sans bordure.",
            "requiredTier" to "PREMIUM_PLUS",
            "ratingAvg" to 4.9,
            "ratingCount" to 45L,
            "downloadCount" to 2890L,
            "featured" to true,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    )

    fun buildInitialNews(adminUid: String): List<Pair<String, Map<String, Any>>> = listOf(
        "news_winlator_8" to mapOf(
            "title" to "Winlator 8.0 : +40% de FPS sur Snapdragon 8 Gen 2 et Gen 3",
            "category" to "MISE_A_JOUR",
            "summary" to "La nouvelle version améliore le compilateur Box64 et réduit la chauffe GPU sur Android.",
            "content" to "Winlator 8.0 apporte un support avancé de Mesa Turnip et une gestion mémoire optimisée pour les titres DirectX 11.\n\nDans nos tests sur H.A Gaming Pro, les gains atteignent 35 à 45% sur les smartphones équipés de 12 Go de RAM. Pensez à demander à l'Assistant IA les variables d'environnement recommandées pour votre modèle précis !",
            "coverImageKey" to "img_hero_gaming",
            "authorName" to "Équipe H.A Gaming Pro",
            "authorId" to adminUid,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "news_vip_launch" to mapOf(
            "title" to "Lancement des pass VIP : Mobile Money, Wave & Cartes",
            "category" to "ANNONCE",
            "summary" to "Profitez des formules Standard (500 FCFA), Premium (2 000 FCFA) et Premium Plus Max.",
            "content" to "Les abonnements VIP H.A Gaming Pro sont désormais disponibles directement depuis votre espace Profil.\n\nChoisissez Orange Money, MTN Mobile Money, Moov Money, Wave, Visa/Mastercard, PayPal, Google Pay ou Virement bancaire pour débloquer les formules sans pub, les 6 thèmes VIP et l'accès complet au catalogue.",
            "coverImageKey" to "img_vip_banner",
            "authorName" to "Administration H.A",
            "authorId" to adminUid,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "news_dolphin_guide" to mapOf(
            "title" to "Tutoriel : Zéro saccade sur Dolphin & PPSSPP avec Vulkan",
            "category" to "TUTORIEL",
            "summary" to "Configurez les Ubershaders hybrides et le cache de shaders en 3 minutes.",
            "content" to "Beaucoup de joueurs subissent des micro-freezes lors du premier lancement d'un jeu GameCube, Wii ou PSP. La solution est simple : activez le backend Vulkan et cochez 'Compile Shaders Before Starting' ou 'Hybrid Ubershaders'.\n\nConsultez la fiche de chaque jeu ou la section Tutoriels pour un guide complet pas-à-pas.",
            "coverImageKey" to "img_game_retro",
            "authorName" to "Équipe Technique H.A",
            "authorId" to adminUid,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    )

    fun buildInitialTutorials(adminUid: String): List<Pair<String, Map<String, Any>>> = listOf(
        "tut_android_apk" to mapOf(
            "title" to "Installer un jeu Android (APK + OBB / Split APKS)",
            "category" to "ANDROID_INSTALL",
            "description" to "Méthode sûre et complète pour installer des jeux Android volumineux avec fichiers OBB sans erreur.",
            "content" to "1. Vérifiez l'espace libre : prévoyez au moins 2x la taille de l'archive pour le téléchargement et la décompression.\n2. Téléchargez uniquement depuis une source officielle ou vérifiée.\n3. Si le jeu inclut un dossier OBB (ex: com.studio.jeu), copiez-le dans Android/obb/ via ZArchiver (Android 11+ demande l'autorisation de dossier).\n4. Pour les paquets .APKS ou .XAPK, utilisez SAI (Split APKs Installer) ou ZArchiver.\n5. Lancez le jeu une première fois en mode Avion si nécessaire, puis vérifiez les autorisations.\n\nAstuce : gardez toujours 15% d'espace interne libre pour préserver la vitesse de lecture flash UFS.",
            "coverImageKey" to "img_game_action",
            "youtubeUrl" to "https://www.youtube.com/results?search_query=installer+apk+obb+android",
            "authorId" to adminUid,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "tut_ppsspp_60fps" to mapOf(
            "title" to "Configurer PPSSPP pour jouer à 60 FPS en HD",
            "category" to "PPSSPP_CONFIG",
            "description" to "Réglages Vulkan, mise à l'échelle 3x PSP et élimination des ralentissements sur God of War.",
            "content" to "1. Paramètres > Graphismes > Backend : choisissez Vulkan (basculez sur OpenGL ES uniquement en cas de clignotement).\n2. Résolution de rendu : 2x PSP sur 4 Go RAM, 3x PSP sur 6–8 Go RAM, 4x PSP sur Snapdragon 8xx / Dimensity 9000+.\n3. Saut d'image : Désactivé pour une fluidité maximale (ou Auto 1 image max sur entrée de gamme).\n4. Filtrage anisotrope : 4x à 8x pour des textures nettes sans forte charge GPU.\n5. Système > Mémoire rapide (unstable désactivé si crash) + I/O sur thread séparé activés.\n6. Formats conseillés : utilisez .CSO ou .CHD pour gagner jusqu'à 40% d'espace stockage.",
            "coverImageKey" to "img_game_retro",
            "youtubeUrl" to "https://www.youtube.com/results?search_query=ppsspp+best+settings+vulkan+60fps",
            "authorId" to adminUid,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "tut_winlator_setup" to mapOf(
            "title" to "Démarrer avec Winlator 8.0 sur Snapdragon",
            "category" to "WINLATOR",
            "description" to "Créer un conteneur performant avec drivers Mesa Turnip, DXVK et Box64 Performance.",
            "content" to "1. Vérifiez votre GPU dans le Labo Compatibilité H.A Gaming Pro : Turnip fonctionne de façon optimale sur Snapdragon Adreno.\n2. Créez un conteneur en 1280x720 (ou 960x544 sur 6–8 Go RAM).\n3. Pilote graphique : Turnip (Adreno) ou VirGL/Vortek (Mali / Xclipse / PowerVR).\n4. Wrapper DX : DXVK 2.4.1 pour DirectX 9/10/11 (WineD3D en secours sur anciens jeux).\n5. Box64 Preset : Performance sur 12 Go RAM, Intermediate/Stability sur 8 Go.\n6. Allouez 2048 à 4096 Mo de VRAM et désactivez l'optimisation batterie Android.",
            "coverImageKey" to "img_hero_gaming",
            "youtubeUrl" to "https://www.youtube.com/results?search_query=winlator+8+turnip+dxvk+setup",
            "authorId" to adminUid,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "tut_ps2_nethersx2" to mapOf(
            "title" to "Optimiser AetherSX2 / NetherSX2 sur mobile",
            "category" to "PS2_EMULATOR",
            "description" to "Résoudre les chutes de FPS PS2 grâce au Cycle Rate, Vulkan et patch Widescreen.",
            "content" to "1. Importez votre BIOS PS2 légal extrait de votre console.\n2. Paramètres graphiques : GPU Renderer = Vulkan, Upscale = 1.5x à 2x Native selon votre score dans le Labo.\n3. Activez Threaded Presentation et réglez Blending Accuracy sur Minimum (ou Medium sur Snapdragon 8 Gen 1+).\n4. En cas de ralentissement : EE Cycle Rate à 75% et EE Cycle Skip sur Mild Underclock.\n5. Activez les patchs Widescreen 16:9 et No-Interlacing dans les propriétés de chaque jeu.\n6. Convertissez vos ISOs en format CHD pour réduire leur poids sans perte.",
            "coverImageKey" to "img_game_retro",
            "youtubeUrl" to "https://www.youtube.com/results?search_query=nethersx2+best+settings+android",
            "authorId" to adminUid,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "tut_iso_extract" to mapOf(
            "title" to "Extraire et préparer un fichier ISO / CHD / RVZ",
            "category" to "ISO_FILES",
            "description" to "Différences entre ISO, CSO, CHD et RVZ pour économiser de l'espace stockage sans perte.",
            "content" to "1. Utilisez ZArchiver ou WinRAR pour décompresser les archives .zip / .7z / .rar.\n2. Ne renommez jamais manuellement un .zip en .iso — la console ou l'émulateur ne pourra pas le lire.\n3. Format ISO : fichier brut non compressé, compatible partout mais volumineux.\n4. Format CHD : idéal pour PS2 et PSP (compression sans perte jusqu'à 40%).\n5. Format RVZ : format officiel recommandé pour Dolphin (GameCube & Wii), rapide et compact.",
            "coverImageKey" to "img_game_retro",
            "authorId" to adminUid,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "tut_error_fixes" to mapOf(
            "title" to "Corriger les écrans noirs, crashs et erreurs Vulkan",
            "category" to "ERROR_FIXES",
            "description" to "Diagnostic rapide si un jeu quitte au lancement ou affiche un écran noir.",
            "content" to "1. Lancez le Labo Compatibilité depuis l'Accueil pour vérifier votre RAM, stockage libre, architecture 64-bit et niveau Vulkan.\n2. Gardez toujours au moins 3 Go libres en plus de la taille du jeu.\n3. Basculez entre Vulkan et OpenGL si les textures clignotent ou si l'écran reste noir.\n4. Sur Adreno, essayez une version différente du driver Mesa Turnip.\n5. Désactivez l'optimisation batterie Android pour votre émulateur et fermez les apps en arrière-plan.",
            "coverImageKey" to "img_game_action",
            "authorId" to adminUid,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "tut_thermal_battery" to mapOf(
            "title" to "Éviter la chauffe et les chutes de FPS (Thermal Throttling)",
            "category" to "ERROR_FIXES",
            "description" to "Garder des performances constantes sur les longues sessions PSP, PS2 et Android.",
            "content" to "1. Ne jouez pas pendant la charge rapide : la chaleur cumulée réduit fortement la fréquence CPU/GPU.\n2. Réduisez la luminosité écran vers 60–70% et activez le mode Ne pas déranger.\n3. Limitez la résolution interne à 2x au lieu de 3x–4x si le dos du téléphone dépasse 42 °C.\n4. Retirez la coque épaisse pendant les sessions exigeantes (PS2, Dolphin, Winlator) ou utilisez un refroidisseur clip-on.\n5. Privilégiez le 45 ou 60 FPS constant plutôt qu'un mode 120 Hz instable.",
            "coverImageKey" to "img_hero_gaming",
            "authorId" to adminUid,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "tut_controllers_bt" to mapOf(
            "title" to "Connecter et calibrer une manette Bluetooth (Xbox / PS4 / PS5)",
            "category" to "ANDROID_INSTALL",
            "description" to "Réduire la latence et configurer les touches analogiques dans vos émulateurs.",
            "content" to "1. Passez la manette en mode appairage (PS4/PS5 : Share + PS ; Xbox : bouton Pair au-dessus).\n2. Connectez-la dans Paramètres Bluetooth Android.\n3. Dans PPSSPP, NetherSX2 ou Dolphin, ouvrez Contrôles > Mapping et utilisez la détection automatique.\n4. Ajustez la zone morte (Deadzone) des joysticks entre 8% et 12% si le personnage bouge tout seul.\n5. Si vous ressentez de la latence audio Bluetooth, privilégiez un casque filaire USB-C/Jack pendant le jeu.",
            "coverImageKey" to "img_game_action",
            "authorId" to adminUid,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    )

    fun buildWelcomeNotification(): Pair<String, Map<String, Any>> =
        "notif_welcome_ha" to mapOf(
            "title" to "Bienvenue sur HA Gaming Pro",
            "body" to "Explorez les 10 plateformes, testez la compatibilité avec votre téléphone, parcourez les tutoriels et rejoignez le Forum !",
            "type" to "ANNOUNCEMENT",
            "targetUserId" to "ALL",
            "createdAt" to FieldValue.serverTimestamp()
        )

    fun previewGamesForGuest(): List<GameItem> =
        buildInitialGames("seed_admin").map { (docId, map) ->
            GameItem(
                id = docId,
                title = map["title"] as? String ?: "",
                category = map["category"] as? String ?: "Android",
                coverImageKey = map["coverImageKey"] as? String ?: "img_game_action",
                screenshotKeys = (map["screenshotKeys"] as? List<*>)?.filterIsInstance<String>().orEmpty(),
                shortDescription = map["shortDescription"] as? String ?: "",
                fullDescription = map["fullDescription"] as? String ?: "",
                features = (map["features"] as? List<*>)?.filterIsInstance<String>().orEmpty(),
                fileSize = map["fileSize"] as? String ?: "",
                version = map["version"] as? String ?: "",
                minSpecs = map["minSpecs"] as? String ?: "",
                recommendedSpecs = map["recommendedSpecs"] as? String ?: "",
                compatibility = map["compatibility"] as? String ?: "",
                minRamGb = (map["minRamGb"] as? Number)?.toLong(),
                recRamGb = (map["recRamGb"] as? Number)?.toLong(),
                minAndroidSdk = (map["minAndroidSdk"] as? Number)?.toLong(),
                requiredStorageGb = (map["requiredStorageGb"] as? Number)?.toLong(),
                playMode = map["playMode"] as? String ?: "OFFLINE",
                downloadUrl = map["downloadUrl"] as? String ?: "",
                installTutorial = map["installTutorial"] as? String ?: "",
                requiredTier = map["requiredTier"] as? String ?: "FREE",
                ratingAvg = (map["ratingAvg"] as? Number)?.toDouble() ?: 4.8,
                ratingCount = (map["ratingCount"] as? Number)?.toLong() ?: 10L,
                downloadCount = (map["downloadCount"] as? Number)?.toLong() ?: 500L,
                featured = map["featured"] as? Boolean ?: false,
                createdBy = "seed_admin"
            )
        }

    fun previewNewsForGuest(): List<NewsArticle> =
        buildInitialNews("seed_admin").map { (docId, map) ->
            NewsArticle(
                id = docId,
                title = map["title"] as? String ?: "",
                category = map["category"] as? String ?: "ANNONCE",
                summary = map["summary"] as? String ?: "",
                content = map["content"] as? String ?: "",
                coverImageKey = map["coverImageKey"] as? String ?: "img_hero_gaming",
                authorName = map["authorName"] as? String ?: "Équipe H.A Gaming Pro",
                authorId = "seed_admin",
                published = true
            )
        }

    fun previewTutorialsForGuest(): List<TutorialItem> =
        buildInitialTutorials("seed_admin").map { (docId, map) ->
            TutorialItem(
                id = docId,
                title = map["title"] as? String ?: "",
                category = map["category"] as? String ?: "ANDROID_INSTALL",
                description = map["description"] as? String ?: "",
                content = map["content"] as? String ?: "",
                coverImageKey = map["coverImageKey"] as? String ?: "img_game_retro",
                youtubeUrl = map["youtubeUrl"] as? String,
                authorId = "seed_admin",
                published = true
            )
        }

    fun buildInitialStoreItems(adminUid: String): List<Pair<String, Map<String, Any>>> = listOf(
        "store_ppsspp" to mapOf(
            "title" to "PPSSPP — Émulateur PSP HD",
            "itemType" to StoreItemType.EMULATOR.name,
            "developer" to "Henrik Rydgård",
            "description" to "Émulateur PSP ultra fluide avec rendu Vulkan, mise à l'échelle HD 4x et support complet manette.",
            "version" to "v1.17.1",
            "fileSize" to "28 Mo",
            "compatibility" to "Android 7+ (ARM64 / Vulkan)",
            "iconImageKey" to "img_game_retro",
            "downloadUrl" to "https://www.ppsspp.org/download/",
            "requiredTier" to "FREE",
            "featured" to true,
            "downloadCount" to 1840L,
            "published" to true,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "store_nethersx2" to mapOf(
            "title" to "NetherSX2 — Émulateur PS2",
            "itemType" to StoreItemType.EMULATOR.name,
            "developer" to "Trixarian / AetherSX2 Patch",
            "description" to "Émulateur PlayStation 2 sans publicité avec compatibilité optimisée et support des patchs 16:9.",
            "version" to "v1.9",
            "fileSize" to "22 Mo",
            "compatibility" to "Android 9+ • 6 Go RAM conseillés",
            "iconImageKey" to "img_game_retro",
            "downloadUrl" to "https://github.com/Trixarian/NetherSX2-patch/releases",
            "requiredTier" to "FREE",
            "featured" to true,
            "downloadCount" to 1420L,
            "published" to true,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "store_dolphin" to mapOf(
            "title" to "Dolphin Emulator — GameCube & Wii",
            "itemType" to StoreItemType.EMULATOR.name,
            "developer" to "Dolphin Team",
            "description" to "Émulateur officiel GameCube et Wii pour Android avec Ubershaders hybrides et packs textures HD.",
            "version" to "v2409",
            "fileSize" to "26 Mo",
            "compatibility" to "Android 9+ (OpenGL ES 3 / Vulkan)",
            "iconImageKey" to "img_hero_gaming",
            "downloadUrl" to "https://dolphin-emu.org/download/",
            "requiredTier" to "FREE",
            "featured" to false,
            "downloadCount" to 960L,
            "published" to true,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "store_winlator" to mapOf(
            "title" to "Winlator 8.0 — Conteneur PC Windows",
            "itemType" to StoreItemType.EMULATOR.name,
            "developer" to "brunodev85",
            "description" to "Exécutez des jeux PC Windows directement sur Android via Box64, Wine et drivers Mesa Turnip.",
            "version" to "v8.0",
            "fileSize" to "235 Mo",
            "compatibility" to "Android 11+ • Snapdragon Adreno conseillé",
            "iconImageKey" to "img_game_action",
            "downloadUrl" to "https://github.com/brunodev85/winlator/releases",
            "requiredTier" to "STANDARD",
            "featured" to true,
            "downloadCount" to 1290L,
            "published" to true,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "store_zarchiver" to mapOf(
            "title" to "ZArchiver — Extraction ISO / OBB / 7z",
            "itemType" to StoreItemType.APP.name,
            "developer" to "ZDevs",
            "description" to "Gestionnaire d'archives indispensable pour extraire les jeux .zip, .rar, .7z, .iso et copier les dossiers OBB.",
            "version" to "v1.0.10",
            "fileSize" to "6 Mo",
            "compatibility" to "Android 5+",
            "iconImageKey" to "img_game_action",
            "downloadUrl" to "https://play.google.com/store/apps/details?id=ru.zdevs.zarchiver",
            "requiredTier" to "FREE",
            "featured" to true,
            "downloadCount" to 2150L,
            "published" to true,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "store_turnip" to mapOf(
            "title" to "Mesa Turnip Drivers Pack (Adreno GPU)",
            "itemType" to StoreItemType.APP.name,
            "developer" to "K11MCH1",
            "description" to "Pilotes Vulkan Turnip à jour pour corriger les bugs graphiques dans Winlator, Vita3K et émulateurs.",
            "version" to "v24.3 R12",
            "fileSize" to "4 Mo",
            "compatibility" to "Snapdragon 6xx / 7xx / 8xx Adreno",
            "iconImageKey" to "img_hero_gaming",
            "downloadUrl" to "https://github.com/K11MCH1/AdrenoToolsDrivers/releases",
            "requiredTier" to "FREE",
            "featured" to false,
            "downloadCount" to 890L,
            "published" to true,
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    )

    fun previewStoreItemsForGuest(): List<StoreItem> =
        buildInitialStoreItems("seed_admin").map { (docId, map) ->
            StoreItem(
                id = docId,
                title = map["title"] as? String ?: "",
                itemType = map["itemType"] as? String ?: StoreItemType.APP.name,
                developer = map["developer"] as? String ?: "Équipe H.A Gaming Pro",
                description = map["description"] as? String ?: "",
                version = map["version"] as? String ?: "v1.0",
                fileSize = map["fileSize"] as? String ?: "20 Mo",
                compatibility = map["compatibility"] as? String ?: "Android 8+",
                iconImageKey = map["iconImageKey"] as? String ?: "img_game_retro",
                downloadUrl = map["downloadUrl"] as? String ?: "",
                requiredTier = map["requiredTier"] as? String ?: "FREE",
                featured = map["featured"] as? Boolean ?: false,
                downloadCount = (map["downloadCount"] as? Number)?.toLong() ?: 500L,
                published = true,
                createdBy = "seed_admin"
            )
        }

    fun buildInitialPromoCodes(adminUid: String): List<Pair<String, Map<String, Any>>> = listOf(
        "HAGAMING100" to mapOf(
            "code" to "HAGAMING100",
            "rewardType" to PromoRewardType.POINTS.name,
            "rewardValue" to 100L,
            "maxUses" to 500L,
            "usedCount" to 0L,
            "active" to true,
            "description" to "Bonus de bienvenue H.A Gaming Pro (+100 points)",
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "ROUEBONUS" to mapOf(
            "code" to "ROUEBONUS",
            "rewardType" to PromoRewardType.EXTRA_SPINS.name,
            "rewardValue" to 2L,
            "maxUses" to 300L,
            "usedCount" to 0L,
            "active" to true,
            "description" to "+2 tours supplémentaires sur la Roue des Récompenses",
            "createdBy" to adminUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    )
}
