package com.kiwan.percentpro

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "percent_pro")

class HistoryStore(private val context: Context) {
    private val keyHistory = stringPreferencesKey("history")
    private val separator = "\n"
    private val maxEntries = 20

    val flow: Flow<List<String>> = context.dataStore.data.map { p ->
        p[keyHistory]?.split(separator)?.filter { it.isNotBlank() } ?: emptyList()
    }

    suspend fun add(entry: String) {
        context.dataStore.edit { p ->
            val current = p[keyHistory]?.split(separator)?.filter { it.isNotBlank() } ?: emptyList()
            val next = (listOf(entry) + current).take(maxEntries)
            p[keyHistory] = next.joinToString(separator)
        }
    }

    suspend fun clear() {
        context.dataStore.edit { p -> p.remove(keyHistory) }
    }
}
