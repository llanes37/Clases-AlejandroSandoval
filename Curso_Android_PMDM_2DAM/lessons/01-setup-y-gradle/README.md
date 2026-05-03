# Lección 01 — Setup y Gradle

> **Archivo de código:** `01_IntroAndroid.kt`
> **Cómo ejecutar:** `kotlinc 01_IntroAndroid.kt -include-runtime -d out.jar && java -jar out.jar`
> También puedes abrirlo en Android Studio y pulsar ▶️ junto a `fun main()`.

---

## Objetivos

- Configurar el entorno de desarrollo completo (Android Studio + VS Code)
- Entender la estructura de carpetas de un proyecto Android
- Conocer el sistema de build Gradle y el Version Catalog
- Leer y modificar el `AndroidManifest.xml`
- Ejecutar una app en emulador y dispositivo físico
- Dominar los comandos Gradle más usados

---

## 1. Plataforma Android — contexto

Android es el sistema operativo móvil más usado del mundo. Antes de escribir código conviene entender su ecosistema:

| Dato | Detalle |
|------|---------|
| Cuota de mercado | ~72% global (2025) |
| Versión más usada | Android 13 y 14 |
| Lenguaje recomendado | Kotlin (desde 2019 oficial) |
| IDE oficial | Android Studio |
| Distribución | Google Play Store |

**Ciclo de vida de una versión Android:**
`Anuncio → Developer Preview → Beta pública → Stable → LTS`

---

## 2. Configuración del entorno

### Android Studio (lecciones 03-14)

1. Descarga [Android Studio](https://developer.android.com/studio) — versión estable
2. Instala con opciones por defecto
3. En el primer arranque → **SDK Setup Wizard**:
   - Instala SDK 34 (Android 14) y acepta todas las licencias
4. Crea un emulador: **Device Manager → Create Device → Pixel 7 → API 34**

### VS Code (lecciones 01-02)

1. Instala [VS Code](https://code.visualstudio.com/)
2. Instala extensión **Kotlin** (fwcd)
3. Instala JDK 17+: descarga de [adoptium.net](https://adoptium.net/)
4. Instala kotlinc desde [kotlinlang.org](https://kotlinlang.org/docs/command-line.html)
5. Verifica en terminal:
   ```bash
   java -version    # debe mostrar 17+
   kotlinc -version # debe mostrar Kotlin compiler version
   ```

---

## 3. Estructura de un proyecto Android

```
MiApp/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/ejemplo/miapp/   ← código Kotlin
│   │   │   │   └── MainActivity.kt
│   │   │   ├── res/                      ← recursos (imágenes, strings...)
│   │   │   │   ├── drawable/
│   │   │   │   ├── mipmap/               ← iconos de la app
│   │   │   │   └── values/
│   │   │   │       ├── strings.xml
│   │   │   │       └── themes.xml
│   │   │   └── AndroidManifest.xml       ← declaración de la app
│   │   ├── test/                         ← tests unitarios (sin emulador)
│   │   └── androidTest/                  ← tests con emulador
│   └── build.gradle.kts                  ← configuración del módulo app
├── gradle/
│   ├── libs.versions.toml                ← versiones centralizadas
│   └── wrapper/gradle-wrapper.properties
├── build.gradle.kts                      ← configuración global
├── settings.gradle.kts                   ← módulos del proyecto
└── local.properties                      ← rutas locales (no subir a Git)
```

### Archivos clave

| Archivo | Para qué sirve |
|---------|----------------|
| `AndroidManifest.xml` | Declara activities, permisos y metadatos |
| `app/build.gradle.kts` | Dependencias, SDK versions, plugins |
| `gradle/libs.versions.toml` | Versiones centralizadas de dependencias |
| `settings.gradle.kts` | Qué módulos incluir en el proyecto |
| `local.properties` | Ruta local del SDK (NO subir a Git nunca) |

---

## 4. AndroidManifest.xml

El Manifest es la "tarjeta de presentación" de tu app ante el sistema Android.

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Permisos van FUERA de <application> -->
    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:theme="@style/Theme.MiApp">

        <!-- Activity lanzadora — la que aparece al abrir la app -->
        <activity
            android:name=".MainActivity"
            android:exported="true">          <!-- obligatorio en API 31+ -->
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

    </application>
</manifest>
```

**Regla:** Los permisos siempre **fuera** de `<application>`, **dentro** de `<manifest>`.

---

## 5. Sistema de build Gradle

Gradle compila el código, gestiona dependencias y genera el APK.

### Version Catalog — la forma moderna

En lugar de escribir versiones dispersas, todo va en un sitio:

**`gradle/libs.versions.toml`:**
```toml
[versions]
kotlin = "1.9.22"
coil   = "2.6.0"

[libraries]
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }

[plugins]
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
```

**`app/build.gradle.kts`:**
```kotlin
dependencies {
    implementation(libs.coil.compose)   // referencia al Version Catalog
}
```

### Configuración mínima de app/build.gradle.kts

```kotlin
android {
    namespace   = "com.ejemplo.miapp"
    compileSdk  = 34          // SDK para compilar — usa el más reciente

    defaultConfig {
        applicationId = "com.ejemplo.miapp"   // ID único en Play Store
        minSdk        = 26    // Android 8.0 — no instala en versiones anteriores
        targetSdk     = 34    // comportamiento de la API 34
        versionCode   = 1     // número interno para actualizaciones
        versionName   = "1.0" // texto visible para el usuario
    }
}
```

| Propiedad | Significado |
|-----------|-------------|
| `compileSdk` | API usada para compilar — siempre la más alta |
| `minSdk` | Versión mínima de Android soportada |
| `targetSdk` | Versión objetivo (activa comportamientos nuevos) |
| `versionCode` | Número entero que sube con cada release |

---

## 6. Comandos Gradle desde terminal

```bash
./gradlew assembleDebug      # compila y genera APK debug
./gradlew assembleRelease    # compila y genera APK release (necesita firma)
./gradlew test               # ejecuta tests unitarios
./gradlew lint               # análisis estático del código
./gradlew clean              # borra la carpeta build/ (útil si hay problemas de caché)
./gradlew tasks              # lista todas las tareas disponibles
./gradlew app:dependencies   # muestra el árbol de dependencias
```

**Rutas de salida:**
- APK debug: `app/build/outputs/apk/debug/app-debug.apk`
- Reporte lint: `app/build/reports/lint-results-debug.html`

---

## 7. MainActivity — punto de entrada de la app

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {                     // reemplaza a setContentView() de XML
            MiAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PantallaInicio()     // tu primer Composable
                }
            }
        }
    }
}
```

- `setContent { }` es el puente entre Activity y Jetpack Compose
- `@Composable` marca funciones que definen partes de la interfaz
- `@Preview` permite ver la UI sin arrancar el emulador

---

## Ejercicios

### Ejercicio 1 — Crear tu primer proyecto Android

**Instrucciones:**
1. Abre Android Studio → `File → New → New Project`
2. Selecciona **Empty Activity** (asegúrate de que pone Compose)
3. Configura:
   - Nombre: `MiPrimerApp`
   - Package: `com.tuapellido.miprimerapp`
   - minSdk: 26
   - Build config language: **Kotlin DSL**
4. Espera al Gradle Sync (~2-3 min)
5. Pulsa ▶️ Run — debe aparecer "Hello Android!" en el emulador

**Criterios:**
- [ ] El proyecto compila sin errores
- [ ] La app se ejecuta en el emulador
- [ ] Se ve "Hello Android!" en pantalla

---

### Ejercicio 2 — Modificar el Greeting

**Instrucciones:**
Abre `MainActivity.kt` y modifica `Greeting` para mostrar tres líneas:
```
¡Hola, [Tu Nombre]!
Asignatura: PMDM
Fecha: 15/09/2025
```

**Pista:** Usa `Column` para apilar textos verticalmente.

**Criterios:**
- [ ] Se muestran 3 líneas de texto
- [ ] La Preview de Android Studio también muestra los cambios
- [ ] El proyecto sigue compilando sin warnings

---

### Ejercicio 3 — Añadir una dependencia

**Instrucciones:**
Añade la librería **Coil** (carga de imágenes) al proyecto.

1. En `gradle/libs.versions.toml` añade:
```toml
[versions]
coil = "2.6.0"

[libraries]
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }
```

2. En `app/build.gradle.kts` añade en `dependencies { }`:
```kotlin
implementation(libs.coil.compose)
```

3. Pulsa **Sync Now** y verifica que compila: `./gradlew assembleDebug`

**Criterios:**
- [ ] Gradle Sync completa sin errores
- [ ] `libs.coil.compose` aparece en el árbol de dependencias
- [ ] El proyecto compila correctamente

---

### Ejercicio 4 — Explorar la estructura

**Instrucciones:**
Sin buscar en internet, responde estas preguntas explorando los archivos del proyecto:

1. ¿En qué archivo y línea se declara el nombre visible de la app?
2. ¿Qué archivo modificarías para cambiar el icono?
3. ¿Cuál es el `applicationId` de tu app?
4. ¿Qué versión de Kotlin usa el proyecto?
5. ¿Qué pasa si `minSdk` es mayor que la versión de Android del emulador?

**Criterios:**
- [ ] Las 5 respuestas son correctas con la ruta del archivo

---

### Ejercicio 5 — Comandos Gradle

**Instrucciones:**
Ejecuta estos comandos desde la terminal en la raíz del proyecto y anota qué genera cada uno:

```bash
./gradlew assembleDebug
./gradlew lint
./gradlew test
```

**Preguntas:**
- ¿Dónde está el APK generado?
- ¿Cuántos tests pasan? ¿Por qué?
- ¿Abre el reporte HTML de lint? ¿Hay algún warning?

---

### Ejercicio 6 — Permiso de Internet

**Instrucciones:**
Añade el permiso de Internet al `AndroidManifest.xml`. Este permiso es necesario a partir de la lección 07 (Retrofit).

**Criterios:**
- [ ] El permiso está dentro de `<manifest>` y fuera de `<application>`
- [ ] El XML sigue siendo válido (Android Studio no muestra error)
- [ ] El proyecto compila

---

## Soluciones

### Solución 2 — Modificar el Greeting

```kotlin
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(text = "¡Hola, $name!")
        Text(text = "Asignatura: PMDM")
        Text(text = "Fecha: 15/09/2025")
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MiAppTheme {
        Greeting("Tu Nombre")
    }
}
```
**Import necesario:** `import androidx.compose.foundation.layout.Column`
`Column` apila elementos en vertical — equivalente a `LinearLayout vertical` en el antiguo sistema de Views.

---

### Solución 3 — Añadir dependencia Coil

```toml
# gradle/libs.versions.toml
[versions]
coil = "2.6.0"

[libraries]
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }
```

```kotlin
// app/build.gradle.kts — dentro de dependencies { }
implementation(libs.coil.compose)
```

El **Version Catalog** centraliza las versiones. Ventajas: evitas duplicados, tienes autocompletado en el IDE, y actualizar una versión afecta a todos los módulos que la usen.

---

### Solución 4 — Respuestas de exploración

| Pregunta | Respuesta |
|----------|-----------|
| Nombre visible | `res/values/strings.xml` → `<string name="app_name">` |
| Icono | `res/mipmap-*/ic_launcher.png` (varios tamaños) |
| applicationId | El que pusiste al crear, en `app/build.gradle.kts` |
| Versión Kotlin | `gradle/libs.versions.toml` → `kotlin = "X.X.X"` |
| minSdk > versión emulador | La app no puede instalarse en ese dispositivo |

---

### Solución 5 — Comandos Gradle

| Comando | Qué genera | Dónde |
|---------|------------|-------|
| `assembleDebug` | APK debug | `app/build/outputs/apk/debug/app-debug.apk` |
| `lint` | Reporte HTML | `app/build/reports/lint-results-debug.html` |
| `test` | Reporte XML/HTML | `app/build/reports/tests/testDebugUnitTest/` |

Los tests pasan 0 o 1 porque el proyecto nuevo solo incluye un `ExampleUnitTest` de demostración.

---

### Solución 6 — Permiso de Internet

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- AQUÍ: dentro de <manifest>, fuera de <application> -->
    <uses-permission android:name="android.permission.INTERNET" />

    <application ... >
        ...
    </application>
</manifest>
```

`INTERNET` es un permiso **normal** — se concede automáticamente al instalar la app. No requiere solicitud en tiempo de ejecución (eso es solo para permisos peligrosos, ver Lección 13).

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| `Unresolved reference: Column` | Falta el import | `Alt+Enter` en Android Studio para importar automáticamente |
| Gradle Sync failed tras añadir dependencia | Typo en el nombre o versión | Revisa el nombre exacto en [Maven Central](https://search.maven.org/) |
| SDK location not found | `local.properties` no tiene la ruta del SDK | Android Studio → SDK Manager → copia la ruta al archivo |
| El emulador va muy lento | Aceleración de hardware desactivada | Activa HAXM en Intel o WHPX en AMD desde el SDK Manager |
| `android:exported` not set | Obligatorio en API 31+ | Añade `android:exported="true"` a tu Activity lanzadora |

---

## Resumen

| Concepto | Qué es |
|----------|--------|
| `AndroidManifest.xml` | Declaración de la app: components, permisos, metadatos |
| `compileSdk` | API usada para compilar (siempre la más reciente) |
| `minSdk` | Versión mínima de Android que puede instalar la app |
| `Version Catalog` | Centraliza versiones en `libs.versions.toml` |
| `setContent { }` | Punto de entrada de Compose en una Activity |
| `@Composable` | Marca una función que describe parte de la interfaz |
| `@Preview` | Previsualiza un Composable sin emulador |

---

## Siguiente paso

→ Lección 02: [02-kotlin-essentials/README.md](../02-kotlin-essentials/README.md)
Abre `02_KotlinEssentials.kt` y ejecuta en VS Code para continuar.
