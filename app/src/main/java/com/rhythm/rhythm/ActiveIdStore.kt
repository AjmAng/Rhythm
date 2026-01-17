package com.rhythm.rhythm

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class ActiveIdStore(
    private val context: Context
){
    private val Context.selectedDataStore by preferencesDataStore(
        name = "selected_rhythm"
    )

    private val keySelectedId = longPreferencesKey("selected_id")

    /* 写：任何地方直接调 */
    suspend fun saveSelectedId(id: Long) {
        context.selectedDataStore.edit { it[keySelectedId] = id }
    }

    suspend fun readSelectedId() : Long? =
        context.selectedDataStore.data.map { it[keySelectedId] }.firstOrNull()
}



