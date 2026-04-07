package com.example.simon.ui.navegacio

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.simon.ui.pantalles.PantallaPreferencies
import com.example.simon.ui.pantalles.joc.Tauler
import com.example.simon.ui.pantalles.PantallaResultats

@Composable
fun GrafDeNavegacio(
    controladorDeNavegacio: NavHostController = rememberNavController(),
    paddingValues: PaddingValues = PaddingValues(0.dp)
) {
    NavHost(
        navController = controladorDeNavegacio,
        startDestination = DestinacioTauler,
        modifier = Modifier.padding(paddingValues)
    ) {
        composable<DestinacioTauler> {
            Tauler(navController = controladorDeNavegacio)
        }

        composable<DestinacioPreferencies> {
            PantallaPreferencies()
        }

        composable<DestinacioPantallaResultats> { backStackEntry ->
            val destino = backStackEntry.toRoute<DestinacioPantallaResultats>()

            PantallaResultats(
                rondes = destino.rondes,
                onTornaAIntertar = {
                    controladorDeNavegacio.navigate(DestinacioTauler) {
                        popUpTo(DestinacioTauler) { inclusive = true }
                    }
                }
            )
        }
    }
}