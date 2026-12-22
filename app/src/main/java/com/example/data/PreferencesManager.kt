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

private val Context.animeVerseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "animeverse_prefs"
)

class PreferencesManager(private val context: Context) {

    private val darkModeKey = booleanPreferencesKey("dark_mode")
    private val searchHistoryKey = stringPreferencesKey("search_history")
    private val newsletterEmailKey = stringPreferencesKey("newsletter_email")

    val darkModeFlow: Flow<Boolean> = context.animeVerseDataStore.data.map { prefs ->
        prefs[darkModeKey] ?: true
    }

    val searchHistoryFlow: Flow<List<String>> = context.animeVerseDataStore.data.map { prefs ->
        prefs[searchHistoryKey]
            ?.split("||")
            ?.filter { it.isNotBlank() }
            ?: emptyList()
    }

    val newsletterEmailFlow: Flow<String?> = context.animeVerseDataStore.data.map { prefs ->
        prefs[newsletterEmailKey]
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.animeVerseDataStore.edit { prefs ->
            prefs[darkModeKey] = enabled
        }
    }

    suspend fun addSearchQuery(query: String) {
        val cleaned = query.trim()
        if (cleaned.length < 2) return
        context.animeVerseDataStore.edit { prefs ->
            val current = prefs[searchHistoryKey]
                ?.split("||")
                ?.filter { it.isNotBlank() }
                ?.toMutableList()
                ?: mutableListOf()
            current.removeAll { it.equals(cleaned, ignoreCase = true) }
            current.add(0, cleaned)
            prefs[searchHistoryKey] = current.take(8).joinToString("||")
        }
    }

    suspend fun clearSearchHistory() {
        context.animeVerseDataStore.edit { prefs ->
            prefs.remove(searchHistoryKey)
        }
    }

    suspend fun saveNewsletterEmail(email: String) {
        context.animeVerseDataStore.edit { prefs ->
            prefs[newsletterEmailKey] = email.trim()
        }
    }
}
