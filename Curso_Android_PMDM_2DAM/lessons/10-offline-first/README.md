# Lección 10 — Offline First

> **Archivo de código:** `10_OfflineFirst.kt` — referencia para Android Studio

---

## Objetivos

- Entender el patrón offline-first y por qué mejora la UX
- Implementar Room como única fuente de verdad (Single Source of Truth)
- Diseñar el patrón Repository que abstrae red y base de datos
- Sincronizar datos de la API con Room de forma robusta
- Detectar y manejar cambios de conectividad

---

## 1. ¿Por qué offline-first?

Una app "normal" solo funciona con conexión. Una app offline-first:

| Situación | App normal | App offline-first |
|-----------|-----------|-------------------|
| Sin internet | Muestra error | Muestra datos guardados |
| Internet lento | Pantalla en blanco | Muestra cache mientras carga |
| Conexión cortada | Crash o error | Sigue funcionando |
| Primera vez sin conexión | No funciona | No funciona (sin datos en cache) |

---

## 2. Arquitectura — flujo de datos

```
API (Retrofit)
     │
     ▼  sincroniza
   Room ← fuente de verdad (SSOT)
     │
     ▼  emite Flow
ViewModel
     │
     ▼  collectAsState
  UI (Compose)
```

**Regla fundamental:** La UI NUNCA lee de la API directamente. Lee de Room. La API solo sirve para actualizar Room.

---

## 3. Modelos por capa

```kotlin
// Modelo de red — lo que devuelve la API (puede cambiar si cambia la API)
@Serializable
data class PostApi(val id: Int, val userId: Int, val title: String, val body: String)

// Modelo local — lo que guarda Room (estable, controlado por nosotros)
@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
    val ultimaActualizacion: Long = System.currentTimeMillis()
)

// Modelo de dominio — lo que usa la UI (limpio, sin anotaciones de Room/Retrofit)
data class Post(
    val id: Int,
    val title: String,
    val body: String,
    val estaDesactualizado: Boolean = false
)
```

### Mappers — convierten entre capas

```kotlin
fun PostApi.aEntity(): PostEntity = PostEntity(id, userId, title, body)
fun PostEntity.aDominio(): Post   = Post(
    id    = id,
    title = title,
    body  = body,
    estaDesactualizado = (System.currentTimeMillis() - ultimaActualizacion) > 5 * 60 * 1000
)
fun List<PostApi>.aEntities()    = map { it.aEntity() }
fun List<PostEntity>.aDominio()  = map { it.aDominio() }
```

---

## 4. Repository — abstrae la fuente de datos

```kotlin
class PostsRepository(
    private val dao: PostDao,
    private val api: PostsApi
) {
    // La UI observa este Flow — Room emite automáticamente cuando cambian los datos
    fun observarPosts(): Flow<List<Post>> = dao.observarTodos().map { it.aDominio() }

    // Sincroniza con la API — solo actualiza Room, la UI se actualiza sola por el Flow
    suspend fun sincronizar() {
        try {
            val postsDeLaApi = api.getPosts()
            dao.upsertTodos(postsDeLaApi.aEntities())
        } catch (e: Exception) {
            // Si falla la red, los datos de Room siguen siendo accesibles
            // Puedes lanzar la excepción para que el ViewModel la capture y muestre un aviso
            throw e
        }
    }
}
```

---

## 5. Estrategias de cache

### Cache-first (recomendada para datos que cambian poco)

```kotlin
fun observarPosts(): Flow<List<Post>> = dao.observarTodos()
    .map { it.aDominio() }
    .onStart {
        // Antes de emitir el primer valor de Room, verifica si el cache está fresco
        val ultimaSync = dao.tiempoUltimaSync()
        val cacheExpirado = ultimaSync == null ||
            (System.currentTimeMillis() - ultimaSync) > CACHE_DURACION_MS
        if (cacheExpirado) sincronizar()
    }
```

### Network-first (para datos que cambian frecuentemente)

```kotlin
suspend fun obtenerPosts(): List<Post> {
    return try {
        val remoto = api.getPosts()
        dao.upsertTodos(remoto.aEntities())
        dao.obtenerTodos().aDominio()  // devuelve los datos recién guardados
    } catch (e: Exception) {
        dao.obtenerTodos().aDominio()  // fallback: datos del cache
    }
}
```

---

## 6. Detección de conectividad

```kotlin
class ConectividadManager(private val context: Context) {

    fun hayConexion(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val red = cm.activeNetwork ?: return false
        val cap = cm.getNetworkCapabilities(red) ?: return false
        return cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
               cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    // Flow que emite true/false cuando cambia la conectividad
    fun observarConectividad(): Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network)  { trySend(true) }
            override fun onLost(network: Network)       { trySend(false) }
        }
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        cm.registerDefaultNetworkCallback(callback)
        trySend(hayConexion())   // emite el estado actual inmediatamente
        awaitClose { cm.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()
}
```

---

## 7. ViewModel con offline-first completo

```kotlin
data class PostsOfflineUiState(
    val posts: List<Post>       = emptyList(),
    val cargando: Boolean       = false,
    val sincronizando: Boolean  = false,
    val error: String?          = null,
    val hayConexion: Boolean    = true
) {
    val mostrarBannerSinConexion: Boolean get() = !hayConexion && posts.isNotEmpty()
    val mostrarDatosCaducados:    Boolean get() = posts.any { it.estaDesactualizado }
}

class PostsOfflineViewModel(
    private val repositorio: PostsRepository,
    private val conectividad: ConectividadManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(PostsOfflineUiState())
    val uiState: StateFlow<PostsOfflineUiState> = _uiState.asStateFlow()

    init {
        observarPosts()
        observarConectividad()
        sincronizar()
    }

    private fun observarPosts() {
        viewModelScope.launch {
            repositorio.observarPosts().collect { posts ->
                _uiState.update { it.copy(posts = posts) }
            }
        }
    }

    private fun observarConectividad() {
        viewModelScope.launch {
            conectividad.observarConectividad().collect { hayConexion ->
                _uiState.update { it.copy(hayConexion = hayConexion) }
                if (hayConexion) sincronizar()  // sincroniza al recuperar conexión
            }
        }
    }

    fun sincronizar() {
        viewModelScope.launch {
            _uiState.update { it.copy(sincronizando = true, error = null) }
            try {
                repositorio.sincronizar()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "No se pudo sincronizar: sin conexión") }
            } finally {
                _uiState.update { it.copy(sincronizando = false) }
            }
        }
    }
}
```

---

## Ejercicios

### Ejercicio 1 — App de noticias offline-first

Crea una app de noticias que funcione sin conexión.

**API de práctica:** `https://jsonplaceholder.typicode.com/posts` (simula noticias)

**Requisitos:**
- Primera carga: descarga y guarda en Room
- Siguientes cargas: muestra Room inmediatamente, sincroniza en segundo plano
- Banner "Sin conexión — mostrando datos guardados" cuando no hay internet
- Badge "Actualizado hace Xm" en la cabecera
- Pull-to-refresh que fuerza sincronización

**Criterios:**
- [ ] Funciona sin conexión si ya se cargó una vez
- [ ] El banner aparece cuando no hay internet
- [ ] Pull-to-refresh funciona (spinner durante la sincronización)
- [ ] El timestamp se actualiza tras sincronizar

---

### Ejercicio 2 — Favoritos offline

Añade la funcionalidad de marcar noticias como favoritas, que funcione offline.

**Requisitos:**
- Botón de corazón en cada noticia
- El estado de favorito se guarda en Room (campo `esFavorito: Boolean`)
- Pestaña "Favoritos" que muestra solo los marcados
- Los favoritos persisten entre sesiones y sin conexión

**Criterios:**
- [ ] Marcar/desmarcar funciona sin internet
- [ ] Los favoritos persisten al cerrar y reabrir la app
- [ ] La pestaña de Favoritos muestra los correctos

---

### Ejercicio 3 — Resolución de conflictos

Simula un conflicto: el usuario edita un título localmente mientras no hay conexión. Al recuperar la conexión, decide si sobreescribir con la versión remota o mantener la local.

**Estrategia:**
- Si `ultimaActualizacion` local > `ultimaActualizacion` remota → mantén la local
- Si remota > local → usa la remota
- Muestra un badge "Editado localmente" en los posts modificados offline

**Criterios:**
- [ ] La resolución de conflictos es correcta
- [ ] El badge aparece en los posts editados offline
- [ ] Al sincronizar, el conflicto se resuelve automáticamente

---

## Soluciones

### Solución 1 — Banner de conectividad

```kotlin
@Composable
fun PantallaNoticias(vm: PostsOfflineViewModel = viewModel()) {
    val estado by vm.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Banner de sin conexión
        AnimatedVisibility(visible = estado.mostrarBannerSinConexion) {
            Surface(color = MaterialTheme.colorScheme.errorContainer) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.WifiOff, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sin conexión — datos guardados", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Pull-to-refresh
        // PullToRefreshBox(isRefreshing = estado.sincronizando, onRefresh = vm::sincronizar) {
        //     ListaNoticias(estado.posts)
        // }
    }
}
```

---

### Solución 2 — Toggle favorito en ViewModel

```kotlin
fun toggleFavorito(post: Post) {
    viewModelScope.launch {
        dao.setFavorito(post.id, !post.esFavorito)
        // No hace falta actualizar el estado — Room emite la lista actualizada automáticamente
    }
}
```

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| Datos se pierden al rotar | Cargando datos en `remember` de la UI | Usa ViewModel + `stateIn` |
| API se llama en cada composición | `LaunchedEffect` sin key correcto | Usa `LaunchedEffect(Unit)` para llamar solo una vez, o `init` del ViewModel |
| Los datos nunca se actualizan | No se llama a `sincronizar()` | Llama en el `init` del ViewModel y al recuperar conexión |
| Crash al volver de segundo plano | NetworkCallback no se desregistra | Usa `callbackFlow` con `awaitClose { unregisterNetworkCallback }` |
| Datos duplicados tras sincronizar | `@Insert` en lugar de `@Upsert` | Usa `@Upsert` para insertar o actualizar según el ID |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| Single Source of Truth | Room es siempre la fuente de datos para la UI |
| Patrón Repository | Abstrae si los datos vienen de red o base de datos |
| Mappers | Separan el modelo de red, local y de dominio |
| `@Upsert` | Inserta si no existe, actualiza si existe |
| `callbackFlow` | Convierte callbacks de conectividad en un Flow |
| Cache-first | Muestra datos locales inmediatamente, sincroniza en segundo plano |
| Network-first | Intenta la red primero, fallback al cache si falla |

---

## Siguiente paso

→ Lección 11: [11-testing/README.md](../11-testing/README.md)
