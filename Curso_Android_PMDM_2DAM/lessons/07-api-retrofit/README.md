# Lección 07 — API con Retrofit

> **Archivo de código:** `07_Retrofit.kt` — referencia para Android Studio
> **API de práctica:** [jsonplaceholder.typicode.com](https://jsonplaceholder.typicode.com) — gratuita, sin registro

---

## Objetivos

- Configurar Retrofit con OkHttp y kotlinx.serialization
- Definir interfaces de API con anotaciones HTTP
- Serializar y deserializar JSON correctamente
- Añadir interceptores de logging y autenticación
- Manejar todos los tipos de error de red con un wrapper reutilizable

---

## 1. Dependencias

```toml
# gradle/libs.versions.toml
[versions]
retrofit  = "2.9.0"
okhttp    = "4.12.0"
kotlinxSerialization = "1.6.3"

[libraries]
retrofit                  = { group = "com.squareup.retrofit2", name = "retrofit",                            version.ref = "retrofit" }
retrofit-converter-kotlinx = { group = "com.squareup.retrofit2", name = "converter-kotlinx-serialization",  version.ref = "retrofit" }
okhttp                    = { group = "com.squareup.okhttp3",    name = "okhttp",                            version.ref = "okhttp" }
okhttp-logging            = { group = "com.squareup.okhttp3",    name = "logging-interceptor",               version.ref = "okhttp" }
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json",        version.ref = "kotlinxSerialization" }
```

```kotlin
// app/build.gradle.kts
plugins {
    alias(libs.plugins.kotlin.serialization)  // ← necesario para @Serializable
}
dependencies {
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
}
```

```xml
<!-- AndroidManifest.xml — necesario para acceder a internet -->
<uses-permission android:name="android.permission.INTERNET" />
```

---

## 2. Modelos de datos con @Serializable

```kotlin
// @Serializable permite convertir automáticamente a/desde JSON
@Serializable
data class Post(
    val id:     Int,
    val userId: Int,
    val title:  String,
    val body:   String
)

// @SerialName mapea el nombre del campo con el del JSON
@Serializable
data class Usuario(
    val id:   Int,
    val name: String,
    val email: String,
    @SerialName("phone") val telefono: String,  // JSON: "phone", Kotlin: "telefono"
    val website: String
)

// Para crear un Post nuevo (no necesita id — lo asigna el servidor)
@Serializable
data class NuevoPost(
    val title:  String,
    val body:   String,
    @SerialName("userId") val usuarioId: Int
)
```

---

## 3. Interface de API — los endpoints

```kotlin
interface JsonPlaceholderApi {

    // GET simple — lista de recursos
    @GET("posts")
    suspend fun getPosts(): Response<List<Post>>

    // GET con parámetro de ruta: /posts/42
    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): Response<Post>

    // GET con query parameter: /posts?userId=1
    @GET("posts")
    suspend fun getPostsDeUsuario(@Query("userId") userId: Int): Response<List<Post>>

    // POST — enviar datos al servidor
    @POST("posts")
    suspend fun crearPost(@Body nuevoPost: NuevoPost): Response<Post>

    // PUT — actualizar completamente un recurso
    @PUT("posts/{id}")
    suspend fun actualizarPost(@Path("id") id: Int, @Body post: Post): Response<Post>

    // DELETE — eliminar un recurso
    @DELETE("posts/{id}")
    suspend fun eliminarPost(@Path("id") id: Int): Response<Unit>

    // Con header de autorización
    @GET("posts")
    suspend fun getPostsAutenticados(
        @Header("Authorization") token: String
    ): Response<List<Post>>
}
```

---

## 4. RetrofitClient — singleton con OkHttp

```kotlin
object RetrofitClient {

    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    // Configuración de JSON — ignora campos desconocidos para mayor compatibilidad
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient         = true
    }

    // Logging — muestra en Logcat los headers, body y tiempos de cada petición
    // Solo en debug — en release expone datos sensibles
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val api: JsonPlaceholderApi = retrofit.create(JsonPlaceholderApi::class.java)
}
```

---

## 5. NetworkResult — wrapper de errores

```kotlin
// Encapsula los tres resultados posibles de cualquier llamada a red
sealed class NetworkResult<out T> {
    data class Success<T>(val data: T)               : NetworkResult<T>()
    data class Error(val code: Int, val message: String) : NetworkResult<Nothing>()
    data class Exception(val e: Throwable, val message: String) : NetworkResult<Nothing>()
}

// safeApiCall — wrapper reutilizable que captura todos los errores
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): NetworkResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) NetworkResult.Success(body)
            else NetworkResult.Error(response.code(), "Respuesta vacía del servidor")
        } else {
            val mensaje = when (response.code()) {
                400 -> "Solicitud incorrecta"
                401 -> "No autorizado"
                403 -> "Acceso prohibido"
                404 -> "Recurso no encontrado"
                500 -> "Error interno del servidor"
                503 -> "Servicio no disponible"
                else -> "Error HTTP ${response.code()}"
            }
            NetworkResult.Error(response.code(), mensaje)
        }
    } catch (e: IOException) {
        // Sin conexión, timeout, DNS error
        NetworkResult.Exception(e, "Sin conexión a Internet")
    } catch (e: Exception) {
        // Error de serialización u otro inesperado
        NetworkResult.Exception(e, "Error inesperado: ${e.localizedMessage}")
    }
}
```

---

## 6. Repositorio y ViewModel

```kotlin
class PostsRepositorio {
    private val api = RetrofitClient.api

    suspend fun obtenerPosts(): NetworkResult<List<Post>> = safeApiCall { api.getPosts() }
    suspend fun obtenerPost(id: Int): NetworkResult<Post> = safeApiCall { api.getPost(id) }
    suspend fun crearPost(titulo: String, cuerpo: String, userId: Int): NetworkResult<Post> =
        safeApiCall { api.crearPost(NuevoPost(titulo, cuerpo, userId)) }
}

sealed class PostsUiState {
    object Cargando : PostsUiState()
    data class Exito(val posts: List<Post>) : PostsUiState()
    data class Error(val mensaje: String) : PostsUiState()
    object Vacio : PostsUiState()
}

class PostsViewModel(private val repositorio: PostsRepositorio = PostsRepositorio()) : ViewModel() {
    private val _uiState = MutableStateFlow<PostsUiState>(PostsUiState.Cargando)
    val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()

    init { cargarPosts() }

    fun cargarPosts() {
        viewModelScope.launch {
            _uiState.value = PostsUiState.Cargando
            _uiState.value = when (val resultado = repositorio.obtenerPosts()) {
                is NetworkResult.Success   -> {
                    if (resultado.data.isEmpty()) PostsUiState.Vacio
                    else PostsUiState.Exito(resultado.data)
                }
                is NetworkResult.Error     -> PostsUiState.Error(resultado.message)
                is NetworkResult.Exception -> PostsUiState.Error(resultado.message)
            }
        }
    }
}
```

---

## Ejercicios

### Ejercicio 1 — Lista de posts con búsqueda

Crea una pantalla que muestre los posts de JSONPlaceholder con búsqueda local.

**Endpoint:** `GET https://jsonplaceholder.typicode.com/posts`

**Requisitos:**
- Lista con título y extracto del body (primeros 80 caracteres + "...")
- Campo de búsqueda que filtra por título en tiempo real (sin nueva llamada a la API)
- Al pulsar un post → navega a la pantalla de detalle
- Estados: Loading / Lista / Error con botón "Reintentar" / Vacío (si búsqueda sin resultados)

**Criterios:**
- [ ] La lista se carga al iniciar
- [ ] El spinner aparece durante la carga
- [ ] La búsqueda filtra correctamente y no hace nuevas llamadas a la API
- [ ] El error muestra un mensaje descriptivo y el botón "Reintentar" funciona

---

### Ejercicio 2 — Detalle de post con comentarios

Pantalla de detalle que carga el post y sus comentarios en paralelo.

**Endpoints:**
- `GET /posts/{id}` — datos del post
- `GET /posts/{id}/comments` — comentarios del post

**Requisitos:**
- Muestra: título completo, body, número de comentarios
- Lista de comentarios debajo: nombre del autor y body (truncado a 100 caracteres)
- Carga ambos en paralelo con `async` / `awaitAll`
- Si falla uno de los dos, muestra lo que pudo cargar y un aviso del fallo

**Criterios:**
- [ ] Ambas llamadas se hacen en paralelo (no secuencialmente)
- [ ] Si falla los comentarios, el post sigue mostrándose
- [ ] El número de comentarios se muestra correctamente

---

### Ejercicio 3 — Crear post con formulario

Añade la funcionalidad de crear un nuevo post.

**Endpoint:** `POST /posts` con body `{ title, body, userId: 1 }`

**Requisitos:**
- Pantalla con dos campos: título y contenido
- Botón "Publicar" deshabilitado si algún campo está vacío
- Spinner durante el envío
- Al publicar: navega atrás y muestra Snackbar "Post publicado correctamente"
- Si falla: muestra Snackbar con el mensaje de error

**Criterios:**
- [ ] El POST se realiza correctamente (JSONPlaceholder devuelve `id: 101`)
- [ ] El botón se deshabilita durante el envío (evita doble envío)
- [ ] La navegación y el Snackbar funcionan correctamente

---

## Soluciones

### Solución 1 — Filtrado local en ViewModel

```kotlin
data class PostsUiStateConBusqueda(
    val posts: List<Post>   = emptyList(),
    val cargando: Boolean   = false,
    val error: String?      = null,
    val busqueda: String    = ""
) {
    val postsFiltrados: List<Post> get() = if (busqueda.isEmpty()) posts
        else posts.filter { it.title.contains(busqueda, ignoreCase = true) }
    val estaVacio: Boolean get() = !cargando && error == null && postsFiltrados.isEmpty()
}

fun setBusqueda(texto: String) {
    _uiState.update { it.copy(busqueda = texto) }
    // No hace llamada a la API — filtra la lista ya cargada
}
```

---

### Solución 2 — Carga en paralelo con async

```kotlin
fun cargarDetalle(postId: Int) {
    viewModelScope.launch {
        _uiState.value = DetalleUiState.Cargando
        try {
            // async lanza las dos coroutines a la vez
            val postDeferred        = async { repositorio.obtenerPost(postId) }
            val comentariosDeferred = async { repositorio.obtenerComentarios(postId) }

            val postResultado        = postDeferred.await()
            val comentariosResultado = comentariosDeferred.await()

            val post        = (postResultado as? NetworkResult.Success)?.data
            val comentarios = (comentariosResultado as? NetworkResult.Success)?.data ?: emptyList()

            if (post != null) {
                _uiState.value = DetalleUiState.Exito(post, comentarios)
            } else {
                _uiState.value = DetalleUiState.Error("No se pudo cargar el post")
            }
        } catch (e: Exception) {
            _uiState.value = DetalleUiState.Error("Error inesperado")
        }
    }
}
```

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| `CLEARTEXT communication not permitted` | Android 9+ bloquea HTTP sin TLS | Usa siempre HTTPS o añade `android:usesCleartextTraffic="true"` en el Manifest |
| `Expected BEGIN_ARRAY but was BEGIN_OBJECT` | El JSON es un objeto, no una array | Ajusta el modelo de datos al tipo real de la respuesta |
| `MissingKotlinParameterException` | Campo `non-null` pero ausente en el JSON | Añade `ignoreUnknownKeys = true` al Json builder y pon valor por defecto |
| Llamada desde el hilo principal | Retrofit bloquea si se llama sin coroutine | Usa siempre `suspend fun` en la interface y llama desde `viewModelScope` |
| La lista no se actualiza | `Response<List<T>>` devuelve null en body | Usa `response.body() ?: emptyList()` |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| `@Serializable` | Marca clases que se pueden convertir a/desde JSON |
| `@SerialName` | Mapea nombre del campo Kotlin con el nombre JSON |
| `@GET / @POST / @PUT / @DELETE` | Define el método HTTP del endpoint |
| `@Path` | Parámetro de ruta: `/posts/{id}` |
| `@Query` | Parámetro de URL: `/posts?userId=1` |
| `@Body` | Cuerpo de la petición POST/PUT |
| `OkHttpClient` | Cliente HTTP con interceptores, timeouts |
| `safeApiCall` | Wrapper que captura todos los tipos de error de red |
| `NetworkResult` | Sealed class con Success, Error, Exception |

---

## Siguiente paso

→ Lección 08: [08-coroutines-flow/README.md](../08-coroutines-flow/README.md)
