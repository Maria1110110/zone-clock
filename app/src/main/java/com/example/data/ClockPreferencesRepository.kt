package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.clockDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "zone_clock_preferences"
)

data class ClockPreferences(
    val selectedZoneId: String = DEFAULT_PRIMARY_ZONE,
    val favoriteZoneIds: List<String> = DEFAULT_FAVORITE_ZONES,
    val is24Hour: Boolean = true,
    val showSeconds: Boolean = true,
    val showAnalogClock: Boolean = true,
    val showShamsiDate: Boolean = true,
    val usePersianDigits: Boolean = false,
    val showStatusBarClock: Boolean = false,
    val language: AppLanguage = AppLanguage.FA
) {
    companion object {
        const val DEFAULT_PRIMARY_ZONE = "Australia/Sydney"
        val DEFAULT_FAVORITE_ZONES = listOf(
            "Australia/Sydney",
            "Australia/Melbourne",
            "Asia/Tehran",
            "America/New_York",
            "Europe/London"
        )
    }
}

/**
 * Persists the user's selected primary timezone, ordered favorite cities, and display toggles
 * in Jetpack DataStore, while synchronously mirroring widget-relevant values to SharedPreferences
 * so the Android Home Screen Widget can update instantly and reliably even after process death.
 */
class ClockPreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_ZONE_ID = stringPreferencesKey("selected_zone_id")
        val FAVORITE_ZONE_IDS = stringPreferencesKey("favorite_zone_ids_ordered")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_ANALOG_CLOCK = booleanPreferencesKey("show_analog_clock")
        val SHOW_SHAMSI_DATE = booleanPreferencesKey("show_shamsi_date")
        val USE_PERSIAN_DIGITS = booleanPreferencesKey("use_persian_digits")
        val SHOW_STATUS_BAR_CLOCK = booleanPreferencesKey("show_status_bar_clock")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val preferencesFlow: Flow<ClockPreferences> = context.clockDataStore.data.map { prefs ->
        val primary = prefs[Keys.SELECTED_ZONE_ID] ?: ClockPreferences.DEFAULT_PRIMARY_ZONE
        val rawFavorites = prefs[Keys.FAVORITE_ZONE_IDS]
        val favorites = if (rawFavorites == null) {
            ClockPreferences.DEFAULT_FAVORITE_ZONES
        } else {
            rawFavorites.split(DELIMITER).filter { it.isNotBlank() }.distinct()
        }
        ClockPreferences(
            selectedZoneId = primary,
            favoriteZoneIds = favorites,
            is24Hour = prefs[Keys.IS_24_HOUR] ?: true,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
            showAnalogClock = prefs[Keys.SHOW_ANALOG_CLOCK] ?: true,
            showShamsiDate = prefs[Keys.SHOW_SHAMSI_DATE] ?: true,
            usePersianDigits = prefs[Keys.USE_PERSIAN_DIGITS] ?: false,
            showStatusBarClock = prefs[Keys.SHOW_STATUS_BAR_CLOCK] ?: false,
            language = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE])
        )
    }

    suspend fun selectPrimaryZone(zoneId: String) {
        context.clockDataStore.edit { prefs ->
            prefs[Keys.SELECTED_ZONE_ID] = zoneId
            val current = parseFavorites(prefs[Keys.FAVORITE_ZONE_IDS])
            if (zoneId !in current) {
                prefs[Keys.FAVORITE_ZONE_IDS] = (listOf(zoneId) + current).joinToString(DELIMITER)
            }
        }
        syncWidgetMirror(selectedZoneId = zoneId)
    }

    suspend fun toggleFavoriteZone(zoneId: String) {
        context.clockDataStore.edit { prefs ->
            val current = parseFavorites(prefs[Keys.FAVORITE_ZONE_IDS]).toMutableList()
            if (zoneId in current) {
                current.remove(zoneId)
            } else {
                current.add(zoneId)
            }
            prefs[Keys.FAVORITE_ZONE_IDS] = current.joinToString(DELIMITER)
        }
    }

    suspend fun addFavoriteZone(zoneId: String) {
        context.clockDataStore.edit { prefs ->
            val current = parseFavorites(prefs[Keys.FAVORITE_ZONE_IDS]).toMutableList()
            if (zoneId !in current) {
                current.add(zoneId)
                prefs[Keys.FAVORITE_ZONE_IDS] = current.joinToString(DELIMITER)
            }
        }
    }

    suspend fun removeFavoriteZone(zoneId: String) {
        context.clockDataStore.edit { prefs ->
            val current = parseFavorites(prefs[Keys.FAVORITE_ZONE_IDS]).toMutableList()
            current.remove(zoneId)
            prefs[Keys.FAVORITE_ZONE_IDS] = current.joinToString(DELIMITER)
        }
    }

    suspend fun set24Hour(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.IS_24_HOUR] = enabled }
        syncWidgetMirror(is24Hour = enabled)
    }

    suspend fun setShowSeconds(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.SHOW_SECONDS] = enabled }
    }

    suspend fun setShowAnalogClock(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.SHOW_ANALOG_CLOCK] = enabled }
    }

    suspend fun setShowShamsiDate(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.SHOW_SHAMSI_DATE] = enabled }
        syncWidgetMirror(showShamsiDate = enabled)
    }

    suspend fun setUsePersianDigits(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.USE_PERSIAN_DIGITS] = enabled }
        syncWidgetMirror(usePersianDigits = enabled)
    }

    suspend fun setShowStatusBarClock(enabled: Boolean) {
        context.clockDataStore.edit { it[Keys.SHOW_STATUS_BAR_CLOCK] = enabled }
        syncWidgetMirror(showStatusBarClock = enabled)
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.clockDataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
        syncWidgetMirror(language = language)
    }

    private fun parseFavorites(raw: String?): List<String> {
        if (raw == null) return ClockPreferences.DEFAULT_FAVORITE_ZONES
        return raw.split(DELIMITER).filter { it.isNotBlank() }.distinct()
    }

    private fun syncWidgetMirror(
        selectedZoneId: String? = null,
        is24Hour: Boolean? = null,
        showShamsiDate: Boolean? = null,
        usePersianDigits: Boolean? = null,
        showStatusBarClock: Boolean? = null,
        language: AppLanguage? = null
    ) {
        val sp = context.getSharedPreferences(WIDGET_PREFS_NAME, Context.MODE_PRIVATE)
        val editor = sp.edit()
        selectedZoneId?.let { editor.putString(KEY_WIDGET_ZONE_ID, it) }
        is24Hour?.let { editor.putBoolean(KEY_WIDGET_24H, it) }
        showShamsiDate?.let { editor.putBoolean(KEY_WIDGET_SHAMSI, it) }
        usePersianDigits?.let { editor.putBoolean(KEY_WIDGET_PERSIAN_DIGITS, it) }
        showStatusBarClock?.let { editor.putBoolean(KEY_STATUS_BAR_ENABLED, it) }
        language?.let { editor.putString(KEY_WIDGET_LANGUAGE, it.code) }
        editor.apply()
    }

    companion object {
        private const val DELIMITER = "|"
        const val WIDGET_PREFS_NAME = "zone_clock_widget_mirror"
        const val KEY_WIDGET_ZONE_ID = "widget_zone_id"
        const val KEY_WIDGET_24H = "widget_is_24h"
        const val KEY_WIDGET_SHAMSI = "widget_show_shamsi"
        const val KEY_WIDGET_PERSIAN_DIGITS = "widget_persian_digits"
        const val KEY_STATUS_BAR_ENABLED = "status_bar_clock_enabled"
        const val KEY_WIDGET_LANGUAGE = "widget_language"

        fun isStatusBarClockEnabled(context: Context): Boolean {
            val sp = context.getSharedPreferences(WIDGET_PREFS_NAME, Context.MODE_PRIVATE)
            return sp.getBoolean(KEY_STATUS_BAR_ENABLED, false)
        }

        fun readWidgetSnapshot(context: Context): WidgetClockConfig {
            val sp = context.getSharedPreferences(WIDGET_PREFS_NAME, Context.MODE_PRIVATE)
            return WidgetClockConfig(
                zoneId = sp.getString(KEY_WIDGET_ZONE_ID, ClockPreferences.DEFAULT_PRIMARY_ZONE)
                    ?: ClockPreferences.DEFAULT_PRIMARY_ZONE,
                is24Hour = sp.getBoolean(KEY_WIDGET_24H, true),
                showShamsiDate = sp.getBoolean(KEY_WIDGET_SHAMSI, true),
                usePersianDigits = sp.getBoolean(KEY_WIDGET_PERSIAN_DIGITS, false),
                language = AppLanguage.fromCode(sp.getString(KEY_WIDGET_LANGUAGE, AppLanguage.FA.code))
            )
        }
    }
}

data class WidgetClockConfig(
    val zoneId: String,
    val is24Hour: Boolean,
    val showShamsiDate: Boolean,
    val usePersianDigits: Boolean,
    val language: AppLanguage = AppLanguage.FA
)
