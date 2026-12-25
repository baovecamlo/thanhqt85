package com.example.ui.screens

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppItem
import com.example.model.AppearanceMode
import com.example.model.IconRingStyle
import com.example.model.LauncherScene
import com.example.model.LauncherUiState
import com.example.ui.components.CircularAppTile
import com.example.ui.components.CircularGaugeRing
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.SceneBackdrop
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GlacierCyan
import com.example.ui.theme.LiquidGlassBorder
import com.example.ui.theme.MidnightSky
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite

@Composable
fun AllAppsModal(
    apps: List<AppItem>,
    iconSizeScale: Float,
    ringStyle: IconRingStyle,
    onLaunchApp: (AppItem) -> Unit,
    onEditAppIcon: (AppItem) -> Unit,
    onOpenSearch: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)
    val diameter = (66f * iconSizeScale).dp.coerceIn(50.dp, 88.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.60f))
            .clickable(onClick = onClose)
            .padding(20.dp),
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(32.dp),
            containerColor = Color(0xD20C1528),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .heightIn(max = 560.dp)
                .clickable(enabled = false) {}
                .testTag("all_apps_modal"),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.action_all_apps),
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite,
                        )
                        Text(
                            text = "${apps.size} ứng dụng • Nhấn giữ để chỉnh sửa icon tròn",
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftWhite.copy(alpha = 0.72f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassCircleButton(
                            icon = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.action_search),
                            onClick = onOpenSearch,
                        )
                        GlassCircleButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            onClick = onClose,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                if (apps.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.empty_apps_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = SoftWhite,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = diameter + 26.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        contentPadding = PaddingValues(bottom = 8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(apps, key = { it.packageName }) { app ->
                            CircularAppTile(
                                app = app,
                                iconDiameter = diameter,
                                ringStyle = ringStyle,
                                showLabel = true,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onEditAppIcon(app) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchModal(
    apps: List<AppItem>,
    query: String,
    recentSearches: List<String>,
    ringStyle: IconRingStyle,
    onQueryChange: (String) -> Unit,
    onVoiceSearch: () -> Unit,
    onSearchWeb: (String) -> Unit,
    onRecordSearch: (String) -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onEditAppIcon: (AppItem) -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    val results = remember(query, apps) {
        if (query.isBlank()) apps
        else apps.filter {
            it.displayLabel.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(onClick = onClose)
            .padding(20.dp),
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(32.dp),
            containerColor = Color(0xD80B1427),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .heightIn(max = 520.dp)
                .clickable(enabled = false) {}
                .testTag("search_modal"),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        placeholder = { Text(stringResource(R.string.search_placeholder)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = GlacierCyan)
                        },
                        singleLine = true,
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = GlacierCyan,
                            unfocusedBorderColor = LiquidGlassBorder,
                            focusedPlaceholderColor = SoftWhite.copy(alpha = 0.6f),
                            unfocusedPlaceholderColor = SoftWhite.copy(alpha = 0.6f),
                        ),
                        modifier = Modifier.weight(1f).testTag("search_query_input"),
                    )
                    GlassCircleButton(
                        icon = Icons.Rounded.Mic,
                        contentDescription = stringResource(R.string.action_voice_search),
                        tint = GlacierCyan,
                        highlighted = true,
                        onClick = onVoiceSearch,
                        modifier = Modifier.testTag("search_voice_button"),
                    )
                    GlassCircleButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        onClick = onClose,
                    )
                }

                if (recentSearches.isNotEmpty() && query.isBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recentSearches) { recent ->
                            SuggestionChip(
                                onClick = { onQueryChange(recent) },
                                label = { Text(recent, color = PureWhite) },
                                icon = {
                                    Icon(
                                        Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = GlacierCyan,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                if (results.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.search_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = SoftWhite,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (query.isNotBlank()) {
                                Button(
                                    onClick = {
                                        onRecordSearch(query)
                                        onSearchWeb(query)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GlacierCyan,
                                        contentColor = MidnightSky,
                                    ),
                                    modifier = Modifier.testTag("search_google_web_button"),
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.action_google_web_search))
                                }
                            } else {
                                Button(
                                    onClick = onOpenSettings,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GlacierCyan,
                                        contentColor = MidnightSky,
                                    ),
                                ) {
                                    Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.action_settings))
                                }
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 86.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(results, key = { it.packageName }) { app ->
                            CircularAppTile(
                                app = app,
                                iconDiameter = 60.dp,
                                ringStyle = ringStyle,
                                showLabel = true,
                                onClick = {
                                    if (query.isNotBlank()) onRecordSearch(query)
                                    onLaunchApp(app)
                                },
                                onLongClick = { onEditAppIcon(app) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ControlCenterModal(
    state: LauncherUiState,
    onCleanMemory: () -> Unit,
    onSelectScene: (LauncherScene) -> Unit,
    onSelectMode: (AppearanceMode) -> Unit,
    onSelectRingStyle: (IconRingStyle) -> Unit,
    onOpenSystemSetting: (String) -> Unit,
    onVoiceSearch: () -> Unit,
    onOpenScreensaver: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(onClick = onClose)
            .padding(20.dp),
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(32.dp),
            containerColor = Color(0xD40A1324),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .clickable(enabled = false) {}
                .testTag("control_center_modal"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.action_control_center),
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                    )
                    GlassCircleButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        onClick = onClose,
                        size = 40.dp,
                    )
                }

                // Circular RAM cleanup banner
                LiquidGlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onCleanMemory),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(54.dp)) {
                                CircularGaugeRing(
                                    percent = state.telemetry.ramPercent,
                                    strokeWidth = 6.dp,
                                    activeColor = if (state.telemetry.ramPercent > 80) AmberGlow else GlacierCyan,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Text(
                                    text = "${state.telemetry.ramPercent}%",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite,
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.widget_ram_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                )
                                Text(
                                    text = "${state.telemetry.ramUsedMb} / ${state.telemetry.ramTotalMb} MB • ${state.telemetry.deviceModel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftWhite.copy(alpha = 0.78f),
                                )
                            }
                        }
                        Icon(
                            Icons.Rounded.CleaningServices,
                            contentDescription = stringResource(R.string.action_clean_ram),
                            tint = EmeraldSoft,
                        )
                    }
                }

                // Quick Circular System Toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ControlCircleAction(
                        icon = Icons.Rounded.Wifi,
                        label = "Wi-Fi",
                        tint = if (state.telemetry.isNetworkConnected) EmeraldSoft else PureWhite,
                        onClick = { onOpenSystemSetting(Settings.ACTION_WIFI_SETTINGS) },
                    )
                    ControlCircleAction(
                        icon = Icons.Rounded.Bluetooth,
                        label = "Bluetooth",
                        tint = GlacierCyan,
                        onClick = { onOpenSystemSetting(Settings.ACTION_BLUETOOTH_SETTINGS) },
                    )
                    ControlCircleAction(
                        icon = Icons.Rounded.Brightness6,
                        label = "Hiển thị",
                        tint = AmberGlow,
                        onClick = { onOpenSystemSetting(Settings.ACTION_DISPLAY_SETTINGS) },
                    )
                    ControlCircleAction(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        label = "Âm thanh",
                        tint = PureWhite,
                        onClick = { onOpenSystemSetting(Settings.ACTION_SOUND_SETTINGS) },
                    )
                    ControlCircleAction(
                        icon = Icons.Rounded.Mic,
                        label = "Giọng nói",
                        tint = GlacierCyan,
                        onClick = onVoiceSearch,
                    )
                }

                // Scene Selector
                Text(
                    text = "Hình nền cảnh",
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftWhite,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LauncherScene.entries.filter { it != LauncherScene.CUSTOM }) { scene ->
                        val selected = state.settings.scene == scene
                        PillChoiceChip(
                            text = stringResource(scene.labelRes),
                            selected = selected,
                            onClick = { onSelectScene(scene) },
                        )
                    }
                }

                // Ring Style Quick Selector
                Text(
                    text = "Viền icon hình tròn",
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftWhite,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconRingStyle.entries.forEach { style ->
                        PillChoiceChip(
                            text = stringResource(style.labelRes),
                            selected = state.settings.ringStyle == style,
                            onClick = { onSelectRingStyle(style) },
                        )
                    }
                }

                // Bottom Utility Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val nextMode = if (state.settings.appearanceMode == AppearanceMode.NIGHT_SCENES) {
                        AppearanceMode.CLASSIC
                    } else AppearanceMode.NIGHT_SCENES
                    PillChoiceChip(
                        text = "Chế độ: ${stringResource(state.settings.appearanceMode.labelRes)}",
                        icon = Icons.Rounded.GridView,
                        selected = false,
                        onClick = { onSelectMode(nextMode) },
                        modifier = Modifier.weight(1f),
                    )
                    PillChoiceChip(
                        text = "Màn hình chờ",
                        icon = Icons.Rounded.Bedtime,
                        selected = false,
                        onClick = onOpenScreensaver,
                        modifier = Modifier.weight(1f),
                    )
                }

                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlacierCyan,
                        contentColor = MidnightSky,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.settings_title))
                }
            }
        }
    }
}

@Composable
private fun ControlCircleAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GlassCircleButton(
            icon = icon,
            contentDescription = label,
            tint = tint,
            size = 52.dp,
            onClick = onClick,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SoftWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PillChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val bg = when {
        selected -> GlacierCyan
        focused -> PureWhite
        else -> Color.White.copy(alpha = 0.12f)
    }
    val fg = if (selected || focused) MidnightSky else PureWhite

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .background(bg)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused || selected) PureWhite else LiquidGlassBorder,
                shape = CircleShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun NotesModal(
    initialNotes: String,
    onSave: (String) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)
    var text by remember(initialNotes) { mutableStateOf(initialNotes) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(onClick = onClose)
            .padding(20.dp),
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(28.dp),
            containerColor = Color(0xDA0B1427),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .clickable(enabled = false) {},
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.widget_notes_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(stringResource(R.string.notes_hint)) },
                    minLines = 4,
                    maxLines = 8,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedBorderColor = GlacierCyan,
                        unfocusedBorderColor = LiquidGlassBorder,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = {
                            onSave(text.trim())
                            onClose()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlacierCyan,
                            contentColor = MidnightSky,
                        ),
                    ) {
                        Text(stringResource(R.string.action_save))
                    }
                }
            }
        }
    }
}

@Composable
fun ScreensaverOverlay(
    state: LauncherUiState,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onDismiss)
            .focusable(),
    ) {
        SceneBackdrop(
            scene = state.settings.scene,
            customWallpaperPath = state.settings.customWallpaperPath,
            scrimAlpha = 0.45f,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = state.currentTimeText,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 96.sp, lineHeight = 98.sp),
                color = PureWhite.copy(alpha = 0.90f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = state.currentDateText,
                style = MaterialTheme.typography.titleLarge,
                color = SoftWhite,
            )
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = stringResource(R.string.screensaver_hint),
                style = MaterialTheme.typography.labelMedium,
                color = PureWhite.copy(alpha = 0.55f),
            )
        }
    }
}
