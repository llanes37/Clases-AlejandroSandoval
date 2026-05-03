/* 
 * 📘 ¿Qué se estudia en UT4?
 * -------------------------------------------------------
 * En esta unidad implementamos una API REST completa utilizando
 * únicamente Java puro (sin frameworks como Spring Boot) mediante
 * la clase HttpServer incluida en el JDK. Esto permite entender
 * los fundamentos del protocolo HTTP y cómo funciona REST por debajo.
 *
 * 🔍 Conceptos clave:
 * -------------------------------------------------------
 * ✅ API REST: conjunto de rutas que responden a peticiones HTTP.
 * ✅ CRUD: operaciones básicas Create, Read, Update, Delete.
 * ✅ HttpExchange: clase para manejar cada solicitud/respuesta HTTP.
 * ✅ HttpServer: servidor HTTP embebido nativo de Java.
 * ✅ JSON manual: simulamos JSON usando String.format y split.
 * ✅ Body de petición: lectura de datos enviados con POST o PUT.
 * ✅ Rutas dinámicas: se interpreta el path para determinar acciones.
 * ✅ Métodos HTTP: GET (leer), POST (crear), PUT (modificar), DELETE (eliminar).
 * ✅ Cabeceras y códigos de estado HTTP: 200, 201, 204, 404, 405, etc.
 *
 * 🧠 ¿Por qué es importante?
 * -------------------------------------------------------
 * - Permite entender REST sin depender de frameworks externos.
 * - Sienta las bases para proyectos más avanzados (Spring Boot, Node.js).
 * - Entrena la lógica de backend y el tratamiento de rutas y datos.
 * - Ayuda a desarrollar pruebas con herramientas como curl o Thunder Client.
 *
 * Este archivo contiene:
 * - 🌐 Un servidor HTTP funcional en el puerto 8080.
 * - ✏️ Un CRUD completo para una entidad "Alumno".
 * - 🧪 Pruebas posibles con curl y Thunder Client.
 * - 🧠 Comentarios y teoría útil para el examen.
 * - 🎯 Ejercicios propuestos para ampliar y practicar.
 
 * =======================================================
 * Este ejercicio implementa un servidor HTTP funcional en Java
 * que expone una API REST para gestionar una lista de alumnos.
 * 
 * Incluye teoría, explicaciones línea por línea y ejercicios finales.
 *
 * Se aprende a:
 * - Crear un servidor REST con Java sin frameworks.
 * - Implementar CRUD (GET, POST, PUT, DELETE).
 * - Simular JSON de entrada/salida sin librerías externas.
 * - Usar colecciones como almacenamiento en memoria. */
 
import com.sun.net.httpserver.*; // 📦 Librería nativa de Java para crear servidores HTTP
import java.io.*;                // 📦 Para leer/escribir datos
import java.net.InetSocketAddress; // 🌐 Para definir puerto de escucha
import java.nio.charset.StandardCharsets; // 🧵 Para codificación de caracteres
import java.util.*;             // 📚 Para usar HashMap, List, etc.

public class UT4_ServidorAlumnos {

    // 🧠 Base de datos en memoria (clave = ID, valor = Alumno)
    static Map<Integer, Alumno> bd = new HashMap<>();
    static int idAuto = 1; // 🔢 Autoincremento de IDs

    public static void main(String[] args) throws IOException {
        // 🌐 Creamos el servidor en el puerto 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // 📍 Ruta principal para alumnos
        server.createContext("/alumnos", UT4_ServidorAlumnos::gestionarAlumnos);

        server.setExecutor(null); // 🔄 Usa el executor por defecto
        server.start(); // ▶️ Arranca el servidor

        System.out.println("Servidor escuchando en http://localhost:8080/alumnos");
    }

    // 🔀 Gestiona todas las rutas: GET/POST/PUT/DELETE
// ------------------------------------------------------------
// 📌 Este método se encarga de identificar la ruta accedida y el tipo de método HTTP recibido
//    y redirigir la ejecución al método correspondiente (listar, crear, obtener, actualizar o eliminar).
//
// 📍 Ejemplos de rutas posibles:
// - GET /alumnos → lista todos los alumnos
// - POST /alumnos → crea uno nuevo
// - GET /alumnos/1 → obtiene el alumno con ID 1
// - PUT /alumnos/1 → actualiza los datos del alumno con ID 1
// - DELETE /alumnos/1 → elimina el alumno con ID 1
//
// 🔍 Este método extrae el path y lo divide con split("/") para saber cuántos elementos tiene la ruta:
// - Si tiene 2 → es la ruta base /alumnos
// - Si tiene 3 → incluye un ID, por ejemplo /alumnos/2
//
// 🔁 Según el método HTTP (GET, POST, etc.) llama a la función correspondiente.
    public static void gestionarAlumnos(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath(); // 📄 /alumnos o /alumnos/1
        String method = ex.getRequestMethod();      // 📥 GET, POST, etc.
        String[] partes = path.split("/");

        if (partes.length == 2) { // 📍 /alumnos
            if (method.equals("GET")) listar(ex);
            else if (method.equals("POST")) crear(ex);
            else noPermitido(ex);
        } else if (partes.length == 3) { // 📍 /alumnos/{id}
            int id = Integer.parseInt(partes[2]);
            switch (method) {
                case "GET" -> obtener(ex, id);
                case "PUT" -> actualizar(ex, id);
                case "DELETE" -> eliminar(ex, id);
                default -> noPermitido(ex);
            }
        } else {
            responder(ex, 404, "Ruta no válida");
        }
    }

    // 📤 GET /alumnos
    // curl http://localhost:8080/alumnos
    // Thunder: método GET, URL http://localhost:8080/alumnos
    // 📤 GET /alumnos
// ------------------------------------------------------------
// ▶️ ¿Qué hace este método?
// Este método devuelve una lista de todos los alumnos registrados en formato JSON.
// Recorre el mapa en memoria, convierte cada alumno a JSON y construye una lista tipo [ {...}, {...} ]
// Luego la envía como respuesta con código HTTP 200.
static void listar(HttpExchange ex) throws IOException {
        StringBuilder sb = new StringBuilder("[");
        for (Alumno a : bd.values()) {
            sb.append(a.toJson()).append(",");
        }
        if (sb.length() > 1) sb.setLength(sb.length() - 1); // 🧹 Elimina coma final
        sb.append("]");
        responder(ex, 200, sb.toString());
    }

    // 📥 GET /alumnos/{id}
    // curl http://localhost:8080/alumnos/1
    // Thunder: método GET, URL http://localhost:8080/alumnos/1
    // 📥 GET /alumnos/{id}
// ------------------------------------------------------------
// ▶️ ¿Qué hace este método?
// Este método busca un alumno por su ID en el mapa de datos.
// Si lo encuentra, lo convierte a JSON y lo devuelve con código 200.
// Si no lo encuentra, devuelve un mensaje con código 404 (no encontrado).
static void obtener(HttpExchange ex, int id) throws IOException {
        Alumno a = bd.get(id);
        if (a == null) responder(ex, 404, "No encontrado");
        else responder(ex, 200, a.toJson());
    }

    // 📤 POST /alumnos
    // curl -X POST http://localhost:8080/alumnos -d '{"nombre":"Juan","edad":20}' -H "Content-Type: application/json"
    // Thunder: método POST, URL http://localhost:8080/alumnos, body JSON con nombre y edad
    // 📤 POST /alumnos
// ------------------------------------------------------------
// ▶️ ¿Qué hace este método?
// Este método recibe un JSON en el cuerpo de la petición,
// lo convierte a un objeto Alumno, le asigna un ID autoincrementado,
// lo guarda en el mapa y lo devuelve como respuesta con código 201 (creado).
static void crear(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Alumno nuevo = Alumno.fromJson(body);
        nuevo.setId(idAuto++); // 🆔 Asigna ID automáticamente
        bd.put(nuevo.getId(), nuevo);
        responder(ex, 201, nuevo.toJson());
    }

    // 🔁 PUT /alumnos/{id}
    // curl -X PUT http://localhost:8080/alumnos/1 -d '{"nombre":"Ana","edad":22}' -H "Content-Type: application/json"
    // Thunder: método PUT, URL http://localhost:8080/alumnos/1, body JSON con los datos nuevos
    // 🔁 PUT /alumnos/{id}
// ------------------------------------------------------------
// ▶️ ¿Qué hace este método?
// Este método busca un alumno existente por su ID.
// Si lo encuentra, reemplaza su contenido con los nuevos datos recibidos en el body.
// Si no lo encuentra, devuelve error 404.
static void actualizar(HttpExchange ex, int id) throws IOException {
        Alumno antiguo = bd.get(id);
        if (antiguo == null) {
            responder(ex, 404, "No encontrado");
            return;
        }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Alumno nuevo = Alumno.fromJson(body);
        nuevo.setId(id);
        bd.put(id, nuevo);
        responder(ex, 200, nuevo.toJson());
    }

    // ❌ DELETE /alumnos/{id}
    // curl -X DELETE http://localhost:8080/alumnos/1
    // Thunder: método DELETE, URL http://localhost:8080/alumnos/1
    // ❌ DELETE /alumnos/{id}
// ------------------------------------------------------------
// ▶️ ¿Qué hace este método?
// Elimina un alumno si existe, basándose en su ID.
// Devuelve 204 si fue eliminado, o 404 si no se encontró.
static void eliminar(HttpExchange ex, int id) throws IOException {
        if (bd.remove(id) == null) responder(ex, 404, "No encontrado");
        else responder(ex, 204, "");
    }

    // ⚠️ Método no permitido
    static void noPermitido(HttpExchange ex) throws IOException {
        responder(ex, 405, "Método no permitido");
    }

    // 📤 Envía la respuesta al cliente
    // 📤 Envía la respuesta al cliente
// ------------------------------------------------------------
// ▶️ ¿Qué hace este método?
// Construye y envía la respuesta HTTP al cliente:
// - Incluye código de estado (200, 404, etc.)
// - Añade cabecera de tipo Content-Type
// - Escribe el cuerpo con el contenido en bytes UTF-8
static void responder(HttpExchange ex, int status, String body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "application/json");
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length);
        OutputStream os = ex.getResponseBody();
        os.write(bytes);
        os.close();
    }

    // 🧾 Clase interna Alumno (modelo)
    static class Alumno {
        private int id;
        private String nombre;
        private int edad;

        public Alumno() {}

       public Alumno(int id, String nombre, int edad) {
    if (nombre == null || nombre.isBlank()) {
        throw new IllegalArgumentException("El nombre es obligatorio");
    }
    if (edad <= 0) {
        throw new IllegalArgumentException("La edad debe ser mayor que 0");
        
    }

    this.id = id;
    this.nombre = nombre;
    this.edad = edad;
}

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public int getEdad() { return edad; }
        public void setEdad(int edad) { this.edad = edad; }

        // 🔁 Convertir a JSON manualmente
        public String toJson() {
            return String.format("{\"id\":%d,\"nombre\":\"%s\",\"edad\":%d}", id, nombre, edad);
        }

        // 🔁 Crear objeto desde un JSON plano
        public static Alumno fromJson(String json) {
            Map<String, String> map = new HashMap<>();
            json = json.replaceAll("[{}\"]", "");
            for (String pair : json.split(",")) {
                String[] kv = pair.split(":");
                map.put(kv[0].trim(), kv[1].trim());
            }
            return new Alumno(0, map.get("nombre"), Integer.parseInt(map.get("edad")));
        }
    }
}

/*
 * 🧪 PRÁCTICA COMPLETA · GESTIÓN DE ALUMNOS (Java REST sin frameworks)
 * =======================================================================
 * Esta práctica está pensada para dominar el CRUD completo, validar entradas,
 * añadir nuevas rutas REST y simular una API real usando solo Java puro.
 *
 * 💡 Usa Thunder Client o curl para probar cada endpoint.
 * -----------------------------------------------------------------------
 *
 * 🟢 ETAPA 1: Insertar varios alumnos usando POST
 * ----------------------------------------------
 * ▶️ POST /alumnos
 * {
 *   "nombre": "Lucía",
 *   "edad": 21
 * }
 *
 * ▶️ POST /alumnos
 * {
 *   "nombre": "Carlos",
 *   "edad": 17
 * }
 *
 * ▶️ POST /alumnos
 * {
 *   "nombre": "Marta",
 *   "edad": 23
 * }
 *
 * ✔️ Esperado: código 201 y alumno creado con ID.
 *
 * 📌 Nota: si reinicias el servidor, los datos se pierden (almacenamiento en memoria).
 *
 * 🔁 ETAPA 2: Consultar y modificar alumnos
 * ----------------------------------------
 * ▶️ GET /alumnos
 *    ✔️ Devuelve todos los alumnos registrados.
 *
 * ▶️ GET /alumnos/2
 *    ✔️ Devuelve solo el alumno con ID 2.
 *    ❌ Si no existe, devuelve código 404.
 *
 * ▶️ PUT /alumnos/2
 * {
 *   "nombre": "Carlos García",
 *   "edad": 18
 * }
 * ✔️ Actualiza datos del alumno 2.
 *
 * ▶️ DELETE /alumnos/1
 * ✔️ Elimina el alumno con ID 1. Código 204.
 *
 * ⚠️ ETAPA 3: Validaciones del modelo Alumno
 * ------------------------------------------
 * ✅ Objetivo: evitar que se creen o actualicen alumnos con datos inválidos.
 *
 * ✏️ Añade en la clase `Alumno`:
 * - Validar que `edad > 0`
 * - Validar que `nombre` no esté vacío
 *
 * 🔁 PRUEBAS:
 * ❌ POST sin nombre:
 * {
 *   "edad": 20
 * }
 * ✔️ Esperado: código 400 con mensaje "Nombre obligatorio"
 *
 * ❌ POST con edad negativa:
 * {
 *   "nombre": "Juan",
 *   "edad": -5
 * }
 * ✔️ Esperado: código 400 con mensaje "Edad no válida"
 *
 * 🆕 ETAPA 4: Nueva ruta GET /alumnos/menores
 * -------------------------------------------
 * ✅ Objetivo: devolver solo los alumnos con edad < 18
 *
 * 🔧 Código sugerido:
 * if (partes.length == 3 && partes[2].equals("menores") && method.equals("GET")) {
 *     List<String> menores = new ArrayList<>();
 *     for (Alumno a : bd.values())
 *         if (a.getEdad() < 18) menores.add(a.toJson());
 *     responder(ex, 200, "[" + String.join(",", menores) + "]");
 *     return;
 * }
 *
 * ▶️ GET /alumnos/menores
 * ✔️ Devuelve array con los alumnos menores de edad.
 *
 * 🎁 BONUS: añadir campo "email"
 * -------------------------------
 * - Modifica la clase `Alumno` para incluir `String email`.
 * - Valida que no esté vacío y contenga `@`.
 * - Asegúrate de actualizar `toJson()` y `fromJson()`.
 /*
 * 🔧 ETAPA EXTRA: Ampliar funcionalidades sin crear nuevas rutas
 * ===============================================================
 * En esta etapa no se crean rutas nuevas, sino que se modifica el
 * comportamiento de las rutas ya existentes para probar nuevas ideas.
 *
 * 🔁 MODIFICACIÓN 1: Validaciones más estrictas al CREAR/ACTUALIZAR
 * -----------------------------------------------------------------
 * 📍 Cambia el método `fromJson()` en la clase Alumno para que:
 * - No permita edad menor o igual a 0
 * - No permita nombre vacío
 *
 * ✔️ Resultado esperado:
 * Si envías datos inválidos en POST o PUT, el servidor responderá
 * con código 400 y un mensaje explicativo.

 * 🔁 MODIFICACIÓN 2: Añadir campo "email" SIN CAMBIAR RUTAS
 * -----------------------------------------------------------
 * 📍 Paso 1: Añade en la clase Alumno:
 *   - Un nuevo campo `String email`
 *   - Validación: que contenga `@` y no esté vacío
 *
 * 📍 Paso 2: Modifica:
 *   - `toJson()` para que incluya el email
 *   - `fromJson()` para leer `email` del body JSON
 *
 * 📍 Paso 3: Ahora puedes usar POST /alumnos y PUT /alumnos/{id}
 * con un JSON como este:
 * {
 *   "nombre": "Laura",
 *   "edad": 25,
 *   "email": "laura@email.com"
 * }
 *
 * 🧪 Pruebas:
 * ❌ POST sin email o sin @
 * {
 *   "nombre": "Pepe",
 *   "edad": 22,
 *   "email": "pepemail.com"
 * }
 * ✔️ Error 400: "Email inválido"
 *
 * 🔁 MODIFICACIÓN 3: Cambiar el método GET /alumnos para que también permita filtrar por nombre
 * ---------------------------------------------------------------------------------------------
 * 📍 Añade este código en el método `listar()`:
 *
 * // Si hay query param ?nombre=xxx, se filtra por coincidencia parcial en el nombre
 * String query = ex.getRequestURI().getQuery();
 * if (query != null && query.contains("nombre=")) {
 *     Map<String, String> params = queryToMap(query);
 *     String nombreFiltro = params.getOrDefault("nombre", "").toLowerCase();
 *     for (Alumno a : bd.values()) {
 *         if (a.getNombre().toLowerCase().contains(nombreFiltro)) {
 *             lista.add(a.toJson());
 *         }
 *     }
 * } else {
 *     for (Alumno a : bd.values()) lista.add(a.toJson());
 * }
 *
 * ▶️ GET /alumnos?nombre=car
 * ✔️ Devuelve alumnos cuyo nombre contiene "car" (como Carlos o Ricardo)
 *
 * 🧠 ¿Por qué es útil?
 * --------------------
 * - Permite extender funcionalidades sin romper rutas anteriores.
 * - Da más poder al frontend para buscar o validar.
 * - Facilita la evolución hacia APIs más dinámicas.
 *
 * 🧪 RECUERDA: Todo esto se prueba desde Thunder Client con las mismas rutas:
 *   - POST /alumnos
 *   - PUT /alumnos/{id}
 *   - GET /alumnos
 *
 * ✅ Con esto mejoras tu API sin tocar los endpoints.


 * 🧠 CONCLUSIÓN
 * -------------
 * Esta práctica te permite entender en profundidad:
 * ✅ Cómo funciona REST sin frameworks.
 * ✅ Validar datos en el modelo manualmente.
 * ✅ Usar HttpExchange para gestionar peticiones.
 * ✅ Crear y probar rutas REST en Java puro.
 *
 * 💾 Futuro: puedes evolucionar este proyecto a Spring Boot y persistencia con base de datos.
 */

