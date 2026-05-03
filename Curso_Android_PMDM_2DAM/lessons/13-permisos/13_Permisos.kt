// ==============================================================
// LECCIÓN 13 — Permisos en tiempo de ejecución
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Código de referencia para Android Studio.
//       Archivo en proyecto: app/src/main/java/com/curso/pmdm/lesson13/
//
// MANIFEST necesario: añade en AndroidManifest.xml:
//   <uses-permission android:name="android.permission.CAMERA" />
//   <uses-permission android:name="android.permission.RECORD_AUDIO" />
//   <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
//   <uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
// ==============================================================

package com.curso.pmdm.lesson13

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

// ==============================================================
//! CONCEPTO 1: Estado del permiso (sealed class)
// ==============================================================

sealed class EstadoPermiso {
    object NoPedido : EstadoPermiso()
    object Concedido : EstadoPermiso()
    object Denegado : EstadoPermiso()
    object DenegadoPermanentemente : EstadoPermiso()
}

// ==============================================================
//! CONCEPTO 2: Componente reutilizable de permiso
// ==============================================================

// ? Este composable gestiona todo el ciclo de vida de un permiso.
// ? Recibe: el permiso a pedir, el nombre para mostrar, y el contenido si se concede.

@Composable
fun GestorPermiso(
    permiso: String,
    nombrePermiso: String,
    justificacion: String,
    contenidoSiConcedido: @Composable () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    // ? Comprobamos el estado inicial del permiso
    var estadoPermiso by remember {
        mutableStateOf(
            if (ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED)
                EstadoPermiso.Concedido
            else
                EstadoPermiso.NoPedido
        )
    }

    var mostrarRationale by remember { mutableStateOf(false) }
    var mostrarDialogoAjustes by remember { mutableStateOf(false) }

    // ? Launcher para pedir el permiso — se registra una vez, se lanza cuando se necesita
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        estadoPermiso = if (concedido) {
            EstadoPermiso.Concedido
        } else {
            // ? Verificamos si denegó permanentemente
            val denegadoPerm = activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, permiso)
            if (denegadoPerm) EstadoPermiso.DenegadoPermanentemente
            else EstadoPermiso.Denegado
        }
    }

    // ? Acción al pulsar el botón principal
    val onPedirPermiso = {
        when {
            // ? ¿Debemos mostrar rationale? (usuario ya denegó una vez)
            activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permiso) -> {
                mostrarRationale = true
            }
            // ? Primera vez o podemos pedir directamente
            else -> launcher.launch(permiso)
        }
    }

    // UI según el estado del permiso
    when (estadoPermiso) {
        EstadoPermiso.Concedido -> contenidoSiConcedido()

        EstadoPermiso.NoPedido, EstadoPermiso.Denegado -> {
            PantallaSinPermiso(
                nombrePermiso = nombrePermiso,
                motivo = if (estadoPermiso == EstadoPermiso.Denegado)
                    "Permiso denegado. Necesitamos acceso para continuar."
                else
                    "Esta funcionalidad requiere permiso de $nombrePermiso.",
                onPedir = onPedirPermiso
            )
        }

        EstadoPermiso.DenegadoPermanentemente -> {
            PantallaPermisoBloqueado(
                nombrePermiso = nombrePermiso,
                onIrAjustes = {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    context.startActivity(intent)
                }
            )
        }
    }

    // ? Dialog de rationale — explica por qué necesitamos el permiso
    if (mostrarRationale) {
        AlertDialog(
            onDismissRequest = { mostrarRationale = false },
            icon = { Icon(Icons.Default.Info, null) },
            title = { Text("¿Por qué necesitamos este permiso?") },
            text = { Text(justificacion) },
            confirmButton = {
                Button(onClick = {
                    mostrarRationale = false
                    launcher.launch(permiso)
                }) { Text("Conceder") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarRationale = false }) { Text("Cancelar") }
            }
        )
    }
}

// ==============================================================
//! CONCEPTO 3: Pantallas de estado de permiso
// ==============================================================

@Composable
fun PantallaSinPermiso(
    nombrePermiso: String,
    motivo: String,
    onPedir: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Permiso requerido",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = motivo,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(32.dp))
        Button(onClick = onPedir, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Check, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Conceder permiso de $nombrePermiso")
        }
    }
}

@Composable
fun PantallaPermisoBloqueado(nombrePermiso: String, onIrAjustes: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.height(24.dp))
        Text("Permiso bloqueado", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Has denegado el permiso de $nombrePermiso permanentemente. " +
                   "Para activarlo ve a Ajustes → Aplicaciones → Esta app → Permisos.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(32.dp))
        Button(onClick = onIrAjustes, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Settings, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Abrir Ajustes")
        }
    }
}

// ==============================================================
//! CONCEPTO 4: Múltiples permisos a la vez
// ==============================================================

@Composable
fun PantallaGrabacionVideo() {
    val context = LocalContext.current

    // ? Comprobamos ambos permisos de una vez
    val permisosNecesarios = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO
    )

    var todoConcedido by remember {
        mutableStateOf(
            permisosNecesarios.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        todoConcedido = resultados.values.all { it }
    }

    if (todoConcedido) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Cámara y micrófono disponibles. ¡Listo para grabar!")
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Para grabar vídeo necesitamos acceso a la cámara y al micrófono.")
            Spacer(Modifier.height(16.dp))
            Button(onClick = { launcher.launch(permisosNecesarios) }) {
                Text("Pedir permisos")
            }
        }
    }
}

// ==============================================================
//! CONCEPTO 5: Permiso de multimedia compatible con Android 13+
// ==============================================================

@Composable
fun PantallaGaleria() {
    // ? El permiso correcto cambia según la versión de Android
    val permisoFotos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    // ? Usamos el gestor de permiso reutilizable
    GestorPermiso(
        permiso = permisoFotos,
        nombrePermiso = "Fotos",
        justificacion = "Necesitamos acceso a tus fotos para que puedas seleccionar " +
                        "una imagen de perfil o adjuntar fotos a tus publicaciones."
    ) {
        // ? Este bloque solo se muestra si el permiso está concedido
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Galería disponible. Aquí mostrarías las fotos del usuario.")
        }
    }
}

// ==============================================================
//! CONCEPTO 6: Pantalla principal de la lección
// ==============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLeccion13() {
    var permisoSeleccionado by remember { mutableStateOf("camara") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Lección 13 — Permisos") })
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Selecciona un ejemplo:", style = MaterialTheme.typography.titleMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("camara", "galeria", "video").forEach { opcion ->
                    FilterChip(
                        selected = permisoSeleccionado == opcion,
                        onClick = { permisoSeleccionado = opcion },
                        label = { Text(opcion.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            Divider()

            when (permisoSeleccionado) {
                "camara" -> GestorPermiso(
                    permiso = Manifest.permission.CAMERA,
                    nombrePermiso = "Cámara",
                    justificacion = "Necesitamos la cámara para que puedas hacer fotos y escanear códigos QR."
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("¡Cámara disponible! Aquí iría el preview de CameraX.")
                    }
                }
                "galeria" -> PantallaGaleria()
                "video" -> PantallaGrabacionVideo()
            }
        }
    }
}

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Implementa una pantalla de "Perfil" que permita seleccionar una foto de perfil.
//         Pide permiso de READ_MEDIA_IMAGES (o READ_EXTERNAL_STORAGE en API < 33)
//         antes de abrir la galería. Muestra la foto seleccionada en un círculo.

// TODO 2: Implementa el permiso de ubicación (ACCESS_FINE_LOCATION).
//         Si el usuario lo concede, muestra las coordenadas GPS actuales.
//         Si deniega, muestra ACCESS_COARSE_LOCATION como alternativa.

// TODO 3: Crea un componente reutilizable 'PermisoWrapper' que:
//         - Acepte una lista de permisos
//         - Muestre qué permisos faltan con sus iconos
//         - Solo muestre el contenido cuando TODOS estén concedidos
