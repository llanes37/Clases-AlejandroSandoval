# Lección 09 — Room Database

> **Archivo de código:** `09_Room.kt` — referencia para Android Studio

---

## Objetivos

- Configurar Room en un proyecto Android
- Definir entidades (tablas) con anotaciones
- Crear DAOs con operaciones CRUD y queries SQL
- Observar cambios en tiempo real con `Flow<List<T>>`
- Gestionar migraciones de esquema entre versiones
- Integrar Room con el patrón MVVM

---

## 1. Dependencias

```toml
# gradle/libs.versions.toml
[versions]
room = "2.6.1"
ksp  = "1.9.22-1.0.17"

[libraries]
androidx-room-runtime  = { group = "androidx.room", name = "room-runtime",  version.ref = "room" }
androidx-room-ktx      = { group = "androidx.room", name = "room-ktx",      version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler",  version.ref = "room" }

[plugins]
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

```kotlin
// app/build.gradle.kts
plugins {
    alias(libs.plugins.ksp)   // ← necesario para generar código de Room
}
dependencies {
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)   // genera el código en tiempo de compilación
}
```

---

## 2. Entity — la tabla de la base de datos

```kotlin
// @Entity = una tabla en SQLite
// Cada campo de la data class = una columna
@Entity(tableName = "tareas")
data class Tarea(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,              // 0 para que Room asigne el ID automáticamente

    @ColumnInfo(name = "titulo")
    val titulo: String,

    @ColumnInfo(name = "descripcion")
    val descripcion: String = "",

    @ColumnInfo(name = "completada")
    val completada: Boolean = false,

    @ColumnInfo(name = "fecha_creacion")
    val fechaCreacion: Long = System.currentTimeMillis(),  // timestamp UNIX

    @ColumnInfo(name = "prioridad")
    val prioridad: Int = 0  // 0=normal, 1=alta, 2=urgente
)
```

### Relaciones entre tablas

```kotlin
@Entity(tableName = "categorias")
data class Categoria(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val color: String = "#2196F3"
)

// Foreign key garantiza integridad referencial
@Entity(
    tableName = "tareas_con_categoria",
    foreignKeys = [ForeignKey(
        entity        = Categoria::class,
        parentColumns = ["id"],
        childColumns  = ["categoria_id"],
        onDelete      = ForeignKey.CASCADE  // eliminar categoría → elimina sus tareas
    )],
    indices = [Index("categoria_id")]       // índice para acelerar consultas
)
data class TareaConCategoria(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    @ColumnInfo(name = "categoria_id") val categoriaId: Int
)
```

---

## 3. DAO — las operaciones de la base de datos

```kotlin
@Dao
interface TareaDao {

    //! Consultas — READ

    // Flow<List<T>> = observable: emite la lista actualizada cada vez que cambia la tabla
    @Query("SELECT * FROM tareas ORDER BY fecha_creacion DESC")
    fun observarTodas(): Flow<List<Tarea>>

    @Query("SELECT * FROM tareas WHERE completada = 0 ORDER BY prioridad DESC, fecha_creacion DESC")
    fun observarPendientes(): Flow<List<Tarea>>

    @Query("SELECT * FROM tareas WHERE id = :tareaId")
    suspend fun obtenerPorId(tareaId: Int): Tarea?   // suspend sin Flow = consulta puntual

    @Query("SELECT * FROM tareas WHERE titulo LIKE '%' || :termino || '%' OR descripcion LIKE '%' || :termino || '%'")
    fun buscar(termino: String): Flow<List<Tarea>>

    @Query("SELECT COUNT(*) FROM tareas WHERE completada = 0")
    fun contarPendientes(): Flow<Int>    // Flow<Int> para observar el contador

    //! Insertar — CREATE

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(tarea: Tarea): Long   // devuelve el ID asignado

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodas(tareas: List<Tarea>)

    @Upsert   // Insert si no existe, Update si existe (Room 2.5+)
    suspend fun upsert(tarea: Tarea)

    //! Actualizar — UPDATE

    @Update
    suspend fun actualizar(tarea: Tarea)

    @Query("UPDATE tareas SET completada = :completada WHERE id = :tareaId")
    suspend fun setCompletada(tareaId: Int, completada: Boolean)

    //! Eliminar — DELETE

    @Delete
    suspend fun eliminar(tarea: Tarea)

    @Query("DELETE FROM tareas WHERE id = :tareaId")
    suspend fun eliminarPorId(tareaId: Int)

    @Query("DELETE FROM tareas WHERE completada = 1")
    suspend fun eliminarCompletadas()

    //! Transacciones — operaciones atómicas

    @Transaction
    suspend fun moverTareasACompletadas(ids: List<Int>) {
        ids.forEach { setCompletada(it, true) }
        // Si cualquier operación falla, TODAS se revierten (rollback)
    }
}
```

---

## 4. Database — la clase principal

```kotlin
@Database(
    entities    = [Tarea::class, Categoria::class],
    version     = 1,
    exportSchema = false   // true en producción para exportar el esquema a JSON
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun tareaDao(): TareaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun obtenerInstancia(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                .fallbackToDestructiveMigration()  // solo para desarrollo
                .build()
                .also { INSTANCE = it }
            }
        }
    }
}
```

---

## 5. Migraciones — cambiar el esquema sin perder datos

```kotlin
// Si añades una columna nueva, incrementa la versión y añade una migración
@Database(entities = [Tarea::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    // ...
}

// Migración de versión 1 a 2
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // SQLite no soporta "ADD COLUMN" con NOT NULL sin default
        database.execSQL("ALTER TABLE tareas ADD COLUMN notas TEXT NOT NULL DEFAULT ''")
    }
}

// Registrar en el Builder
Room.databaseBuilder(context, AppDatabase::class.java, "app_database")
    .addMigrations(MIGRATION_1_2)   // nunca uses fallbackToDestructiveMigration en producción
    .build()
```

---

## 6. Repositorio con Room

```kotlin
class TareasRepositorio(private val dao: TareaDao) {

    val todasLasTareas:  Flow<List<Tarea>> = dao.observarTodas()
    val tareasPendientes: Flow<List<Tarea>> = dao.observarPendientes()
    val numeroPendientes: Flow<Int>         = dao.contarPendientes()

    fun buscar(termino: String): Flow<List<Tarea>> = dao.buscar(termino)

    suspend fun guardar(tarea: Tarea)               = dao.upsert(tarea)
    suspend fun eliminar(tarea: Tarea)              = dao.eliminar(tarea)
    suspend fun setCompletada(id: Int, v: Boolean)  = dao.setCompletada(id, v)
    suspend fun eliminarCompletadas()               = dao.eliminarCompletadas()
}
```

---

## Ejercicios

### Ejercicio 1 — Agenda de contactos

Crea la capa de datos para una agenda de contactos.

**Entity `Contacto`:** id (autoGenerate), nombre, telefono, email, esFavorito (default: false), fechaCreacion (timestamp)

**DAO `ContactoDao`:**
- `observarTodos()` — ordenados por nombre ASC
- `observarFavoritos()` — solo favoritos
- `buscar(termino)` — por nombre o teléfono
- `insertar(contacto)`, `actualizar(contacto)`, `eliminar(contacto)`
- `toggleFavorito(id, esFavorito)` — query de UPDATE

**Criterios:**
- [ ] La Entity tiene los índices correctos para la búsqueda
- [ ] El DAO tiene todos los métodos
- [ ] Los métodos de lectura devuelven `Flow<List<T>>` para ser observables

---

### Ejercicio 2 — Integrar Room con ViewModel

Conecta el `TareasRepositorio` con el ViewModel de la lección 04.

**Requisitos:**
- El ViewModel usa `stateIn` para convertir el `Flow<List<Tarea>>` de Room en `StateFlow`
- Añadir tarea → inserta en Room → la UI se actualiza automáticamente por el Flow
- Toggle completada → actualiza en Room → la UI se actualiza
- Eliminar → borra de Room → la UI se actualiza

**Criterios:**
- [ ] Las tareas persisten al cerrar y reabrir la app
- [ ] Al añadir, la lista se actualiza sin llamar a `cargarTareas()` manualmente
- [ ] Al eliminar o completar, la lista se actualiza inmediatamente

---

### Ejercicio 3 — Migración de esquema

La tabla `tareas` de la lección tiene `version = 1`. Añade el campo `etiqueta: String` (default: "") subiendo a `version = 2`.

**Requisitos:**
- Incrementa la versión a 2 en `@Database`
- Crea `MIGRATION_1_2` con el `ALTER TABLE` correspondiente
- Regístrala en el Builder (elimina `fallbackToDestructiveMigration`)
- Verifica que los datos existentes siguen después de la migración

**Criterios:**
- [ ] La migración es correcta — compila y corre sin crash
- [ ] Los datos anteriores a la migración siguen en la base de datos
- [ ] El nuevo campo `etiqueta` es accesible desde el DAO

---

## Soluciones

### Solución 1 — Entity y DAO de contactos

```kotlin
@Entity(tableName = "contactos", indices = [Index("nombre"), Index("telefono")])
data class Contacto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val telefono: String,
    val email: String       = "",
    val esFavorito: Boolean = false,
    val fechaCreacion: Long = System.currentTimeMillis()
)

@Dao
interface ContactoDao {
    @Query("SELECT * FROM contactos ORDER BY nombre ASC")
    fun observarTodos(): Flow<List<Contacto>>

    @Query("SELECT * FROM contactos WHERE es_favorito = 1 ORDER BY nombre ASC")
    fun observarFavoritos(): Flow<List<Contacto>>

    @Query("SELECT * FROM contactos WHERE nombre LIKE '%' || :t || '%' OR telefono LIKE '%' || :t || '%'")
    fun buscar(t: String): Flow<List<Contacto>>

    @Upsert  suspend fun insertar(contacto: Contacto)
    @Update  suspend fun actualizar(contacto: Contacto)
    @Delete  suspend fun eliminar(contacto: Contacto)

    @Query("UPDATE contactos SET es_favorito = :esFavorito WHERE id = :id")
    suspend fun toggleFavorito(id: Int, esFavorito: Boolean)
}
```

---

### Solución 2 — ViewModel con stateIn

```kotlin
class TareasViewModelConRoom(private val repositorio: TareasRepositorio) : ViewModel() {

    // stateIn convierte el Flow de Room en StateFlow observable por la UI
    val tareas: StateFlow<List<Tarea>> = repositorio.todasLasTareas
        .stateIn(
            scope        = viewModelScope,
            started      = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun agregarTarea(titulo: String, descripcion: String) {
        if (titulo.isBlank()) return
        viewModelScope.launch {
            repositorio.guardar(Tarea(titulo = titulo, descripcion = descripcion))
            // No hace falta recargar — Room emite automáticamente la lista actualizada
        }
    }

    fun toggleCompletada(tarea: Tarea) {
        viewModelScope.launch {
            repositorio.setCompletada(tarea.id, !tarea.completada)
        }
    }

    fun eliminar(tarea: Tarea) {
        viewModelScope.launch { repositorio.eliminar(tarea) }
    }
}
```

---

### Solución 3 — Migración

```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE tareas ADD COLUMN etiqueta TEXT NOT NULL DEFAULT ''")
    }
}

// En el Builder:
Room.databaseBuilder(context, AppDatabase::class.java, "app_database")
    .addMigrations(MIGRATION_1_2)   // ← en lugar de fallbackToDestructiveMigration
    .build()
```

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| `Cannot access database on the main thread` | Llamada sin `suspend` o coroutine | Todos los métodos del DAO deben ser `suspend` o devolver `Flow` |
| `IllegalStateException: Migration from 1 to 2 does not exist` | Versión incrementada sin migración | Añade `addMigrations(MIGRATION_1_2)` o usa `fallbackToDestructiveMigration` en dev |
| `Room cannot verify the data integrity` | Schema exportado no coincide | Borra la base de datos en el emulador o incremente la versión |
| `@ColumnInfo` con nombre incorrecto | El nombre no coincide con el de la base de datos | Verifica que el `name` en `@ColumnInfo` es exactamente el mismo que en el `CREATE TABLE` |
| Lista no se actualiza tras insertar | Usando `List<T>` en el DAO en lugar de `Flow<List<T>>` | Cambia a `Flow<List<T>>` para observación reactiva |

---

## Resumen

| Concepto | Para qué |
|----------|----------|
| `@Entity` | Marca una clase como tabla de SQLite |
| `@PrimaryKey(autoGenerate = true)` | Clave primaria con incremento automático |
| `@Dao` | Interface con los métodos de acceso a la base de datos |
| `@Query` | SQL directo en el DAO |
| `@Upsert` | Insertar o actualizar según el ID |
| `Flow<List<T>>` en DAO | Observable — emite cuando la tabla cambia |
| `RoomDatabase` | La clase base de la base de datos (singleton) |
| `Migration` | Actualiza el esquema sin borrar datos de usuario |

---

## Siguiente paso

→ Lección 10: [10-offline-first/README.md](../10-offline-first/README.md)
