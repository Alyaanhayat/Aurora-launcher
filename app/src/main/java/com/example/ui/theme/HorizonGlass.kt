package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalHorizonUiEnabled = staticCompositionLocalOf { false }

private fun ColorScheme.isDarkHorizonSurface(): Boolean = background.luminance() < 0.5f

fun horizonTranslucentSurfaceColor(
    colorScheme: ColorScheme,
    alphaScale: Float = 1f,
    isHighlighted: Boolean = false
): Color {
    val isDark = colorScheme.isDarkHorizonSurface()
    val base = if (isDark) {
        if (isHighlighted) {
            lerp(colorScheme.surface, colorScheme.primary, 0.22f)
        } else {
            lerp(colorScheme.surface, Color.White, 0.06f)
        }
    } else {
        if (isHighlighted) {
            lerp(Color.White, colorScheme.primaryContainer, 0.45f)
        } else {
            lerp(Color.White, colorScheme.surface, 0.22f)
        }
    }
    val rawAlpha = if (isDark) 0.62f * alphaScale else 0.72f * alphaScale
    return base.copy(alpha = rawAlpha.coerceIn(0.20f, 0.86f))
}

fun horizonTranslucentInnerColor(colorScheme: ColorScheme): Color {
    val isDark = colorScheme.isDarkHorizonSurface()
    return if (isDark) {
        Color.White.copy(alpha = 0.09f)
    } else {
        Color.White.copy(alpha = 0.46f)
    }
}

fun horizonTranslucentBackdropColor(
    colorScheme: ColorScheme,
    isSidePane: Boolean = false
): Color {
    val isDark = colorScheme.isDarkHorizonSurface()
    return if (isDark) {
        colorScheme.background.copy(alpha = if (isSidePane) 0.62f else 0.50f)
    } else {
        lerp(Color.White, colorScheme.background, 0.35f)
            .copy(alpha = if (isSidePane) 0.72f else 0.60f)
    }
}

fun horizonTranslucentButtonColor(
    colorScheme: ColorScheme,
    emphasized: Boolean = false
): Color {
    val isDark = colorScheme.isDarkHorizonSurface()
    return if (isDark) {
        if (emphasized) {
            lerp(colorScheme.primary, colorScheme.surface, 0.25f).copy(alpha = 0.44f)
        } else {
            lerp(colorScheme.surface, Color.White, 0.08f).copy(alpha = 0.32f)
        }
    } else {
        if (emphasized) {
            lerp(colorScheme.primary, Color.White, 0.35f).copy(alpha = 0.36f)
        } else {
            Color.White.copy(alpha = 0.54f)
        }
    }
}

fun horizonTranslucentBorderColor(
    colorScheme: ColorScheme,
    isHighlighted: Boolean = false
): Color {
    val isDark = colorScheme.isDarkHorizonSurface()
    return if (isDark) {
        if (isHighlighted) {
            lerp(colorScheme.primary, Color.White, 0.35f).copy(alpha = 0.52f)
        } else {
            Color.White.copy(alpha = 0.18f)
        }
    } else {
        if (isHighlighted) {
            colorScheme.primary.copy(alpha = 0.48f)
        } else {
            colorScheme.outline.copy(alpha = 0.24f)
        }
    }
}

fun horizonModalContainerColor(colorScheme: ColorScheme): Color {
    val isDark = colorScheme.isDarkHorizonSurface()
    return if (isDark) {
        lerp(colorScheme.surface, Color.Black, 0.12f).copy(alpha = 0.88f)
    } else {
        Color.White.copy(alpha = 0.92f)
    }
}

fun horizonGlassIconTileColor(
    colorScheme: ColorScheme,
    accentColor: Color
): Color {
    val isDark = colorScheme.isDarkHorizonSurface()
    val tinted = lerp(accentColor, colorScheme.surface, if (isDark) 0.22f else 0.14f)
    return tinted.copy(alpha = if (isDark) 0.62f else 0.72f)
}

fun horizonGlassIconBorderColor(
    colorScheme: ColorScheme,
    isHighlighted: Boolean = false
): Color = horizonTranslucentBorderColor(colorScheme, isHighlighted = isHighlighted)

fun horizonFrostedSurfaceBrush(colorScheme: ColorScheme, alphaScale: Float = 1f): Brush =
    SolidColor(horizonTranslucentSurfaceColor(colorScheme, alphaScale = alphaScale))

fun horizonFrostedBackdropBrush(colorScheme: ColorScheme, isSidePane: Boolean = false): Brush =
    SolidColor(horizonTranslucentBackdropColor(colorScheme, isSidePane = isSidePane))

fun horizonFrostedButtonBrush(colorScheme: ColorScheme, emphasized: Boolean = false): Brush =
    SolidColor(horizonTranslucentButtonColor(colorScheme, emphasized = emphasized))

fun horizonGlassBorderBrush(colorScheme: ColorScheme, isHighlighted: Boolean = false): Brush =
    SolidColor(horizonTranslucentBorderColor(colorScheme, isHighlighted = isHighlighted))

/**
 * Flat opaque screen background for Horizon UI screens (Settings & Crash Assistant)
 * with no light-bloom effects and no bleed-through from the home screen.
 */
@Composable
fun Modifier.horizonScreenBackground(): Modifier {
    val scheme = MaterialTheme.colorScheme
    val isHorizon = LocalHorizonUiEnabled.current
    if (!isHorizon) {
        return this.background(scheme.background)
    }
    val isDark = scheme.isDarkHorizonSurface()
    val flatColor = if (isDark) {
        lerp(scheme.background, scheme.surfaceVariant, 0.16f)
    } else {
        lerp(scheme.background, scheme.primaryContainer, 0.10f)
    }
    return this.background(flatColor)
}

@Composable
fun Modifier.horizonGlassSurface(
    shape: Shape = RoundedCornerShape(24.dp),
    alphaScale: Float = 1f,
    borderWidth: Dp = 1.dp,
    isHighlighted: Boolean = false
): Modifier {
    val scheme = MaterialTheme.colorScheme
    return this
        .clip(shape)
        .background(
            horizonTranslucentSurfaceColor(
                colorScheme = scheme,
                alphaScale = alphaScale,
                isHighlighted = isHighlighted
            )
        )
        .border(
            width = borderWidth,
            color = horizonTranslucentBorderColor(scheme, isHighlighted = isHighlighted),
            shape = shape
        )
}

@Composable
fun Modifier.horizonGlassButton(
    shape: Shape = RoundedCornerShape(16.dp),
    emphasized: Boolean = false,
    borderWidth: Dp = 1.dp
): Modifier {
    val scheme = MaterialTheme.colorScheme
    return this
        .clip(shape)
        .background(horizonTranslucentButtonColor(scheme, emphasized = emphasized))
        .border(
            width = borderWidth,
            color = horizonTranslucentBorderColor(scheme, isHighlighted = emphasized),
            shape = shape
        )
}

@Composable
fun horizonGlassButtonColors(emphasized: Boolean = true): ButtonColors {
    val scheme = MaterialTheme.colorScheme
    return if (LocalHorizonUiEnabled.current) {
        val isDark = scheme.isDarkHorizonSurface()
        val container = horizonTranslucentButtonColor(scheme, emphasized = emphasized)
        val content = if (isDark) Color.White else scheme.onSurface
        ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container.copy(alpha = 0.20f),
            disabledContentColor = content.copy(alpha = 0.45f)
        )
    } else {
        if (emphasized) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors()
    }
}

@Composable
fun horizonGlassButtonBorder(emphasized: Boolean = true): BorderStroke? {
    if (!LocalHorizonUiEnabled.current) return null
    return BorderStroke(
        width = 1.dp,
        color = horizonTranslucentBorderColor(MaterialTheme.colorScheme, isHighlighted = emphasized)
    )
}

@Composable
fun horizonGlassChipColors(): SelectableChipColors {
    val scheme = MaterialTheme.colorScheme
    return if (LocalHorizonUiEnabled.current) {
        val isDark = scheme.isDarkHorizonSurface()
        FilterChipDefaults.filterChipColors(
            selectedContainerColor = horizonTranslucentButtonColor(scheme, emphasized = true),
            selectedLabelColor = if (isDark) Color.White else scheme.onSurface,
            selectedLeadingIconColor = if (isDark) Color.White else scheme.onSurface,
            containerColor = horizonTranslucentSurfaceColor(scheme, alphaScale = 0.85f),
            labelColor = scheme.onSurface,
            iconColor = scheme.onSurfaceVariant
        )
    } else {
        FilterChipDefaults.filterChipColors()
    }
}

@Composable
fun horizonGlassChipBorder(selected: Boolean): BorderStroke? {
    if (!LocalHorizonUiEnabled.current) return null
    return BorderStroke(
        width = 1.dp,
        color = horizonTranslucentBorderColor(MaterialTheme.colorScheme, isHighlighted = selected)
    )
}
