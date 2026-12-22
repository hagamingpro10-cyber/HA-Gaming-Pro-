package com.example.core

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.view.Display
import android.hardware.display.DisplayManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

enum class DeviceGamingTier(val label: String, val badgeSummary: String) {
    ENTRY("Entrée de gamme", "Idéal pour PSP 2x & Android légers"),
    MID("Milieu de gamme", "Solide pour PSP 3x, PS2 & Dolphin"),
    PERFORMANCE("Performance", "Fluide sur PS2 HD, Dolphin & Vita3K"),
    FLAGSHIP("Flagship Gaming", "Prêt pour Winlator, Vita3K & 60 FPS HD")
}

data class ExtendedDeviceCapabilities(
    val snapshot: DeviceHardwareSnapshot,
    val cpuCores: Int,
    val is64BitArm: Boolean,
    val primaryAbi: String,
    val hasVulkanSupport: Boolean,
    val vulkanLevelLabel: String,
    val gpuFamily: String,
    val refreshRateHz: Int,
    val screenResolution: String,
    val readinessScore: Int,
    val tier: DeviceGamingTier,
    val hardwareSummaryNote: String,
    val presets: List<EmulatorOptimizationPreset>
)

data class EmulatorSettingRow(
    val label: String,
    val value: String
)

data class EmulatorOptimizationPreset(
    val id: String,
    val emulatorName: String,
    val platformLabel: String,
    val verdict: CompatibilityVerdict,
    val verdictLabel: String,
    val recommendedRenderer: String,
    val targetResolution: String,
    val expectedFpsNote: String,
    val settings: List<EmulatorSettingRow>,
    val tips: List<String>
) {
    fun toShareableText(deviceName: String): String {
        val sb = StringBuilder()
        sb.appendLine("H.A Gaming Pro — Réglages $emulatorName ($platformLabel)")
        sb.appendLine("Appareil : $deviceName")
        sb.appendLine("Verdict : $verdictLabel")
        sb.appendLine("Rendu : $recommendedRenderer | Résolution : $targetResolution")
        sb.appendLine("Performance estimée : $expectedFpsNote")
        sb.appendLine()
        sb.appendLine("Paramètres recommandés :")
        settings.forEach { sb.appendLine("• ${it.label} : ${it.value}") }
        if (tips.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("Conseils :")
            tips.forEach { sb.appendLine("— $it") }
        }
        return sb.toString().trim()
    }
}

object EmulatorOptimizationEngine {

    suspend fun analyzeDevice(context: Context): ExtendedDeviceCapabilities =
        withContext(Dispatchers.IO) {
            val snapshot = DeviceCompatibilityHelper.detectRealHardware(context)
            buildCapabilities(context.applicationContext, snapshot)
        }

    fun analyzeDeviceQuick(context: Context): DeviceHardwareSnapshot =
        DeviceCompatibilityHelper.detectRealHardware(context)

    private fun buildCapabilities(
        context: Context,
        snapshot: DeviceHardwareSnapshot
    ): ExtendedDeviceCapabilities {
        val cpuCores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val abis = Build.SUPPORTED_ABIS?.filter { it.isNotBlank() }.orEmpty()
        val primaryAbi = abis.firstOrNull() ?: "inconnu"
        val is64BitArm = abis.any { it.contains("arm64", ignoreCase = true) || it.contains("64") }

        val pm = context.packageManager
        val hasVulkanFeature = pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL)
        val vulkanVersion = runCatching {
            val fi = pm.systemAvailableFeatures
            fi.firstOrNull { it.name == PackageManager.FEATURE_VULKAN_HARDWARE_VERSION }?.version ?: 0
        }.getOrDefault(0)
        val vulkanLevelLabel = when {
            !hasVulkanFeature -> "Non détecté (OpenGL ES)"
            vulkanVersion >= 0x403000 -> "Vulkan 1.3"
            vulkanVersion >= 0x402000 -> "Vulkan 1.2"
            vulkanVersion >= 0x401000 -> "Vulkan 1.1"
            else -> "Vulkan supporté"
        }

        val gpuUpper = snapshot.gpuRenderer.uppercase(Locale.US)
        val gpuFamily = when {
            gpuUpper.contains("ADRENO") -> "Adreno"
            gpuUpper.contains("IMMORTALIS") -> "Immortalis"
            gpuUpper.contains("MALI") -> "Mali"
            gpuUpper.contains("XCLIPSE") -> "Xclipse"
            gpuUpper.contains("POWERVR") -> "PowerVR"
            snapshot.gpuRenderer.equals("Information indisponible", ignoreCase = true) -> "Inconnu"
            else -> "Autre"
        }

        val displayManager = context.getSystemService(DisplayManager::class.java)
        val defaultDisplay = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        val refreshRateHz = runCatching {
            defaultDisplay?.refreshRate?.toInt()?.coerceIn(30, 240) ?: 60
        }.getOrDefault(60)
        val metrics = context.resources.displayMetrics
        val screenResolution = "${minOf(metrics.widthPixels, metrics.heightPixels)} × ${maxOf(metrics.widthPixels, metrics.heightPixels)}"

        val ramGb = snapshot.ramGb ?: 4.0
        val freeStorageGb = snapshot.freeStorageGb ?: 4.0
        val cpuUpper = snapshot.processor.uppercase(Locale.US)

        // Compute honest weighted readiness score (0..100) from real detected metrics
        val ramPoints = when {
            ramGb >= 11.2 -> 32
            ramGb >= 7.2 -> 26
            ramGb >= 5.2 -> 19
            ramGb >= 3.5 -> 12
            else -> 6
        }
        val cpuPoints = when {
            cpuUpper.contains("SM8") || cpuUpper.contains("8 GEN") || cpuUpper.contains("MT69") || cpuUpper.contains("QCS") -> 24
            cpuUpper.contains("SM7") || cpuUpper.contains("SNAPDRAGON") || cpuUpper.contains("MT68") || cpuUpper.contains("EXYNOS 2") -> 19
            cpuCores >= 8 -> 15
            cpuCores >= 6 -> 11
            else -> 7
        }
        val gpuPoints = when (gpuFamily) {
            "Adreno" -> if (hasVulkanFeature) 20 else 15
            "Xclipse", "Immortalis" -> if (hasVulkanFeature) 18 else 13
            "Mali" -> if (hasVulkanFeature) 15 else 11
            else -> if (hasVulkanFeature) 12 else 8
        }
        val osPoints = when {
            snapshot.androidSdk >= 34 -> 10
            snapshot.androidSdk >= 31 -> 8
            snapshot.androidSdk >= 28 -> 6
            else -> 4
        }
        val storagePoints = when {
            freeStorageGb >= 20.0 -> 8
            freeStorageGb >= 8.0 -> 6
            freeStorageGb >= 3.0 -> 4
            else -> 2
        }
        val abiPoints = if (is64BitArm) 6 else 1

        val score = (ramPoints + cpuPoints + gpuPoints + osPoints + storagePoints + abiPoints).coerceIn(0, 100)
        val tier = when {
            score >= 82 -> DeviceGamingTier.FLAGSHIP
            score >= 66 -> DeviceGamingTier.PERFORMANCE
            score >= 48 -> DeviceGamingTier.MID
            else -> DeviceGamingTier.ENTRY
        }

        val summaryNote = buildString {
            append(tier.badgeSummary)
            if (freeStorageGb < 4.0) {
                append(" • Libérez de l'espace stockage pour installer de gros jeux.")
            } else if (!is64BitArm) {
                append(" • Architecture 32-bit : compatibilité limitée sur les émulateurs récents.")
            } else if (gpuFamily == "Mali" || gpuFamily == "PowerVR") {
                append(" • GPU $gpuFamily détecté : privilégiez Vulkan natif ou OpenGL selon l'émulateur.")
            }
        }

        val presets = listOf(
            buildPpssppPreset(ramGb, hasVulkanFeature, gpuFamily, refreshRateHz),
            buildNetherSx2Preset(ramGb, hasVulkanFeature, gpuFamily, is64BitArm, score),
            buildDolphinPreset(ramGb, hasVulkanFeature, gpuFamily, is64BitArm, score),
            buildVita3kPreset(ramGb, hasVulkanFeature, gpuFamily, is64BitArm, score),
            buildWinlatorPreset(ramGb, hasVulkanFeature, gpuFamily, is64BitArm, cpuUpper, score),
            buildAndroidNativePreset(ramGb, freeStorageGb, refreshRateHz, gpuFamily)
        )

        return ExtendedDeviceCapabilities(
            snapshot = snapshot,
            cpuCores = cpuCores,
            is64BitArm = is64BitArm,
            primaryAbi = primaryAbi,
            hasVulkanSupport = hasVulkanFeature,
            vulkanLevelLabel = vulkanLevelLabel,
            gpuFamily = gpuFamily,
            refreshRateHz = refreshRateHz,
            screenResolution = screenResolution,
            readinessScore = score,
            tier = tier,
            hardwareSummaryNote = summaryNote,
            presets = presets
        )
    }

    private fun buildPpssppPreset(
        ramGb: Double,
        hasVulkan: Boolean,
        gpuFamily: String,
        refreshRateHz: Int
    ): EmulatorOptimizationPreset {
        val renderer = if (hasVulkan && gpuFamily != "PowerVR") "Vulkan" else "OpenGL ES 3.0"
        val resolution = when {
            ramGb >= 7.2 -> "3x – 4x PSP (1080p)"
            ramGb >= 5.2 -> "2x – 3x PSP (720p)"
            else -> "1x – 2x PSP (Natif / HD léger)"
        }
        val frameSkip = if (ramGb >= 5.2) "Désactivé" else "Auto (1 image max)"
        val anisotropic = if (ramGb >= 7.2) "8x" else if (ramGb >= 5.2) "4x" else "2x"
        val verdict = if (ramGb >= 3.5) CompatibilityVerdict.EXCELLENT else CompatibilityVerdict.PLAYABLE

        return EmulatorOptimizationPreset(
            id = "ppsspp",
            emulatorName = "PPSSPP",
            platformLabel = "PlayStation Portable",
            verdict = verdict,
            verdictLabel = if (verdict == CompatibilityVerdict.EXCELLENT) "Optimal" else "Jouable",
            recommendedRenderer = renderer,
            targetResolution = resolution,
            expectedFpsNote = if (ramGb >= 5.2) "60 FPS stables sur la majorité des titres" else "30 à 60 FPS selon le jeu",
            settings = listOf(
                EmulatorSettingRow("Backend graphique", renderer),
                EmulatorSettingRow("Résolution de rendu", resolution),
                EmulatorSettingRow("Saut d'image", frameSkip),
                EmulatorSettingRow("Filtrage anisotrope", anisotropic),
                EmulatorSettingRow("Tampon de commandes", "Jusqu'à 2"),
                EmulatorSettingRow("Mémoire rapide + I/O thread", "Activé"),
                EmulatorSettingRow("Fréquence écran détectée", "${refreshRateHz} Hz (synchro 60 Hz jeu)")
            ),
            tips = listOf(
                "Basculez sur OpenGL si vous voyez des clignotements de textures sous Vulkan.",
                "Sur les jeux lourds (God of War), activez « Ignorer les effets de tampon » uniquement en dernier recours.",
                "Privilégiez le format compressé .CHD ou .CSO pour économiser jusqu'à 40% d'espace."
            )
        )
    }

    private fun buildNetherSx2Preset(
        ramGb: Double,
        hasVulkan: Boolean,
        gpuFamily: String,
        is64Bit: Boolean,
        score: Int
    ): EmulatorOptimizationPreset {
        val verdict = when {
            !is64Bit || ramGb < 3.5 -> CompatibilityVerdict.INCOMPATIBLE
            score >= 66 && ramGb >= 5.5 -> CompatibilityVerdict.EXCELLENT
            else -> CompatibilityVerdict.PLAYABLE
        }
        val renderer = if (hasVulkan && (gpuFamily == "Adreno" || gpuFamily == "Immortalis" || gpuFamily == "Xclipse")) {
            "Vulkan"
        } else if (hasVulkan) {
            "Vulkan (ou OpenGL si artefact)"
        } else {
            "OpenGL ES 3.2"
        }
        val scale = when {
            score >= 82 -> "2.5x – 3x Native (1080p)"
            score >= 66 -> "2x Native (720p)"
            score >= 48 -> "1.25x – 1.5x Native"
            else -> "1x Native (sous-échantillonné si besoin)"
        }
        val eeCycle = when {
            score >= 76 -> "100% (Normal)"
            score >= 55 -> "75% (Underclock léger)"
            else -> "60% + Cycle Skip Mild"
        }
        val label = when (verdict) {
            CompatibilityVerdict.EXCELLENT -> "Optimal"
            CompatibilityVerdict.PLAYABLE -> "Jouable"
            CompatibilityVerdict.INCOMPATIBLE -> "Limité"
        }

        return EmulatorOptimizationPreset(
            id = "nethersx2",
            emulatorName = "NetherSX2",
            platformLabel = "PlayStation 2",
            verdict = verdict,
            verdictLabel = label,
            recommendedRenderer = renderer,
            targetResolution = scale,
            expectedFpsNote = when (verdict) {
                CompatibilityVerdict.EXCELLENT -> "100% vitesse (50/60 FPS) sur la plupart des jeux"
                CompatibilityVerdict.PLAYABLE -> "Variable : ajustez EE Cycle Rate si ralentissement"
                CompatibilityVerdict.INCOMPATIBLE -> "Appareil 32-bit ou RAM faible (< 4 Go)"
            },
            settings = listOf(
                EmulatorSettingRow("GPU Renderer", renderer),
                EmulatorSettingRow("Upscale Multiplier", scale),
                EmulatorSettingRow("EE Cycle Rate", eeCycle),
                EmulatorSettingRow("Threaded Presentation", "Activé"),
                EmulatorSettingRow("Blending Accuracy", if (score >= 76) "Medium" else "Minimum"),
                EmulatorSettingRow("Format recommandé", "CHD (compresse sans perte)")
            ),
            tips = listOf(
                "Activez les patchs Widescreen 16:9 et No-Interlacing dans les propriétés du jeu.",
                "Désactivez l'optimisation batterie Android pour éviter les chutes de fréquence CPU.",
                "Un BIOS PS2 légal extrait de votre propre console est requis."
            )
        )
    }

    private fun buildDolphinPreset(
        ramGb: Double,
        hasVulkan: Boolean,
        gpuFamily: String,
        is64Bit: Boolean,
        score: Int
    ): EmulatorOptimizationPreset {
        val verdict = when {
            !is64Bit || ramGb < 3.5 -> CompatibilityVerdict.INCOMPATIBLE
            score >= 66 && ramGb >= 5.5 -> CompatibilityVerdict.EXCELLENT
            else -> CompatibilityVerdict.PLAYABLE
        }
        val renderer = if (hasVulkan) "Vulkan" else "OpenGL ES 3.x"
        val res = when {
            score >= 82 -> "3x Native (1080p)"
            score >= 66 -> "2x Native (720p)"
            else -> "1x Native (480p)"
        }
        val ubershader = if (score >= 70) "Hybrides" else "Spécialisés (compilation précoce)"

        return EmulatorOptimizationPreset(
            id = "dolphin",
            emulatorName = "Dolphin",
            platformLabel = "GameCube & Wii",
            verdict = verdict,
            verdictLabel = when (verdict) {
                CompatibilityVerdict.EXCELLENT -> "Optimal"
                CompatibilityVerdict.PLAYABLE -> "Jouable"
                CompatibilityVerdict.INCOMPATIBLE -> "Limité"
            },
            recommendedRenderer = renderer,
            targetResolution = res,
            expectedFpsNote = if (verdict == CompatibilityVerdict.EXCELLENT) "60 FPS fluides avec Ubershaders hybrides" else "30 à 60 FPS selon les titres GameCube",
            settings = listOf(
                EmulatorSettingRow("Backend vidéo", renderer),
                EmulatorSettingRow("Résolution interne", res),
                EmulatorSettingRow("Shader Compilation", ubershader),
                EmulatorSettingRow("Compiler avant démarrage", "Activé"),
                EmulatorSettingRow("Dual Core", "Activé"),
                EmulatorSettingRow("Skip EFB Access from CPU", if (score >= 78) "Désactivé" else "Activé (gain FPS)")
            ),
            tips = listOf(
                "Utilisez le format RVZ pour réduire la taille des ISOs Wii/GameCube.",
                "Sur Zelda Twilight Princess, activez le speed hack « Hyrule Field » si besoin.",
                "Un court freeze au 1er lancement est normal pendant la mise en cache des shaders."
            )
        )
    }

    private fun buildVita3kPreset(
        ramGb: Double,
        hasVulkan: Boolean,
        gpuFamily: String,
        is64Bit: Boolean,
        score: Int
    ): EmulatorOptimizationPreset {
        val verdict = when {
            !is64Bit || ramGb < 5.0 || !hasVulkan -> CompatibilityVerdict.INCOMPATIBLE
            gpuFamily == "Adreno" && score >= 74 -> CompatibilityVerdict.EXCELLENT
            else -> CompatibilityVerdict.PLAYABLE
        }
        val driverNote = if (gpuFamily == "Adreno") "Mesa Turnip (recommandé)" else "Pilote système Vulkan"
        val res = if (score >= 82) "1.5x – 2x" else "1x (Natif PS Vita)"

        return EmulatorOptimizationPreset(
            id = "vita3k",
            emulatorName = "Vita3K",
            platformLabel = "PlayStation Vita",
            verdict = verdict,
            verdictLabel = when (verdict) {
                CompatibilityVerdict.EXCELLENT -> "Optimal"
                CompatibilityVerdict.PLAYABLE -> "Jouable"
                CompatibilityVerdict.INCOMPATIBLE -> "Limité"
            },
            recommendedRenderer = if (hasVulkan) "Vulkan" else "Vulkan requis",
            targetResolution = res,
            expectedFpsNote = when (verdict) {
                CompatibilityVerdict.EXCELLENT -> "Très bonne fluidité avec drivers Turnip"
                CompatibilityVerdict.PLAYABLE -> "Compatibilité variable selon votre GPU ($gpuFamily)"
                CompatibilityVerdict.INCOMPATIBLE -> "6 Go RAM + Vulkan + ARM64 recommandés"
            },
            settings = listOf(
                EmulatorSettingRow("Backend", "Vulkan"),
                EmulatorSettingRow("Driver GPU", driverNote),
                EmulatorSettingRow("Mise à l'échelle", res),
                EmulatorSettingRow("Memory Mapping", "Native Buffer"),
                EmulatorSettingRow("Shader Cache", "Activé")
            ),
            tips = listOf(
                if (gpuFamily == "Adreno") {
                    "Votre GPU Adreno est idéal : installez un driver Mesa Turnip récent."
                } else {
                    "Les GPU non-Adreno utilisent le pilote système : testez les jeux 2D/J-RPG en priorité."
                },
                "Vérifiez toujours la liste de compatibilité officielle Vita3K avant d'installer un titre."
            )
        )
    }

    private fun buildWinlatorPreset(
        ramGb: Double,
        hasVulkan: Boolean,
        gpuFamily: String,
        is64Bit: Boolean,
        cpuUpper: String,
        score: Int
    ): EmulatorOptimizationPreset {
        val isAdreno = gpuFamily == "Adreno"
        val verdict = when {
            !is64Bit || ramGb < 6.5 || !hasVulkan -> CompatibilityVerdict.INCOMPATIBLE
            isAdreno && ramGb >= 7.5 && (score >= 76 || cpuUpper.contains("SM8")) -> CompatibilityVerdict.EXCELLENT
            else -> CompatibilityVerdict.PLAYABLE
        }
        val graphicsDriver = if (isAdreno) "Turnip (Adreno) + DXVK 2.4" else "VirGL / Vortek (compatibilité GPU $gpuFamily)"
        val res = if (score >= 82 && isAdreno) "1280 × 720 (720p)" else "960 × 544 ou 854 × 480"
        val box64 = if (ramGb >= 10.5 && isAdreno) "Performance" else "Stability / Intermediate"

        return EmulatorOptimizationPreset(
            id = "winlator",
            emulatorName = "Winlator",
            platformLabel = "Jeux PC Windows",
            verdict = verdict,
            verdictLabel = when (verdict) {
                CompatibilityVerdict.EXCELLENT -> "Optimal"
                CompatibilityVerdict.PLAYABLE -> "Expérimental"
                CompatibilityVerdict.INCOMPATIBLE -> "Non conseillé"
            },
            recommendedRenderer = graphicsDriver,
            targetResolution = res,
            expectedFpsNote = when (verdict) {
                CompatibilityVerdict.EXCELLENT -> "Jeux PC DX9/DX11 jouables en 720p"
                CompatibilityVerdict.PLAYABLE -> "Jeux légers / indés recommandés (GPU $gpuFamily)"
                CompatibilityVerdict.INCOMPATIBLE -> "Minimum 8 Go RAM + ARM64 + Vulkan recommandé"
            },
            settings = listOf(
                EmulatorSettingRow("Résolution conteneur", res),
                EmulatorSettingRow("Pilote graphique", graphicsDriver),
                EmulatorSettingRow("Box64 Preset", box64),
                EmulatorSettingRow("Mémoire vidéo (VRAM)", if (ramGb >= 10.5) "4096 Mo" else "2048 Mo"),
                EmulatorSettingRow("Audio Driver", "PulseAudio (faible latence)")
            ),
            tips = listOf(
                if (isAdreno) {
                    "Activez uniquement les cœurs performance dans Affinity si le jeu chauffe."
                } else {
                    "Les drivers Mesa Turnip ciblent surtout Adreno ; limitez-vous aux titres DirectX 9 sur $gpuFamily."
                },
                "Surveillez la température batterie : un ventilateur clip-on améliore nettement la stabilité."
            )
        )
    }

    private fun buildAndroidNativePreset(
        ramGb: Double,
        freeStorageGb: Double,
        refreshRateHz: Int,
        gpuFamily: String
    ): EmulatorOptimizationPreset {
        val graphicsPreset = when {
            ramGb >= 10.5 -> "Élevé / Ultra"
            ramGb >= 7.2 -> "Élevé (équilibré)"
            ramGb >= 5.2 -> "Moyen"
            else -> "Bas / Fluide"
        }
        val fpsCap = if (refreshRateHz >= 90 && ramGb >= 7.2) "60 FPS (ou 90 Hz si compatible)" else "60 FPS ou 45 FPS stables"
        return EmulatorOptimizationPreset(
            id = "android_native",
            emulatorName = "Android Natif",
            platformLabel = "Jeux Mobile",
            verdict = if (freeStorageGb >= 4.0) CompatibilityVerdict.EXCELLENT else CompatibilityVerdict.PLAYABLE,
            verdictLabel = if (freeStorageGb >= 4.0) "Optimal" else "Stockage juste",
            recommendedRenderer = if (gpuFamily != "Inconnu") "$gpuFamily natif" else "Auto",
            targetResolution = graphicsPreset,
            expectedFpsNote = "Écran détecté : $refreshRateHz Hz • $fpsCap",
            settings = listOf(
                EmulatorSettingRow("Preset graphique conseillé", graphicsPreset),
                EmulatorSettingRow("Limite d'images (FPS)", fpsCap),
                EmulatorSettingRow("Ombres & Bloom", if (ramGb >= 7.2) "Moyen" else "Bas (évite la chauffe)"),
                EmulatorSettingRow("Espace libre détecté", String.format(Locale.US, "%.1f Go", freeStorageGb)),
                EmulatorSettingRow("Mode jeu système", "Performance (ne pas déranger)")
            ),
            tips = listOf(
                "Gardez toujours au moins 15% d'espace interne libre pour éviter les ralentissements Android.",
                "Fermez les applications en arrière-plan sur les smartphones ≤ 6 Go RAM.",
                "Évitez de jouer pendant la charge rapide afin de limiter le thermal throttling."
            )
        )
    }
}
