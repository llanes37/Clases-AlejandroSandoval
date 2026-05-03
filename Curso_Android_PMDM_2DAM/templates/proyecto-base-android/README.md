# Proyecto Base Android — PMDM 2º DAM

Este proyecto es el entorno de práctica para las lecciones 03-14. Ya está configurado con todas las dependencias del curso. Solo tienes que abrirlo en Android Studio y pulsar Run.

---

## Cómo abrirlo

1. Abre **Android Studio**
2. `File → Open`
3. Navega a `templates/proyecto-base-android/`
4. Selecciona la carpeta raíz (donde está `settings.gradle.kts`)
5. Haz clic en **OK**
6. Espera al **Gradle Sync** (puede tardar 2-5 minutos la primera vez)
7. Selecciona el emulador en el desplegable superior
8. Pulsa ▶️ **Run 'app'**

Si ves la pantalla del menú de lecciones en el emulador, ¡todo funciona!

---

## Estructura del proyecto

```
proyecto-base-android/
├── settings.gradle.kts          ← nombre del proyecto y módulos
├── build.gradle.kts             ← plugins globales
├── gradle/
│   ├── libs.versions.toml       ← TODAS las versiones de dependencias
│   └── wrapper/
│       └── gradle-wrapper.properties
├── gradle.properties            ← opciones de compilación
└── app/
    ├── build.gradle.kts         ← dependencias y configuración de la app
    └── src/
        └── main/
            ├── AndroidManifest.xml
            ├── java/com/curso/pmdm/
            │   ├── MainActivity.kt          ← punto de entrada
            │   ├── NavegacionPrincipal.kt   ← rutas entre lecciones
            │   ├── ui/theme/
            │   │   ├── Theme.kt
            │   │   └── Color.kt
            │   └── lecciones/
            │       ├── Leccion03Compose.kt
            │       ├── Leccion04MVVM.kt
            │       ├── Leccion05Nav.kt
            │       ├── Leccion06Listas.kt
            │       ├── Leccion07Retrofit.kt
            │       ├── Leccion08Coroutines.kt
            │       ├── Leccion09Room.kt
            │       ├── Leccion10Offline.kt
            │       ├── Leccion11Testing.kt
            │       ├── Leccion12Build.kt
            │       ├── Leccion13Permisos.kt
            │       └── Leccion14Multimedia.kt
            └── res/
                └── values/
                    └── strings.xml
```

---

## Cómo usar este proyecto en clase

### Para seguir una lección

1. Abre el archivo de la lección correspondiente: `lecciones/LeccionXX.kt`
2. Lee los comentarios `// ?` (teoría) y `// *` (consejos)
3. Completa los `// TODO` — son los ejercicios
4. Pulsa Run para ver el resultado en el emulador
5. Compara con el archivo de referencia en `lessons/XX-nombre/XX_Nombre.kt`

### Para los proyectos evaluables

NO uses este proyecto para los proyectos evaluables. Los proyectos están en:
- `projects/todo-compose/starter/`
- `projects/posts-offline/starter/`

---

## Dependencias incluidas

| Librería | Versión | Para qué |
|----------|---------|----------|
| Kotlin | 1.9.22 | Lenguaje |
| Compose BOM | 2024.02.00 | UI declarativa |
| Material 3 | (via BOM) | Componentes |
| ViewModel | 2.7.0 | MVVM |
| Navigation Compose | 2.7.7 | Navegación |
| Room | 2.6.1 | Base de datos |
| Retrofit | 2.9.0 | APIs REST |
| OkHttp + Logging | 4.12.0 | HTTP |
| kotlinx.serialization | 1.6.3 | JSON |
| Coroutines | 1.7.3 | Asincronía |
| Coil | 2.6.0 | Imágenes |
| CameraX | 1.3.1 | Cámara |
| JUnit | 4.13.2 | Tests |
| Turbine | 1.0.0 | Tests de Flow |

---

## Problemas frecuentes

**Gradle Sync falla:**
- Comprueba que tienes conexión a internet
- `File → Invalidate Caches and Restart`
- Comprueba que tienes JDK 17 instalado

**El emulador no arranca:**
- `Tools → Device Manager → Create Device`
- Elige Pixel 7, API 34
- Si el emulador va lento, activa la aceleración de hardware (HAXM/KVM)

**"SDK location not found":**
- Android Studio → `SDK Manager` → copia la ruta del SDK
- Crea/edita `local.properties` en la raíz:
  ```
  sdk.dir=C\:\\Users\\TuUsuario\\AppData\\Local\\Android\\Sdk
  ```
