# Lección 08 — Coroutines y Flow

> **Archivo de código:** `08_Coroutines.kt` — referencia para Android Studio

---

## Objetivos

- Entender por qué las coroutines son necesarias en Android
- Usar suspend functions y los Dispatchers correctamente
- Lanzar coroutines con `launch` y `async`
- Crear y consumir Flow para streams de datos reactivos
- Aplicar operadores de Flow (map, filter, debounce, catch)
- Combinar Flow con ViewModel mediante StateFlow y SharedFlow

---

## 1. El problema del hilo principal

Android tiene **un solo hilo principal** (Main Thread / UI Thread). Toda la UI vive en este hilo. Si haces algo lento en él, la app se congela → el usuario ve la app sin responder → Android muestra un diálogo "La aplicación no responde" (ANR).

```kotlin
// ❌ MAL — bloquea el hilo principal durante segundos
fun cargarDatos() {
    val datos = api.getDatos()   // espera aquí, bloqueando la UI
    mostrarDatos(datos)
}

// ✅ BIEN — libera el hilo principal mientras espera
fun cargarDatos() {
    viewModelScope.launch {
        val datos = api.getDatos()   // espera sin bloquear el hilo principal
        mostrarDatos(datos)          // vuelve al Main Thread automáticamente
    }
}
```

---

## 2. suspend functions

`suspend` marca una función que puede **pausar su ejecución** sin bloquear el hilo. Solo se puede llamar desde otra `suspend fun` o desde una coroutine.

```kotlin
// Función normal — bloquea el hilo mientras espera
fun obtenerUsuarioBlocking(): Usuario = api.getUsuario()

// Suspend function — se suspende sin bloquear el hilo
suspend fun obtenerUsuario(): Usuario {
    delay(1000)              // suspende 1 segundo — el hilo queda libre para otras tareas
    return api.getUsuario()  // suspende mientras espera la red
}

// Solo se puede llamar desde coroutine o suspend fun:
viewModelScope.launch {
    val usuario = obtenerUsuario()   // ✅
}
// obtenerUsuario()  // ❌ Error de compilación fuera de coroutine
```

---

## 3. Dispatchers — en qué hilo se ejecuta

```kotlin
// Dispatchers.Main    → hilo principal (UI). Para actualizar composables.
// Dispatchers.IO      → pool de hilos para I/O (red, base de datos, ficheros).
// Dispatchers.Default → pool de hilos para CPU intensiva (ordenar, procesar imágenes).

viewModelScope.launch {
    // Por defecto: Main (viewModelScope usa Main)

    val datos = withContext(Dispatchers.IO) {
        // Aquí: hilo IO — para llamadas de red o Room
        api.getDatos()
    }
    // Aquí: vuelve automáticamente a Main
    _uiState.value = UiState.Exito(datos)  // safe: estamos en Main
}
```

**Regla práctica:**
- Retrofit y Room usan `suspend` → Kotlin los hace en IO automáticamente si se llaman desde una coroutine
- Solo necesitas `withContext(IO)` si llamas código blocking como ficheros Java clásicos

---

## 4. launch vs async

```kotlin
// launch — fire and forget, no devuelve resultado
viewModelScope.launch {
    repositorio.guardar(datos)   // no me interesa el resultado
}

// async — devuelve un Deferred<T>, úsalo con await() para obtener el resultado
viewModelScope.launch {
    val resultado = async { repositorio.calcular() }
    println(resultado.await())
}

// Paralelismo real — lanza las dos a la vez, espera las dos al terminar
viewModelScope.launch {
    val usersDeferred    = async { api.getUsers() }
    val postsDeferred    = async { api.getPosts() }
    // Ambas peticiones se ejecutan en paralelo ↑

    val users = usersDeferred.await()    // espera solo si no ha terminado
    val posts = postsDeferred.await()
    // Tiempo total ≈ max(tiempo_users, tiempo_posts), no la suma
}
```

---

## 5. Flow — streams reactivos

Flow emite múltiples valores a lo largo del tiempo. Perfecto para datos que cambian (Room, sensores, búsquedas).

```kotlin
// Crear un Flow
fun temporizador(): Flow<Int> = flow {
    var segundos = 0
    while (true) {
        emit(segundos++)   // emite un valor
        delay(1000)        // espera 1 segundo
    }
}

// Consumir un Flow (siempre dentro de una coroutine)
viewModelScope.launch {
    temporizador().collect { segundos ->
        println("Han pasado $segundos segundos")
    }
}
```

---

## 6. Operadores de Flow

```kotlin
val numeros: Flow<Int> = flowOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)

// map — transforma cada elemento
numeros.map { it * 2 }                         // 2, 4, 6, 8...

// filter — filtra elementos
numeros.filter { it % 2 == 0 }                 // 2, 4, 6, 8, 10

// take — toma solo N elementos y cancela el Flow
numeros.take(3)                                 // 1, 2, 3

// onEach — efecto secundario sin transformar (logging)
numeros.onEach { println("Emitiendo $it") }.collect { }

// catch — captura excepciones dentro del Flow
flow<Int> { throw RuntimeException("Error") }
    .catch { e -> println("Capturado: ${e.message}") }
    .collect { }

// debounce — espera N ms sin nuevos valores (para búsquedas)
textoBusqueda
    .debounce(500)            // espera 500ms de silencio
    .filter { it.length >= 2 }
    .collect { buscar(it) }

// distinctUntilChanged — no emite si el valor es igual al anterior
busqueda.distinctUntilChanged().collect { buscar(it) }

// combine — combina dos Flow en uno
combine(flow1, flow2) { v1, v2 -> "$v1 + $v2" }.collect { println(it) }
```

---

## 7. StateFlow y SharedFlow

```kotlin
// StateFlow — siempre tiene un valor actual, el observer recibe el último al suscribirse
// Úsalo para: estado de la UI
private val _uiState = MutableStateFlow(MiUiState())
val uiState: StateFlow<MiUiState> = _uiState.asStateFlow()

// SharedFlow — no tiene valor inicial, el observer solo recibe valores NUEVOS
// Úsalo para: eventos one-shot (navegación, Snackbar)
private val _eventos = MutableSharedFlow<Evento>()
val eventos: SharedFlow<Evento> = _eventos.asSharedFlow()

// stateIn — convierte un Flow de Room en StateFlow
val notas: StateFlow<List<Nota>> = dao.observarTodas()
    .stateIn(
        scope          = viewModelScope,
        started        = SharingStarted.WhileSubscribed(5_000),  // mantiene vivo 5s sin observers
        initialValue   = emptyList()
    )
```

---

## 8. collectLatest — cancela la colección anterior

```kotlin
// Cuando llega un nuevo valor, cancela el bloque anterior
viewModelScope.launch {
    busquedaFlow.collectLatest { texto ->
        delay(500)                      // si llega nuevo texto antes de 500ms → se cancela
        val resultados = api.buscar(texto)
        _uiState.update { it.copy(resultados = resultados) }
    }
}
// Esto evita búsquedas "fantasma" de textos que ya cambiaron
```

---

## Ejercicios

### Ejercicio 1 — Reloj en tiempo real

Crea un composable que muestre la hora actual actualizándose cada segundo.

**Requisitos:**
- Un Flow en el ViewModel que emite la hora actual cada segundo
- La UI muestra `"HH:mm:ss"` actualizado en tiempo real
- Al salir de la pantalla, el Flow se cancela automáticamente
- Botón "Pausar / Reanudar" que detiene y reanuda el reloj

**Criterios:**
- [ ] La hora se actualiza cada segundo sin retraso visible
- [ ] Al salir de la pantalla y volver, el reloj sigue funcionando (el ViewModel sobrevive)
- [ ] Pausar/Reanudar funciona correctamente

---

### Ejercicio 2 — Búsqueda con debounce

Implementa una barra de búsqueda reactiva conectada a la API.

**Flujo:**
1. El usuario escribe en el campo de búsqueda
2. El ViewModel espera 500ms sin nuevas pulsaciones
3. Si el texto tiene 2+ caracteres, hace la búsqueda
4. Muestra los resultados (usa los posts de JSONPlaceholder filtrados en cliente)

**Requisitos:**
- `debounce(500)` + `filter { it.length >= 2 }` + `distinctUntilChanged()`
- Estado de búsqueda: Inactivo / Buscando / Resultados / Sin resultados
- El spinner aparece durante la búsqueda y desaparece al terminar

**Criterios:**
- [ ] No hace petición en cada tecla — espera 500ms
- [ ] Con "a" (1 carácter): no busca
- [ ] Con "an" (2 caracteres): busca
- [ ] Si el usuario escribe "android" rápido: solo busca "android", no las intermedias

---

### Ejercicio 3 — Descarga con progreso

Simula una descarga que actualiza una barra de progreso.

**Lógica (con delay para simular):**
```kotlin
fun simularDescarga(): Flow<Int> = flow {
    for (progreso in 0..100 step 5) {
        delay(100)
        emit(progreso)
    }
}
```

**Requisitos:**
- Botón "Descargar" que inicia el Flow
- Barra de progreso `LinearProgressIndicator` que va de 0 a 100
- Texto: "Descargando... 45%" → "¡Descarga completada!"
- Botón "Cancelar" que cancela el Flow en curso
- Solo puede haber una descarga a la vez (cancela la anterior si ya había)

**Criterios:**
- [ ] La barra de progreso se anima correctamente
- [ ] "Cancelar" detiene la descarga inmediatamente
- [ ] Si se inicia una nueva descarga, la anterior se cancela
- [ ] Al completarse muestra el mensaje de éxito

---

## Soluciones

### Solución 1 — Reloj en tiempo real

```kotlin
class RelojViewModel : ViewModel() {
    private val _pausado = MutableStateFlow(false)

    val hora: StateFlow<String> = flow {
        while (true) {
            if (!_pausado.value) {
                emit(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
            }
            delay(1000)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    fun togglePausa() { _pausado.update { !it } }
}

@Composable
fun PantallaReloj(vm: RelojViewModel = viewModel()) {
    val hora by vm.hora.collectAsState()
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Text(hora, style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(24.dp))
        Button(onClick = vm::togglePausa) { Text("Pausar / Reanudar") }
    }
}
```

---

### Solución 2 — Búsqueda con debounce (fragmento del ViewModel)

```kotlin
class BusquedaViewModel(private val repositorio: PostsRepositorio) : ViewModel() {
    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _resultados = MutableStateFlow<List<Post>>(emptyList())
    val resultados: StateFlow<List<Post>> = _resultados.asStateFlow()

    private val _buscando = MutableStateFlow(false)
    val buscando: StateFlow<Boolean> = _buscando.asStateFlow()

    init {
        viewModelScope.launch {
            _busqueda
                .debounce(500)
                .filter { it.length >= 2 }
                .distinctUntilChanged()
                .collect { texto ->
                    _buscando.value = true
                    delay(300)  // simula llamada a API
                    _resultados.value = todosLosPosts.filter {
                        it.title.contains(texto, ignoreCase = true)
                    }
                    _buscando.value = false
                }
        }
    }

    fun setBusqueda(texto: String) { _busqueda.value = texto }
}
```

---

### Solución 3 — Cancelación de descarga (fragmento clave)

```kotlin
class DescargaViewModel : ViewModel() {
    private val _progreso = MutableStateFlow(0)
    val progreso: StateFlow<Int> = _progreso.asStateFlow()

    private val _completada = MutableStateFlow(false)
    val completada: StateFlow<Boolean> = _completada.asStateFlow()

    private var jobDescarga: Job? = null

    fun iniciarDescarga() {
        jobDescarga?.cancel()   // cancela cualquier descarga previa
        _completada.value = false
        _progreso.value = 0

        jobDescarga = viewModelScope.launch {
            simularDescarga().collect { p ->
                _progreso.value = p
                if (p == 100) _completada.value = true
            }
        }
    }

    fun cancelarDescarga() {
        jobDescarga?.cancel()
        _progreso.value = 0
    }

    private fun simularDescarga(): Flow<Int> = flow {
        for (p in 0..100 step 5) { delay(100); emit(p) }
    }
}
```

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| `NetworkOnMainThreadException` | Llamada de red en el hilo principal | Usa siempre `suspend fun` en Retrofit y llama desde `viewModelScope` |
| Flow no emite nada | Nadie lo consume (`collect`) | Recuerda que Flow es lazy — solo emite cuando hay un collector activo |
| Coroutine no se cancela | Usando `GlobalScope` en lugar de `viewModelScope` | Usa siempre `viewModelScope` — se cancela al destruir el ViewModel |
| `collect` en UI bloqueando | `collect` es un bucle infinito | Usa `collectAsState()` en Compose o `launchIn(lifecycleScope)` en la UI |
| `StateFlow` no emite si el valor es igual | `distinctUntilChanged` implícito | Para forzar re-emisión aunque el valor sea igual, usa `SharedFlow` |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| `suspend fun` | Función que puede pausarse sin bloquear el hilo |
| `launch` | Lanza coroutine fire-and-forget |
| `async / await` | Lanza coroutine que devuelve resultado (paralelismo) |
| `Dispatchers.IO` | Hilos para red y base de datos |
| `withContext(IO)` | Cambia de Dispatcher dentro de una coroutine |
| `Flow` | Stream que emite múltiples valores a lo largo del tiempo |
| `StateFlow` | Flow con valor actual — para estado de la UI |
| `SharedFlow` | Flow sin valor inicial — para eventos one-shot |
| `debounce` | Espera X ms sin nuevos valores antes de emitir |
| `collectLatest` | Cancela la colección anterior al llegar valor nuevo |

---

## Siguiente paso

→ Lección 09: [09-room-database/README.md](../09-room-database/README.md)
