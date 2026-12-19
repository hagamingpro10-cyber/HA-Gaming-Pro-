package com.example.core

import android.app.ActivityManager
import android.content.Context
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.example.model.GameItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

enum class CompatibilityVerdict {
    EXCELLENT,
    PLAYABLE,
    INCOMPATIBLE
}

data class ComponentCheckResult(
    val componentName: String,
    val requiredSpec: String,
    val detectedSpec: String,
    val verdict: CompatibilityVerdict
)

data class DeviceHardwareSnapshot(
    val modelName: String,
    val processor: String,
    val ramGb: Double?,
    val ramLabel: String,
    val androidVersion: String,
    val androidSdk: Int,
    val gpuRenderer: String,
    val freeStorageGb: Double?,
    val freeStorageLabel: String
)

data class CompatibilityReport(
    val device: DeviceHardwareSnapshot,
    val score: Int,
    val verdict: CompatibilityVerdict,
    val summaryExplanation: String,
    val checks: List<ComponentCheckResult>
)

object DeviceCompatibilityHelper {
    private const val UNAVAILABLE = "Information indisponible"

    suspend fun runCompatibilityCheck(
        context: Context,
        game: GameItem
    ): CompatibilityReport = withContext(Dispatchers.IO) {
        val snapshot = detectRealHardware(context)
        evaluateAgainstGame(snapshot, game)
    }

    fun detectRealHardware(context: Context): DeviceHardwareSnapshot {
        val manufacturer = Build.MANUFACTURER?.trim().orEmpty()
        val model = Build.MODEL?.trim().orEmpty()
        val fullModel = listOf(manufacturer, model)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { UNAVAILABLE }

        val soc = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val s = Build.SOC_MODEL?.trim().orEmpty()
            if (s.isNotBlank() && !s.equals("unknown", ignoreCase = true)) s else null
        } else {
            null
        }
        val hardwareRaw = Build.HARDWARE?.trim().takeIf { !it.isNullOrBlank() && !it.equals("unknown", ignoreCase = true) }
        val processor = soc ?: hardwareRaw ?: UNAVAILABLE

        val ramGb: Double? = runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            if (am != null) {
                val info = ActivityManager.MemoryInfo()
                am.getMemoryInfo(info)
                if (info.totalMem > 0L) info.totalMem / (1024.0 * 1024.0 * 1024.0) else null
            } else null
        }.getOrNull()

        val ramLabel = if (ramGb != null) {
            String.format(Locale.US, "%.1f Go", ramGb)
        } else {
            UNAVAILABLE
        }

        val androidVersion = Build.VERSION.RELEASE?.takeIf { it.isNotBlank() } ?: UNAVAILABLE
        val androidSdk = Build.VERSION.SDK_INT

        val freeStorageGb: Double? = runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val bytes = stat.availableBytes
            if (bytes > 0L) bytes / (1024.0 * 1024.0 * 1024.0) else null
        }.getOrNull()

        val freeStorageLabel = if (freeStorageGb != null) {
            String.format(Locale.US, "%.1f Go libres", freeStorageGb)
        } else {
            UNAVAILABLE
        }

        val gpu = queryRealGpuRenderer() ?: UNAVAILABLE

        return DeviceHardwareSnapshot(
            modelName = fullModel,
            processor = processor,
            ramGb = ramGb,
            ramLabel = ramLabel,
            androidVersion = if (androidVersion != UNAVAILABLE) "Android $androidVersion (API $androidSdk)" else UNAVAILABLE,
            androidSdk = androidSdk,
            gpuRenderer = gpu,
            freeStorageGb = freeStorageGb,
            freeStorageLabel = freeStorageLabel
        )
    }

    private fun queryRealGpuRenderer(): String? = runCatching {
        val display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        if (display == EGL14.EGL_NO_DISPLAY) return null
        val version = IntArray(2)
        if (!EGL14.eglInitialize(display, version, 0, version, 1)) return null

        val attribList = intArrayOf(
            EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
            EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
            EGL14.EGL_NONE
        )
        val configs = arrayOfNulls<EGLConfig>(1)
        val numConfigs = IntArray(1)
        if (!EGL14.eglChooseConfig(display, attribList, 0, configs, 0, 1, numConfigs, 0) || numConfigs[0] == 0) {
            EGL14.eglTerminate(display)
            return null
        }

        val contextAttribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
        val eglContext = EGL14.eglCreateContext(display, configs[0], EGL14.EGL_NO_CONTEXT, contextAttribs, 0)
        val surfaceAttribs = intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE)
        val eglSurface = EGL14.eglCreatePbufferSurface(display, configs[0], surfaceAttribs, 0)

        var renderer: String? = null
        if (eglContext != EGL14.EGL_NO_CONTEXT && eglSurface != EGL14.EGL_NO_SURFACE) {
            if (EGL14.eglMakeCurrent(display, eglSurface, eglSurface, eglContext)) {
                renderer = GLES20.glGetString(GLES20.GL_RENDERER)?.trim()?.takeIf { it.isNotBlank() }
                EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
            }
        }
        if (eglSurface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, eglSurface)
        if (eglContext != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, eglContext)
        EGL14.eglTerminate(display)
        renderer
    }.getOrNull()

    private fun evaluateAgainstGame(
        device: DeviceHardwareSnapshot,
        game: GameItem
    ): CompatibilityReport {
        val issues = mutableListOf<String>()

        // 1. RAM check
        val minRam = (game.minRamGb ?: parseFirstGb(game.minSpecs) ?: 4L).toDouble()
        val recRam = (game.recRamGb ?: parseFirstGb(game.recommendedSpecs) ?: (minRam + 2.0)).toDouble()
        val (ramScore, ramVerdict) = when {
            device.ramGb == null -> 15 to CompatibilityVerdict.PLAYABLE
            device.ramGb >= recRam * 0.92 -> 30 to CompatibilityVerdict.EXCELLENT
            device.ramGb >= minRam * 0.90 -> {
                issues.add("RAM inférieure à la configuration recommandée (${String.format(Locale.US, "%.0f Go", recRam)}).")
                20 to CompatibilityVerdict.PLAYABLE
            }
            else -> {
                issues.add("RAM détectée (${device.ramLabel}) inférieure au minimum requis (${String.format(Locale.US, "%.0f Go", minRam)}).")
                6 to CompatibilityVerdict.INCOMPATIBLE
            }
        }

        // 2. Android OS version check
        val minSdk = game.minAndroidSdk ?: parseAndroidSdk(game.minSpecs) ?: 24L
        val (osScore, osVerdict) = when {
            device.androidSdk >= (minSdk + 4) -> 20 to CompatibilityVerdict.EXCELLENT
            device.androidSdk >= minSdk -> 16 to CompatibilityVerdict.PLAYABLE
            else -> {
                issues.add("Version Android insuffisante pour l'exigence minimale.")
                4 to CompatibilityVerdict.INCOMPATIBLE
            }
        }

        // 3. Storage check
        val reqStorage = (game.requiredStorageGb ?: parseStorageGb(game.fileSize) ?: 2L).toDouble()
        val (storageScore, storageVerdict) = when {
            device.freeStorageGb == null -> 12 to CompatibilityVerdict.PLAYABLE
            device.freeStorageGb >= reqStorage * 1.25 -> 20 to CompatibilityVerdict.EXCELLENT
            device.freeStorageGb >= reqStorage -> {
                issues.add("Espace libre juste suffisant : libérez un peu plus d'espace pour l'extraction.")
                14 to CompatibilityVerdict.PLAYABLE
            }
            else -> {
                issues.add("Stockage disponible (${device.freeStorageLabel}) insuffisant pour ${game.fileSize}.")
                4 to CompatibilityVerdict.INCOMPATIBLE
            }
        }

        // 4. Processor / GPU check (based on real detected strings)
        val cpuUpper = device.processor.uppercase(Locale.US)
        val gpuUpper = device.gpuRenderer.uppercase(Locale.US)
        val needsSnapdragon = game.category.equals("Winlator", ignoreCase = true) ||
            game.category.equals("PS3", ignoreCase = true) ||
            game.minSpecs.contains("Snapdragon", ignoreCase = true)

        val cpuVerdict = when {
            device.processor == UNAVAILABLE -> CompatibilityVerdict.PLAYABLE
            cpuUpper.contains("SM8") || cpuUpper.contains("QCS") || cpuUpper.contains("SNAPDRAGON") || cpuUpper.contains("MT69") ->
                CompatibilityVerdict.EXCELLENT
            needsSnapdragon && (cpuUpper.contains("UNISOC") || cpuUpper.contains("MT67") || cpuUpper.contains("HELIO G")) -> {
                issues.add("Processeur détecté (${device.processor}) : performances limitées sur cet émulateur.")
                CompatibilityVerdict.PLAYABLE
            }
            else -> CompatibilityVerdict.PLAYABLE
        }
        val cpuScore = when (cpuVerdict) {
            CompatibilityVerdict.EXCELLENT -> 15
            CompatibilityVerdict.PLAYABLE -> 11
            CompatibilityVerdict.INCOMPATIBLE -> 4
        }

        val gpuVerdict = when {
            device.gpuRenderer == UNAVAILABLE -> CompatibilityVerdict.PLAYABLE
            gpuUpper.contains("ADRENO") -> CompatibilityVerdict.EXCELLENT
            gpuUpper.contains("MALI") || gpuUpper.contains("IMMORTALIS") || gpuUpper.contains("XCLIPSE") -> {
                if (game.category.equals("Winlator", ignoreCase = true)) {
                    issues.add("GPU ${device.gpuRenderer} : les drivers Turnip ciblent principalement Adreno.")
                    CompatibilityVerdict.PLAYABLE
                } else {
                    CompatibilityVerdict.EXCELLENT
                }
            }
            else -> CompatibilityVerdict.PLAYABLE
        }
        val gpuScore = when (gpuVerdict) {
            CompatibilityVerdict.EXCELLENT -> 15
            CompatibilityVerdict.PLAYABLE -> 11
            CompatibilityVerdict.INCOMPATIBLE -> 4
        }

        val totalScore = (ramScore + osScore + storageScore + cpuScore + gpuScore).coerceIn(0, 100)
        val overallVerdict = when {
            ramVerdict == CompatibilityVerdict.INCOMPATIBLE ||
                osVerdict == CompatibilityVerdict.INCOMPATIBLE ||
                storageVerdict == CompatibilityVerdict.INCOMPATIBLE ||
                totalScore < 45 -> CompatibilityVerdict.INCOMPATIBLE
            totalScore >= 75 && issues.isEmpty() -> CompatibilityVerdict.EXCELLENT
            else -> CompatibilityVerdict.PLAYABLE
        }

        val summary = if (issues.isEmpty()) {
            "Votre appareil répond aux critères détectés pour une expérience optimale."
        } else {
            issues.joinToString(" ")
        }

        val checks = listOf(
            ComponentCheckResult(
                componentName = "Processeur",
                requiredSpec = game.minSpecs.take(65),
                detectedSpec = device.processor,
                verdict = cpuVerdict
            ),
            ComponentCheckResult(
                componentName = "Mémoire RAM",
                requiredSpec = "${String.format(Locale.US, "%.0f", minRam)} Go min / ${String.format(Locale.US, "%.0f", recRam)} Go rec",
                detectedSpec = device.ramLabel,
                verdict = ramVerdict
            ),
            ComponentCheckResult(
                componentName = "Version Android",
                requiredSpec = "API $minSdk+",
                detectedSpec = device.androidVersion,
                verdict = osVerdict
            ),
            ComponentCheckResult(
                componentName = "Carte graphique",
                requiredSpec = if (game.category.equals("Winlator", ignoreCase = true)) "Vulkan / Adreno recommandé" else "OpenGL ES 3+ / Vulkan",
                detectedSpec = device.gpuRenderer,
                verdict = gpuVerdict
            ),
            ComponentCheckResult(
                componentName = "Stockage",
                requiredSpec = game.fileSize.ifBlank { "${reqStorage.toInt()} Go" },
                detectedSpec = device.freeStorageLabel,
                verdict = storageVerdict
            )
        )

        return CompatibilityReport(
            device = device,
            score = totalScore,
            verdict = overallVerdict,
            summaryExplanation = summary,
            checks = checks
        )
    }

    private fun parseFirstGb(text: String): Long? {
        val match = Regex("""(\d+)\s*(?:Go|GB)""", RegexOption.IGNORE_CASE).find(text)
        return match?.groupValues?.getOrNull(1)?.toLongOrNull()
    }

    private fun parseStorageGb(fileSize: String): Long? {
        val match = Regex("""(\d+(?:[.,]\d+)?)\s*(?:Go|GB)""", RegexOption.IGNORE_CASE).find(fileSize)
        return match?.groupValues?.getOrNull(1)?.replace(",", ".")?.toDoubleOrNull()?.toLong()?.coerceAtLeast(1L)
    }

    private fun parseAndroidSdk(text: String): Long? {
        val match = Regex("""Android\s*(\d+)""", RegexOption.IGNORE_CASE).find(text) ?: return null
        return when (match.groupValues[1].toIntOrNull()) {
            5 -> 21L
            6 -> 23L
            7 -> 24L
            8 -> 26L
            9 -> 28L
            10 -> 29L
            11 -> 30L
            12 -> 31L
            13 -> 33L
            14 -> 34L
            15 -> 35L
            else -> 24L
        }
    }
}
