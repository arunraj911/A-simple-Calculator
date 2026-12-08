package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppPalette
import com.example.ui.theme.KeypadShape
import com.example.ui.theme.ThemeConfig
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.calqDataStore: DataStore<Preferences> by preferencesDataStore(name = "calq_preferences")

class ThemePreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_PALETTE = stringPreferencesKey("theme_palette")
        val KEYPAD_SHAPE = stringPreferencesKey("keypad_shape")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")

        val CURRENCY_FROM = stringPreferencesKey("currency_from")
        val CURRENCY_TO = stringPreferencesKey("currency_to")
        val CACHED_RATES_JSON = stringPreferencesKey("cached_rates_json")
        val CACHED_RATES_TIMESTAMP = longPreferencesKey("cached_rates_timestamp")
        val CACHED_RATES_DATE = stringPreferencesKey("cached_rates_date")
    }

    val themeConfig: Flow<ThemeConfig> = context.calqDataStore.data.map { prefs ->
        ThemeConfig(
            mode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            palette = prefs[Keys.THEME_PALETTE]?.let { runCatching { AppPalette.valueOf(it) }.getOrNull() }
                ?: AppPalette.COBALT,
            keyShape = prefs[Keys.KEYPAD_SHAPE]?.let { runCatching { KeypadShape.valueOf(it) }.getOrNull() }
                ?: KeypadShape.SQUIRCLE,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
        )
    }

    val currencyPair: Flow<Pair<String, String>> = context.calqDataStore.data.map { prefs ->
        val from = prefs[Keys.CURRENCY_FROM] ?: "USD"
        val to = prefs[Keys.CURRENCY_TO] ?: "EUR"
        from to to
    }

    val cachedRates: Flow<CachedRatesSnapshot?> = context.calqDataStore.data.map { prefs ->
        val json = prefs[Keys.CACHED_RATES_JSON] ?: return@map null
        val timestamp = prefs[Keys.CACHED_RATES_TIMESTAMP] ?: 0L
        val dateLabel = prefs[Keys.CACHED_RATES_DATE] ?: ""
        CachedRatesSnapshot(json = json, updatedAtMillis = timestamp, dateLabel = dateLabel)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.calqDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setPalette(palette: AppPalette) {
        context.calqDataStore.edit { it[Keys.THEME_PALETTE] = palette.name }
    }

    suspend fun setKeypadShape(shape: KeypadShape) {
        context.calqDataStore.edit { it[Keys.KEYPAD_SHAPE] = shape.name }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.calqDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setCurrencyPair(from: String, to: String) {
        context.calqDataStore.edit {
            it[Keys.CURRENCY_FROM] = from
            it[Keys.CURRENCY_TO] = to
        }
    }

    suspend fun saveCachedRates(json: String, dateLabel: String, updatedAtMillis: Long) {
        context.calqDataStore.edit {
            it[Keys.CACHED_RATES_JSON] = json
            it[Keys.CACHED_RATES_DATE] = dateLabel
            it[Keys.CACHED_RATES_TIMESTAMP] = updatedAtMillis
        }
    }
}

data class CachedRatesSnapshot(
    val json: String,
    val updatedAtMillis: Long,
    val dateLabel: String
)
