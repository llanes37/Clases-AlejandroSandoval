# Calendario sugerido — 14 semanas

> Distribución orientativa. Las fechas exactas las fija el profesor al inicio del trimestre.

---

## Visión general

```
Sem   1    2    3    4    5    6    7    8    9   10   11   12   13   14
      │────│────│────│────│────│────│────│────│────│────│────│────│────│
      L01  L02  L03  L04  L05  L06  L07  L08  L09 L10  L11  L12  L13  L14
                                              ↑P1             ↑P2
                                          (semana 9)       (semana 14)
```

| Bloque | Semanas | Contenido | Entregable |
|--------|---------|-----------|------------|
| Fundamentos Kotlin | 1-2 | L01 Setup + L02 Kotlin Essentials | Ejercicios |
| UI declarativa | 3-4 | L03 Compose + L04 MVVM | Ejercicios |
| Navegación y listas | 5-6 | L05 Nav + L06 Listas | Ejercicios + Inicio P1 |
| APIs y asincronía | 7-8 | L07 Retrofit + L08 Coroutines | Ejercicios + Trabajo P1 |
| Persistencia | 9 | L09 Room | **Entrega Proyecto 1 (30%)** |
| Arquitectura avanzada | 10-12 | L10 Offline + L11 Testing + L12 Build | Ejercicios + Inicio P2 |
| Plataforma Android | 13-14 | L13 Permisos + L14 Multimedia | **Entrega Proyecto 2 (40%)** |

---

## Semana 1 — Setup y primeros pasos

### Objetivos
- Entorno de desarrollo configurado (VS Code + Android Studio)
- Primer proyecto Android ejecutándose en el emulador
- Introducción a Kotlin: variables, control de flujo, funciones

### Contenido

| Día | Actividad | Herramienta |
|-----|-----------|-------------|
| 1 | L01: Estructura de proyecto Android, Gradle, Manifest | Android Studio |
| 2 | L01: Crear primer proyecto, ejecutar en emulador | Android Studio |
| 3 | L01: Comandos Gradle, dependencias, ejercicios | Terminal |
| 4 | `01_IntroAndroid.kt` — variables, tipos, control de flujo | VS Code |

### Entregables
- Ejercicios del README de la lección 01

---

## Semana 2 — Kotlin Essentials

### Objetivos
- Null safety sin `!!`
- Data classes, colecciones y scope functions
- Preparados para escribir Kotlin idiomático en Android

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | `02_KotlinEssentials.kt` — null safety y data classes |
| 2 | Colecciones: filter, map, groupBy, sortedBy |
| 3 | Scope functions: apply, let, also, run, with |
| 4 | Extension functions + sealed classes + ejercicios completos |

### Entregables
- Ejercicios del README de la lección 02

---

## Semana 3 — Compose Basics

### Objetivos
- Entender el paradigma declarativo
- Crear interfaces con composables y Material 3
- Estado local con `remember` y `mutableStateOf`

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | Apertura proyecto base. Composables y recomposición. |
| 2 | Modifier, Column, Row, Box — layouts básicos |
| 3 | Material 3: Card, Button, TextField, Switch, Scaffold |
| 4 | Estado local y `@Preview` — ejercicios |

### Entregables
- Ejercicios del README de la lección 03

---

## Semana 4 — MVVM y UI State

### Objetivos
- Arquitectura MVVM en Android
- ViewModel que sobrevive a la rotación
- Modelar todos los estados de la UI

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | El problema sin arquitectura. Patrón MVVM explicado. |
| 2 | ViewModel + MutableStateFlow + viewModelScope |
| 3 | UiState: sealed class y data class. Propiedades derivadas. |
| 4 | Eventos one-shot con SharedFlow — ejercicios |

### Entregables
- Ejercicios del README de la lección 04

---

## Semana 5 — Navigation Compose

### Objetivos
- Grafo de navegación con NavHost
- Paso de argumentos entre pantallas
- Bottom Navigation Bar

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | NavController, NavHost, rutas con sealed class |
| 2 | Argumentos obligatorios y opcionales |
| 3 | Back stack — popBackStack, launchSingleTop |
| 4 | Bottom Navigation Bar — ejercicios |

### Entregables
- Ejercicios del README de la lección 05

---

## Semana 6 — Listas y rendimiento + Inicio Proyecto 1

### Objetivos
- LazyColumn eficiente con `key`
- Sticky headers y pull-to-refresh
- Comenzar el Proyecto 1

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | LazyColumn vs Column. Por qué `key` es crítico. |
| 2 | Estados de lista: Loading / Success / Error / Empty |
| 3 | Sticky headers, LazyRow, derivedStateOf |
| 4 | **Inicio Proyecto 1** — planificación y estructura |

### Entregables
- Ejercicios del README de la lección 06
- **Inicio Proyecto 1** — rama creada, estructura base

---

## Semana 7 — API con Retrofit

### Objetivos
- Retrofit + OkHttp configurados
- Serialización JSON con kotlinx.serialization
- Manejo robusto de errores de red

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | Setup Retrofit + OkHttp + serialization. Interface API. |
| 2 | @GET, @POST, @Path, @Query, @Body |
| 3 | safeApiCall wrapper. NetworkResult sealed class. |
| 4 | Interceptores de logging — ejercicios + trabajo P1 |

### Entregables
- Ejercicios del README de la lección 07
- Avance Proyecto 1

---

## Semana 8 — Coroutines y Flow

### Objetivos
- Programación asíncrona correcta en Android
- StateFlow para estado reactivo
- debounce y collectLatest

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | El problema del Main Thread. suspend functions. Dispatchers. |
| 2 | launch vs async. Paralelismo con async/await. |
| 3 | Flow básico. Operadores: map, filter, catch, debounce. |
| 4 | StateFlow en ViewModel. collectAsState. — ejercicios + trabajo P1 |

### Entregables
- Ejercicios del README de la lección 08
- Avance Proyecto 1 con coroutines integradas

---

## Semana 9 — Room Database + Entrega Proyecto 1

### Objetivos
- Configurar Room en un proyecto
- CRUD con DAO y Flow observable
- Completar y entregar el Proyecto 1

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | Entity, DAO, Database. @Upsert, Flow en DAO. |
| 2 | Room en el Proyecto 1 — integrar persistencia |
| 3 | Pulir tests, lint y CI del Proyecto 1 |
| 4 | **ENTREGA PROYECTO 1** — PR abierta y CI en verde |

### Entregables
- Ejercicios del README de la lección 09
- **📦 Proyecto 1: Todo Compose — 30% nota final**

---

## Semana 10 — Offline First

### Objetivos
- Room como Single Source of Truth
- Patrón Repository
- Detección de conectividad

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | Arquitectura offline-first. Flujo de datos: API → Room → UI. |
| 2 | Mappers entre capas. Repository pattern. |
| 3 | Estrategias: cache-first y network-first. |
| 4 | ConnectivityManager + Flow de conectividad — ejercicios |

### Entregables
- Ejercicios del README de la lección 10

---

## Semana 11 — Testing

### Objetivos
- Tests unitarios de ViewModel con JUnit 4
- Fakes para aislar dependencias
- Turbine para testear Flow

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | Por qué testear. JUnit 4. Patrón AAA. |
| 2 | Fakes vs Mocks. FakeRepositorio. |
| 3 | runTest y UnconfinedTestDispatcher. |
| 4 | Turbine para testear StateFlow — ejercicios |

### Entregables
- Ejercicios del README de la lección 11

---

## Semana 12 — Build y APK + Inicio Proyecto 2

### Objetivos
- Generar APK firmado
- Configurar ProGuard/R8
- Comenzar el Proyecto 2

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | Build types. Keystore y firma. Versionado. |
| 2 | ProGuard/R8 básico. APK vs AAB. |
| 3 | GitHub Actions — CI/CD. Checklist de entrega. |
| 4 | **Inicio Proyecto 2** — planificación y estructura base |

### Entregables
- Ejercicios del README de la lección 12
- **Inicio Proyecto 2** — rama creada, estructura base

---

## Semana 13 — Permisos en tiempo de ejecución

### Objetivos
- Gestionar el ciclo completo de permisos
- Rationale, denegación permanente, ir a Ajustes
- Permisos granulares en Android 13+

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | Tipos de permisos. Flujo completo. Manifest. |
| 2 | ActivityResultContracts. GestorPermiso reutilizable. |
| 3 | shouldShowRequestPermissionRationale. Ir a Ajustes. |
| 4 | Permisos en Android 13+. Ejercicios + trabajo P2. |

### Entregables
- Ejercicios del README de la lección 13
- Avance Proyecto 2

---

## Semana 14 — Multimedia + Entrega Proyecto 2

### Objetivos
- Cámara con CameraX
- Galería con Photo Picker
- Audio con MediaPlayer y MediaRecorder
- Completar y entregar el Proyecto 2

### Contenido

| Día | Actividad |
|-----|-----------|
| 1 | Photo Picker + Coil. CameraX setup y captura. |
| 2 | MediaPlayer — reproducción de audio. |
| 3 | Pulir tests, lint y CI del Proyecto 2 |
| 4 | **ENTREGA PROYECTO 2** — PR abierta y CI en verde |

### Entregables
- Ejercicios del README de la lección 14
- **📦 Proyecto 2: App API + Offline — 40% nota final**

---

## Resumen de entregas

| Semana | Entrega | Peso |
|--------|---------|------|
| 1 | Ejercicios L01 | Participación |
| 2 | Ejercicios L02 | Participación |
| 3 | Ejercicios L03 | Participación |
| 4 | Ejercicios L04 | Participación |
| 5 | Ejercicios L05 | Participación |
| 6 | Ejercicios L06 | Participación |
| 7 | Ejercicios L07 | Participación |
| 8 | Ejercicios L08 | Participación |
| **9** | **Proyecto 1 — Todo Compose** | **30%** |
| 9 | Ejercicios L09 | Participación |
| 10 | Ejercicios L10 | Participación |
| 11 | Ejercicios L11 | Participación |
| 12 | Ejercicios L12 | Participación |
| 13 | Ejercicios L13 | Participación |
| **14** | **Proyecto 2 — App API + Offline** | **40%** |
| 14 | Ejercicios L14 | Participación |

**Participación total (ejercicios): 30%**

Fecha límite ejercicios: **domingo 23:59** de cada semana
Fecha límite proyectos: **viernes 23:59** de la semana indicada

---

## Carga de trabajo estimada

| Tipo | Horas/semana normal | Semana de entrega proyecto |
|------|--------------------|-----------------------------|
| Clases/teoría | 3-4h | 3-4h |
| Ejercicios lección | 2-3h | — |
| Trabajo en proyecto | 1-2h | 6-10h |
| **Total** | **6-9h** | **9-14h** |

> Las semanas de entrega de proyecto (9 y 14) requieren más dedicación. Empieza el proyecto en cuanto se indique, no dejes todo para el final.

---

## Consejos por fase

### Semanas 1-2: Kotlin en VS Code
- Ejecuta `01_IntroAndroid.kt` y `02_KotlinEssentials.kt` desde VS Code
- Completa todos los TODO antes de pasar a la siguiente sección
- Si ya sabes Kotlin, aprovecha para reforzar scope functions y sealed classes

### Semanas 3-6: UI y arquitectura
- Practica Compose hasta que te salga natural — crea composables pequeños y combínalos
- No empieces el Proyecto 1 sin entender bien MVVM + StateFlow
- Empieza el Proyecto 1 en semana 6, no en semana 9

### Semanas 7-9: APIs y datos + Proyecto 1
- Entiende bien las coroutines antes de Retrofit y Room
- El Proyecto 1 debe tener tests — no los dejes para el último día
- Verifica que el CI pasa antes de entregar

### Semanas 10-14: Arquitectura avanzada + Proyecto 2
- El Proyecto 2 es más complejo — empieza en semana 12, no en semana 14
- Los tests del P2 son obligatorios (mínimo 5)
- Permisos y multimedia son contenido de examen en el BOE — no te los saltes
