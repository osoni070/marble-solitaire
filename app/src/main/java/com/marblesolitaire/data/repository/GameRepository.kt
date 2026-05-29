package com.marblesolitaire.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "marble_solitaire")

/** Persists the last-used player names so the setup screen can prefill them. */
class GameRepository(private val context: Context) {

    private object Keys {
        val NAME1 = stringPreferencesKey("player1_name")
        val NAME2 = stringPreferencesKey("player2_name")
    }

    val playerNames: Flow<Pair<String, String>> = context.dataStore.data.map { p ->
        (p[Keys.NAME1] ?: "") to (p[Keys.NAME2] ?: "")
    }

    suspend fun savePlayerNames(name1: String, name2: String) {
        context.dataStore.edit {
            it[Keys.NAME1] = name1
            it[Keys.NAME2] = name2
        }
    }
}
