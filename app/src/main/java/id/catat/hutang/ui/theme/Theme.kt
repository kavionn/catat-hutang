package id.catat.hutang.ui.theme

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.preferences.ThemeMode

@Immutable
data class LedgerColors(
    val canvas: Color,
    val card: Color,
    val cardBorder: Color,
    val inputBorder: Color,
    val surfaceElevated: Color,
    val sheetSurface: Color,
    val dialogSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primary: Color,
    val onPrimary: Color,
    val hutangAction: Color,
    val onHutangAction: Color,
    val hutangBg: Color,
    val hutangFg: Color,
    val hutangIconBg: Color,
    val piutangBg: Color,
    val piutangFg: Color,
    val piutangIconBg: Color,
    val jumlahBg: Color,
    val jumlahFg: Color,
    val dibayarBg: Color,
    val dibayarFg: Color,
    val sisaBg: Color,
    val sisaFg: Color,
    val progressTrack: Color,
    val divider: Color
) {
    fun accentContainer(type: DebtType): Color =
        if (type == DebtType.HUTANG) hutangBg else piutangBg

    fun accentContent(type: DebtType): Color =
        if (type == DebtType.HUTANG) hutangFg else piutangFg

    fun actionContainer(type: DebtType): Color =
        if (type == DebtType.HUTANG) hutangAction else primary

    fun onActionContainer(type: DebtType): Color =
        if (type == DebtType.HUTANG) onHutangAction else onPrimary
}

// Cool Slate-Teal: Permukaan Slate-Hijau Sejuk + Aksi Teal Tunggal + Status Amber/Teal (WCAG AA terverifikasi)
internal val LightLedgerColors = LedgerColors(
    canvas = Color(0xFFF3F6F5),
    card = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFD6E1DF),
    inputBorder = Color(0xFF5D6F6D),
    surfaceElevated = Color(0xFFE8EFEE),
    sheetSurface = Color(0xFFFFFFFF),
    dialogSurface = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF111C1B),
    textSecondary = Color(0xFF435553),
    textMuted = Color(0xFF556664),
    primary = Color(0xFF0F766E),
    onPrimary = Color(0xFFFFFFFF),
    hutangAction = Color(0xFF0F766E),
    onHutangAction = Color(0xFFFFFFFF),
    hutangBg = Color(0xFFFEF3E2),
    hutangFg = Color(0xFF9A5506),
    hutangIconBg = Color(0xFFB46509),
    piutangBg = Color(0xFFE6F6F4),
    piutangFg = Color(0xFF0F6B63),
    piutangIconBg = Color(0xFF0F766E),
    jumlahBg = Color(0xFFE8EFEE),
    jumlahFg = Color(0xFF111C1B),
    dibayarBg = Color(0xFFE6F6F4),
    dibayarFg = Color(0xFF0F6B63),
    sisaBg = Color(0xFFFDECEE),
    sisaFg = Color(0xFFB42318),
    progressTrack = Color(0xFFD8E3E1),
    divider = Color(0xFFDFE8E6)
)

internal val DarkLedgerColors = LedgerColors(
    canvas = Color(0xFF0F1312),
    card = Color(0xFF161C1B),
    cardBorder = Color(0xFF2B3635),
    inputBorder = Color(0xFF6F8280),
    surfaceElevated = Color(0xFF1E2625),
    sheetSurface = Color(0xFF18201F),
    dialogSurface = Color(0xFF1C2524),
    textPrimary = Color(0xFFEAEFED),
    textSecondary = Color(0xFFA8B6B4),
    textMuted = Color(0xFF8E9E9C),
    primary = Color(0xFF38B2A6),
    onPrimary = Color(0xFF06201E),
    hutangAction = Color(0xFF38B2A6),
    onHutangAction = Color(0xFF06201E),
    hutangBg = Color(0xFF332412),
    hutangFg = Color(0xFFFBBF68),
    hutangIconBg = Color(0xFFB47218),
    piutangBg = Color(0xFF133633),
    piutangFg = Color(0xFF7CE3D8),
    piutangIconBg = Color(0xFF0F766E),
    jumlahBg = Color(0xFF1E2625),
    jumlahFg = Color(0xFFEAEFED),
    dibayarBg = Color(0xFF133633),
    dibayarFg = Color(0xFF7CE3D8),
    sisaBg = Color(0xFF381E20),
    sisaFg = Color(0xFFF5A49C),
    progressTrack = Color(0xFF253130),
    divider = Color(0xFF232E2D)
)

val LocalLedgerColors = staticCompositionLocalOf { LightLedgerColors }

internal val LightMaterialColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDF2EF),
    onPrimaryContainer = Color(0xFF0A4E48),
    secondary = Color(0xFF435553),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8EFEE),
    onSecondaryContainer = Color(0xFF111C1B),
    background = Color(0xFFF3F6F5),
    onBackground = Color(0xFF111C1B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111C1B),
    surfaceVariant = Color(0xFFE8EFEE),
    onSurfaceVariant = Color(0xFF435553),
    surfaceDim = Color(0xFFE2EAE8),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7FAF9),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF0F5F4),
    surfaceContainerHighest = Color(0xFFE8EFEE),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF5D6F6D),
    outlineVariant = Color(0xFFD6E1DF),
    error = Color(0xFFB42318),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDECEE),
    onErrorContainer = Color(0xFFB42318)
)

internal val DarkMaterialColors = darkColorScheme(
    primary = Color(0xFF38B2A6),
    onPrimary = Color(0xFF06201E),
    primaryContainer = Color(0xFF133633),
    onPrimaryContainer = Color(0xFF7CE3D8),
    secondary = Color(0xFFA8B6B4),
    onSecondary = Color(0xFF0F1312),
    secondaryContainer = Color(0xFF1E2625),
    onSecondaryContainer = Color(0xFFEAEFED),
    background = Color(0xFF0F1312),
    onBackground = Color(0xFFEAEFED),
    surface = Color(0xFF161C1B),
    onSurface = Color(0xFFEAEFED),
    surfaceVariant = Color(0xFF1E2625),
    onSurfaceVariant = Color(0xFFA8B6B4),
    surfaceDim = Color(0xFF0C0F0E),
    surfaceBright = Color(0xFF263230),
    surfaceContainerLowest = Color(0xFF0B0E0D),
    surfaceContainerLow = Color(0xFF131817),
    surfaceContainer = Color(0xFF18201F),
    surfaceContainerHigh = Color(0xFF1C2524),
    surfaceContainerHighest = Color(0xFF232E2D),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF6F8280),
    outlineVariant = Color(0xFF2B3635),
    error = Color(0xFFF5A49C),
    onError = Color(0xFF3E100E),
    errorContainer = Color(0xFF381E20),
    onErrorContainer = Color(0xFFF5A49C)
)

private val LedgerTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun CatatHutangTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val ledgerColors = if (isDark) DarkLedgerColors else LightLedgerColors
    val materialColors = if (isDark) DarkMaterialColors else LightMaterialColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalLedgerColors provides ledgerColors) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = LedgerTypography,
            content = content
        )
    }
}
