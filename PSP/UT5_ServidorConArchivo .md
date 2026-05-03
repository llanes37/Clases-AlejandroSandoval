# 📘 UT5 - API REST con Persistencia en Archivos (Java Puro)

Esta unidad enseña a **implementar una API REST completa** usando Java puro y `HttpServer`, almacenando datos en un archivo JSON (`alumnos.json`) para **mantener persistencia** entre ejecuciones.

---

## 🎯 Objetivos de UT5

* Comprender el concepto de persistencia de datos en archivos.
* Leer y escribir archivos JSON con `java.nio.file.Files`.
* Integrar persistencia en un CRUD REST con `HttpServer`.
* Controlar cabeceras HTTP, estados y errores.
* Probar el servicio con **Thunder Client**.

---

## 🧠 Fundamentos de Persistencia

* **Persistencia**: conservar datos después de cerrar la aplicación.
* **Archivo JSON**: simula una base de datos ligera.
* **`Files.readString(Path)`**: lee todo el contenido del archivo.
* **`Files.writeString(Path, text, Charset)`**: escribe/actualiza el archivo.
* **Carga inicial**: al arrancar el servidor, cargar alumnos de `alumnos.json`.
* **Guardar tras cada cambio**: en métodos POST, PUT y DELETE.

---

## 🌐 Diseño de Rutas CRUD

| Ruta            | Método  | Descripción                 | Estado                         |
| --------------- | ------- | --------------------------- | ------------------------------ |
| `/alumnos`      | GET     | Listar todos los alumnos    | 200 OK                         |
| `/alumnos`      | POST    | Crear un nuevo alumno       | 201 Created                    |
| `/alumnos/{id}` | GET     | Obtener alumno por ID       | 200 OK / 404 Not Found         |
| `/alumnos/{id}` | PUT     | Actualizar alumno existente | 200 OK / 404 / 400 Bad Request |
| `/alumnos/{id}` | DELETE  | Eliminar alumno             | 204 No Content / 404           |
| `/alumnos`      | OPTIONS | Preflight CORS              | 204 No Content                 |

**Cabeceras comunes**:

* `Content-Type: application/json`
* `Accept: application/json`
* CORS: `Access-Control-Allow-Origin: *`, `Access-Control-Allow-Methods`, `Access-Control-Allow-Headers`

---

## 🔧 Estructura del Servidor y Manejador Principal

```java
// Arranque del servidor
HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
server.createContext("/alumnos", UT5::gestionarAlumnos);
server.start();

// Handler principal
public static void gestionarAlumnos(HttpExchange ex) throws IOException {
    // 1️⃣ CORS
    var headers = ex.getResponseHeaders();
    headers.add("Access-Control-Allow-Origin", "*");
    headers.add("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
    headers.add("Access-Control-Allow-Headers", "Content-Type");
    if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
        ex.sendResponseHeaders(204, -1);
        return;
    }

    // 2️⃣ Rutas y métodos
    String path = ex.getRequestURI().getPath();
    String method = ex.getRequestMethod();
    String[] parts = path.split("/");

    if (parts.length == 2) {
        if (method.equals("GET")) listar(ex);
        else if (method.equals("POST")) crear(ex);
        else metodoNoPermitido(ex);
    } else if (parts.length == 3) {
        int id = Integer.parseInt(parts[2]);
        switch (method) {
            case "GET": obtener(ex, id); break;
            case "PUT": actualizar(ex, id); break;
            case "DELETE": eliminar(ex, id); break;
            default: metodoNoPermitido(ex);
        }
    } else {
        responder(ex, 404, toJsonError("Ruta no válida"));
    }
}
```

---

## 📂 Implementación de Persistencia

### Carga Inicial

```java
static void cargarDesdeArchivo() throws IOException {
    Path file = Path.of("alumnos.json");
    if (!Files.exists(file)) return;
    String json = Files.readString(file, UTF_8);
    // parsea array JSON, crea objetos Alumno y los añade a Map
}
```

### Guardar Cambios

```java
static void guardarEnArchivo() throws IOException {
    List<String> list = bd.values().stream()
        .map(Alumno::toJson)
        .collect(Collectors.toList());
    String contenido = "[" + String.join(",", list) + "]";
    Files.writeString(Path.of("alumnos.json"), contenido, UTF_8);
}
```

---

## 👤 Modelo `Alumno`

```java
class Alumno {
    private int id;
    private String nombre;
    private int edad;

    // Validaciones en setters o constructor:
    // nombre != null && !nombre.isBlank(), edad > 0

    public String toJson() {
        return String.format("{\"id\":%d,\"nombre\":\"%s\",\"edad\":%d}", id, nombre, edad);
    }

    public static Alumno fromJson(String json) {
        // parsea JSON manualmente a Map<String,String>
        // crea Alumno y valida datos
    }
}
```

---

## ✅ Preguntas de Examen (Teoría + Respuestas)

1. **¿Qué método de `Files` se usa para guardar texto?**

   * `Files.writeString(Path, text, Charset)`.

2. **¿Cómo manejas errores 400 y 404?**

   * 400: datos inválidos en `crear` o `actualizar`.
   * 404: recurso no encontrado en `obtener` o `eliminar`.

3. **¿Por qué cargar datos al iniciar?**

   * Para que la aplicación tenga el estado previo, simulando base persistente.

4. **¿Qué formato tiene el archivo `alumnos.json`?**

   * Un array JSON: `[ {...}, {...} ]`.

5. **¿Cómo aseguras consistencia al escribir archivo?**

   * Llamar a `guardarEnArchivo()` tras cada modificación.

---

## 🧪 Ejercicios Propuestos

1. Añadir **copia de seguridad**: escribir `alumnos_backup.json` antes de guardar.
2. Incluir nuevo campo `email` con validación de formato.
3. Ruta adicional `/alumnos/buscar?nombre=X` sin crear nuevo contexto.
4. Implementar **ordenación** al listar: por nombre o edad.
5. Adaptar para **leer CSV** si existe `alumnos.csv` en vez de JSON.

---

## 📝 Consejos Finales

* Practica escribir en papel la firma de `gestionarAlumnos`.
* Memoriza los códigos HTTP: 200, 201, 204, 400, 404, 405.
* Domina parsing manual de JSON con `split` y `replaceAll`.
* Asegúrate de gestionar CORS correctamente.

---

🎓 Con este resumen dominarás la persistencia en servicios REST en Java puro, ¡prepárate para cualquier examen práctico o teórico!"
