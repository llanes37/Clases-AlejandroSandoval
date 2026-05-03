// ==============================================================
// LECCIÓN 06 — Listas y Rendimiento
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Código de referencia para Android Studio.
// ==============================================================

package com.curso.pmdm.lesson06

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class Producto(val id: Int, val nombre: String, val categoria: String, val precio: Double, val imagen: String = "")

// ==============================================================
//! CONCEPTO 1: LazyColumn vs Column normal
// ==============================================================

// ? Column renderiza TODOS los elementos aunque no sean visibles → lento con muchos elementos
// ? LazyColumn renderiza solo los elementos VISIBLES → rápido con cualquier cantidad

@Composable
fun ListaProductos(productos: List<Producto>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)  // espacio entre items
    ) {
        // ? key = identificador único de cada item
        // * SIN key: Compose no sabe qué cambió y re-renderiza todo
        // * CON key: Compose sabe exactamente qué item cambió → recomposiciones mínimas
        items(
            items = productos,
            key = { it.id }  // SIEMPRE usa key en listas de datos reales
        ) { producto ->
            TarjetaProducto(producto = producto)
        }
    }
}

// ==============================================================
//! CONCEPTO 2: Estados de lista
// ==============================================================

sealed class EstadoLista<out T> {
    object Cargando : EstadoLista<Nothing>()
    data class Exito<T>(val items: List<T>) : EstadoLista<T>()
    data class Error(val mensaje: String) : EstadoLista<Nothing>()
    object Vacio : EstadoLista<Nothing>()
}

@Composable
fun <T> ListaConEstados(
    estado: EstadoLista<T>,
    onReintentar: () -> Unit,
    itemContent: @Composable (T) -> Unit
) {
    when (estado) {
        EstadoLista.Cargando -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        EstadoLista.Vacio -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No hay elementos", style = MaterialTheme.typography.titleMedium)
                    Text("Vuelve más tarde", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        is EstadoLista.Error -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(estado.mensaje)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onReintentar) { Text("Reintentar") }
                }
            }
        }
        is EstadoLista.Exito -> {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(estado.items) { item -> itemContent(item) }
            }
        }
    }
}

// ==============================================================
//! CONCEPTO 3: Sticky Headers (cabeceras pegajosas)
// ==============================================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListaAgrupada(productos: List<Producto>) {
    val porCategoria = remember(productos) {
        productos.groupBy { it.categoria }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        porCategoria.forEach { (categoria, items) ->
            // ? stickyHeader se queda pegado en la parte superior al hacer scroll
            stickyHeader(key = categoria) {
                Surface(color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = categoria,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
            items(items, key = { it.id }) { producto ->
                TarjetaProducto(producto)
            }
        }
    }
}

// ==============================================================
//! CONCEPTO 4: Pull to Refresh
// ==============================================================

// ? Requiere: implementation("androidx.compose.material:material:1.6.0")
// ? O usa la versión M3 experimental

// @OptIn(ExperimentalMaterial3Api::class)
// @Composable
// fun ListaConPullRefresh(
//     productos: List<Producto>,
//     sincronizando: Boolean,
//     onRefresh: () -> Unit
// ) {
//     val pullRefreshState = rememberPullToRefreshState()
//     if (pullRefreshState.isRefreshing) { LaunchedEffect(true) { onRefresh() } }
//     if (!sincronizando) { LaunchedEffect(true) { pullRefreshState.endRefresh() } }
//
//     Box(Modifier.pullToRefresh(sincronizando, pullRefreshState)) {
//         ListaProductos(productos)
//         PullToRefreshContainer(state = pullRefreshState, modifier = Modifier.align(Alignment.TopCenter))
//     }
// }

// ==============================================================
//! CONCEPTO 5: LazyRow — lista horizontal
// ==============================================================

@Composable
fun ListaHorizontal(productos: List<Producto>) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(productos, key = { it.id }) { producto ->
            Card(modifier = Modifier.width(160.dp).height(200.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📦", style = MaterialTheme.typography.displaySmall)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(producto.nombre, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                    Text("${producto.precio}€", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

// ==============================================================
//! CONCEPTO 6: Optimizaciones clave de rendimiento
// ==============================================================

// ? derivedStateOf: solo recalcula cuando cambian los inputs relevantes
// ? Evita cálculos innecesarios en cada recomposición

@Composable
fun FiltroOptimizado(productos: List<Producto>, filtro: String) {
    // ? SIN derivedStateOf (MAL): recalcula en CADA recomposición
    // val filtrados = productos.filter { it.categoria == filtro }

    // ? CON derivedStateOf (BIEN): recalcula SOLO cuando cambian productos o filtro
    val filtrados by remember(productos, filtro) {
        derivedStateOf { productos.filter { it.categoria == filtro } }
    }

    LazyColumn {
        items(filtrados, key = { it.id }) { TarjetaProducto(it) }
    }
}

// ? remember(key): recuerda el valor mientras key no cambie
// ? Útil para transformaciones costosas de listas

@Composable
fun ListaConRecuerdo(productos: List<Producto>) {
    // ? Solo ordena cuando cambia 'productos', no en cada recomposición
    val ordenados = remember(productos) {
        productos.sortedBy { it.nombre }
    }

    LazyColumn {
        items(ordenados, key = { it.id }) { TarjetaProducto(it) }
    }
}

// ==============================================================
//! CONCEPTO 7: Componente de item reutilizable
// ==============================================================

@Composable
fun TarjetaProducto(producto: Producto) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("📦", style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleSmall)
                Text(producto.categoria, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${producto.precio}€", style = MaterialTheme.typography.titleMedium)
        }
    }
}

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Implementa una lista de contactos con sticky headers agrupados
//         por la primera letra del nombre (A, B, C...). Cada contacto muestra
//         avatar con iniciales, nombre completo y teléfono.

// TODO 2: Añade pull-to-refresh a la ListaProductos. El refresh simula
//         una llamada de 2 segundos y añade 3 productos nuevos a la lista.

// TODO 3: Implementa un "infinite scroll": cuando el usuario llega al último
//         elemento de la lista, carga automáticamente 10 más.
//         Pista: usa LazyListState y derivedStateOf para detectar el final.
