package com.example.simon.ui.pantalles.joc

import android.media.MediaPlayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.graphics.toColorInt
import androidx.navigation.NavHostController
import com.example.simon.R
import com.example.simon.ui.navegacio.DestinacioPantallaResultats

@Composable
fun Tauler(viewModel: ViewModelJoc = viewModel(),navController: NavHostController) {
    val estat = viewModel.estat
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(Color.Gray)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        LaunchedEffect(Unit) {
            viewModel.navegacioEvent.collect { esdeveniment ->
                if (esdeveniment == "PANTALLA_RESULTATS") {
                    navController.navigate(
                        DestinacioPantallaResultats(rondes = viewModel.estat.sequencia.size)
                    )
                }
            }
        }

        val sons = remember {
            listOf(
                MediaPlayer.create(context, R.raw.green),
                MediaPlayer.create(context, R.raw.blue),
                MediaPlayer.create(context, R.raw.red),
                MediaPlayer.create(context, R.raw.yellow),
                MediaPlayer.create(context, R.raw.wrong)
            )
        }

        LaunchedEffect(estat.colorEnces) {
            estat.colorEnces?.let { id ->
                if (id in 1..4) {

                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)


                    sons[id - 1]?.apply {
                        seekTo(0)
                        start()
                    }
                }
            }
        }


        Text(text = "Jugador: ${estat.nomUsuari}", style = MaterialTheme.typography.headlineSmall)
        Text(text = "Ronda: ${estat.sequencia.size}", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(24.dp))

        if (estat.estatActual == Estats.TORN_USUARI) {
            LinearProgressIndicator(
                progress = { estat.tempsPerClicar },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .padding(horizontal = 20.dp),
                color = if (estat.tempsPerClicar < 0.3f) Color.Red else Color.Green
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotoSimon(idColor = 1, colorHex = "#00FF00", estat = estat) { viewModel.compararColorSeleccionat(1) }
                BotoSimon(idColor = 2, colorHex = "#FF0000", estat = estat) { viewModel.compararColorSeleccionat(2) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotoSimon(idColor = 3, colorHex = "#FFFF00", estat = estat) { viewModel.compararColorSeleccionat(3) }
                BotoSimon(idColor = 4, colorHex = "#0000FF", estat = estat) { viewModel.compararColorSeleccionat(4) }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (estat.estatActual == Estats.ESPERA || estat.estatActual == Estats.PERDUT) {
            Button(onClick = { viewModel.iniciarJoc() }) {
                Text("COMENÇAR PARTIDA")
            }
        }

        if (estat.errada) {
            Text("HAS PERDUT!", style = MaterialTheme.typography.displaySmall, color = Color.Red)
        }
        if(estat.estatActual == Estats.TORN_USUARI){
            Text("ES EL TEU TORN")
        }
    }
}



@Composable
fun BotoSimon(
    idColor: Int,
    colorHex: String,
    estat: EstatJoc,
    onClick: () -> Unit
) {

    val estaEnces = estat.colorEnces == idColor
    val colorBase = Color(colorHex.toColorInt())


    val opacitat = if (estaEnces) 1f else 0.3f

    Button(
        onClick = onClick,
        modifier = Modifier
            .size(130.dp)
            .padding(4.dp),
        shape = CircleShape,
        border = if (estat.estatActual == Estats.TORN_USUARI)
            BorderStroke(4.dp, colorBase.copy(alpha = 0.5f))
        else null,

        colors = ButtonDefaults.buttonColors(
            containerColor = colorBase.copy(alpha = opacitat),
            contentColor = Color.White,
            disabledContainerColor = colorBase.copy(alpha = opacitat)
        ),
        enabled = estat.estatActual == Estats.TORN_USUARI
    ) {
        Text(
            text = idColor.toString(),
            style = MaterialTheme.typography.headlineLarge,
            color = if (estaEnces) Color.White else Color.Transparent
        )
    }
}