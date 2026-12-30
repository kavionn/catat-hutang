package id.catat.hutang

import androidx.compose.ui.graphics.Color
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.ui.components.TOUR_SCRIM_ALPHA
import id.catat.hutang.ui.components.tourSpotlightInnerRingColor
import id.catat.hutang.ui.components.tourSpotlightOuterRingColor
import id.catat.hutang.ui.components.tourTooltipBorderColor
import id.catat.hutang.ui.components.tourTooltipSurfaceColor
import id.catat.hutang.ui.theme.DarkLedgerColors
import id.catat.hutang.ui.theme.DarkMaterialColors
import id.catat.hutang.ui.theme.LedgerColors
import id.catat.hutang.ui.theme.LightLedgerColors
import id.catat.hutang.ui.theme.LightMaterialColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class ThemeColorTokensTest {

    private fun linearize(channel: Float): Double =
        if (channel <= 0.03928f) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)

    private fun relativeLuminance(color: Color): Double =
        0.2126 * linearize(color.red) +
            0.7152 * linearize(color.green) +
            0.0722 * linearize(color.blue)

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun assertContrastAtLeast(label: String, fg: Color, bg: Color, minRatio: Double = 4.5) {
        val ratio = contrastRatio(fg, bg)
        assertTrue(
            "$label contrast was ${"%.2f".format(ratio)}:1, expected >= $minRatio:1",
            ratio >= minRatio
        )
    }

    private fun assertWcagPalette(name: String, colors: LedgerColors) {
        assertContrastAtLeast("$name textPrimary on canvas", colors.textPrimary, colors.canvas)
        assertContrastAtLeast("$name textPrimary on card", colors.textPrimary, colors.card)
        assertContrastAtLeast("$name textPrimary on sheetSurface", colors.textPrimary, colors.sheetSurface)
        assertContrastAtLeast("$name textPrimary on dialogSurface", colors.textPrimary, colors.dialogSurface)
        assertContrastAtLeast("$name textSecondary on card", colors.textSecondary, colors.card)
        assertContrastAtLeast("$name textSecondary on sheetSurface", colors.textSecondary, colors.sheetSurface)
        assertContrastAtLeast("$name textMuted on card", colors.textMuted, colors.card)
        assertContrastAtLeast("$name textMuted on canvas", colors.textMuted, colors.canvas)

        // Single primary CTA & non-text control borders (WCAG 1.4.11 >= 3.0:1)
        assertContrastAtLeast("$name onPrimary on primary", colors.onPrimary, colors.primary)
        assertContrastAtLeast("$name primary on card", colors.primary, colors.card)
        assertContrastAtLeast("$name primary on surfaceElevated", colors.primary, colors.surfaceElevated)
        assertContrastAtLeast("$name onHutangAction on hutangAction", colors.onHutangAction, colors.hutangAction)
        assertContrastAtLeast("$name inputBorder on card (non-text)", colors.inputBorder, colors.card, minRatio = 3.0)
        assertContrastAtLeast("$name inputBorder on canvas (non-text)", colors.inputBorder, colors.canvas, minRatio = 3.0)
        assertContrastAtLeast("$name hutangFg on hutangBg", colors.hutangFg, colors.hutangBg)
        assertContrastAtLeast("$name piutangFg on piutangBg", colors.piutangFg, colors.piutangBg)
        assertContrastAtLeast("$name hutangFg on card", colors.hutangFg, colors.card)
        assertContrastAtLeast("$name piutangFg on card", colors.piutangFg, colors.card)

        // Neutral surfaceElevated hierarchy
        assertContrastAtLeast("$name textPrimary on surfaceElevated", colors.textPrimary, colors.surfaceElevated)
        assertContrastAtLeast("$name textSecondary on surfaceElevated", colors.textSecondary, colors.surfaceElevated)
        assertContrastAtLeast("$name textMuted on surfaceElevated", colors.textMuted, colors.surfaceElevated)
        assertContrastAtLeast("$name sisaFg on surfaceElevated", colors.sisaFg, colors.surfaceElevated)
        assertContrastAtLeast("$name piutangFg on surfaceElevated", colors.piutangFg, colors.surfaceElevated)

        // Metric palette
        assertContrastAtLeast("$name jumlahFg on jumlahBg", colors.jumlahFg, colors.jumlahBg)
        assertContrastAtLeast("$name dibayarFg on dibayarBg", colors.dibayarFg, colors.dibayarBg)
        assertContrastAtLeast("$name sisaFg on sisaBg", colors.sisaFg, colors.sisaBg)
    }

    @Test
    fun darkAndLightTokens_meetWcagAaContrast() {
        assertWcagPalette("Dark", DarkLedgerColors)
        assertWcagPalette("Light", LightLedgerColors)

        // Segmented controls, tonal filter chips, and nav containers (WCAG 1.4.11 & 1.4.3)
        assertContrastAtLeast(
            "Dark segmented track border on surfaceContainerLowest",
            DarkLedgerColors.inputBorder,
            DarkMaterialColors.surfaceContainerLowest,
            minRatio = 3.0
        )
        assertContrastAtLeast(
            "Dark active segmented icon primary on surfaceContainerHighest",
            DarkLedgerColors.primary,
            DarkMaterialColors.surfaceContainerHighest,
            minRatio = 4.5
        )
        assertContrastAtLeast(
            "Dark onPrimaryContainer on primaryContainer",
            DarkMaterialColors.onPrimaryContainer,
            DarkMaterialColors.primaryContainer,
            minRatio = 4.5
        )
        assertContrastAtLeast(
            "Light segmented track border on surfaceElevated",
            LightLedgerColors.inputBorder,
            LightLedgerColors.surfaceElevated,
            minRatio = 3.0
        )
        assertContrastAtLeast(
            "Light onPrimaryContainer on primaryContainer",
            LightMaterialColors.onPrimaryContainer,
            LightMaterialColors.primaryContainer,
            minRatio = 4.5
        )
    }

    private fun compositeOver(fg: Color, alpha: Float, bg: Color): Color = Color(
        red = fg.red * alpha + bg.red * (1f - alpha),
        green = fg.green * alpha + bg.green * (1f - alpha),
        blue = fg.blue * alpha + bg.blue * (1f - alpha),
        alpha = 1f
    )

    @Test
    fun tourOverlayColors_meetNonTextAndTextContrastInLightAndDark() {
        val lightDimmedCanvas = compositeOver(Color.Black, TOUR_SCRIM_ALPHA, LightLedgerColors.canvas)
        val lightDimmedCard = compositeOver(Color.Black, TOUR_SCRIM_ALPHA, LightLedgerColors.card)
        val lightOuterRing = tourSpotlightOuterRingColor(LightLedgerColors, isDark = false)
        val lightInnerRing = tourSpotlightInnerRingColor(LightLedgerColors, isDark = false)
        assertContrastAtLeast("Light tour outer ring on dimmed canvas", lightOuterRing, lightDimmedCanvas, minRatio = 3.0)
        assertContrastAtLeast("Light tour outer ring on dimmed card", lightOuterRing, lightDimmedCard, minRatio = 3.0)
        assertTrue("Light tour inner ring must be present for bright targets", lightInnerRing != null)
        assertContrastAtLeast("Light tour inner ring on light card", lightInnerRing!!, LightLedgerColors.card, minRatio = 3.0)
        assertContrastAtLeast(
            "Light tour tooltip surface on dimmed canvas",
            tourTooltipSurfaceColor(LightLedgerColors),
            lightDimmedCanvas,
            minRatio = 3.0
        )

        val darkDimmedCanvas = compositeOver(Color.Black, TOUR_SCRIM_ALPHA, DarkLedgerColors.canvas)
        val darkOuterRing = tourSpotlightOuterRingColor(DarkLedgerColors, isDark = true)
        val darkSurface = tourTooltipSurfaceColor(DarkLedgerColors)
        val darkBorder = tourTooltipBorderColor(DarkLedgerColors, isDark = true)
        assertContrastAtLeast("Dark tour outer ring on dimmed canvas", darkOuterRing, darkDimmedCanvas, minRatio = 3.0)
        assertContrastAtLeast("Dark tour outer ring on dark card", darkOuterRing, DarkLedgerColors.card, minRatio = 3.0)
        assertContrastAtLeast("Dark tour tooltip border on dimmed canvas", darkBorder, darkDimmedCanvas, minRatio = 3.0)
        assertContrastAtLeast("Dark tour tooltip border on dialogSurface", darkBorder, darkSurface, minRatio = 3.0)
    }

    @Test
    fun darkSurfaces_preserveCoolSlateGreenUndertone() {
        val darkSurfaces = listOf(
            "canvas" to DarkLedgerColors.canvas,
            "card" to DarkLedgerColors.card,
            "surfaceElevated" to DarkLedgerColors.surfaceElevated,
            "sheetSurface" to DarkLedgerColors.sheetSurface,
            "dialogSurface" to DarkLedgerColors.dialogSurface,
            "m3.surfaceDim" to DarkMaterialColors.surfaceDim,
            "m3.surfaceBright" to DarkMaterialColors.surfaceBright,
            "m3.surfaceContainerLowest" to DarkMaterialColors.surfaceContainerLowest,
            "m3.surfaceContainerLow" to DarkMaterialColors.surfaceContainerLow,
            "m3.surfaceContainer" to DarkMaterialColors.surfaceContainer,
            "m3.surfaceContainerHigh" to DarkMaterialColors.surfaceContainerHigh,
            "m3.surfaceContainerHighest" to DarkMaterialColors.surfaceContainerHighest
        )
        darkSurfaces.forEach { (name, color) ->
            assertTrue(
                "$name must stay cool slate-green (green > red and green >= blue), got r=${color.red}, g=${color.green}, b=${color.blue}",
                color.green > color.red && color.green >= color.blue
            )
        }
    }

    @Test
    fun semanticHelpers_unifyPrimaryCtaAndSeparateStatusColors() {
        for (palette in listOf(DarkLedgerColors, LightLedgerColors)) {
            assertEquals(palette.hutangBg, palette.accentContainer(DebtType.HUTANG))
            assertEquals(palette.hutangFg, palette.accentContent(DebtType.HUTANG))
            assertEquals(palette.piutangBg, palette.accentContainer(DebtType.PIUTANG))
            assertEquals(palette.piutangFg, palette.accentContent(DebtType.PIUTANG))

            // Primary action stays unified across all primary CTAs
            assertEquals(palette.primary, palette.actionContainer(DebtType.HUTANG))
            assertEquals(palette.primary, palette.actionContainer(DebtType.PIUTANG))
            assertEquals(palette.onPrimary, palette.onActionContainer(DebtType.HUTANG))
            assertEquals(palette.onPrimary, palette.onActionContainer(DebtType.PIUTANG))

            // Semantic status tints remain distinct
            assertNotEquals(
                palette.accentContent(DebtType.HUTANG),
                palette.accentContent(DebtType.PIUTANG)
            )
        }
    }

    @Test
    fun coolSlateTealCoreTokens_matchVerifiedPalette() {
        // Light mode (Cool Slate-Teal + Amber)
        assertEquals(Color(0xFFF3F6F5), LightLedgerColors.canvas)
        assertEquals(Color(0xFFFFFFFF), LightLedgerColors.card)
        assertEquals(Color(0xFF0F766E), LightLedgerColors.primary)
        assertEquals(Color(0xFFFFFFFF), LightLedgerColors.onPrimary)
        assertEquals(Color(0xFF5D6F6D), LightLedgerColors.inputBorder)
        assertEquals(Color(0xFFFEF3E2), LightLedgerColors.hutangBg)
        assertEquals(Color(0xFF9A5506), LightLedgerColors.hutangFg)
        assertEquals(Color(0xFFE6F6F4), LightLedgerColors.piutangBg)
        assertEquals(Color(0xFF0F6B63), LightLedgerColors.piutangFg)
        assertEquals(Color(0xFFFFFFFF), LightMaterialColors.surfaceContainer)
        assertEquals(Color(0xFFF0F5F4), LightMaterialColors.surfaceContainerHigh)

        // Dark mode (Deep Slate-Teal from reference screenshots + Amber)
        assertEquals(Color(0xFF0F1312), DarkLedgerColors.canvas)
        assertEquals(Color(0xFF161C1B), DarkLedgerColors.card)
        assertEquals(Color(0xFF38B2A6), DarkLedgerColors.primary)
        assertEquals(Color(0xFF06201E), DarkLedgerColors.onPrimary)
        assertEquals(Color(0xFF6F8280), DarkLedgerColors.inputBorder)
        assertEquals(Color(0xFF332412), DarkLedgerColors.hutangBg)
        assertEquals(Color(0xFFFBBF68), DarkLedgerColors.hutangFg)
        assertEquals(Color(0xFF133633), DarkLedgerColors.piutangBg)
        assertEquals(Color(0xFF7CE3D8), DarkLedgerColors.piutangFg)
    }
}
