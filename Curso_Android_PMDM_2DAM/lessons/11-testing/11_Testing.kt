// ==============================================================
// LECCIÓN 11 — Testing de ViewModel
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Código de referencia para Android Studio.
//       Los tests van en: app/src/test/java/com/curso/pmdm/lesson11/
//
// DEPENDENCIAS en app/build.gradle.kts:
//   testImplementation("junit:junit:4.13.2")
//   testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
//   testImplementation("app.cash.turbine:turbine:1.0.0")
//   testImplementation("io.mockk:mockk:1.13.8")   // opcional
// ==============================================================

package com.curso.pmdm.lesson11

import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

// ==============================================================
//! CONCEPTO 1: Patrón AAA — Arrange, Act, Assert
// ==============================================================

// ? Arrange: prepara los datos y el entorno del test
// ? Act: ejecuta la acción que quieres testear
// ? Assert: verifica que el resultado es el esperado

// ==============================================================
//! CONCEPTO 2: Fakes — simulan dependencias sin lógica real
// ==============================================================

// ? Fake = implementación simplificada para tests. Mejor que Mock para la mayoría de casos.
// ? Mock = objeto que simula llamadas y permite verificar comportamiento (con MockK/Mockito).

data class Tarea(val id: Int, val titulo: String, val completada: Boolean = false)

interface TareasRepository {
    fun observarTareas(): Flow<List<Tarea>>
    suspend fun guardar(tarea: Tarea)
    suspend fun eliminar(id: Int)
    suspend fun toggleCompletada(id: Int)
}

// ? Fake del repositorio — controlamos exactamente qué devuelve en cada test
class FakeTareasRepository : TareasRepository {

    // ? MutableStateFlow permite simular cambios de la base de datos en tests
    private val _tareas = MutableStateFlow<List<Tarea>>(emptyList())

    // ? Para simular errores: true = la siguiente operación lanza excepción
    var lanzarError = false
    var estaVacio = false

    fun setTareas(tareas: List<Tarea>) {
        _tareas.value = tareas
    }

    override fun observarTareas(): Flow<List<Tarea>> = _tareas

    override suspend fun guardar(tarea: Tarea) {
        if (lanzarError) throw RuntimeException("Error simulado en guardar")
        val lista = _tareas.value.toMutableList()
        val indice = lista.indexOfFirst { it.id == tarea.id }
        if (indice >= 0) lista[indice] = tarea else lista.add(tarea)
        _tareas.value = lista
    }

    override suspend fun eliminar(id: Int) {
        _tareas.value = _tareas.value.filter { it.id != id }
    }

    override suspend fun toggleCompletada(id: Int) {
        _tareas.value = _tareas.value.map { t ->
            if (t.id == id) t.copy(completada = !t.completada) else t
        }
    }
}

// ==============================================================
//! CONCEPTO 3: ViewModel a testear
// ==============================================================

// ? Simplificado para la lección — sin viewModelScope para poder testear directamente

data class TareasUiState(
    val tareas: List<Tarea> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

// ? ViewModel con coroutines que podemos testear
class TareasViewModelTestable(
    private val repositorio: TareasRepository
) {
    private val _uiState = MutableStateFlow(TareasUiState())
    val uiState: StateFlow<TareasUiState> = _uiState.asStateFlow()

    suspend fun iniciar() {
        repositorio.observarTareas().collect { tareas ->
            _uiState.update { it.copy(tareas = tareas, cargando = false) }
        }
    }

    suspend fun agregarTarea(titulo: String) {
        if (titulo.isBlank()) {
            _uiState.update { it.copy(error = "El título no puede estar vacío") }
            return
        }
        val nuevaId = (_uiState.value.tareas.maxOfOrNull { it.id } ?: 0) + 1
        repositorio.guardar(Tarea(nuevaId, titulo))
        _uiState.update { it.copy(error = null) }
    }

    suspend fun eliminarTarea(id: Int) = repositorio.eliminar(id)

    suspend fun toggleTarea(id: Int) = repositorio.toggleCompletada(id)
}

// ==============================================================
//! CONCEPTO 4: Tests con TestCoroutineDispatcher
// ==============================================================

@OptIn(ExperimentalCoroutinesApi::class)
class TareasViewModelTest {

    // ? TestCoroutineDispatcher controla el tiempo en los tests
    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var repositorioFake: FakeTareasRepository
    private lateinit var viewModel: TareasViewModelTestable

    @Before
    fun setUp() {
        // ? Arrange: configura el entorno antes de cada test
        repositorioFake = FakeTareasRepository()
        viewModel = TareasViewModelTestable(repositorioFake)
    }

    // ==============================================================
    //! Test 1: Estado inicial
    // ==============================================================

    @Test
    fun `estado inicial tiene lista vacia`() = runTest {
        // Arrange: ya hecho en setUp
        // Act: observamos el estado inicial
        val estadoInicial = viewModel.uiState.value

        // Assert: verificamos que está vacío
        assertTrue("La lista debe estar vacía", estadoInicial.tareas.isEmpty())
        assertFalse("No debe estar cargando", estadoInicial.cargando)
        assertNull("No debe haber error", estadoInicial.error)
    }

    // ==============================================================
    //! Test 2: Agregar tarea
    // ==============================================================

    @Test
    fun `agregar tarea con titulo valido la añade a la lista`() = runTest {
        // Arrange: preparamos datos iniciales
        repositorioFake.setTareas(emptyList())

        // Act: ejecutamos la acción
        viewModel.agregarTarea("Estudiar Kotlin")

        // Assert: verificamos el resultado
        val tareas = repositorioFake._tareas.value  // acceso directo al fake para verificar
        assertEquals("Debe haber exactamente una tarea", 1, tareas.size)
        assertEquals("El título debe coincidir", "Estudiar Kotlin", tareas.first().titulo)
        assertFalse("La tarea debe estar pendiente", tareas.first().completada)
    }

    // ==============================================================
    //! Test 3: Validación de título vacío
    // ==============================================================

    @Test
    fun `agregar tarea con titulo vacio establece error en el estado`() = runTest {
        // Act
        viewModel.agregarTarea("")

        // Assert
        assertNotNull("Debe haber un error", viewModel.uiState.value.error)
        assertTrue(
            "El error debe mencionar el título",
            viewModel.uiState.value.error!!.contains("título", ignoreCase = true)
        )
        assertTrue("La lista debe seguir vacía", viewModel.uiState.value.tareas.isEmpty())
    }

    // ==============================================================
    //! Test 4: Toggle de tarea
    // ==============================================================

    @Test
    fun `toggle cambia el estado de completada de la tarea`() = runTest {
        // Arrange
        val tarea = Tarea(1, "Tarea de prueba", completada = false)
        repositorioFake.setTareas(listOf(tarea))

        // Act
        viewModel.toggleTarea(1)

        // Assert
        val tareas = repositorioFake._tareas.value
        assertTrue("La tarea debe estar completada después del toggle", tareas.first().completada)

        // Act: toggle de nuevo
        viewModel.toggleTarea(1)

        // Assert: debe volver a pendiente
        assertFalse("La tarea debe volver a pendiente", repositorioFake._tareas.value.first().completada)
    }

    // ==============================================================
    //! Test 5: Eliminar tarea
    // ==============================================================

    @Test
    fun `eliminar tarea la quita de la lista`() = runTest {
        // Arrange
        val tareas = listOf(
            Tarea(1, "Tarea 1"),
            Tarea(2, "Tarea 2"),
            Tarea(3, "Tarea 3")
        )
        repositorioFake.setTareas(tareas)

        // Act
        viewModel.eliminarTarea(2)

        // Assert
        val tareasActuales = repositorioFake._tareas.value
        assertEquals("Deben quedar 2 tareas", 2, tareasActuales.size)
        assertFalse("La tarea 2 no debe existir", tareasActuales.any { it.id == 2 })
    }

    // ==============================================================
    //! Test 6: Testing de Flow con Turbine
    // ==============================================================

    @Test
    fun `el estado se actualiza cuando cambia el repositorio`() = runTest {
        // ? Turbine permite testear Flow de forma sencilla
        viewModel.uiState.test {
            // Recibe el estado inicial
            val estadoInicial = awaitItem()
            assertTrue(estadoInicial.tareas.isEmpty())

            // Simula un cambio en el repositorio (como si Room actualizara)
            repositorioFake.setTareas(listOf(Tarea(1, "Nueva tarea")))

            // Espera el nuevo estado emitido
            val nuevoEstado = awaitItem()
            assertEquals(1, nuevoEstado.tareas.size)

            cancelAndIgnoreRemainingEvents()
        }
    }
}

// ==============================================================
//! CONCEPTO 5: Tests parametrizados
// ==============================================================

// ? Para probar múltiples casos con el mismo test

// @RunWith(Parameterized::class)
// class ValidacionTituloTest(private val titulo: String, private val esValido: Boolean) {
//     companion object {
//         @JvmStatic
//         @Parameterized.Parameters
//         fun casos() = listOf(
//             arrayOf("", false),
//             arrayOf("  ", false),
//             arrayOf("a", true),
//             arrayOf("Título normal", true),
//             arrayOf("Título muy largo con muchas palabras", true)
//         )
//     }
//
//     @Test
//     fun `validacion de titulo`() {
//         assertEquals(esValido, titulo.isNotBlank())
//     }
// }

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Escribe un test que verifique que agregar múltiples tareas funciona correctamente
//         (agrega 3 tareas, verifica que hay 3, con los títulos correctos y en el orden correcto).

// TODO 2: Escribe un test para la búsqueda: dado un ViewModel con 5 tareas,
//         al buscar "Kotlin" solo deben aparecer las tareas que contengan esa palabra.

// TODO 3: Simula un error en el repositorio (usando repositorioFake.lanzarError = true)
//         y verifica que el ViewModel muestra el error en el UiState en lugar de crashear.
