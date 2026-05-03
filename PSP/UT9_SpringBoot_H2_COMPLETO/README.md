# UT9 Spring Boot H2 – Proyecto unificado PSP

Este proyecto concentra ejemplos didácticos de PSP:

- CRUD de alumnos (MVC con Thymeleaf y API REST)
- Validación con Bean Validation
- Concurrencia: `CompletableFuture` y `@Async`
- Tareas programadas con `@Scheduled`
- IO con NIO.2 (leer/escribir ficheros)
- Cliente HTTP moderno (`java.net.http.HttpClient`)

## Requisitos
- Java 17+
- Maven

## Ejecutar
Desde la carpeta del proyecto:

1. Compilar y ejecutar con su IDE o `mvn spring-boot:run`.
2. Ir a `http://localhost:8080/alumnos` para la interfaz web.
3. API REST:
   - GET `http://localhost:8080/api/alumnos`
   - POST `http://localhost:8080/api/alumnos` (JSON)
   - GET `http://localhost:8080/api/alumnos/{id}`
   - PUT `http://localhost:8080/api/alumnos/{id}` (JSON)
   - DELETE `http://localhost:8080/api/alumnos/{id}`

## Demos PSP
- GET `/api/demo/sumaAsync?a=2&b=3` → `{"resultado":5}`
- GET `/api/demo/lento?ms=1500` → responde tras ~1,5s (asíncrono)
- POST `/api/demo/archivo` (text/plain): escribe/lee un temporal y devuelve el contenido
- GET `/api/demo/httpbin` → muestra respuesta de httpbin (cliente HTTP)

## H2 Console
- `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:testdb`)
