package com.example

import android.app.Activity
import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ActiveOverlay
import com.example.ui.LauncherViewModel
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.SceneBackdrop
import com.example.ui.screens.AllAppsModal
import com.example.ui.screens.ControlCenterModal
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IconEditorModal
import com.example.ui.screens.NotesModal
import com.example.ui.screens.ScreensaverOverlay
import com.example.ui.screens.SearchModal
import com.example.ui.screens.SettingsModal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TvOSLauncherTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private var onRemoteVoiceSearch: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            TvOSLauncherTheme {
                TvOSLauncherRoot(
                    onRegisterVoiceKeyHandler = { handler -> onRemoteVoiceSearch = handler },
                )
            }
        }
    }

    override fun onSearchRequested(): Boolean {
        val handler = onRemoteVoiceSearch
        if (handler != null) {
            handler()
            return true
        }
        return super.onSearchRequested()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (event?.repeatCount == 0 && (
                keyCode == KeyEvent.KEYCODE_VOICE_ASSIST ||
                    keyCode == KeyEvent.KEYCODE_ASSIST ||
                    keyCode == KeyEvent.KEYCODE_SEARCH
                )
        ) {
            val handler = onRemoteVoiceSearch
            if (handler != null) {
                handler()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}

@Composable
fun TvOSLauncherRoot(
    onRegisterVoiceKeyHandler: ((() -> Unit)?) -> Unit = {},
    viewModel: LauncherViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // Zero-permission Google Voice Search launcher (Vietnamese default)
    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.applyVoiceSearchResult(spoken)
            }
        }
    }

    val startVoiceSearch: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "vi-VN")
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                context.getString(R.string.voice_search_prompt),
            )
        }
        try {
            voiceSearchLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            viewModel.showNotice(context.getString(R.string.voice_search_unavailable))
        }
    }

    DisposableEffect(startVoiceSearch) {
        onRegisterVoiceKeyHandler(startVoiceSearch)
        onDispose { onRegisterVoiceKeyHandler(null) }
    }

    val startGoogleWebSearch: (String) -> Unit = { query ->
        val intent = Intent(Intent.ACTION_WEB_SEARCH).apply {
            putExtra(SearchManager.QUERY, query)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            viewModel.showNotice(context.getString(R.string.voice_search_unavailable))
        }
    }

    // Zero-permission Photo Picker for custom wallpaper
    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.setCustomWallpaper(uri)
        }
    }

    // Zero-permission Photo Picker for custom circular icon photo
    val iconEditorPkg = (state.activeOverlay as? ActiveOverlay.IconEditor)?.packageName
    val iconPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null && iconEditorPkg != null) {
            viewModel.saveCustomIconPhoto(iconEditorPkg, uri)
        }
    }

    // Auto-dismiss transient glass status toast
    LaunchedEffect(state.statusToast) {
        if (state.statusToast != null) {
            delay(2_600L)
            viewModel.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Atmospheric Scene Wallpaper
        SceneBackdrop(
            scene = state.settings.scene,
            customWallpaperPath = state.settings.customWallpaperPath,
            scrimAlpha = if (state.activeOverlay == ActiveOverlay.None) 0.24f else 0.42f,
        )

        // Primary Launcher Home Screen
        HomeScreen(
            state = state,
            onLaunchApp = { app -> viewModel.launchApp(app.packageName, app.activityName) },
            onEditAppIcon = { app -> viewModel.openOverlay(ActiveOverlay.IconEditor(app.packageName)) },
            onOpenOverlay = { overlay -> viewModel.openOverlay(overlay) },
            onVoiceSearch = startVoiceSearch,
            onCleanMemory = { viewModel.cleanMemory() },
        )

        // Modal Overlays
        when (val overlay = state.activeOverlay) {
            ActiveOverlay.None -> Unit

            ActiveOverlay.AllApps -> {
                AllAppsModal(
                    apps = state.visibleApps,
                    iconSizeScale = state.settings.iconSizeScale,
                    ringStyle = state.settings.ringStyle,
                    onLaunchApp = { app ->
                        viewModel.closeOverlay()
                        viewModel.launchApp(app.packageName, app.activityName)
                    },
                    onEditAppIcon = { app ->
                        viewModel.openOverlay(ActiveOverlay.IconEditor(app.packageName))
                    },
                    onOpenSearch = { viewModel.openOverlay(ActiveOverlay.Search) },
                    onClose = { viewModel.closeOverlay() },
                )
            }

            ActiveOverlay.Search -> {
                SearchModal(
                    apps = state.visibleApps,
                    query = state.searchQuery,
                    recentSearches = state.recentSearches,
                    ringStyle = state.settings.ringStyle,
                    onQueryChange = { viewModel.updateSearchQuery(it) },
                    onVoiceSearch = startVoiceSearch,
                    onSearchWeb = startGoogleWebSearch,
                    onRecordSearch = { viewModel.recordRecentSearch(it) },
                    onLaunchApp = { app ->
                        viewModel.closeOverlay()
                        viewModel.launchApp(app.packageName, app.activityName)
                    },
                    onEditAppIcon = { app ->
                        viewModel.openOverlay(ActiveOverlay.IconEditor(app.packageName))
                    },
                    onOpenSettings = { viewModel.openOverlay(ActiveOverlay.Settings) },
                    onClose = { viewModel.closeOverlay() },
                )
            }

            ActiveOverlay.ControlCenter -> {
                ControlCenterModal(
                    state = state,
                    onCleanMemory = { viewModel.cleanMemory() },
                    onSelectScene = { viewModel.updateScene(it) },
                    onSelectMode = { viewModel.updateAppearanceMode(it) },
                    onSelectRingStyle = { viewModel.updateRingStyle(it) },
                    onOpenSystemSetting = { action -> viewModel.openSystemSetting(action) },
                    onVoiceSearch = startVoiceSearch,
                    onOpenScreensaver = { viewModel.openOverlay(ActiveOverlay.Screensaver) },
                    onOpenSettings = { viewModel.openOverlay(ActiveOverlay.Settings) },
                    onClose = { viewModel.closeOverlay() },
                )
            }

            ActiveOverlay.Settings -> {
                SettingsModal(
                    state = state,
                    onSelectMode = { viewModel.updateAppearanceMode(it) },
                    onSelectScene = { viewModel.updateScene(it) },
                    onPickWallpaper = {
                        wallpaperPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onSelectClockStyle = { viewModel.updateClockStyle(it) },
                    onChangeIconScale = { viewModel.updateIconSizeScale(it) },
                    onChangeDockRows = { viewModel.updateDockRows(it) },
                    onSelectRingStyle = { viewModel.updateRingStyle(it) },
                    onToggleWidgets = { viewModel.updateShowDashboardWidgets(it) },
                    onToggleLabels = { viewModel.updateShowAppLabels(it) },
                    onToggleSearch = { viewModel.updateShowSearchButton(it) },
                    onUnhideApp = { viewModel.setAppHidden(it, false) },
                    onResetAll = { viewModel.resetAllCustomizations() },
                    onClose = { viewModel.closeOverlay() },
                )
            }

            is ActiveOverlay.IconEditor -> {
                val app = state.allApps.firstOrNull { it.packageName == overlay.packageName }
                if (app != null) {
                    IconEditorModal(
                        app = app,
                        ringStyle = state.settings.ringStyle,
                        onPickCustomPhoto = {
                            iconPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onMoveOrder = { delta -> viewModel.moveAppInOrder(app.packageName, delta) },
                        onHideApp = { viewModel.setAppHidden(app.packageName, true) },
                        onReset = { viewModel.resetAppIcon(app.packageName) },
                        onSave = { newLabel, newConfig, inDock ->
                            viewModel.saveIconEdits(app.packageName, newLabel, newConfig, inDock)
                            viewModel.closeOverlay()
                        },
                        onClose = { viewModel.closeOverlay() },
                    )
                } else {
                    LaunchedEffect(overlay.packageName) {
                        viewModel.closeOverlay()
                    }
                }
            }

            ActiveOverlay.NotesEditor -> {
                NotesModal(
                    initialNotes = state.settings.quickNotes,
                    onSave = { viewModel.updateQuickNotes(it) },
                    onClose = { viewModel.closeOverlay() },
                )
            }

            ActiveOverlay.Screensaver -> {
                ScreensaverOverlay(
                    state = state,
                    onDismiss = { viewModel.closeOverlay() },
                )
            }
        }

        // Transient Liquid Glass Status Toast
        AnimatedVisibility(
            visible = state.statusToast != null,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp, start = 24.dp, end = 24.dp),
        ) {
            state.statusToast?.let { msg ->
                LiquidGlassSurface(
                    shape = CircleShape,
                    containerColor = Color(0xDC0C1628),
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}
