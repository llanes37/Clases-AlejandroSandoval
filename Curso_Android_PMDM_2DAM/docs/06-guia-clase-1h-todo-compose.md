# Guia Clase 1h - Todo Compose (Version Profesor)

Guia corta para impartir una clase de 60 minutos con foco en:
- entender MVVM en un proyecto real,
- seguir el flujo UI -> ViewModel -> Repository -> Room,
- implementar una mejora funcional completa.

Proyecto base: `projects/todo-compose/starter`

---

## 1) Objetivo de la clase (60 min)

Al terminar, el alumno debe poder:
1. Ejecutar el proyecto y ubicar sus capas principales.
2. Explicar el flujo de datos de una accion de UI hasta la base de datos.
3. Implementar una busqueda por titulo tocando UI, ViewModel, Repository y DAO.

---

## 2) Preparacion (10 min antes)

Checklist rapido:
- [ ] Android Studio abierto en `projects/todo-compose/starter`
- [ ] Gradle Sync completado
- [ ] Emulador encendido (o movil conectado)
- [ ] App ejecutando en debug
- [ ] Tamaño de fuente del editor 125%-150%

Plan B tecnico:
- Si falla emulador: usar dispositivo fisico.
- Si falla Gradle: `File > Sync Project with Gradle Files` y reiniciar IDE.
- Si la app no arranca: `Build > Clean Project` y `Rebuild Project`.

---

## 3) Guion minuto a minuto (1 hora)

## 0:00-0:05 | Apertura y demo

Que decir:
> "Hoy veremos una app Android real con Compose y arquitectura MVVM. La vamos a entender y mejorar en una hora."

Que mostrar:
- Crear tarea
- Marcar completada
- Eliminar con swipe

Checkpoint (30s):
- "Que capa pinta pantalla?"
- Respuesta esperada: UI (Compose).

## 0:05-0:15 | Mapa del proyecto

Archivos a abrir:
1. `app/src/main/java/com/example/todocompose/ui/screens/home/HomeScreen.kt`
2. `app/src/main/java/com/example/todocompose/ui/screens/home/HomeViewModel.kt`
3. `app/src/main/java/com/example/todocompose/data/repository/TodoRepository.kt`
4. `app/src/main/java/com/example/todocompose/data/local/TodoDao.kt`

Mensaje clave:
> "La UI no habla con Room. La UI habla con ViewModel, ViewModel con Repository y Repository con DAO/Room."

Checkpoint (1 min):
- "Donde esta la logica de negocio de pantalla?"
- Respuesta esperada: en ViewModel.

## 0:15-0:25 | Flujo completo de una accion

Accion guiada:
1. Poner breakpoint en `HomeScreen` (callback de checkbox).
2. Poner breakpoint en `HomeViewModel.toggleTodoCompleted`.
3. Poner breakpoint en `TodoRepository.toggleTodoCompleted`.
4. Poner breakpoint en `TodoDao.updateCompleted`.
5. Marcar una tarea y seguir el recorrido.

Mensaje clave:
- Compose reacciona al estado, no se "refresca a mano".

## 0:25-0:50 | Ejercicio guiado: busqueda por titulo

Objetivo:
- filtrar tareas por texto en tiempo real.

### Paso 1 - HomeUiState

Archivo: `app/src/main/java/com/example/todocompose/ui/screens/home/HomeUiState.kt`

Agregar propiedad:

```kotlin
val searchQuery: String = ""
```

### Paso 2 - HomeViewModel

Archivo: `app/src/main/java/com/example/todocompose/ui/screens/home/HomeViewModel.kt`

Agregar estado y accion:

```kotlin
private val _searchQuery = MutableStateFlow("")

fun setSearchQuery(query: String) {
    _searchQuery.value = query
}
```

Cambiar `uiState` para combinar filtro + busqueda:

```kotlin
val uiState: StateFlow<HomeUiState> = combine(_filter, _searchQuery) { filter, query ->
    filter to query
}.flatMapLatest { (filter, query) ->
    when (filter) {
        TodoFilter.ALL -> repository.observeAllTodos(query)
        TodoFilter.PENDING -> repository.observePendingTodos(query)
        TodoFilter.COMPLETED -> repository.observeCompletedTodos(query)
    }.map { todos ->
        HomeUiState(todos = todos, filter = filter, searchQuery = query)
    }
}.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = HomeUiState(isLoading = true)
)
```

### Paso 3 - Repository

Archivo: `app/src/main/java/com/example/todocompose/data/repository/TodoRepository.kt`

Reemplazar observadores por versiones con `query`:

```kotlin
fun observeAllTodos(query: String = ""): Flow<List<Todo>> {
    val source = if (query.isBlank()) todoDao.observeAll() else todoDao.searchAll("%$query%")
    return source.map { list -> list.map { it.toDomain() } }
}

fun observePendingTodos(query: String = ""): Flow<List<Todo>> {
    val source = if (query.isBlank()) todoDao.observePending() else todoDao.searchPending("%$query%")
    return source.map { list -> list.map { it.toDomain() } }
}

fun observeCompletedTodos(query: String = ""): Flow<List<Todo>> {
    val source = if (query.isBlank()) todoDao.observeCompleted() else todoDao.searchCompleted("%$query%")
    return source.map { list -> list.map { it.toDomain() } }
}
```

### Paso 4 - DAO

Archivo: `app/src/main/java/com/example/todocompose/data/local/TodoDao.kt`

Agregar:

```kotlin
@Query("SELECT * FROM todos WHERE title LIKE :query ORDER BY isCompleted ASC, priority ASC")
fun searchAll(query: String): Flow<List<TodoEntity>>

@Query("SELECT * FROM todos WHERE isCompleted = 0 AND title LIKE :query ORDER BY priority ASC")
fun searchPending(query: String): Flow<List<TodoEntity>>

@Query("SELECT * FROM todos WHERE isCompleted = 1 AND title LIKE :query ORDER BY priority ASC")
fun searchCompleted(query: String): Flow<List<TodoEntity>>
```

### Paso 5 - HomeScreen

Archivo: `app/src/main/java/com/example/todocompose/ui/screens/home/HomeScreen.kt`

Insertar antes de `FilterTabs(...)`:

```kotlin
OutlinedTextField(
    value = uiState.searchQuery,
    onValueChange = viewModel::setSearchQuery,
    label = { Text("Buscar por titulo") },
    singleLine = true,
    modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp)
)
```

Validacion rapida:
1. Crear: "Comprar pan", "Comprar leche", "Estudiar Kotlin".
2. Buscar "Comprar" -> deben quedar 2.
3. Cambiar tabs Pendientes/Completadas y mantener filtro de texto.

Checkpoint (1 min):
- "Que capas tocamos en la feature?"
- Respuesta esperada: UI, ViewModel, Repository, DAO.

## 0:50-1:00 | Cierre y evaluacion express

Resumen en 4 ideas:
1. Compose dibuja a partir de estado.
2. ViewModel concentra logica de pantalla.
3. Repository desacopla UI de datos.
4. Room emite flujos reactivos.

Evaluacion express (aprobado de clase):
- [ ] La app compila y corre.
- [ ] La busqueda funciona en ALL/PENDING/COMPLETED.
- [ ] El alumno explica el flujo completo en voz alta en 30 segundos.

Tarea para casa (una opcion):
1. Anadir boton "Limpiar busqueda".
2. Anadir debounce de 300 ms en busqueda.
3. Anadir filtro por prioridad combinado con busqueda.

---

## 4) Script corto para ti (profesor)

Frases utiles:
- "No actualizamos UI manualmente; cambiamos estado."
- "Si una feature no toca todas las capas, normalmente esta incompleta."
- "Primero hacemos que funcione, luego refinamos."

Errores frecuentes y solucion:
- Error: "Unresolved reference: searchAll"
  - Causa: falta metodo en DAO.
- Error: "Too many arguments for observePendingTodos"
  - Causa: repository aun sin parametro `query`.
- Error de imports Flow/combine
  - Solucion: `import kotlinx.coroutines.flow.*`

