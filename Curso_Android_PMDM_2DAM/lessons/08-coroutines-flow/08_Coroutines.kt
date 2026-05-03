// ==============================================================
// LECCIÓN 08 — Coroutines y Flow
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Código de referencia para Android Studio.
//       Archivo en proyecto: app/src/main/java/com/curso/pmdm/lesson08/
//
// DEPENDENCIAS en app/build.gradle.kts:
//   implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
// ==============================================================

package com.curso.pmdm.lesson08

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// ==============================================================
//! CONCEPTO 1: ¿Por qué coroutines? El problema del hilo principal
// ==============================================================

// ? Android tiene UN hilo principal (Main Thread = UI Thread).
// ? Si haces una operación lenta en el Main Thread → la app se congela → ANR (App Not Responding)
//
// ? SIN coroutines (MAL): bloquea el hilo principal
// fun cargarDatosMal() {
//     val datos = api.getDatos()  // bloquea el hilo principal durante segundos ❌
//     actualizarUI(datos)
// }
//
// ? CON coroutines (BIEN): libera el hilo principal mientras espera
// fun cargarDatosBien() {
//     viewModelScope.launch {
//         val datos = api.getDatos()  // ejecuta en hilo IO, no bloquea la UI ✓
//         actualizarUI(datos)         // vuelve automáticamente al hilo Main
//     }
// }

// ==============================================================
//! CONCEPTO 2: suspend functions
// ==============================================================

// ? 'suspend' marca una función que puede "suspenderse" sin bloquear un hilo.
// ? Solo se puede llamar desde otra suspend function o desde una coroutine.

suspend fun operacionLenta(): String {
    delay(2000)  // simula 2 segundos de espera (red, base de datos...)
    return "Resultado de la operación"
}

suspend fun obtenerDatosDeRed(): List<String> {
    delay(1500)
    return listOf("Dato 1", "Dato 2", "Dato 3")
}

// ==============================================================
//! CONCEPTO 3: Dispatchers — en qué hilo se ejecuta cada cosa
// ==============================================================

// ? Dispatcher.Main  → Hilo principal. Úsalo para actualizar la UI
// ? Dispatcher.IO    → Hilos para I/O: red, base de datos, ficheros
// ? Dispatcher.Default → Hilos para cómputo intensivo (procesamiento de imágenes, etc.)

class EjemploDispatchersViewModel : ViewModel() {

    fun ejemploDispatchers() {
        viewModelScope.launch {
            // viewModelScope usa Main por defecto

            // ? withContext cambia el dispatcher dentro de una coroutine
            val datosDeRed = withContext(Dispatchers.IO) {
                obtenerDatosDeRed()  // se ejecuta en hilo IO
            }

            // ? Cuando withContext termina, volvemos automáticamente al hilo Main
            // actualizarUI(datosDeRed)  // esto se ejecuta en Main — seguro para UI
        }
    }
}

// ==============================================================
//! CONCEPTO 4: launch vs async
// ==============================================================

// ? launch → lanza una coroutine "fire and forget" — no devuelve resultado
// ? async  → lanza una coroutine que devuelve un resultado (Deferred<T>)

suspend fun ejemploLaunchVsAsync() {
    val scope = CoroutineScope(Dispatchers.IO)

    // ? launch — para operaciones sin resultado
    val job = scope.launch {
        println("Haciendo algo sin resultado...")
        delay(1000)
        println("Terminado")
    }
    job.join()  // espera a que termine

    // ? async + await — para operaciones que devuelven resultado
    val deferred = scope.async {
        delay(500)
        "Resultado del async"
    }
    val resultado = deferred.await()  // espera y obtiene el resultado
    println("Async dio: $resultado")

    // ? Paralelismo con async: lanza las dos a la vez, espera las dos al final
    val tiempo = System.currentTimeMillis()
    val deferred1 = scope.async { delay(1000); "Respuesta 1" }
    val deferred2 = scope.async { delay(1000); "Respuesta 2" }  // en paralelo

    val (r1, r2) = Pair(deferred1.await(), deferred2.await())
    println("Tardó ${System.currentTimeMillis() - tiempo}ms en lugar de 2000ms")
    println("$r1, $r2")
}

// ==============================================================
//! CONCEPTO 5: Flow — stream de datos reactivo
// ==============================================================

// ? Flow emite múltiples valores a lo largo del tiempo.
// ? A diferencia de suspend que devuelve UN valor, Flow devuelve UNA SECUENCIA de valores.
// ? Perfectos para: datos que cambian (base de datos con Room, sensor, búsqueda en tiempo real)

fun crearFlowSimple(): Flow<Int> = flow {
    println("Flow: iniciado")
    for (i in 1..5) {
        delay(500)
        emit(i)  // emite un valor
        println("Flow: emitido $i")
    }
    println("Flow: terminado")
}

fun contadorFlow(): Flow<Int> = flow {
    var contador = 0
    while (true) {
        emit(contador++)
        delay(1000)
    }
}

// ==============================================================
//! CONCEPTO 6: Operadores de Flow
// ==============================================================

suspend fun ejemploOperadoresFlow() {
    // ? map — transforma cada elemento
    crearFlowSimple()
        .map { valor -> valor * 2 }
        .collect { println("map: $it") }

    // ? filter — filtra elementos según condición
    crearFlowSimple()
        .filter { it % 2 == 0 }
        .collect { println("filter (pares): $it") }

    // ? take — toma solo N elementos y cancela el resto
    crearFlowSimple()
        .take(3)
        .collect { println("take(3): $it") }

    // ? onEach — efecto secundario sin transformar (logging)
    crearFlowSimple()
        .onEach { println("onEach: procesando $it") }
        .map { it * 10 }
        .collect { println("resultado: $it") }

    // ? catch — captura excepciones dentro del Flow
    flow<Int> { throw RuntimeException("Error en el flow") }
        .catch { e -> println("catch: ${e.message}") }
        .collect { println("collect: $it") }

    // ? debounce — espera N ms sin nuevos valores antes de emitir (útil para búsqueda)
    // Se usa en SearchBar: no busca en cada tecla, sino cuando el usuario para de escribir
    // textoBusquedaFlow
    //     .debounce(500)
    //     .filter { it.length >= 2 }
    //     .map { repositorio.buscar(it) }
    //     .collect { actualizarResultados(it) }
}

// ==============================================================
//! CONCEPTO 7: StateFlow y SharedFlow en ViewModel
// ==============================================================

// ? StateFlow = Flow con estado actual. El observador recibe el último valor al suscribirse.
// ? Perfecto para UI state — siempre tiene un valor actual.
//
// ? SharedFlow = Flow sin estado. El observador solo recibe valores NUEVOS.
// ? Perfecto para eventos one-shot (navigación, Snackbar) — no tiene "último valor".

class BusquedaViewModel : ViewModel() {

    // ? Estado de búsqueda — StateFlow para la UI
    private val _textoBusqueda = MutableStateFlow("")
    val textoBusqueda: StateFlow<String> = _textoBusqueda.asStateFlow()

    private val _resultados = MutableStateFlow<List<String>>(emptyList())
    val resultados: StateFlow<List<String>> = _resultados.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    // ? SharedFlow para eventos one-shot (no tiene valor "inicial")
    private val _eventos = MutableSharedFlow<String>()
    val eventos: SharedFlow<String> = _eventos.asSharedFlow()

    init {
        // ? Reactivo: busca automáticamente cuando cambia el texto
        viewModelScope.launch {
            textoBusqueda
                .debounce(500)                    // espera 500ms sin nuevas teclas
                .filter { it.length >= 2 }        // solo busca si hay 2+ caracteres
                .distinctUntilChanged()            // no busca si el texto es el mismo
                .collect { texto ->
                    buscar(texto)
                }
        }
    }

    fun setBusqueda(texto: String) {
        _textoBusqueda.value = texto
    }

    private suspend fun buscar(texto: String) {
        _cargando.value = true
        delay(500)  // simula llamada a API
        _resultados.value = listOf(
            "Resultado 1 para '$texto'",
            "Resultado 2 para '$texto'",
            "Resultado 3 para '$texto'"
        )
        _cargando.value = false
        _eventos.emit("Búsqueda completada: ${_resultados.value.size} resultados")
    }
}

// ==============================================================
//! CONCEPTO 8: collectLatest — cancela la colección anterior
// ==============================================================

// ? Cuando llega un nuevo valor, cancela el procesamiento del anterior.
// ? Perfecto para búsquedas: si el usuario escribe rápido, cancela búsquedas viejas.

// viewModelScope.launch {
//     busquedaFlow.collectLatest { texto ->
//         // Si llega nuevo valor antes de terminar, este bloque se cancela
//         delay(1000)  // si viene otro valor antes de 1s, se reinicia
//         val resultados = api.buscar(texto)
//         _resultados.value = resultados
//     }
// }

// ==============================================================
//! CONCEPTO 9: stateIn — convierte Flow en StateFlow
// ==============================================================

// ? Room devuelve Flow<List<T>>. Para exponerlo como StateFlow en el ViewModel:

// val tareas: StateFlow<List<Tarea>> = repositorio.observarTareas()
//     .stateIn(
//         scope = viewModelScope,
//         started = SharingStarted.WhileSubscribed(5_000),  // mantiene vivo 5s sin observers
//         initialValue = emptyList()
//     )

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Crea un Flow que emita la hora actual cada segundo y
//         muéstrala en la UI usando collectAsState.

// TODO 2: Implementa una barra de búsqueda con debounce usando
//         el BusquedaViewModel de arriba. Conecta el TextField al ViewModel
//         y muestra los resultados en un LazyColumn.

// TODO 3: Convierte las llamadas del repositorio de la lección 07
//         para que usen StateFlow en lugar de variables de estado simples.
