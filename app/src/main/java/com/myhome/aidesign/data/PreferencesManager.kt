package com.myhome.aidesign.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.myhome.aidesign.models.LanguageOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "my_home_ai_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        private val KEY_LANGUAGE_SELECTED = booleanPreferencesKey("language_selected")
        private val KEY_LANGUAGE_CODE = stringPreferencesKey("language_code")

        val supportedLanguages = listOf(
            LanguageOption("en", "English", "English", "\uD83C\uDDFA\uD83C\uDDF8"),
            LanguageOption("ur", "Urdu", "\u0627\u0631\u062F\u0648", "\uD83C\uDDF5\uD83C\uDDF0"),
            LanguageOption("ar", "Arabic", "\u0627\u0644\u0639\u0631\u0628\u064A\u0629", "\uD83C\uDDF8\uD83C\uDDE6"),
            LanguageOption("es", "Spanish", "Espa\u00F1ol", "\uD83C\uDDEA\uD83C\uDDF8"),
            LanguageOption("fr", "French", "Fran\u00E7ais", "\uD83C\uDDEB\uD83C\uDDF7"),
            LanguageOption("de", "German", "Deutsch", "\uD83C\uDDE9\uD83C\uDDEA"),
            LanguageOption("it", "Italian", "Italiano", "\uD83C\uDDEE\uD83C\uDDF9"),
            LanguageOption("pt", "Portuguese", "Portugu\u00EAs", "\uD83C\uDDF5\uD83C\uDDF9"),
            LanguageOption("tr", "Turkish", "T\u00FCrk\u00E7e", "\uD83C\uDDF9\uD83C\uDDF7")
        )
    }

    val isLanguageSelected: Flow<Boolean> = context.appDataStore.data.map { prefs ->
        prefs[KEY_LANGUAGE_SELECTED] ?: false
    }

    val selectedLanguageCode: Flow<String> = context.appDataStore.data.map { prefs ->
        prefs[KEY_LANGUAGE_CODE] ?: "en"
    }

    suspend fun saveLanguage(code: String) {
        context.appDataStore.edit { prefs ->
            prefs[KEY_LANGUAGE_CODE] = code
            prefs[KEY_LANGUAGE_SELECTED] = true
        }
    }
}