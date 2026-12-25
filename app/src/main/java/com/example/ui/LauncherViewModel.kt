package com.example.ui

import android.app.Application
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.DeviceAppRepository
import com.example.data.LauncherPreferences
import com.example.model.ActiveOverlay
import com.example.model.AppearanceMode
import com.example.model.ClockStyle
import com.example.model.CustomIconConfig
import com.example.model.IconRingStyle
import com.example.model.LauncherScene
import com.example.model.LauncherSettings
import com.example.model.LauncherUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = LauncherPreferences(application)
    private val repo = DeviceAppRepository(application, prefs)

    private val _uiState = MutableStateFlow(
        LauncherUiState(
            settings = prefs.loadSettings(),
            recentSearches = prefs.loadRecentSearches(),
        )
    )
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    init {
        refreshClock()
        loadAll()
        startPeriodicClockAndTelemetry()
    }

    private fun startPeriodicClockAndTelemetry() {
        viewModelScope.launch {
            while (isActive) {
                refreshClock()
                delay(15_000L)
            }
        }
        viewModelScope.launch {
            while (isActive) {
                refreshTelemetry()
                delay(30_000L)
            }
        }
    }

    fun loadAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val apps = runCatching { repo.loadInstalledApps() }.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    isLoading = false,
                    allApps = apps,
                )
            }
            val telemetry = runCatching { repo.readTelemetry() }.getOrNull()
            if (telemetry != null) {
                _uiState.update { it.copy(telemetry = telemetry) }
            }
        }
    }

    fun refreshTelemetry() {
        viewModelScope.launch {
            val telemetry = runCatching { repo.readTelemetry() }.getOrNull()
            if (telemetry != null) {
                _uiState.update { it.copy(telemetry = telemetry) }
            }
        }
    }

    private fun refreshClock() {
        val cal = Calendar.getInstance()
        val timeFmt = SimpleDateFormat("HH:mm", Locale.forLanguageTag("vi-VN"))
        val dayOfWeek = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Thứ Hai"
            Calendar.TUESDAY -> "Thứ Ba"
            Calendar.WEDNESDAY -> "Thứ Tư"
            Calendar.THURSDAY -> "Thứ Năm"
            Calendar.FRIDAY -> "Thứ Sáu"
            Calendar.SATURDAY -> "Thứ Bảy"
            else -> "Chủ Nhật"
        }
        val dateText = "$dayOfWeek, ${cal.get(Calendar.DAY_OF_MONTH)} tháng ${cal.get(Calendar.MONTH) + 1}"
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 5..10 -> R.string.greeting_morning
            in 11..13 -> R.string.greeting_noon
            in 14..17 -> R.string.greeting_afternoon
            else -> R.string.greeting_evening
        }
        _uiState.update {
            it.copy(
                currentTimeText = timeFmt.format(cal.time),
                currentDateText = dateText,
                greetingRes = greeting,
            )
        }
    }

    fun launchApp(packageName: String, activityName: String) {
        val ok = repo.launchApp(packageName, activityName)
        if (!ok) {
            showToast("Không thể mở ứng dụng này")
        }
    }

    fun openSystemSetting(action: String = Settings.ACTION_SETTINGS) {
        val ok = repo.openSystemSettings(action)
        if (!ok) {
            repo.openSystemSettings(Settings.ACTION_SETTINGS)
        }
    }

    fun openOverlay(overlay: ActiveOverlay) {
        _uiState.update { it.copy(activeOverlay = overlay) }
        if (overlay == ActiveOverlay.ControlCenter) {
            refreshTelemetry()
        }
    }

    fun closeOverlay() {
        _uiState.update { it.copy(activeOverlay = ActiveOverlay.None) }
    }

    fun cleanMemory() {
        viewModelScope.launch {
            val packages = _uiState.value.allApps.map { it.packageName }
            val freedMb = repo.cleanBackgroundMemory(packages)
            val telemetry = repo.readTelemetry()
            val message = if (freedMb > 0) {
                "Đã giải phóng khoảng $freedMb MB bộ nhớ RAM"
            } else {
                "Bộ nhớ RAM đã tối ưu"
            }
            _uiState.update {
                it.copy(telemetry = telemetry, statusToast = message)
            }
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(statusToast = null) }
    }

    fun showNotice(message: String) {
        showToast(message)
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun applyVoiceSearchResult(spokenText: String) {
        val clean = spokenText.trim()
        if (clean.isBlank()) return
        recordRecentSearch(clean)
        _uiState.update {
            it.copy(
                searchQuery = clean,
                activeOverlay = ActiveOverlay.Search,
                statusToast = "Đã nghe: \"$clean\"",
            )
        }
    }

    private fun showToast(message: String) {
        _uiState.update { it.copy(statusToast = message) }
    }

    fun updateAppearanceMode(mode: AppearanceMode) = updateSettings { it.copy(appearanceMode = mode) }

    fun updateScene(scene: LauncherScene) = updateSettings { it.copy(scene = scene) }

    fun updateClockStyle(style: ClockStyle) = updateSettings { it.copy(clockStyle = style) }

    fun updateIconSizeScale(scale: Float) =
        updateSettings { it.copy(iconSizeScale = scale.coerceIn(0.75f, 1.3f)) }

    fun updateDockRows(rows: Int) = updateSettings { it.copy(dockRows = rows.coerceIn(1, 3)) }

    fun updateRingStyle(style: IconRingStyle) = updateSettings { it.copy(ringStyle = style) }

    fun updateShowDashboardWidgets(show: Boolean) = updateSettings { it.copy(showDashboardWidgets = show) }

    fun updateShowAppLabels(show: Boolean) = updateSettings { it.copy(showAppLabels = show) }

    fun updateShowSearchButton(show: Boolean) = updateSettings { it.copy(showSearchButton = show) }

    fun updateQuickNotes(notes: String) {
        updateSettings { it.copy(quickNotes = notes) }
        showToast("Đã lưu ghi chú")
    }

    fun setCustomWallpaper(uri: Uri) {
        viewModelScope.launch {
            val path = prefs.copyUriToInternalFile(uri, "custom_wallpaper.jpg")
            if (path != null) {
                updateSettings { it.copy(customWallpaperPath = path, scene = LauncherScene.CUSTOM) }
                showToast("Đã cập nhật hình nền mới")
            } else {
                showToast("Không thể đọc ảnh hình nền")
            }
        }
    }

    fun saveCustomIconPhoto(packageName: String, uri: Uri) {
        viewModelScope.launch {
            val rel = "custom_icons/${LauncherPreferences.safeFileName(packageName)}.img"
            val path = prefs.copyUriToInternalFile(uri, rel)
            if (path != null) {
                val existing = _uiState.value.allApps.firstOrNull { it.packageName == packageName }
                if (existing != null) {
                    val updatedCfg = existing.customIcon.copy(customImagePath = path)
                    updateAppCustomIcon(packageName, updatedCfg)
                    showToast("Đã đổi ảnh icon hình tròn")
                }
            } else {
                showToast("Không thể đọc ảnh đã chọn")
            }
        }
    }

    fun saveIconEdits(
        packageName: String,
        newLabel: String,
        newConfig: CustomIconConfig,
        inDock: Boolean,
    ) {
        val current = _uiState.value.allApps
        val labels = prefs.loadCustomLabels().toMutableMap()
        val icons = prefs.loadCustomIcons().toMutableMap()
        val dockSet = current.filter { it.inDock }.map { it.packageName }.toMutableSet()

        val updatedApps = current.map { app ->
            if (app.packageName != packageName) {
                app
            } else {
                val cleanLabel = newLabel.trim().ifBlank { app.originalLabel }
                if (cleanLabel == app.originalLabel) {
                    labels.remove(packageName)
                } else {
                    labels[packageName] = cleanLabel
                }
                icons[packageName] = newConfig
                if (inDock) dockSet.add(packageName) else dockSet.remove(packageName)
                app.copy(
                    displayLabel = cleanLabel,
                    customIcon = newConfig,
                    inDock = inDock,
                )
            }
        }

        prefs.saveCustomLabels(labels)
        prefs.saveCustomIcons(icons)
        prefs.saveDockApps(dockSet)
        _uiState.update { it.copy(allApps = updatedApps) }
        showToast("Đã lưu tùy chỉnh icon tròn")
    }

    fun resetAppIcon(packageName: String) {
        prefs.deleteCustomIconFile(packageName)
        val labels = prefs.loadCustomLabels().toMutableMap().apply { remove(packageName) }
        val icons = prefs.loadCustomIcons().toMutableMap().apply { remove(packageName) }
        prefs.saveCustomLabels(labels)
        prefs.saveCustomIcons(icons)
        _uiState.update { state ->
            state.copy(
                allApps = state.allApps.map { app ->
                    if (app.packageName == packageName) {
                        app.copy(displayLabel = app.originalLabel, customIcon = CustomIconConfig())
                    } else app
                },
                statusToast = "Đã khôi phục icon gốc",
            )
        }
    }

    fun moveAppInOrder(packageName: String, delta: Int) {
        val list = _uiState.value.allApps.toMutableList()
        val idx = list.indexOfFirst { it.packageName == packageName }
        if (idx < 0) return
        val app = list[idx]
        val matchingIndices = list.indices.filter {
            !list[it].isHidden && list[it].inDock == app.inDock
        }
        val posInGroup = matchingIndices.indexOf(idx)
        val targetPosInGroup = posInGroup + delta
        if (targetPosInGroup !in matchingIndices.indices) return
        val swapIdx = matchingIndices[targetPosInGroup]
        list[idx] = list[swapIdx]
        list[swapIdx] = app
        prefs.saveAppOrder(list.map { it.packageName })
        _uiState.update { it.copy(allApps = list) }
    }

    fun setAppHidden(packageName: String, hidden: Boolean) {
        val hiddenSet = _uiState.value.allApps.filter { it.isHidden }.map { it.packageName }.toMutableSet()
        if (hidden) hiddenSet.add(packageName) else hiddenSet.remove(packageName)
        prefs.saveHiddenApps(hiddenSet)
        _uiState.update { state ->
            state.copy(
                allApps = state.allApps.map {
                    if (it.packageName == packageName) it.copy(isHidden = hidden) else it
                },
                activeOverlay = if (hidden && state.activeOverlay is ActiveOverlay.IconEditor) {
                    ActiveOverlay.None
                } else state.activeOverlay,
                statusToast = if (hidden) "Đã ẩn ứng dụng" else "Đã hiện lại ứng dụng",
            )
        }
    }

    fun recordRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        val updated = (listOf(clean) + _uiState.value.recentSearches.filterNot {
            it.equals(clean, ignoreCase = true)
        }).take(6)
        prefs.saveRecentSearches(updated)
        _uiState.update { it.copy(recentSearches = updated) }
    }

    fun resetAllCustomizations() {
        prefs.resetCustomizations()
        val defaults = LauncherSettings()
        prefs.saveSettings(defaults)
        _uiState.update {
            it.copy(
                settings = defaults,
                recentSearches = emptyList(),
                statusToast = "Đã khôi phục toàn bộ cài đặt mặc định",
            )
        }
        loadAll()
    }

    private fun updateAppCustomIcon(packageName: String, config: CustomIconConfig) {
        val icons = prefs.loadCustomIcons().toMutableMap()
        icons[packageName] = config
        prefs.saveCustomIcons(icons)
        _uiState.update { state ->
            state.copy(
                allApps = state.allApps.map {
                    if (it.packageName == packageName) it.copy(customIcon = config) else it
                }
            )
        }
    }

    private fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        val next = transform(_uiState.value.settings)
        prefs.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }
}
