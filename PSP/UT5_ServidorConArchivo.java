/**
 * 📖 UT5 - API REST con persistencia en archivo JSON (Java puro)
 * ===============================================================
 * Este ejercicio amplía el servidor de UT4 para guardar los datos
 * en un archivo "alumnos.json" y cargarlos al iniciar.
 *
 * 🧠 Teoría básica sobre persistencia:
 * ----------------------------------
 * • Persistencia = mantener los datos después de cerrar el programa.
 * • Usamos archivo JSON como "base de datos" para guardar alumnos.
 * • Cada vez que creamos, editamos o borramos, actualizamos el archivo.
 * • Al iniciar, cargamos los datos del archivo para tenerlos disponibles.
 * • Usamos la clase Files para leer y escribir archivos.
 * • El archivo alumnos.json se guarda junto al .java si no se indica ruta.
 *
 * 📌 Ventajas:
 * - No necesitamos bases de datos externas.
 * - 100% compatible con examen o entornos sin frameworks.
 * - Se puede probar con curl y Thunder Client como UT3 y UT4.
 *
 * 🔗 Peticiones HTTP disponibles y ejemplos:
 * -----------------------------------------
 * ▶️ GET /alumnos
 *   curl http://localhost:8080/alumnos
 *   Thunder Client: Método GET, URL http://localhost:8080/alumnos
 *
 * ▶️ GET /alumnos/{id}
 *   curl http://localhost:8080/alumnos/1
 *   Thunder Client: Método GET, URL http://localhost:8080/alumnos/1
 *
 * ▶️ POST /alumnos
 *   curl -X POST http://localhost:8080/alumnos \
 *        -d '{"nombre":"Juan","edad":20}' \
 *        -H "Content-Type: application/json"
 *   Thunder Client: Método POST, URL + body JSON con nombre y edad
 *
 * ▶️ PUT /alumnos/{id}
 *   curl -X PUT http://localhost:8080/alumnos/1 \
 *        -d '{"nombre":"Pepe","edad":21}' \
 *        -H "Content-Type: application/json"
 *   Thunder Client: Método PUT, URL con id, body JSON modificado
 *
 * ▶️ DELETE /alumnos/{id}
 *   curl -X DELETE http://localhost:8080/alumnos/1
 *   Thunder Client: Método DELETE, URL con el id
 */

// ⚙️ Imports necesarios para servidor, ficheros y estructuras
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class UT5_ServidorConArchivo {

    static Map<Integer, Alumno> bd = new HashMap<>(); // Base de datos en memoria
    static int idAuto = 1;
    static final String ARCHIVO = "alumnos.json"; // 📁 Archivo de almacenamiento persistente

    public static void main(String[] args) throws IOException {
        cargarDesdeArchivo(); // 🔁 Carga inicial de datos del archivo

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/alumnos", UT5_ServidorConArchivo::gestionar);
        server.setExecutor(null); // Ejecutores por defecto
        server.start();
        System.out.println("Servidor iniciado en http://localhost:8080/alumnos");
    }

    // 🔀 Manejo general de rutas
    static void gestionar(HttpExchange ex) throws IOException {
        String[] partes = ex.getRequestURI().getPath().split("/");
        String metodo = ex.getRequestMethod();

        if (partes.length == 2) {
            if (metodo.equals("GET")) listar(ex);
            else if (metodo.equals("POST")) crear(ex);
            else noPermitido(ex);
        } else if (partes.length == 3) {
            int id = Integer.parseInt(partes[2]);
            switch (metodo) {
                case "GET" -> obtener(ex, id);
                case "PUT" -> actualizar(ex, id);
                case "DELETE" -> eliminar(ex, id);
                default -> noPermitido(ex);
            }
        } else {
            responder(ex, 404, "Ruta inválida");
        }
    }

    // 📥 GET /alumnos
    // curl http://localhost:8080/alumnos
    // Thunder Client: método GET, URL http://localhost:8080/alumnos
    static void listar(HttpExchange ex) throws IOException {
        StringBuilder sb = new StringBuilder("[");
        for (Alumno a : bd.values()) sb.append(a.toJson()).append(",");
        if (sb.length() > 1) sb.setLength(sb.length() - 1);
        sb.append("]");
        responder(ex, 200, sb.toString());
    }

    // 📥 GET /alumnos/{id}
    // curl http://localhost:8080/alumnos/1
    // Thunder Client: método GET, URL http://localhost:8080/alumnos/1
    static void obtener(HttpExchange ex, int id) throws IOException {
        Alumno a = bd.get(id);
        if (a == null) responder(ex, 404, "No encontrado");
        else responder(ex, 200, a.toJson());
    }

    // 📤 POST /alumnos
    // curl -X POST http://localhost:8080/alumnos -d '{"nombre":"Juan","edad":20}' -H "Content-Type: application/json"
    // Thunder Client: POST, URL + body JSON con nombre y edad
    static void crear(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Alumno nuevo = Alumno.fromJson(body);
        nuevo.setId(idAuto++);
        bd.put(nuevo.getId(), nuevo);
        guardarEnArchivo();
        responder(ex, 201, nuevo.toJson());
    }

    // 🔁 PUT /alumnos/{id}
    // curl -X PUT http://localhost:8080/alumnos/1 -d '{"nombre":"Pepe","edad":21}' -H "Content-Type: application/json"
    // Thunder Client: PUT, URL con id, body JSON con datos nuevos
    static void actualizar(HttpExchange ex, int id) throws IOException {
        if (!bd.containsKey(id)) {
            responder(ex, 404, "No encontrado");
            return;
        }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Alumno modificado = Alumno.fromJson(body);
        modificado.setId(id);
        bd.put(id, modificado);
        guardarEnArchivo();
        responder(ex, 200, modificado.toJson());
    }

    // ❌ DELETE /alumnos/{id}
    // curl -X DELETE http://localhost:8080/alumnos/1
    // Thunder Client: DELETE, URL con id del alumno
    static void eliminar(HttpExchange ex, int id) throws IOException {
        if (bd.remove(id) == null) responder(ex, 404, "No encontrado");
        else {
            guardarEnArchivo();
            responder(ex, 204, "");
        }
    }

    static void noPermitido(HttpExchange ex) throws IOException {
        responder(ex, 405, "Método no permitido");
    }

    static void responder(HttpExchange ex, int status, String body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "application/json");
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    // 💾 Guardar la base de datos en archivo JSON
    static void guardarEnArchivo() throws IOException {
        StringBuilder sb = new StringBuilder("[");
        for (Alumno a : bd.values()) sb.append(a.toJson()).append(",");
        if (sb.length() > 1) sb.setLength(sb.length() - 1);
        sb.append("]");
        Files.writeString(Path.of(ARCHIVO), sb.toString(), StandardCharsets.UTF_8);
    }

    // 🔃 Leer la base de datos desde archivo JSON al arrancar
    static void cargarDesdeArchivo() {
        try {
            if (!Files.exists(Path.of(ARCHIVO))) return;
            String json = Files.readString(Path.of(ARCHIVO));
            json = json.replaceAll("[\\[\\]]", "");
            for (String entry : json.split("},")) {
                if (!entry.trim().isEmpty()) {
                    if (!entry.endsWith("}")) entry += "}";
                    Alumno a = Alumno.fromJson(entry);
                    a.setId(idAuto++);
                    bd.put(a.getId(), a);
                }
            }
        } catch (IOException e) {
            System.out.println("No se pudo cargar el archivo: " + e.getMessage());
        }
    }

    // 📦 Clase Alumno (modelo)
    static class Alumno {
        private int id;
        private String nombre;
        private int edad;

        public Alumno() {}
        public Alumno(int id, String nombre, int edad) {
            this.id = id; this.nombre = nombre; this.edad = edad;
        }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public int getEdad() { return edad; }
        public void setEdad(int edad) { this.edad = edad; }

        public String toJson() {
            return String.format("{\"id\":%d,\"nombre\":\"%s\",\"edad\":%d}", id, nombre, edad);
        }

        public static Alumno fromJson(String json) {
            Map<String, String> map = new HashMap<>();
            json = json.replaceAll("[{}\"]", "");
            for (String p : json.split(",")) {
                String[] kv = p.split(":");
                map.put(kv[0].trim(), kv[1].trim());
            }
            return new Alumno(0, map.get("nombre"), Integer.parseInt(map.get("edad")));
        }
    }
}

/*
 * 📘 UT5 - API REST con Persistencia en Archivo JSON (Java puro)
 * ====================================================================
 * En esta unidad construimos una API REST similar a UT4, pero esta vez
 * los datos de los alumnos se guardan en un archivo (alumnos.json).
 * Esto permite que los datos se mantengan al cerrar el servidor.
 *
 * 🧠 Fundamentos que se aprenden:
 * --------------------------------------------------------------------
 * ✅ Cómo funciona una API REST básica (GET, POST, PUT, DELETE)
 * ✅ Cómo se guarda información en un archivo JSON desde Java
 * ✅ Cómo se carga información de un archivo al arrancar
 * ✅ Cómo aplicar validaciones simples en los datos
 * ✅ Cómo trabajar con Strings y colecciones para simular una base de datos
 * ✅ Cómo probarlo con Thunder Client o curl
 *
 * 🧪 PRUEBAS CON THUNDER CLIENT (VS CODE):
 * ----------------------------------------
 * ✅ BASE URL → http://localhost:8080/alumnos
 *
 * ▶️ 1. POST /alumnos
 *    Crea un nuevo alumno (nombre y edad válidos)
 *    {
 *      "nombre": "Lucía",
 *      "edad": 22
 *    }
 *    ✔️ Esperado: código 201 y el alumno guardado
 *
 * ▶️ 2. GET /alumnos
 *    Devuelve todos los alumnos en formato JSON
 *    ✔️ Esperado: array con los objetos del archivo
 *
 * ▶️ 3. GET /alumnos/1
 *    Devuelve el alumno con ID 1
 *    ✔️ Esperado: objeto JSON o error 404 si no existe
 *
 * ▶️ 4. PUT /alumnos/2
 *    Actualiza el alumno con ID 2
 *    {
 *      "nombre": "Pedro",
 *      "edad": 24
 *    }
 *    ✔️ Esperado: código 200 con el alumno actualizado
 *
 * ▶️ 5. DELETE /alumnos/1
 *    Elimina el alumno con ID 1 del archivo
 *    ✔️ Esperado: código 204 (sin contenido)
 *
 * ✅ ¿QUÉ CAMBIA RESPECTO A UT4?
 * ------------------------------
 * - Alumnos se guardan en archivo, no solo en memoria
 * - Al reiniciar, se mantienen los datos (persistencia)
 * - Cada cambio actualiza automáticamente el archivo JSON
 *
 * ✅ OBJETIVO DE LA PRÁCTICA FINAL
 * -------------------------------
 * El alumno debe:
 * - Añadir validaciones de datos (nombre obligatorio, edad > 0)
 * - Añadir campo nuevo (email con validación)
 * - Hacer backup del archivo tras cada cambio
 * - Implementar GET /alumnos/menores sin crear rutas nuevas
 * - Reordenar lista al devolver alumnos (por nombre alfabético)
 *
 * 📦 ARCHIVO FINAL: alumnos.json se crea en la raíz del proyecto
 * 📁 Se puede ver el contenido manualmente desde cualquier editor
 * -------------------------------------------------------------------
 */
