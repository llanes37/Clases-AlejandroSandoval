package com.curso.pmdm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.curso.pmdm.ui.theme.PmdmCursoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PmdmCursoTheme {
                AppPmdm()
            }
        }
    }
}

// ==============================================================
// Navegación principal del proyecto de prácticas
// ==============================================================

data class EntradaLeccion(
    val ruta: String,
    val numero: String,
    val titulo: String,
    val icono: ImageVector,
    val disponible: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPmdm() {
    val navController = rememberNavController()

    val lecciones = listOf(
        EntradaLeccion("l03", "L03", "Compose Basics", Icons.Default.Brush),
        EntradaLeccion("l04", "L04", "MVVM y UI State", Icons.Default.AccountTree),
        EntradaLeccion("l05", "L05", "Navigation", Icons.Default.Route),
        EntradaLeccion("l06", "L06", "Listas y Rendimiento", Icons.Default.List),
        EntradaLeccion("l07", "L07", "API con Retrofit", Icons.Default.Cloud),
        EntradaLeccion("l08", "L08", "Coroutines y Flow", Icons.Default.Stream),
        EntradaLeccion("l09", "L09", "Room Database", Icons.Default.Storage),
        EntradaLeccion("l10", "L10", "Offline First", Icons.Default.WifiOff),
        EntradaLeccion("l11", "L11", "Testing", Icons.Default.BugReport),
        EntradaLeccion("l12", "L12", "Build y APK", Icons.Default.Android),
        EntradaLeccion("l13", "L13", "Permisos", Icons.Default.Lock),
        EntradaLeccion("l14", "L14", "Multimedia", Icons.Default.PhotoCamera)
    )

    NavHost(navController = navController, startDestination = "menu") {

        composable("menu") {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("PMDM 2º DAM — Proyecto de Prácticas") },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Proyecto base de prácticas",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Selecciona una lección para ver los ejemplos y completar los TODOs. " +
                                    "Lee el README.md de cada lección antes de empezar.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    items(lecciones) { leccion ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (leccion.disponible) navController.navigate(leccion.ruta)
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(leccion.icono, null, Modifier.size(28.dp))
                                    }
                                }
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(leccion.numero, style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary)
                                    Text(leccion.titulo, style = MaterialTheme.typography.titleSmall)
                                }
                                Icon(Icons.Default.ChevronRight, null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // ? Cada composable aquí conecta con la lección correspondiente
        // ? Sustituye el placeholder por la pantalla real de la lección

        composable("l03") { PantallaLeccionPlaceholder("03", "Compose Basics") { navController.popBackStack() } }
        composable("l04") { PantallaLeccionPlaceholder("04", "MVVM y UI State") { navController.popBackStack() } }
        composable("l05") { PantallaLeccionPlaceholder("05", "Navigation") { navController.popBackStack() } }
        composable("l06") { PantallaLeccionPlaceholder("06", "Listas y Rendimiento") { navController.popBackStack() } }
        composable("l07") { PantallaLeccionPlaceholder("07", "API con Retrofit") { navController.popBackStack() } }
        composable("l08") { PantallaLeccionPlaceholder("08", "Coroutines y Flow") { navController.popBackStack() } }
        composable("l09") { PantallaLeccionPlaceholder("09", "Room Database") { navController.popBackStack() } }
        composable("l10") { PantallaLeccionPlaceholder("10", "Offline First") { navController.popBackStack() } }
        composable("l11") { PantallaLeccionPlaceholder("11", "Testing") { navController.popBackStack() } }
        composable("l12") { PantallaLeccionPlaceholder("12", "Build y APK") { navController.popBackStack() } }
        composable("l13") { PantallaLeccionPlaceholder("13", "Permisos") { navController.popBackStack() } }
        composable("l14") { PantallaLeccionPlaceholder("14", "Multimedia") { navController.popBackStack() } }
    }
}

// ==============================================================
// Pantalla placeholder para cada lección
// Sustitúyela por la pantalla real del archivo lessons/LeccionXX.kt
// ==============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLeccionPlaceholder(numero: String, titulo: String, onVolver: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("L$numero — $titulo") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.Code,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(24.dp))
            Text("Lección $numero", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(
                "Abre el archivo de referencia:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "lessons/$numero-${titulo.lowercase().replace(" ", "-")}/${numero}_${titulo.replace(" ", "")}.kt",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Copia los composables que necesites aquí y completa los TODO.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
