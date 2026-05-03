// ==============================================================
// LECCIÓN 12 — Build y APK
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Esta lección es principalmente configuración de Gradle y CI.
//       Este archivo documenta los conceptos clave con ejemplos de código.
//       La documentación práctica está en el README.md de la lección.
// ==============================================================

// ==============================================================
//! CONCEPTO 1: Build Variants
// ==============================================================

// ? Android tiene dos build types por defecto: debug y release
//
// ? DEBUG:
//   - Firma automática con una keystore de debug
//   - Logging habilitado
//   - Debuggable (puedes poner breakpoints)
//   - Sin optimización de código
//   - Nombre de paquete: com.ejemplo.app (sin suffix)
//
// ? RELEASE:
//   - Debes firmarlo con tu propia keystore
//   - Sin logging (debe eliminarse con ProGuard)
//   - No debuggable
//   - ProGuard/R8 ofusca y optimiza el código
//   - Nombre de paquete: com.ejemplo.app

// En app/build.gradle.kts:
//
// android {
//     buildTypes {
//         debug {
//             isDebuggable = true
//             applicationIdSuffix = ".debug"  // permite instalar debug y release a la vez
//             versionNameSuffix = "-DEBUG"
//         }
//         release {
//             isMinifyEnabled = true          // activa ProGuard/R8
//             isShrinkResources = true        // elimina recursos no usados
//             proguardFiles(
//                 getDefaultProguardFile("proguard-android-optimize.txt"),
//                 "proguard-rules.pro"
//             )
//             signingConfig = signingConfigs.getByName("release")
//         }
//     }
// }

// ==============================================================
//! CONCEPTO 2: Firma de APK — Keystore
// ==============================================================

// ? Una keystore es un fichero que contiene tu clave privada de firma.
// ? Google Play exige que el APK esté firmado con la misma clave siempre.
// ? ¡NO pierdas la keystore! No podrás actualizar tu app si la pierdes.

// PASO 1: Generar keystore desde Android Studio:
//   Build → Generate Signed Bundle/APK → Create new keystore
//   - Key store path: mi_keystore.jks
//   - Password: (elige uno seguro)
//   - Key alias: mi_app_key
//   - Validity: 25 años

// PASO 2: Configurar en build.gradle.kts (NO pongas credenciales en el código):
//
// android {
//     signingConfigs {
//         create("release") {
//             storeFile = file(System.getenv("KEYSTORE_PATH") ?: "keystore/release.jks")
//             storePassword = System.getenv("KEYSTORE_PASSWORD") ?: ""
//             keyAlias = System.getenv("KEY_ALIAS") ?: ""
//             keyPassword = System.getenv("KEY_PASSWORD") ?: ""
//         }
//     }
// }

// * Las credenciales van en variables de entorno o en local.properties (nunca en Git)

// ==============================================================
//! CONCEPTO 3: Versionado de la app
// ==============================================================

// ? versionCode: número entero que sube con cada release (1, 2, 3...)
//   Google Play usa esto para saber si una versión es más nueva que otra.
//
// ? versionName: texto visible para el usuario ("1.0.0", "2.3.1-beta", etc.)
//   Usa Semantic Versioning: MAJOR.MINOR.PATCH

// android {
//     defaultConfig {
//         versionCode = 5        // incrementa con cada subida al store
//         versionName = "1.2.0"  // MAJOR.MINOR.PATCH
//     }
// }

// ==============================================================
//! CONCEPTO 4: ProGuard / R8 — reglas básicas
// ==============================================================

// ? R8 (el sucesor de ProGuard) hace tres cosas en el build de release:
// ? 1. Shrinking: elimina código y recursos no usados
// ? 2. Obfuscation: renombra clases y métodos a nombres cortos (a, b, c...)
// ? 3. Optimization: elimina código muerto y optimiza bytecode

// En proguard-rules.pro añade reglas para proteger clases que NO deben obfuscarse:
//
// # Modelos de datos serializados (kotlinx.serialization)
// -keep @kotlinx.serialization.Serializable class * { *; }
//
// # Modelos de Room (Entities, DAOs)
// -keep @androidx.room.Entity class * { *; }
//
// # Retrofit — interfaz de API
// -keep interface com.curso.pmdm.** { *; }
//
// # Logs — elimínalos en release
// -assumenosideeffects class android.util.Log {
//     public static int v(...);
//     public static int d(...);
//     public static int i(...);
// }

// ==============================================================
//! CONCEPTO 5: APK vs AAB
// ==============================================================

// ? APK (Android Package):
//   - Contiene todo el código y recursos para todas las arquitecturas y densidades
//   - Más grande que AAB
//   - Para distribuir directamente (sideload) o en el curso
//   - Genera con: Build → Build Bundle(s)/APK(s) → Build APK(s)
//   - O desde terminal: ./gradlew assembleRelease

// ? AAB (Android App Bundle):
//   - Google Play lo convierte en APKs optimizados para cada dispositivo
//   - Más pequeño que APK (los usuarios descargan menos)
//   - Obligatorio para subir a Google Play desde 2021
//   - Genera con: Build → Generate Signed Bundle/APK → Android App Bundle
//   - O desde terminal: ./gradlew bundleRelease

// ==============================================================
//! CONCEPTO 6: GitHub Actions — CI/CD para Android
// ==============================================================

// ? El fichero .github/workflows/android.yml ya está en el proyecto.
// ? Se ejecuta automáticamente en cada Pull Request.
// ? Hace: build + tests + lint + genera APK como artifact.

// Ejemplo de workflow:
//
// name: Android CI
// on:
//   push:
//     branches: [ main ]
//   pull_request:
//     branches: [ main ]
// jobs:
//   build:
//     runs-on: ubuntu-latest
//     steps:
//       - uses: actions/checkout@v4
//       - uses: actions/setup-java@v4
//         with:
//           java-version: '17'
//           distribution: 'temurin'
//       - name: Run tests
//         run: ./gradlew test
//       - name: Run lint
//         run: ./gradlew lint
//       - name: Build debug APK
//         run: ./gradlew assembleDebug
//       - name: Upload APK
//         uses: actions/upload-artifact@v4
//         with:
//           name: debug-apk
//           path: app/build/outputs/apk/debug/*.apk

// ==============================================================
//! CONCEPTO 7: Checklist de entrega
// ==============================================================

// Antes de abrir la PR de entrega, verifica:
//
// CÓDIGO:
// [ ] La app compila sin errores (./gradlew assembleDebug)
// [ ] Todos los tests pasan (./gradlew test)
// [ ] Lint sin errores (./gradlew lint)
// [ ] No hay TODO sin resolver en el código entregado
// [ ] No hay código comentado (dead code)
// [ ] Los nombres de variables y funciones son descriptivos
//
// ARQUITECTURA:
// [ ] Toda la lógica de negocio está en el ViewModel (no en Composables)
// [ ] La UI solo observa el estado y emite eventos
// [ ] El Repositorio es la única fuente de datos
// [ ] No hay llamadas a Room o Retrofit desde la UI
//
// UI:
// [ ] Todos los estados están manejados: Loading, Success, Error, Empty
// [ ] El botón de reintentar funciona correctamente
// [ ] La app no se rompe al rotar la pantalla
// [ ] Los mensajes de error son informativos para el usuario
//
// GIT:
// [ ] Los commits tienen mensajes claros ("feat:", "fix:", "refactor:")
// [ ] El PR tiene descripción y capturas de pantalla
// [ ] CI pasa antes de pedir review

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Genera el APK de debug de tu Proyecto 1 y verifica que
//         funciona al instalarlo en el emulador desde File Manager.

// TODO 2: Revisa el Lint Report (app/build/reports/lint/lint-results.html)
//         de tu proyecto y corrige al menos 3 warnings encontrados.

// TODO 3: Configura el workflow de GitHub Actions en tu repositorio
//         y verifica que pasa en verde al abrir un PR.
