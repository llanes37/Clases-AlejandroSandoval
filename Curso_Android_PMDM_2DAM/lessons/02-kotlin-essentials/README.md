# Lección 02 — Kotlin Essentials

> **Archivo de código:** `02_KotlinEssentials.kt`
> **Cómo ejecutar:** `kotlinc 02_KotlinEssentials.kt -include-runtime -d out.jar && java -jar out.jar`
> O abre en Android Studio / IntelliJ y pulsa ▶️ junto a `fun main()`.

---

## Objetivos

- Dominar null safety sin usar `!!` nunca
- Crear y usar data classes con `copy()` y destructuring
- Trabajar con colecciones usando operaciones funcionales
- Aplicar scope functions en el contexto correcto
- Escribir extension functions para cualquier tipo
- Modelar estados con sealed classes
- Entender lambdas y funciones de orden superior

---

## 1. Null Safety — el sistema que evita crashes

En Java, el NullPointerException es el error más común. Kotlin lo soluciona en tiempo de compilación.

```kotlin
// En Kotlin, por defecto NADA puede ser null
val nombre: String = "Android"
// val nombre: String = null  ← ERROR de compilación

// Con ? permites null explícitamente
val nombreOpcional: String? = null

// Safe call (?.) — accede solo si no es null
println(nombreOpcional?.length)      // → null (no explota)
println(nombreOpcional?.uppercase()) // → null

// Elvis (?:) — valor por defecto si es null
val longitud = nombreOpcional?.length ?: 0
val ciudad   = persona?.ciudad ?: "Desconocida"

// let — bloque que SOLO se ejecuta si no es null
nombreOpcional?.let { n ->
    println("Nombre: $n, longitud: ${n.length}")
}

// Conversión segura con as?
val objeto: Any = "Hola"
val comoString: String? = objeto as? String   // "Hola"
val comoInt:    Int?    = objeto as? Int      // null (no explota)
```

**Regla de oro:** Nunca uses `!!`. Si lo ves en código, es un NPE esperando explotar.

```kotlin
// ❌ MAL — crash si es null
val longitud = texto!!.length

// ✅ BIEN — alternativas siempre disponibles
val longitud = texto?.length ?: 0
texto?.let { println(it.length) }
val longitud = requireNotNull(texto) { "texto no puede ser null" }.length
```

---

## 2. Data Classes

Las data classes generan automáticamente `equals`, `hashCode`, `toString`, `copy` y `componentN`.

```kotlin
data class Producto(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val enStock: Boolean = true    // parámetro con valor por defecto
)

val p1 = Producto(1, "Auriculares", 49.99)
val p2 = Producto(1, "Auriculares", 49.99)

// toString() ya incluido
println(p1)  // → Producto(id=1, nombre=Auriculares, precio=49.99, enStock=true)

// equals() compara por valor, no por referencia
println(p1 == p2)    // → true
println(p1 === p2)   // → false (objetos distintos en memoria)

// copy() — crea copia cambiando solo los campos indicados
val rebajado = p1.copy(precio = 39.99)
val sinStock = p1.copy(enStock = false, precio = 9.99)

// Destructuring — extrae campos en variables
val (id, nombre, precio) = p1
println("$id - $nombre: ${precio}€")

// En bucles — usa _ para ignorar campos
for ((_, nom, prec) in listOf(p1, p2)) {
    println("$nom: ${prec}€")
}
```

---

## 3. Colecciones — operaciones funcionales

```kotlin
data class Usuario(
    val id: Int, val nombre: String, val edad: Int,
    val ciudad: String, val activo: Boolean
)

val usuarios = listOf(
    Usuario(1, "Ana",    28, "Madrid",    true),
    Usuario(2, "Luis",   17, "Barcelona", true),
    Usuario(3, "María",  35, "Madrid",    false),
    Usuario(4, "Pedro",  22, "Valencia",  true),
    Usuario(5, "Carmen", 19, "Madrid",    true)
)

// filter — filtra según condición
val activos         = usuarios.filter { it.activo }
val adultosActivos  = usuarios.filter { it.activo && it.edad >= 18 }

// map — transforma cada elemento
val nombres    = usuarios.map { it.nombre }
val edadesX2   = usuarios.map { it.edad * 2 }

// firstOrNull — primer elemento que cumple (null si no hay)
val primerMadrileño = usuarios.firstOrNull { it.ciudad == "Madrid" }

// any / all / none
val hayMenores   = usuarios.any  { it.edad < 18 }
val todosActivos = usuarios.all  { it.activo }
val ningúnSevilla = usuarios.none { it.ciudad == "Sevilla" }

// sortedBy / take / drop
val masJovenes = usuarios.sortedBy { it.edad }.take(3)

// groupBy — Map<clave, List<T>>
val porCiudad = usuarios.groupBy { it.ciudad }
// → {Madrid=[Ana, María, Carmen], Barcelona=[Luis], Valencia=[Pedro]}

// sumOf / average / count
val edadTotal = usuarios.sumOf { it.edad }
val edadMedia = usuarios.map { it.edad }.average()
val nActivos  = usuarios.count { it.activo }

// Mutable collections
val lista = mutableListOf("Kotlin", "Java", "Python")
lista.add("Dart")
lista.removeIf { it == "Java" }
lista.sortBy { it.length }
```

---

## 4. Scope Functions

| Función | Referencia al objeto | Devuelve | Caso de uso principal |
|---------|---------------------|----------|-----------------------|
| `apply` | `this` | el objeto | Configurar al crear |
| `let` | `it` | resultado del bloque | Null-check, transformación |
| `run` | `this` | resultado del bloque | Bloque que calcula un valor |
| `also` | `it` | el objeto | Logging / efectos secundarios |
| `with` | `this` | resultado del bloque | Operar sobre objeto ya existente |

```kotlin
// apply — configura y devuelve el objeto
val config = Configuracion().apply {
    host   = "api.ejemplo.com"
    puerto = 8080
    debug  = true
}

// let — null-check + bloque
val email: String? = "usuario@dominio.com"
email?.let { e ->
    println("Usuario: ${e.substringBefore("@")}")
} ?: println("Email no disponible")

// also — logging sin romper la cadena
val lista = mutableListOf(3, 1, 4, 1, 5)
    .also { println("Antes de ordenar: $it") }
    .apply { sort() }
    .also { println("Después de ordenar: $it") }

// with — operar sobre un objeto existente
val resumen = with(config) {
    "Host: $host | Puerto: $puerto"
}
```

---

## 5. Extension Functions

Añaden métodos a cualquier clase sin modificarla ni usar herencia.

```kotlin
fun String.esEmail(): Boolean = contains("@") && contains(".")
fun String.capitalizarPalabras(): String =
    split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }

fun Int.enRango(min: Int, max: Int): Boolean = this in min..max
fun Double.formatoEuro(): String = "${"%.2f".format(this)}€"

fun <T> List<T>.segundoONull(): T? = if (size >= 2) this[1] else null

// Extension property
val String.palabras: List<String>
    get() = trim().split("\\s+".toRegex())

// Uso:
println("a@b.es".esEmail())                         // true
println("hola mundo".capitalizarPalabras())          // Hola Mundo
println(42.enRango(0, 100))                         // true
println(49.99.formatoEuro())                        // 49.99€
println(listOf("a", "b", "c").segundoONull())       // b
println("  hola   mundo  ".palabras)                // [hola, mundo]
```

---

## 6. Sealed Classes

Jerarquía cerrada: el compilador conoce todos los subtipos y obliga a cubrirlos en `when`.

```kotlin
// Usado en Android para modelar el estado de la UI
sealed class UiState {
    object Cargando : UiState()
    data class Exito(val datos: List<String>) : UiState()
    data class Error(val mensaje: String) : UiState()
    object Vacio : UiState()
}

// when exhaustivo — sin 'else', el compilador avisa si falta un caso
fun mostrarEstado(estado: UiState): String = when (estado) {
    UiState.Cargando         -> "Mostrando spinner..."
    is UiState.Exito         -> "Mostrando ${estado.datos.size} elementos"
    is UiState.Error         -> "Error: ${estado.mensaje}"
    UiState.Vacio            -> "Lista vacía"
}
```

---

## 7. Lambdas y Funciones de Orden Superior

```kotlin
// Lambda — función anónima asignada a una variable
val cuadrado: (Int) -> Int = { it * it }
val saludar: (String) -> String = { nombre -> "¡Hola, $nombre!" }

// Higher-order function — recibe función como parámetro
fun aplicar(valor: Int, operacion: (Int) -> Int): Int = operacion(valor)

// Trailing lambda — si el último parámetro es una función, va fuera del paréntesis
println(aplicar(5) { it * it })   // 25
println(aplicar(5) { it * 3 })    // 15

// Función que devuelve otra función (closure)
fun multiplicadorDe(factor: Int): (Int) -> Int = { numero -> numero * factor }
val doble  = multiplicadorDe(2)
val triple = multiplicadorDe(3)
println(doble(7))    // 14
println(triple(7))   // 21
```

---

## Ejercicios

### Ejercicio 1 — Null Safety

Implementa estas funciones **sin usar `!!`**:

```kotlin
// Devuelve la longitud del string, o 0 si es null
fun longitudSegura(texto: String?): Int { /* TODO */ }

// Devuelve el email en mayúsculas, o "NO EMAIL" si es null
fun formatearEmail(email: String?): String { /* TODO */ }

// Devuelve el primer elemento, o null si la lista está vacía o es null
fun <T> primerElemento(lista: List<T>?): T? { /* TODO */ }
```

Comprueba: `longitudSegura(null)` → 0, `formatearEmail(null)` → `"NO EMAIL"`, `primerElemento(emptyList())` → null.

---

### Ejercicio 2 — Data Classes

1. Crea `data class Alumno(id, nombre, nota, aprobado = nota >= 5.0)`
2. Crea una lista con 4 alumnos (2 aprobados, 2 suspensos)
3. Imprime el alumno con nota más alta con `maxByOrNull`
4. Crea una copia del primero con `nota = 10.0` usando `copy()`
5. Recorre la lista con destructuring e imprime `"[nombre]: [nota] — APROBADO/SUSPENSO"`

---

### Ejercicio 3 — Colecciones

Con la lista de `usuarios` de la sección 3, obtén **sin usar bucles `for`**:

1. Nombres de usuarios de Madrid ordenados alfabéticamente
2. Promedio de edad de los usuarios activos
3. Mapa `ciudad → lista de nombres` de activos por ciudad
4. Número de activos mayores de edad (≥ 18)
5. Nombre del usuario activo más joven

---

### Ejercicio 4 — Scope Functions

Refactoriza usando `apply`, `let` y `also`:

```kotlin
// Código original — refactoriza con scope functions
val db = BaseDatos()
db.host     = "localhost"
db.puerto   = 5432
db.nombreBD = "curso_android"
db.ssl      = true

val conexion = db.conectar()
if (conexion != null) {
    println("Conectado: ${conexion.id}")
    registrarConexion(conexion)
}

val resultado = procesarConsulta()
println("Resultado: $resultado")
return resultado
```

---

### Ejercicio 5 — Sealed Class

1. Crea `sealed class EstadoPedido` con: `Pendiente`, `Procesando(progreso: Int)`, `Enviado(tracking: String)`, `Entregado(fecha: String)`, `Cancelado(motivo: String)`
2. Escribe `fun mostrarEstado(estado: EstadoPedido): String` con `when` exhaustivo (sin `else`)
3. Crea un ejemplo de cada estado y muéstralos en consola

---

### Ejercicio 6 — Extension Functions

```kotlin
// Capitaliza cada palabra: "hola mundo" → "Hola Mundo"
fun String.capitalizarPalabras(): String

// Filtra los Int en el rango [min, max]: listOf(1,5,10,15,20).enRango(5,15) → [5,10,15]
fun List<Int>.enRango(min: Int, max: Int): List<Int>

// Formato moneda: 1234.formatoMoneda("€") → "1.234 €"
fun Int.formatoMoneda(simbolo: String): String
```

---

### Ejercicio 7 (Bonus) — Función de reintento

Implementa `fun <T> reintentar(maxIntentos: Int, bloque: () -> T): T?` que:
- Ejecuta `bloque` hasta `maxIntentos` veces
- Devuelve el resultado si tiene éxito
- Devuelve `null` si falla todos los intentos
- Imprime el número de intento fallido en cada excepción

---

## Soluciones

### Solución 1

```kotlin
fun longitudSegura(texto: String?): Int      = texto?.length ?: 0
fun formatearEmail(email: String?): String   = email?.uppercase() ?: "NO EMAIL"
fun <T> primerElemento(lista: List<T>?): T? = lista?.firstOrNull()
```
`?.` accede solo si no es null. `?:` da el valor por defecto. `firstOrNull()` devuelve null en lista vacía.

---

### Solución 2

```kotlin
data class Alumno(val id: Int, val nombre: String, val nota: Double, val aprobado: Boolean = nota >= 5.0)

val alumnos = listOf(Alumno(1,"Ana",8.5), Alumno(2,"Luis",3.2), Alumno(3,"María",6.0), Alumno(4,"Pedro",4.9))

println(alumnos.maxByOrNull { it.nota })
println(alumnos.first().copy(nota = 10.0))
for ((_, nombre, nota, aprobado) in alumnos) {
    println("$nombre: $nota — ${if (aprobado) "APROBADO" else "SUSPENSO"}")
}
```

---

### Solución 3

```kotlin
val nombresMadrid    = usuarios.filter { it.ciudad == "Madrid" }.map { it.nombre }.sorted()
val mediaEdadActivos = usuarios.filter { it.activo }.map { it.edad }.average()
val activosPorCiudad = usuarios.filter { it.activo }.groupBy { it.ciudad }.mapValues { (_, l) -> l.map { it.nombre } }
val nActivosMayores  = usuarios.count { it.activo && it.edad >= 18 }
val activoMasJoven   = usuarios.filter { it.activo }.minByOrNull { it.edad }?.nombre
```

---

### Solución 4

```kotlin
val db = BaseDatos().apply {
    host = "localhost"; puerto = 5432; nombreBD = "curso_android"; ssl = true
}
db.conectar()?.let { conexion ->
    println("Conectado: ${conexion.id}")
    registrarConexion(conexion)
}
return procesarConsulta().also { println("Resultado: $it") }
```

---

### Solución 5

```kotlin
sealed class EstadoPedido {
    object Pendiente : EstadoPedido()
    data class Procesando(val progreso: Int)    : EstadoPedido()
    data class Enviado(val tracking: String)    : EstadoPedido()
    data class Entregado(val fecha: String)     : EstadoPedido()
    data class Cancelado(val motivo: String)    : EstadoPedido()
}

fun mostrarEstado(estado: EstadoPedido): String = when (estado) {
    EstadoPedido.Pendiente         -> "Pedido pendiente de procesar"
    is EstadoPedido.Procesando     -> "Procesando: ${estado.progreso}%"
    is EstadoPedido.Enviado        -> "Enviado — tracking: ${estado.tracking}"
    is EstadoPedido.Entregado      -> "Entregado el ${estado.fecha}"
    is EstadoPedido.Cancelado      -> "Cancelado: ${estado.motivo}"
}
```

---

### Solución 6

```kotlin
fun String.capitalizarPalabras(): String =
    split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }

fun List<Int>.enRango(min: Int, max: Int): List<Int> = filter { it in min..max }

fun Int.formatoMoneda(simbolo: String): String =
    toString().reversed().chunked(3).joinToString(".").reversed() + " $simbolo"
```

---

### Solución 7

```kotlin
fun <T> reintentar(maxIntentos: Int, bloque: () -> T): T? {
    repeat(maxIntentos) { intento ->
        try { return bloque() }
        catch (e: Exception) { println("Intento ${intento + 1} fallido: ${e.message}") }
    }
    return null
}
```
`return` dentro de `repeat` es un *non-local return* que sale de la función completa, no solo del lambda.

---

## Errores comunes

| Error | Causa | Solución |
|-------|-------|----------|
| Smart cast imposible con `var` | `var` puede cambiar entre el check y el uso | Copia a `val` local, o usa `?.let` |
| `when` no exhaustivo en sealed class | Falta cubrir un subtipo | Cubre todos o añade `else` (pero mejor cubrirlos todos) |
| `ConcurrentModificationException` | Modificar lista mientras se itera | Usa `removeAll { }` o `filter { }` |
| `NoSuchElementException` en `first()` | Lista vacía | Usa siempre `firstOrNull()` con datos externos |
| `!!` en código que llega a producción | Asunción de non-null sin garantía | Reemplaza por `?.`, `?:` o `requireNotNull` |

---

## Resumen

| Herramienta | Para qué |
|-------------|----------|
| `?.` y `?:` | Acceso seguro y valor por defecto en nullables |
| `let` | Null-check elegante y transformaciones en cadena |
| `data class` | Modelo de datos con equals/copy/toString automáticos |
| `apply` | Configurar objetos al crearlos |
| `also` | Logging sin romper cadenas de llamadas |
| `sealed class` | Estados mutuamente excluyentes con `when` exhaustivo |
| Extension function | Añadir métodos a tipos existentes sin herencia |
| Higher-order function | Pasar comportamiento como parámetro |

---

## Siguiente paso

→ Lección 03: [03-compose-basics/README.md](../03-compose-basics/README.md)
Abre el proyecto base en Android Studio: `templates/proyecto-base-android/`
