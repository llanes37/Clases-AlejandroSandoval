// ==============================================================
// LECCIÓN 07 — API con Retrofit
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Código de referencia para Android Studio.
//       Archivo en proyecto: app/src/main/java/com/curso/pmdm/lesson07/
//
// DEPENDENCIAS NECESARIAS en app/build.gradle.kts:
//   implementation("com.squareup.retrofit2:retrofit:2.9.0")
//   implementation("com.squareup.retrofit2:converter-kotlinx-serialization:2.9.0")
//   implementation("com.squareup.okhttp3:okhttp:4.12.0")
//   implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
//   implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
//
// PERMISOS en AndroidManifest.xml:
//   <uses-permission android:name="android.permission.INTERNET" />
// ==============================================================

package com.curso.pmdm.lesson07

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.*
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import java.io.IOException
import java.util.concurrent.TimeUnit

// ==============================================================
//! CONCEPTO 1: Modelos de datos con kotlinx.serialization
// ==============================================================

// ? @Serializable permite convertir el objeto a/desde JSON automáticamente
// ? @SerialName mapea el campo con el nombre del JSON (si son diferentes)

@Serializable
data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)

@Serializable
data class Usuario(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val website: String
)

@Serializable
data class NuevoPost(
    val title: String,
    val body: String,
    @SerialName("userId") val usuarioId: Int
)

@Serializable
data class Comentario(
    val id: Int,
    val postId: Int,
    val name: String,
    val email: String,
    val body: String
)

// ==============================================================
//! CONCEPTO 2: Interface de Retrofit — define los endpoints
// ==============================================================

// ? Cada función es un endpoint de la API
// ? Las anotaciones (@GET, @POST, etc.) definen el método HTTP y la ruta

interface JsonPlaceholderApi {

    // ? @GET para obtener datos
    @GET("posts")
    suspend fun getPosts(): Response<List<Post>>

    // ? {id} es un parámetro de ruta (Path Parameter)
    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): Response<Post>

    // ? @Query añade parámetros a la URL: /posts?userId=1
    @GET("posts")
    suspend fun getPostsDeUsuario(@Query("userId") usuarioId: Int): Response<List<Post>>

    // ? @POST para crear datos — @Body es el cuerpo JSON
    @POST("posts")
    suspend fun crearPost(@Body nuevoPost: NuevoPost): Response<Post>

    // ? @PUT para reemplazar completamente un recurso
    @PUT("posts/{id}")
    suspend fun actualizarPost(@Path("id") id: Int, @Body post: Post): Response<Post>

    // ? @DELETE para eliminar
    @DELETE("posts/{id}")
    suspend fun eliminarPost(@Path("id") id: Int): Response<Unit>

    @GET("users")
    suspend fun getUsuarios(): Response<List<Usuario>>

    @GET("posts/{postId}/comments")
    suspend fun getComentarios(@Path("postId") postId: Int): Response<List<Comentario>>

    // ? @Header añade un header personalizado a la petición
    @GET("posts")
    suspend fun getPostsConAuth(
        @Header("Authorization") token: String
    ): Response<List<Post>>
}

// ==============================================================
//! CONCEPTO 3: Cliente HTTP — OkHttp + Retrofit configurados
// ==============================================================

object RetrofitClient {

    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    // ? Configuración de JSON: ignora campos desconocidos, no falla si faltan algunos
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    // ? Interceptor de logging — muestra en Logcat todas las peticiones y respuestas
    // * Solo actívalo en debug — en release expone datos sensibles
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // ? Interceptor de autenticación — añade token a todas las peticiones
    // ? En un proyecto real el token vendría del repositorio de usuario
    private fun authInterceptor(token: String) = okhttp3.Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Accept", "application/json")
            .build()
        chain.proceed(request)
    }

    // ? OkHttp — el cliente HTTP real que usa Retrofit por debajo
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        // .addInterceptor(authInterceptor("mi-token"))  // descomentar si hay autenticación
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    // ? Retrofit — el wrapper que convierte las interfaces en llamadas HTTP reales
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    // ? La instancia de la API — es un singleton, se crea una sola vez
    val api: JsonPlaceholderApi = retrofit.create(JsonPlaceholderApi::class.java)
}

// ==============================================================
//! CONCEPTO 4: NetworkResult — wrapper para manejo de errores
// ==============================================================

// ? Encapsula los tres posibles resultados de cualquier llamada a red:
// ? Éxito con datos, Error HTTP (4xx, 5xx), Excepción (sin conexión, timeout)

sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val code: Int, val message: String) : NetworkResult<Nothing>()
    data class Exception(val e: Throwable, val message: String) : NetworkResult<Nothing>()
}

// ? safeApiCall — wrapper que captura todos los errores posibles
// ? Úsalo en cada llamada a la API en el repositorio
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): NetworkResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                NetworkResult.Success(body)
            } else {
                NetworkResult.Error(response.code(), "Respuesta vacía del servidor")
            }
        } else {
            val errorMessage = when (response.code()) {
                400 -> "Solicitud incorrecta"
                401 -> "No autorizado — revisa el token"
                403 -> "Acceso prohibido"
                404 -> "Recurso no encontrado"
                500 -> "Error interno del servidor"
                503 -> "Servicio no disponible"
                else -> "Error HTTP ${response.code()}"
            }
            NetworkResult.Error(response.code(), errorMessage)
        }
    } catch (e: IOException) {
        // IOException = sin conexión, timeout, DNS error
        NetworkResult.Exception(e, "Sin conexión a Internet o timeout")
    } catch (e: Exception) {
        // Cualquier otro error (serialización, etc.)
        NetworkResult.Exception(e, "Error inesperado: ${e.localizedMessage}")
    }
}

// ==============================================================
//! CONCEPTO 5: Repositorio — usa safeApiCall
// ==============================================================

class PostsRepositorio {

    private val api = RetrofitClient.api

    suspend fun obtenerPosts(): NetworkResult<List<Post>> {
        return safeApiCall { api.getPosts() }
    }

    suspend fun obtenerPost(id: Int): NetworkResult<Post> {
        return safeApiCall { api.getPost(id) }
    }

    suspend fun crearPost(titulo: String, cuerpo: String, usuarioId: Int): NetworkResult<Post> {
        val nuevoPost = NuevoPost(titulo, cuerpo, usuarioId)
        return safeApiCall { api.crearPost(nuevoPost) }
    }

    suspend fun eliminarPost(id: Int): NetworkResult<Unit> {
        return safeApiCall { api.eliminarPost(id) }
    }
}

// ==============================================================
//! CONCEPTO 6: ViewModel con Retrofit
// ==============================================================

// ? El ViewModel usa el repositorio y maneja los estados de la UI

// class PostsViewModel(
//     private val repositorio: PostsRepositorio = PostsRepositorio()
// ) : ViewModel() {
//
//     private val _uiState = MutableStateFlow<PostsUiState>(PostsUiState.Cargando)
//     val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()
//
//     init { cargarPosts() }
//
//     fun cargarPosts() {
//         viewModelScope.launch {
//             _uiState.value = PostsUiState.Cargando
//             when (val resultado = repositorio.obtenerPosts()) {
//                 is NetworkResult.Success -> {
//                     val posts = resultado.data
//                     _uiState.value = if (posts.isEmpty()) PostsUiState.Vacio
//                                      else PostsUiState.Exito(posts)
//                 }
//                 is NetworkResult.Error -> {
//                     _uiState.value = PostsUiState.Error(resultado.message)
//                 }
//                 is NetworkResult.Exception -> {
//                     _uiState.value = PostsUiState.Error(resultado.message)
//                 }
//             }
//         }
//     }
// }

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Crea un ViewModel 'PostsViewModel' que:
//         - Cargue la lista de posts al iniciar
//         - Exponga un UiState con Loading/Success/Error/Empty
//         - Tenga una función 'recargar()' que el usuario pueda llamar

// TODO 2: Crea la UI para mostrar la lista de posts.
//         Cada post muestra título, extracto del cuerpo y botón de detalle.

// TODO 3: Implementa la pantalla de detalle de un post.
//         Llama a getPost(id) al entrar y muestra también los comentarios.

// TODO 4: Añade un campo de búsqueda que filtre posts por título en el cliente
//         (sin hacer otra llamada a la API).
