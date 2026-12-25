package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppItem
import com.example.model.CustomIconConfig
import com.example.model.IconRingStyle
import com.example.ui.components.CircularIconVisual
import com.example.ui.components.GlassCircleButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.GlacierCyan
import com.example.ui.theme.IconPaletteColors
import com.example.ui.theme.LiquidGlassBorder
import com.example.ui.theme.MidnightSky
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftWhite
import java.util.Locale

@Composable
fun IconEditorModal(
    app: AppItem,
    ringStyle: IconRingStyle,
    onPickCustomPhoto: () -> Unit,
    onMoveOrder: (Int) -> Unit,
    onHideApp: () -> Unit,
    onReset: () -> Unit,
    onSave: (newLabel: String, newConfig: CustomIconConfig, inDock: Boolean) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    var label by remember(app.packageName, app.displayLabel) { mutableStateOf(app.displayLabel) }
    var selectedColor by remember(app.packageName, app.customIcon.backgroundColorArgb) {
        mutableStateOf(app.customIcon.backgroundColorArgb)
    }
    var zoom by remember(app.packageName, app.customIcon.zoomScale) {
        mutableFloatStateOf(app.customIcon.zoomScale)
    }
    var inDock by remember(app.packageName, app.inDock) { mutableStateOf(app.inDock) }

    val previewConfig = CustomIconConfig(
        backgroundColorArgb = selectedColor,
        zoomScale = zoom,
        customImagePath = app.customIcon.customImagePath,
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(onClick = onClose)
            .padding(18.dp),
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(30.dp),
            containerColor = Color(0xD60C162A),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .clickable(enabled = false) {}
                .testTag("icon_editor_modal"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.action_edit_icon),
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

                // Live Circular Icon Preview + Quick Move Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    GlassCircleButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Di chuyển sang trái",
                        onClick = { onMoveOrder(-1) },
                    )
                    Spacer(modifier = Modifier.width(22.dp))
                    CircularIconVisual(
                        app = app,
                        customConfig = previewConfig,
                        diameter = 96.dp,
                        ringStyle = ringStyle,
                        isFocused = true,
                    )
                    Spacer(modifier = Modifier.width(22.dp))
                    GlassCircleButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Di chuyển sang phải",
                        onClick = { onMoveOrder(1) },
                    )
                }

                // Custom Label Input
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Tên hiển thị") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedBorderColor = GlacierCyan,
                        unfocusedBorderColor = LiquidGlassBorder,
                        focusedLabelColor = GlacierCyan,
                        unfocusedLabelColor = SoftWhite,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("icon_editor_label_input"),
                )

                // 14-color palette for circular icon background
                Text(
                    text = "Màu nền hình tròn",
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftWhite,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    // Auto-sampled dominant color option
                    val autoColor = Color(app.dominantColorArgb.toInt())
                    ColorSwatchCircle(
                        color = autoColor,
                        selected = selectedColor == null,
                        isAuto = true,
                        onClick = { selectedColor = null },
                    )
                    IconPaletteColors.forEach { color ->
                        val argb = color.toArgb().toLong() and 0xFFFFFFFFL
                        ColorSwatchCircle(
                            color = color,
                            selected = selectedColor == argb,
                            onClick = { selectedColor = argb },
                        )
                    }
                }

                // Zoom Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Độ phóng to trong vòng tròn",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftWhite,
                    )
                    Text(
                        text = String.format(Locale.getDefault(), "%.2fx", zoom),
                        style = MaterialTheme.typography.labelLarge,
                        color = GlacierCyan,
                    )
                }
                Slider(
                    value = zoom,
                    onValueChange = { zoom = it },
                    valueRange = 0.7f..1.6f,
                    colors = SliderDefaults.colors(
                        thumbColor = PureWhite,
                        activeTrackColor = GlacierCyan,
                        inactiveTrackColor = PureWhite.copy(alpha = 0.22f),
                    ),
                    modifier = Modifier.testTag("icon_editor_zoom_slider"),
                )

                // Dock Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Hiển thị trên thanh Dock",
                        style = MaterialTheme.typography.bodyLarge,
                        color = PureWhite,
                    )
                    Switch(checked = inDock, onCheckedChange = { inDock = it })
                }

                // Custom photo picker & Hide app
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onPickCustomPhoto,
                        modifier = Modifier.weight(1f).testTag("icon_editor_pick_photo_button"),
                    ) {
                        Icon(
                            Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Đổi ảnh", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onHideApp,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralSoft),
                        modifier = Modifier.weight(1f).testTag("icon_editor_hide_button"),
                    ) {
                        Icon(
                            Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_hide), maxLines = 1)
                    }
                }

                // Bottom Save / Reset actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onReset) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Gốc")
                    }
                    Button(
                        onClick = { onSave(label, previewConfig, inDock) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlacierCyan,
                            contentColor = MidnightSky,
                        ),
                        modifier = Modifier.testTag("icon_editor_save_button"),
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_save))
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchCircle(
    color: Color,
    selected: Boolean,
    isAuto: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(38.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 3.dp else 1.2.dp,
                color = if (selected) PureWhite else PureWhite.copy(alpha = 0.35f),
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = if (isAuto) "Tự động" else "Đã chọn",
                tint = if (color == Color(0xFFF8FAFC)) MidnightSky else PureWhite,
                modifier = Modifier.size(18.dp),
            )
        } else if (isAuto) {
            Text(
                text = "A",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
            )
        }
    }
}
