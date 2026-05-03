# Lección 03 — Compose Basics

> **Archivo de código:** `03_ComposeBasics.kt` — referencia para Android Studio
> **Proyecto:** Abre `templates/proyecto-base-android/` en Android Studio y ve a `lecciones/Leccion03Compose.kt`

---

## Objetivos

- Entender el paradigma declarativo frente al imperativo (XML vs Compose)
- Crear composables básicos y entender la recomposición
- Aplicar Modifier para estilos y comportamiento
- Construir layouts con Column, Row y Box
- Usar los componentes de Material 3
- Manejar estado local con `remember` y `mutableStateOf`
- Ver resultados al instante con `@Preview`

---

## 1. Declarativo vs Imperativo

### El sistema antiguo — XML + Views (imperativo)

```xml
<!-- activity_main.xml -->
<TextView android:id="@+id/tvNombre" android:text="Hola" />
```
```kotlin
// MainActivity.kt — describes CÓMO actualizar
val tv = findViewById<TextView>(R.id.tvNombre)
tv.text = "Hola, $nombre"
tv.visibility = View.VISIBLE
tv.setTextColor(Color.RED)
```
Problema: la UI y los datos están desincronizados. Cualquier error de estado → bug difícil de reproducir.

### Compose — declarativo

```kotlin
// Describes QUÉ mostrar, no cómo actualizar
@Composable
fun Saludo(nombre: String) {
    Text(
        text = "Hola, $nombre",
        color = Color.Red
    )
}
```
Cuando `nombre` cambia, Compose **vuelve a ejecutar** `Saludo` automáticamente. Siempre coherente.

---

## 2. Composables y recomposición

```kotlin
// @Composable marca funciones que describen UI
@Composable
fun MiPrimerComposable() {
    Text("¡Hola desde Compose!")
}

// Los composables pueden recibir parámetros
@Composable
fun TarjetaUsuario(nombre: String, email: String) {
    Column {
        Text(nombre, style = MaterialTheme.typography.titleMedium)
        Text(email,  style = MaterialTheme.typography.bodySmall)
    }
}

// Los composables se llaman unos dentro de otros
@Composable
fun PantallaInicio() {
    Column {
        TarjetaUsuario("Ana García", "ana@ejemplo.com")
        TarjetaUsuario("Luis Pérez", "luis@ejemplo.com")
    }
}
```

**Recomposición:** Cuando el estado cambia, Compose solo re-ejecuta los composables afectados, no toda la pantalla. Por eso el rendimiento es bueno incluso con UI compleja.

---

## 3. Modifier — estilos y comportamiento

`Modifier` define cómo se ve y se comporta un composable. Se encadena con puntos y **el orden importa**.

```kotlin
@Composable
fun EjemploModifier() {
    Box(
        modifier = Modifier
            .fillMaxWidth()          // ocupa todo el ancho
            .height(80.dp)           // altura fija
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(16.dp)          // padding DESPUÉS del background
            .clickable { /* acción */ }
            .clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("Pulsa aquí")
    }
}

// Modificadores más comunes
Modifier.fillMaxSize()           // ancho y alto máximos
Modifier.fillMaxWidth()          // solo ancho máximo
Modifier.size(48.dp)             // tamaño fijo cuadrado
Modifier.padding(16.dp)          // espacio interior
Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
Modifier.weight(1f)              // en Row/Column: ocupa el espacio proporcional restante
Modifier.clickable { }           // hace el composable pulsable
Modifier.alpha(0.5f)             // transparencia
Modifier.border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
```

---

## 4. Layouts — Column, Row, Box

```kotlin
// Column — hijos en vertical
Column(
    modifier = Modifier.fillMaxWidth().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),  // espacio entre hijos
    horizontalAlignment = Alignment.CenterHorizontally
) {
    Text("Elemento 1")
    Text("Elemento 2")
    Text("Elemento 3")
}

// Row — hijos en horizontal
Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,  // separados
    verticalAlignment = Alignment.CenterVertically
) {
    Text("Izquierda")
    Spacer(Modifier.weight(1f))   // empuja los elementos a los extremos
    Text("Derecha")
}

// Box — hijos apilados (como FrameLayout)
Box(
    modifier = Modifier.size(100.dp).background(Color.LightGray),
    contentAlignment = Alignment.Center
) {
    Text("Centrado")
    // El siguiente hijo se superpone al anterior
    Text("Arriba a la derecha", modifier = Modifier.align(Alignment.TopEnd))
}
```

### Arrangement y Alignment

| Propiedad | Opciones comunes |
|-----------|-----------------|
| `verticalArrangement` | `Top`, `Bottom`, `Center`, `SpaceBetween`, `SpaceAround`, `spacedBy(Xdp)` |
| `horizontalArrangement` | `Start`, `End`, `Center`, `SpaceBetween`, `SpaceAround`, `spacedBy(Xdp)` |
| `horizontalAlignment` | `Start`, `End`, `CenterHorizontally` |
| `verticalAlignment` | `Top`, `Bottom`, `CenterVertically` |

---

## 5. Material 3 — componentes principales

```kotlin
// Text — tipografía de Material 3
Text("Título",   style = MaterialTheme.typography.headlineMedium)
Text("Subtítulo", style = MaterialTheme.typography.titleSmall)
Text("Cuerpo",   style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

// Buttons
Button(onClick = { }) { Text("Principal") }
OutlinedButton(onClick = { }) { Text("Outline") }
TextButton(onClick = { }) { Text("Texto") }
IconButton(onClick = { }) { Icon(Icons.Default.Favorite, contentDescription = "Favorito") }

// Card — contenedor elevado
Card(modifier = Modifier.fillMaxWidth(), onClick = { }) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Título", style = MaterialTheme.typography.titleMedium)
        Text("Contenido secundario")
    }
}

// TextField / OutlinedTextField
var texto by remember { mutableStateOf("") }
OutlinedTextField(
    value = texto,
    onValueChange = { texto = it },
    label = { Text("Escribe aquí") },
    placeholder = { Text("Ejemplo de texto...") },
    modifier = Modifier.fillMaxWidth()
)

// Switch y Checkbox
var activado by remember { mutableStateOf(false) }
Switch(checked = activado, onCheckedChange = { activado = it })
Checkbox(checked = activado, onCheckedChange = { activado = it })
```

---

## 6. Estado local con remember y mutableStateOf

```kotlin
@Composable
fun ContadorConEstado() {
    // 'remember' guarda el valor entre recomposiciones
    // 'mutableStateOf' notifica a Compose cuando el valor cambia
    var contador by remember { mutableStateOf(0) }
    var texto    by remember { mutableStateOf("") }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Contador: $contador", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { contador-- }) { Text("-") }
            Button(onClick = { contador++ }) { Text("+") }
            OutlinedButton(onClick = { contador = 0 }) { Text("Reset") }
        }

        OutlinedTextField(
            value = texto,
            onValueChange = { texto = it },
            label = { Text("Escribe algo") }
        )

        // El composable solo se muestra si el estado lo indica
        if (texto.isNotEmpty()) {
            Text("Escribiste ${texto.length} caracteres")
        }
    }
}
```

**Sin `remember`:** El valor se resetea en cada recomposición (cada vez que Compose re-ejecuta la función).
**Sin `mutableStateOf`:** Compose no sabe que el valor cambió y no re-ejecuta el composable.

---

## 7. Scaffold — estructura básica de una pantalla

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaConScaffold() {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Mi Pantalla") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* crear */ }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir")
            }
        },
        snackbarHost = { /* SnackbarHost(...) */ }
    ) { paddingValues ->
        // Contenido principal — usa paddingValues para no quedar bajo la TopAppBar
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Text("Contenido aquí")
        }
    }
}
```

---

## Ejercicios

### Ejercicio 1 — Perfil de usuario

Crea un composable `TarjetaPerfil(nombre: String, email: String, rol: String)` que muestre:
- Avatar circular con las iniciales del nombre (Box + CircleShape + Text)
- Nombre en negrita (titleMedium)
- Email (bodySmall, color secundario)
- Chip o Badge con el rol (p.ej. "Administrador")
- Botón "Editar perfil" alineado a la derecha

**Criterios:**
- [ ] El avatar muestra las iniciales del nombre (ej: "Ana García" → "AG")
- [ ] Los colores usan el sistema de colores de Material 3 (no hardcodeados)
- [ ] El `@Preview` funciona con datos de ejemplo

---

### Ejercicio 2 — Tarjeta de producto

Crea `TarjetaProducto(nombre: String, precio: Double, categoria: String, enOferta: Boolean)`:
- Imagen placeholder (Box con icono centrado)
- Nombre del producto
- Precio formateado como "XX.XX€"
- Badge "OFERTA" visible solo si `enOferta = true`
- Botón "Añadir al carrito"
- Estado local: número de items en el carrito, se incrementa al pulsar

**Criterios:**
- [ ] El Badge solo aparece cuando `enOferta = true`
- [ ] El contador de carrito persiste entre recomposiciones (`remember`)
- [ ] La UI es visualmente limpia y usa Card

---

### Ejercicio 3 — Formulario de contacto

Crea un formulario con: nombre, email, mensaje y botón "Enviar".

**Requisitos:**
- El botón está deshabilitado si nombre o email están vacíos
- Validación de email (debe contener "@" y ".")
- Al pulsar enviar: muestra un texto "Enviado correctamente" debajo
- Botón "Limpiar" resetea todos los campos

**Criterios:**
- [ ] `Button(enabled = ...)` funciona correctamente
- [ ] La validación del email es correcta
- [ ] El estado de todos los campos usa `remember + mutableStateOf`

---

## Soluciones

### Solución 1 — Perfil de usuario

```kotlin
@Composable
fun TarjetaPerfil(nombre: String, email: String, rol: String) {
    val iniciales = nombre.split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercase() }
        .joinToString("")

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(56.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(iniciales, style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(email, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                AssistChip(onClick = {}, label = { Text(rol) })
                TextButton(onClick = {}) { Text("Editar perfil") }
            }
        }
    }
}
```

---

### Solución 2 — Tarjeta de producto (fragmento clave)

```kotlin
@Composable
fun TarjetaProducto(nombre: String, precio: Double, categoria: String, enOferta: Boolean) {
    var unidadesCarrito by remember { mutableStateOf(0) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.fillMaxWidth().height(120.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ShoppingBag, null, modifier = Modifier.size(48.dp))
                if (enOferta) {
                    Badge(modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)) { Text("OFERTA") }
                }
            }
            Text(nombre, style = MaterialTheme.typography.titleSmall)
            Text(categoria, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("${"%.2f".format(precio)}€", style = MaterialTheme.typography.titleMedium)
                Button(onClick = { unidadesCarrito++ }) {
                    Text(if (unidadesCarrito == 0) "Añadir" else "Añadir ($unidadesCarrito)")
                }
            }
        }
    }
}
```

---

### Solución 3 — Formulario (fragmento clave)

```kotlin
@Composable
fun FormularioContacto() {
    var nombre by remember { mutableStateOf("") }
    var email  by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var enviado by remember { mutableStateOf(false) }

    val emailValido  = email.contains("@") && email.contains(".")
    val puedeEnviar  = nombre.isNotBlank() && emailValido

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(value = nombre,  onValueChange = { nombre = it; enviado = false }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = email,   onValueChange = { email = it; enviado = false }, label = { Text("Email") },
            isError = email.isNotEmpty() && !emailValido, modifier = Modifier.fillMaxWidth())
        if (email.isNotEmpty() && !emailValido)
            Text("Email inválido", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(value = mensaje, onValueChange = { mensaje = it }, label = { Text("Mensaje") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { nombre = ""; email = ""; mensaje = ""; enviado = false }, modifier = Modifier.weight(1f)) { Text("Limpiar") }
            Button(onClick = { enviado = true }, enabled = puedeEnviar, modifier = Modifier.weight(1f)) { Text("Enviar") }
        }
        if (enviado) Text("¡Enviado correctamente!", color = MaterialTheme.colorScheme.primary)
    }
}
```

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| Estado se resetea al rotar | Usando `remember` sin `rememberSaveable` | Usa `rememberSaveable` para sobrevivir a cambios de configuración |
| UI no se actualiza | Estado normal, no `mutableStateOf` | Envuelve el valor con `mutableStateOf` |
| `paddingValues` ignorado | No pasar `padding(paddingValues)` al contenido del Scaffold | Aplica `Modifier.padding(paddingValues)` al primer composable hijo |
| Preview no muestra nada | Falta `showBackground = true` o el tema | Añade `@Preview(showBackground = true)` y envuelve en `MaterialTheme { }` |
| `weight` no funciona | Usado fuera de Row o Column | `weight` solo funciona directamente dentro de `RowScope` o `ColumnScope` |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| `@Composable` | Marca funciones que describen UI |
| Recomposición | Compose re-ejecuta solo los composables afectados por el cambio de estado |
| `Modifier` | Encadena estilos y comportamientos (orden importa) |
| `Column / Row / Box` | Layouts verticales, horizontales y apilados |
| `remember` | Guarda el valor entre recomposiciones |
| `mutableStateOf` | Notifica a Compose de cambios en el estado |
| `Scaffold` | Estructura base de pantalla con TopAppBar, FAB, Snackbar |

---

## Siguiente paso

→ Lección 04: [04-mvvm-ui-state/README.md](../04-mvvm-ui-state/README.md)
El estado local de esta lección es solo para UI simple. En L04 aprenderás a gestionar estado complejo con ViewModel.
