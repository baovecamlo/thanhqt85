package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.AppItem
import com.example.model.CustomIconConfig
import com.example.model.IconRingStyle
import com.example.ui.theme.LiquidGlassBorder
import com.example.ui.theme.LiquidGlassDarkFill
import com.example.ui.theme.PureWhite
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CircularAppTile(
    app: AppItem,
    iconDiameter: Dp,
    ringStyle: IconRingStyle,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.16f else 1.0f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium),
        label = "circularIconScale",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = modifier
            .widthIn(min = iconDiameter + 12.dp, max = iconDiameter + 28.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.Menu) {
                    onLongClick()
                    true
                } else {
                    false
                }
            }
            .focusable()
            .testTag("app_circle_${app.packageName}")
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 4.dp, horizontal = 2.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(iconDiameter)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(
                    elevation = if (isFocused) 18.dp else 8.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.55f),
                    spotColor = if (isFocused) PureWhite.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.6f),
                ),
        ) {
            CircularIconVisual(
                app = app,
                customConfig = app.customIcon,
                diameter = iconDiameter,
                ringStyle = ringStyle,
                isFocused = isFocused,
            )
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(7.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isFocused) PureWhite.copy(alpha = 0.92f) else Color.Transparent
                    )
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                Text(
                    text = app.displayLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isFocused) Color(0xFF0A1630) else PureWhite.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun CircularIconVisual(
    app: AppItem,
    customConfig: CustomIconConfig,
    diameter: Dp,
    ringStyle: IconRingStyle,
    isFocused: Boolean = false,
) {
    val bgColor = remember(customConfig.backgroundColorArgb, app.dominantColorArgb) {
        Color((customConfig.backgroundColorArgb ?: app.dominantColorArgb).toInt())
    }
    val zoom = customConfig.zoomScale.coerceIn(0.7f, 1.6f)
    val imageBitmap = remember(app.iconBitmap) { app.iconBitmap?.asImageBitmap() }
    val customFile = remember(customConfig.customImagePath) {
        customConfig.customImagePath?.let { File(it) }?.takeIf { it.exists() }
    }

    val borderWidth = when {
        isFocused -> 2.8.dp
        ringStyle == IconRingStyle.BRIGHT -> 2.0.dp
        ringStyle == IconRingStyle.GLASS -> 1.5.dp
        else -> 0.8.dp
    }

    val borderBrush = when {
        isFocused -> Brush.linearGradient(listOf(PureWhite, Color(0xFFD6EAFF), PureWhite))
        ringStyle == IconRingStyle.BRIGHT -> Brush.verticalGradient(
            listOf(PureWhite.copy(alpha = 0.90f), PureWhite.copy(alpha = 0.45f), PureWhite.copy(alpha = 0.82f))
        )
        ringStyle == IconRingStyle.GLASS -> Brush.verticalGradient(
            listOf(PureWhite.copy(alpha = 0.62f), PureWhite.copy(alpha = 0.14f), PureWhite.copy(alpha = 0.36f))
        )
        else -> Brush.linearGradient(listOf(PureWhite.copy(alpha = 0.22f), PureWhite.copy(alpha = 0.14f)))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(diameter)
            .clip(CircleShape)
            .background(bgColor),
    ) {
        if (customFile != null) {
            AsyncImage(
                model = customFile,
                contentDescription = app.displayLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                    },
            )
        } else if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = app.displayLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                    },
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = app.displayLabel,
                tint = PureWhite,
                modifier = Modifier.size(diameter * 0.46f),
            )
        }

        // Specular Liquid Glass dome highlight for crisp circular depth
        if (ringStyle != IconRingStyle.MINIMAL) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to PureWhite.copy(alpha = if (ringStyle == IconRingStyle.GLASS) 0.24f else 0.14f),
                            0.35f to PureWhite.copy(alpha = 0.04f),
                            0.65f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.18f),
                        )
                    )
            )
        }

        // Crisp circular border rim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(width = borderWidth, brush = borderBrush, shape = CircleShape)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CircularUtilityTile(
    label: String,
    iconDiameter: Dp,
    ringStyle: IconRingStyle,
    showLabel: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.16f else 1.0f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium),
        label = "utilityCircleScale",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .widthIn(min = iconDiameter + 12.dp, max = iconDiameter + 28.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .testTag("utility_all_apps_button")
            .combinedClickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(iconDiameter)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .background(
                    if (isFocused) PureWhite else LiquidGlassDarkFill.copy(alpha = 0.72f)
                )
                .border(
                    width = if (isFocused) 2.6.dp else if (ringStyle == IconRingStyle.BRIGHT) 1.8.dp else 1.2.dp,
                    color = if (isFocused) PureWhite else LiquidGlassBorder,
                    shape = CircleShape,
                ),
        ) {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = label,
                tint = if (isFocused) Color(0xFF0A1630) else PureWhite,
                modifier = Modifier.size(iconDiameter * 0.44f),
            )
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(7.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isFocused) PureWhite.copy(alpha = 0.92f) else Color.Transparent)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isFocused) Color(0xFF0A1630) else PureWhite.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
