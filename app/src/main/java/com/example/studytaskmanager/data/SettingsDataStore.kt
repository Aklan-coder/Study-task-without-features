package com.example.studytaskmanager.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Available sort orders for the task list. Persisted by name in DataStore. */
enum class SortOrder { DUE_DATE, PRIORITY, CATEGORY }

// Single DataStore instance for the whole app (file: settings.preferences_pb)
private val Context.dataStore by preferencesDataStore(name = "settings")

/**
 * Jetpack DataStore wrapper - this is the app's "local storage" component
 * (preferences stored on device disk), separate from the Room database.
 *
 * Stores:
 *  - Dark mode on/off
 *  - Default sort order for the task list
 */
class SettingsDataStore(private val context: Context) {

    companion object {
        private val DARK_MODE = booleanPreferencesKey("dark_mode")
        private val SORT_ORDER = stringPreferencesKey("sort_order")
    }

    val darkMode: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[DARK_MODE] ?: false }

    val sortOrder: Flow<SortOrder> = context.dataStore.data
        .map { prefs ->
            val saved = prefs[SORT_ORDER] ?: SortOrder.DUE_DATE.name
            runCatching { SortOrder.valueOf(saved) }.getOrDefault(SortOrder.DUE_DATE)
        }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[DARK_MODE] = enabled }
    }

    suspend fun setSortOrder(order: SortOrder) {
        context.dataStore.edit { it[SORT_ORDER] = order.name }
    }
}
