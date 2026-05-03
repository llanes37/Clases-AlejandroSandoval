# 📘 UT4 - API REST en Java Puro con HttpServer (Resumen completo para el examen)

Esta unidad explica cómo implementar una API REST completamente funcional sin frameworks, solo con Java y la clase `HttpServer`. Es ideal para el examen de PSP donde no se pueden usar Spring Boot.

---

## ✅ OBJETIVOS DE UT4

* Construir un servidor HTTP embebido en Java.
* Implementar rutas dinámicas para CRUD de la entidad `Alumno`.
* Leer y escribir JSON manualmente sin librerías externas.
* Controlar cabeceras HTTP, códigos de estado y errores.
* Probar y depurar con Thunder Client.

---

## 🔧 CLASES Y METODOS CLAVE

| Clase / Método                        | Función                                                                       |
| ------------------------------------- | ----------------------------------------------------------------------------- |
| `HttpServer`                          | Crea servidor HTTP embebido y escucha peticiones en un puerto.                |
| `createContext(path, handler)`        | Define ruta y asigna método de gestión.                                       |
| `HttpExchange`                        | Representa petición+respuesta: permite acceder a método, URI, headers y body. |
| `getRequestMethod()`                  | Devuelve método HTTP (`GET`, `POST`, `PUT`, `DELETE`, `OPTIONS`).             |
| `getRequestURI()`                     | Obtiene URI completa (ruta y query params).                                   |
| `getResponseHeaders()`                | Permite añadir cabeceras a la respuesta (ej. `Content-Type`).                 |
| `sendResponseHeaders(status, length)` | Envía código y longitud del body.                                             |
| `getRequestBody()`                    | Stream de bytes con el JSON de entrada (POST/PUT).                            |
| `getResponseBody()`                   | Stream para escribir la respuesta al cliente.                                 |

---

## 🌐 RUTAS Y CRUD COMPLETO

### 1️⃣ GET `/alumnos`

* **Descripción:** Lista todos los alumnos.
* **Cabeceras utilizadas:**

  * `Accept: application/json`
* **Código de estado:** 200 OK
* **Ejemplo de cuerpo de respuesta:**

```json
[
  {"id":1,"nombre":"Ana","edad":20},
  {"id":2,"nombre":"Luis","edad":22}
]
```

### 2️⃣ GET `/alumnos/{id}`

* **Descripción:** Obtiene un alumno por su ID.
* **Cabeceras:** `Accept: application/json`
* **Códigos de estado:**

  * 200 OK (si existe)
  * 404 Not Found (si no existe)
* **Ejemplo de 404:**

```json
{"error":"Alumno no encontrado"}
```

### 3️⃣ POST `/alumnos`

* **Descripción:** Crea un nuevo alumno.
* **Cabeceras:**

  * `Content-Type: application/json`
  * `Accept: application/json`
* **Cuerpo de petición:**

```json
{"nombre":"María","edad":19}
```

* **Códigos de estado:**

  * 201 Created
  * 400 Bad Request (datos inválidos)
* **Ejemplo de validación:**

```json
{"error":"Edad debe ser mayor que 0"}
```

### 4️⃣ PUT `/alumnos/{id}`

* **Descripción:** Actualiza un alumno existente.
* **Cabeceras:**

  * `Content-Type: application/json`
  * `Accept: application/json`
* **Códigos de estado:**

  * 200 OK
  * 400 Bad Request
  * 404 Not Found

### 5️⃣ DELETE `/alumnos/{id}`

* **Descripción:** Elimina un alumno.
* **Códigos de estado:**

  * 204 No Content (éxito)
  * 404 Not Found

### 6️⃣ OPTIONS `/alumnos` y `/alumnos/{id}`

* **Descripción:** Permite CORS y preflight.
* **Cabeceras de respuesta:**

  * `Access-Control-Allow-Origin: *`
  * `Access-Control-Allow-Methods: GET,POST,PUT,DELETE,OPTIONS`
  * `Access-Control-Allow-Headers: Content-Type`
* **Código de estado:** 204 No Content

---

## 🚧 ESTRUCTURA DEL HANDLER PRINCIPAL

```java
public static void gestionarAlumnos(HttpExchange ex) throws IOException {
    // CORS
    var headers = ex.getResponseHeaders();
    headers.add("Access-Control-Allow-Origin", "*");
    headers.add("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
    headers.add("Access-Control-Allow-Headers", "Content-Type");
    if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
        ex.sendResponseHeaders(204, -1);
        return;
    }

    String path = ex.getRequestURI().getPath();
    String method = ex.getRequestMethod();
    String[] partes = path.split("/");

    if (partes.length == 2) {
        if (method.equals("GET")) listar(ex);
        else if (method.equals("POST")) crear(ex);
        else metodoNoPermitido(ex);
    } else if (partes.length == 3) {
        int id = Integer.parseInt(partes[2]);
        switch (method) {
            case "GET": obtener(ex, id); break;
            case "PUT": actualizar(ex, id); break;
            case "DELETE": eliminar(ex, id); break;
            default: metodoNoPermitido(ex);
        }
    } else {
        responder(ex, 404, jsonError("Ruta no válida"));
    }
}
```

---

## 🛠️ IMPLEMENTACIÓN DE MÉTODOS CRUD

*(Cada método usa `responder(ex, status, body)` para centralizar respuestas.)*

* **listar(ex):** recorre map, construye array JSON.
* **obtener(ex, id):** busca y devuelve alumno o 404.
* **crear(ex):** parsea JSON, valida, asigna ID, guarda.
* **actualizar(ex, id):** valida existencia, parsea y reemplaza.
* **eliminar(ex, id):** quita del map.

---

## ✅ PREGUNTAS TÍPICAS DE EXAMEN (TEORÍA y RESPUESTA)

1. **¿Qué hace HttpServer.create?**

   * Crea un servidor embebido en el puerto indicado.

2. **¿Por qué separo rutas con split("/")?**

   * Para distinguir `/alumnos` de `/alumnos/{id}`.

3. **Explica CORS y por qué añadimos Access-Control-Allow-* en las respuestas.*\*

   * Permite llamadas desde frontend en dominios distintos.

4. **¿Qué código se usa para indicar "No Content"?**

   * 204\.

5. **¿Cómo se valida JSON manualmente sin librerías?**

   * Leemos el body, quitamos {, }, " y usamos split(:,). Map.

---

## 🎯 EJERCICIOS DE PRÁCTICA AVANZADA

1. **Validaciones extra**: En `crear`/`actualizar`, añadir validación de `nombre` y `edad`.
2. **Campo `email`**: Modificar modelo `Alumno` para incluir y validar `email`.
3. **Subruta `/alumnos/menores`**: Filtrar alumnos con `edad < 18` sin crear nuevo contexto.
4. **Ordenar lista**: En `listar`, devolver alumnos ordenados por nombre alfabéticamente.
5. **Persistencia temporal**: Guardar el map en un archivo JSON después de cada operación.
6. **Logs**: Registrar cada petición en un archivo `server.log`.

---

## 📝 CONSEJOS PARA EL EXAMEN

* Practica escribir a mano la firma de `gestionarAlumnos` y la lógica de routing.
* Memoriza los códigos HTTP más comunes: 200, 201, 204, 400, 404, 405.
* Ensaya parsing manual de JSON en papel para mostrar comprensión.
* Familiarízate con Thunder Client para pruebas rápidas.
* Destaca en tu respuesta la gestión de errores y CORS.

---

🎓 ¡Con este texto dominarás UT4 y estarás preparado para cualquier pregunta práctica o teórica en el examen!""
