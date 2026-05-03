# 📱 Curso Android PMDM — 2º DAM

> **Módulo: Programación Multimedia y Dispositivos Móviles**
> Autor: Joaquín Rodríguez Llanes | Versión 2.0 | Curso 2025-2026
> Stack: Kotlin · Jetpack Compose · MVVM · Room · Retrofit · Material 3

---

## Índice

1. [¿Qué vas a aprender?](#qué-vas-a-aprender)
2. [Requisitos previos](#requisitos-previos)
3. [Configuración del entorno](#configuración-del-entorno)
4. [Estructura del curso](#estructura-del-curso)
5. [Cómo usar los archivos de código](#cómo-usar-los-archivos-de-código)
6. [Lecciones — descripción completa](#lecciones--descripción-completa)
7. [Proyectos evaluables](#proyectos-evaluables)
8. [Evaluación](#evaluación)
9. [Flujo de entrega (Git)](#flujo-de-entrega-git)
10. [Recursos y documentación](#recursos-y-documentación)

---

## ¿Qué vas a aprender?

Este curso cubre el módulo **PMDM (Programación Multimedia y Dispositivos Móviles)** de 2º DAM completo. Al terminar serás capaz de:

- Desarrollar aplicaciones Android nativas profesionales con Kotlin
- Diseñar interfaces modernas con Jetpack Compose y Material 3
- Aplicar arquitectura MVVM con ViewModel y StateFlow
- Consumir APIs REST con Retrofit y manejar errores de red
- Persistir datos localmente con Room Database
- Crear apps que funcionen sin conexión (offline-first)
- Gestionar permisos de sistema en tiempo de ejecución
- Trabajar con cámara, audio y galería (multimedia)
- Escribir tests unitarios de ViewModel
- Generar y firmar APKs para distribución

**Alineación con el currículo oficial BOE:**

| RA | Descripción | Lecciones |
|----|-------------|-----------|
| RA1 | Entorno Android y plataformas móviles | L01, L02 |
| RA2 | Instalación y uso del entorno de desarrollo | L01 |
| RA3 | Diseño de interfaces gráficas | L03, L05, L06 |
| RA4 | Arquitectura y almacenamiento de datos | L04, L09, L10 |
| RA5 | Programación de aplicaciones. Permisos y sensores | L07, L08, L13 |
| RA6 | Aplicaciones multimedia: cámara, audio, galería | L14 |
| RA7 | Publicación de aplicaciones | L11, L12 |

---

## Requisitos previos

### Conocimientos necesarios
- **Kotlin básico** (se repasa en L01-L02, pero es mejor llegar con base)
- **Programación orientada a objetos** (clases, herencia, interfaces)
- **Git** — hacer commit, push, abrir una Pull Request

### Hardware mínimo
- 8 GB RAM (16 GB recomendado para ejecutar el emulador)
- 20 GB de espacio libre en disco
- Windows 10/11, macOS 12+, o Ubuntu 20.04+

---

## Configuración del entorno

### Para Lecciones 01 y 02 — VS Code (Kotlin puro)

Las dos primeras lecciones son Kotlin puro sin Android. Puedes ejecutarlas directamente en VS Code.

**Opción A — VS Code (recomendada para clase):**

1. Instala [VS Code](https://code.visualstudio.com/)
2. Instala la extensión **Kotlin** (fwcd)
3. Instala el JDK 17+: descarga [OpenJDK](https://adoptium.net/)
4. Instala el compilador Kotlin desde [kotlinlang.org/docs/command-line.html](https://kotlinlang.org/docs/command-line.html)
5. Verifica:
   ```bash
   java -version     # debe mostrar 17 o superior
   kotlinc -version  # debe mostrar Kotlin compiler version
   ```

**Ejecutar un archivo .kt desde VS Code:**
```bash
# Compilar
kotlinc lessons/01-setup-y-gradle/01_IntroAndroid.kt -include-runtime -d out.jar

# Ejecutar
java -jar out.jar
```

**Opción B — Android Studio (también válido):**
Android Studio incluye Kotlin. Abre el archivo `.kt` y pulsa el triángulo verde junto a `fun main()`.

---

### Para Lecciones 03-14 — Android Studio

Las lecciones de Android necesitan Android Studio con el SDK.

**Instalación:**

1. Descarga [Android Studio](https://developer.android.com/studio) (versión estable)
2. Ejecuta el instalador con opciones por defecto
3. En el primer arranque → **SDK Setup Wizard**:
   - Instala Android SDK 34 (API 34 = Android 14)
   - Acepta todas las licencias
4. Crea un emulador: **Device Manager → Create Device**
   - Dispositivo: Pixel 7 (o similar)
   - API: 34 (Android 14)

**Abre el proyecto base:**
```
File → Open → selecciona templates/proyecto-base-android/
```
Espera al Gradle Sync (~2-5 min la primera vez) y pulsa ▶️ Run.

Ver guía detallada: [docs/01-instalacion-android-studio.md](docs/01-instalacion-android-studio.md)

---

## Estructura del curso

```
Curso_Android_PMDM_2DAM/
│
├── README.md                          ← Estás aquí — guía completa del curso
│
├── docs/                              ← Documentación de apoyo
│   ├── 00-introduccion.md             — Presentación del módulo PMDM
│   ├── 01-instalacion-android-studio.md
│   ├── 02-flujo-trabajo-git-y-entregas.md
│   ├── 03-guia-evaluacion.md
│   ├── 04-solucion-problemas.md
│   ├── 05-guia-clase-2h-todo-compose.md
│   └── 06-guia-clase-1h-todo-compose.md
│
├── syllabus/
│   ├── temario.md                     ← Temario completo con objetivos por lección
│   └── calendario-sugerido.md         ← Distribución semanal
│
├── lessons/                           ← 14 lecciones teoría + práctica + código
│   ├── 01-setup-y-gradle/
│   │   ├── README.md                  — Teoría de la lección
│   │   ├── ejercicios.md              — Ejercicios con criterios
│   │   ├── soluciones.md              — Soluciones explicadas
│   │   └── 01_IntroAndroid.kt         ← CÓDIGO: arranca en VS Code
│   │
│   ├── 02-kotlin-essentials/
│   │   ├── README.md
│   │   ├── ejercicios.md
│   │   ├── soluciones.md
│   │   └── 02_KotlinEssentials.kt     ← CÓDIGO: arranca en VS Code
│   │
│   ├── 03-compose-basics/
│   │   ├── README.md
│   │   ├── ejercicios.md
│   │   ├── soluciones.md
│   │   └── 03_ComposeBasics.kt        ← CÓDIGO: referencia para Android Studio
│   │
│   ├── 04-mvvm-ui-state/              (misma estructura)
│   ├── 05-navigation/
│   ├── 06-listas-y-rendimiento/
│   ├── 07-api-retrofit/
│   ├── 08-coroutines-flow/
│   ├── 09-room-database/
│   ├── 10-offline-first/
│   ├── 11-testing/
│   ├── 12-build-apk/
│   ├── 13-permisos/                   ← NUEVA — Permisos en tiempo de ejecución
│   └── 14-multimedia/                 ← NUEVA — Cámara, audio, galería
│
├── projects/                          ← 2 proyectos evaluables
│   ├── todo-compose/
│   │   ├── enunciado.md               — Qué hay que hacer
│   │   ├── rubric.md                  — Cómo se puntúa
│   │   └── starter/                   ← Proyecto Android Studio (abre esta carpeta)
│   └── posts-offline/
│       ├── enunciado.md
│       ├── rubric.md
│       └── starter/
│
└── templates/
    ├── proyecto-base-android/         ← Proyecto Android completo para las lecciones
    │   ├── README.md                  — Cómo abrirlo y usarlo
    │   ├── settings.gradle.kts
    │   ├── build.gradle.kts
    │   ├── gradle/libs.versions.toml
    │   └── app/...                    — Código fuente organizado por lección
    ├── PR_CHECKLIST.md
    └── Rubrica_base.md
```

---

## Cómo usar los archivos de código

Cada lección tiene un archivo `.kt` con el código completo y comentado. Así es como funciona:

### Lecciones 01 y 02 — Kotlin puro (VS Code)

```bash
# Ejecutar directamente
kotlinc lessons/02-kotlin-essentials/02_KotlinEssentials.kt -include-runtime -d out.jar
java -jar out.jar
```

El archivo tiene `fun main()` y puedes ver el resultado en la consola. Tiene secciones marcadas con:
- `//! SECCIÓN` → título del bloque
- `// ?` → explicación teórica
- `// *` → buena práctica
- `// TODO` → ejercicio que debes completar tú

### Lecciones 03-14 — Android (Android Studio)

Estos archivos son **código de referencia** para Android Studio. No arrancan solos (necesitan el entorno Android). Hay dos formas de usarlos:

**Opción A — Proyecto base (recomendada):**
1. Abre `templates/proyecto-base-android/` en Android Studio
2. Cada lección tiene su propia pantalla ya wired up
3. Busca los `// TODO` y completa el código
4. Pulsa Run para ver el resultado en el emulador

**Opción B — Referencia mientras lees:**
Abre el `.kt` de la lección en paralelo con el `README.md` para ver el código mientras estudias la teoría. Luego lo aplicas en tu proyecto.

---

## Lecciones — descripción completa

| # | Lección | Qué aprenderás | Tipo |
|---|---------|----------------|------|
| 01 | Setup y Gradle | Entorno Android, estructura proyecto, Gradle, primeros pasos con Kotlin | VS Code |
| 02 | Kotlin Essentials | Null safety, data classes, colecciones, scope functions, sealed classes, lambdas | VS Code |
| 03 | Compose Basics | UI declarativa, Composables, Modifier, layouts, Material 3, estado local | Android Studio |
| 04 | MVVM y UI State | ViewModel, StateFlow, UiState con sealed class, separación de responsabilidades | Android Studio |
| 05 | Navigation Compose | NavController, rutas, argumentos, bottom bar, deep links | Android Studio |
| 06 | Listas y rendimiento | LazyColumn, keys, paginación, pull-to-refresh, estados vacíos | Android Studio |
| 07 | API con Retrofit | OkHttp, Retrofit setup, endpoints REST, serialización JSON, manejo errores | Android Studio |
| 08 | Coroutines y Flow | suspend functions, Dispatchers, StateFlow, Flow operators, viewModelScope | Android Studio |
| 09 | Room Database | Entities, DAO, migrations, queries con Flow, operaciones CRUD | Android Studio |
| 10 | Offline First | Repository pattern, cache, sincronización API+Room, manejo conectividad | Android Studio |
| 11 | Testing | JUnit, testing de ViewModel, fakes, testing de coroutines, UI state tests | Android Studio |
| 12 | Build y APK | Build variants, firmado APK, ProGuard/R8, GitHub Actions CI/CD | Android Studio |
| 13 | Permisos | Permisos peligrosos, ActivityResultContracts, flujo completo, rationale | Android Studio |
| 14 | Multimedia | CameraX, galería, audio con MediaPlayer, FileProvider | Android Studio |

---

## Proyectos evaluables

### Proyecto 1 — Todo Compose (30% nota final)
**Entrega:** Semana 7

App de gestión de tareas con persistencia local.

| Requisito mínimo (5/10) | Requisito máximo (10/10) |
|------------------------|--------------------------|
| App compila sin errores | Todo lo del mínimo + |
| Lista de tareas funcional | Editar tarea existente |
| Crear nueva tarea | Eliminar con confirmación |
| Marcar como completada | Filtro pendientes/completadas |
| Datos persisten con Room | Mínimo 3 tests de ViewModel |
| | UI cuidada Material 3 |

Ver: [projects/todo-compose/enunciado.md](projects/todo-compose/enunciado.md)

---

### Proyecto 2 — App API + Offline (40% nota final)
**Entrega:** Semana 14

App que consume una API REST y funciona sin conexión.

| Requisito mínimo (5/10) | Requisito máximo (10/10) |
|------------------------|--------------------------|
| App compila sin errores | Todo lo del mínimo + |
| Lista desde API | Búsqueda o filtrado |
| Pantalla de detalle | Modo offline completo |
| Loading / Error básico | Estados: Loading/Success/Error/Empty |
| Cache con Room | Mínimo 5 tests de ViewModel |
| | Pull-to-refresh |
| | UI excepcional Material 3 |

Ver: [projects/posts-offline/enunciado.md](projects/posts-offline/enunciado.md)

---

## Evaluación

| Componente | Peso | Descripción |
|------------|------|-------------|
| Proyecto 1: Todo Compose | 30% | App de tareas con Room |
| Proyecto 2: API + Offline | 40% | App con API REST y cache |
| Ejercicios y participación | 30% | Trabajo continuo, calidad de código, PRs |

### Para aprobar la asignatura necesitas:
- Nota final ≥ 5
- Al menos 4/10 en cada proyecto
- Al menos 40% de ejercicios entregados

### Penalizaciones importantes

| Motivo | Penalización |
|--------|--------------|
| Entrega tardía (≤ 3 días) | -1 punto |
| Entrega tardía (> 3 días) | -2 puntos |
| CI no pasa (tests/lint/build) | -1 punto |
| Código copiado sin entender | -50% a -100% |
| No usar arquitectura MVVM | -1 punto |

---

## Flujo de entrega (Git)

```bash
# 1. Crea tu rama de trabajo
git checkout -b entrega/proyecto-1-tu-nombre

# 2. Trabaja en el código
cd projects/todo-compose/starter
# ... haz tus cambios ...

# 3. Commits frecuentes con mensajes claros
git add .
git commit -m "feat: añadir pantalla de lista de tareas con LazyColumn"

# 4. Push y abre Pull Request
git push origin entrega/proyecto-1-tu-nombre
```

Al abrir la PR, GitHub Actions ejecuta automáticamente:
- `./gradlew test` — tests unitarios
- `./gradlew lint` — análisis estático
- `./gradlew assembleDebug` — compilación APK

**Todos los checks deben pasar** para que la entrega sea válida.

Ver guía completa: [docs/02-flujo-trabajo-git-y-entregas.md](docs/02-flujo-trabajo-git-y-entregas.md)

---

## Recursos y documentación

### Internos (dentro del curso)
- [Temario completo](syllabus/temario.md)
- [Guía de evaluación](docs/03-guia-evaluacion.md)
- [Solución de problemas](docs/04-solucion-problemas.md)
- [Guía de instalación Android Studio](docs/01-instalacion-android-studio.md)

### Externos (complementarios)
- [Android Developers — documentación oficial](https://developer.android.com/docs)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Kotlin Docs](https://kotlinlang.org/docs/home.html)
- [Material 3 para Android](https://m3.material.io/develop/android)
- [Codelabs de Android](https://developer.android.com/courses/android-basics-compose/course)

### Stack tecnológico

| Tecnología | Versión | Para qué se usa |
|------------|---------|-----------------|
| Kotlin | 1.9+ | Lenguaje principal |
| Jetpack Compose | 1.6+ | UI declarativa |
| Material 3 | 1.2+ | Componentes de diseño |
| ViewModel (Lifecycle) | 2.7+ | Arquitectura MVVM |
| Room | 2.6+ | Base de datos local SQLite |
| Retrofit | 2.9+ | Llamadas a APIs REST |
| OkHttp | 4.12+ | Cliente HTTP |
| Coroutines | 1.7+ | Programación asíncrona |
| Flow / StateFlow | 1.7+ | Streams reactivos |
| Navigation Compose | 2.7+ | Navegación entre pantallas |
| Coil | 2.5+ | Carga de imágenes |
| CameraX | 1.3+ | Acceso a cámara |
| JUnit | 4.13+ | Tests unitarios |
| MockK / Fake | — | Mocking en tests |

---

> Leer el `README.md` de cada lección antes de abrir el archivo de código.
> Los `// TODO` son los ejercicios: intenta completarlos antes de mirar `soluciones.md`.
> Pregunta en clase o abre un Issue si te bloqueas más de 20 minutos.
