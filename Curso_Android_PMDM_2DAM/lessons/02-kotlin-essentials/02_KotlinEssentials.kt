// ==============================================================
// LECCIÓN 02 — Kotlin Essentials para Android
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
//
// CÓMO EJECUTAR:
//   kotlinc 02_KotlinEssentials.kt -include-runtime -d out.jar
//   java -jar out.jar
//
// Este archivo cubre TODO el Kotlin que necesitas para el curso.
// Domina estas herramientas y las lecciones 03-14 serán mucho más fáciles.
// ==============================================================

fun main() {
    println("============================================")
    println("  LECCIÓN 02 — Kotlin Essentials")
    println("  Módulo PMDM 2º DAM")
    println("============================================")
    println()

    seccion1_NullSafetyCompleto()
    seccion2_DataClasses()
    seccion3_Colecciones()
    seccion4_ScopeFunctions()
    seccion5_ExtensionFunctions()
    seccion6_SealedClasses()
    seccion7_LamdasYFuncionesOrdenSuperior()
    seccion8_MiniProyecto()
}

// ==============================================================
//! SECCIÓN 1: Null Safety Completo
// ==============================================================

fun seccion1_NullSafetyCompleto() {
    println("--- SECCIÓN 1: Null Safety Completo ---")
    println()

    // ? Tipos nullable (con ?) vs non-nullable (sin ?)
    val nombreSeguro: String = "Android"       // nunca puede ser null
    val nombreOpcional: String? = null          // puede ser null

    // ? Safe call — accede al miembro solo si no es null
    println("Longitud: ${nombreOpcional?.length}")   // → null (no explota)
    println("Mayús:    ${nombreOpcional?.uppercase()}") // → null

    // ? Encadenamiento de safe calls
    data class Direccion(val ciudad: String?)
    data class Persona(val nombre: String, val direccion: Direccion?)

    val persona = Persona("Ana", null)
    println("Ciudad: ${persona.direccion?.ciudad}")  // → null sin NPE

    // ? Elvis operator (?:) — valor por defecto
    val longitud = nombreOpcional?.length ?: 0
    val ciudad = persona.direccion?.ciudad ?: "Ciudad desconocida"
    println("Longitud: $longitud | Ciudad: $ciudad")

    // ? let — bloque que solo se ejecuta si no es null
    val email: String? = "ana@ejemplo.com"
    email?.let { e ->
        println("Email válido: $e")
        println("Dominio: ${e.substringAfter("@")}")
    }

    val emailNulo: String? = null
    emailNulo?.let {
        println("Este bloque NO se ejecuta")
    } ?: println("Email no disponible")

    // ? requireNotNull — lanza IllegalArgumentException si es null (mejor que !!)
    // val valorSegurisimo = requireNotNull(email) { "El email no puede ser null" }

    // * Regla de oro: NUNCA uses !! a menos que sea imposible que sea null
    // * !! es un crash programado — en producción destruye la experiencia del usuario
    // * Alternativas siempre disponibles: ?., ?:, let, requireNotNull, checkNotNull

    // ? Conversión segura con 'as?'
    val objeto: Any = "Soy un String"
    val comoString: String? = objeto as? String  // null si no es String
    val comoInt: Int? = objeto as? Int           // null, no lanza ClassCastException
    println("Como String: $comoString")
    println("Como Int: $comoInt")
    println()

    // TODO 1: Tienes una función que puede devolver null.
    //         Llámala y usa safe call + Elvis para imprimir el resultado en mayúsculas,
    //         o "SIN DATOS" si es null.
    fun obtenerMensaje(activo: Boolean): String? = if (activo) "bienvenido a android" else null

    // val mensaje = obtenerMensaje(false)
    // println(  ...  )   // debe imprimir "SIN DATOS"
    // val mensaje2 = obtenerMensaje(true)
    // println(  ...  )   // debe imprimir "BIENVENIDO A ANDROID"

    println("─".repeat(40))
}

// ==============================================================
//! SECCIÓN 2: Data Classes
// ==============================================================

fun seccion2_DataClasses() {
    println("--- SECCIÓN 2: Data Classes ---")
    println()

    // ? data class genera automáticamente: equals, hashCode, toString, copy, componentN
    data class Producto(
        val id: Int,
        val nombre: String,
        val precio: Double,
        val enStock: Boolean = true  // parámetro con valor por defecto
    )

    val producto1 = Producto(1, "Auriculares BT", 49.99)
    val producto2 = Producto(2, "Funda móvil", 12.99, enStock = false)
    val producto3 = Producto(1, "Auriculares BT", 49.99)

    // ? toString() — ya incluido en data class
    println(producto1)  // → Producto(id=1, nombre=Auriculares BT, precio=49.99, enStock=true)

    // ? equals() — compara por valor, no por referencia
    println("¿Iguales? ${producto1 == producto3}")  // → true
    println("¿Misma ref? ${producto1 === producto3}")  // → false (objetos distintos en memoria)

    // ? copy() — crea una copia modificando solo los campos indicados
    val productoRebajado = producto1.copy(precio = 39.99)
    val productoSinStock = producto2.copy(enStock = false, precio = 9.99)
    println("Rebajado: $productoRebajado")
    println("Sin stock: $productoSinStock")

    // ? Destructuring — extraer componentes en variables separadas
    val (id, nombre, precio, stock) = producto1
    println("ID=$id | Nombre=$nombre | Precio=$precio | Stock=$stock")

    // ? En bucles
    val productos = listOf(producto1, producto2)
    for ((_, nom, prec) in productos) {  // _ ignora el campo que no necesitas
        println("  $nom: ${prec}€")
    }

    println()

    // TODO 2: Crea una data class 'Alumno' con: id (Int), nombre (String), nota (Double)
    //         y aprobado (Boolean, por defecto = nota >= 5).
    //         Crea 3 alumnos, imprime el que tiene mayor nota, y una copia del primero con nota 10.
    // data class Alumno(...)
    // val a1 = Alumno(...)
    // ...

    println("─".repeat(40))
}

// ==============================================================
//! SECCIÓN 3: Colecciones
// ==============================================================

fun seccion3_Colecciones() {
    println("--- SECCIÓN 3: Colecciones ---")
    println()

    data class Usuario(
        val id: Int,
        val nombre: String,
        val edad: Int,
        val ciudad: String,
        val activo: Boolean
    )

    val usuarios = listOf(
        Usuario(1, "Ana",     28, "Madrid",    activo = true),
        Usuario(2, "Luis",    17, "Barcelona", activo = true),
        Usuario(3, "María",   35, "Madrid",    activo = false),
        Usuario(4, "Pedro",   22, "Valencia",  activo = true),
        Usuario(5, "Carmen",  19, "Madrid",    activo = true),
        Usuario(6, "Juan",    45, "Barcelona", activo = false),
        Usuario(7, "Laura",   31, "Valencia",  activo = true)
    )

    // ? filter — filtra elementos según condición
    val activos = usuarios.filter { it.activo }
    val mayoresActivos = usuarios.filter { it.activo && it.edad >= 18 }
    println("Usuarios activos: ${activos.size}")
    println("Activos mayores de edad: ${mayoresActivos.size}")

    // ? map — transforma cada elemento en otro tipo
    val nombres = usuarios.map { it.nombre }
    val nombresActivos = activos.map { it.nombre.uppercase() }
    println("Todos los nombres: $nombres")
    println("Activos (mayúscula): $nombresActivos")

    // ? first / firstOrNull — primer elemento (firstOrNull no lanza excepción si no hay)
    val primerMadrileño = usuarios.firstOrNull { it.ciudad == "Madrid" }
    val primerSevillano = usuarios.firstOrNull { it.ciudad == "Sevilla" }
    println("Primer madrileño: ${primerMadrileño?.nombre}")
    println("Primer sevillano: ${primerSevillano?.nombre ?: "nadie"}")

    // ? any / all / none
    println("¿Hay algún menor de 18? ${usuarios.any { it.edad < 18 }}")
    println("¿Todos activos? ${usuarios.all { it.activo }}")
    println("¿Ninguno de Sevilla? ${usuarios.none { it.ciudad == "Sevilla" }}")

    // ? count
    println("Usuarios activos: ${usuarios.count { it.activo }}")

    // ? sortedBy / sortedByDescending
    val porEdad = usuarios.sortedBy { it.edad }
    val porEdadDesc = usuarios.sortedByDescending { it.edad }
    println("Más joven: ${porEdad.first().nombre} (${porEdad.first().edad} años)")
    println("Mayor: ${porEdadDesc.first().nombre} (${porEdadDesc.first().edad} años)")

    // ? groupBy — agrupa en un Map
    val porCiudad = usuarios.groupBy { it.ciudad }
    println("Usuarios por ciudad:")
    porCiudad.forEach { (ciudad, lista) ->
        println("  $ciudad: ${lista.map { it.nombre }}")
    }

    // ? sumOf / averageOf / maxOf / minOf
    val edadMedia = usuarios.map { it.edad }.average()
    val edadTotal = usuarios.sumOf { it.edad }
    println("Edad media: ${"%.1f".format(edadMedia)} | Total: $edadTotal")

    // ? flatMap — aplana listas de listas
    val palabras = listOf(listOf("hola", "mundo"), listOf("android", "kotlin"))
    val todas = palabras.flatMap { it }
    println("flatMap: $todas")

    // ? Colecciones mutables
    val mutables = mutableListOf("Kotlin", "Java", "Python")
    mutables.add("Dart")
    mutables.removeIf { it == "Java" }
    mutables.sortBy { it.length }
    println("Lista mutable: $mutables")

    // ? Map (diccionario)
    val capitalPorPais = mapOf(
        "España" to "Madrid",
        "Francia" to "París",
        "Alemania" to "Berlín"
    )
    println("Capital de España: ${capitalPorPais["España"]}")
    println("Capital de UK: ${capitalPorPais["UK"] ?: "desconocida"}")

    val conteo = mutableMapOf<String, Int>()
    usuarios.forEach { u ->
        conteo[u.ciudad] = (conteo[u.ciudad] ?: 0) + 1
    }
    println("Conteo por ciudad: $conteo")

    println()

    // TODO 3: Usa los usuarios de arriba para:
    //   a) Obtener los nombres de usuarios de Madrid ordenados alfabéticamente
    //   b) Calcular el promedio de edad de los usuarios activos
    //   c) Obtener un mapa de ciudad → promedio de edad en esa ciudad

    println("─".repeat(40))
}

// ==============================================================
//! SECCIÓN 4: Scope Functions
// ==============================================================

fun seccion4_ScopeFunctions() {
    println("--- SECCIÓN 4: Scope Functions ---")
    println()

    data class Configuracion(
        var host: String = "",
        var puerto: Int = 0,
        var timeout: Int = 30,
        var debug: Boolean = false
    )

    // ? apply — configura un objeto y lo devuelve. Receptor = el objeto.
    //   Úsalo para inicializar o configurar objetos.
    val config = Configuracion().apply {
        host = "api.ejemplo.com"
        puerto = 8080
        timeout = 60
        debug = true
    }
    println("Config (apply): $config")

    // ? let — transforma un valor, receptor = it (o nombre que elijas)
    //   Úsalo para null-checks y transformaciones encadenadas
    val resultado = "  Hola Android  "
        .let { it.trim() }
        .let { it.uppercase() }
        .let { "Resultado: $it" }
    println(resultado)

    val emailNulable: String? = "usuario@dominio.com"
    emailNulable?.let { email ->
        println("Email procesado: ${email.substringBefore("@")} en ${email.substringAfter("@")}")
    }

    // ? run — como let pero receptor = this. Úsalo para bloques que retornan un valor.
    data class Producto(val nombre: String, val precio: Double)

    val etiqueta = Producto("Auriculares", 49.99).run {
        "[$nombre] — ${precio}€ ${if (precio > 30) "(Premium)" else ""}"
    }
    println("Etiqueta (run): $etiqueta")

    // ? also — como let pero devuelve el objeto original (no la transformación)
    //   Úsalo para efectos secundarios (logging, debug) sin romper la cadena
    val lista = mutableListOf(3, 1, 4, 1, 5)
        .also { println("Lista original: $it") }
        .apply { sort() }
        .also { println("Lista ordenada: $it") }
    println("Lista final: $lista")

    // ? with — como run pero el objeto se pasa como argumento (no como receptor de cadena)
    //   Útil cuando tienes el objeto en una variable y quieres operar sobre él
    val resumen = with(config) {
        "Host: $host | Puerto: $puerto | Debug: $debug"
    }
    println("Resumen (with): $resumen")

    println()
    println("RESUMEN DE SCOPE FUNCTIONS:")
    println("  apply  → configura objeto, devuelve el objeto   (this=objeto)")
    println("  let    → transforma, devuelve el resultado      (it=objeto)")
    println("  run    → bloque con receptor, devuelve resultado (this=objeto)")
    println("  also   → efecto secundario, devuelve el objeto  (it=objeto)")
    println("  with   → opera sobre objeto pasado como arg     (this=objeto)")
    println()

    // TODO 4: Refactoriza este código usando scope functions:
    //   val persona = Persona()
    //   persona.nombre = "Lucía"
    //   persona.apellido = "Martínez"
    //   persona.edad = 28
    //   val nombreCompleto = persona.nombre + " " + persona.apellido
    //   println("Nombre: $nombreCompleto")
    // Pista: usa apply para configurar y let para el nombreCompleto

    println("─".repeat(40))
}

// ==============================================================
//! SECCIÓN 5: Extension Functions
// ==============================================================

fun seccion5_ExtensionFunctions() {
    println("--- SECCIÓN 5: Extension Functions ---")
    println()

    // ? Extension function: añade un método a una clase existente sin modificarla
    //   Se usan muchísimo en Android (p.ej. Toast, Bitmap, Context)

    fun String.esEmail(): Boolean {
        return contains("@") && contains(".")
    }

    fun String.capitalizarPalabras(): String {
        return split(" ").joinToString(" ") { palabra ->
            palabra.replaceFirstChar { it.uppercase() }
        }
    }

    fun Int.enRango(min: Int, max: Int): Boolean = this in min..max

    fun Double.formatoEuro(): String = "${"%.2f".format(this)}€"

    fun <T> List<T>.segundoONull(): T? = if (size >= 2) this[1] else null

    // Uso
    println("¿'hola' es email? ${"hola".esEmail()}")
    println("¿'a@b.es' es email? ${"a@b.es".esEmail()}")
    println("Capitalizado: ${"hola mundo android".capitalizarPalabras()}")
    println("¿42 en 0..100? ${42.enRango(0, 100)}")
    println("Precio: ${49.99.formatoEuro()}")
    println("Segundo: ${listOf("a", "b", "c").segundoONull()}")
    println("Segundo: ${listOf("solo").segundoONull()}")
    println()

    // ? Extension properties (propiedades extendidas)
    val String.palabras: List<String> get() = this.trim().split("\\s+".toRegex())
    val String.numPalabras: Int get() = this.palabras.size

    val frase = "  Hola   mundo Android  "
    println("Palabras: ${frase.palabras}")
    println("Número de palabras: ${frase.numPalabras}")
    println()

    // TODO 5: Escribe estas extension functions:
    //   a) String.esDNI(): Boolean → devuelve true si el String tiene formato de DNI español
    //      (8 dígitos + 1 letra: "12345678A")
    //   b) Int.factorial(): Long → devuelve el factorial de ese número
    //   c) List<Int>.media(): Double → devuelve la media de la lista, o 0.0 si está vacía

    // fun String.esDNI(): Boolean = ...
    // fun Int.factorial(): Long = ...
    // fun List<Int>.media(): Double = ...

    println("─".repeat(40))
}

// ==============================================================
//! SECCIÓN 6: Sealed Classes
// ==============================================================

fun seccion6_SealedClasses() {
    println("--- SECCIÓN 6: Sealed Classes ---")
    println()

    // ? sealed class: jerarquía de tipos cerrada (el compilador conoce todos los subtipos)
    //   En Android se usa para modelar ESTADOS de la UI (loading, success, error...)

    sealed class ResultadoRed {
        data class Exito<T>(val datos: T) : ResultadoRed()
        data class Error(val codigo: Int, val mensaje: String) : ResultadoRed()
        object Cargando : ResultadoRed()
        object SinConexion : ResultadoRed()
    }

    // ? when sobre una sealed class es EXHAUSTIVO — el compilador te obliga a cubrir todos los casos
    fun procesarResultado(resultado: ResultadoRed): String {
        return when (resultado) {
            is ResultadoRed.Exito<*> -> "Éxito: ${resultado.datos}"
            is ResultadoRed.Error    -> "Error ${resultado.codigo}: ${resultado.mensaje}"
            ResultadoRed.Cargando    -> "Cargando..."
            ResultadoRed.SinConexion -> "Sin conexión a Internet"
            // No necesita 'else' — el compilador sabe que están todos los casos
        }
    }

    val casos = listOf(
        ResultadoRed.Cargando,
        ResultadoRed.Exito(datos = listOf("Post1", "Post2", "Post3")),
        ResultadoRed.Error(404, "Recurso no encontrado"),
        ResultadoRed.SinConexion
    )

    casos.forEach { resultado ->
        println(procesarResultado(resultado))
    }

    println()

    // ? Así se usa en Android (UiState en ViewModel):
    sealed class PostsUiState {
        object Cargando : PostsUiState()
        data class Exito(val posts: List<String>) : PostsUiState()
        data class Error(val mensaje: String) : PostsUiState()
        object Vacio : PostsUiState()
    }

    fun mostrarEstado(estado: PostsUiState) {
        when (estado) {
            is PostsUiState.Cargando -> println("UI: Mostrando spinner de carga")
            is PostsUiState.Exito    -> println("UI: Mostrando ${estado.posts.size} posts")
            is PostsUiState.Error    -> println("UI: Mostrando error — ${estado.mensaje}")
            PostsUiState.Vacio       -> println("UI: Mostrando pantalla vacía")
        }
    }

    mostrarEstado(PostsUiState.Cargando)
    mostrarEstado(PostsUiState.Exito(listOf("Post A", "Post B")))
    mostrarEstado(PostsUiState.Error("Timeout de red"))
    mostrarEstado(PostsUiState.Vacio)
    println()

    // TODO 6: Crea una sealed class 'EstadoPedido' con los estados:
    //   Pendiente, Procesando(porcentaje: Int), Enviado(tracking: String),
    //   Entregado, Cancelado(motivo: String)
    //   Escribe una función que reciba un estado e imprima un mensaje descriptivo.

    println("─".repeat(40))
}

// ==============================================================
//! SECCIÓN 7: Lambdas y Funciones de Orden Superior
// ==============================================================

fun seccion7_LamdasYFuncionesOrdenSuperior() {
    println("--- SECCIÓN 7: Lambdas y HOF ---")
    println()

    // ? Lambda: función anónima que se puede pasar como argumento
    val saludar: (String) -> String = { nombre -> "¡Hola, $nombre!" }
    println(saludar("Android"))

    // ? Si solo hay un parámetro, se puede usar 'it' en lugar de nombrarlo
    val cuadrado: (Int) -> Int = { it * it }
    println("4² = ${cuadrado(4)}")

    // ? Higher-order function: función que recibe otra función como parámetro
    fun aplicar(valor: Int, operacion: (Int) -> Int): Int {
        println("Aplicando operación a $valor...")
        return operacion(valor)
    }

    println("Cuadrado de 5: ${aplicar(5) { it * it }}")
    println("Triple de 5: ${aplicar(5) { it * 3 }}")

    // ? Trailing lambda: si el último parámetro es una función, va fuera de los paréntesis
    fun ejecutarConLog(nombre: String, bloque: () -> Unit) {
        println("Inicio: $nombre")
        bloque()
        println("Fin: $nombre")
    }

    ejecutarConLog("Mi operación") {
        println("  Haciendo algo importante...")
        println("  Listo.")
    }

    // ? Función que devuelve otra función (closures)
    fun multiplicadorDe(factor: Int): (Int) -> Int {
        return { numero -> numero * factor }  // captura 'factor' del contexto exterior
    }

    val doble = multiplicadorDe(2)
    val triple = multiplicadorDe(3)
    println("Doble de 7: ${doble(7)}")
    println("Triple de 7: ${triple(7)}")

    // ? Funciones de orden superior propias útiles para Android
    fun <T, R> T.transformarSi(condicion: Boolean, transformacion: T.() -> R): Any {
        return if (condicion) this.transformacion() else this
    }

    // ? Función 'reintentar' — útil en llamadas a API
    fun <T> reintentar(maxIntentos: Int, bloque: () -> T): T? {
        repeat(maxIntentos) { intento ->
            try {
                return bloque()
            } catch (e: Exception) {
                println("Intento ${intento + 1} fallido: ${e.message}")
            }
        }
        return null
    }

    var contador = 0
    val resultado = reintentar(3) {
        contador++
        if (contador < 3) throw Exception("Fallo simulado")
        "Éxito en intento $contador"
    }
    println("Resultado: $resultado")
    println()

    // TODO 7: Escribe una función de orden superior 'filtrarYTransformar' que:
    //   - Reciba una List<T>
    //   - Reciba un predicado (T) -> Boolean para filtrar
    //   - Reciba una transformación (T) -> R para aplicar a los elementos filtrados
    //   - Devuelva List<R>
    // Pruébala con una lista de Int: filtra los pares y devuelve su cuadrado.

    println("─".repeat(40))
}

// ==============================================================
//! SECCIÓN 8: Mini Proyecto — Sistema de Gestión de Productos
// ==============================================================

fun seccion8_MiniProyecto() {
    println("--- SECCIÓN 8: Mini Proyecto ---")
    println("--- Sistema de Gestión de Productos ---")
    println()

    // Modelo de datos
    data class Producto(
        val id: Int,
        val nombre: String,
        val categoria: String,
        val precio: Double,
        val stock: Int
    ) {
        fun formatoPrecio(): String = "${"%.2f".format(precio)}€"
    }

    // Estado de la operación (sealed class)
    sealed class OperacionResultado {
        data class Exito(val mensaje: String) : OperacionResultado()
        data class Error(val razon: String) : OperacionResultado()
    }

    // Datos de ejemplo
    val productos = mutableListOf(
        Producto(1, "Samsung Galaxy S24", "Móviles", 899.99, 15),
        Producto(2, "iPhone 15 Pro",      "Móviles", 1199.99, 8),
        Producto(3, "AirPods Pro",        "Audio",   249.99, 0),
        Producto(4, "iPad Air",           "Tablets", 749.99, 12),
        Producto(5, "MacBook Air M3",     "Portátiles", 1299.99, 5),
        Producto(6, "Funda iPhone 15",   "Accesorios", 19.99, 50),
        Producto(7, "Cable USB-C",        "Accesorios", 9.99, 100)
    )

    // TODO 8: Implementa las siguientes operaciones usando colecciones y funciones:

    // a) Mostrar todos los productos con stock > 0, ordenados por precio descendente
    println("Productos disponibles:")
    // val disponibles = productos.filter { ... }.sortedByDescending { ... }
    // disponibles.forEach { p -> println("  ${p.nombre}: ${p.formatoPrecio()} (stock: ${p.stock})") }

    // Solución de muestra:
    val disponibles = productos.filter { it.stock > 0 }.sortedByDescending { it.precio }
    disponibles.forEach { p ->
        println("  ${p.nombre}: ${p.formatoPrecio()} (stock: ${p.stock})")
    }

    // b) Total de valor en inventario (precio × stock)
    val totalInventario = productos.sumOf { it.precio * it.stock }
    println("\nValor total inventario: ${"%.2f".format(totalInventario)}€")

    // c) Agrupar por categoría y mostrar cuántos productos tiene cada una
    val porCategoria = productos.groupBy { it.categoria }
    println("\nProductos por categoría:")
    porCategoria.forEach { (cat, lista) ->
        println("  $cat: ${lista.size} productos")
    }

    // d) Producto más barato por categoría
    println("\nMás barato por categoría:")
    porCategoria.forEach { (cat, lista) ->
        val masBarato = lista.minByOrNull { it.precio }
        masBarato?.let {
            println("  $cat → ${it.nombre} (${it.formatoPrecio()})")
        }
    }

    // e) Función para buscar productos por nombre (búsqueda parcial, insensible a mayúsculas)
    fun buscar(termino: String): List<Producto> {
        return productos.filter { it.nombre.contains(termino, ignoreCase = true) }
    }

    println("\nBúsqueda 'apple' → No debería encontrar nada")
    buscar("apple").let {
        if (it.isEmpty()) println("  Sin resultados")
        else it.forEach { p -> println("  ${p.nombre}") }
    }

    println("Búsqueda 'iphone' →")
    buscar("iphone").forEach { p -> println("  ${p.nombre} — ${p.formatoPrecio()}") }

    // f) Comprar un producto: reduce el stock o devuelve error
    fun comprar(id: Int, cantidad: Int): OperacionResultado {
        val producto = productos.firstOrNull { it.id == id }
            ?: return OperacionResultado.Error("Producto con ID $id no encontrado")

        return if (producto.stock >= cantidad) {
            val indice = productos.indexOf(producto)
            productos[indice] = producto.copy(stock = producto.stock - cantidad)
            OperacionResultado.Exito("Compra completada: ${cantidad}x ${producto.nombre}")
        } else {
            OperacionResultado.Error(
                "Stock insuficiente. Disponible: ${producto.stock}, solicitado: $cantidad"
            )
        }
    }

    println("\nSimulación de compras:")
    listOf(
        comprar(1, 3),
        comprar(3, 1),  // sin stock
        comprar(99, 1)  // no existe
    ).forEach { resultado ->
        when (resultado) {
            is OperacionResultado.Exito -> println("  ✓ ${resultado.mensaje}")
            is OperacionResultado.Error -> println("  ✗ ${resultado.razon}")
        }
    }

    println()
    println("=== Fin Lección 02 — Siguiente: 03_ComposeBasics.kt (Android Studio) ===")
}
