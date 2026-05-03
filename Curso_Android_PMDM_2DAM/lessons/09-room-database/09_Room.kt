// ==============================================================
// LECCIÓN 09 — Room Database
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
// NOTA: Código de referencia para Android Studio.
//       Archivo en proyecto: app/src/main/java/com/curso/pmdm/lesson09/
//
// DEPENDENCIAS en app/build.gradle.kts:
//   implementation("androidx.room:room-runtime:2.6.1")
//   implementation("androidx.room:room-ktx:2.6.1")
//   ksp("androidx.room:room-compiler:2.6.1")   ← necesita plugin KSP
// ==============================================================

package com.curso.pmdm.lesson09

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==============================================================
//! CONCEPTO 1: Entity — la tabla de la base de datos
// ==============================================================

// ? @Entity = una tabla en SQLite.
// ? Cada campo de la data class = una columna.
// ? @PrimaryKey(autoGenerate = true) = ID que se genera solo (como AUTOINCREMENT en SQL).

@Entity(tableName = "notas")
data class Nota(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,                     // 0 para que Room asigne el ID automáticamente

    @ColumnInfo(name = "titulo")
    val titulo: String,

    @ColumnInfo(name = "contenido")
    val contenido: String,

    @ColumnInfo(name = "fecha_creacion")
    val fechaCreacion: Long = System.currentTimeMillis(),  // timestamp

    @ColumnInfo(name = "esta_fijada")
    val estaFijada: Boolean = false,

    @ColumnInfo(name = "etiqueta")
    val etiqueta: String = ""
)

// ? Ejemplo de relación entre tablas: una Categoria tiene muchas Notas

@Entity(tableName = "categorias")
data class Categoria(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val color: String = "#2196F3"
)

// ? Para notas con categoría, la Foreign Key garantiza integridad referencial
@Entity(
    tableName = "notas_con_categoria",
    foreignKeys = [
        ForeignKey(
            entity = Categoria::class,
            parentColumns = ["id"],
            childColumns = ["categoria_id"],
            onDelete = ForeignKey.CASCADE  // si se elimina la categoría, se eliminan sus notas
        )
    ],
    indices = [Index("categoria_id")]  // índice para acelerar las consultas por categoría
)
data class NotaConCategoria(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val contenido: String,
    @ColumnInfo(name = "categoria_id") val categoriaId: Int
)

// ==============================================================
//! CONCEPTO 2: DAO — las operaciones de la base de datos
// ==============================================================

// ? @Dao = Data Access Object. Define todas las operaciones sobre una tabla.
// ? Usa @Query para SQL directo, o @Insert/@Update/@Delete para operaciones simples.

@Dao
interface NotaDao {

    //! Consultas (READ)

    // ? Flow<List<Nota>> = observable: cada vez que cambia la tabla, emite la lista actualizada
    // ? Tu UI se actualiza automáticamente sin hacer polling
    @Query("SELECT * FROM notas ORDER BY fecha_creacion DESC")
    fun observarTodas(): Flow<List<Nota>>

    @Query("SELECT * FROM notas WHERE esta_fijada = 1 ORDER BY titulo ASC")
    fun observarFijadas(): Flow<List<Nota>>

    // ? Para queries puntuales (sin observación continua), usa suspend sin Flow
    @Query("SELECT * FROM notas WHERE id = :notaId")
    suspend fun obtenerPorId(notaId: Int): Nota?

    @Query("SELECT * FROM notas WHERE titulo LIKE '%' || :termino || '%' OR contenido LIKE '%' || :termino || '%'")
    fun buscar(termino: String): Flow<List<Nota>>

    @Query("SELECT COUNT(*) FROM notas")
    suspend fun contarTotal(): Int

    @Query("SELECT * FROM notas WHERE etiqueta = :etiqueta ORDER BY fecha_creacion DESC")
    fun obtenerPorEtiqueta(etiqueta: String): Flow<List<Nota>>

    //! Insertar (CREATE)

    // ? @Upsert = Insert si no existe, Update si existe (basado en el PrimaryKey)
    // ? devuelve el ID asignado por Room (Long)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(nota: Nota): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodas(notas: List<Nota>)

    // ? @Upsert disponible desde Room 2.5
    @Upsert
    suspend fun upsert(nota: Nota)

    //! Actualizar (UPDATE)

    @Update
    suspend fun actualizar(nota: Nota)

    // ? Query personalizada para actualizar solo un campo (más eficiente)
    @Query("UPDATE notas SET esta_fijada = :fijada WHERE id = :notaId")
    suspend fun toggleFijada(notaId: Int, fijada: Boolean)

    //! Eliminar (DELETE)

    @Delete
    suspend fun eliminar(nota: Nota)

    @Query("DELETE FROM notas WHERE id = :notaId")
    suspend fun eliminarPorId(notaId: Int)

    @Query("DELETE FROM notas")
    suspend fun eliminarTodas()

    //! Transacciones — operaciones atómicas

    // ? @Transaction garantiza que todas las operaciones dentro se ejecutan atómicamente
    // ? Si una falla, todas se revierten (rollback)
    @Transaction
    suspend fun moverNotas(notas: List<Nota>, nuevaEtiqueta: String) {
        notas.forEach { nota ->
            actualizar(nota.copy(etiqueta = nuevaEtiqueta))
        }
    }
}

// ==============================================================
//! CONCEPTO 3: Clase de relación (JOIN entre tablas)
// ==============================================================

// ? Para obtener datos relacionados en una sola consulta
data class NotaConNombreCategoria(
    val nota: NotaConCategoria,
    val nombreCategoria: String
)

// ? Con @Relation para relaciones más complejas:
data class CategoriaConNotas(
    @Embedded val categoria: Categoria,
    @Relation(
        parentColumn = "id",
        entityColumn = "categoria_id"
    )
    val notas: List<NotaConCategoria>
)

// ==============================================================
//! CONCEPTO 4: Database — la base de datos completa
// ==============================================================

// ? @Database lista todas las entidades (tablas) y la versión del esquema
// ? Si cambias una Entity (añades/eliminas columna), debes incrementar la versión
// ? y proporcionar una migración

@Database(
    entities = [Nota::class, Categoria::class, NotaConCategoria::class],
    version = 1,
    exportSchema = false  // ponlo en true en producción para generar esquemas
)
abstract class AppDatabase : RoomDatabase() {

    // ? Un método abstract por cada DAO
    abstract fun notaDao(): NotaDao

    companion object {
        // ? VOLATILE garantiza que el valor sea siempre el más reciente entre hilos
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // ? Singleton — solo existe una instancia de la base de datos
        fun obtenerInstancia(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    // ? fallbackToDestructiveMigration destruye y recrea la BD si hay cambio de versión
                    // * En producción NUNCA uses esto — perderías los datos del usuario
                    // * Úsalo solo en desarrollo
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instancia
                instancia
            }
        }
    }
}

// ==============================================================
//! CONCEPTO 5: Migración entre versiones (producción)
// ==============================================================

// ? Si añades una columna nueva, necesitas una migración para no perder datos:

// val MIGRATION_1_2 = object : Migration(1, 2) {
//     override fun migrate(database: SupportSQLiteDatabase) {
//         // Añade la columna nueva con valor por defecto
//         database.execSQL("ALTER TABLE notas ADD COLUMN color TEXT NOT NULL DEFAULT '#FFFFFF'")
//     }
// }

// Y en el Builder:
// .addMigrations(MIGRATION_1_2)

// ==============================================================
//! CONCEPTO 6: Repositorio con Room + Flow
// ==============================================================

class NotasRepositorio(private val dao: NotaDao) {

    // ? Flow que emite automáticamente cuando cambia la base de datos
    val todasLasNotas: Flow<List<Nota>> = dao.observarTodas()
    val notasFijadas: Flow<List<Nota>> = dao.observarFijadas()

    fun buscar(termino: String): Flow<List<Nota>> = dao.buscar(termino)

    suspend fun guardar(nota: Nota) = dao.upsert(nota)

    suspend fun eliminar(nota: Nota) = dao.eliminar(nota)

    suspend fun toggleFijada(nota: Nota) = dao.toggleFijada(nota.id, !nota.estaFijada)
}

// ==============================================================
//! CONCEPTO 7: ViewModel con Room
// ==============================================================

// class NotasViewModel(private val repositorio: NotasRepositorio) : ViewModel() {
//
//     // ? stateIn convierte el Flow de Room en StateFlow observable desde la UI
//     val notas: StateFlow<List<Nota>> = repositorio.todasLasNotas
//         .stateIn(
//             scope = viewModelScope,
//             started = SharingStarted.WhileSubscribed(5_000),
//             initialValue = emptyList()
//         )
//
//     fun guardarNota(titulo: String, contenido: String) {
//         viewModelScope.launch {
//             val nota = Nota(titulo = titulo, contenido = contenido)
//             repositorio.guardar(nota)
//         }
//     }
//
//     fun eliminarNota(nota: Nota) {
//         viewModelScope.launch { repositorio.eliminar(nota) }
//     }
// }

// ==============================================================
// TODO — Ejercicios de la lección
// ==============================================================
// TODO 1: Crea la Entity 'Contacto' con campos: id, nombre, telefono, email, favorito.
//         Define el DAO con operaciones CRUD completas y búsqueda por nombre.

// TODO 2: Conecta el DAO al ViewModel de la lección 04 (TareasViewModel)
//         para que las tareas persistan entre sesiones.

// TODO 3: Implementa la migración 1→2 que añade el campo 'prioridad' (Int)
//         a la tabla de notas con valor por defecto 0.
