# Lección 05 — Navigation Compose

> **Archivo de código:** `05_Navigation.kt` — referencia para Android Studio
> **Proyecto:** `templates/proyecto-base-android/` → `lecciones/Leccion05Nav.kt`

---

## Objetivos

- Configurar el grafo de navegación con NavHost y NavController
- Navegar entre pantallas y gestionar el back stack
- Pasar argumentos de forma segura entre pantallas
- Implementar Bottom Navigation Bar
- Usar sealed class para definir rutas sin errores de tipeo

---

## 1. Dependencia

```toml
# gradle/libs.versions.toml
[versions]
navigation = "2.7.7"

[libraries]
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation" }
```
```kotlin
// app/build.gradle.kts
implementation(libs.androidx.navigation.compose)
```

---

## 2. Rutas con sealed class

Definir rutas como sealed class evita errores de tipeo y facilita el refactoring:

```kotlin
sealed class Pantalla(val ruta: String) {
    object Inicio   : Pantalla("inicio")
    object Lista    : Pantalla("lista")
    object Perfil   : Pantalla("perfil")

    // Pantalla con argumento obligatorio
    object Detalle  : Pantalla("detalle/{itemId}") {
        fun conId(id: Int) = "detalle/$id"   // helper para construir la URL
    }

    // Pantalla con argumento opcional
    object Busqueda : Pantalla("busqueda?q={query}") {
        fun conQuery(q: String) = "busqueda?q=$q"
    }
}
```

---

## 3. NavHost — el grafo de navegación

```kotlin
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController  = navController,
        startDestination = Pantalla.Inicio.ruta
    ) {
        // Pantalla sin argumentos
        composable(Pantalla.Inicio.ruta) {
            PantallaInicio(
                onIrALista   = { navController.navigate(Pantalla.Lista.ruta) },
                onIrAPerfil  = { navController.navigate(Pantalla.Perfil.ruta) }
            )
        }

        composable(Pantalla.Lista.ruta) {
            PantallaLista(
                onIrADetalle = { id -> navController.navigate(Pantalla.Detalle.conId(id)) },
                onVolver     = { navController.popBackStack() }
            )
        }

        // Pantalla con argumento obligatorio
        composable(
            route     = Pantalla.Detalle.ruta,
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0
            PantallaDetalle(
                itemId   = itemId,
                onVolver = { navController.popBackStack() }
            )
        }

        // Pantalla con argumento opcional (nullable)
        composable(
            route     = Pantalla.Busqueda.ruta,
            arguments = listOf(navArgument("query") {
                type     = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val query = backStackEntry.arguments?.getString("query")
            PantallaBusqueda(queryInicial = query)
        }
    }
}
```

---

## 4. Navegación — funciones esenciales

```kotlin
// Navegar a una pantalla
navController.navigate(Pantalla.Lista.ruta)

// Navegar a pantalla con argumento
navController.navigate(Pantalla.Detalle.conId(42))

// Volver a la pantalla anterior
navController.popBackStack()

// Volver a una pantalla específica del stack
navController.popBackStack(Pantalla.Inicio.ruta, inclusive = false)

// Navegar y limpiar el stack (útil para logout)
navController.navigate(Pantalla.Inicio.ruta) {
    popUpTo(0) { inclusive = true }  // elimina todo el stack
}

// Evitar duplicar pantallas (launchSingleTop)
navController.navigate(Pantalla.Perfil.ruta) {
    launchSingleTop = true   // si ya está en el stack, no crea otra instancia
}
```

---

## 5. Bottom Navigation Bar

```kotlin
// Datos para cada pestaña
data class ItemNavInferior(
    val pantalla: Pantalla,
    val etiqueta: String,
    val icono: ImageVector
)

@Composable
fun AppConBottomNav() {
    val navController = rememberNavController()

    val items = listOf(
        ItemNavInferior(Pantalla.Inicio, "Inicio", Icons.Default.Home),
        ItemNavInferior(Pantalla.Lista,  "Lista",  Icons.Default.List),
        ItemNavInferior(Pantalla.Perfil, "Perfil", Icons.Default.Person)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStack by navController.currentBackStackEntryAsState()
                val destinoActual = navBackStack?.destination

                items.forEach { item ->
                    val seleccionado = destinoActual?.hierarchy?.any {
                        it.route == item.pantalla.ruta
                    } == true

                    NavigationBarItem(
                        icon     = { Icon(item.icono, item.etiqueta) },
                        label    = { Text(item.etiqueta) },
                        selected = seleccionado,
                        onClick  = {
                            navController.navigate(item.pantalla.ruta) {
                                // Vuelve al inicio del stack sin crear múltiples instancias
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState    = true   // restaura el estado de la pestaña
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController    = navController,
            startDestination = Pantalla.Inicio.ruta,
            modifier         = Modifier.padding(paddingValues)
        ) { /* composable(...) para cada pantalla */ }
    }
}
```

---

## 6. Pasar datos entre pantallas — buenas prácticas

```kotlin
// ✅ BIEN — pasar solo el ID, cargar los datos en la pantalla de destino
navController.navigate(Pantalla.Detalle.conId(producto.id))

// En PantallaDetalle: el ViewModel carga el producto por su ID
class DetalleViewModel(id: Int, repo: ProductoRepo) : ViewModel() {
    val producto = repo.obtenerPorId(id)   // Room o API
}

// ❌ MAL — pasar objetos complejos en la URL (limitado a primitivos)
// Android no serializa objetos en rutas. Usa Room/ViewModel para datos complejos.
```

**Regla:** Solo pasa IDs o primitivos en las rutas. Los datos completos los carga el ViewModel de destino.

---

## Ejercicios

### Ejercicio 1 — Añadir pantalla de Configuración

Al grafo de navegación que ya tienes, añade:
- Pantalla `Configuracion` accesible desde el TopAppBar de cualquier pantalla (icono de ajustes)
- Ruta: `Pantalla.Configuracion : Pantalla("configuracion")`
- La pantalla de Configuración tiene un Switch (tema oscuro/claro) y un botón "Cerrar sesión"
- "Cerrar sesión" navega a Inicio limpiando todo el back stack

**Criterios:**
- [ ] El icono de ajustes aparece en el TopAppBar
- [ ] Navegar a Configuración y pulsar atrás vuelve a la pantalla anterior
- [ ] "Cerrar sesión" limpia el stack y llega a Inicio sin poder volver

---

### Ejercicio 2 — Dos argumentos en la pantalla de detalle

Modifica la pantalla de detalle para recibir:
- `itemId: Int` (obligatorio)
- `nombreItem: String` (opcional, por defecto "Sin nombre")

La pantalla muestra ambos en la TopAppBar: `"Detalle #42 — Auriculares BT"`.

**Criterios:**
- [ ] La ruta tiene dos parámetros: `detalle/{itemId}?nombre={nombreItem}`
- [ ] Al navegar sin nombre, la TopAppBar muestra "Sin nombre"
- [ ] Al navegar con nombre, lo muestra correctamente

---

### Ejercicio 3 — Bottom Nav con estado persistente

Implementa una Bottom Navigation con 3 pestañas: Inicio, Favoritos, Perfil.

**Requisito especial:** Cada pestaña tiene su propio scroll. Al volver a una pestaña, el scroll debe estar donde lo dejó.

**Pistas:**
- `restoreState = true` en el onClick del NavigationBarItem
- `saveState = true` en el `popUpTo`

**Criterios:**
- [ ] Al cambiar de pestaña y volver, el scroll se restaura
- [ ] El item seleccionado en el NavigationBar coincide con la pantalla visible
- [ ] La pestaña Favoritos tiene su propia lista de elementos (datos hardcodeados)

---

## Soluciones

### Solución 1 — Pantalla de Configuración

```kotlin
// En la sealed class Pantalla:
object Configuracion : Pantalla("configuracion")

// En el grafo:
composable(Pantalla.Configuracion.ruta) {
    PantallaConfiguracion(onVolver = { navController.popBackStack() },
        onCerrarSesion = {
            navController.navigate(Pantalla.Inicio.ruta) {
                popUpTo(0) { inclusive = true }  // elimina TODA la pila
            }
        })
}

// En el TopAppBar de cualquier pantalla:
TopAppBar(
    title = { Text("Mi App") },
    actions = {
        IconButton(onClick = { navController.navigate(Pantalla.Configuracion.ruta) }) {
            Icon(Icons.Default.Settings, "Configuración")
        }
    }
)
```

---

### Solución 2 — Dos argumentos

```kotlin
sealed class Pantalla(val ruta: String) {
    object Detalle : Pantalla("detalle/{itemId}?nombre={nombreItem}") {
        fun conDatos(id: Int, nombre: String) = "detalle/$id?nombre=$nombre"
        fun conId(id: Int) = "detalle/$id"
    }
}

// En el NavHost:
composable(
    route = Pantalla.Detalle.ruta,
    arguments = listOf(
        navArgument("itemId")     { type = NavType.IntType },
        navArgument("nombreItem") { type = NavType.StringType; nullable = true; defaultValue = "Sin nombre" }
    )
) { backStackEntry ->
    val id     = backStackEntry.arguments?.getInt("itemId") ?: 0
    val nombre = backStackEntry.arguments?.getString("nombreItem") ?: "Sin nombre"
    PantallaDetalle(itemId = id, nombreItem = nombre, onVolver = { navController.popBackStack() })
}
```

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| `IllegalArgumentException: navigation destination not found` | Ruta mal escrita o no registrada | Revisa que el string de la ruta en `navigate()` coincide exactamente con el registrado en el NavHost |
| Pantalla se recrea al volver | `launchSingleTop = false` | Añade `launchSingleTop = true` en el navigate |
| Argumento siempre null | Typo en el nombre del argumento | El nombre en `{nombre}` de la ruta debe coincidir con el `navArgument("nombre")` |
| Back stack crece infinitamente con BottomNav | No se usa `popUpTo` | Añade `popUpTo(startDestination) { saveState = true }` en el onClick |
| `paddingValues` ignorado | No se aplica al NavHost o al primer hijo del Scaffold | Aplica `Modifier.padding(paddingValues)` al NavHost |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| `rememberNavController()` | Crea y recuerda el controlador de navegación |
| `NavHost` | Define el grafo de navegación (todas las pantallas) |
| `composable(ruta)` | Registra una pantalla en el grafo |
| `navController.navigate(ruta)` | Navega a una pantalla |
| `navController.popBackStack()` | Vuelve a la pantalla anterior |
| `navArgument` | Define un argumento de navegación con tipo y valor por defecto |
| `backStackEntry.arguments` | Recupera los argumentos en la pantalla de destino |
| `launchSingleTop = true` | Evita duplicar pantallas en el stack |
| `NavigationBar` | Bottom Navigation Bar de Material 3 |

---

## Siguiente paso

→ Lección 06: [06-listas-y-rendimiento/README.md](../06-listas-y-rendimiento/README.md)
