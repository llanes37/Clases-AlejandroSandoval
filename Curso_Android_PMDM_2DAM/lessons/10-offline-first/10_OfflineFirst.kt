// ==============================================================
// LECCIÓN 10 — Offline First
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Código de referencia para Android Studio.
//       Archivo en proyecto: app/src/main/java/com/curso/pmdm/lesson10/
// ==============================================================

package com.curso.pmdm.lesson10

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

// ==============================================================
//! CONCEPTO 1: Arquitectura Offline-First
// ==============================================================

// ? Offline-first = la app siempre lee de la base de datos local (Room).
// ? La red solo sirve para REFRESCAR los datos locales.
//
// ? Flujo de datos:
//   API (Retrofit) → Repository → Room (fuente de verdad) → ViewModel → UI
//
// ? La UI nunca habla directamente con la API.
// ? Room es la Single Source of Truth (SSOT).

// ==============================================================
//! CONCEPTO 2: Modelos de datos
// ==============================================================

// ? Modelo de red (lo que devuelve la API)
@Serializable
data class PostApi(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)

// ? Modelo local (lo que guarda Room)
// @Entity(tableName = "posts")
data class PostEntity(
    // @PrimaryKey
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
    val ultimaActualizacion: Long = System.currentTimeMillis()
)

// ? Modelo de dominio (lo que usa la UI — limpio, sin anotaciones de Room/Retrofit)
data class Post(
    val id: Int,
    val title: String,
    val body: String,
    val estaDesactualizado: Boolean = false
)

// ==============================================================
//! CONCEPTO 3: Mappers — convierten entre modelos
// ==============================================================

// ? Los mappers son funciones puras que convierten entre capas.
// ? Mantienen cada capa independiente (API puede cambiar sin afectar a la UI).

fun PostApi.aEntity(): PostEntity = PostEntity(
    id = id,
    userId = userId,
    title = title,
    body = body
)

fun PostEntity.aDominio(): Post = Post(
    id = id,
    title = title,
    body = body,
    estaDesactualizado = (System.currentTimeMillis() - ultimaActualizacion) > 5 * 60 * 1000  // > 5 min
)

fun List<PostApi>.aEntities(): List<PostEntity> = map { it.aEntity() }
fun List<PostEntity>.aDominio(): List<Post> = map { it.aDominio() }

// ==============================================================
//! CONCEPTO 4: Repository — implementa offline-first
// ==============================================================

// ? Interface del repositorio — el ViewModel no sabe si los datos vienen de red o local
interface PostsRepository {
    fun observarPosts(): Flow<List<Post>>
    suspend fun sincronizar()
}

// ? Implementación con Room + Retrofit
class PostsRepositoryImpl(
    private val postDao: PostDao,           // acceso a la base de datos local
    private val api: PostsApi,              // acceso a la API remota
    private val conectividadManager: ConectividadManager
) : PostsRepository {

    // ? La UI observa este Flow — Room emite actualizaciones automáticamente
    override fun observarPosts(): Flow<List<Post>> {
        return postDao.observarTodos().map { entities ->
            entities.aDominio()
        }
    }

    // ? Sincroniza los datos de la API con Room
    // ? Se llama al iniciar la pantalla y en pull-to-refresh
    override suspend fun sincronizar() {
        if (!conectividadManager.hayConexion()) return  // no intentar si no hay red

        try {
            val postsDeLaApi = api.getPosts()
            // ? Upsert: inserta si no existe, actualiza si existe
            postDao.upsertTodos(postsDeLaApi.aEntities())
        } catch (e: Exception) {
            // ? Si falla la red, no pasa nada — Room tiene los datos de antes
            // ? Puedes emitir un evento de "sin conexión" si quieres avisar al usuario
        }
    }
}

// ==============================================================
//! CONCEPTO 5: Estrategia cache-first con freshness check
// ==============================================================

// ? Esta estrategia decide cuándo refrescar los datos de la red:
// ? - Si los datos son "frescos" (< 5 min), usa el cache directamente
// ? - Si están "caducados" (> 5 min), sincroniza con la API

// class PostsRepositoryCacheFirst(
//     private val postDao: PostDao,
//     private val api: PostsApi
// ) : PostsRepository {
//
//     private val CACHE_DURACION_MS = 5 * 60 * 1000L  // 5 minutos
//
//     override fun observarPosts(): Flow<List<Post>> = postDao.observarTodos()
//         .map { it.aDominio() }
//         .onStart {
//             val tiempoUltimaSync = postDao.tiempoUltimaSync()
//             val cacheExpirado = tiempoUltimaSync == null ||
//                 (System.currentTimeMillis() - tiempoUltimaSync) > CACHE_DURACION_MS
//             if (cacheExpirado) sincronizar()
//         }
//
//     override suspend fun sincronizar() {
//         val posts = api.getPosts()
//         postDao.upsertTodos(posts.aEntities())
//     }
// }

// ==============================================================
//! CONCEPTO 6: Detección de conectividad
// ==============================================================

class ConectividadManager(private val context: Context) {

    fun hayConexion(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val red = cm.activeNetwork ?: return false
        val capacidades = cm.getNetworkCapabilities(red) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
               capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    // ? Flow que emite true/false cuando cambia la conectividad
    fun observarConectividad(): Flow<Boolean> = flow {
        // En un proyecto real usarías NetworkCallback para observar cambios
        while (true) {
            emit(hayConexion())
            kotlinx.coroutines.delay(5_000)  // comprueba cada 5 segundos
        }
    }.distinctUntilChanged()
}

// ==============================================================
//! CONCEPTO 7: UiState con indicadores de conectividad
// ==============================================================

data class PostsOfflineUiState(
    val posts: List<Post> = emptyList(),
    val cargando: Boolean = false,
    val sincronizando: Boolean = false,
    val error: String? = null,
    val hayConexion: Boolean = true
) {
    val mostrarBannerSinConexion: Boolean get() = !hayConexion
    val mostrarDatosCaducados: Boolean get() = posts.any { it.estaDesactualizado }
    val estaVacio: Boolean get() = !cargando && posts.isEmpty()
}

// ==============================================================
//! CONCEPTO 8: ViewModel offline-first
// ==============================================================

class PostsOfflineViewModel(
    private val repositorio: PostsRepository,
    private val conectividad: ConectividadManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostsOfflineUiState())
    val uiState: StateFlow<PostsOfflineUiState> = _uiState.asStateFlow()

    init {
        observarPosts()
        observarConectividad()
        sincronizar()  // intenta sincronizar al arrancar
    }

    private fun observarPosts() {
        viewModelScope.launch {
            // ? Room emite actualizaciones automáticamente — la UI siempre está al día
            repositorio.observarPosts().collect { posts ->
                _uiState.update { it.copy(posts = posts, cargando = false) }
            }
        }
    }

    private fun observarConectividad() {
        viewModelScope.launch {
            conectividad.observarConectividad().collect { hayConexion ->
                _uiState.update { it.copy(hayConexion = hayConexion) }
                if (hayConexion) sincronizar()  // sincroniza cuando recupera conexión
            }
        }
    }

    fun sincronizar() {
        viewModelScope.launch {
            _uiState.update { it.copy(sincronizando = true, error = null) }
            try {
                repositorio.sincronizar()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "No se pudo sincronizar") }
            } finally {
                _uiState.update { it.copy(sincronizando = false) }
            }
        }
    }
}

// ==============================================================
// Interfaces de DAO y API (stubs para compilación)
// ==============================================================

interface PostDao {
    fun observarTodos(): Flow<List<PostEntity>>
    suspend fun upsertTodos(posts: List<PostEntity>)
    suspend fun tiempoUltimaSync(): Long?
}

interface PostsApi {
    suspend fun getPosts(): List<PostApi>
}

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Implementa la estrategia "network-first": intenta cargar de la API
//         primero y, si falla, usa el cache de Room. Muestra un badge "Datos en caché"
//         si la app está usando datos locales.

// TODO 2: Añade la funcionalidad de "marcar como favorito" que funcione offline.
//         El favorito se guarda en Room y se sincroniza cuando hay conexión.

// TODO 3: Implementa pull-to-refresh en la UI conectado a ViewModel::sincronizar.
//         Muestra un banner en la parte superior cuando no hay conexión.
