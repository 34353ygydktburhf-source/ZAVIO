package com.example.util

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.example.data.model.CompatibilityReport
import com.example.data.model.DeviceHardwareSpecs
import com.example.data.model.GameDossier
import com.example.data.model.GamePlatform
import kotlin.math.roundToInt

object DeviceAnalyzer {

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        if (packageName.isBlank()) return false
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    data class ShareableInstalledApp(
        val appName: String,
        val packageName: String
    )

    private val knownQueriedPackages = listOf(
        "com.supercell.clashofclans" to "Clash of Clans",
        "com.supercell.clashroyale" to "Clash Royale",
        "com.supercell.brawlstars" to "Brawl Stars",
        "com.tencent.ig" to "PUBG MOBILE",
        "com.pubg.imobile" to "BGMI",
        "com.miHoYo.GenshinImpact" to "Genshin Impact",
        "com.activision.callofduty.shooter" to "Call of Duty: Mobile",
        "com.dts.freefireth" to "Free Fire",
        "com.mobile.legends" to "Mobile Legends",
        "com.roblox.client" to "Roblox",
        "com.mojang.minecraftpe" to "Minecraft",
        "jp.konami.pesam" to "eFootball",
        "com.ea.gp.fifamobile" to "EA Sports FC Mobile",
        "com.gameloft.android.ANMP.GloftA9HM" to "Asphalt Legends",
        "com.whatsapp" to "WhatsApp"
    )

    fun findInstalledShareableApps(context: Context): List<ShareableInstalledApp> {
        val pm = context.packageManager
        return knownQueriedPackages.mapNotNull { (pkg, fallbackName) ->
            if (!isPackageInstalled(context, pkg)) return@mapNotNull null
            val resolvedLabel = try {
                val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getApplicationInfo(pkg, 0)
                }
                pm.getApplicationLabel(appInfo).toString().ifBlank { fallbackName }
            } catch (_: Exception) {
                fallbackName
            }
            ShareableInstalledApp(appName = resolvedLabel, packageName = pkg)
        }
    }

    fun inspectHardware(context: Context): DeviceHardwareSpecs {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)

        val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        val availRamGb = memInfo.availMem / (1024.0 * 1024.0 * 1024.0)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val freeBytes = statFs.availableBlocksLong * statFs.blockSizeLong
        val freeStorageGb = freeBytes / (1024.0 * 1024.0 * 1024.0)

        return DeviceHardwareSpecs(
            deviceModel = Build.MODEL ?: "Android Device",
            manufacturer = Build.MANUFACTURER?.replaceFirstChar { it.uppercase() } ?: "Android",
            androidVersion = Build.VERSION.RELEASE ?: "14",
            sdkInt = Build.VERSION.SDK_INT,
            totalRamGb = (totalRamGb * 10).roundToInt() / 10.0,
            availableRamGb = (availRamGb * 10).roundToInt() / 10.0,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            primaryAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a",
            freeStorageGb = (freeStorageGb * 10).roundToInt() / 10.0
        )
    }

    fun computeLocalCompatibility(
        game: GameDossier,
        specs: DeviceHardwareSpecs,
        isArabic: Boolean
    ): CompatibilityReport {
        val supportsAndroid = GamePlatform.ANDROID in game.platforms
        if (!supportsAndroid) {
            return CompatibilityReport(
                scorePercent = 18,
                verdictTitle = if (isArabic) "غير متوفرة مباشرة على أندرويد" else "Not Native to Android",
                expectedPerformance = if (isArabic) "تتطلب PC / Console أو بث سحابي" else "Requires PC / Console or Cloud Stream",
                issues = listOf(
                    if (isArabic) "هذه اللعبة موجهة لمنصات: ${game.platforms.joinToString(", ")}"
                    else "Built natively for: ${game.platforms.joinToString(", ")}"
                ),
                tips = listOf(
                    if (isArabic) "استخدم روابط المتجر الرسمي للكمبيوتر أو الكونسول"
                    else "Use the Official Links page for PC or Console storefronts",
                    if (isArabic) "تجنب أي ملفات APK مزيفة تدعي تشغيل اللعبة"
                    else "Avoid unofficial APK sites claiming mobile ports"
                ),
                isAiVerified = false
            )
        }

        var score = 100
        val issues = mutableListOf<String>()
        val tips = mutableListOf<String>()

        if (specs.totalRamGb < game.minRamGb) {
            val deficit = game.minRamGb - specs.totalRamGb
            score -= (deficit * 18).roundToInt().coerceIn(15, 45)
            issues.add(
                if (isArabic) "الرامات (${specs.totalRamGb}GB) أقل من الحد الأدنى المطلوب (${game.minRamGb}GB)"
                else "Device RAM (${specs.totalRamGb}GB) is below recommended (${game.minRamGb}GB)"
            )
        }
        if (specs.freeStorageGb < game.recommendedStorageGb) {
            score -= 18
            issues.add(
                if (isArabic) "المساحة الفارغة (${specs.freeStorageGb}GB) أقل من المساحة المطلوبة (${game.recommendedStorageGb}GB)"
                else "Free storage (${specs.freeStorageGb}GB) is below recommended (${game.recommendedStorageGb}GB)"
            )
        }
        if (specs.sdkInt < game.minAndroidSdk) {
            score -= 20
            issues.add(
                if (isArabic) "إصدار أندرويد (${specs.androidVersion}) أقدم من المطلوب"
                else "Android version (${specs.androidVersion}) is older than target"
            )
        }

        score = score.coerceIn(25, 99)
        val expectedFps = when {
            score >= 90 && specs.totalRamGb >= 8.0 -> if (isArabic) "60–120 إطار/ثانية (جودة عالية)" else "60–120 FPS (High / Ultra)"
            score >= 75 -> if (isArabic) "60 إطار/ثانية (جودة متوسطة - عالية)" else "60 FPS (Medium-High)"
            score >= 55 -> if (isArabic) "30–45 إطار/ثانية (جودة متوسطة)" else "30–45 FPS (Medium)"
            else -> if (isArabic) "25–30 إطار/ثانية (جودة منخفضة)" else "25–30 FPS (Low Settings)"
        }

        val verdict = when {
            score >= 85 -> if (isArabic) "متوافق بامتياز" else "Excellent Match"
            score >= 65 -> if (isArabic) "متوافق مع ضبط الإعدادات" else "Good Compatibility"
            else -> if (isArabic) "قد تواجه تقطيعاً في الأداء" else "Limited Performance"
        }

        tips.add(
            if (isArabic) "أغلق التطبيقات في الخلفية لتحرير ${specs.availableRamGb}GB من الذاكرة قبل اللعب"
            else "Close background apps to keep ${specs.availableRamGb}GB RAM available"
        )
        tips.add(
            if (isArabic) "استخدم وضع الألعاب (Game Mode) للحفاظ على استقرار المعالج (${specs.cpuCores} أنوية)"
            else "Enable Game Mode to stabilize thermals across your ${specs.cpuCores}-core CPU"
        )

        return CompatibilityReport(
            scorePercent = score,
            verdictTitle = verdict,
            expectedPerformance = expectedFps,
            issues = issues,
            tips = tips,
            isAiVerified = false
        )
    }

    fun openExternalUrl(context: Context, rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openWhatsAppChat(context: Context, rawPhone: String, prefilledMessage: String): Boolean {
        val cleanPhone = rawPhone.filter { it.isDigit() }
        if (cleanPhone.isEmpty()) return false
        val encoded = Uri.encode(prefilledMessage)
        return openExternalUrl(context, "https://wa.me/$cleanPhone?text=$encoded")
    }

    fun launchInstalledApp(context: Context, packageName: String): Boolean {
        if (packageName.isBlank()) return false
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            } ?: return false
            context.startActivity(launchIntent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
