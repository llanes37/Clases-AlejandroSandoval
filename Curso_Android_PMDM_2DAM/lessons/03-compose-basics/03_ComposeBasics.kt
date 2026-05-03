// ==============================================================
// LECCIÓN 03 — Compose Basics
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Este archivo es CÓDIGO DE REFERENCIA para Android Studio.
//       No puede ejecutarse de forma independiente.
//
// CÓMO USARLO:
//   1. Abre templates/proyecto-base-android/ en Android Studio
//   2. Copia los composables que necesites en tu pantalla
//   3. Lee el README.md de la lección mientras sigues el código
//
// ARCHIVO EN EL PROYECTO: app/src/main/java/com/curso/pmdm/lesson03/
// ==============================================================

package com.curso.pmdm.lesson03

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ==============================================================
//! CONCEPTO 1: Composable básico
// ==============================================================

// ? Un @Composable es una función que describe un trozo de interfaz.
// ? Se llama "declarativo" porque describes QUÉ mostrar, no CÓMO actualizar la pantalla.
// ? Jetpack Compose re-ejecuta la función cuando el estado cambia (recomposición).

@Composable
fun Saludo(nombre: String) {
    // ? Text es el composable más básico
    Text(
        text = "¡Hola, $nombre!",
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold
    )
}

// ==============================================================
//! CONCEPTO 2: Modifier — estilos y comportamiento
// ==============================================================

// ? Modifier define el aspecto y comportamiento del composable.
// ? Se encadena con puntos — el orden importa.

@Composable
fun EjemploModifier() {
    Box(
        modifier = Modifier
            .fillMaxWidth()       // ocupa todo el ancho disponible
            .height(80.dp)        // altura fija
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(16.dp)       // padding interior (después del background)
            .clickable { /* acción al pulsar */ },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Pulsa aquí",
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

// ==============================================================
//! CONCEPTO 3: Layouts — Column, Row, Box
// ==============================================================

// ? Column → hijos en vertical (como LinearLayout vertical)
// ? Row    → hijos en horizontal (como LinearLayout horizontal)
// ? Box    → hijos apilados (como FrameLayout)

@Composable
fun EjemploLayouts() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Título de la sección", style = MaterialTheme.typography.titleMedium)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Elemento izquierda")
            Text("Elemento derecha")
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("Centrado en Box")
        }
    }
}

// ==============================================================
//! CONCEPTO 4: Estado local con remember y mutableStateOf
// ==============================================================

// ? 'remember' guarda el valor entre recomposiciones (re-ejecuciones del composable)
// ? mutableStateOf hace que Compose re-ejecute el composable cuando el valor cambia
// ? Sin remember, la variable se resetea en cada recomposición

@Composable
fun ContadorConEstado() {
    // ? Estado local — solo vive dentro de este composable
    var contador by remember { mutableStateOf(0) }
    var texto by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Contador: $contador",
            style = MaterialTheme.typography.headlineMedium
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { contador-- }) { Text("-") }
            Button(onClick = { contador++ }) { Text("+") }
            OutlinedButton(onClick = { contador = 0 }) { Text("Reset") }
        }

        OutlinedTextField(
            value = texto,
            onValueChange = { texto = it },  // actualiza el estado en cada tecla
            label = { Text("Escribe algo") },
            modifier = Modifier.fillMaxWidth()
        )

        if (texto.isNotEmpty()) {
            Text("Escribiste: $texto (${texto.length} letras)")
        }
    }
}

// ==============================================================
//! CONCEPTO 5: Material 3 Components
// ==============================================================

@Composable
fun EjemploMaterial3() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ? Card — contenedor elevado con sombra
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Título de la Card", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Contenido de la card con texto más largo que puede ocupar varias líneas.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // ? Botones — primary, secondary, text
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { }) { Text("Principal") }
            OutlinedButton(onClick = { }) { Text("Outline") }
            TextButton(onClick = { }) { Text("Texto") }
        }

        // ? FAB (Floating Action Button)
        FloatingActionButton(onClick = { }) {
            Icon(Icons.Default.Favorite, contentDescription = "Favorito")
        }

        // ? Switch y Checkbox
        var switchActivo by remember { mutableStateOf(false) }
        var checkActivo by remember { mutableStateOf(false) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = checkActivo, onCheckedChange = { checkActivo = it })
                Text("Acepto los términos")
            }
            Switch(checked = switchActivo, onCheckedChange = { switchActivo = it })
        }
    }
}

// ==============================================================
//! CONCEPTO 6: Lista básica con LazyColumn
// ==============================================================

data class ElementoLista(val id: Int, val titulo: String, val subtitulo: String)

@Composable
fun ListaSimple(elementos: List<ElementoLista>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            items = elementos,
            key = { it.id }  // * clave única para optimizar recomposiciones
        ) { elemento ->
            TarjetaElemento(elemento = elemento)
        }
    }
}

@Composable
fun TarjetaElemento(elemento: ElementoLista) {
    var favorito by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(elemento.titulo, style = MaterialTheme.typography.titleMedium)
                Text(
                    elemento.subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { favorito = !favorito }) {
                Icon(
                    imageVector = if (favorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorito",
                    tint = if (favorito) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ==============================================================
//! PANTALLA COMPLETA — Junta todos los conceptos
// ==============================================================

// ? Scaffold provee la estructura básica de una pantalla Material 3:
// ? TopAppBar, contenido principal, FAB, Snackbar, etc.

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLeccion03() {
    val elementosEjemplo = remember {
        (1..10).map { i ->
            ElementoLista(i, "Elemento $i", "Subtítulo del elemento número $i")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lección 03 — Compose Basics") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { ContadorConEstado() }
            item { Divider() }
            item { EjemploMaterial3() }
            item { Divider() }
            item { Text("Lista de elementos:", style = MaterialTheme.typography.titleMedium) }
            items(elementosEjemplo, key = { it.id }) { elem ->
                TarjetaElemento(elem)
            }
        }
    }
}

// ==============================================================
//! PREVIEWS — Ver la UI sin ejecutar la app
// ==============================================================

// ? @Preview permite ver el composable en el panel "Design" de Android Studio
// ? No necesitas compilar ni emulador para ver cómo queda

@Preview(showBackground = true, name = "Saludo")
@Composable
fun SaludoPreview() {
    MaterialTheme {
        Saludo("Mundo")
    }
}

@Preview(showBackground = true, name = "Contador")
@Composable
fun ContadorPreview() {
    MaterialTheme {
        ContadorConEstado()
    }
}

@Preview(showBackground = true, name = "Tarjeta")
@Composable
fun TarjetaPreview() {
    MaterialTheme {
        TarjetaElemento(ElementoLista(1, "Título de ejemplo", "Subtítulo descriptivo"))
    }
}

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Crea un composable 'PerfilUsuario' que muestre:
//         - Avatar circular con las iniciales (Box + CircleShape)
//         - Nombre completo (Text bold)
//         - Email (Text secondary)
//         - Botón "Editar perfil"

// TODO 2: Crea un composable 'TarjetaProducto' con:
//         - Nombre del producto
//         - Precio formateado (XX.XX€)
//         - Badge "Oferta" si el precio < 20€
//         - Botón "Añadir al carrito"

// TODO 3: Añade un contador de items favoritos en 'ListaSimple'
//         que se actualice cuando el usuario marca/desmarca favoritos.
//         Muestra el contador en un Badge sobre el icono del corazón.
