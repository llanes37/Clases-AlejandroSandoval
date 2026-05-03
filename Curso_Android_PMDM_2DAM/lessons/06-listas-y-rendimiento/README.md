# Lección 06 — Listas y Rendimiento

> **Archivo de código:** `06_Listas.kt` — referencia para Android Studio

---

## Objetivos

- Usar LazyColumn y LazyRow de forma correcta y eficiente
- Entender por qué el parámetro `key` es crítico para el rendimiento
- Manejar todos los estados de una lista (vacía, cargando, error)
- Implementar sticky headers para listas agrupadas
- Optimizar recomposiciones con `derivedStateOf` y `remember`

---

## 1. Column vs LazyColumn — cuándo usar cada una

```kotlin
// Column — renderiza TODOS los elementos aunque no sean visibles
// ✅ Úsala para: pocas filas fijas (< 10), contenido de pantalla estático
Column {
    Text("Elemento 1")
    Text("Elemento 2")
    Text("Elemento 3")
}

// LazyColumn — renderiza SOLO los elementos visibles en pantalla
// ✅ Úsala para: listas de datos (10+ elementos), contenido dinámico
LazyColumn(
    modifier            = Modifier.fillMaxSize(),
    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
) {
    // Elemento estático (cabecera, banner, etc.)
    item {
        Text("Cabecera de la lista", style = MaterialTheme.typography.titleMedium)
    }

    // Lista de elementos con key SIEMPRE
    items(
        items = productos,
        key   = { it.id }   // ← CRÍTICO: permite a Compose identificar qué cambió
    ) { producto ->
        TarjetaProducto(producto)
    }

    // Elemento estático al final (footer)
    item {
        Text("${productos.size} productos", modifier = Modifier.padding(16.dp))
    }
}
```

---

## 2. Por qué `key` es crítico

```kotlin
// ❌ SIN key — Compose no sabe qué elemento cambió
// Si insertas al principio → recompone TODOS los elementos
items(productos) { TarjetaProducto(it) }

// ✅ CON key — Compose sabe exactamente qué cambió
// Si insertas al principio → solo recompone el elemento nuevo
items(productos, key = { it.id }) { TarjetaProducto(it) }
```

**Regla:** Siempre usa `key` en listas de datos reales. El `key` debe ser **único** e **inmutable** para cada elemento.

---

## 3. Estados de lista

```kotlin
sealed class EstadoLista<out T> {
    object Cargando : EstadoLista<Nothing>()
    data class Exito<T>(val items: List<T>) : EstadoLista<T>()
    data class Error(val mensaje: String) : EstadoLista<Nothing>()
    object Vacio : EstadoLista<Nothing>()
}

@Composable
fun <T> ListaConEstados(
    estado: EstadoLista<T>,
    onReintentar: () -> Unit,
    contenidoItem: @Composable (T) -> Unit
) {
    when (estado) {
        EstadoLista.Cargando -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        EstadoLista.Vacio -> {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Icon(Icons.Default.Inbox, null, Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Text("No hay elementos", style = MaterialTheme.typography.titleMedium)
                Text("Vuelve más tarde", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        is EstadoLista.Error -> {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onReintentar) { Text("Reintentar") }
            }
        }
        is EstadoLista.Exito -> {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(estado.items) { item -> contenidoItem(item) }
            }
        }
    }
}
```

---

## 4. Sticky Headers — lista agrupada

```kotlin
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListaAgrupada(productos: List<Producto>) {
    // remember(productos) recalcula solo cuando cambia productos
    val porCategoria = remember(productos) {
        productos.groupBy { it.categoria }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        porCategoria.forEach { (categoria, items) ->
            // stickyHeader se queda pegado en la parte superior mientras haces scroll
            stickyHeader(key = "header_$categoria") {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text     = categoria,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style    = MaterialTheme.typography.titleSmall,
                        color    = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            items(items, key = { it.id }) { producto ->
                TarjetaProducto(producto)
            }
        }
    }
}
```

---

## 5. Optimización con derivedStateOf

```kotlin
// ❌ SIN derivedStateOf — recalcula en CADA recomposición (aunque el input no cambie)
@Composable
fun FiltroMal(productos: List<Producto>, filtro: String) {
    val filtrados = productos.filter { it.categoria == filtro }   // siempre recalcula
    LazyColumn { items(filtrados, key = { it.id }) { TarjetaProducto(it) } }
}

// ✅ CON derivedStateOf — recalcula SOLO cuando cambia 'productos' o 'filtro'
@Composable
fun FiltroOptimizado(productos: List<Producto>, filtro: String) {
    val filtrados by remember(productos, filtro) {
        derivedStateOf { productos.filter { it.categoria == filtro } }
    }
    LazyColumn { items(filtrados, key = { it.id }) { TarjetaProducto(it) } }
}
```

---

## 6. LazyRow — lista horizontal

```kotlin
LazyRow(
    contentPadding        = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp)
) {
    items(productos, key = { it.id }) { producto ->
        Card(modifier = Modifier.width(160.dp).height(200.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Box(Modifier.fillMaxWidth().height(100.dp).background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.ShoppingBag, null, Modifier.size(40.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text(producto.nombre, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("${producto.precio}€", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}
```

---

## Ejercicios

### Ejercicio 1 — Lista de contactos con sticky headers

Crea una lista de contactos agrupados por la primera letra del nombre (A, B, C…).

**Datos de ejemplo:**
```kotlin
data class Contacto(val id: Int, val nombre: String, val telefono: String, val iniciales: String)
```

**Requisitos:**
- Stickyheader con la letra (A, B, C...)
- Cada contacto: avatar circular con iniciales, nombre y teléfono
- Al pulsar un contacto: muestra un Snackbar con "Llamando a [nombre]..."
- Barra de búsqueda que filtra en tiempo real

**Criterios:**
- [ ] Los headers son sticky (se quedan fijos al hacer scroll)
- [ ] La búsqueda filtra correctamente y actualiza el agrupamiento
- [ ] `key` correcto en los `stickyHeader` y en los `items`

---

### Ejercicio 2 — Scroll infinito (infinite scroll)

Implementa una lista que cargue más elementos automáticamente al llegar al final.

**Lógica:**
- Muestra 10 elementos iniciales
- Cuando el usuario llega al último elemento → carga 10 más (simula con `delay(500)`)
- Muestra un `CircularProgressIndicator` pequeño al final mientras carga

**Pista:**
```kotlin
val listState = rememberLazyListState()
val llegoAlFinal by remember {
    derivedStateOf {
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        lastVisible >= listState.layoutInfo.totalItemsCount - 3
    }
}
LaunchedEffect(llegoAlFinal) {
    if (llegoAlFinal) cargarMas()
}
```

**Criterios:**
- [ ] Los primeros 10 elementos aparecen al iniciar
- [ ] Al llegar al final aparece el spinner y se cargan 10 más
- [ ] El spinner desaparece tras la carga
- [ ] No carga si ya está cargando (flag `cargandoMas`)

---

### Ejercicio 3 — Lista con swipe-to-delete

Usa `SwipeToDismiss` de Material 3 para eliminar elementos deslizando.

**Requisitos:**
- Deslizar a la derecha: fondo rojo con icono de papelera
- Al soltar: elimina el elemento con animación
- Toast / Snackbar: "Elemento eliminado" con opción "Deshacer"
- "Deshacer" restaura el elemento en su posición original

**Criterios:**
- [ ] El fondo rojo aparece al deslizar
- [ ] La eliminación tiene animación
- [ ] "Deshacer" funciona correctamente

---

## Soluciones

### Solución 1 — Fragmento sticky headers con búsqueda

```kotlin
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListaContactos(contactos: List<Contacto>) {
    var busqueda by remember { mutableStateOf("") }
    val snackbarState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // derivedStateOf: recalcula solo cuando cambian contactos o busqueda
    val agrupados by remember(contactos, busqueda) {
        derivedStateOf {
            contactos
                .filter { busqueda.isEmpty() || it.nombre.contains(busqueda, ignoreCase = true) }
                .groupBy { it.nombre.first().uppercaseChar() }
                .toSortedMap()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(value = busqueda, onValueChange = { busqueda = it },
                label = { Text("Buscar contacto") }, modifier = Modifier.fillMaxWidth().padding(16.dp))
            LazyColumn {
                agrupados.forEach { (letra, lista) ->
                    stickyHeader(key = "header_$letra") {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Text("$letra", modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    items(lista, key = { it.id }) { contacto ->
                        ListItem(
                            headlineContent = { Text(contacto.nombre) },
                            supportingContent = { Text(contacto.telefono) },
                            leadingContent = {
                                Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center) {
                                    Text(contacto.iniciales, style = MaterialTheme.typography.labelMedium)
                                }
                            },
                            modifier = Modifier.clickable {
                                scope.launch { snackbarState.showSnackbar("Llamando a ${contacto.nombre}...") }
                            }
                        )
                    }
                }
            }
        }
    }
}
```

---

### Solución 2 — Infinite scroll (fragmento clave)

```kotlin
@Composable
fun ListaInfinita(viewModel: ListaViewModel = viewModel()) {
    val listState = rememberLazyListState()
    val elementos by viewModel.elementos.collectAsState()
    val cargandoMas by viewModel.cargandoMas.collectAsState()

    val llegoAlFinal by remember {
        derivedStateOf {
            val ultimo = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            ultimo >= listState.layoutInfo.totalItemsCount - 3
        }
    }

    LaunchedEffect(llegoAlFinal) {
        if (llegoAlFinal && !cargandoMas) viewModel.cargarMas()
    }

    LazyColumn(state = listState, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(elementos, key = { it.id }) { elem -> TarjetaElemento(elem) }
        if (cargandoMas) {
            item {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            }
        }
    }
}
```

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| Lista parpadea al actualizar | Sin `key` → Compose recompone todo | Añade `key = { it.id }` siempre |
| `Column` congela la app con 1000 items | Column renderiza todo, no solo lo visible | Cambia a `LazyColumn` |
| Scroll se va al inicio al filtrar | El estado de scroll no se preserva | Usa `LazyListState` y `scrollToItem(0)` al cambiar el filtro |
| Sticky header detrás del contenido | Z-order incorrecto | Aplica `Surface` con el color correcto al sticky header |
| `derivedStateOf` no actualiza | Lectura del State fuera del bloque | Lee el State dentro del bloque `derivedStateOf { }` |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| `LazyColumn` | Lista eficiente — solo renderiza lo visible |
| `key` en items | Permite a Compose identificar exactamente qué cambió |
| `stickyHeader` | Cabecera que se queda fija al hacer scroll |
| `derivedStateOf` | Calcula valores derivados sin recomposiciones innecesarias |
| `remember(input)` | Recalcula solo cuando `input` cambia |
| `LazyListState` | Control del scroll (posición, visibilidad, scroll programático) |
| `contentPadding` | Padding alrededor del contenido de la lista sin afectar al scroll |

---

## Siguiente paso

→ Lección 07: [07-api-retrofit/README.md](../07-api-retrofit/README.md)
