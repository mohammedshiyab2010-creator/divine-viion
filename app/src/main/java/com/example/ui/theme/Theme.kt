package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.R

enum class AppTheme(val id: String, val displayName: String, val primaryHex: Long, val backgroundHex: Long) {
    COSMIC_DARK("cosmic_dark", "Cosmic Dark", 0xFFD0BCFF, 0xFF13112E),
    DIVINE_AMETHYST("divine_amethyst", "Divine Amethyst", 0xFFE280FF, 0xFF1D112E),
    EMERALD_SERENITY("emerald_serenity", "Emerald Serenity", 0xFF00FFC4, 0xFF091612),
    SUNSET_GOLD("sunset_gold", "Sunset Gold", 0xFFFFD700, 0xFF17110C),
    NORDIC_ICE("nordic_ice", "Nordic Ice", 0xFF80D0FF, 0xFF0D141A),
    CYBER_NEON("cyber_neon", "Cyber Neon", 0xFFFF007F, 0xFF08000A),
    GAMING_GX("gaming_gx", "Gaming GX", 0xFF9E00FF, 0xFF0A0A0C)
}

enum class AppIcon(val id: String, val displayName: String, val drawableResId: Int, val primaryHex: Long) {
    DEFAULT("default", "Classic Divine", R.drawable.ic_launcher_default, 0xFFD0BCFF),
    PURPLE("purple", "Royal Purple", R.drawable.ic_launcher_purple, 0xFFE280FF),
    GOLD("gold", "Sunset Gold", R.drawable.ic_launcher_gold, 0xFFFFD700),
    EMERALD("emerald", "Emerald Breeze", R.drawable.ic_launcher_emerald, 0xFF00FFC4)
}

val CosmicDarkColorScheme = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    background = Color(0xFF13112E),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF1B183E),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF282452),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF49454F)
)

val DivineAmethystColorScheme = darkColorScheme(
    primary = Color(0xFFE280FF),
    onPrimary = Color(0xFF4E0C69),
    primaryContainer = Color(0xFF6B1C8A),
    onPrimaryContainer = Color(0xFFFAD9FF),
    secondary = Color(0xFFEADDFF),
    onSecondary = Color(0xFF21005D),
    background = Color(0xFF1D112E),
    onBackground = Color(0xFFE8E0E8),
    surface = Color(0xFF2B193F),
    onSurface = Color(0xFFE8E0E8),
    surfaceVariant = Color(0xFF3D2754),
    onSurfaceVariant = Color(0xFFD8BFD8),
    outline = Color(0xFF5E4973)
)

val EmeraldSerenityColorScheme = darkColorScheme(
    primary = Color(0xFF00FFC4),
    onPrimary = Color(0xFF003B2C),
    primaryContainer = Color(0xFF005C46),
    onPrimaryContainer = Color(0xFF99FFE2),
    secondary = Color(0xFFA1E3D3),
    onSecondary = Color(0xFF00372A),
    background = Color(0xFF091612),
    onBackground = Color(0xFFE0ECE9),
    surface = Color(0xFF0F2620),
    onSurface = Color(0xFFE0ECE9),
    surfaceVariant = Color(0xFF1C3A32),
    onSurfaceVariant = Color(0xFFBBE5DB),
    outline = Color(0xFF355E53)
)

val SunsetGoldColorScheme = darkColorScheme(
    primary = Color(0xFFFFD700),
    onPrimary = Color(0xFF473000),
    primaryContainer = Color(0xFF6E4A00),
    onPrimaryContainer = Color(0xFFFFEFA1),
    secondary = Color(0xFFE3D081),
    onSecondary = Color(0xFF3B2D00),
    background = Color(0xFF17110C),
    onBackground = Color(0xFFF0EAE1),
    surface = Color(0xFF241C15),
    onSurface = Color(0xFFF0EAE1),
    surfaceVariant = Color(0xFF352B21),
    onSurfaceVariant = Color(0xFFEEDECA),
    outline = Color(0xFF584B3D)
)

val NordicIceColorScheme = darkColorScheme(
    primary = Color(0xFF80D0FF),
    onPrimary = Color(0xFF003554),
    primaryContainer = Color(0xFF004D73),
    onPrimaryContainer = Color(0xFFD1EFFF),
    secondary = Color(0xFFB3D9EE),
    onSecondary = Color(0xFF1A3545),
    background = Color(0xFF0D141A),
    onBackground = Color(0xFFECF1F4),
    surface = Color(0xFF15222B),
    onSurface = Color(0xFFECF1F4),
    surfaceVariant = Color(0xFF233542),
    onSurfaceVariant = Color(0xFFCBE2F1),
    outline = Color(0xFF3F5566)
)

val CyberNeonColorScheme = darkColorScheme(
    primary = Color(0xFFFF007F),
    onPrimary = Color(0xFF4F0022),
    primaryContainer = Color(0xFF7D003C),
    onPrimaryContainer = Color(0xFFFFD1E6),
    secondary = Color(0xFFFF66B2),
    onSecondary = Color(0xFF4C0028),
    background = Color(0xFF08000A),
    onBackground = Color(0xFFFFE5F0),
    surface = Color(0xFF140118),
    onSurface = Color(0xFFFFE5F0),
    surfaceVariant = Color(0xFF24022B),
    onSurfaceVariant = Color(0xFFFFCCE0),
    outline = Color(0xFF6E0258)
)

val GamingGxColorScheme = darkColorScheme(
    primary = Color(0xFF9E00FF), // gaming_accent_neon (vibrant neon violet)
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF1E013A),
    onPrimaryContainer = Color(0xFFF3E5FF),
    secondary = Color(0xFFFF007F), // electric magenta highlighter
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFF0A0A0C), // gaming_bg_dark
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF16161A), // gaming_surface
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1F1F24),
    onSurfaceVariant = Color(0xFF8E8E93), // gaming_text_secondary (cyber-grey)
    outline = Color(0xFF9E00FF)
)

@Composable
fun MyApplicationTheme(
    appTheme: AppTheme = AppTheme.COSMIC_DARK,
    content: @Composable () -> Unit,
) {
    val colorScheme = when (appTheme) {
        AppTheme.COSMIC_DARK -> CosmicDarkColorScheme
        AppTheme.DIVINE_AMETHYST -> DivineAmethystColorScheme
        AppTheme.EMERALD_SERENITY -> EmeraldSerenityColorScheme
        AppTheme.SUNSET_GOLD -> SunsetGoldColorScheme
        AppTheme.NORDIC_ICE -> NordicIceColorScheme
        AppTheme.CYBER_NEON -> CyberNeonColorScheme
        AppTheme.GAMING_GX -> GamingGxColorScheme
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
