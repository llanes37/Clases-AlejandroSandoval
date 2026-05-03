// ==============================================================
// LECCIÓN 05 — Navigation Compose
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Código de referencia para Android Studio.
//
// DEPENDENCIAS en app/build.gradle.kts:
//   implementation("androidx.navigation:navigation-compose:2.7.7")
// ==============================================================

package com.curso.pmdm.lesson05

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.*
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*

// ==============================================================
//! CONCEPTO 1: Rutas definidas como sealed class (type-safe)
// ==============================================================

// ? Usando sealed class evitas errores de tipeo en las rutas (Strings)
// ? Es la forma recomendada — fácil de mantener y refactorizar

sealed class Pantalla(val ruta: String) {
    object Inicio : Pantalla("inicio")
    object Lista : Pantalla("lista")
    object Detalle : Pantalla("detalle/{itemId}") {
        // ? Función helper para construir la ruta con argumentos
        fun conId(itemId: Int) = "detalle/$itemId"
    }
    object Crear : Pantalla("crear")
    object Perfil : Pantalla("perfil")
}

// ==============================================================
//! CONCEPTO 2: NavHost — donde viven todas las pantallas
// ==============================================================

@Composable
fun AppNavigation() {
    // ? NavController gestiona la pila de pantallas (back stack)
    val navController = rememberNavController()

    // ? NavHost define el grafo de navegación
    NavHost(
        navController = navController,
        startDestination = Pantalla.Inicio.ruta  // pantalla inicial
    ) {
        // ? Cada composable(...) define una "destino" de navegación

        composable(Pantalla.Inicio.ruta) {
            PantallaInicio(
                onIrALista = { navController.navigate(Pantalla.Lista.ruta) }
            )
        }

        composable(Pantalla.Lista.ruta) {
            PantallaLista(
                onIrADetalle = { id -> navController.navigate(Pantalla.Detalle.conId(id)) },
                onIrACrear = { navController.navigate(Pantalla.Crear.ruta) },
                onVolver = { navController.popBackStack() }
            )
        }

        // ? Ruta con argumentos: {itemId} es el placeholder
        composable(
            route = Pantalla.Detalle.ruta,
            arguments = listOf(
                navArgument("itemId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            // ? Recuperar el argumento del back stack
            val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0

            PantallaDetalle(
                itemId = itemId,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Pantalla.Crear.ruta) {
            PantallaCrear(
                onGuardar = {
                    // ? popBackStack vuelve a la pantalla anterior
                    navController.popBackStack()
                },
                onCancelar = { navController.popBackStack() }
            )
        }
    }
}

// ==============================================================
//! CONCEPTO 3: Bottom Navigation Bar
// ==============================================================

// ? Para apps con navegación por pestañas en la parte inferior

data class ItemNavInferior(
    val pantalla: Pantalla,
    val etiqueta: String,
    val iconoSeleccionado: androidx.compose.ui.graphics.vector.ImageVector,
    val iconoNoSeleccionado: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun AppConBottomNav() {
    val navController = rememberNavController()

    val itemsNavInferior = listOf(
        ItemNavInferior(Pantalla.Inicio, "Inicio", Icons.Filled.Home, Icons.Filled.Home),
        ItemNavInferior(Pantalla.Lista, "Lista", Icons.Filled.List, Icons.Filled.List),
        ItemNavInferior(Pantalla.Perfil, "Perfil", Icons.Filled.Person, Icons.Filled.Person)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                // ? currentBackStackEntryAsState observa el destino actual
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val destinoActual = navBackStackEntry?.destination

                itemsNavInferior.forEach { item ->
                    val seleccionado = destinoActual?.hierarchy?.any {
                        it.route == item.pantalla.ruta
                    } == true

                    NavigationBarItem(
                        icon = {
                            Icon(
                                if (seleccionado) item.iconoSeleccionado else item.iconoNoSeleccionado,
                                contentDescription = item.etiqueta
                            )
                        },
                        label = { Text(item.etiqueta) },
                        selected = seleccionado,
                        onClick = {
                            navController.navigate(item.pantalla.ruta) {
                                // ? Evita crear múltiples instancias del mismo destino
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Pantalla.Inicio.ruta,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Pantalla.Inicio.ruta) { PantallaInicio(onIrALista = {}) }
            composable(Pantalla.Lista.ruta) { PantallaLista(onIrADetalle = {}, onIrACrear = {}, onVolver = {}) }
            composable(Pantalla.Perfil.ruta) { PantallaPerfil() }
        }
    }
}

// ==============================================================
//! CONCEPTO 4: Pantallas de ejemplo
// ==============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(onIrALista: () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Inicio") }) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Pantalla de inicio", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onIrALista) { Text("Ir a la lista") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLista(
    onIrADetalle: (Int) -> Unit,
    onIrACrear: () -> Unit,
    onVolver: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lista") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onIrACrear) {
                Icon(Icons.Default.Add, "Crear")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            repeat(5) { i ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    onClick = { onIrADetalle(i + 1) }
                ) {
                    Text("Elemento ${i + 1}", modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalle(itemId: Int, onVolver: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle #$itemId") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text("Mostrando detalle del elemento $itemId")
        }
    }
}

@Composable
fun PantallaCrear(onGuardar: () -> Unit, onCancelar: () -> Unit) {
    var texto by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(value = texto, onValueChange = { texto = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onCancelar, modifier = Modifier.weight(1f)) { Text("Cancelar") }
            Button(onClick = onGuardar, modifier = Modifier.weight(1f)) { Text("Guardar") }
        }
    }
}

@Composable
fun PantallaPerfil() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Pantalla de perfil")
    }
}

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Añade una pantalla 'Configuracion' al grafo de navegación.
//         Accede a ella desde el TopAppBar de la pantalla de Lista con un icono de ajustes.

// TODO 2: Pasa 2 argumentos a la pantalla Detalle: itemId (Int) y nombreItem (String).
//         Muéstralos en la pantalla de detalle.

// TODO 3: Implementa el back stack correctamente en el BottomNavigation
//         de forma que al volver atrás, cada pestaña recuerde su posición.
