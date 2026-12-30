package id.catat.hutang.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AppLanguage {
    SYSTEM,
    ID,
    EN,
    MS,
    ZH_CN,
    FR,
    DE,
    PT_BR
}

enum class CurrencyOption(
    val code: String,
    val symbol: String,
    val label: String,
    val usesDotSeparator: Boolean
) {
    IDR("IDR", "Rp", "Rupiah Indonesia (Rp)", true),
    MYR("MYR", "RM", "Ringgit Malaysia (RM)", false),
    SGD("SGD", "S$", "Dolar Singapura (S$)", false),
    USD("USD", "$", "Dolar AS ($)", false),
    EUR("EUR", "€", "Euro (€)", true);

    companion object {
        fun fromCode(code: String?): CurrencyOption =
            entries.firstOrNull { it.code == code } ?: IDR
    }
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val currencyCode: String = CurrencyOption.IDR.code,
    val autoCompleteOnFullPayment: Boolean = true,
    val pinHash: String? = null,
    val biometricEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val hasCompletedTour: Boolean = false
) {
    val currency: CurrencyOption
        get() = CurrencyOption.fromCode(currencyCode)

    val isPinEnabled: Boolean
        get() = !pinHash.isNullOrBlank()

    val isBiometricActive: Boolean
        get() = isPinEnabled && biometricEnabled
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val AUTO_COMPLETE = booleanPreferencesKey("auto_complete_on_full_payment")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val HAS_COMPLETED_TOUR = booleanPreferencesKey("has_completed_tour")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
            }.getOrDefault(ThemeMode.SYSTEM),
            language = runCatching {
                AppLanguage.valueOf(prefs[Keys.APP_LANGUAGE] ?: AppLanguage.SYSTEM.name)
            }.getOrDefault(AppLanguage.SYSTEM),
            currencyCode = prefs[Keys.CURRENCY_CODE] ?: CurrencyOption.IDR.code,
            autoCompleteOnFullPayment = prefs[Keys.AUTO_COMPLETE] ?: true,
            pinHash = prefs[Keys.PIN_HASH]?.takeIf { it.isNotBlank() },
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 9,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            hasCompletedTour = prefs[Keys.HAS_COMPLETED_TOUR] ?: false
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun setCurrencyCode(code: String) {
        context.dataStore.edit { it[Keys.CURRENCY_CODE] = CurrencyOption.fromCode(code).code }
    }

    suspend fun setAutoComplete(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_COMPLETE] = enabled }
    }

    suspend fun setPin(rawPin: String) {
        context.dataStore.edit { it[Keys.PIN_HASH] = hashPin(rawPin) }
    }

    suspend fun clearPin() {
        context.dataStore.edit {
            it.remove(Keys.PIN_HASH)
            it[Keys.BIOMETRIC_ENABLED] = false
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setTourCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.HAS_COMPLETED_TOUR] = completed }
    }

    companion object {
        private const val PIN_SALT = "catat_hutang_pin_v1:"

        fun hashPin(rawPin: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest((PIN_SALT + rawPin).toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }

        fun verifyPin(rawPin: String, storedHash: String?): Boolean {
            if (storedHash.isNullOrBlank()) return true
            return hashPin(rawPin) == storedHash
        }
    }
}
