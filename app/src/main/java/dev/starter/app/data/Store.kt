package dev.starter.app.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dev.starter.app.domain.*
import kotlinx.coroutines.flow.map

private val Context.settings by preferencesDataStore("settings")

class Store(context: Context) {
    private val data = context.applicationContext.settings
    // These wire keys survive refactors. Never persist an enum ordinal.
    private val count = intPreferencesKey("count")
    private val theme = stringPreferencesKey("theme")
    private val intro = booleanPreferencesKey("introduced")

    val snapshots = data.data.map { prefs ->
        Snapshot(prefs[count] ?: 0, Appearance.from(prefs[theme]), prefs[intro] ?: false)
    }

    suspend fun increment(delta: Int) {
        data.edit { it[count] = nextTotal(it[count] ?: 0, delta) }
    }
    suspend fun setTheme(value: Appearance) { data.edit { it[theme] = value.key } }
    suspend fun completeGuide() { data.edit { it[intro] = true } }
}
