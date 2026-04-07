package com.example.simon.ui.pantalles.joc

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.simon.ui.preferencias.PreferencesDataStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class ViewModelJoc(application: Application) : AndroidViewModel(application) {

    var estat by mutableStateOf(value = EstatJoc())
        private set

    private val preferences = PreferencesDataStore(application)

    private val colors: List<Color> = mutableListOf<Color>(
        Color("#1B5E20", "#00FF00", "Verd", 1),
        Color("#B71C1C", "#FF0000", "Vermell", 2),
        Color("#F9A825", "#FFFF00", "Groc", 3),
        Color("#0D47A1", "#0000FF", "Blau", 4)
    )
    private var timerJob: Job? = null

    private val _navegacioEvent = Channel<String>()
    val navegacioEvent = _navegacioEvent.receiveAsFlow()

    init {
        carregarPreferencias()

    }

    fun iniciarJoc() {

        estat = estat.copy(
            sequencia = emptyList(),
            checkUsuari = 0,
            errada = false,
            estatActual = Estats.ESPERA,
            colorEnces = null
        )

        augmentarSequencia()
    }
    private fun carregarPreferencias() {
        viewModelScope.launch {
            preferences.nomFlow().collect { nouNom ->
                estat = estat.copy(nomUsuari = nouNom)
            }
        }
        viewModelScope.launch {
            preferences.tempsEsperaFlow().collect { nouTempsEspera ->
                estat = estat.copy(tempsEspera = nouTempsEspera)
            }
        }
        viewModelScope.launch {
            preferences.tempsEncesFlow().collect { nouTempsEnces ->
                estat = estat.copy(tempsEnces = nouTempsEnces)
            }
        }
    }

    fun compararColorSeleccionat(colorSeleccionat: Int) {
        timerJob?.cancel()
        if (estat.sequencia[estat.checkUsuari].idColor == colorSeleccionat) {
            if (estat.checkUsuari == estat.sequencia.size - 1) {
                estat = estat.copy(checkUsuari = 0)
                augmentarSequencia()
            } else {

                estat = estat.copy(checkUsuari = estat.checkUsuari + 1)
                comptaEnrere()
            }
        } else {
            estat = estat.copy(errada = true, estatActual = Estats.PERDUT)
            viewModelScope.launch {
                perdrePartida()
            }
        }
    }

    private fun augmentarSequencia() {
        val llistaNova = estat.sequencia.toMutableList()
        llistaNova.add(this.colors.random())

        estat = estat.copy(sequencia = llistaNova.toList())

        viewModelScope.launch {
            mostrarSequencia()
        }
    }

    private suspend fun mostrarSequencia() {
        estat = estat.copy(estatActual = Estats.MOSTRANT_SEQUENCIA)
        for (color in estat.sequencia) {
            estat = estat.copy(colorEnces = color.idColor)
            delay(estat.tempsEnces)
            estat = estat.copy(colorEnces = null)
            delay(estat.tempsEspera)
        }
        estat = estat.copy(estatActual = Estats.TORN_USUARI)
        comptaEnrere()
    }

    private fun comptaEnrere() {

        timerJob?.cancel()


        timerJob = viewModelScope.launch {
            var tempsRestant = 3000L
            val interval = 50L

            while (tempsRestant > 0) {
                delay(interval)
                tempsRestant -= interval

                estat = estat.copy(tempsPerClicar = tempsRestant / 3000f)
            }

            perdrePartida()
        }
    }

    fun perdrePartida() {
        timerJob?.cancel()
        estat = estat.copy(
            errada = true,
            estatActual = Estats.PERDUT,
            colorEnces = null
        )
        viewModelScope.launch {
            _navegacioEvent.send("PANTALLA_RESULTATS")
        }
    }
}

data class Color(
    val colorApagat: String,
    val colorEnces: String,
    val nomColor: String,
    val idColor: Int,
)

data class EstatJoc(
    val nomUsuari: String = "Convidat",
    val tempsEspera: Long = 200,
    val tempsEnces: Long = 600,
    val estatActual: Estats = Estats.ESPERA,
    val sequencia: List<Color> = emptyList(),
    val estaJugant: Boolean = false,
    val errada: Boolean = false,
    val checkUsuari: Int = 0,
    val colorEnces: Int? = null,
    var tempsPerClicar : Float = 1f
)

enum class Estats {
    ESPERA, MOSTRANT_SEQUENCIA, TORN_USUARI, PERDUT
}