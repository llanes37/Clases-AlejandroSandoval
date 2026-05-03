// ==============================================================
// LECCIÓN 04 — MVVM y UI State
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Código de referencia para Android Studio.
//       Archivo en proyecto: app/src/main/java/com/curso/pmdm/lesson04/
// ==============================================================

package com.curso.pmdm.lesson04

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ==============================================================
//! CONCEPTO 1: El problema sin arquitectura
// ==============================================================

// ? MAL: todo mezclado en el composable
// ? - Lógica de negocio en la UI
// ? - Estado disperso (múltiples remember)
// ? - Difícil de testear
// ? - Se pierde al rotar el dispositivo

// @Composable
// fun PantallaMal() {
//     var datos by remember { mutableStateOf<List<String>>(emptyList()) }
//     var cargando by remember { mutableStateOf(false) }
//     var error by remember { mutableStateOf<String?>(null) }
//     LaunchedEffect(Unit) {
//         cargando = true
//         // llamada a la API directamente en la UI ❌
//         try { datos = api.getDatos() } catch (e: Exception) { error = e.message }
//         cargando = false
//     }
// }

// ==============================================================
//! CONCEPTO 2: Modelo de datos
// ==============================================================

data class Tarea(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val completada: Boolean = false
)

// ==============================================================
//! CONCEPTO 3: UiState — los estados posibles de la pantalla
// ==============================================================

// ? OPCIÓN A: Sealed class → estados mutuamente excluyentes
// ? Úsala cuando la pantalla solo puede estar en UN estado a la vez

sealed class TareasUiState {
    object Cargando : TareasUiState()
    data class Exito(val tareas: List<Tarea>) : TareasUiState()
    data class Error(val mensaje: String) : TareasUiState()
    object Vacio : TareasUiState()
}

// ? OPCIÓN B: Data class → múltiples campos de estado simultáneos
// ? Úsala cuando varios campos pueden cambiar independientemente

data class TareasUiStateData(
    val tareas: List<Tarea> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val filtro: FiltroTarea = FiltroTarea.TODAS,
    val textoBusqueda: String = ""
) {
    // ? Propiedades derivadas calculadas a partir del estado
    val tareasFiltradas: List<Tarea> get() = tareas
        .filter { tarea ->
            when (filtro) {
                FiltroTarea.TODAS     -> true
                FiltroTarea.PENDIENTES -> !tarea.completada
                FiltroTarea.COMPLETADAS -> tarea.completada
            }
        }
        .filter { tarea ->
            textoBusqueda.isEmpty() ||
            tarea.titulo.contains(textoBusqueda, ignoreCase = true)
        }

    val estaVacio: Boolean get() = !cargando && error == null && tareasFiltradas.isEmpty()
    val hayError: Boolean get() = error != null
}

enum class FiltroTarea { TODAS, PENDIENTES, COMPLETADAS }

// ==============================================================
//! CONCEPTO 4: Eventos one-shot (navegación, Snackbar)
// ==============================================================

sealed class TareaEvento {
    data class MostrarSnackbar(val mensaje: String) : TareaEvento()
    data class NavegaraDetalle(val tareaId: Int) : TareaEvento()
    object NavegaraCrear : TareaEvento()
}

// ==============================================================
//! CONCEPTO 5: ViewModel — contiene la lógica, sobrevive a rotaciones
// ==============================================================

class TareasViewModel : ViewModel() {

    //! Estado principal (privado para escritura, público para lectura)
    private val _uiState = MutableStateFlow(TareasUiStateData())
    val uiState: StateFlow<TareasUiStateData> = _uiState.asStateFlow()

    // ? Repositorio simulado — en un proyecto real vendrá inyectado
    private val repositorio = TareasRepositorioFake()

    init {
        cargarTareas()
    }

    //! Carga de datos
    fun cargarTareas() {
        viewModelScope.launch {
            // ? update {} es thread-safe para modificar MutableStateFlow
            _uiState.update { it.copy(cargando = true, error = null) }

            try {
                // ? delay simula llamada a red o base de datos
                val tareas = repositorio.obtenerTareas()
                _uiState.update { it.copy(tareas = tareas, cargando = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, error = "Error al cargar: ${e.message}")
                }
            }
        }
    }

    //! Acciones del usuario
    fun toggleTarea(tareaId: Int) {
        _uiState.update { estado ->
            estado.copy(
                tareas = estado.tareas.map { tarea ->
                    if (tarea.id == tareaId) tarea.copy(completada = !tarea.completada)
                    else tarea
                }
            )
        }
    }

    fun eliminarTarea(tareaId: Int) {
        _uiState.update { estado ->
            estado.copy(tareas = estado.tareas.filter { it.id != tareaId })
        }
    }

    fun setFiltro(filtro: FiltroTarea) {
        _uiState.update { it.copy(filtro = filtro) }
    }

    fun setBusqueda(texto: String) {
        _uiState.update { it.copy(textoBusqueda = texto) }
    }
}

// ==============================================================
//! CONCEPTO 6: Repositorio (capa de datos)
// ==============================================================

// ? En un proyecto real este sería la clase que accede a Room + API
// ? Para esta lección usamos datos simulados
class TareasRepositorioFake {
    suspend fun obtenerTareas(): List<Tarea> {
        delay(1000)  // simula latencia de red/base de datos
        return listOf(
            Tarea(1, "Estudiar Compose", "Ver la lección 03 y hacer los ejercicios"),
            Tarea(2, "Crear ViewModel", "Implementar el patrón MVVM", completada = true),
            Tarea(3, "Aprender Room", "Lección 09 — base de datos local"),
            Tarea(4, "Hacer el Proyecto 1", "App de tareas completa con CRUD"),
            Tarea(5, "Estudiar Retrofit", "Lección 07 — consumo de APIs")
        )
    }
}

// ==============================================================
//! CONCEPTO 7: UI que observa el ViewModel
// ==============================================================

@Composable
fun PantallaTareas(
    viewModel: TareasViewModel = viewModel()
) {
    // ? collectAsState convierte StateFlow en State que Compose puede observar
    // ? Compose se re-ejecuta automáticamente cuando el estado cambia
    val estado by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {

        // Campo de búsqueda
        OutlinedTextField(
            value = estado.textoBusqueda,
            onValueChange = viewModel::setBusqueda,
            label = { Text("Buscar tarea") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        // Filtros
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FiltroTarea.values().forEach { filtro ->
                FilterChip(
                    selected = estado.filtro == filtro,
                    onClick = { viewModel.setFiltro(filtro) },
                    label = { Text(filtro.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Contenido según el estado
        when {
            estado.cargando -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            estado.hayError -> {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(estado.error ?: "Error desconocido")
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = viewModel::cargarTareas) { Text("Reintentar") }
                }
            }
            estado.estaVacio -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay tareas. ¡Crea una!")
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(estado.tareasFiltradas, key = { it.id }) { tarea ->
                        TarjetaTarea(
                            tarea = tarea,
                            onToggle = { viewModel.toggleTarea(tarea.id) },
                            onEliminar = { viewModel.eliminarTarea(tarea.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaTarea(
    tarea: Tarea,
    onToggle: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = tarea.completada, onCheckedChange = { onToggle() })
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tarea.titulo, style = MaterialTheme.typography.titleSmall)
                Text(
                    tarea.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEliminar) {
                Text("✕", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Añade al ViewModel la acción 'agregarTarea(titulo: String, descripcion: String)'
//         y conéctala a un formulario en la UI con validación (título no vacío).

// TODO 2: Añade al UiState un campo 'tareaSeleccionada: Tarea?'
//         y una acción 'seleccionarTarea(id: Int)' en el ViewModel.

// TODO 3: Implementa el conteo de tareas pendientes y completadas
//         como propiedades derivadas del UiState, y muéstralas en la cabecera de la pantalla.
