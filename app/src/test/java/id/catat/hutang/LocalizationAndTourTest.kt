package id.catat.hutang

import androidx.compose.ui.geometry.Rect
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.preferences.AppLanguage
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.data.preferences.ThemeMode
import id.catat.hutang.ui.DebtSortOption
import id.catat.hutang.ui.DebtStatusFilter
import id.catat.hutang.ui.LedgerViewMode
import id.catat.hutang.ui.components.AppTourState
import id.catat.hutang.ui.components.TourAnchor
import id.catat.hutang.ui.components.TourAnchorRegistry
import id.catat.hutang.ui.components.TourStep
import id.catat.hutang.ui.components.TourTargetTab
import id.catat.hutang.ui.components.computeTourTooltipPlacement
import id.catat.hutang.ui.components.tourSpotlightCornerRadiusDp
import id.catat.hutang.ui.i18n.ChineseSimplifiedStrings
import id.catat.hutang.ui.i18n.EnglishStrings
import id.catat.hutang.ui.i18n.FrenchStrings
import id.catat.hutang.ui.i18n.GermanStrings
import id.catat.hutang.ui.i18n.IndonesianStrings
import id.catat.hutang.ui.i18n.MalayStrings
import id.catat.hutang.ui.i18n.PortugueseBrazilStrings
import id.catat.hutang.ui.i18n.resolveAppStrings
import id.catat.hutang.ui.screens.PinSetupState
import id.catat.hutang.ui.screens.biometricSettingUiState
import id.catat.hutang.ui.screens.submit
import id.catat.hutang.util.BiometricAvailability
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalizationAndTourTest {

    @Test
    fun resolveAppStrings_respectsExplicitAndSystemLanguage() {
        assertEquals(IndonesianStrings, resolveAppStrings(AppLanguage.ID, systemLanguageCode = "en"))
        assertEquals(EnglishStrings, resolveAppStrings(AppLanguage.EN, systemLanguageCode = "id"))
        assertEquals(MalayStrings, resolveAppStrings(AppLanguage.MS, systemLanguageCode = "en"))
        assertEquals(ChineseSimplifiedStrings, resolveAppStrings(AppLanguage.ZH_CN, systemLanguageCode = "id"))
        assertEquals(FrenchStrings, resolveAppStrings(AppLanguage.FR, systemLanguageCode = "en"))
        assertEquals(GermanStrings, resolveAppStrings(AppLanguage.DE, systemLanguageCode = "en"))
        assertEquals(PortugueseBrazilStrings, resolveAppStrings(AppLanguage.PT_BR, systemLanguageCode = "en"))

        assertEquals(EnglishStrings, resolveAppStrings(AppLanguage.SYSTEM, systemLanguageCode = "en"))
        assertEquals(MalayStrings, resolveAppStrings(AppLanguage.SYSTEM, systemLanguageCode = "ms"))
        assertEquals(ChineseSimplifiedStrings, resolveAppStrings(AppLanguage.SYSTEM, systemLanguageCode = "zh"))
        assertEquals(FrenchStrings, resolveAppStrings(AppLanguage.SYSTEM, systemLanguageCode = "fr"))
        assertEquals(GermanStrings, resolveAppStrings(AppLanguage.SYSTEM, systemLanguageCode = "de"))
        assertEquals(PortugueseBrazilStrings, resolveAppStrings(AppLanguage.SYSTEM, systemLanguageCode = "pt"))
        assertEquals(IndonesianStrings, resolveAppStrings(AppLanguage.SYSTEM, systemLanguageCode = "id"))
        assertEquals(IndonesianStrings, resolveAppStrings(AppLanguage.SYSTEM, systemLanguageCode = "in"))
        assertEquals(IndonesianStrings, resolveAppStrings(AppLanguage.SYSTEM, systemLanguageCode = "ja"))
    }

    @Test
    fun allLanguagePacks_coverLabelsFormattersRemindersAndShareCleanly() {
        val allPacks = listOf(
            IndonesianStrings,
            EnglishStrings,
            MalayStrings,
            ChineseSimplifiedStrings,
            FrenchStrings,
            GermanStrings,
            PortugueseBrazilStrings
        )

        assertEquals(AppLanguage.entries.size - 1, allPacks.size)

        allPacks.forEach { pack ->
            assertEquals("Bahasa Indonesia", pack.languageLabel(AppLanguage.ID))
            assertEquals("English", pack.languageLabel(AppLanguage.EN))
            assertEquals("Bahasa Melayu", pack.languageLabel(AppLanguage.MS))
            assertEquals("简体中文", pack.languageLabel(AppLanguage.ZH_CN))
            assertEquals("Français", pack.languageLabel(AppLanguage.FR))
            assertEquals("Deutsch", pack.languageLabel(AppLanguage.DE))
            assertEquals("Português (Brasil)", pack.languageLabel(AppLanguage.PT_BR))
            assertTrue(pack.languageLabel(AppLanguage.SYSTEM).isNotBlank())
            assertTrue(pack.snackLanguageChanged.isNotBlank())
            assertTrue(pack.activeRecordsCount(2).contains("2"))
            assertTrue(pack.overdueBadge(3).contains("3"))
            assertTrue(pack.recordedDateLine("30 Des 2026").contains("30 Des 2026"))
            listOf(7, 12, 16, 21).forEach { hour ->
                assertTrue(pack.homeGreeting(hour).isNotBlank())
            }
            assertTrue(pack.quickPaymentMethods.isNotEmpty())
            assertTrue(pack.defaultPaymentMethod.isNotBlank())

            CurrencyOption.entries.forEach { currency ->
                assertTrue(pack.currencyLabel(currency).contains(currency.symbol))
            }
            ThemeMode.entries.forEach { mode ->
                assertTrue(pack.themeLabel(mode).isNotBlank())
                assertTrue(pack.themeDialogLabel(mode).isNotBlank())
            }
            DebtSortOption.entries.forEach { sort ->
                assertTrue(pack.sortOptionLabel(sort).isNotBlank())
            }
            LedgerViewMode.entries.forEach { mode ->
                assertTrue(pack.viewModeLabel(mode).isNotBlank())
            }
            assertNotEquals(
                "View mode label must not collide with ledger screen title (${pack.language})",
                pack.ledgerTitle,
                pack.viewModeLabel(LedgerViewMode.TRANSACTIONS)
            )
            assertTrue(pack.peopleStatusSummary(2, 3, 0, DebtStatusFilter.SETTLED).contains("3"))
            assertTrue(pack.peopleStatusSummary(1, 2, 2, DebtStatusFilter.OVERDUE).contains("2"))
            assertTrue(pack.personFilteredSettledSubtitle(2, "").contains("2"))
            assertTrue(pack.totalSettledBucket(2).contains("2"))

            val notifTitle = pack.reminderNotificationTitle(pack.debtWord, "Raka")
            val notifBody = pack.reminderNotificationBody(
                isHutang = true,
                typeLabel = pack.debtWord,
                name = "Raka",
                formattedAmount = "Rp500.000"
            )
            assertTrue(notifTitle.contains("Raka"))
            assertTrue(notifBody.contains("Raka"))
            assertTrue(notifBody.contains("Rp500.000"))

            val shareText = pack.shareSummaryText(
                type = DebtType.HUTANG,
                code = "H-261230-001",
                personName = "Budi",
                amountFormatted = "Rp200.000",
                paidFormatted = "Rp50.000",
                remainingFormatted = "Rp150.000",
                isSettled = false,
                dueDateFormatted = "31 Dec 2026",
                description = "Note"
            )
            assertTrue(shareText.contains("H-261230-001"))
            assertTrue(shareText.contains("Budi"))
            assertTrue(shareText.contains("Rp150.000"))
        }

        assertEquals("Utama", MalayStrings.homeTitle)
        assertEquals("首页", ChineseSimplifiedStrings.homeTitle)
        assertEquals("Accueil", FrenchStrings.homeTitle)
        assertEquals("Start", GermanStrings.homeTitle)
        assertEquals("Início", PortugueseBrazilStrings.homeTitle)
    }

    @Test
    fun localizedStrings_formatShareThemeCurrencyAndBiometricCleanlyInBothLanguages() {
        assertEquals("Beranda", IndonesianStrings.homeTitle)
        assertEquals("Home", EnglishStrings.homeTitle)
        assertEquals("Halo, Selamat Pagi!", IndonesianStrings.homeGreeting(7))
        assertEquals("Halo, Selamat Siang!", IndonesianStrings.homeGreeting(12))
        assertEquals("Halo, Selamat Sore!", IndonesianStrings.homeGreeting(16))
        assertEquals("Halo, Selamat Malam!", IndonesianStrings.homeGreeting(20))
        assertEquals("Good Morning!", EnglishStrings.homeGreeting(8))
        assertEquals("Good Evening!", EnglishStrings.homeGreeting(19))
        assertEquals("Ikuti sistem", IndonesianStrings.languageLabel(AppLanguage.SYSTEM))
        assertEquals("Follow system", EnglishStrings.languageLabel(AppLanguage.SYSTEM))
        assertEquals("Dark", EnglishStrings.themeLabel(ThemeMode.DARK))
        assertEquals("US Dollar ($)", EnglishStrings.currencyLabel(CurrencyOption.USD))

        val enShare = EnglishStrings.shareSummaryText(
            type = DebtType.PIUTANG,
            code = "P-261229-001",
            personName = "Raka",
            amountFormatted = "Rp500.000",
            paidFormatted = "Rp100.000",
            remainingFormatted = "Rp400.000",
            isSettled = false,
            dueDateFormatted = "31 December 2026",
            description = "Train ticket"
        )
        assertTrue(enShare.contains("Receivable Summary (P-261229-001)"))
        assertTrue(enShare.contains("Remaining: Rp400.000"))
        assertTrue(enShare.contains("Due date: 31 December 2026"))

        val bioEn = biometricSettingUiState(
            isPinEnabled = false,
            biometricEnabled = false,
            availability = BiometricAvailability.AVAILABLE,
            strings = EnglishStrings
        )
        assertEquals("Enable App PIN first", bioEn.subtitle)

        val mismatchEn = PinSetupState(firstPin = "1234").submit("9999", EnglishStrings.pinMismatchError)
        assertEquals("PINs do not match, start over", mismatchEn.errorMessage)
    }

    @Test
    fun guidedTourState_traversesSpotlightAnchorsAndExplainsExistingPersonReuse() {
        var state = AppTourState(active = true, stepIndex = 0)
        assertTrue(state.isFirstStep)
        assertFalse(state.isLastStep)
        assertEquals(TourStep.HOME_ADD, state.currentStep)
        assertEquals(TourTargetTab.HOME, state.currentStep.targetTab)
        assertEquals(TourAnchor.HOME_ADD_BUTTON, state.currentStep.anchor)

        // Clamping previous on first step
        assertEquals(0, state.previous().stepIndex)

        // Step 2: Home breakdown strip
        state = state.next()
        assertEquals(TourStep.HOME_BREAKDOWN, state.currentStep)
        assertEquals(TourAnchor.HOME_HERO_BREAKDOWN, state.currentStep.anchor)

        // Step 3: Spotlight Catatan tab
        state = state.next()
        assertEquals(TourStep.OPEN_LEDGER_TAB, state.currentStep)
        assertEquals(TourAnchor.TAB_LEDGER, state.currentStep.anchor)

        // Step 4: Spotlight Per Orang toggle + explain adding to same person
        state = state.next()
        assertEquals(TourStep.LEDGER_PER_PERSON, state.currentStep)
        assertEquals(TourTargetTab.LEDGER, state.currentStep.targetTab)
        assertEquals(TourAnchor.LEDGER_VIEW_TOGGLE, state.currentStep.anchor)
        assertTrue(IndonesianStrings.tourStep4Title.contains("Per Orang"))
        assertTrue(IndonesianStrings.tourStep4Body.contains("orang yang sama"))
        assertTrue(EnglishStrings.tourStep4Body.contains("same person"))

        // Step 5: Spotlight Settings tab while actually showing Settings screen
        state = state.next()
        assertEquals(TourStep.OPEN_SETTINGS_TAB, state.currentStep)
        assertEquals(TourTargetTab.SETTINGS, state.currentStep.targetTab)
        assertEquals(TourAnchor.TAB_SETTINGS, state.currentStep.anchor)
        assertTrue(state.isLastStep)

        // Only step 3 (explicitly inviting tap on Ledger tab) advances via spotlight tap
        assertFalse(TourStep.HOME_ADD.allowsSpotlightTapToAdvance)
        assertFalse(TourStep.HOME_BREAKDOWN.allowsSpotlightTapToAdvance)
        assertTrue(TourStep.OPEN_LEDGER_TAB.allowsSpotlightTapToAdvance)
        assertFalse(TourStep.LEDGER_PER_PERSON.allowsSpotlightTapToAdvance)
        assertFalse(TourStep.OPEN_SETTINGS_TAB.allowsSpotlightTapToAdvance)

        // Back works cleanly
        assertEquals(TourStep.LEDGER_PER_PERSON, state.previous().currentStep)

        // Next on last step finishes tour
        val finished = state.next()
        assertFalse(finished.active)
        assertEquals(0, finished.stepIndex)
    }

    @Test
    fun tourPlacementAndRegistry_respectSafeInsetsConcentricRadiusAndAnchorCleanup() {
        val registry = TourAnchorRegistry()
        val sampleRect = Rect(100f, 200f, 260f, 320f)
        registry.update(TourAnchor.HOME_HERO_BREAKDOWN, sampleRect)
        assertEquals(sampleRect, registry.boundsOf(TourAnchor.HOME_HERO_BREAKDOWN))
        registry.remove(TourAnchor.HOME_HERO_BREAKDOWN)
        assertEquals(null, registry.boundsOf(TourAnchor.HOME_HERO_BREAKDOWN))

        // Quick-add spotlight corner radius stays concentric with 12dp button + 6dp padding
        assertEquals(18f, tourSpotlightCornerRadiusDp(TourAnchor.HOME_ADD_BUTTON), 0.01f)

        // Top anchor near status bar places tooltip below and stays inside safe top/bottom insets
        val topAnchorPlacement = computeTourTooltipPlacement(
            screenWidthPx = 1080f,
            screenHeightPx = 1920f,
            safeLeftPx = 0f,
            safeTopPx = 120f,
            safeRightPx = 0f,
            safeBottomPx = 140f,
            marginPx = 48f,
            gapPx = 30f,
            maxBubbleWidthPx = 960f,
            arrowWidthPx = 48f,
            cornerRadiusPx = 42f,
            estimatedHeightPx = 500f,
            spotlightRect = Rect(800f, 150f, 1040f, 280f)
        )
        assertFalse(topAnchorPlacement.placeAbove)
        assertTrue(topAnchorPlacement.bubbleY >= 120f + 48f)
        assertTrue(topAnchorPlacement.bubbleX + topAnchorPlacement.bubbleWidthPx <= 1080f - 48f + 0.5f)
        assertTrue(topAnchorPlacement.arrowCenterXInBubblePx <= topAnchorPlacement.bubbleWidthPx - 42f)

        // Bottom anchor near nav bar places tooltip above and respects safe top margin in short landscape
        val landscapePlacement = computeTourTooltipPlacement(
            screenWidthPx = 2200f,
            screenHeightPx = 900f,
            safeLeftPx = 96f,
            safeTopPx = 64f,
            safeRightPx = 96f,
            safeBottomPx = 72f,
            marginPx = 32f,
            gapPx = 24f,
            maxBubbleWidthPx = 900f,
            arrowWidthPx = 48f,
            cornerRadiusPx = 42f,
            estimatedHeightPx = 480f,
            spotlightRect = Rect(1850f, 700f, 2020f, 820f)
        )
        assertTrue(landscapePlacement.placeAbove)
        assertTrue(landscapePlacement.bubbleY >= 64f + 32f)
        assertTrue(landscapePlacement.bubbleX + landscapePlacement.bubbleWidthPx <= 2200f - 96f - 32f + 0.5f)
    }

    @Test
    fun tourAndCopy_avoidEmDashesAndJargonInAllLanguages() {
        val allPacks = listOf(
            IndonesianStrings,
            EnglishStrings,
            MalayStrings,
            ChineseSimplifiedStrings,
            FrenchStrings,
            GermanStrings,
            PortugueseBrazilStrings
        )
        allPacks.forEach { pack ->
            val tourTexts = listOf(
                pack.tourStep1Title,
                pack.tourStep1Body,
                pack.tourStep2Title,
                pack.tourStep2Body,
                pack.tourStep3Title,
                pack.tourStep3Body,
                pack.tourStep4Title,
                pack.tourStep4Body,
                pack.tourStep5Title,
                pack.tourStep5Body
            )
            assertTrue(pack.tourStep1Title.isNotBlank())
            assertTrue(pack.tourStep5Body.isNotBlank())
            assertTrue(pack.tourStepCounter(1, 5).contains("1"))
            tourTexts.forEach { text ->
                assertFalse("Em dash found in UI copy (${pack.language}): $text", text.contains('—'))
            }
        }
        assertFalse(IndonesianStrings.tourStep4Body.contains("chip", ignoreCase = true))
    }
}
