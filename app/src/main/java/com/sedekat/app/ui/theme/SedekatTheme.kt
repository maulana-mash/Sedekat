package com.sedekat.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.sedekat.app.R
import com.sedekat.app.data.ThemeMode
import com.sedekat.app.data.ThemePalette

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
)

@Immutable
data class SedekatTokens(
    val background: Color,
    val surface: Color,
    val surfaceSoft: Color,
    val surfaceElevated: Color,
    val primary: Color,
    val onPrimary: Color,
    val primarySoft: Color,
    val onPrimarySoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val divider: Color,
    val statusLive: Color,
    val statusLiveSoft: Color,
    val statusWarn: Color,
    val statusWarnSoft: Color,
    val statusDanger: Color,
    val isDark: Boolean
)

private val WarmLightTokens = SedekatTokens(
    background = Color(0xFFFAF7F4),
    surface = Color(0xFFFFFFFF),
    surfaceSoft = Color(0xFFF2ECE6),
    surfaceElevated = Color(0xFFFFFCF9),
    primary = Color(0xFFD2532C),
    onPrimary = Color(0xFFFFFFFF),
    primarySoft = Color(0xFFFCEAE3),
    onPrimarySoft = Color(0xFF8C2F13),
    textPrimary = Color(0xFF1E1916),
    textSecondary = Color(0xFF6B5F57),
    textMuted = Color(0xFF978B82),
    divider = Color(0xFFEBE3DC),
    statusLive = Color(0xFF15803D),
    statusLiveSoft = Color(0xFFDCFCE7),
    statusWarn = Color(0xFFB45309),
    statusWarnSoft = Color(0xFFFEF3C7),
    statusDanger = Color(0xFFDC2626),
    isDark = false
)

private val WarmDarkTokens = SedekatTokens(
    background = Color(0xFF141110),
    surface = Color(0xFF1E1A18),
    surfaceSoft = Color(0xFF2A2421),
    surfaceElevated = Color(0xFF25201D),
    primary = Color(0xFFEA724B),
    onPrimary = Color(0xFF1F0C06),
    primarySoft = Color(0xFF3A2017),
    onPrimarySoft = Color(0xFFFAD0C0),
    textPrimary = Color(0xFFF8F4F0),
    textSecondary = Color(0xFFB7AAA1),
    textMuted = Color(0xFF847870),
    divider = Color(0xFF312A26),
    statusLive = Color(0xFF4ADE80),
    statusLiveSoft = Color(0xFF12301E),
    statusWarn = Color(0xFFFBBF24),
    statusWarnSoft = Color(0xFF36270B),
    statusDanger = Color(0xFFF87171),
    isDark = true
)

private val CalmLightTokens = SedekatTokens(
    background = Color(0xFFF5F8F7),
    surface = Color(0xFFFFFFFF),
    surfaceSoft = Color(0xFFE9F0EE),
    surfaceElevated = Color(0xFFFAFCFB),
    primary = Color(0xFF0F766E),
    onPrimary = Color(0xFFFFFFFF),
    primarySoft = Color(0xFFD9F2EE),
    onPrimarySoft = Color(0xFF0A4D48),
    textPrimary = Color(0xFF111C1B),
    textSecondary = Color(0xFF536664),
    textMuted = Color(0xFF809491),
    divider = Color(0xFFDFE8E6),
    statusLive = Color(0xFF15803D),
    statusLiveSoft = Color(0xFFDCFCE7),
    statusWarn = Color(0xFFB45309),
    statusWarnSoft = Color(0xFFFEF3C7),
    statusDanger = Color(0xFFDC2626),
    isDark = false
)

private val CalmDarkTokens = SedekatTokens(
    background = Color(0xFF0E1413),
    surface = Color(0xFF161F1E),
    surfaceSoft = Color(0xFF202D2B),
    surfaceElevated = Color(0xFF1B2624),
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF062522),
    primarySoft = Color(0xFF123531),
    onPrimarySoft = Color(0xFFB8F5EC),
    textPrimary = Color(0xFFF1F7F6),
    textSecondary = Color(0xFF9EB3B0),
    textMuted = Color(0xFF6F8481),
    divider = Color(0xFF253432),
    statusLive = Color(0xFF4ADE80),
    statusLiveSoft = Color(0xFF12301E),
    statusWarn = Color(0xFFFBBF24),
    statusWarnSoft = Color(0xFF36270B),
    statusDanger = Color(0xFFF87171),
    isDark = true
)

val LocalSedekatTokens = staticCompositionLocalOf { WarmLightTokens }

object SedekatTheme {
    val tokens: SedekatTokens
        @Composable
        get() = LocalSedekatTokens.current
}

private val SedekatTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontSize = 23.sp,
        lineHeight = 29.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.25).sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.1).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum"
    )
)

@Composable
fun SedekatAppTheme(
    palette: ThemePalette,
    mode: ThemeMode,
    content: @Composable () -> Unit
) {
    val darkTheme = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val tokens = when (palette) {
        ThemePalette.WARM -> if (darkTheme) WarmDarkTokens else WarmLightTokens
        ThemePalette.CALM -> if (darkTheme) CalmDarkTokens else CalmLightTokens
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = tokens.primary,
            onPrimary = tokens.onPrimary,
            primaryContainer = tokens.primarySoft,
            onPrimaryContainer = tokens.onPrimarySoft,
            background = tokens.background,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceSoft,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.divider
        )
    } else {
        lightColorScheme(
            primary = tokens.primary,
            onPrimary = tokens.onPrimary,
            primaryContainer = tokens.primarySoft,
            onPrimaryContainer = tokens.onPrimarySoft,
            background = tokens.background,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceSoft,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.divider
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalSedekatTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SedekatTypography,
            content = content
        )
    }
}
