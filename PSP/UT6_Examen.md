# 📝 Examen Simulado 2DAW – PSP Completo de UT1 a UT6

Este examen consta de **30 preguntas de teoría** (4 opciones, la correcta marcada en verde) y **10 preguntas de desarrollo corto** con ejemplos de solución comentados en Java.

---

## Sección A: Preguntas de Teoría (30 puntos)

Responde indicando la opción correcta (a, b, c o d). La respuesta correcta aparece en <span style="color:green">verde</span>.

1. ¿Qué hace el método `Thread.start()`?

   * a) Llama directamente a `run()` en el hilo actual.
   * <span style="color:green">b) Inicia un nuevo hilo y ejecuta `run()`.</span>
   * c) Detiene la ejecución del hilo.
   * d) Suspende el hilo por un tiempo.

2. ¿Cuál es la diferencia principal entre `run()` y `start()` en un hilo?

   * a) Ninguna, ambos inician un hilo nuevo.
   * b) `run()` crea un hilo; `start()` lo detiene.
   * <span style="color:green">c) `start()` lanza un hilo nuevo; `run()` lo ejecuta en el mismo hilo.</span>
   * d) `run()` es estático; `start()` no.

3. ¿Qué interfaz permite programar tareas que devuelven un resultado y pueden lanzar excepciones?

   * a) `Runnable`
   * <span style="color:green">b) `Callable<V>`</span>
   * c) `ScheduledExecutorService`
   * d) `ExecutorService`

4. ¿Qué hace `ExecutorService.shutdown()`?

   * a) Fuerza la terminación inmediata de todas las tareas.
   * <span style="color:green">b) Impide recibir nuevas tareas y espera a que las encoladas terminen.</span>
   * c) Bloquea el hilo actual hasta que termine todo.
   * d) Reinicia el pool de hilos.

5. En HTTP, ¿qué código de estado indica que un recurso ha sido creado correctamente?

   * a) 200 OK
   * <span style="color:green">b) 201 Created</span>
   * c) 204 No Content
   * d) 404 Not Found

6. ¿Qué clase de Java se usa para crear un servidor HTTP embebido sin frameworks?

   * a) `ServerSocket`
   * <span style="color:green">b) `HttpServer`</span>
   * c) `Socket`
   * d) `Server`

7. ¿Cómo se obtiene el método HTTP de una petición en `HttpExchange`?

   * a) `getRequestBody()`
   * <span style="color:green">b) `getRequestMethod()`</span>
   * c) `getResponseHeaders()`
   * d) `getProtocol()`

8. ¿Qué cabecera es esencial para indicar que el body de la petición es JSON?

   * a) `Accept: text/plain`
   * <span style="color:green">b) `Content-Type: application/json`</span>
   * c) `Authorization: Bearer`
   * d) `Cache-Control: no-cache`

9. ¿Cómo habilitas CORS para permitir cualquier origen?

   * a) `Allow-Origin: *`
   * <span style="color:green">b) `Access-Control-Allow-Origin: *`</span>
   * c) `CORS: *`
   * d) `X-CORS: true`

10. En REST, ¿qué método HTTP corresponde a la actualización de un recurso?

    * a) GET
    * b) POST
    * <span style="color:green">c) PUT</span>
    * d) DELETE

11. ¿Qué hace `Files.readString(Path.of("file.json"), UTF_8)`?

    * a) Lee datos binarios
    * b) Escribe texto en un archivo
    * <span style="color:green">c) Devuelve todo el contenido de texto del archivo</span>
    * d) Borra el archivo

12. ¿Cómo escribir un String en un archivo con NIO?

    * a) `Files.readString(...)`
    * <span style="color:green">b) `Files.writeString(Path, text, Charset)`</span>
    * c) `new FileOutputStream(...)`
    * d) `BufferedWriter.write(...)`

13. En JSON manual, ¿qué elimina `body.replaceAll("[{}\"]", "")`?

    * <span style="color:green">a) Llaves y comillas</span>
    * b) Espacios
    * c) Saltos de línea
    * d) Comas

14. ¿Qué hace `ScheduledExecutorService.scheduleAtFixedRate()`?

    * a) Un solo retraso
    * <span style="color:green">b) Periodicidad fija</span>
    * c) Ejecuta paralelo
    * d) Cierra el scheduler

15. ¿Qué método de `Future` espera resultado?

    * a) `await()`
    * b) `run()`
    * <span style="color:green">c) `get()`</span>
    * d) `call()`

16. ¿Qué clase maneja datagramas UDP?

    * <span style="color:green">a) `DatagramSocket`</span>
    * b) `ServerSocket`
    * c) `Socket`
    * d) `HttpServer`

17. ¿Qué hace `ServerSocket.accept()`?

    * a) Cierra socket
    * b) Envía datos
    * <span style="color:green">c) Espera y acepta una conexión, devolviendo Socket</span>
    * d) Escucha puerto

18. Para un hilo no iniciado, `isAlive()` devuelve:

    * a) true
    * <span style="color:green">b) false</span>
    * c) error
    * d) null

19. ¿Cuál de estas NO es CRUD?

    * a) Create
    * b) Read
    * c) Update
    * <span style="color:green">d) Search</span>

20. ¿Qué status devuelve un DELETE exitoso sin contenido?

    * a) 200 OK
    * b) 201 Created
    * <span style="color:green">c) 204 No Content</span>
    * d) 404 Not Found

21. ¿Cuál NO es un método de `HttpExchange`?

    * a) `getRequestURI()`
    * b) `getResponseBody()`
    * c) `getRequestMethod()`
    * <span style="color:green">d) `getContext()`</span>

22. ¿Qué header permite preflight CORS?

    * a) `Content-Type`
    * <span style="color:green">b) `Access-Control-Allow-Methods`</span>
    * c) `Accept`
    * d) `Host`

23. ¿Para qué sirve `sendResponseHeaders(204, -1)`?

    * a) 204 OK con cuerpo
    * <span style="color:green">b) 204 No Content, sin cuerpo</span>
    * c) Error 204
    * d) Prepara headers

24. ¿Qué excepción se captura con `Thread.sleep()`?

    * a) IOException
    * b) TimeoutException
    * <span style="color:green">c) InterruptedException</span>
    * d) ExecutionException

25. Para parsear query string manual:

    * <span style="color:green">a) `URI.getQuery()` + `split("&")`</span>
    * b) `getRequestBody()`
    * c) `Scanner`
    * d) Automático

26. ¿Qué HTTP code para bad request?

    * a) 200
    * <span style="color:green">b) 400 Bad Request</span>
    * c) 401
    * d) 404

27. ¿Qué clase permite ejecuciones programadas?

    * a) `ExecutorService`
    * <span style="color:green">b) `ScheduledExecutorService`</span>
    * c) `ThreadPoolExecutor`
    * d) `Timer`

28. ¿Qué hace `Files.exists(Path)`?

    * a) Lee el archivo
    * b) Escribe el archivo
    * <span style="color:green">c) Comprueba existencia</span>
    * d) Borra archivo

29. ¿Cuál es la cabecera para JSON en respuesta?

    * a) `Accept: application/json`
    * <span style="color:green">b) `Content-Type: application/json`</span>
    * c) `Authorization`
    * d) `Cache-Control`

30. ¿Qué método evita peticiones OPTIONS fallidas?

    * a) `responder(ex,405,...)`
    * <span style="color:green">b) Capturar OPTIONS y devolver 204</span>
    * c) `ex.close()`
    * d) `sendError()`

---

## Sección B: Preguntas de Desarrollo Corto (20 puntos)

Escribe el código Java correspondiente y comenta cada parte.

31. **Saludo en Hilo**: Crea clase `SaludoHilo` que extienda `Thread` e imprima 3 veces "¡Hola!".

```java
public class SaludoHilo extends Thread {
    public void run() {
        for(int i=0;i<3;i++) {
            System.out.println("¡Hola!");
        }
    }
}
// Uso:
new SaludoHilo().start(); // Inicia hilo paralelo
```

32. **Parseo de Query**: Implementa `queryToMap(String q)`.

```java
private static Map<String,String> queryToMap(String q) {
    Map<String,String> m=new HashMap<>();
    if(q==null) return m;
    for(String param:q.split("&")){
        String[]kv=param.split("=");
        m.put(URLDecoder.decode(kv[0],"UTF-8"),URLDecoder.decode(kv[1],"UTF-8"));
    }
    return m;
}
```

33. **Listar Alumnos**: Método `listar(HttpExchange ex)` para `/alumnos`.

```java
private static void listar(HttpExchange ex)throws IOException{
    List<String>list=bd.values().stream()
        .map(Alumno::toJson)
        .collect(Collectors.toList());
    String resp="["+String.join(",",list)+"]";
    ex.getResponseHeaders().set("Content-Type","application/json");
    ex.sendResponseHeaders(200,resp.getBytes().length);
    ex.getResponseBody().write(resp.getBytes());
}
```

34. **Guardar en Archivo**: Método `guardarEnArchivo()`.

```java
static void guardarEnArchivo() throws IOException {
    Collection<Alumno> alumnos = bd.values();
    String json="["+alumnos.stream().map(Alumno::toJson).collect(Collectors.joining(","))+"]";
    Files.writeString(Path.of("alumnos.json"),json,StandardCharsets.UTF_8);
}
```

35. **Scheduled Task**: Imprimir fecha cada 5s.

```java
ScheduledExecutorService sched=Executors.newScheduledThreadPool(1);
sched.scheduleAtFixedRate(
    ()-> System.out.println(new Date()),
    0,5,TimeUnit.SECONDS
);
```

36. **Filtro por Nombre**: Método `filtrarPorNombre(...)` basado en query param.

```java
private static void filtrarPorNombre(HttpExchange ex)throws IOException{
    String q=ex.getRequestURI().getQuery();
    String nombre=queryToMap(q).get("nombre").toLowerCase();
    List<String>res=bd.values().stream()
        .filter(a->a.getNombre().toLowerCase().contains(nombre))
        .map(Alumno::toJson)
        .collect(Collectors.toList());
    String json="["+String.join(",",res)+"]";
    responder(ex,200,json);
}
```

37. **Reinicio Pool**: Código para `shutdownNow()`.

```java
ExecutorService pool=Executors.newFixedThreadPool(2);
pool.shutdownNow(); // Intenta detener tareas en curso
```

38. **Leer JSON**: `Alumno.fromJson(String json)`.

```java
static Alumno fromJson(String json){
    Map<String,String>map=new HashMap<>();
    for(String p:json.replaceAll("[{}\"]","").split(",")){
        String[]kv=p.split(":"); map.put(kv[0],kv[1]);
    }
    return new Alumno(0,map.get("nombre"),Integer.parseInt(map.get("edad")));
}
```

39. **Eliminar Alumno**: Método `eliminar(HttpExchange ex,int id)`.

```java
private static void eliminar(HttpExchange ex,int id)throws IOException{
    if(bd.remove(id)==null) responder(ex,404,jsonError("No encontrado"));
    else {
        guardarEnArchivo();
        ex.sendResponseHeaders(204,-1);
    }
}
```

40. **Validación Modelo**: `setEdad(int edad)` con excepción.

```java
public void setEdad(int edad){
    if(edad<=0) throw new IllegalArgumentException("Edad > 0");
    this.edad=edad;
}
```

---

🎓 ¡Este examen cubre todo el temario PSP (UT1 a UT6)! Repasa teoría, práctica y código para asegurar tu éxito.
