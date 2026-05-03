# Lección 04 — MVVM y UI State

> **Archivo de código:** `04_MVVM_UiState.kt` — referencia para Android Studio
> **Proyecto:** `templates/proyecto-base-android/` → `lecciones/Leccion04MVVM.kt`

---

## Objetivos

- Entender por qué necesitamos arquitectura en una app Android
- Implementar el patrón MVVM correctamente
- Crear un ViewModel que sobreviva a la rotación de pantalla
- Modelar todos los estados de la UI con sealed class y data class
- Conectar ViewModel con Compose usando StateFlow y collectAsState
- Separar completamente la lógica de negocio de la UI

---

## 1. El problema sin arquitectura

```kotlin
// ❌ MAL — todo mezclado en el Composable
@Composable
fun PantallaMal() {
    var usuarios by remember { mutableStateOf<List<Usuario>>(emptyList()) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        cargando = true
        try {
            usuarios = api.getUsuarios()   // llamada de red directa en la UI ❌
        } catch (e: Exception) {
            error = e.message
        }
        cargando = false
    }
    // ...
}
```

**Problemas:**
- La lógica de negocio vive en la UI → imposible de testear
- El estado se pierde al rotar la pantalla (remember no sobrevive a rotaciones)
- Múltiples estados booleanos → fácil llegar a combinaciones inválidas (ej: `cargando=true` y `error!=null`)
- Si cambia el modelo de datos, hay que modificar la UI

---

## 2. Arquitectura MVVM

```
┌─────────────────────────────────┐
│           VIEW (UI)             │
│    Composables — solo muestran  │
│    lo que el ViewModel expone   │
└───────────────┬─────────────────┘
                │ observa (collectAsState)
                ▼
┌─────────────────────────────────┐
│         VIEWMODEL               │
│  Mantiene el estado de la UI    │
│  Procesa eventos del usuario    │
│  Sobrevive a cambios de config  │
│  Expone StateFlow<UiState>      │
└───────────────┬─────────────────┘
                │ llama a
                ▼
┌─────────────────────────────────┐
│      MODEL / REPOSITORY         │
│  Accede a datos (API, Room)     │
│  Lógica de negocio pura         │
│  No sabe nada de la UI          │
└─────────────────────────────────┘
```

---

## 3. ViewModel — el controlador que sobrevive a rotaciones

```kotlin
// Extiende ViewModel de Jetpack — Android lo gestiona automáticamente
class TareasViewModel : ViewModel() {

    // Estado privado para escritura, público para lectura
    private val _uiState = MutableStateFlow(TareasUiState())
    val uiState: StateFlow<TareasUiState> = _uiState.asStateFlow()

    init {
        cargarTareas()   // carga inicial automática
    }

    // viewModelScope: coroutine que se cancela cuando el ViewModel se destruye
    fun cargarTareas() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val tareas = repositorio.obtenerTareas()
                _uiState.update { it.copy(tareas = tareas, cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = "Error: ${e.message}") }
            }
        }
    }
}
```

**Por qué sobrevive a la rotación:** Android destruye y recrea la Activity al rotar, pero el ViewModel vive en un scope diferente que solo se destruye cuando el usuario cierra la app o la elimina del reciente.

---

## 4. UiState — modelando todos los estados posibles

### Opción A — Sealed class (estados mutuamente excluyentes)

```kotlin
sealed class TareasUiState {
    object Cargando : TareasUiState()
    data class Exito(val tareas: List<Tarea>) : TareasUiState()
    data class Error(val mensaje: String) : TareasUiState()
    object Vacio : TareasUiState()
}
```
**Cuándo usarla:** Cuando la pantalla solo puede estar en UN estado a la vez (o cargando, o con datos, o con error, nunca varios a la vez).

### Opción B — Data class (campos independientes)

```kotlin
data class TareasUiState(
    val tareas: List<Tarea> = emptyList(),
    val cargando: Boolean   = false,
    val error: String?      = null,
    val filtro: Filtro      = Filtro.TODAS,
    val busqueda: String    = ""
) {
    // Propiedades derivadas — se calculan automáticamente del estado
    val tareasFiltradas: List<Tarea> get() = tareas.filter { tarea ->
        when (filtro) {
            Filtro.TODAS      -> true
            Filtro.PENDIENTES -> !tarea.completada
            Filtro.COMPLETADAS -> tarea.completada
        }
    }.filter { busqueda.isEmpty() || it.titulo.contains(busqueda, ignoreCase = true) }

    val estaVacio: Boolean get() = !cargando && error == null && tareasFiltradas.isEmpty()
}
```
**Cuándo usarla:** Cuando varios campos cambian independientemente (búsqueda, filtro, datos, carga...).

---

## 5. StateFlow y collectAsState

```kotlin
// En el ViewModel
private val _uiState = MutableStateFlow(TareasUiState())
val uiState: StateFlow<TareasUiState> = _uiState.asStateFlow()

// Actualizar de forma thread-safe
_uiState.update { estadoActual ->
    estadoActual.copy(cargando = true)
}

// En el Composable — se suscribe al StateFlow
@Composable
fun PantallaTareas(viewModel: TareasViewModel = viewModel()) {
    // collectAsState convierte el StateFlow en State<T> que Compose puede observar
    // La UI se recompone automáticamente cuando el estado cambia
    val estado by viewModel.uiState.collectAsState()

    when {
        estado.cargando -> CircularProgressIndicator()
        estado.error != null -> TextoError(estado.error!!, onReintentar = viewModel::cargarTareas)
        estado.estaVacio -> TextoVacio()
        else -> ListaTareas(estado.tareasFiltradas)
    }
}
```

---

## 6. Eventos one-shot — navegación y Snackbar

Para eventos que solo deben procesarse una vez (no tiene sentido "el último valor"):

```kotlin
// SharedFlow — sin valor inicial, el observer solo recibe valores NUEVOS
private val _eventos = MutableSharedFlow<TareaEvento>()
val eventos: SharedFlow<TareaEvento> = _eventos.asSharedFlow()

fun eliminarTarea(id: Int) {
    viewModelScope.launch {
        repositorio.eliminar(id)
        _eventos.emit(TareaEvento.MostrarSnackbar("Tarea eliminada"))
    }
}

sealed class TareaEvento {
    data class MostrarSnackbar(val mensaje: String) : TareaEvento()
    data class NavegarADetalle(val id: Int) : TareaEvento()
}

// En el Composable — observa los eventos una sola vez
LaunchedEffect(Unit) {
    viewModel.eventos.collect { evento ->
        when (evento) {
            is TareaEvento.MostrarSnackbar -> snackbarState.showSnackbar(evento.mensaje)
            is TareaEvento.NavegarADetalle -> navController.navigate("detalle/${evento.id}")
        }
    }
}
```

---

## Ejercicios

### Ejercicio 1 — ViewModel de tareas completo

Partiendo del código de `04_MVVM_UiState.kt`, añade al ViewModel:
- `fun agregarTarea(titulo: String, descripcion: String)` con validación (título no vacío)
- `fun editarTarea(id: Int, nuevoTitulo: String)` que actualiza solo el título
- Propiedad derivada `tareasCompletadas: Int` y `tareasPendientes: Int` en el UiState
- Evento `TareaEvento.MostrarSnackbar` que se emite al eliminar una tarea

**Criterios:**
- [ ] `agregarTarea("")` → establece error en el UiState, no añade nada
- [ ] `agregarTarea("Nueva")` → añade la tarea y limpia el error
- [ ] Los contadores se actualizan automáticamente al cambiar el filtro
- [ ] El Snackbar aparece al eliminar

---

### Ejercicio 2 — Pantalla completa con todos los estados

Implementa la UI completa conectada al ViewModel del ejercicio 1:
- Loading: `CircularProgressIndicator` centrado
- Error: mensaje + botón "Reintentar"
- Vacío: ilustración (usa un icono grande) + texto descriptivo
- Lista: `LazyColumn` con `TarjetaTarea` para cada item
- FAB para añadir tarea que abre un `AlertDialog` con formulario

**Criterios:**
- [ ] Los 4 estados se muestran correctamente
- [ ] El botón "Reintentar" llama a `viewModel.cargarTareas()`
- [ ] El FAB abre un dialog con campo de texto
- [ ] El dialog tiene botones "Cancelar" y "Guardar" (deshabilitado si está vacío)

---

### Ejercicio 3 — Persistir filtro entre rotaciones

El filtro seleccionado se pierde al rotar la pantalla si usas `remember` en la UI.
Mueve el filtro al ViewModel para que persista.

Añade al UiState: `val filtro: FiltroTarea = FiltroTarea.TODAS`
Añade al ViewModel: `fun setFiltro(filtro: FiltroTarea)`
Conecta los `FilterChip` de la UI al ViewModel en lugar de a un estado local.

**Criterios:**
- [ ] El filtro persiste al rotar la pantalla
- [ ] El FilterChip correcto aparece seleccionado al volver
- [ ] La lista se filtra correctamente según el filtro activo

---

## Soluciones

### Solución 1 — Fragmento del ViewModel ampliado

```kotlin
fun agregarTarea(titulo: String, descripcion: String) {
    if (titulo.isBlank()) {
        _uiState.update { it.copy(error = "El título no puede estar vacío") }
        return
    }
    val nuevaId = (_uiState.value.tareas.maxOfOrNull { it.id } ?: 0) + 1
    val nuevaTarea = Tarea(nuevaId, titulo, descripcion)
    _uiState.update { it.copy(tareas = it.tareas + nuevaTarea, error = null) }
    viewModelScope.launch { _eventos.emit(TareaEvento.MostrarSnackbar("Tarea añadida")) }
}

fun editarTarea(id: Int, nuevoTitulo: String) {
    _uiState.update { estado ->
        estado.copy(tareas = estado.tareas.map { t ->
            if (t.id == id) t.copy(titulo = nuevoTitulo) else t
        })
    }
}
```

```kotlin
// En el UiState data class:
val tareasCompletadas: Int get() = tareas.count { it.completada }
val tareasPendientes:  Int get() = tareas.count { !it.completada }
```

---

### Solución 2 — Estructura de la pantalla

```kotlin
@Composable
fun PantallaTareas(viewModel: TareasViewModel = viewModel()) {
    val estado by viewModel.uiState.collectAsState()
    val snackbarState = remember { SnackbarHostState() }
    var mostrarDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.eventos.collect { evento ->
            when (evento) {
                is TareaEvento.MostrarSnackbar -> snackbarState.showSnackbar(evento.mensaje)
                else -> {}
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialog = true }) {
                Icon(Icons.Default.Add, "Añadir tarea")
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                estado.cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                estado.error != null -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(estado.error!!)
                    Button(onClick = viewModel::cargarTareas) { Text("Reintentar") }
                }
                estado.estaVacio -> Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CheckCircle, null, Modifier.size(80.dp))
                    Text("No hay tareas. ¡Crea una!")
                }
                else -> ListaTareas(estado.tareasFiltradas, viewModel)
            }
        }
    }

    if (mostrarDialog) {
        DialogNuevaTarea(
            onConfirmar = { titulo, desc -> viewModel.agregarTarea(titulo, desc); mostrarDialog = false },
            onDismiss = { mostrarDialog = false }
        )
    }
}
```

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| Estado se pierde al rotar | Estado en `remember` de la UI | Mueve el estado al ViewModel |
| `IllegalStateException` al acceder al ViewModel | ViewModel accedido antes de que la Activity esté lista | Usa `viewModel()` de Compose, no crees el ViewModel manualmente |
| La UI no se actualiza | Mutando directamente la lista del estado | Usa `copy()` — las data classes son inmutables |
| Coroutine sigue corriendo al salir | Usando `GlobalScope` | Usa siempre `viewModelScope` — se cancela automáticamente |
| `update {}` vs `.value =` | `.value =` reemplaza completamente; `update {}` es thread-safe | Usa `update {}` en entornos con múltiples coroutines |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| `ViewModel` | Mantiene el estado de la UI y sobrevive a rotaciones |
| `MutableStateFlow` | Estado observable y mutable (privado en el ViewModel) |
| `StateFlow` | Estado observable solo-lectura (público hacia la UI) |
| `collectAsState()` | Convierte StateFlow en State que Compose puede observar |
| `update {}` | Actualiza MutableStateFlow de forma thread-safe |
| `viewModelScope` | Scope para coroutines que se cancela al destruir el ViewModel |
| `SharedFlow` | Para eventos one-shot (navegación, Snackbar) |
| `sealed class UiState` | Estados mutuamente excluyentes |
| `data class UiState` | Estado con múltiples campos independientes |

---

## Siguiente paso

→ Lección 05: [05-navigation/README.md](../05-navigation/README.md)
