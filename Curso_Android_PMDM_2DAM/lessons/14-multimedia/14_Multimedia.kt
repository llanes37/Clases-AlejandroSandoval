// ==============================================================
// LECCIÓN 14 — Multimedia: Cámara, Audio y Galería
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Código de referencia para Android Studio.
//       Archivo en proyecto: app/src/main/java/com/curso/pmdm/lesson14/
//
// DEPENDENCIAS en app/build.gradle.kts:
//   implementation("androidx.camera:camera-core:1.3.1")
//   implementation("androidx.camera:camera-camera2:1.3.1")
//   implementation("androidx.camera:camera-lifecycle:1.3.1")
//   implementation("androidx.camera:camera-view:1.3.1")
//   implementation("io.coil-kt:coil-compose:2.6.0")
//
// PERMISOS en AndroidManifest.xml:
//   <uses-permission android:name="android.permission.CAMERA" />
//   <uses-permission android:name="android.permission.RECORD_AUDIO" />
//   <uses-feature android:name="android.hardware.camera" android:required="false" />
// ==============================================================

package com.curso.pmdm.lesson14

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.Executors

// ==============================================================
//! CONCEPTO 1: Galería con Photo Picker
// ==============================================================

// ? PickVisualMedia es la API moderna (backport hasta API 19)
// ? En API 33+ no necesita permisos — Android muestra un selector propio
// ? Más seguro y con mejor UX que el selector antiguo

@Composable
fun SeleccionadorFotos() {
    var fotosSeleccionadas by remember { mutableStateOf<List<Uri>>(emptyList()) }

    // ? PickMultipleVisualMedia — selección de hasta N imágenes
    val launcherMultiple = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        fotosSeleccionadas = uris
    }

    // ? PickVisualMedia — selección de una sola imagen
    val launcherUna = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) fotosSeleccionadas = listOf(uri)
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Galería de fotos", style = MaterialTheme.typography.titleMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    launcherUna.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) { Text("1 foto") }

            Button(
                onClick = {
                    launcherMultiple.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) { Text("Varias fotos") }
        }

        if (fotosSeleccionadas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Ninguna foto seleccionada", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(fotosSeleccionadas) { uri ->
                    // ? Coil carga la imagen con crossfade y placeholder
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(uri)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Foto seleccionada",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Text("${fotosSeleccionadas.size} foto(s) seleccionada(s)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ==============================================================
//! CONCEPTO 2: CameraX — Preview y captura de foto
// ==============================================================

@Composable
fun CamaraConCaptura() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var modoVistaPrevia by remember { mutableStateOf(true) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    // ? ImageCapture es el use case para tomar fotos
    val imageCapture = remember { ImageCapture.Builder().build() }
    val executor = remember { Executors.newSingleThreadExecutor() }

    // ? Función para tomar la foto
    val tomarFoto = {
        val outputDir = context.cacheDir
        val outputFile = File(outputDir, "foto_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

        imageCapture.takePicture(
            outputOptions,
            executor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    scope.launch {
                        fotoUri = Uri.fromFile(outputFile)
                        modoVistaPrevia = false
                    }
                }
                override fun onError(exc: ImageCaptureException) {
                    scope.launch { mensajeError = "Error: ${exc.message}" }
                }
            }
        )
    }

    if (modoVistaPrevia) {
        // ? Vista previa de la cámara
        Column {
            // ? AndroidView permite usar Views de Android clásico dentro de Compose
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)

                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }

                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageCapture
                            )
                        } catch (e: Exception) {
                            mensajeError = "Error al abrir la cámara: ${e.message}"
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(Modifier.height(16.dp))

            // Botón disparador
            Button(
                onClick = tomarFoto,
                modifier = Modifier.align(Alignment.CenterHorizontally).size(72.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Camera, contentDescription = "Tomar foto", modifier = Modifier.size(32.dp))
            }
        }
    } else {
        // ? Mostrar la foto tomada
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Foto capturada:", style = MaterialTheme.typography.titleMedium)

            fotoUri?.let { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = "Foto tomada",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { modoVistaPrevia = true; fotoUri = null }) {
                    Text("Nueva foto")
                }
                Button(onClick = { /* guardar/compartir foto */ }) {
                    Text("Guardar")
                }
            }
        }
    }

    mensajeError?.let { error ->
        Snackbar(modifier = Modifier.padding(8.dp)) { Text(error) }
    }
}

// ==============================================================
//! CONCEPTO 3: MediaPlayer — reproducción de audio
// ==============================================================

data class PistaAudio(
    val id: Int,
    val nombre: String,
    val duracionMs: Int,
    val url: String = ""   // en producción sería la URL o ruta real
)

@Composable
fun ReproductorAudio(pistas: List<PistaAudio>) {
    val context = LocalContext.current
    var pistaActual by remember { mutableStateOf<PistaAudio?>(null) }
    var reproduciendo by remember { mutableStateOf(false) }
    var progreso by remember { mutableStateOf(0f) }
    val mediaPlayer = remember { MediaPlayer() }
    val scope = rememberCoroutineScope()

    // ? Actualizar progreso mientras reproduce
    LaunchedEffect(reproduciendo) {
        while (reproduciendo) {
            delay(500)
            if (mediaPlayer.isPlaying) {
                progreso = mediaPlayer.currentPosition.toFloat() / mediaPlayer.duration
            }
        }
    }

    // ? Liberar recursos al salir del composable
    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer.release()
        }
    }

    val onReproducir = { pista: PistaAudio ->
        try {
            mediaPlayer.reset()
            // En producción: mediaPlayer.setDataSource(pista.url)
            // Aquí simulamos con un recurso local (R.raw.audio)
            pistaActual = pista
            progreso = 0f
            reproduciendo = true
            mediaPlayer.setOnCompletionListener {
                reproduciendo = false
                progreso = 1f
            }
        } catch (e: Exception) {
            reproduciendo = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Reproductor de audio", style = MaterialTheme.typography.titleMedium)

        // Pista actual
        pistaActual?.let { pista ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(pista.nombre, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))

                    // Barra de progreso
                    LinearProgressIndicator(
                        progress = progreso,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    // Controles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        IconButton(onClick = {
                            if (reproduciendo) {
                                mediaPlayer.pause()
                                reproduciendo = false
                            } else {
                                mediaPlayer.start()
                                reproduciendo = true
                            }
                        }) {
                            Icon(
                                if (reproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                }
            }
        }

        // Lista de pistas
        pistas.forEach { pista ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onReproducir(pista) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.MusicNote, null, Modifier.size(32.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(pista.nombre, style = MaterialTheme.typography.bodyMedium)
                        val mins = pista.duracionMs / 60000
                        val segs = (pista.duracionMs % 60000) / 1000
                        Text("%d:%02d".format(mins, segs), style = MaterialTheme.typography.bodySmall)
                    }
                    if (pistaActual?.id == pista.id) {
                        Icon(Icons.Default.VolumeUp, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

// ==============================================================
//! CONCEPTO 4: Grabadora de audio con MediaRecorder
// ==============================================================

@Composable
fun GrabadoraAudio() {
    val context = LocalContext.current
    var grabando by remember { mutableStateOf(false) }
    var segundos by remember { mutableStateOf(0) }
    var grabaciones by remember { mutableStateOf(listOf<File>()) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var ficheroActual by remember { mutableStateOf<File?>(null) }
    val scope = rememberCoroutineScope()

    // ? Timer de grabación
    LaunchedEffect(grabando) {
        if (grabando) {
            while (grabando) {
                delay(1000)
                segundos++
            }
        }
    }

    val iniciarGrabacion = {
        val fichero = File(context.cacheDir, "rec_${System.currentTimeMillis()}.mp3")
        ficheroActual = fichero

        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        recorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(fichero.absolutePath)
            prepare()
            start()
        }
        mediaRecorder = recorder
        segundos = 0
        grabando = true
    }

    val detenerGrabacion = {
        mediaRecorder?.apply {
            stop()
            release()
        }
        mediaRecorder = null
        grabando = false
        ficheroActual?.let { grabaciones = grabaciones + it }
        ficheroActual = null
    }

    // ? Liberar recursos al salir
    DisposableEffect(Unit) {
        onDispose {
            if (grabando) mediaRecorder?.apply { stop(); release() }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Grabadora de voz", style = MaterialTheme.typography.titleMedium)

        // Indicador de grabación
        if (grabando) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Mic, null, Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    val mins = segundos / 60
                    val segs = segundos % 60
                    Text(
                        "%02d:%02d".format(mins, segs),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text("Grabando...", color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }

        // Botón principal
        Button(
            onClick = { if (grabando) detenerGrabacion() else iniciarGrabacion() },
            modifier = Modifier.fillMaxWidth(),
            colors = if (grabando)
                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            else
                ButtonDefaults.buttonColors()
        ) {
            Icon(if (grabando) Icons.Default.Stop else Icons.Default.Mic, null)
            Spacer(Modifier.width(8.dp))
            Text(if (grabando) "Detener grabación" else "Iniciar grabación")
        }

        // Lista de grabaciones
        if (grabaciones.isNotEmpty()) {
            Text("Grabaciones (${grabaciones.size}):", style = MaterialTheme.typography.titleSmall)
            grabaciones.forEachIndexed { i, fichero ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AudioFile, null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Grabación ${i + 1}  (${fichero.length() / 1024}KB)",
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            // ? Reproducir la grabación
                            MediaPlayer().apply {
                                setDataSource(fichero.absolutePath)
                                prepare()
                                start()
                            }
                        }) {
                            Icon(Icons.Default.PlayArrow, "Reproducir")
                        }
                    }
                }
            }
        }
    }
}

// ==============================================================
//! CONCEPTO 5: Pantalla principal de la lección
// ==============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLeccion14() {
    var pestanaSeleccionada by remember { mutableStateOf(0) }
    val pestanas = listOf("Galería", "Cámara", "Audio")

    val pistasEjemplo = listOf(
        PistaAudio(1, "Pista de demostración 1", 185000),
        PistaAudio(2, "Pista de demostración 2", 243000),
        PistaAudio(3, "Pista de demostración 3", 167000)
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Lección 14 — Multimedia") }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = pestanaSeleccionada) {
                pestanas.forEachIndexed { index, titulo ->
                    Tab(
                        selected = pestanaSeleccionada == index,
                        onClick = { pestanaSeleccionada = index },
                        text = { Text(titulo) }
                    )
                }
            }

            when (pestanaSeleccionada) {
                0 -> SeleccionadorFotos()
                1 -> CamaraConCaptura()
                2 -> Column {
                    ReproductorAudio(pistasEjemplo)
                    Divider()
                    GrabadoraAudio()
                }
            }
        }
    }
}

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Añade a la pantalla de Cámara la opción de cambiar entre
//         cámara trasera y delantera (CameraSelector.DEFAULT_FRONT_CAMERA).

// TODO 2: Implementa el método 'guardar foto en galería' usando MediaStore.
//         La foto tomada debe aparecer en la galería del dispositivo.

// TODO 3: Añade un modo de vídeo a la cámara usando VideoCapture de CameraX.
//         El vídeo se graba durante N segundos y se guarda en el directorio de caché.
