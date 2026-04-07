package com.example.simon.ui.navegacio

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable
@Serializable
object DestinacioTauler

@Serializable
object DestinacioPreferencies

@Serializable
data class DestinacioPantallaResultats(val rondes: Int)

data class OpcioDrawer<T:Any>(
    val ruta: T,
    val iconaNoSeleccionada: ImageVector,
    val iconaSeleccionada: ImageVector,
    val titol: String,
    val mostraInsignia: Boolean = false
)

val opcionsDrawer = listOf(
    OpcioDrawer(
        ruta = DestinacioTauler,
        iconaNoSeleccionada = Icons.Outlined.PlayCircle,
        iconaSeleccionada = Icons.Filled.PlayArrow,
        titol = "Joc Simon"
    ),
    OpcioDrawer(
        ruta = DestinacioPreferencies,
        iconaNoSeleccionada = Icons.Outlined.Settings,
        iconaSeleccionada = Icons.Filled.Settings,
        titol = "Preferències"
    )
)