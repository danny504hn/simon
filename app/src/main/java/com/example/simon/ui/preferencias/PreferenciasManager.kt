package com.example.simon.ui.preferencias

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

val EXAMPLE_COUNTER = intPreferencesKey("example_counter")
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

val NOM_USUARI = stringPreferencesKey("nom_usuari")
val TEMPS_ENCES = longPreferencesKey("temps_ences")
val TEMPS_ESPERA = longPreferencesKey("temps_espera")

class PreferencesDataStore(private val context: Context) {


    fun nomFlow() = context.dataStore.data.map { preferences ->

        preferences[NOM_USUARI] ?: "Usuari"
    }
    suspend fun guardarNom(nom: String) {
        context.dataStore.edit { preferences ->
            preferences[NOM_USUARI] = nom
        }
    }


    fun tempsEncesFlow() = context.dataStore.data.map { preferences ->
        preferences[TEMPS_ENCES] ?: 600L
    }
    suspend fun guardarTempsEnces(temps: Float){
        context.dataStore.edit { preferences ->
            preferences[TEMPS_ENCES] = temps.toLong()
        }
    }

    fun tempsEsperaFlow() = context.dataStore.data.map { preferences ->
        preferences[TEMPS_ESPERA] ?: 200L
    }
    suspend fun guardarTempsEspera(temps: Float){
        context.dataStore.edit { preferences ->
            preferences[TEMPS_ESPERA] = temps.toLong()
        }
    }
}

