package com.kaimonostock.personal.rebuild.appearance

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kaimonostock.personal.rebuild.inventory.AppMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kaimono_settings")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val DISPLAY_SIZE = stringPreferencesKey("display_size")
        val INVENTORY_COLUMNS = intPreferencesKey("inventory_columns")
        val APP_MODE = stringPreferencesKey("app_mode")
        val INITIAL_SAMPLES_INSERTED = booleanPreferencesKey("initial_samples_inserted")
    }

    val appearanceSettingsFlow: Flow<AppearanceSettings> = context.dataStore.data.map { preferences ->
        AppearanceSettings(
            textSize = TextSize.fromValue(preferences[Keys.TEXT_SIZE] ?: "STANDARD"),
            displaySize = DisplaySize.fromValue(preferences[Keys.DISPLAY_SIZE] ?: "STANDARD"),
            inventoryColumns = preferences[Keys.INVENTORY_COLUMNS] ?: 1
        )
    }

    val appModeFlow: Flow<AppMode> = context.dataStore.data.map { preferences ->
        val saved = preferences[Keys.APP_MODE] ?: "SIMPLE"
        AppMode.fromValue(saved) ?: AppMode.SIMPLE
    }

    suspend fun isInitialSamplesInserted(): Boolean {
        val preferences = context.dataStore.data.first()
        return preferences[Keys.INITIAL_SAMPLES_INSERTED] ?: false
    }

    suspend fun setInitialSamplesInserted(inserted: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[Keys.INITIAL_SAMPLES_INSERTED] = inserted
        }
    }

    suspend fun setTextSize(textSize: TextSize) {
        context.dataStore.edit { preferences ->
            preferences[Keys.TEXT_SIZE] = textSize.name
        }
    }

    suspend fun setDisplaySize(displaySize: DisplaySize) {
        context.dataStore.edit { preferences ->
            preferences[Keys.DISPLAY_SIZE] = displaySize.name
        }
    }

    suspend fun setInventoryColumns(columns: Int) {
        context.dataStore.edit { preferences ->
            preferences[Keys.INVENTORY_COLUMNS] = if (columns == 2) 2 else 1
        }
    }

    suspend fun setAppMode(mode: AppMode) {
        context.dataStore.edit { preferences ->
            preferences[Keys.APP_MODE] = mode.name
        }
    }
}
