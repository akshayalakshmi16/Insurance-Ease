package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = InsuranceDarkBluePrimary,
    onPrimary = Color(0xFF091E42),
    primaryContainer = InsuranceDarkBlueContainer,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = InsuranceCyan,
    onSecondary = Color(0xFF0C4A6E),
    secondaryContainer = Color(0xFF075985),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF064E3B),
    tertiaryContainer = Color(0xFF065F46),
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = InsuranceDarkBg,
    onBackground = InsuranceDarkTextPrimary,
    surface = InsuranceDarkCard,
    onSurface = InsuranceDarkTextPrimary,
    surfaceVariant = InsuranceDarkElevated,
    onSurfaceVariant = InsuranceDarkTextSecondary,
    outline = InsuranceDarkBorder,
    outlineVariant = Color(0xFF1E293B),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFECACA)
)

private val LightColorScheme = lightColorScheme(
    primary = InsuranceBlue,
    onPrimary = InsurancePureWhite,
    primaryContainer = InsuranceIceBlue,
    onPrimaryContainer = InsuranceNavy,
    secondary = InsuranceSky,
    onSecondary = InsurancePureWhite,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0369A1),
    tertiary = InsuranceEmerald,
    onTertiary = InsurancePureWhite,
    tertiaryContainer = InsuranceEmeraldLight,
    onTertiaryContainer = InsuranceEmeraldDark,
    background = InsuranceSlate50,
    onBackground = InsuranceSlate900,
    surface = InsurancePureWhite,
    onSurface = InsuranceSlate900,
    surfaceVariant = InsuranceSlate100,
    onSurfaceVariant = InsuranceSlate600,
    outline = InsuranceSlate300,
    outlineVariant = InsuranceSlate200,
    error = InsuranceRose,
    onError = InsurancePureWhite,
    errorContainer = InsuranceRoseLight,
    onErrorContainer = InsuranceRoseDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Preserve custom branding by default while allowing dynamic color override
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
