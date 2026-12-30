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

// Warm Ledger Paper: Kertas Hangat + Tinta Prussian Tunggal + Status Terakota/Sage (WCAG AA terverifikasi)
internal val LightLedgerColors = LedgerColors(
    canvas = Color(0xFFF3EFE6),
    card = Color(0xFFFCFBF8),
    cardBorder = Color(0xFFDFD9CC),
    inputBorder = Color(0xFF6E685C),
    surfaceElevated = Color(0xFFEAE4D8),
    sheetSurface = Color(0xFFFCFBF8),
    dialogSurface = Color(0xFFFCFBF8),
    textPrimary = Color(0xFF171614),
    textSecondary = Color(0xFF4D4941),
    textMuted = Color(0xFF5A554B),
    primary = Color(0xFF1F3A5F),
    onPrimary = Color(0xFFFCFBF8),
    hutangAction = Color(0xFF1F3A5F),
    onHutangAction = Color(0xFFFCFBF8),
    hutangBg = Color(0xFFF7E8E5),
    hutangFg = Color(0xFF9E2B22),
    hutangIconBg = Color(0xFF9E2B22),
    piutangBg = Color(0xFFE5F1E9),
    piutangFg = Color(0xFF1B5E3A),
    piutangIconBg = Color(0xFF1B5E3A),
    jumlahBg = Color(0xFFEAE4D8),
    jumlahFg = Color(0xFF171614),
    dibayarBg = Color(0xFFE5F1E9),
    dibayarFg = Color(0xFF1B5E3A),
    sisaBg = Color(0xFFF7E8E5),
    sisaFg = Color(0xFF9E2B22),
    progressTrack = Color(0xFFDDD6C8),
    divider = Color(0xFFE4DECF)
)

internal val DarkLedgerColors = LedgerColors(
    canvas = Color(0xFF121210),
    card = Color(0xFF1B1A17),
    cardBorder = Color(0xFF2E2C27),
    inputBorder = Color(0xFF7A756B),
    surfaceElevated = Color(0xFF24231F),
    sheetSurface = Color(0xFF1E1D1A),
    dialogSurface = Color(0xFF22211D),
    textPrimary = Color(0xFFF2EFE9),
    textSecondary = Color(0xFFB5AFA4),
    textMuted = Color(0xFF9C968A),
    primary = Color(0xFF8FB6E8),
    onPrimary = Color(0xFF0E1A2B),
    hutangAction = Color(0xFF8FB6E8),
    onHutangAction = Color(0xFF0E1A2B),
    hutangBg = Color(0xFF361D1C),
    hutangFg = Color(0xFFF5A49C),
    hutangIconBg = Color(0xFFB5382B),
    piutangBg = Color(0xFF172E22),
    piutangFg = Color(0xFF82D8A6),
    piutangIconBg = Color(0xFF1B5E3A),
    jumlahBg = Color(0xFF24231F),
    jumlahFg = Color(0xFFF2EFE9),
    dibayarBg = Color(0xFF172E22),
    dibayarFg = Color(0xFF82D8A6),
    sisaBg = Color(0xFF361D1C),
    sisaFg = Color(0xFFF5A49C),
    progressTrack = Color(0xFF302E29),
    divider = Color(0xFF282621)
)

val LocalLedgerColors = staticCompositionLocalOf { LightLedgerColors }

internal val LightMaterialColors = lightColorScheme(
    primary = Color(0xFF1F3A5F),
    onPrimary = Color(0xFFFCFBF8),
    primaryContainer = Color(0xFFE3EAF4),
    onPrimaryContainer = Color(0xFF162B47),
    secondary = Color(0xFF4D4941),
    onSecondary = Color(0xFFFCFBF8),
    secondaryContainer = Color(0xFFEAE4D8),
    onSecondaryContainer = Color(0xFF171614),
    background = Color(0xFFF3EFE6),
    onBackground = Color(0xFF171614),
    surface = Color(0xFFFCFBF8),
    onSurface = Color(0xFF171614),
    surfaceVariant = Color(0xFFEAE4D8),
    onSurfaceVariant = Color(0xFF4D4941),
    surfaceDim = Color(0xFFE6E0D3),
    surfaceBright = Color(0xFFFCFBF8),
    surfaceContainerLowest = Color(0xFFFCFBF8),
    surfaceContainerLow = Color(0xFFF7F4EC),
    surfaceContainer = Color(0xFFFCFBF8),
    surfaceContainerHigh = Color(0xFFF3EFE6),
    surfaceContainerHighest = Color(0xFFEAE4D8),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF6E685C),
    outlineVariant = Color(0xFFDFD9CC),
    error = Color(0xFF9E2B22),
    onError = Color(0xFFFCFBF8),
    errorContainer = Color(0xFFF7E8E5),
    onErrorContainer = Color(0xFF9E2B22)
)

internal val DarkMaterialColors = darkColorScheme(
    primary = Color(0xFF8FB6E8),
    onPrimary = Color(0xFF0E1A2B),
    primaryContainer = Color(0xFF233B59),
    onPrimaryContainer = Color(0xFFD6E6FB),
    secondary = Color(0xFFB5AFA4),
    onSecondary = Color(0xFF121210),
    secondaryContainer = Color(0xFF24231F),
    onSecondaryContainer = Color(0xFFF2EFE9),
    background = Color(0xFF121210),
    onBackground = Color(0xFFF2EFE9),
    surface = Color(0xFF1B1A17),
    onSurface = Color(0xFFF2EFE9),
    surfaceVariant = Color(0xFF24231F),
    onSurfaceVariant = Color(0xFFB5AFA4),
    surfaceDim = Color(0xFF0E0E0C),
    surfaceBright = Color(0xFF292823),
    surfaceContainerLowest = Color(0xFF0D0D0B),
    surfaceContainerLow = Color(0xFF171614),
    surfaceContainer = Color(0xFF1E1D1A),
    surfaceContainerHigh = Color(0xFF22211D),
    surfaceContainerHighest = Color(0xFF2B2924),
    surfaceTint = Color.Transparent,
    outline = Color(0xFF7A756B),
    outlineVariant = Color(0xFF2E2C27),
    error = Color(0xFFF5A49C),
    onError = Color(0xFF3E100E),
    errorContainer = Color(0xFF361D1C),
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
