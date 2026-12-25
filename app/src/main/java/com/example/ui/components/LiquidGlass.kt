package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.LauncherScene
import com.example.ui.theme.GlacierCyan
import com.example.ui.theme.IceBlue
import com.example.ui.theme.LiquidGlassBorder
import com.example.ui.theme.LiquidGlassBorderSubtle
import com.example.ui.theme.LiquidGlassDarkFill
import com.example.ui.theme.LiquidGlassFill
import com.example.ui.theme.MidnightSky
import com.example.ui.theme.PureWhite
import java.io.File

@Composable
fun SceneBackdrop(
    scene: LauncherScene,
    customWallpaperPath: String?,
    scrimAlpha: Float = 0.28f,
    modifier: Modifier = Modifier,
) {
    val isPreview = LocalInspectionMode.current
    val model: Any = when {
        scene == LauncherScene.CUSTOM && !customWallpaperPath.isNullOrBlank() && File(customWallpaperPath).exists() ->
            File(customWallpaperPath)
        scene.drawableRes != null -> scene.drawableRes
        else -> R.drawable.img_scene_night_1798197528045
    }
    val previewPainter = if (isPreview && model is Int) painterResource(model) else null

    Box(modifier = modifier.fillMaxSize().background(MidnightSky)) {
        AsyncImage(
            model = model,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = (scrimAlpha + 0.14f).coerceAtMost(0.8f)),
                            Color.Black.copy(alpha = scrimAlpha * 0.6f),
                            Color.Black.copy(alpha = (scrimAlpha + 0.26f).coerceAtMost(0.88f)),
                        )
                    )
                )
        )
    }
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    containerColor: Color = LiquidGlassDarkFill,
    borderColor: Color = LiquidGlassBorder,
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PureWhite.copy(alpha = 0.20f),
                        containerColor,
                        Color.Black.copy(alpha = 0.28f),
                    )
                )
            )
            .border(
                width = borderWidth,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        borderColor,
                        LiquidGlassBorderSubtle,
                        borderColor.copy(alpha = 0.35f),
                    )
                ),
                shape = shape,
            ),
        content = content,
    )
}

@Composable
fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color = PureWhite,
    highlighted: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.12f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "circleBtnScale",
    )
    val bg by animateColorAsState(
        targetValue = when {
            focused -> PureWhite
            highlighted -> LiquidGlassFill.copy(alpha = 0.35f)
            else -> LiquidGlassDarkFill
        },
        label = "circleBtnBg",
    )
    val iconColor by animateColorAsState(
        targetValue = if (focused) MidnightSky else tint,
        label = "circleBtnTint",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) PureWhite else LiquidGlassBorder,
                shape = CircleShape,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = androidx.compose.material3.ripple(bounded = true),
                onClick = onClick,
            ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconColor,
            modifier = Modifier.size(21.dp),
        )
    }
}

@Composable
fun CircularGaugeRing(
    percent: Int,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 5.dp,
    activeColor: Color = GlacierCyan,
    trackColor: Color = PureWhite.copy(alpha = 0.16f),
) {
    val clamped = percent.coerceIn(0, 100) / 100f
    val sweep by animateFloatAsState(
        targetValue = clamped * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "gaugeSweep",
    )
    Canvas(modifier = modifier) {
        val strokePx = strokeWidth.toPx()
        val inset = strokePx / 2f
        val arcSize = Size(size.width - strokePx, size.height - strokePx)
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
        drawArc(
            brush = Brush.sweepGradient(listOf(IceBlue, activeColor, IceBlue)),
            startAngle = -90f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
    }
}
