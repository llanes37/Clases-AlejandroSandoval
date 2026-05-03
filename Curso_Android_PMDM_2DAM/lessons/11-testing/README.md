# Lección 11 — Testing de ViewModel

> **Archivo de código:** `11_Testing.kt` — los tests van en `app/src/test/java/com/curso/pmdm/`

---

## Objetivos

- Entender qué testear y por qué (qué valor aporta cada test)
- Escribir tests unitarios de ViewModel con JUnit 4
- Aplicar el patrón AAA (Arrange, Act, Assert)
- Usar Fakes para aislar dependencias sin bibliotecas de mocking
- Testear coroutines y StateFlow correctamente
- Usar Turbine para testear Flow de forma legible

---

## 1. Dependencias

```toml
# gradle/libs.versions.toml
[versions]
junit           = "4.13.2"
coroutinesTest  = "1.7.3"
turbine         = "1.0.0"

[libraries]
junit                   = { group = "junit",                          name = "junit",                              version.ref = "junit" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx",          name = "kotlinx-coroutines-test",           version.ref = "coroutinesTest" }
turbine                 = { group = "app.cash.turbine",                name = "turbine",                           version.ref = "turbine" }
```
```kotlin
// app/build.gradle.kts
testImplementation(libs.junit)
testImplementation(libs.kotlinx.coroutines.test)
testImplementation(libs.turbine)
```

---

## 2. Estructura de un test — patrón AAA

```kotlin
class MiClaseTest {

    @Test
    fun `descripcion exacta de lo que hace el test`() {
        // ARRANGE — prepara los datos y el entorno
        val repositorioFake = FakeRepositorio()
        val viewModel = MiViewModel(repositorioFake)

        // ACT — ejecuta la acción que quieres testear
        viewModel.agregarElemento("Nuevo elemento")

        // ASSERT — verifica el resultado esperado
        assertEquals(1, viewModel.uiState.value.elementos.size)
        assertEquals("Nuevo elemento", viewModel.uiState.value.elementos.first().nombre)
    }
}
```

**Nomenclatura recomendada:** `"qué hace"` o `"dado X cuando Y entonces Z"`.
Los backticks permiten espacios en el nombre del test → mucho más legibles.

---

## 3. Fakes vs Mocks

```kotlin
// FAKE — implementación simplificada que tú controlas
class FakeRepositorio : TareasRepositorio {
    var lanzarError = false
    private val _tareas = MutableStateFlow<List<Tarea>>(emptyList())

    fun setTareas(tareas: List<Tarea>) { _tareas.value = tareas }

    override fun observarTareas() = _tareas.asStateFlow()
    override suspend fun guardar(tarea: Tarea) {
        if (lanzarError) throw Exception("Error simulado")
        _tareas.update { it + tarea }
    }
    override suspend fun eliminar(id: Int) { _tareas.update { it.filter { t -> t.id != id } } }
}

// MOCK — objeto que registra llamadas y permite verificar comportamiento
// Útil con MockK o Mockito, pero los Fakes son más simples y suficientes para la mayoría de casos
```

**Cuándo usar Fake:** cuando necesitas controlar el estado devuelto por la dependencia.
**Cuándo usar Mock:** cuando necesitas verificar que un método fue llamado (y con qué argumentos).

---

## 4. Testear coroutines con runTest

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class TareasViewModelTest {

    // UnconfinedTestDispatcher ejecuta las coroutines de forma síncrona en los tests
    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fake: FakeTareasRepositorio
    private lateinit var vm: TareasViewModel

    @Before
    fun setUp() {
        // Se ejecuta antes de CADA test — estado limpio garantizado
        Dispatchers.setMain(testDispatcher)  // reemplaza Main con el dispatcher de test
        fake = FakeTareasRepositorio()
        vm   = TareasViewModel(fake)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()  // restaura el dispatcher original
    }

    @Test
    fun `agregar tarea con titulo valido la añade a la lista`() = runTest {
        // Arrange
        fake.setTareas(emptyList())

        // Act
        vm.agregarTarea("Estudiar Kotlin")

        // Assert
        assertEquals(1, vm.uiState.value.tareas.size)
        assertEquals("Estudiar Kotlin", vm.uiState.value.tareas.first().titulo)
    }
}
```

---

## 5. Testear StateFlow con Turbine

```kotlin
// SIN Turbine — engorroso
@Test
fun `sin turbine`() = runTest {
    val estados = mutableListOf<TareasUiState>()
    val job = launch { vm.uiState.collect { estados.add(it) } }
    vm.agregarTarea("Tarea 1")
    delay(100)
    job.cancel()
    assertEquals(1, estados.last().tareas.size)
}

// CON Turbine — mucho más legible
@Test
fun `con turbine`() = runTest {
    vm.uiState.test {
        val estadoInicial = awaitItem()
        assertTrue(estadoInicial.tareas.isEmpty())

        vm.agregarTarea("Tarea 1")
        val estadoConTarea = awaitItem()
        assertEquals(1, estadoConTarea.tareas.size)

        cancelAndIgnoreRemainingEvents()
    }
}
```

---

## 6. Tests más importantes del curso

```kotlin
// Test 1: estado inicial correcto
@Test
fun `estado inicial tiene lista vacia y sin error`() = runTest {
    assertEquals(emptyList<Tarea>(), vm.uiState.value.tareas)
    assertNull(vm.uiState.value.error)
    assertFalse(vm.uiState.value.cargando)
}

// Test 2: validación de entrada
@Test
fun `agregar tarea con titulo vacio pone error en el estado`() = runTest {
    vm.agregarTarea("")
    assertNotNull(vm.uiState.value.error)
    assertTrue(vm.uiState.value.tareas.isEmpty())
}

// Test 3: toggle cambia el estado correctamente
@Test
fun `toggle tarea alterna completada`() = runTest {
    fake.setTareas(listOf(Tarea(1, "Tarea", completada = false)))
    vm.toggleTarea(1)
    assertTrue(vm.uiState.value.tareas.first().completada)
    vm.toggleTarea(1)
    assertFalse(vm.uiState.value.tareas.first().completada)
}

// Test 4: manejo de errores del repositorio
@Test
fun `error del repositorio se refleja en el estado`() = runTest {
    fake.lanzarError = true
    vm.agregarTarea("Tarea que fallará")
    assertNotNull(vm.uiState.value.error)
    assertTrue(vm.uiState.value.tareas.isEmpty())
}

// Test 5: eliminar tarea
@Test
fun `eliminar tarea la quita de la lista`() = runTest {
    fake.setTareas(listOf(Tarea(1, "Tarea 1"), Tarea(2, "Tarea 2"), Tarea(3, "Tarea 3")))
    vm.eliminarTarea(2)
    assertEquals(2, vm.uiState.value.tareas.size)
    assertFalse(vm.uiState.value.tareas.any { it.id == 2 })
}
```

---

## Ejercicios

### Ejercicio 1 — Suite de tests básica

Escribe los 5 tests mínimos del `TareasViewModel` usando el `FakeTareasRepositorio`:

1. Estado inicial correcto (lista vacía, sin error, sin carga)
2. Agregar tarea válida → aparece en la lista
3. Agregar tarea con título vacío → error en el estado, lista sin cambios
4. Toggle → cambia `completada`, doble toggle → vuelve al estado original
5. Eliminar tarea → desaparece de la lista, el resto permanece

**Criterios:**
- [ ] Los 5 tests pasan en verde
- [ ] Cada test tiene comentarios AAA claramente separados
- [ ] `@Before` configura el entorno, `@After` lo limpia
- [ ] Los nombres de los tests describen exactamente qué se testa

---

### Ejercicio 2 — Tests de filtro y búsqueda

Añade tests para la funcionalidad de filtro del ViewModel:

```kotlin
// Tests a escribir:
`filtro PENDIENTES solo muestra tareas no completadas`
`filtro COMPLETADAS solo muestra tareas completadas`
`busqueda por titulo filtra correctamente`
`busqueda case insensitive`
`busqueda vacia muestra todas las tareas`
```

**Criterios:**
- [ ] Los tests cubren los 5 casos
- [ ] Usan `fake.setTareas(listOf(...))` para preparar el estado
- [ ] Verifican `vm.uiState.value.tareasFiltradas`

---

### Ejercicio 3 — Tests con Turbine (Flow)

Reescribe los tests del ejercicio 1 usando Turbine para verificar la secuencia de estados emitidos:

```kotlin
@Test
fun `agregar tarea emite los estados correctos`() = runTest {
    vm.uiState.test {
        val inicial = awaitItem()
        assertTrue(inicial.tareas.isEmpty())

        vm.agregarTarea("Nueva tarea")
        val conTarea = awaitItem()
        assertEquals(1, conTarea.tareas.size)

        cancelAndIgnoreRemainingEvents()
    }
}
```

**Criterios:**
- [ ] Los tests verifican la SECUENCIA de estados, no solo el estado final
- [ ] Se usa `awaitItem()` para cada estado esperado
- [ ] Se finaliza con `cancelAndIgnoreRemainingEvents()`

---

## Soluciones

### Solución 1 — Suite básica completa

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class TareasViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fake: FakeTareasRepositorio
    private lateinit var vm: TareasViewModel

    @Before fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fake = FakeTareasRepositorio()
        vm   = TareasViewModel(fake)
    }

    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun `estado inicial tiene lista vacia y sin error`() = runTest {
        // Assert
        assertTrue(vm.uiState.value.tareas.isEmpty())
        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test fun `agregar tarea valida la añade a la lista`() = runTest {
        // Arrange
        fake.setTareas(emptyList())
        // Act
        vm.agregarTarea("Estudiar Kotlin")
        // Assert
        assertEquals(1, vm.uiState.value.tareas.size)
        assertEquals("Estudiar Kotlin", vm.uiState.value.tareas.first().titulo)
    }

    @Test fun `agregar tarea con titulo vacio establece error`() = runTest {
        vm.agregarTarea("")
        assertNotNull(vm.uiState.value.error)
        assertTrue(vm.uiState.value.tareas.isEmpty())
    }

    @Test fun `toggle tarea alterna el estado de completada`() = runTest {
        fake.setTareas(listOf(Tarea(1, "Tarea", completada = false)))
        vm.toggleTarea(1)
        assertTrue(vm.uiState.value.tareas.first().completada)
        vm.toggleTarea(1)
        assertFalse(vm.uiState.value.tareas.first().completada)
    }

    @Test fun `eliminar tarea la quita de la lista`() = runTest {
        fake.setTareas(listOf(Tarea(1,"T1"), Tarea(2,"T2"), Tarea(3,"T3")))
        vm.eliminarTarea(2)
        assertEquals(2, vm.uiState.value.tareas.size)
        assertFalse(vm.uiState.value.tareas.any { it.id == 2 })
    }
}
```

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| `java.lang.RuntimeException: Method getMainLooper not mocked` | viewModelScope usa `Dispatchers.Main` que no existe en JVM | Añade `Dispatchers.setMain(testDispatcher)` en `@Before` |
| Test pasa pero no verifica nada | `assertEquals(expected, actual)` en orden incorrecto | El primer argumento es el esperado, el segundo el real |
| `Flow` no emite en el test | Coroutine no ha tenido tiempo de ejecutarse | Usa `runTest` con `UnconfinedTestDispatcher` |
| Test pasa aunque debería fallar | La aserción tiene un bug | Verifica con `assertFalse(true)` — si pasa, el test no llega a la aserción |
| Turbine: `No more events` | Se consume más items de los emitidos | Verifica cuántos estados emite el ViewModel realmente |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| `@Test` | Marca un método como caso de test |
| `@Before` | Se ejecuta antes de cada test (setup) |
| `@After` | Se ejecuta después de cada test (teardown) |
| Patrón AAA | Arrange / Act / Assert — estructura clara de cada test |
| `runTest` | Ejecuta tests con coroutines de forma controlada |
| `UnconfinedTestDispatcher` | Ejecuta coroutines síncronamente en tests |
| Fake | Implementación de repositorio controlada para tests |
| Turbine `test {}` | Testa secuencias de estados emitidos por un Flow |

---

## Siguiente paso

→ Lección 12: [12-build-apk/README.md](../12-build-apk/README.md)
