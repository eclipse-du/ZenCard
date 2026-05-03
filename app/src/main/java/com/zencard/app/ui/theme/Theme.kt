package com.zencard.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Sage,
    onPrimary = Color.White,
    primaryContainer = SageLight,
    secondary = WarmGold,
    onSecondary = Charcoal,
    tertiary = MutedCoral,
    background = Oatmeal,
    surface = Clay,
    surfaceVariant = SurfaceDark,
    onBackground = Charcoal,
    onSurface = Charcoal,
    onSurfaceVariant = Stone,
    outline = Stone,
    error = CoralDark,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SageLight,
    onPrimary = DarkSlate,
    primaryContainer = Sage,
    secondary = WarmGold,
    onSecondary = DarkSlate,
    tertiary = MutedCoral,
    background = DarkSlate,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceLight,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkTextSecondary,
    error = MutedCoral,
    onError = DarkSlate
)

@Composable
fun ZenCardTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZenTypography,
        content = content
    )
}

// ========== Neumorphic Modifier Extensions ==========

fun Modifier.neumorphicRaised(
    lightShadow: Color = ShadowLight,
    darkShadow: Color = ShadowDark,
    cornerRadius: Dp = 32.dp,
    shadowOffset: Dp = 8.dp,
    shadowBlur: Dp = 16.dp
): Modifier = this.then(
    Modifier.drawBehind {
        drawIntoCanvas { canvas ->
            val paint = Paint()
            val frameworkPaint = paint.asFrameworkPaint()

            // Dark shadow (bottom-right)
            frameworkPaint.color = darkShadow.toArgb()
            frameworkPaint.setShadowLayer(
                shadowBlur.toPx(),
                shadowOffset.toPx(),
                shadowOffset.toPx(),
                darkShadow.toArgb()
            )
            canvas.drawRoundRect(
                0f, 0f, size.width, size.height,
                cornerRadius.toPx(), cornerRadius.toPx(), paint
            )

            // Light shadow (top-left)
            frameworkPaint.color = lightShadow.toArgb()
            frameworkPaint.setShadowLayer(
                shadowBlur.toPx(),
                -shadowOffset.toPx(),
                -shadowOffset.toPx(),
                lightShadow.toArgb()
            )
            canvas.drawRoundRect(
                0f, 0f, size.width, size.height,
                cornerRadius.toPx(), cornerRadius.toPx(), paint
            )
        }
    }
)

fun Modifier.neumorphicPressed(
    lightShadow: Color = ShadowLight,
    darkShadow: Color = ShadowDark,
    cornerRadius: Dp = 32.dp,
    shadowOffset: Dp = 6.dp,
    shadowBlur: Dp = 12.dp
): Modifier = this.then(
    Modifier.drawBehind {
        drawIntoCanvas { canvas ->
            val paint = Paint()
            val frameworkPaint = paint.asFrameworkPaint()

            // Inset dark shadow (top-left)
            frameworkPaint.color = darkShadow.toArgb()
            frameworkPaint.setShadowLayer(
                shadowBlur.toPx(),
                shadowOffset.toPx(),
                shadowOffset.toPx(),
                darkShadow.toArgb()
            )
            canvas.drawRoundRect(
                0f, 0f, size.width, size.height,
                cornerRadius.toPx(), cornerRadius.toPx(), paint
            )
        }
    }
)
