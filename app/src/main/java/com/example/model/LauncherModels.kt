package com.example.model

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import com.example.R

enum class LauncherScene(
    val id: String,
    val labelRes: Int,
    @DrawableRes val drawableRes: Int?,
) {
    NIGHT("night", R.string.scene_night, R.drawable.img_scene_night_1798197528045),
    GOLDEN("golden", R.string.scene_golden, R.drawable.img_scene_golden_1798197530102),
    WATERLINE("waterline", R.string.scene_waterline, R.drawable.img_scene_waterline_1798197530585),
    FOREST("forest", R.string.scene_forest, R.drawable.img_scene_forest_1798197530249),
    CUSTOM("custom", R.string.scene_custom, null);

    companion object {
        fun fromId(id: String?): LauncherScene =
            entries.firstOrNull { it.id == id } ?: NIGHT
    }
}

enum class AppearanceMode(val id: String, val labelRes: Int) {
    NIGHT_SCENES("scenes", R.string.mode_scenes),
    CLASSIC("classic", R.string.mode_classic);

    companion object {
        fun fromId(id: String?): AppearanceMode =
            entries.firstOrNull { it.id == id } ?: NIGHT_SCENES
    }
}

enum class IconRingStyle(val id: String, val labelRes: Int) {
    GLASS("glass", R.string.ring_glass),
    BRIGHT("bright", R.string.ring_bright),
    MINIMAL("minimal", R.string.ring_minimal);

    companion object {
        fun fromId(id: String?): IconRingStyle =
            entries.firstOrNull { it.id == id } ?: GLASS
    }
}

enum class ClockStyle(val id: String, val label: String) {
    LARGE("large", "Đồng hồ lớn"),
    SMALL("small", "Đồng hồ nhỏ");

    companion object {
        fun fromId(id: String?): ClockStyle =
            entries.firstOrNull { it.id == id } ?: LARGE
    }
}

data class CustomIconConfig(
    val backgroundColorArgb: Long? = null,
    val zoomScale: Float = 1.0f,
    val customImagePath: String? = null,
)

data class AppItem(
    val packageName: String,
    val activityName: String,
    val originalLabel: String,
    val displayLabel: String,
    val isSystemApp: Boolean,
    val isTvLeanback: Boolean,
    val iconBitmap: Bitmap?,
    val dominantColorArgb: Long,
    val customIcon: CustomIconConfig = CustomIconConfig(),
    val isHidden: Boolean = false,
    val inDock: Boolean = true,
)

data class DeviceTelemetry(
    val ramUsedMb: Long = 0,
    val ramTotalMb: Long = 1,
    val ramPercent: Int = 0,
    val storageFreeGb: Double = 0.0,
    val storageTotalGb: Double = 1.0,
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val networkLabel: String = "Ngoại tuyến",
    val isNetworkConnected: Boolean = false,
    val deviceModel: String = "",
    val androidVersion: String = "",
)

data class LauncherSettings(
    val appearanceMode: AppearanceMode = AppearanceMode.NIGHT_SCENES,
    val scene: LauncherScene = LauncherScene.NIGHT,
    val customWallpaperPath: String? = null,
    val clockStyle: ClockStyle = ClockStyle.LARGE,
    val iconSizeScale: Float = 1.0f,
    val dockRows: Int = 1,
    val ringStyle: IconRingStyle = IconRingStyle.GLASS,
    val showDashboardWidgets: Boolean = true,
    val showAppLabels: Boolean = true,
    val showSearchButton: Boolean = false,
    val quickNotes: String = "",
)

sealed interface ActiveOverlay {
    data object None : ActiveOverlay
    data object AllApps : ActiveOverlay
    data object Search : ActiveOverlay
    data object ControlCenter : ActiveOverlay
    data object Settings : ActiveOverlay
    data class IconEditor(val packageName: String) : ActiveOverlay
    data object NotesEditor : ActiveOverlay
    data object Screensaver : ActiveOverlay
}

data class LauncherUiState(
    val isLoading: Boolean = true,
    val allApps: List<AppItem> = emptyList(),
    val settings: LauncherSettings = LauncherSettings(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val recentSearches: List<String> = emptyList(),
    val searchQuery: String = "",
    val activeOverlay: ActiveOverlay = ActiveOverlay.None,
    val statusToast: String? = null,
    val currentTimeText: String = "08:00",
    val currentDateText: String = "",
    val greetingRes: Int = R.string.greeting_morning,
) {
    val visibleApps: List<AppItem>
        get() = allApps.filter { !it.isHidden }

    val dockApps: List<AppItem>
        get() = allApps.filter { !it.isHidden && it.inDock }

    val otherApps: List<AppItem>
        get() = allApps.filter { !it.isHidden && !it.inDock }

    val hiddenApps: List<AppItem>
        get() = allApps.filter { it.isHidden }
}
