# 📘 UT6 - Concurrencia Avanzada y Servicios Multicliente (Java Puro)

Esta unidad profundiza en la gestión de múltiples tareas simultáneas, programación de tareas periódicas y creación de servidores TCP capaces de atender múltiples clientes a la vez, todo sin frameworks externos.

---

## 🎯 Objetivos de UT6

1. Entender patrones de concurrencia avanzados en Java.
2. Gestionar pools de hilos con `ExecutorService`.
3. Diferenciar entre `Runnable` y `Callable` y usar `Future`.
4. Programar tareas periódicas con `ScheduledExecutorService`.
5. Construir un servidor TCP multicliente robusto.

---

## 🧠 Conceptos Teóricos Fundamentales

### 1. ExecutorService y Thread Pools

* **ExecutorService**: interfaz para gestionar hilos sin crearlos manualmente.
* **FixedThreadPool**: crea un pool con número fijo de hilos.
* **CachedThreadPool**: ajusta dinámicamente el tamaño del pool.
* **shutdown() vs shutdownNow()**: cierra el pool de forma ordenada o forzada.

### 2. Runnable vs Callable

* **Runnable**: no devuelve resultado ni lanza checked exceptions.
* **Callable<V>**: puede devolver un valor (`V`) y lanzar excepciones.
* **Future<V>**: representa el resultado pendiente de un `Callable`.

  * `get()`: bloquea hasta que la tarea completa.
  * `isDone()`: comprueba estado sin bloquear.

### 3. ScheduledExecutorService

* Programación de tareas con retraso (`schedule`) o periódicas (`scheduleAtFixedRate`, `scheduleWithFixedDelay`).
* Uso en tareas de limpieza, monitorización o comunicaciones periódicas.

### 4. Servidor TCP Multicliente

* **ServerSocket**: escucha en un puerto y acepta conexiones.
* Modelo **hilo por cliente**: crea un hilo nuevo con cada `accept()`.
* Control de concurrencia y cierre de sockets.

---

## 🧩 Ejemplos de Código Comentado

### ▶️ DEMO 1: Pool de hilos con Runnable

```java
ExecutorService pool = Executors.newFixedThreadPool(3);
for (int i = 1; i <= 5; i++) {
    final int idTarea = i;
    pool.submit(() -> {
        System.out.println("[Tarea " + idTarea + "] iniciada");
        try {
            Thread.sleep(1000); // Simula trabajo
        } catch (InterruptedException e) {
            System.err.println("[Tarea " + idTarea + "] interrumpida");
        }
        System.out.println("[Tarea " + idTarea + "] finalizada");
    });
}
pool.shutdown(); // No acepta más tareas, espera finalización de las enviadas
```

### ▶️ DEMO 2: Callable + Future

```java
ExecutorService pool = Executors.newSingleThreadExecutor();
Callable<Integer> tareaFactorial = () -> {
    int n = 5, result = 1;
    for (int i = 1; i <= n; i++) result *= i;
    return result;
};
Future<Integer> future = pool.submit(tareaFactorial);
try {
    System.out.println("Factorial calculado: " + future.get()); // Bloqueante
} catch (InterruptedException | ExecutionException e) {
    e.printStackTrace();
}
pool.shutdown();
```

### ▶️ DEMO 3: Tareas Programadas

```java
ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
Runnable tareaMonitor = () -> System.out.println("[Monitor] " + new Date());
scheduler.scheduleAtFixedRate(tareaMonitor, 0, 2, TimeUnit.SECONDS);
// El scheduler sigue ejecutando hasta shutdown()
```

### ▶️ DEMO 4: Servidor TCP Multicliente

```java
try (ServerSocket server = new ServerSocket(5000)) {
    System.out.println("Servidor escuchando en puerto 5000");
    int clienteCount = 0;
    while (true) {
        Socket cliente = server.accept(); // Bloqueante
        clienteCount++;
        int clienteId = clienteCount;
        new Thread(() -> {
            System.out.println("Cliente " + clienteId + " conectado");
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
                PrintWriter out = new PrintWriter(cliente.getOutputStream(), true)
            ) {
                String linea;
                while ((linea = in.readLine()) != null) {
                    out.println("Cliente " + clienteId + ": " + linea);
                }
            } catch (IOException e) {
                System.err.println("Error cliente " + clienteId + ": " + e.getMessage());
            } finally {
                try { cliente.close(); } catch (IOException ignored) {}
                System.out.println("Cliente " + clienteId + " desconectado");
            }
        }).start();
    }
} catch (IOException e) {
    e.printStackTrace();
}
```

---

## ✅ Preguntas de Examen (Teoría y Respuesta)

1. **¿Cuál es la diferencia entre `submit()` y `execute()` en un ExecutorService?**

   * `submit()` acepta `Runnable` o `Callable` y devuelve un `Future`.
   * `execute()` solo acepta `Runnable` y no devuelve resultado.

2. **¿Qué métodos ofrece `ScheduledExecutorService` para programar tareas?**

   * `schedule()`, `scheduleAtFixedRate()`, `scheduleWithFixedDelay()`.

3. **¿Cómo se cierra correctamente un pool de hilos?**

   * `shutdown()` para ordenado, `shutdownNow()` para forzado.

4. **¿Qué sucede si llamas `future.get()` antes de que termine la tarea?**

   * Bloquea el hilo actual hasta que la tarea complete.

5. **¿Por qué usar hilos para cada cliente en un servidor TCP?**

   * Para atender múltiples conexiones simultáneamente sin bloquear.

---

## 🛠️ Ejercicios de Práctica Avanzada

1. Modifica Demo 1 para que las tareas muestren su tiempo de ejecución.
2. Implementa un `Callable` que devuelva la suma de los primeros N números.
3. Programa una tarea que limpie un directorio cada 10 segundos.
4. En el servidor TCP, limita a 5 clientes concurrentes usando un semáforo.
5. Crea una versión del servidor que use un `ThreadPoolExecutor` en lugar de `new Thread()`.

---

## 📝 Consejos para el Examen

* Dibuja en papel el flujo de un `ExecutorService` y un `ScheduledExecutorService`.
* Practica la captura de excepciones en tareas (`InterruptedException`, `ExecutionException`).
* Ensaya la gestión de sockets: `accept()`, lectura, escritura y cierre.
* Ten a mano la lista de métodos clave: `submit()`, `scheduleAtFixedRate()`, `shutdown()`.

---

🎓 Con este documento dominarás la concurrencia avanzada, programación de tareas y servicios multicliente en Java puro. ¡Éxito en tu examen!"
