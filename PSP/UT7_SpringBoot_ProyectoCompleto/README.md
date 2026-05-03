# UT7 Spring Boot Proyecto Completo (PSP)

Proyecto didáctico con Spring Boot + Thymeleaf para PSP. Incluye controladores, vistas y formularios, y un test básico para comprobar que arranca.

## Requisitos
- Java 11+ (o compatible con el `pom.xml`)
- Maven 3.6+
- VS Code o tu IDE favorito

## Cómo ejecutar

- Opción 1: Maven

```powershell
mvn spring-boot:run
```

- Opción 2: IDE (ejecuta la clase `com.ut7.app.AppApplication`)

La app escucha en `http://localhost:8080/` (configurable en `src/main/resources/application.properties`).

## Rutas disponibles
- `/` — Página de inicio (mensaje de bienvenida y enlaces)
- `/teoria` — Vista con texto de teoría
- `/formulario` (GET) → `/procesar` (POST) — Formulario simple con nombre/edad
- `/opciones` (GET) → `/procesar-opciones` (POST) — Selección de lenguaje
- `/usuarios` — Lista de usuarios de ejemplo
- `/alumnos` — Listado de alumnos en memoria (añadir/eliminar)
- `/nuevo-alumno` — Formulario para añadir alumno
- `/guardar-alumno` (POST) — Añade un alumno a la lista en memoria
- `/eliminar-alumno` (POST) — Elimina un alumno por nombre

## Test rápido

```powershell
mvn test
```

Incluye `AppApplicationTests` con MockMvc que comprueba que `GET /` responde 200.

## Notas didácticas
- Controladores anotados con `@Controller` que retornan nombres de vistas Thymeleaf
- Vistas en `src/main/resources/templates/` con expresiones `th:text` y `th:each`
- Datos de ejemplo en memoria para simplificar (`AlumnoController`)
- H2 habilitado (consola en `/h2-console`) para futuras prácticas con JPA

## Siguientes pasos sugeridos
- Añadir validación con `@Valid` y mensajes de error en el formulario de alumnos
- Persistencia real con JPA (Entidad `Alumno`, `AlumnoRepository`)
- Tests de controladores adicionales y pruebas de servicio
