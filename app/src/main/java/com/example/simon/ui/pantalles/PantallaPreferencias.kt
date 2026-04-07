package com.example.simon.ui.pantalles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.simon.ui.preferencias.PreferencesDataStore
import kotlinx.coroutines.launch

@Composable
fun PantallaPreferencies() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { PreferencesDataStore(context) }

    val nomActual by prefs.nomFlow().collectAsState(initial = "Cargando...")

    var nomUsuari by rememberSaveable { mutableStateOf("")}
    var tempsEsperaUsuari by rememberSaveable{mutableStateOf(200F)}
    var tempsEncesUsuari by rememberSaveable {mutableStateOf(600F) }

    Column (modifier = Modifier
        .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center){
        Text("Hola, $nomActual")
        TextField(
            value = nomUsuari,
            onValueChange ={ nomUsuari = it},
            singleLine = true
        )
        Button(onClick = {
            scope.launch {
                prefs.guardarNom(nomUsuari)
            }
        }) {
            Text("Guardar Nombre")
        }
        
        //Slider
        Text("Selecciona el temps d'espera")
        Slider(
            value = tempsEsperaUsuari,
            onValueChange = {tempsEsperaUsuari = it},
            valueRange = 200f..2000f
        )
        Button(onClick = {
            scope.launch {
                prefs.guardarTempsEspera(tempsEsperaUsuari)
            }
        }){
            Text("Guardar temps espera")
        }


        Text("Selecciona el temps d'ences")
        Slider(
            value = tempsEncesUsuari,
            onValueChange = {tempsEncesUsuari = it},
            valueRange = 200f..2000f
        )
        Button(onClick = {
            scope.launch {
                prefs.guardarTempsEnces(tempsEncesUsuari)
            }
        }){
            Text("Guardar temps Ences")
        }
    }

}