package com.hermes.android.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Intentional, anti-AI-slop personal assistant palette adapted from OpenMinis:
 * - Zero purple/neon gradients, zero tonal surface tint wash.
 * - Neutral grouped surfaces with explicit contrast lifts on dark OLED/500-nit Android screens
 *   (#000000 base -> #1C1C1E card -> #26262A secondary -> #2C2C30 composer -> #3A3A3F tool card).
 * - Single disciplined accent (#528AD2 light / #6A94CE dark) + warm stone FAB + semantic status dots.
 */
@Immutable
data class HermesPalette(
    val isDark: Boolean,
    val background: Color,
    val cardBg: Color,
    val secondaryBg: Color,
    val elevatedBg: Color,
    val inputBg: Color,
    val border: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val tertiaryText: Color,
    val accent: Color,
    val userBubble: Color,
    val userBubbleText: Color,
    val toolBg: Color,
    val toolCapsuleBg: Color,
    val codeBlockBg: Color,
    val codeBlockText: Color,
    val inlineCodeBg: Color,
    val inlineCodeText: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val fabAccent: Color,
    val fabText: Color,
)

val LightHermesPalette = HermesPalette(
    isDark = false,
    background = Color(0xFFF2F2F7),
    cardBg = Color(0xFFFFFFFF),
    secondaryBg = Color(0xFFE9E9EF),
    elevatedBg = Color(0xFFF7F7FA),
    inputBg = Color(0xFFFFFFFF),
    border = Color(0xFFD1D1D6),
    primaryText = Color(0xFF111317),
    secondaryText = Color(0xFF5A5F6A),
    tertiaryText = Color(0xFF8E939E),
    accent = Color(0xFF528AD2),
    userBubble = Color(0xFFE3E7EE),
    userBubbleText = Color(0xFF111317),
    toolBg = Color(0xFFF2F2F7),
    toolCapsuleBg = Color(0xFFEBEBF0),
    codeBlockBg = Color(0xFF14171D),
    codeBlockText = Color(0xFF9DE8A3),
    inlineCodeBg = Color(0xFFEDEDEF),
    inlineCodeText = Color(0xFFB35E00),
    success = Color(0xFF238A57),
    warning = Color(0xFFB76E00),
    danger = Color(0xFFC53939),
    fabAccent = Color(0xFF528AD2),
    fabText = Color(0xFFFFFFFF),
)

val DarkHermesPalette = HermesPalette(
    isDark = true,
    background = Color(0xFF000000),
    cardBg = Color(0xFF1C1C1E),
    secondaryBg = Color(0xFF26262A),
    elevatedBg = Color(0xFF2C2C30),
    inputBg = Color(0xFF26262A),
    border = Color(0xFF38383C),
    primaryText = Color(0xFFF4F5F7),
    secondaryText = Color(0xFFA0A5B1),
    tertiaryText = Color(0xFF6B707B),
    accent = Color(0xFF6A94CE),
    userBubble = Color(0xFF2F3A5C),
    userBubbleText = Color(0xFFFFFFFF),
    toolBg = Color(0xFF222226),
    toolCapsuleBg = Color(0xFF2C2C31),
    codeBlockBg = Color(0xFF16181D),
    codeBlockText = Color(0xFF8CF38C),
    inlineCodeBg = Color(0xFF34343A),
    inlineCodeText = Color(0xFFFF9F0A),
    success = Color(0xFF34B37E),
    warning = Color(0xFFE09F3E),
    danger = Color(0xFFE06060),
    fabAccent = Color(0xFF6A94CE),
    fabText = Color(0xFF0E1116),
)

val LocalHermesPalette = compositionLocalOf { DarkHermesPalette }

val HermesColors: HermesPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalHermesPalette.current

private val HermesShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val HermesTypography = Typography(
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.1).sp),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium),
)

@Composable
fun HermesTheme(
    themeMode: String = "DARK",
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode.uppercase()) {
        "LIGHT" -> false
        "SYSTEM" -> isSystemInDarkTheme()
        else -> true
    }
    val palette = if (isDark) DarkHermesPalette else LightHermesPalette
    // Every Material 3 surface role is pinned to the hand-tuned palette. Leaving them unset lets
    // Material fall back to its default purple-tinted tonal ramp, which is what tints sheets and
    // dialogs on otherwise neutral screens.
    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color.Black,
            primaryContainer = Color(0xFF23364F),
            onPrimaryContainer = Color(0xFFD8E5F8),
            secondary = palette.secondaryText,
            onSecondary = palette.background,
            secondaryContainer = Color(0xFF2F3A5C),
            onSecondaryContainer = palette.primaryText,
            tertiary = palette.warning,
            onTertiary = Color.Black,
            background = palette.background,
            onBackground = palette.primaryText,
            surface = palette.cardBg,
            onSurface = palette.primaryText,
            surfaceVariant = palette.secondaryBg,
            onSurfaceVariant = palette.secondaryText,
            surfaceTint = Color.Transparent,
            surfaceDim = Color(0xFF0A0A0B),
            surfaceBright = palette.elevatedBg,
            surfaceContainerLowest = Color(0xFF0A0A0B),
            surfaceContainerLow = palette.cardBg,
            surfaceContainer = palette.cardBg,
            surfaceContainerHigh = palette.secondaryBg,
            surfaceContainerHighest = palette.elevatedBg,
            outline = palette.border,
            outlineVariant = Color(0xFF2A2A2E),
            error = palette.danger,
            onError = Color.Black,
            errorContainer = Color(0xFF3A1D1D),
            onErrorContainer = Color(0xFFFFD9D9),
            inverseSurface = palette.primaryText,
            inverseOnSurface = palette.background,
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFDCE8F9),
            onPrimaryContainer = Color(0xFF122C4C),
            secondary = palette.secondaryText,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE3E7EE),
            onSecondaryContainer = palette.primaryText,
            tertiary = palette.warning,
            onTertiary = Color.White,
            background = palette.background,
            onBackground = palette.primaryText,
            surface = palette.cardBg,
            onSurface = palette.primaryText,
            surfaceVariant = palette.secondaryBg,
            onSurfaceVariant = palette.secondaryText,
            surfaceTint = Color.Transparent,
            surfaceDim = Color(0xFFDCDCE2),
            surfaceBright = Color.White,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF7F7FA),
            surfaceContainer = Color(0xFFF2F2F7),
            surfaceContainerHigh = Color(0xFFE9E9EF),
            surfaceContainerHighest = Color(0xFFE2E2E9),
            outline = palette.border,
            outlineVariant = Color(0xFFDDDDE3),
            error = palette.danger,
            onError = Color.White,
            errorContainer = Color(0xFFFBE0E0),
            onErrorContainer = Color(0xFF5A1414),
            inverseSurface = Color(0xFF1A1C20),
            inverseOnSurface = Color(0xFFF4F5F7),
        )
    }

    CompositionLocalProvider(LocalHermesPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = HermesShapes,
            typography = HermesTypography,
            content = content,
        )
    }
}
