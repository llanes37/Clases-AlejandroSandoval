# Temario — Curso Android PMDM 2º DAM

## Información general

| Aspecto | Detalle |
|---------|---------|
| Módulo | Programación Multimedia y Dispositivos Móviles |
| Ciclo | 2º DAM |
| Duración | 14 semanas (~112 horas lectivas) |
| Tecnologías | Kotlin, Jetpack Compose, MVVM, Room, Retrofit, CameraX |
| Currículo | Real Decreto 450/2010 — Resultados de Aprendizaje RA1-RA7 |

---

## Mapa de lecciones y Resultados de Aprendizaje

| Lección | Título | RA BOE |
|---------|--------|--------|
| 01 | Setup y Gradle | RA1, RA2 |
| 02 | Kotlin Essentials | RA1 |
| 03 | Compose Basics | RA3 |
| 04 | MVVM y UI State | RA3, RA4 |
| 05 | Navigation Compose | RA3 |
| 06 | Listas y rendimiento | RA3 |
| 07 | API con Retrofit | RA5 |
| 08 | Coroutines y Flow | RA5 |
| 09 | Room Database | RA4 |
| 10 | Offline First | RA4, RA5 |
| 11 | Testing | RA7 |
| 12 | Build y APK | RA7 |
| 13 | Permisos en tiempo de ejecución | RA5 |
| 14 | Multimedia: cámara, audio, galería | RA6 |

---

## Unidad 1: Fundamentos del entorno Android

### Lección 01: Setup y Gradle

**Archivo de código:** `01_IntroAndroid.kt` — ejecuta en VS Code con `kotlinc`

**Contenidos:**
- Plataforma Android: versiones, cuota de mercado, ciclo de vida de SO
- Instalación y configuración de Android Studio
- Estructura de un proyecto Android (módulos, Gradle, manifest)
- Sistema de build Gradle: build.gradle.kts, libs.versions.toml
- Dependencias y plugins
- AndroidManifest.xml: activities, permisos, intent-filter
- Ejecución en emulador y dispositivo físico
- Comandos Gradle desde terminal

**Objetivos:**
- Configurar el entorno de desarrollo completo
- Entender la estructura de carpetas de un proyecto Android
- Saber añadir dependencias al proyecto usando el version catalog
- Ejecutar una app en el emulador

---

### Lección 02: Kotlin Essentials

**Archivo de código:** `02_KotlinEssentials.kt` — ejecuta en VS Code con `kotlinc`

**Contenidos:**
- Variables (`val` vs `var`) y tipos básicos
- Null safety: `?`, `?.`, `?:`, `!!`, `let`
- Funciones y parámetros con valor por defecto
- Data classes, `copy()` y destructuring
- Colecciones: List, MutableList, Map, Set
- Operaciones funcionales: `filter`, `map`, `reduce`, `groupBy`, `sortedBy`, `first`, `any`, `all`
- Scope functions: `let`, `run`, `apply`, `also`, `with`
- Extension functions
- Sealed classes y `when` exhaustivo
- Higher-order functions y lambdas
- Object y companion object

**Objetivos:**
- Dominar la sintaxis de Kotlin para Android
- Usar null safety sin recurrir a `!!`
- Trabajar con colecciones de forma funcional
- Aplicar scope functions en el contexto correcto

---

## Unidad 2: Interfaces de usuario con Jetpack Compose

### Lección 03: Compose Basics

**Archivo de código:** `03_ComposeBasics.kt` — referencia para Android Studio

**Contenidos:**
- Paradigma declarativo vs imperativo (diferencia con XML)
- Composables: definición, recomposición, jerarquía
- Modificadores (Modifier): padding, fillMaxSize, clickable, background
- Layouts: Column, Row, Box, LazyColumn
- Material 3: Surface, Scaffold, TopAppBar, Card, Button, TextField
- Estado local: `remember` y `mutableStateOf`
- Preview de composables (`@Preview`)
- `@Composable` vs funciones normales

**Objetivos:**
- Entender el paradigma declarativo
- Crear interfaces con composables y Material 3
- Manejar estado local en composables
- Usar Previews para iterar rápido

---

### Lección 04: MVVM y UI State

**Archivo de código:** `04_MVVM_UiState.kt` — referencia para Android Studio

**Contenidos:**
- Patrón MVVM en Android (Model-View-ViewModel)
- ViewModel y su ciclo de vida (sobrevive a rotaciones)
- `MutableStateFlow` y `StateFlow`
- `collectAsState` en Compose
- UiState con sealed class (Loading, Success, Error, Empty)
- UiState con data class (múltiples campos)
- Eventos one-shot con `SharedFlow`
- Inyección de dependencias manual (`ViewModelProvider.Factory`)
- Separación de responsabilidades: UI no llama a la red directamente

**Objetivos:**
- Implementar MVVM correctamente en Android
- Modelar todos los estados posibles de la UI
- Separar lógica de negocio de la capa de presentación

---

## Unidad 3: Navegación y listas

### Lección 05: Navigation Compose

**Archivo de código:** `05_Navigation.kt` — referencia para Android Studio

**Contenidos:**
- NavController y NavHost
- Definición de rutas como sealed class o enum
- Navegación entre pantallas: `navigate()`, `popBackStack()`
- Paso de argumentos (String, Int) entre pantallas
- Deep links
- Bottom Navigation Bar
- Gestión del back stack

**Objetivos:**
- Configurar navegación en una app multi-pantalla
- Pasar datos entre pantallas de forma segura
- Implementar Bottom Navigation

---

### Lección 06: Listas y rendimiento

**Archivo de código:** `06_Listas.kt` — referencia para Android Studio

**Contenidos:**
- `LazyColumn` y `LazyRow` vs Column normal
- `items`, `itemsIndexed`, keys para evitar recomposiciones
- Optimización: `key` en listas, `remember`, `derivedStateOf`
- Paginación básica
- Pull to Refresh con `SwipeRefresh`
- Estados de lista: vacía, cargando, con error
- Sticky headers

**Objetivos:**
- Implementar listas eficientes sin lag
- Evitar recomposiciones innecesarias
- Manejar todos los estados de una lista

---

## Unidad 4: Conexión con APIs

### Lección 07: API con Retrofit

**Archivo de código:** `07_Retrofit.kt` — referencia para Android Studio

**Contenidos:**
- Cliente HTTP: OkHttp + Retrofit
- Setup en Gradle: dependencias y versiones
- Definición de interfaces con `@GET`, `@POST`, `@PUT`, `@DELETE`
- Serialización JSON con `kotlinx.serialization`
- Interceptores: logging, autenticación con token
- Manejo de errores HTTP y de red
- `safeApiCall` — wrapper para capturar errores

**Objetivos:**
- Configurar Retrofit en un proyecto Android
- Definir y consumir endpoints REST
- Serializar/deserializar JSON correctamente
- Manejar errores de red de forma robusta

---

### Lección 08: Coroutines y Flow

**Archivo de código:** `08_Coroutines.kt` — referencia para Android Studio

**Contenidos:**
- ¿Por qué coroutines? El problema del hilo principal
- `suspend` functions
- Dispatchers: `Main`, `IO`, `Default`
- `viewModelScope` y `lifecycleScope`
- `launch` vs `async`
- `Flow` básico y emisión de valores
- `StateFlow` y `SharedFlow`
- Operadores de Flow: `map`, `filter`, `catch`, `onEach`, `debounce`
- `collectLatest` vs `collect`

**Objetivos:**
- Usar coroutines para operaciones asíncronas (red, base de datos)
- Entender los Dispatchers y cuándo usar cada uno
- Trabajar con Flow para streams reactivos
- Integrar Flow con ViewModel correctamente

---

## Unidad 5: Persistencia local

### Lección 09: Room Database

**Archivo de código:** `09_Room.kt` — referencia para Android Studio

**Contenidos:**
- Arquitectura de Room: Entity, DAO, Database
- Anotaciones: `@Entity`, `@PrimaryKey`, `@ColumnInfo`
- DAO con anotaciones: `@Query`, `@Insert`, `@Update`, `@Delete`
- `@Database` y creación de la instancia singleton
- Migraciones y `fallbackToDestructiveMigration`
- Queries básicas y avanzadas con WHERE, ORDER BY, JOIN
- Room + Flow: observar cambios en tiempo real
- Room + Coroutines: operaciones CRUD asíncronas

**Objetivos:**
- Configurar Room en un proyecto Android
- Definir entidades y relaciones entre tablas
- Implementar CRUD completo con DAO
- Observar cambios de la base de datos con Flow

---

### Lección 10: Offline First

**Archivo de código:** `10_OfflineFirst.kt` — referencia para Android Studio

**Contenidos:**
- Patrón Repository: abstracción de fuentes de datos
- Single Source of Truth (SSOT): Room es la fuente de verdad
- Sincronización API → Room → UI
- Estrategias de cache: cache-first, network-first, stale-while-revalidate
- Detección de conectividad con `ConnectivityManager`
- Manejo de conflictos entre datos locales y remotos
- `@Upsert` en Room para insertar o actualizar

**Objetivos:**
- Implementar el patrón Repository correctamente
- Crear apps que funcionen sin conexión
- Sincronizar datos locales y remotos de forma robusta
- Detectar cambios de conectividad

---

## Unidad 6: Testing y distribución

### Lección 11: Testing de ViewModel

**Archivo de código:** `11_Testing.kt` — referencia para Android Studio

**Contenidos:**
- Tipos de tests: unitarios, integración, UI
- JUnit 4: `@Test`, `@Before`, `@BeforeClass`
- Patrón AAA: Arrange, Act, Assert
- Testing de ViewModel con `TestCoroutineDispatcher`
- Fakes vs Mocks: cuándo usar cada uno
- Testing de StateFlow y estados de UI
- `turbine` para testing de Flow
- Cobertura de tests

**Objetivos:**
- Escribir tests unitarios de ViewModel
- Usar fakes para aislar dependencias
- Testear coroutines y Flow correctamente
- Verificar estados de UI en los tests

---

### Lección 12: Build y APK

**Archivo de código:** `12_BuildAPK.kt` — referencia para Android Studio

**Contenidos:**
- Build variants: debug y release
- Firmado de APK: keystore, jarsigner
- `ProGuard / R8`: ofuscación y shrinking
- Generación de APK y AAB (Android App Bundle)
- Versionado: `versionCode` y `versionName`
- GitHub Actions: CI/CD para Android
- Checklist de entrega
- Subida a Play Store (introducción)

**Objetivos:**
- Generar APK de release firmado
- Configurar ProGuard correctamente
- Automatizar builds con GitHub Actions
- Preparar una app para distribución

---

## Unidad 7: Permisos y Multimedia (RA5 y RA6 BOE)

### Lección 13: Permisos en tiempo de ejecución

**Archivo de código:** `13_Permisos.kt` — referencia para Android Studio

**Contenidos:**
- Tipos de permisos: normales vs peligrosos
- Declaración en AndroidManifest.xml
- `ActivityResultContracts.RequestPermission` y `RequestMultiplePermissions`
- Flujo completo: pedir → resultado → rationale → denegado permanentemente
- `shouldShowRequestPermissionRationale`
- Permisos más comunes: CAMERA, RECORD_AUDIO, ACCESS_FINE_LOCATION, READ_MEDIA_IMAGES
- Buenas prácticas: pedir solo cuando se necesita, explicar por qué
- Permisos en Android 13+ (granulares para multimedia)

**Objetivos:**
- Gestionar el ciclo completo de permisos en tiempo de ejecución
- Mostrar rationale cuando el usuario deniega un permiso
- Guiar al usuario a ajustes del sistema si deniega permanentemente
- Conocer los cambios de permisos en versiones recientes de Android

---

### Lección 14: Multimedia — cámara, audio y galería

**Archivo de código:** `14_Multimedia.kt` — referencia para Android Studio

**Contenidos:**
- **CameraX:** setup, Preview, ImageCapture, análisis de imagen
- Guardar foto con FileProvider y URI segura
- **Galería de imágenes:** `ActivityResultContracts.PickVisualMedia` (Photo Picker)
- **Carga de imágenes con Coil:** `AsyncImage`, caché, placeholder
- **Audio con MediaPlayer:** reproducir, pausar, seekTo, liberar recursos
- **Grabación de audio:** `MediaRecorder`, permisos RECORD_AUDIO, guardar archivo
- URIs vs rutas de archivo: qué usar en Android moderno
- Compatibilidad con distintas versiones de Android

**Objetivos:**
- Implementar captura de fotos con CameraX
- Seleccionar imágenes de la galería con el Photo Picker moderno
- Reproducir y grabar audio con MediaPlayer y MediaRecorder
- Mostrar imágenes de forma eficiente con Coil

---

## Proyectos evaluables

### Proyecto 1: Todo Compose

**Semana de entrega:** 7
**Lecciones prerequisito:** 01-09

App de gestión de tareas con persistencia local usando Room. Mínimo 2 pantallas (lista y detalle/crear). CRUD completo con filtros y validaciones.

### Proyecto 2: App API + Offline

**Semana de entrega:** 14
**Lecciones prerequisito:** 01-14

App que consume una API REST, cachea datos en Room para funcionamiento offline, y maneja correctamente todos los estados (loading, error, vacío, sin conexión).

---

## Competencias profesionales al finalizar

### Técnicas
- Desarrollo de apps Android nativas con stack profesional
- Arquitectura de software (MVVM, Repository, offline-first)
- Consumo de APIs REST y gestión de errores
- Persistencia local con SQLite/Room
- Multimedia: cámara, audio, galería
- Permisos de sistema en tiempo de ejecución
- Testing básico de capas de negocio
- CI/CD con GitHub Actions
- Control de versiones con Git

### Transversales
- Resolución de problemas con herramientas de debug
- Documentación de código y PRs
- Trabajo con feedback (code review)
- Autonomía para consultar documentación oficial
