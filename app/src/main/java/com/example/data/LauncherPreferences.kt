package com.example.data

import android.content.Context
import android.net.Uri
import com.example.model.AppearanceMode
import com.example.model.ClockStyle
import com.example.model.CustomIconConfig
import com.example.model.IconRingStyle
import com.example.model.LauncherScene
import com.example.model.LauncherSettings
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class LauncherPreferences(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): LauncherSettings {
        return LauncherSettings(
            appearanceMode = AppearanceMode.fromId(prefs.getString(KEY_APPEARANCE_MODE, null)),
            scene = LauncherScene.fromId(prefs.getString(KEY_SCENE, null)),
            customWallpaperPath = prefs.getString(KEY_CUSTOM_WALLPAPER, null)
                ?.takeIf { File(it).exists() },
            clockStyle = ClockStyle.fromId(prefs.getString(KEY_CLOCK_STYLE, null)),
            iconSizeScale = prefs.getFloat(KEY_ICON_SIZE, 1.0f).coerceIn(0.75f, 1.3f),
            dockRows = prefs.getInt(KEY_DOCK_ROWS, 1).coerceIn(1, 3),
            ringStyle = IconRingStyle.fromId(prefs.getString(KEY_RING_STYLE, null)),
            showDashboardWidgets = prefs.getBoolean(KEY_SHOW_WIDGETS, true),
            showAppLabels = prefs.getBoolean(KEY_SHOW_LABELS, true),
            showSearchButton = prefs.getBoolean(KEY_SHOW_SEARCH, false),
            quickNotes = prefs.getString(KEY_QUICK_NOTES, "") ?: "",
        )
    }

    fun saveSettings(settings: LauncherSettings) {
        prefs.edit()
            .putString(KEY_APPEARANCE_MODE, settings.appearanceMode.id)
            .putString(KEY_SCENE, settings.scene.id)
            .putString(KEY_CUSTOM_WALLPAPER, settings.customWallpaperPath)
            .putString(KEY_CLOCK_STYLE, settings.clockStyle.id)
            .putFloat(KEY_ICON_SIZE, settings.iconSizeScale)
            .putInt(KEY_DOCK_ROWS, settings.dockRows)
            .putString(KEY_RING_STYLE, settings.ringStyle.id)
            .putBoolean(KEY_SHOW_WIDGETS, settings.showDashboardWidgets)
            .putBoolean(KEY_SHOW_LABELS, settings.showAppLabels)
            .putBoolean(KEY_SHOW_SEARCH, settings.showSearchButton)
            .putString(KEY_QUICK_NOTES, settings.quickNotes)
            .apply()
    }

    fun loadAppOrder(): List<String> = readStringList(KEY_APP_ORDER)

    fun saveAppOrder(packages: List<String>) = writeStringList(KEY_APP_ORDER, packages)

    fun loadHiddenApps(): Set<String> = readStringList(KEY_HIDDEN_APPS).toSet()

    fun saveHiddenApps(packages: Set<String>) = writeStringList(KEY_HIDDEN_APPS, packages.toList())

    fun loadDockOverrides(): Set<String>? {
        val raw = prefs.getString(KEY_DOCK_APPS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) add(arr.getString(i))
            }
        }.getOrNull()
    }

    fun saveDockApps(packages: Set<String>) = writeStringList(KEY_DOCK_APPS, packages.toList())

    fun loadCustomLabels(): Map<String, String> {
        val raw = prefs.getString(KEY_CUSTOM_LABELS, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    val value = obj.optString(key)
                    if (value.isNotBlank()) put(key, value)
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun saveCustomLabels(labels: Map<String, String>) {
        val obj = JSONObject()
        labels.forEach { (k, v) -> if (v.isNotBlank()) obj.put(k, v) }
        prefs.edit().putString(KEY_CUSTOM_LABELS, obj.toString()).apply()
    }

    fun loadCustomIcons(): Map<String, CustomIconConfig> {
        val raw = prefs.getString(KEY_CUSTOM_ICONS, null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            buildMap {
                root.keys().forEach { pkg ->
                    val item = root.optJSONObject(pkg) ?: return@forEach
                    val bg = if (item.has("bg") && !item.isNull("bg")) item.getLong("bg") else null
                    val zoom = item.optDouble("zoom", 1.0).toFloat().coerceIn(0.7f, 1.6f)
                    val img = item.optString("img", "").takeIf { it.isNotBlank() && File(it).exists() }
                    put(pkg, CustomIconConfig(backgroundColorArgb = bg, zoomScale = zoom, customImagePath = img))
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun saveCustomIcons(configs: Map<String, CustomIconConfig>) {
        val root = JSONObject()
        configs.forEach { (pkg, cfg) ->
            val item = JSONObject()
            if (cfg.backgroundColorArgb != null) item.put("bg", cfg.backgroundColorArgb)
            item.put("zoom", cfg.zoomScale.toDouble())
            if (!cfg.customImagePath.isNullOrBlank()) item.put("img", cfg.customImagePath)
            root.put(pkg, item)
        }
        prefs.edit().putString(KEY_CUSTOM_ICONS, root.toString()).apply()
    }

    fun loadRecentSearches(): List<String> = readStringList(KEY_RECENT_SEARCHES)

    fun saveRecentSearches(items: List<String>) = writeStringList(KEY_RECENT_SEARCHES, items.take(6))

    fun copyUriToInternalFile(uri: Uri, targetRelativePath: String): String? {
        return runCatching {
            val dest = File(context.filesDir, targetRelativePath)
            dest.parentFile?.mkdirs()
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            dest.absolutePath
        }.getOrNull()
    }

    fun deleteCustomIconFile(packageName: String) {
        val dir = File(context.filesDir, "custom_icons")
        val file = File(dir, "${safeFileName(packageName)}.img")
        if (file.exists()) file.delete()
    }

    fun resetCustomizations() {
        val dir = File(context.filesDir, "custom_icons")
        if (dir.exists()) dir.deleteRecursively()
        prefs.edit()
            .remove(KEY_APP_ORDER)
            .remove(KEY_HIDDEN_APPS)
            .remove(KEY_DOCK_APPS)
            .remove(KEY_CUSTOM_LABELS)
            .remove(KEY_CUSTOM_ICONS)
            .remove(KEY_RECENT_SEARCHES)
            .apply()
    }

    private fun readStringList(key: String): List<String> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.getString(it) }
        }.getOrDefault(emptyList())
    }

    private fun writeStringList(key: String, values: List<String>) {
        val arr = JSONArray()
        values.forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "tvos_launcher_prefs"
        private const val KEY_APPEARANCE_MODE = "appearance_mode"
        private const val KEY_SCENE = "scene"
        private const val KEY_CUSTOM_WALLPAPER = "custom_wallpaper"
        private const val KEY_CLOCK_STYLE = "clock_style"
        private const val KEY_ICON_SIZE = "icon_size"
        private const val KEY_DOCK_ROWS = "dock_rows"
        private const val KEY_RING_STYLE = "ring_style"
        private const val KEY_SHOW_WIDGETS = "show_widgets"
        private const val KEY_SHOW_LABELS = "show_labels"
        private const val KEY_SHOW_SEARCH = "show_search"
        private const val KEY_QUICK_NOTES = "quick_notes"
        private const val KEY_APP_ORDER = "app_order"
        private const val KEY_HIDDEN_APPS = "hidden_apps"
        private const val KEY_DOCK_APPS = "dock_apps"
        private const val KEY_CUSTOM_LABELS = "custom_labels"
        private const val KEY_CUSTOM_ICONS = "custom_icons"
        private const val KEY_RECENT_SEARCHES = "recent_searches"

        fun safeFileName(packageName: String): String =
            packageName.replace(Regex("[^a-zA-Z0-9_.-]"), "_")
    }
}
