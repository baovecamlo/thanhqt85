package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.example.model.AppItem
import com.example.model.CustomIconConfig
import com.example.model.DeviceTelemetry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

class DeviceAppRepository(
    private val context: Context,
    private val prefs: LauncherPreferences,
) {
    private val packageManager: PackageManager = context.packageManager

    suspend fun loadInstalledApps(): List<AppItem> = withContext(Dispatchers.IO) {
        val selfPkg = context.packageName
        val leanbackIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val leanbackResolves = queryActivities(leanbackIntent)
        val standardResolves = queryActivities(launcherIntent)

        val leanbackPackages = leanbackResolves.map { it.activityInfo.packageName }.toSet()
        val byPackage = linkedMapOf<String, AppItem>()

        val customLabels = prefs.loadCustomLabels()
        val customIcons = prefs.loadCustomIcons()
        val hiddenSet = prefs.loadHiddenApps()
        val savedDock = prefs.loadDockOverrides()

        val combined = leanbackResolves + standardResolves
        for (info in combined) {
            val actInfo = info.activityInfo ?: continue
            val pkg = actInfo.packageName ?: continue
            if (pkg == selfPkg || byPackage.containsKey(pkg)) continue

            val origLabel = runCatching { info.loadLabel(packageManager).toString().trim() }
                .getOrDefault(pkg)
                .ifBlank { pkg }

            val drawable = runCatching { info.loadIcon(packageManager) }.getOrNull()
            val (bitmap, edgeColor) = renderCircularReadyBitmap(drawable)
            val isSys = (actInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

            byPackage[pkg] = AppItem(
                packageName = pkg,
                activityName = actInfo.name,
                originalLabel = origLabel,
                displayLabel = customLabels[pkg] ?: origLabel,
                isSystemApp = isSys,
                isTvLeanback = leanbackPackages.contains(pkg),
                iconBitmap = bitmap,
                dominantColorArgb = edgeColor,
                customIcon = customIcons[pkg] ?: CustomIconConfig(),
                isHidden = hiddenSet.contains(pkg),
                inDock = false,
            )
        }

        val savedOrder = prefs.loadAppOrder()
        val orderIndex = savedOrder.withIndex().associate { it.value to it.index }

        val sorted = byPackage.values.sortedWith(
            compareBy<AppItem>(
                { orderIndex[it.packageName] ?: Int.MAX_VALUE },
                { if (it.isTvLeanback) 0 else 1 },
                { it.displayLabel.lowercase() },
            )
        )

        val dockSet = savedDock ?: sorted.take(DEFAULT_DOCK_COUNT).map { it.packageName }.toSet()
        sorted.map { item -> item.copy(inDock = dockSet.contains(item.packageName)) }
    }

    fun launchApp(packageName: String, activityName: String): Boolean {
        return runCatching {
            val leanback = packageManager.getLeanbackLaunchIntentForPackage(packageName)
            val standard = packageManager.getLaunchIntentForPackage(packageName)
            val fallback = Intent(Intent.ACTION_MAIN).apply {
                setClassName(packageName, activityName)
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val intent = (leanback ?: standard ?: fallback).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openSystemSettings(action: String): Boolean {
        return runCatching {
            val intent = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    suspend fun readTelemetry(): DeviceTelemetry = withContext(Dispatchers.IO) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availMb = (memInfo.availMem / (1024L * 1024L)).coerceIn(0L, totalMb)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val ramPct = ((usedMb * 100L) / totalMb).toInt().coerceIn(0, 100)

        val stat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val totalBytes = stat?.totalBytes ?: 1L
        val freeBytes = stat?.availableBytes ?: 0L
        val freeGb = freeBytes / (1024.0 * 1024.0 * 1024.0)
        val totalGb = (totalBytes / (1024.0 * 1024.0 * 1024.0)).coerceAtLeast(1.0)

        val batteryIntent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else -1
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val (connected, netLabel) = readNetworkStatus()

        DeviceTelemetry(
            ramUsedMb = usedMb,
            ramTotalMb = totalMb,
            ramPercent = ramPct,
            storageFreeGb = freeGb,
            storageTotalGb = totalGb,
            batteryPercent = batteryPct,
            isCharging = isCharging,
            networkLabel = netLabel,
            isNetworkConnected = connected,
            deviceModel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}".trim(),
            androidVersion = "Android ${Build.VERSION.RELEASE}",
        )
    }

    suspend fun cleanBackgroundMemory(allPackages: List<String>): Long = withContext(Dispatchers.IO) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return@withContext 0L
        val before = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }.availMem
        val selfPkg = context.packageName
        allPackages.forEach { pkg ->
            if (pkg != selfPkg) {
                runCatching { am.killBackgroundProcesses(pkg) }
            }
        }
        val after = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }.availMem
        ((after - before) / (1024L * 1024L)).coerceAtLeast(0L)
    }

    private fun readNetworkStatus(): Pair<Boolean, String> {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false to "Không rõ"
        val network = cm.activeNetwork ?: return false to "Ngoại tuyến"
        val caps = cm.getNetworkCapabilities(network) ?: return false to "Ngoại tuyến"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true to "Mạng dây (LAN)"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true to "Wi-Fi đã kết nối"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true to "Dữ liệu di động"
            else -> true to "Đã kết nối"
        }
    }

    @Suppress("DEPRECATION")
    private fun queryActivities(intent: Intent) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(0L),
            )
        } else {
            packageManager.queryIntentActivities(intent, 0)
        }

    private fun renderCircularReadyBitmap(drawable: Drawable?): Pair<Bitmap?, Long> {
        val defaultColor = 0xFF14213DL
        if (drawable == null) return null to defaultColor

        val size = 128
        return runCatching {
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && drawable is AdaptiveIconDrawable) {
                drawable.setBounds(0, 0, size, size)
                drawable.draw(canvas)
            } else if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
                val src = drawable.bitmap
                val safeBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && src.config == Bitmap.Config.HARDWARE) {
                    src.copy(Bitmap.Config.ARGB_8888, false)
                } else {
                    src
                }
                if (safeBitmap != null) {
                    val srcRatio = safeBitmap.width.toFloat() / max(1, safeBitmap.height)
                    val dstSize = size
                    val drawW: Int
                    val drawH: Int
                    if (srcRatio > 1f) {
                        drawH = dstSize
                        drawW = (dstSize * srcRatio).toInt()
                    } else {
                        drawW = dstSize
                        drawH = (dstSize / max(0.1f, srcRatio)).toInt()
                    }
                    val left = (dstSize - drawW) / 2
                    val top = (dstSize - drawH) / 2
                    val drawObj = if (safeBitmap !== src) BitmapDrawable(context.resources, safeBitmap) else drawable
                    drawObj.setBounds(left, top, left + drawW, top + drawH)
                    drawObj.draw(canvas)
                    if (safeBitmap !== src) safeBitmap.recycle()
                }
            } else {
                drawable.setBounds(0, 0, size, size)
                drawable.draw(canvas)
            }

            val sampled = sampleDominantEdgeColor(bitmap)
            bitmap to sampled
        }.getOrDefault(null to defaultColor)
    }

    private fun sampleDominantEdgeColor(bitmap: Bitmap): Long {
        val w = bitmap.width
        val h = bitmap.height
        val points = listOf(
            w / 2 to 6,
            w / 2 to h - 7,
            6 to h / 2,
            w - 7 to h / 2,
            w / 5 to h / 5,
            (w * 4) / 5 to h / 5,
            w / 5 to (h * 4) / 5,
            (w * 4) / 5 to (h * 4) / 5,
        )
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L
        for ((x, y) in points) {
            val px = bitmap.getPixel(x.coerceIn(0, w - 1), y.coerceIn(0, h - 1))
            if (Color.alpha(px) > 180) {
                rSum += Color.red(px)
                gSum += Color.green(px)
                bSum += Color.blue(px)
                count++
            }
        }
        if (count == 0L) return 0xFF14213DL
        val r = (rSum / count).toInt().coerceIn(0, 255)
        val g = (gSum / count).toInt().coerceIn(0, 255)
        val b = (bSum / count).toInt().coerceIn(0, 255)
        // Darken overly bright white/gray edges slightly for richer contrast on Liquid Glass
        val lum = (0.299 * r + 0.587 * g + 0.114 * b)
        val factor = if (lum > 220) 0.92f else 1.0f
        val ar = min(255, (r * factor).toInt())
        val ag = min(255, (g * factor).toInt())
        val ab = min(255, (b * factor).toInt())
        return Color.argb(255, ar, ag, ab).toLong() and 0xFFFFFFFFL
    }

    companion object {
        const val DEFAULT_DOCK_COUNT = 8
    }
}
