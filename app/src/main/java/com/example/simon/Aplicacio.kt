package com.example.simon


import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.simon.ui.navegacio.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun Aplicacio() {
    val controladorDeNavegacio = rememberNavController()
    val ambitCorrutina = rememberCoroutineScope()
    val estatDrawer = rememberDrawerState(initialValue = DrawerValue.Closed)
    val rutaActual by controladorDeNavegacio.currentBackStackEntryAsState()
    val destinacioActual = rutaActual?.destination

    CalaixDeNavegacio(controladorDeNavegacio, ambitCorrutina, estatDrawer, rutaActual, destinacioActual)
}

@Composable
fun CalaixDeNavegacio(
    controladorDeNavegacio: NavHostController,
    ambitCorrutina: CoroutineScope,
    estatDrawer: DrawerState,
    rutaActual: NavBackStackEntry?,
    destinacioActual: NavDestination?
) {
    ModalNavigationDrawer(
        drawerState = estatDrawer,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                windowInsets = WindowInsets(left = 24.dp, right = 24.dp, top = 48.dp)
            ) {

                Icon(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().aspectRatio(3F),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(Modifier.height(24.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer)
                Spacer(Modifier.height(24.dp))

                opcionsDrawer.forEach { opcio ->
                    NavigationDrawerItem(
                        label = { Text(opcio.titol) },
                        selected = destinacioActual?.hierarchy?.any { it.hasRoute(opcio.ruta::class) } == true,
                        icon = {
                            val icona = if (destinacioActual?.hierarchy?.any { it.hasRoute(opcio.ruta::class) } == true)
                                opcio.iconaSeleccionada else opcio.iconaNoSeleccionada
                            Icon(imageVector = icona, contentDescription = null)
                        },
                        onClick = {
                            ambitCorrutina.launch { estatDrawer.close() }
                            controladorDeNavegacio.navigate(opcio.ruta) {
                                popUpTo(controladorDeNavegacio.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        },

        gesturesEnabled = esPotObrirElDrawer(destinacioActual)
    ) {
        Bastida(
            destinacioActual = destinacioActual,
            controladorDeNavegacio = controladorDeNavegacio,
            ambitCorrutina = ambitCorrutina,
            estatDrawer = estatDrawer
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Bastida(
    destinacioActual: NavDestination?,
    controladorDeNavegacio: NavHostController,
    ambitCorrutina: CoroutineScope,
    estatDrawer: DrawerState
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Simon Montilivi") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    if (esPotObrirElDrawer(destinacioActual)) {
                        IconButton(onClick = {
                            ambitCorrutina.launch {
                                if (estatDrawer.isClosed) estatDrawer.open() else estatDrawer.close()
                            }
                        }) {
                            Icon(imageVector = Icons.Default.Menu, contentDescription = null)
                        }
                    } else {
                        IconButton(onClick = { controladorDeNavegacio.navigateUp() }) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                        }
                    }
                }
            )
        }
    ) { paddingValues ->

        GrafDeNavegacio(
            controladorDeNavegacio = controladorDeNavegacio,
            paddingValues = paddingValues
        )
    }
}

private fun esPotObrirElDrawer(destinacioActual: NavDestination?) = listOf(
    DestinacioTauler::class,
    DestinacioPreferencies::class
).any { destinacioActual?.hasRoute(it) ?: true }