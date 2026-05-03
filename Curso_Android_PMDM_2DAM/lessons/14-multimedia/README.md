# Lección 14 — Multimedia: Cámara, Audio y Galería

## Objetivos

- Implementar captura de fotos con CameraX
- Seleccionar imágenes de la galería con el Photo Picker moderno
- Mostrar imágenes de forma eficiente con Coil
- Reproducir audio con MediaPlayer
- Grabar audio con MediaRecorder
- Gestionar los URIs y FileProvider correctamente

---

## 1. CameraX — Captura de fotos

CameraX es la librería moderna de Google para acceder a la cámara. Gestiona automáticamente el ciclo de vida.

### Dependencias

```toml
# gradle/libs.versions.toml
[versions]
camerax = "1.3.1"
coil = "2.6.0"

[libraries]
camerax-core = { group = "androidx.camera", name = "camera-core", version.ref = "camerax" }
camerax-camera2 = { group = "androidx.camera", name = "camera-camera2", version.ref = "camerax" }
camerax-lifecycle = { group = "androidx.camera", name = "camera-lifecycle", version.ref = "camerax" }
camerax-view = { group = "androidx.camera", name = "camera-view", version.ref = "camerax" }
coil = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }
```

### Permisos necesarios

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-feature android:name="android.hardware.camera" android:required="false" />
```

### Uso básico

```kotlin
// 1. Obtener el processCameraProvider
val cameraProvider = ProcessCameraProvider.getInstance(context).get()

// 2. Configurar Preview
val preview = Preview.Builder().build().also {
    it.setSurfaceProvider(previewView.surfaceProvider)
}

// 3. Configurar ImageCapture
val imageCapture = ImageCapture.Builder()
    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
    .build()

// 4. Vincular al ciclo de vida
cameraProvider.bindToLifecycle(
    lifecycleOwner,
    CameraSelector.DEFAULT_BACK_CAMERA,
    preview,
    imageCapture
)

// 5. Capturar foto
val outputFile = File(outputDir, "${System.currentTimeMillis()}.jpg")
val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

imageCapture.takePicture(
    outputOptions,
    executor,
    object : ImageCapture.OnImageSavedCallback {
        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
            val uri = output.savedUri ?: Uri.fromFile(outputFile)
            // usar la URI de la foto guardada
        }
        override fun onError(exc: ImageCaptureException) {
            // manejar error
        }
    }
)
```

---

## 2. Galería — Photo Picker moderno

El Photo Picker de Android (API 33+, con backport hasta API 19) es la forma moderna y segura de seleccionar imágenes. No necesita permisos en API 33+.

```kotlin
// Selector de una imagen
val launcherUnaFoto = rememberLauncherForActivityResult(
    ActivityResultContracts.PickVisualMedia()
) { uri ->
    if (uri != null) {
        // usar la uri
    }
}

// Lanzar para fotos
launcherUnaFoto.launch(
    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
)

// Lanzar para fotos y vídeos
launcherUnaFoto.launch(
    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
)

// Selector de múltiples imágenes (hasta 10)
val launcherMultiple = rememberLauncherForActivityResult(
    ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
) { uris ->
    // lista de URIs seleccionadas
}
```

---

## 3. Coil — Carga de imágenes

Coil carga imágenes de forma asíncrona y las cachea automáticamente.

```kotlin
// Imagen básica
AsyncImage(
    model = "https://ejemplo.com/imagen.jpg",
    contentDescription = "Descripción",
    modifier = Modifier.fillMaxWidth(),
    contentScale = ContentScale.Crop
)

// Con placeholder y error
AsyncImage(
    model = ImageRequest.Builder(LocalContext.current)
        .data(imageUri)
        .crossfade(true)
        .build(),
    contentDescription = null,
    placeholder = painterResource(R.drawable.ic_placeholder),
    error = painterResource(R.drawable.ic_error),
    contentScale = ContentScale.Crop
)
```

---

## 4. MediaPlayer — Reproducción de audio

```kotlin
// Crear y reproducir
val mediaPlayer = MediaPlayer().apply {
    setDataSource(rutaAudio)
    prepare()   // o prepareAsync() para reproducir desde URL
    start()
}

// Control de reproducción
mediaPlayer.pause()
mediaPlayer.start()     // reanudar tras pause
mediaPlayer.seekTo(5000)  // saltar a 5 segundos (en ms)
val duracionMs = mediaPlayer.duration
val posicionMs = mediaPlayer.currentPosition

// ¡Importante! Siempre liberar los recursos cuando termines
mediaPlayer.stop()
mediaPlayer.release()
// mediaPlayer = null  // para evitar usarlo tras release
```

---

## 5. MediaRecorder — Grabación de audio

```kotlin
// Iniciar grabación
val outputFile = File(context.cacheDir, "grabacion_${System.currentTimeMillis()}.mp3")

val recorder = MediaRecorder(context).apply {
    setAudioSource(MediaRecorder.AudioSource.MIC)
    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
    setOutputFile(outputFile.absolutePath)
    prepare()
    start()
}

// Detener y guardar
recorder.stop()
recorder.release()
// outputFile ya contiene el audio grabado
```

---

## 6. FileProvider — URIs seguras

En Android 7+, las aplicaciones no pueden compartir rutas de fichero directamente. Deben usar FileProvider para obtener una URI segura.

### En AndroidManifest.xml:

```xml
<provider
    android:name="androidx.core.content.FileProvider"
    android:authorities="${applicationId}.fileprovider"
    android:exported="false"
    android:grantUriPermissions="true">
    <meta-data
        android:name="android.support.FILE_PROVIDER_PATHS"
        android:resource="@xml/file_paths" />
</provider>
```

### En res/xml/file_paths.xml:

```xml
<?xml version="1.0" encoding="utf-8"?>
<paths>
    <cache-path name="cache" path="." />
    <external-files-path name="external" path="Pictures/" />
</paths>
```

### Uso en código:

```kotlin
val uri = FileProvider.getUriForFile(
    context,
    "${context.packageName}.fileprovider",
    fichero
)
```

---

## Resumen de cuándo usar cada cosa

| Necesidad | Solución |
|-----------|----------|
| Mostrar foto desde URL | `AsyncImage` de Coil |
| Seleccionar foto de galería | `PickVisualMedia` (no necesita permiso en API 33+) |
| Hacer foto con la cámara | CameraX + permiso CAMERA |
| Reproducir audio/música | `MediaPlayer` |
| Grabar audio | `MediaRecorder` + permiso RECORD_AUDIO |
| Compartir un fichero | `FileProvider` para generar URI segura |

---

---

## Ejercicios

### Ejercicio 1 — Álbum de fotos

Crea una app que gestione un álbum de fotos personal.

**Requisitos:**
- Cuadrícula de fotos (`LazyVerticalGrid` con 3 columnas cuadradas)
- FAB que abre un BottomSheet con opciones: galería / cámara
- Al seleccionar de galería: añade a la cuadrícula
- Al tomar con cámara: añade a la cuadrícula
- Al pulsar una foto: pantalla completa con opción de eliminar

**Criterios:**
- [ ] `LazyVerticalGrid` con 3 columnas y fotos cuadradas (`aspectRatio(1f)`)
- [ ] Galería con `PickVisualMedia` funciona
- [ ] Cámara con CameraX funciona (si tiene el permiso)
- [ ] Vista a pantalla completa funciona
- [ ] Eliminar quita la foto de la cuadrícula

---

### Ejercicio 2 — Reproductor de audio

Implementa un reproductor de audio con controles completos.

**Requisitos:**
- Lista de pistas (datos hardcodeados)
- Al seleccionar una pista: la reproduce
- Controles: play/pause, retroceder 10s, avanzar 10s
- Seek bar interactiva (el usuario puede arrastrar)
- Indicador de tiempo: `01:23 / 05:00`

**Criterios:**
- [ ] Play/pause funciona
- [ ] Retroceder/avanzar 10 segundos funciona
- [ ] La seek bar es interactiva
- [ ] El tiempo se actualiza en tiempo real
- [ ] `MediaPlayer` se libera al salir (`DisposableEffect`)

---

### Ejercicio 3 — Red social con fotos

Crea una pantalla de "nuevo post" con foto adjunta.

**Flujo:**
1. Formulario: campo de texto + botón "Añadir foto"
2. "Añadir foto" → BottomSheet con galería / cámara
3. La foto aparece como miniatura en el formulario
4. "Publicar" → guarda el post en Room con texto + URI de la foto
5. Lista de posts muestra texto + miniatura

**Criterios:**
- [ ] BottomSheet con ambas opciones
- [ ] Miniatura de la foto aparece en el formulario
- [ ] El post se guarda con la URI de la foto en Room
- [ ] La lista muestra los posts con sus fotos

---

### Ejercicio 4 (Bonus) — Grabadora con visualizador de amplitud

Mejora la grabadora de voz con un visualizador visual.

**Requisitos:**
- Mientras graba: barra animada que refleja el volumen real (`MediaRecorder.getMaxAmplitude()`)
- Animación suave con `animateFloatAsState`
- Lista de grabaciones con nombre, duración y tamaño en KB

---

## Soluciones

### Solución 1 — Cuadrícula con AspectRatio

```kotlin
@Composable
fun CuadriculaFotos(fotos: List<Uri>, onPulsarFoto: (Uri) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(fotos, key = { it.toString() }) { uri ->
            Box(modifier = Modifier.aspectRatio(1f)) {
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().clickable { onPulsarFoto(uri) },
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}
```

**Puntos clave:**
- `aspectRatio(1f)` hace las celdas cuadradas sin importar las dimensiones reales de la foto
- `key = { it.toString() }` evita parpadeos al añadir/eliminar
- `ContentScale.Crop` rellena la celda recortando si es necesario

---

### Solución 2 — Seek bar interactiva (fragmento clave)

```kotlin
@Composable
fun ControladorAudio(mediaPlayer: MediaPlayer, reproduciendo: Boolean, onPlayPause: () -> Unit) {
    var progreso by remember { mutableStateOf(0f) }
    var arrastrandoSlider by remember { mutableStateOf(false) }

    LaunchedEffect(reproduciendo) {
        while (reproduciendo && !arrastrandoSlider) {
            delay(200)
            if (mediaPlayer.isPlaying)
                progreso = mediaPlayer.currentPosition.toFloat() / mediaPlayer.duration
        }
    }

    Slider(
        value = progreso,
        onValueChange = { arrastrandoSlider = true; progreso = it },
        onValueChangeFinished = {
            mediaPlayer.seekTo((progreso * mediaPlayer.duration).toInt())
            arrastrandoSlider = false
        }
    )
}
```

**Puntos clave:**
- `arrastrandoSlider` pausa el LaunchedEffect mientras el usuario arrastra
- `onValueChangeFinished` llama a `seekTo()` solo cuando el usuario suelta

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| App cierra con MediaPlayer activo | No se llama a `release()` | `DisposableEffect(Unit) { onDispose { mp.release() } }` |
| CameraX crash en rotación | No se revincula al ciclo de vida | `bindToLifecycle(lifecycleOwner, ...)` gestiona esto automáticamente |
| Foto no aparece en galería del sistema | Solo guardaste en caché | Usa `MediaStore.Images.Media.insertImage()` para guardar en galería |
| `MediaRecorder` falla sin mensaje | Permiso `RECORD_AUDIO` no concedido | Comprueba el permiso antes de crear el MediaRecorder |
| URI de foto no funciona tras reiniciar | URI temporal del caché | Usa FileProvider con directorio persistente (`external-files-path`) |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| `PickVisualMedia` | Selector moderno de galería (sin permiso en API 33+) |
| CameraX | Captura de fotos/vídeo con gestión de ciclo de vida |
| `AsyncImage` (Coil) | Carga imágenes desde URL o URI de forma eficiente |
| `MediaPlayer` | Reproducción de audio y vídeo |
| `MediaRecorder` | Grabación de audio |
| `FileProvider` | Genera URIs seguras para compartir ficheros |
| `AndroidView` | Usa Views clásicas de Android dentro de Compose |

---

## Siguiente paso

Has completado el temario principal. Los proyectos evaluables integran todo lo aprendido:
- Proyecto 1: [projects/todo-compose/enunciado.md](../../projects/todo-compose/enunciado.md)
- Proyecto 2: [projects/posts-offline/enunciado.md](../../projects/posts-offline/enunciado.md)
