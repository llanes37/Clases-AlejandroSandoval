# 📘 UT3 - API REST SIN SPRING (Resumen completo para el examen final)

Esta unidad introduce el diseño de una API REST sencilla utilizando solo Java puro,
sin frameworks externos como Spring. Se trabaja directamente con `HttpServer` para entender el protocolo HTTP y los métodos más importantes.

---

## ✅ CONCEPTOS TEÓRICOS FUNDAMENTALES

### 🌐 ¿Qué es una API REST?

* **REST**: Representational State Transfer. Arquitectura basada en recursos y operaciones sobre ellos.
* **API**: Interfaz que permite que dos programas se comuniquen (cliente-servidor).
* Los recursos se identifican con URLs y se gestionan mediante métodos HTTP.

### ⚙️ Métodos HTTP principales

| Método | Uso común           |
| ------ | ------------------- |
| GET    | Obtener datos       |
| POST   | Crear recurso nuevo |
| PUT    | Modificar recurso   |
| DELETE | Eliminar recurso    |

---

## ✅ CLASES CLAVE EN JAVA

* `HttpServer`: servidor HTTP embebido.
* `HttpExchange`: representa una petición + respuesta HTTP.
* `URI`: extrae ruta y parámetros.
* `OutputStream`: permite escribir la respuesta.
* `InputStream`: permite leer el cuerpo de una petición (ej: POST).

---

## ✅ ESTRUCTURA BÁSICA DE UNA API EN JAVA

```java
HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
server.createContext("/alumnos", this::gestionar);
server.start();
```

---

## 🧙‍♂️ EJEMPLO COMPLETO API REST: `/alumnos`

```java
// Ruta: /alumnos
private void gestionar(HttpExchange ex) throws IOException {
    String method = ex.getRequestMethod();
    String path = ex.getRequestURI().getPath();
    
    if (method.equals("GET") && path.equals("/alumnos")) {
        listarAlumnos(ex);
    } else if (method.equals("POST") && path.equals("/alumnos")) {
        crearAlumno(ex);
    } else {
        ex.sendResponseHeaders(405, -1); // Método no permitido
    }
}
```

---

## ✅ JSON MANUAL EN JAVA

```java
// Convertir a JSON
String json = String.format("{\"id\":%d,\"nombre\":\"%s\"}", id, nombre);

// Parsear JSON básico manual (sin librerías externas)
String body = new String(ex.getRequestBody().readAllBytes());
String[] partes = body.replaceAll("[{}\"]", "").split(",");
for (String p : partes) {
    String[] kv = p.split(":");
    // almacenar en mapa clave-valor
}
```

---

## ✅ PREGUNTAS TÍPICAS DE EXAMEN (TEORÍA)

1. ¿Qué es una API REST?
2. ¿Qué métodos HTTP existen y qué hacen?
3. ¿Qué hace `HttpExchange`?
4. ¿Cómo se obtiene la ruta accedida en una petición?
5. ¿Qué diferencia hay entre GET y POST?

---

## ✅ ENUNCIADOS DE PRÁCTICA

### 🧪 ENUNCIADO 1

> Crear un endpoint que devuelva todos los alumnos:

```java
private void listarAlumnos(HttpExchange ex) throws IOException {
    String respuesta = "[{\"id\":1,\"nombre\":\"Lucia\"}]";
    ex.sendResponseHeaders(200, respuesta.length());
    try (OutputStream os = ex.getResponseBody()) {
        os.write(respuesta.getBytes());
    }
}
```

### 🧪 ENUNCIADO 2

> Crear un endpoint que reciba un alumno por POST:

```java
private void crearAlumno(HttpExchange ex) throws IOException {
    String body = new String(ex.getRequestBody().readAllBytes());
    System.out.println("Recibido: " + body);
    ex.sendResponseHeaders(201, body.length());
    try (OutputStream os = ex.getResponseBody()) {
        os.write(body.getBytes());
    }
}
```

---

## 📚 CONSEJO FINAL PARA EL EXAMEN

* Entiende bien la diferencia entre los métodos HTTP.
* Practica GET y POST en una misma ruta usando condicionales.
* Usa Thunder Client o curl para enviar datos de prueba.
* Simula peticiones desde un archivo HTML si es necesario.

---

🎓 Este resumen incluye teoría, preguntas, ejemplos reales y práctica
ideal para repasar justo antes del examen.
}
