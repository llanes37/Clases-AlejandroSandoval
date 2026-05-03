# Lección 12 — Build y APK

> **Archivo de código:** `12_BuildAPK.kt` — documentación de configuración

---

## Objetivos

- Entender los build types (debug y release) y sus diferencias
- Firmar un APK de release con keystore
- Configurar ProGuard/R8 para ofuscar y reducir el APK
- Generar APK y AAB para distribución
- Automatizar builds con GitHub Actions

---

## 1. Build Types — debug vs release

```kotlin
// app/build.gradle.kts
android {
    buildTypes {
        debug {
            isDebuggable       = true    // permite breakpoints
            applicationIdSuffix = ".debug"  // instala junto al release
            versionNameSuffix   = "-DEBUG"
            // Firma automática con la keystore de debug (~/.android/debug.keystore)
        }
        release {
            isMinifyEnabled   = true    // activa ProGuard/R8
            isShrinkResources = true    // elimina recursos no usados
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

| Característica | debug | release |
|---------------|-------|---------|
| Firma | Automática (debug.keystore) | Tu keystore (obligatorio) |
| ProGuard/R8 | No | Sí |
| Debuggable | Sí | No |
| Tamaño APK | Más grande | Más pequeño |
| Rendimiento | Normal | Optimizado |
| Logs | Todos visibles | Eliminados por ProGuard |

---

## 2. Firma de APK — Keystore

La keystore contiene tu clave privada. Sin ella, no puedes publicar actualizaciones.

**Generar keystore desde Android Studio:**
`Build → Generate Signed Bundle/APK → Create new keystore`
- Key store path: `keystore/release.jks`
- Alias: `mi_app_key`
- Validity: 25 años

**Configurar en build.gradle.kts (sin credenciales hardcodeadas):**

```kotlin
// gradle.properties (NO subir a Git — añade al .gitignore)
// KEYSTORE_PATH=keystore/release.jks
// KEYSTORE_PASSWORD=mipassword123
// KEY_ALIAS=mi_app_key
// KEY_PASSWORD=mipassword123

// app/build.gradle.kts
android {
    signingConfigs {
        create("release") {
            storeFile     = file(project.property("KEYSTORE_PATH")     as String)
            storePassword = project.property("KEYSTORE_PASSWORD")      as String
            keyAlias      = project.property("KEY_ALIAS")              as String
            keyPassword   = project.property("KEY_PASSWORD")           as String
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

**Alternativa con variables de entorno (para CI/CD):**
```kotlin
storeFile     = file(System.getenv("KEYSTORE_PATH")     ?: "keystore/release.jks")
storePassword = System.getenv("KEYSTORE_PASSWORD")      ?: ""
```

---

## 3. ProGuard / R8 — optimización del código

R8 hace tres cosas en el build de release:
1. **Shrinking** — elimina clases, métodos y recursos no usados
2. **Obfuscation** — renombra clases a nombres cortos (a, b, c...) → dificulta ingeniería inversa
3. **Optimization** — elimina código muerto y optimiza bytecode

```pro
# proguard-rules.pro

# Modelos serializados con kotlinx.serialization
-keep @kotlinx.serialization.Serializable class * { *; }

# Entities y DAOs de Room
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

# Interfaces de Retrofit
-keep interface com.curso.pmdm.data.api.** { *; }

# Eliminar logs en release (reduce tamaño y oculta información interna)
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
```

---

## 4. Versionado

```kotlin
// app/build.gradle.kts
defaultConfig {
    versionCode = 5        // entero que sube con cada release en Play Store
    versionName = "1.2.0"  // texto visible para el usuario — MAJOR.MINOR.PATCH
}
```

| Campo | Significado | Cuándo incrementar |
|-------|-------------|-------------------|
| `versionCode` | Entero (1, 2, 3...) | En CADA release a Play Store |
| `MAJOR` | Versión mayor | Cambios incompatibles |
| `MINOR` | Versión menor | Nueva funcionalidad compatible |
| `PATCH` | Parche | Corrección de bugs |

---

## 5. APK vs AAB

```bash
# APK — contiene todo para todas las arquitecturas
./gradlew assembleRelease
# Resultado: app/build/outputs/apk/release/app-release.apk

# AAB (Android App Bundle) — Google Play genera APKs optimizados para cada dispositivo
./gradlew bundleRelease
# Resultado: app/build/outputs/bundle/release/app-release.aab
```

| | APK | AAB |
|-|-----|-----|
| Distribución directa | ✅ Sí | ❌ No (solo Play Store) |
| Play Store | ✅ Sí | ✅ Obligatorio desde 2021 |
| Tamaño | Mayor | Menor (Play descarga solo lo necesario) |
| Sideload | ✅ Sí | ❌ No |

**Para el curso y pruebas:** usa APK. **Para publicar en Play Store:** usa AAB.

---

## 6. GitHub Actions — CI/CD automático

El archivo `.github/workflows/android.yml` ya está en el repositorio. Se ejecuta en cada Pull Request.

```yaml
# .github/workflows/android.yml
name: Android CI

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Cache Gradle
        uses: actions/cache@v4
        with:
          path: ~/.gradle/caches
          key: ${{ runner.os }}-gradle-${{ hashFiles('**/*.gradle*') }}

      - name: Run unit tests
        run: ./gradlew test

      - name: Run lint
        run: ./gradlew lint

      - name: Build debug APK
        run: ./gradlew assembleDebug

      - name: Upload APK as artifact
        uses: actions/upload-artifact@v4
        with:
          name: debug-apk
          path: app/build/outputs/apk/debug/*.apk
```

El APK generado se puede descargar desde la pestaña "Artifacts" de la PR → el profesor puede probarlo sin instalar Android Studio.

---

## Checklist de entrega

Antes de abrir la PR de entrega, verifica todo esto:

### Código
- [ ] `./gradlew assembleDebug` — compila sin errores
- [ ] `./gradlew test` — todos los tests pasan
- [ ] `./gradlew lint` — sin errores de lint (warnings aceptables)
- [ ] No hay `TODO` sin resolver en el código entregado
- [ ] No hay código comentado (dead code)
- [ ] Nombres de variables y funciones descriptivos en inglés o español (consistente)

### Arquitectura
- [ ] Toda la lógica en el ViewModel (no en Composables)
- [ ] La UI solo observa estado y emite eventos al ViewModel
- [ ] El Repositorio es la única fuente de datos
- [ ] No hay llamadas a Room o Retrofit directamente desde la UI

### UI
- [ ] Estados manejados: Loading, Success, Error, Empty
- [ ] Botón "Reintentar" funciona cuando hay error
- [ ] La app no se rompe al rotar la pantalla
- [ ] Los mensajes de error son descriptivos para el usuario

### Git
- [ ] Commits con mensajes claros (`feat:`, `fix:`, `refactor:`)
- [ ] La PR tiene descripción y capturas de pantalla
- [ ] El CI pasa en verde antes de pedir review

---

## Ejercicios

### Ejercicio 1 — Generar APK de debug

1. Abre terminal en la raíz del proyecto
2. Ejecuta `./gradlew assembleDebug`
3. Localiza el APK en `app/build/outputs/apk/debug/`
4. Instálalo en el emulador: `adb install app/build/outputs/apk/debug/app-debug.apk`

**Criterios:**
- [ ] El APK se genera sin errores
- [ ] Se instala correctamente en el emulador
- [ ] La app funciona igual que cuando la ejecutas desde Android Studio

---

### Ejercicio 2 — Revisar el reporte de Lint

1. Ejecuta `./gradlew lint`
2. Abre el reporte: `app/build/reports/lint-results-debug.html`
3. Identifica y corrige al menos 3 warnings

**Tipos de warnings comunes:**
- `UnusedResources` — recurso declarado pero no usado
- `HardcodedText` — texto en el código en lugar de `@string/`
- `ObsoleteSdkInt` — comprobación de versión innecesaria dado el `minSdk`

**Criterios:**
- [ ] Has revisado el reporte de lint
- [ ] Corriges mínimo 3 warnings
- [ ] El proyecto sigue compilando tras las correcciones

---

### Ejercicio 3 — GitHub Actions en tu repositorio

1. Crea un repositorio en GitHub para tu Proyecto 1
2. Añade el archivo `.github/workflows/android.yml` del repositorio del curso
3. Haz push de tu código
4. Verifica que el workflow pasa en verde

**Criterios:**
- [ ] El workflow se ejecuta automáticamente al hacer push
- [ ] Todos los pasos (test, lint, build) pasan en verde
- [ ] El APK aparece como artifact descargable en GitHub Actions

---

## Soluciones

### Solución 1 — Comandos completos

```bash
# Compilar APK debug
./gradlew assembleDebug

# Instalar en el emulador conectado
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Verificar instalación
adb shell pm list packages | grep com.curso.pmdm

# Lanzar la app
adb shell am start -n com.curso.pmdm/.MainActivity
```

### Solución 2 — Suprimir warning legítimo

```kotlin
// Si un warning es un falso positivo, puedes suprimirlo:
@Suppress("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun MiPantalla() {
    Scaffold { _ -> /* uso consciente */ }
}
```

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| `Keystore was tampered with, or password was incorrect` | Contraseña incorrecta o keystore corrupto | Verifica las credenciales y que el fichero .jks no está corrupto |
| `ProGuard: can't find superclass or interface` | Clase no encontrada por ProGuard | Añade regla `-keep` para esa clase en `proguard-rules.pro` |
| APK muy grande | ProGuard no está activo | Verifica `isMinifyEnabled = true` en el buildType release |
| `adb: device not found` | Emulador no conectado | Abre el emulador y espera a que arranque completamente |
| CI falla en GitHub | Gradle wrapper no subido | Asegúrate de subir el `gradlew` y la carpeta `gradle/wrapper/` |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| `debug` build type | Desarrollo — debuggable, sin ofuscación |
| `release` build type | Distribución — firmado, optimizado, sin logs |
| Keystore | Clave privada de firma — nunca la pierdas |
| ProGuard/R8 | Ofuscación, reducción de tamaño, optimización |
| `versionCode` | Número entero que sube con cada release |
| APK | Para distribución directa y pruebas |
| AAB | Para publicar en Google Play Store |
| GitHub Actions | CI/CD — tests + lint + build automáticos en cada PR |

---

## Siguiente paso

→ Lección 13: [13-permisos/README.md](../13-permisos/README.md)
