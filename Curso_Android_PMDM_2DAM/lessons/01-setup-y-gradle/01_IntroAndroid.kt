// ==============================================================
// LECCIÓN 01 — Introducción a Android y Kotlin Básico
// Módulo: PMDM 2º DAM | Autor: Joaquín Rodríguez Llanes
// ==============================================================
//
// CÓMO EJECUTAR ESTE ARCHIVO (elige una opción):
//
//   OPCIÓN A — Desde terminal con kotlinc:
//     kotlinc 01_IntroAndroid.kt -include-runtime -d out.jar
//     java -jar out.jar
//
//   OPCIÓN B — Desde VS Code:
//     Instala la extensión "Kotlin" (fwcd)
//     Abre este archivo y pulsa el triángulo verde junto a fun main()
//
//   OPCIÓN C — Desde Android Studio o IntelliJ:
//     Clic derecho sobre el archivo → Run '01_IntroAndroid.kt'
//
// ==============================================================
// LEYENDA DE COMENTARIOS (la misma en todo el curso):
//   //! → Sección importante
//   // ? → Explicación teórica
//   // * → Buena práctica / consejo
//   // TODO → Ejercicio que debes completar tú
// ==============================================================

fun main() {
    println("============================================")
    println("  LECCIÓN 01 — Introducción a Android")
    println("  Módulo PMDM 2º DAM")
    println("============================================")
    println()

    seccion1_Variables()
    seccion2_ControlFlujo()
    seccion3_Funciones()
    seccion4_NullSafetyIntro()
    seccion5_MiniProyecto()
}

// ==============================================================
//! SECCIÓN 1: Variables y Tipos
// ==============================================================

fun seccion1_Variables() {
    println("--- SECCIÓN 1: Variables y Tipos ---")
    println()

    // ? val = valor inmutable (como final en Java). Úsalo siempre que puedas.
    val nombre: String = "Android"
    val version: Int = 14
    val precio: Double = 0.0
    val esGratis: Boolean = true

    // ? var = variable mutable. Úsalo solo cuando el valor cambia.
    var intentos: Int = 0
    intentos = 3

    // ? Kotlin infiere el tipo automáticamente — no siempre hace falta escribirlo
    val ciudad = "Madrid"       // Kotlin sabe que es String
    val pi = 3.14159            // Kotlin sabe que es Double
    val activo = true           // Kotlin sabe que es Boolean

    // ? String templates: usa $ para insertar variables dentro de un String
    println("Nombre: $nombre")
    println("Versión Android: $version")
    println("Ciudad: $ciudad")
    println("Intentos: $intentos")

    // ? Para expresiones más complejas usa ${ }
    println("¿Es gratis? ${if (esGratis) "Sí" else "No"}")
    println("Pi aproximado: ${String.format("%.2f", pi)}")
    println()

    // * Convención Kotlin: nombres en camelCase, constantes en SCREAMING_SNAKE_CASE
    val MAX_INTENTOS = 5
    println("Máximo de intentos permitidos: $MAX_INTENTOS")
    println()

    // TODO 1: Declara una variable con tu nombre y otra con tu edad.
    //         Imprime: "Hola, me llamo [nombre] y tengo [edad] años."
    // val miNombre = "..."
    // val miEdad = ...
    // println("Hola, me llamo $miNombre y tengo $miEdad años.")
}

// ==============================================================
//! SECCIÓN 2: Control de Flujo
// ==============================================================

fun seccion2_ControlFlujo() {
    println("--- SECCIÓN 2: Control de Flujo ---")
    println()

    // ? if/else en Kotlin puede usarse como expresión (devuelve valor)
    val nota = 7
    val calificacion = if (nota >= 9) "Sobresaliente"
                       else if (nota >= 7) "Notable"
                       else if (nota >= 5) "Aprobado"
                       else "Suspenso"

    println("Nota: $nota → Calificación: $calificacion")

    // ? when es el switch de Kotlin, pero mucho más potente
    val diaSemana = 3
    val nombreDia = when (diaSemana) {
        1 -> "Lunes"
        2 -> "Martes"
        3 -> "Miércoles"
        4 -> "Jueves"
        5 -> "Viernes"
        6, 7 -> "Fin de semana"
        else -> "Día inválido"
    }
    println("Día $diaSemana: $nombreDia")

    // ? when también funciona sin argumento (sustituye a if/else if encadenados)
    val temperatura = 28
    val descripcion = when {
        temperatura < 0  -> "Bajo cero"
        temperatura < 15 -> "Frío"
        temperatura < 25 -> "Templado"
        temperatura < 35 -> "Caluroso"
        else             -> "Muy caluroso"
    }
    println("Temperatura: $temperatura°C → $descripcion")
    println()

    // ? Bucles
    println("Bucle for básico:")
    for (i in 1..5) {
        print("$i ")
    }
    println()

    println("Bucle for con paso de 2:")
    for (i in 0..10 step 2) {
        print("$i ")
    }
    println()

    println("Bucle for descendente:")
    for (i in 5 downTo 1) {
        print("$i ")
    }
    println()

    // ? while
    var contador = 0
    while (contador < 3) {
        println("Intento ${contador + 1}")
        contador++
    }
    println()

    // TODO 2: Usa when para determinar el tipo de dispositivo Android
    //         según su tamaño de pantalla (en pulgadas):
    //         < 5" → "Teléfono compacto"
    //         5 a 6.5" → "Teléfono estándar"
    //         6.5 a 9" → "Teléfono grande / phablet"
    //         > 9" → "Tablet"
    // val pulgadas = 6.1
    // val tipo = when { ... }
    // println("$pulgadas\" → $tipo")
}

// ==============================================================
//! SECCIÓN 3: Funciones
// ==============================================================

fun seccion3_Funciones() {
    println("--- SECCIÓN 3: Funciones ---")
    println()

    // ? Función básica con parámetros y return
    fun sumar(a: Int, b: Int): Int {
        return a + b
    }

    // ? Función de una sola línea (expression body)
    fun multiplicar(a: Int, b: Int): Int = a * b

    println("3 + 4 = ${sumar(3, 4)}")
    println("3 × 4 = ${multiplicar(3, 4)}")

    // ? Parámetros con valor por defecto
    fun saludar(nombre: String, saludo: String = "Hola") {
        println("$saludo, $nombre!")
    }

    saludar("Joaquín")             // usa "Hola" por defecto
    saludar("Ana", "Buenos días")  // sobrescribe el saludo

    // ? Named parameters: puedes llamar por nombre, sin importar el orden
    fun configurarApp(nombre: String, version: Int, debug: Boolean = false) {
        println("App: $nombre | Versión: $version | Debug: $debug")
    }

    configurarApp(nombre = "MiApp", version = 1, debug = true)
    configurarApp(version = 2, nombre = "OtraApp")  // orden diferente

    // ? Funciones que devuelven Unit (equivalente a void en Java)
    fun imprimirSeparador(caracter: Char = '-', veces: Int = 30) {
        println(caracter.toString().repeat(veces))
    }

    imprimirSeparador()
    imprimirSeparador('=', 20)
    println()

    // TODO 3: Escribe una función que reciba una temperatura en Celsius
    //         y devuelva la temperatura en Fahrenheit.
    //         Fórmula: F = (C × 9/5) + 32
    //         Pruébala con 0°C (→32°F), 100°C (→212°F), 37°C (→98.6°F)
    // fun celsiusAFahrenheit(celsius: Double): Double = ...
    // println("0°C = ${celsiusAFahrenheit(0.0)}°F")

    // TODO 4: Escribe una función que reciba dos Strings (nombre y apellido)
    //         y devuelva el nombre completo con la primera letra de cada uno en mayúscula.
    //         Por defecto, el apellido debe ser "Desconocido".
    // fun nombreCompleto(nombre: String, apellido: String = "Desconocido"): String = ...
    // println(nombreCompleto("juan", "garcía"))  // → "Juan García"
    // println(nombreCompleto("maría"))            // → "María Desconocido"
}

// ==============================================================
//! SECCIÓN 4: Null Safety — Introducción
// ==============================================================

fun seccion4_NullSafetyIntro() {
    println("--- SECCIÓN 4: Null Safety ---")
    println()

    // ? En Kotlin, por defecto NADA puede ser null
    // val nombre: String = null  // ERROR de compilación — ¡Kotlin no lo permite!

    // ? Para permitir null, añade ? al tipo
    val nombreOpcional: String? = null
    val otrNombre: String? = "Android"

    // ? Safe call (?.) — accede al valor solo si no es null
    println("Longitud nombreOpcional: ${nombreOpcional?.length}")   // imprime null (no explota)
    println("Longitud otrNombre: ${otrNombre?.length}")              // imprime 7

    // ? Elvis operator (?:) — valor por defecto si es null
    val longitud = nombreOpcional?.length ?: 0
    println("Longitud con Elvis: $longitud")  // imprime 0

    val nombreFinal = nombreOpcional ?: "Usuario desconocido"
    println("Nombre final: $nombreFinal")

    // ? let — ejecuta un bloque solo si el valor NO es null
    nombreOpcional?.let {
        println("Este mensaje NO se imprime porque nombreOpcional es null")
    }

    otrNombre?.let { nombre ->
        println("El nombre '$nombre' tiene ${nombre.length} caracteres")
    }

    // * Evita usar !! (non-null assertion) — lanza NullPointerException si es null
    // * Úsalo SOLO cuando estés 100% seguro de que no puede ser null
    // * En Android es casi siempre una señal de mal diseño
    println()

    // ? Función que devuelve null
    fun buscarUsuario(id: Int): String? {
        return if (id == 1) "Joaquín" else null
    }

    val usuario1 = buscarUsuario(1)
    val usuario2 = buscarUsuario(99)

    println("Usuario 1: ${usuario1 ?: "no encontrado"}")
    println("Usuario 2: ${usuario2 ?: "no encontrado"}")
    println()

    // TODO 5: Tienes una función que puede devolver null.
    //         Llámala con id = 5 y guarda el resultado.
    //         Si es null, imprime "Sin datos". Si tiene valor, imprime su longitud.
    fun obtenerDato(id: Int): String? {
        return if (id % 2 == 0) "dato_$id" else null
    }
    // val dato = obtenerDato(5)
    // ... completa el resto usando ?: o let
}

// ==============================================================
//! SECCIÓN 5: Mini Proyecto — Calculadora de notas
// ==============================================================

fun seccion5_MiniProyecto() {
    println("--- SECCIÓN 5: Mini Proyecto ---")
    println("--- Calculadora de nota final ---")
    println()

    // ? Datos de ejemplo de un alumno
    val alumno = "Ana García"
    val notaExamen = 6.5
    val notaProyecto = 8.0
    val notaParticipacion = 7.0

    // ? Pesos de cada componente
    val pesoExamen = 0.5         // 50%
    val pesoProyecto = 0.3       // 30%
    val pesoParticipacion = 0.2  // 20%

    // TODO 6: Calcula la nota final ponderada
    //         Fórmula: (notaExamen * pesoExamen) + (notaProyecto * pesoProyecto) + (notaParticipacion * pesoParticipacion)
    // val notaFinal = ...
    // println("Alumno: $alumno")
    // println("Nota final: ${"%.2f".format(notaFinal)}")

    // TODO 7: Usa when para determinar la calificación:
    //         [9, 10]  → "Sobresaliente (MH si es 10)"
    //         [7, 9)   → "Notable"
    //         [6, 7)   → "Bien"
    //         [5, 6)   → "Suficiente"
    //         [0, 5)   → "Insuficiente"
    // val calificacion = when { ... }
    // println("Calificación: $calificacion")
    // println("¿Aprobado? ${if (notaFinal >= 5) "Sí" else "No"}")

    // Solución de ejemplo (sin TODO):
    val notaFinal = (notaExamen * pesoExamen) + (notaProyecto * pesoProyecto) + (notaParticipacion * pesoParticipacion)
    val calificacion = when {
        notaFinal >= 9 -> "Sobresaliente"
        notaFinal >= 7 -> "Notable"
        notaFinal >= 6 -> "Bien"
        notaFinal >= 5 -> "Suficiente"
        else           -> "Insuficiente"
    }

    println("Alumno: $alumno")
    println("  Examen (50%):        $notaExamen")
    println("  Proyecto (30%):      $notaProyecto")
    println("  Participación (20%): $notaParticipacion")
    println("  ─────────────────────────────")
    println("  NOTA FINAL:          ${"%.2f".format(notaFinal)}")
    println("  CALIFICACIÓN:        $calificacion")
    println()
    println("=== Fin Lección 01 — Siguiente: 02_KotlinEssentials.kt ===")
}
