package id.catat.hutang

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import id.catat.hutang.data.preferences.UserPreferences
import id.catat.hutang.ui.screens.PinEntryState
import id.catat.hutang.ui.screens.PinSetupState
import id.catat.hutang.ui.screens.appendDigit
import id.catat.hutang.ui.screens.biometricSettingUiState
import id.catat.hutang.ui.screens.deleteLastDigit
import id.catat.hutang.ui.screens.submit
import id.catat.hutang.util.BiometricAuthHelper
import id.catat.hutang.util.BiometricAvailability
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PinLockFlowTest {

    private fun typePin(
        initialEntry: PinEntryState,
        pin: String,
        onPinComplete: (String) -> String?
    ): PinEntryState {
        var state = initialEntry
        for (ch in pin) {
            state = state.appendDigit(ch.toString(), onPinComplete)
        }
        return state
    }

    @Test
    fun pinSetup_clearsDigitsWhenAdvancingToConfirmationAndCompletesWithoutManualDelete() {
        var setupState = PinSetupState()
        var savedPin: String? = null
        val onPinComplete: (String) -> String? = { pin ->
            val result = setupState.submit(pin)
            setupState = result.nextState
            result.nextState.confirmedPin?.let { savedPin = it }
            result.errorMessage
        }

        var entryState = typePin(PinEntryState(), "1234", onPinComplete)
        assertTrue(setupState.isConfirmStep)
        assertEquals("1234", setupState.firstPin)
        assertEquals("", entryState.digits)
        assertNull(entryState.errorMessage)
        assertNull(savedPin)

        entryState = typePin(entryState, "1234", onPinComplete)
        assertEquals("1234", savedPin)
        assertEquals("", entryState.digits)
        assertNull(entryState.errorMessage)
        assertFalse(setupState.isConfirmStep)
    }

    @Test
    fun pinSetup_resetsToFirstStepAndShowsErrorWhenConfirmationMismatches() {
        var setupState = PinSetupState()
        val onPinComplete: (String) -> String? = { pin ->
            val result = setupState.submit(pin)
            setupState = result.nextState
            result.errorMessage
        }

        var entryState = typePin(PinEntryState(), "1234", onPinComplete)
        assertTrue(setupState.isConfirmStep)
        assertEquals("", entryState.digits)

        entryState = typePin(entryState, "9876", onPinComplete)
        assertFalse(setupState.isConfirmStep)
        assertNull(setupState.firstPin)
        assertNull(setupState.confirmedPin)
        assertEquals("", entryState.digits)
        assertEquals("PIN tidak cocok, ulangi dari awal", entryState.errorMessage)

        entryState = entryState.appendDigit("4", onPinComplete)
        assertEquals("4", entryState.digits)
        assertNull(entryState.errorMessage)
    }

    @Test
    fun pinEntry_deleteLastDigitRemovesOnlyOneDigitAndHandlesEmptyInput() {
        val empty = PinEntryState().deleteLastDigit()
        assertEquals("", empty.digits)

        var state = PinEntryState()
            .appendDigit("1") { null }
            .appendDigit("2") { null }
            .deleteLastDigit()
        assertEquals("1", state.digits)

        state = state
            .appendDigit("3") { null }
            .appendDigit("4") { null }
            .appendDigit("5") { pin ->
                if (pin == "1345") null else "Salah"
            }
        assertEquals("", state.digits)
        assertNull(state.errorMessage)
    }

    @Test
    fun userPreferences_biometricIsActiveOnlyWhenPinIsEnabled() {
        val noPin = UserPreferences(pinHash = null, biometricEnabled = true)
        assertFalse(noPin.isPinEnabled)
        assertFalse(noPin.isBiometricActive)

        val pinOnly = UserPreferences(pinHash = "hash", biometricEnabled = false)
        assertTrue(pinOnly.isPinEnabled)
        assertFalse(pinOnly.isBiometricActive)

        val pinAndBiometric = UserPreferences(pinHash = "hash", biometricEnabled = true)
        assertTrue(pinAndBiometric.isPinEnabled)
        assertTrue(pinAndBiometric.isBiometricActive)
    }

    @Test
    fun biometricAuthHelper_mapsAvailabilityStatusesAndErrorMessages() {
        assertEquals(
            BiometricAvailability.AVAILABLE,
            BiometricAuthHelper.mapBiometricStatus(BiometricManager.BIOMETRIC_SUCCESS)
        )
        assertEquals(
            BiometricAvailability.NOT_ENROLLED,
            BiometricAuthHelper.mapBiometricStatus(BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED)
        )
        assertEquals(
            BiometricAvailability.UNAVAILABLE,
            BiometricAuthHelper.mapBiometricStatus(BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE)
        )

        assertNull(BiometricAuthHelper.mapErrorMessage(BiometricPrompt.ERROR_NEGATIVE_BUTTON, "Gunakan PIN"))
        assertNull(BiometricAuthHelper.mapErrorMessage(BiometricPrompt.ERROR_USER_CANCELED, "Dibatalkan"))
        assertNull(BiometricAuthHelper.mapErrorMessage(BiometricPrompt.ERROR_CANCELED, ""))
        assertEquals(
            "Terlalu banyak percobaan sidik jari. Gunakan PIN.",
            BiometricAuthHelper.mapErrorMessage(BiometricPrompt.ERROR_LOCKOUT, "Too many attempts")
        )
        assertEquals(
            "Sensor kotor",
            BiometricAuthHelper.mapErrorMessage(BiometricPrompt.ERROR_HW_UNAVAILABLE, "Sensor kotor")
        )
        assertEquals(
            "Verifikasi sidik jari gagal. Gunakan PIN.",
            BiometricAuthHelper.mapErrorMessage(BiometricPrompt.ERROR_HW_UNAVAILABLE, "")
        )
    }

    @Test
    fun biometricSettingUiState_reflectsPinAndHardwareAvailability() {
        val requiresPin = biometricSettingUiState(
            isPinEnabled = false,
            biometricEnabled = true,
            availability = BiometricAvailability.AVAILABLE
        )
        assertFalse(requiresPin.enabled)
        assertFalse(requiresPin.checked)
        assertEquals("Aktifkan PIN aplikasi terlebih dahulu", requiresPin.subtitle)

        val unavailable = biometricSettingUiState(
            isPinEnabled = true,
            biometricEnabled = false,
            availability = BiometricAvailability.UNAVAILABLE
        )
        assertFalse(unavailable.enabled)
        assertFalse(unavailable.checked)
        assertEquals("Perangkat tidak mendukung sensor biometrik", unavailable.subtitle)

        val notEnrolled = biometricSettingUiState(
            isPinEnabled = true,
            biometricEnabled = false,
            availability = BiometricAvailability.NOT_ENROLLED
        )
        assertFalse(notEnrolled.enabled)
        assertFalse(notEnrolled.checked)
        assertEquals("Belum ada sidik jari terdaftar di pengaturan perangkat", notEnrolled.subtitle)

        val readyOff = biometricSettingUiState(
            isPinEnabled = true,
            biometricEnabled = false,
            availability = BiometricAvailability.AVAILABLE
        )
        assertTrue(readyOff.enabled)
        assertFalse(readyOff.checked)

        val readyOn = biometricSettingUiState(
            isPinEnabled = true,
            biometricEnabled = true,
            availability = BiometricAvailability.AVAILABLE
        )
        assertTrue(readyOn.enabled)
        assertTrue(readyOn.checked)
    }
}
