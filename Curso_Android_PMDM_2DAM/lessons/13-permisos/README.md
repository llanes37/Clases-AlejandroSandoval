# Lección 13 — Permisos en tiempo de ejecución

## Objetivos

- Entender los tipos de permisos en Android y cuándo pedirlos
- Implementar el flujo completo de solicitud de permisos en tiempo de ejecución
- Mostrar rationale cuando el usuario deniega un permiso
- Guiar al usuario a Ajustes si deniega permanentemente
- Conocer los cambios de permisos en Android 13+

---

## 1. Tipos de permisos en Android

Android distingue dos categorías principales:

### Permisos normales
Se conceden automáticamente al instalar la app. Solo requieren declaración en el Manifest.

| Permiso | Uso |
|---------|-----|
| `INTERNET` | Acceso a internet |
| `VIBRATE` | Vibrar el dispositivo |
| `RECEIVE_BOOT_COMPLETED` | Iniciar con el sistema |

### Permisos peligrosos
Afectan a la privacidad del usuario. Requieren declaración en Manifest **y** solicitud en tiempo de ejecución.

| Permiso | Grupo | Descripción |
|---------|-------|-------------|
| `CAMERA` | Cámara | Tomar fotos y vídeo |
| `RECORD_AUDIO` | Micrófono | Grabar audio |
| `ACCESS_FINE_LOCATION` | Ubicación | GPS preciso |
| `ACCESS_COARSE_LOCATION` | Ubicación | Ubicación aproximada |
| `READ_CONTACTS` | Contactos | Leer agenda |
| `READ_MEDIA_IMAGES` | Multimedia (API 33+) | Acceder a fotos |
| `READ_MEDIA_VIDEO` | Multimedia (API 33+) | Acceder a vídeos |
| `READ_MEDIA_AUDIO` | Multimedia (API 33+) | Acceder a audio |

---

## 2. Declaración en AndroidManifest.xml

Siempre debes declarar el permiso en el Manifest, aunque no sea peligroso:

```xml
<manifest>
    <!-- Permisos normales -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.VIBRATE" />

    <!-- Permisos peligrosos -->
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />

    <!-- Android 13+ (API 33): permisos multimedia granulares -->
    <uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
    <uses-permission android:name="android.permission.READ_MEDIA_VIDEO" />
    <uses-permission android:name="android.permission.READ_MEDIA_AUDIO" />

    <!-- Android <= 12 (API 32): permiso de almacenamiento general -->
    <uses-permission
        android:name="android.permission.READ_EXTERNAL_STORAGE"
        android:maxSdkVersion="32" />
</manifest>
```

---

## 3. Flujo completo de solicitud de permisos

El flujo tiene 4 estados posibles:

```
Usuario pulsa botón "Usar cámara"
           │
           ▼
   ¿Ya tiene el permiso?
      │           │
     SÍ          NO
      │           │
      ▼           ▼
  Usar cámara  Mostrar rationale si
               shouldShowRequestPermissionRationale()
                    │           │
                    SÍ         NO (primera vez o denegado perm.)
                    │           │
                    ▼           ▼
             Explicar      Pedir permiso
             y pedir            │
                          ┌─────┴──────┐
                          │            │
                      CONCEDIDO    DENEGADO
                          │            │
                          ▼            ▼
                      Usar cámara  ¿Denegado permanentemente?
                                       │           │
                                      SÍ          NO
                                       │           │
                                       ▼           ▼
                                  Ir a Ajustes   Mostrar
                                  del sistema    mensaje
```

---

## 4. Código — ActivityResultContracts

Android moderno usa `ActivityResultContracts` en lugar del antiguo `requestPermissions()`.

### Permiso único

```kotlin
val launcherPermiso = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
) { concedido ->
    if (concedido) {
        // permiso concedido → usar la funcionalidad
    } else {
        // permiso denegado → mostrar mensaje o ir a ajustes
    }
}

// Llamar para pedir el permiso:
launcherPermiso.launch(Manifest.permission.CAMERA)
```

### Múltiples permisos a la vez

```kotlin
val launcherMultiple = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
) { resultados ->
    val camaraConcedida = resultados[Manifest.permission.CAMERA] == true
    val audioConcedido = resultados[Manifest.permission.RECORD_AUDIO] == true

    if (camaraConcedida && audioConcedido) {
        grabarVideo()
    } else {
        mostrarError()
    }
}

// Llamar:
launcherMultiple.launch(
    arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
)
```

### Verificar si ya está concedido

```kotlin
val yaConCedido = ContextCompat.checkSelfPermission(
    context,
    Manifest.permission.CAMERA
) == PackageManager.PERMISSION_GRANTED
```

---

## 5. shouldShowRequestPermissionRationale

Esta función del sistema devuelve `true` si el usuario ya denegó el permiso una vez (pero no permanentemente). Es el momento de explicarle por qué la app necesita el permiso.

```kotlin
val activity = LocalContext.current as Activity

val deberiaExplicar = ActivityCompat.shouldShowRequestPermissionRationale(
    activity,
    Manifest.permission.CAMERA
)
```

> **Nota:** En la primera solicitud devuelve `false`. Si el usuario deniega, en la siguiente solicitud devuelve `true`. Si marca "No preguntar de nuevo", vuelve a `false`.

---

## 6. Abrir Ajustes del sistema

Cuando el usuario deniega permanentemente, debes mandarlo a la configuración de la app:

```kotlin
val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
    data = Uri.fromParts("package", context.packageName, null)
}
context.startActivity(intent)
```

---

## 7. Cambios importantes en Android 13+ (API 33)

Android 13 fragmentó `READ_EXTERNAL_STORAGE` en permisos más granulares:
- `READ_MEDIA_IMAGES` — solo fotos
- `READ_MEDIA_VIDEO` — solo vídeos
- `READ_MEDIA_AUDIO` — solo audio

```kotlin
// Cómo pedir el permiso correcto según la versión de Android:
val permiso = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    Manifest.permission.READ_MEDIA_IMAGES
} else {
    Manifest.permission.READ_EXTERNAL_STORAGE
}
```

---

## Resumen

| Situación | Qué hacer |
|-----------|-----------|
| Primera solicitud | Pedir directamente con launcher |
| Usuario denegó una vez | Mostrar rationale explicando para qué sirve |
| Usuario denegó permanentemente | Botón que abre Ajustes del sistema |
| Permiso ya concedido | Usar la funcionalidad directamente |

---

---

## Ejercicios

### Ejercicio 1 — Pantalla de perfil con foto

Crea una pantalla de perfil que permita cambiar la foto desde la galería.

**Flujo:**
- Avatar circular con iniciales por defecto
- Botón "Cambiar foto" → pide permiso de fotos → abre galería
- Foto seleccionada → aparece en el avatar

**Criterios:**
- [ ] El permiso solo se pide al pulsar el botón (no al iniciar la pantalla)
- [ ] Flujo concedido: abre galería → muestra foto
- [ ] Flujo denegado: mensaje explicativo
- [ ] Flujo denegado permanente: botón "Ir a Ajustes"
- [ ] Compatible con Android 13+ (`READ_MEDIA_IMAGES`) y Android 12 (`READ_EXTERNAL_STORAGE`)

---

### Ejercicio 2 — Localizador con fallback

Crea una pantalla que muestre la ubicación del usuario.

**Flujo:**
1. Pide `ACCESS_FINE_LOCATION` primero
2. Si lo deniega, ofrece `ACCESS_COARSE_LOCATION` como alternativa
3. Muestra badge: "GPS" (azul) o "Aproximada" (naranja) según el permiso obtenido
4. Si deniega ambos: mensaje y botón "Ir a Ajustes"

**Criterios:**
- [ ] Se pide fine primero, coarse como alternativa al denegar
- [ ] El badge cambia según el tipo de permiso concedido
- [ ] Maneja correctamente la denegación de ambos permisos

---

### Ejercicio 3 — Grabadora de voz completa

Implementa una mini grabadora con gestión de permisos.

**Flujo:**
1. Pulsar "Grabar" → pide permiso `RECORD_AUDIO`
2. Concedido → empieza a grabar (simula con timer en MM:SS)
3. "Detener" → guarda la grabación en la lista
4. Lista de grabaciones con nombre y duración

**Criterios:**
- [ ] El permiso solo se pide la primera vez
- [ ] Si ya está concedido, graba directamente
- [ ] El timer muestra el tiempo en formato MM:SS
- [ ] Las grabaciones se listan correctamente
- [ ] Maneja la denegación y la denegación permanente

---

### Ejercicio 4 (Bonus) — Dashboard de permisos

Pantalla de configuración que muestra el estado de todos los permisos de la app.

**Requisitos:**
- Lista: Cámara, Micrófono, Ubicación, Fotos
- Estado con chip de color: verde (concedido), rojo (denegado), gris (no pedido)
- Botón "Pedir" para los no concedidos
- Se actualiza al volver de los Ajustes del sistema (`DisposableEffect` con ciclo de vida)

---

## Soluciones

### Solución 1 — Pantalla de perfil (fragmento clave)

```kotlin
@Composable
fun PantallaPerfilConFoto() {
    val context = LocalContext.current
    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var estadoPermiso by remember { mutableStateOf(EstadoPermiso.NoPedido) }
    val activity = context as? Activity

    val permiso = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        Manifest.permission.READ_MEDIA_IMAGES
    else Manifest.permission.READ_EXTERNAL_STORAGE

    val launcherGaleria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) fotoUri = uri }

    val launcherPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        estadoPermiso = if (concedido) {
            launcherGaleria.launch(PickVisualMediaRequest(ImageOnly))
            EstadoPermiso.Concedido
        } else {
            val denPerm = activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, permiso)
            if (denPerm) EstadoPermiso.DenegadoPermanentemente else EstadoPermiso.Denegado
        }
    }

    val onCambiarFoto = {
        when {
            ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED ->
                launcherGaleria.launch(PickVisualMediaRequest(ImageOnly))
            else -> launcherPermiso.launch(permiso)
        }
    }
    // ... UI usando fotoUri y estadoPermiso
}
```

**Puntos clave:**
- El permiso solo se pide al pulsar el botón
- Si ya está concedido, va directo a la galería sin pedir de nuevo
- `PickVisualMedia` en API 33+ no necesita permiso — el sistema gestiona el acceso

---

### Solución 3 — Grabadora (fragmento clave)

```kotlin
@Composable
fun PantallaGrabadora() {
    val context = LocalContext.current
    var grabando by remember { mutableStateOf(false) }
    var segundos by remember { mutableStateOf(0) }
    var grabaciones by remember { mutableStateOf(listOf<Pair<String, Int>>()) }
    var tienePermiso by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, RECORD_AUDIO) == PERMISSION_GRANTED)
    }

    LaunchedEffect(grabando) {
        if (grabando) while (grabando) { delay(1000); segundos++ }
    }

    val launcher = rememberLauncherForActivityResult(RequestPermission()) { concedido ->
        tienePermiso = concedido
        if (concedido) { segundos = 0; grabando = true }
    }

    val onGrabar = {
        if (!tienePermiso) launcher.launch(RECORD_AUDIO)
        else { segundos = 0; grabando = true }
    }

    val onDetener = {
        grabando = false
        grabaciones = grabaciones + Pair("Grabacion_${grabaciones.size + 1}.mp3", segundos)
        segundos = 0
    }
    // ... UI
}
```

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| Permiso pedido al iniciar la pantalla | `LaunchedEffect(Unit) { pedir() }` | Mueve la solicitud al momento de uso (botón de acción) |
| `shouldShowRequestPermissionRationale` siempre false | Se llama antes de que el usuario haya denegado | Es correcto la primera vez — false = primera solicitud o denegado permanentemente |
| App cierra al regresar de Ajustes | No se recomprueba el permiso al volver | Usa `LifecycleEventObserver` o `DisposableEffect` para recomprobar en `onResume` |
| `READ_EXTERNAL_STORAGE` falla en API 33+ | Cambio de permisos en Android 13 | Usa `READ_MEDIA_IMAGES` en API 33+ |
| Permiso pedido varias veces seguidas | Sin control del estado del permiso | Mantén un `estadoPermiso` en el composable y verifica antes de pedir |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| Permiso normal | Declarar en Manifest — concedido automáticamente al instalar |
| Permiso peligroso | Declarar + pedir en tiempo de ejecución |
| `ActivityResultContracts.RequestPermission()` | Launcher para pedir un permiso |
| `RequestMultiplePermissions()` | Launcher para pedir varios a la vez |
| `shouldShowRequestPermissionRationale` | true = el usuario ya denegó una vez, muestra explicación |
| `Settings.ACTION_APPLICATION_DETAILS_SETTINGS` | Intent para abrir los ajustes de la app |
| `READ_MEDIA_IMAGES` | Permiso granular de fotos en Android 13+ |

---

## Siguiente paso

→ Lección 14: [14-multimedia/README.md](../14-multimedia/README.md)
