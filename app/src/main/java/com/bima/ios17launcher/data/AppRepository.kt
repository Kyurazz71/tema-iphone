package com.bima.ios17launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.bima.ios17launcher.R
import com.bima.ios17launcher.model.AppCategory
import com.bima.ios17launcher.model.AppItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    suspend fun loadInstalledApps(badgeMap: Map<String, Int> = emptyMap()): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)

        resolveInfos
            .filter { it.activityInfo.packageName != context.packageName }
            .map { ri ->
                val pkg = ri.activityInfo.packageName
                val act = ri.activityInfo.name
                val rawLabel = ri.loadLabel(pm)?.toString()?.trim() ?: pkg
                val drawable = try { ri.loadIcon(pm) } catch (_: Exception) { null }
                val appInfo = try { pm.getApplicationInfo(pkg, 0) } catch (_: Exception) { null }
                val pkgInfo = try { pm.getPackageInfo(pkg, 0) } catch (_: Exception) { null }
                val isSys = (appInfo?.flags ?: 0) and ApplicationInfo.FLAG_SYSTEM != 0

                val (iosName, iosRes) = mapToIOS17Identity(pkg, rawLabel)
                val cat = categorizePackage(pkg, rawLabel)

                AppItem(
                    packageName = pkg,
                    activityName = act,
                    label = rawLabel,
                    iosMappedLabel = iosName,
                    icon = drawable,
                    iosCustomIconRes = iosRes,
                    category = cat,
                    notificationCount = badgeMap[pkg] ?: 0,
                    isSystemApp = isSys,
                    installTime = pkgInfo?.firstInstallTime ?: 0L
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.iosMappedLabel.lowercase() }
    }

    private fun mapToIOS17Identity(pkg: String, rawLabel: String): Pair<String, Int?> {
        val lowerPkg = pkg.lowercase()
        val lowerLabel = rawLabel.lowercase()
        return when {
            lowerPkg.contains("dialer") || lowerPkg.contains("telecom") || lowerLabel == "phone" || lowerLabel == "telepon" ->
                "Phone" to R.drawable.ios_icon_phone
            lowerPkg.contains("messaging") || lowerPkg.contains("mms") || lowerLabel == "messages" || lowerLabel == "pesan" ->
                "Messages" to R.drawable.ios_icon_messages
            lowerPkg.contains("sbrowser") || lowerPkg.contains("chrome") || lowerPkg.contains("brave") ->
                "Safari" to R.drawable.ios_icon_safari
            lowerPkg.contains("camera") || lowerLabel == "camera" || lowerLabel == "kamera" ->
                "Camera" to R.drawable.ios_icon_camera
            lowerPkg.contains("gallery3d") || lowerPkg.contains("photos") || lowerLabel == "gallery" || lowerLabel == "galeri" ->
                "Photos" to R.drawable.ios_icon_photos
            lowerPkg.contains("settings") || lowerLabel == "settings" || lowerLabel == "pengaturan" ->
                "Settings" to R.drawable.ios_icon_settings
            lowerPkg.contains("music") && !lowerPkg.contains("youtube") && !lowerPkg.contains("spotify") ->
                "Music" to R.drawable.ios_icon_music
            lowerPkg.contains("apps.maps") ->
                "Maps" to R.drawable.ios_icon_maps
            lowerPkg.contains("weather") || lowerLabel.contains("cuaca") ->
                "Weather" to R.drawable.ios_icon_weather
            lowerPkg.contains("clock") || lowerPkg.contains("deskclock") || lowerLabel == "jam" ->
                "Clock" to R.drawable.ios_icon_clock
            lowerPkg.contains("calculator") || lowerPkg.contains("calc") || lowerLabel == "kalkulator" ->
                "Calculator" to R.drawable.ios_icon_calculator
            lowerPkg.contains("vending") || lowerLabel.contains("play store") ->
                "App Store" to R.drawable.ios_icon_appstore
            lowerPkg.contains("calendar") || lowerLabel == "kalender" ->
                "Calendar" to R.drawable.ios_icon_calendar
            lowerPkg.contains("notes") || lowerPkg.contains("keep") || lowerLabel.contains("catatan") ->
                "Notes" to R.drawable.ios_icon_notes
            else -> rawLabel to null
        }
    }

    private fun categorizePackage(pkg: String, label: String): AppCategory {
        val p = pkg.lowercase()
        return when {
            p.contains("whatsapp") || p.contains("instagram") || p.contains("telegram") ||
            p.contains("facebook") || p.contains("twitter") || p.contains("threads") ||
            p.contains("messaging") || p.contains("discord") || p.contains("tiktok") -> AppCategory.SOCIAL

            p.contains("grab") || p.contains("gojek") || p.contains("shopee") ||
            p.contains("tokopedia") || p.contains("traveloka") || p.contains("lazada") ||
            p.contains("maps") || p.contains("waze") || p.contains("kai") -> AppCategory.SHOPPING_TRAVEL

            p.contains("youtube") || p.contains("spotify") || p.contains("netflix") ||
            p.contains("disney") || p.contains("music") || p.contains("video") ||
            p.contains("game") -> AppCategory.ENTERTAINMENT

            p.contains("bca") || p.contains("mandiri") || p.contains("bri") ||
            p.contains("bni") || p.contains("dana") || p.contains("ovo") ||
            p.contains("gopay") || p.contains("docs") || p.contains("sheets") ||
            p.contains("drive") || p.contains("gmail") || p.contains("calendar") ||
            p.contains("notes") -> AppCategory.PRODUCTIVITY

            p.contains("camera") || p.contains("gallery") || p.contains("photos") ||
            p.contains("capcut") || p.contains("lightroom") || p.contains("canva") -> AppCategory.CREATIVITY

            else -> AppCategory.UTILITIES
        }
    }
}
