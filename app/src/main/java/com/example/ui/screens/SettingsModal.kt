package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppearanceMode
import com.example.model.ClockStyle
import com.example.model.IconRingStyle
import com.example.model.LauncherScene
import com.example.model.LauncherUiState
import com.example.ui.components.CircularIconVisual
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.GlacierCyan
import com.example.ui.theme.LiquidGlassBorderSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite
import kotlin.math.roundToInt

@Composable
fun SettingsModal(
    state: LauncherUiState,
    onSelectMode: (AppearanceMode) -> Unit,
    onSelectScene: (LauncherScene) -> Unit,
    onPickWallpaper: () -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onChangeIconScale: (Float) -> Unit,
    onChangeDockRows: (Int) -> Unit,
    onSelectRingStyle: (IconRingStyle) -> Unit,
    onToggleWidgets: (Boolean) -> Unit,
    onToggleLabels: (Boolean) -> Unit,
    onToggleSearch: (Boolean) -> Unit,
    onUnhideApp: (String) -> Unit,
    onResetAll: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)
    val settings = state.settings
    val sampleApp = state.visibleApps.firstOrNull()

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(onClick = onClose)
            .padding(18.dp),
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(32.dp),
            containerColor = Color(0xDA0A1324),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .heightIn(max = 620.dp)
                .clickable(enabled = false) {}
                .testTag("settings_modal"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )
                    GlassCircleButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        onClick = onClose,
                        size = 40.dp,
                    )
                }

                // Section 1: Circular Icons & Dock
                SectionHeader(stringResource(R.string.settings_icons))

                if (sampleApp != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(12.dp),
                    ) {
                        CircularIconVisual(
                            app = sampleApp,
                            customConfig = sampleApp.customIcon,
                            diameter = (62f * settings.iconSizeScale).dp.coerceIn(48.dp, 82.dp),
                            ringStyle = settings.ringStyle,
                            isFocused = false,
                        )
                        Column {
                            Text(
                                text = "Xem trước icon hình tròn",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                            )
                            Text(
                                text = "Kích thước ${(settings.iconSizeScale * 100).roundToInt()}% • Viền ${stringResource(settings.ringStyle.labelRes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftWhite.copy(alpha = 0.78f),
                            )
                        }
                    }
                }

                // Ring style pills
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconRingStyle.entries.forEach { style ->
                        PillChoiceChip(
                            text = stringResource(style.labelRes),
                            selected = settings.ringStyle == style,
                            onClick = { onSelectRingStyle(style) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Icon size slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Kích thước icon tròn", style = MaterialTheme.typography.bodyLarge, color = PureWhite)
                    Text("${(settings.iconSizeScale * 100).roundToInt()}%", color = GlacierCyan)
                }
                Slider(
                    value = settings.iconSizeScale,
                    onValueChange = onChangeIconScale,
                    valueRange = 0.75f..1.30f,
                    colors = SliderDefaults.colors(
                        thumbColor = PureWhite,
                        activeTrackColor = GlacierCyan,
                        inactiveTrackColor = PureWhite.copy(alpha = 0.22f),
                    ),
                )

                // Dock rows selector
                Text("Số hàng thanh Dock (Cảnh đêm)", style = MaterialTheme.typography.bodyLarge, color = PureWhite)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..3).forEach { rows ->
                        PillChoiceChip(
                            text = "$rows hàng",
                            selected = settings.dockRows == rows,
                            onClick = { onChangeDockRows(rows) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                SettingsToggleRow(
                    title = "Hiển thị tên dưới icon tròn",
                    checked = settings.showAppLabels,
                    onCheckedChange = onToggleLabels,
                )
                SettingsToggleRow(
                    title = "Hiển thị thanh tiện ích (RAM, mạng, ghi chú)",
                    checked = settings.showDashboardWidgets,
                    onCheckedChange = onToggleWidgets,
                )
                SettingsToggleRow(
                    title = "Nút tìm kiếm nhanh góc trên",
                    checked = settings.showSearchButton,
                    onCheckedChange = onToggleSearch,
                )

                HorizontalDivider(color = LiquidGlassBorderSubtle)

                // Section 2: Appearance & Wallpaper
                SectionHeader(stringResource(R.string.settings_appearance))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppearanceMode.entries.forEach { mode ->
                        PillChoiceChip(
                            text = stringResource(mode.labelRes),
                            selected = settings.appearanceMode == mode,
                            onClick = { onSelectMode(mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClockStyle.entries.forEach { style ->
                        PillChoiceChip(
                            text = style.label,
                            selected = settings.clockStyle == style,
                            onClick = { onSelectClockStyle(style) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LauncherScene.entries.filter { it != LauncherScene.CUSTOM }) { scene ->
                        PillChoiceChip(
                            text = stringResource(scene.labelRes),
                            selected = settings.scene == scene,
                            onClick = { onSelectScene(scene) },
                        )
                    }
                }

                OutlinedButton(
                    onClick = onPickWallpaper,
                    modifier = Modifier.fillMaxWidth().testTag("settings_pick_wallpaper_button"),
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_pick_wallpaper))
                }

                HorizontalDivider(color = LiquidGlassBorderSubtle)

                // Section 3: Hidden Apps
                SectionHeader(stringResource(R.string.settings_hidden))
                if (state.hiddenApps.isEmpty()) {
                    Text(
                        text = stringResource(R.string.empty_hidden_apps),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftWhite.copy(alpha = 0.72f),
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.hiddenApps.forEach { app ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .border(1.dp, LiquidGlassBorderSubtle, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    CircularIconVisual(
                                        app = app,
                                        customConfig = app.customIcon,
                                        diameter = 38.dp,
                                        ringStyle = settings.ringStyle,
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = app.displayLabel,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                TextButton(onClick = { onUnhideApp(app.packageName) }) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.action_unhide))
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = LiquidGlassBorderSubtle)

                // Section 4: About & Compliance
                SectionHeader(stringResource(R.string.settings_about))
                Text(
                    text = "tvOS Launcher — Phiên bản biểu tượng hình tròn, chỉ hỗ trợ duy nhất ngôn ngữ Tiếng Việt.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftWhite.copy(alpha = 0.85f),
                )
                Text(
                    text = "Sử dụng trình chọn ảnh hệ thống và truy vấn ứng dụng chuẩn, không yêu cầu quyền Trợ năng, Cài đặt gói, Đọc thông báo hay Bộ nhớ mở rộng.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftWhite.copy(alpha = 0.65f),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = onResetAll,
                        colors = ButtonDefaults.textButtonColors(contentColor = CoralSoft),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_reset))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = GlacierCyan,
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = PureWhite,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
