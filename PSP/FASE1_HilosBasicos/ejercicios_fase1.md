# 📝 Ejercicios Guiados - Fase 1: Hilos Básicos

> **Completa estos ejercicios para dominar los fundamentos de hilos en Java**

---

## 🎯 Ejercicio 1: Cuarto Usuario ⭐

**Dificultad:** Básica  
**Tiempo estimado:** 10 minutos  
**Objetivo:** Añadir un nuevo usuario llamado "Pedro"

### 📋 Instrucciones paso a paso:

1. En el método `main`, después de `mensajesMaria`, añade:

```java
String[] mensajesPedro = {
    "Hola, soy nuevo en el grupo",
    "Encantado de conocerlos",
    "¿De qué estaban hablando?",
    "Me gusta el fútbol también",
    "¡Hasta pronto!"
};
```

2. Crea la instancia de Pedro:

```java
Usuario pedro = new Usuario("Pedro", mensajesPedro);
```

3. Lanza su hilo:

```java
pedro.start();
```

4. Espera a que termine:

```java
pedro.join();
```

### ✅ Resultado esperado:

```
[Ana] Hola, ¿cómo están todos?
[Pedro] Hola, soy nuevo en el grupo    // ← Nuevo mensaje
[Luis] ¡Hola Ana! Muy bien, ¿y tú?
[María] Buenos días a todos
...
```

### 🧪 Verifica:
- [ ] El programa compila sin errores
- [ ] Aparecen mensajes de Pedro mezclados con los demás
- [ ] El programa espera a que Pedro termine

---

## 🎯 Ejercicio 2: Pausas Aleatorias Variables ⭐⭐

**Dificultad:** Intermedia  
**Tiempo estimado:** 15 minutos  
**Objetivo:** Hacer que cada usuario tenga un rango de pausa diferente

### 📋 Instrucciones:

1. Modifica la clase `Usuario` para aceptar pausas personalizadas:

```java
static class Usuario extends Thread {
    private String nombre;
    private String[] mensajes;
    private int pausaMin;  // ← Nuevo atributo
    private int pausaMax;  // ← Nuevo atributo
    
    public Usuario(String nombre, String[] mensajes, int pausaMin, int pausaMax) {
        this.nombre = nombre;
        this.mensajes = mensajes;
        this.pausaMin = pausaMin;
        this.pausaMax = pausaMax;
    }
    
    @Override
    public void run() {
        try {
            for (String mensaje : mensajes) {
                System.out.println("[" + nombre + "] " + mensaje);
                
                // ← Calcula pausa aleatoria con los rangos personalizados
                int pausa = pausaMin + (int)(Math.random() * (pausaMax - pausaMin));
                Thread.sleep(pausa);
            }
            System.out.println("[" + nombre + "] ha terminado de escribir");
        } catch (InterruptedException e) {
            System.err.println("[" + nombre + "] fue interrumpido: " + e.getMessage());
        }
    }
}
```

2. Actualiza las instancias en `main`:

```java
// Ana escribe rápido (500-1000ms)
Usuario ana = new Usuario("Ana", mensajesAna, 500, 1000);

// Luis escribe normal (1000-2000ms)
Usuario luis = new Usuario("Luis", mensajesLuis, 1000, 2000);

// María escribe lento (1500-3000ms)
Usuario maria = new Usuario("María", mensajesMaria, 1500, 3000);
```

### ✅ Resultado esperado:

Los mensajes de Ana aparecerán más frecuentemente que los de María.

### 🧪 Verifica:
- [ ] Ana envía mensajes más rápido
- [ ] María envía mensajes más lento
- [ ] Los tiempos son aleatorios dentro del rango

---

## 🎯 Ejercicio 3: Contador de Mensajes ⭐⭐

**Dificultad:** Intermedia  
**Tiempo estimado:** 10 minutos  
**Objetivo:** Mostrar el número de mensaje enviado

### 📋 Instrucciones:

Modifica el método `run()` para incluir un contador:

```java
@Override
public void run() {
    try {
        int contador = 1;  // ← Añade contador
        for (String mensaje : mensajes) {
            // Muestra formato: [Nombre #N] Mensaje
            System.out.println("[" + nombre + " #" + contador + "] " + mensaje);
            
            int pausa = 1000 + (int)(Math.random() * 1000);
            Thread.sleep(pausa);
            
            contador++;  // ← Incrementa contador
        }
        System.out.println("[" + nombre + "] ha terminado de escribir");
    } catch (InterruptedException e) {
        System.err.println("[" + nombre + "] fue interrumpido: " + e.getMessage());
    }
}
```

### ✅ Resultado esperado:

```
[Ana #1] Hola, ¿cómo están todos?
[Luis #1] ¡Hola Ana! Muy bien, ¿y tú?
[María #1] Buenos días a todos
[Ana #2] Qué día tan bonito hoy
[Luis #2] Yo sí quiero café, gracias
...
```

---

## 🎯 Ejercicio 4: Timestamp en Mensajes ⭐⭐⭐

**Dificultad:** Avanzada  
**Tiempo estimado:** 20 minutos  
**Objetivo:** Añadir hora exacta a cada mensaje

### 📋 Instrucciones:

1. Añade los imports necesarios al inicio del archivo:

```java
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
```

2. Modifica el método `run()`:

```java
@Override
public void run() {
    try {
        // Crea formateador de hora
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        
        for (String mensaje : mensajes) {
            // Obtiene hora actual
            String hora = LocalTime.now().format(formatter);
            
            // Muestra: [HH:mm:ss] [Nombre] Mensaje
            System.out.println("[" + hora + "] [" + nombre + "] " + mensaje);
            
            int pausa = 1000 + (int)(Math.random() * 1000);
            Thread.sleep(pausa);
        }
        System.out.println("[" + nombre + "] ha terminado de escribir");
    } catch (InterruptedException e) {
        System.err.println("[" + nombre + "] fue interrumpido: " + e.getMessage());
    }
}
```

### ✅ Resultado esperado:

```
[14:32:15] [Ana] Hola, ¿cómo están todos?
[14:32:16] [Luis] ¡Hola Ana! Muy bien, ¿y tú?
[14:32:16] [María] Buenos días a todos
[14:32:18] [Ana] Qué día tan bonito hoy
```

---

## 🎯 Ejercicio 5: Estadísticas de Chat ⭐⭐⭐

**Dificultad:** Avanzada  
**Tiempo estimado:** 25 minutos  
**Objetivo:** Mostrar estadísticas al final de la conversación

### 📋 Instrucciones:

1. Añade atributos estáticos para contar mensajes:

```java
public class ChatFase1_ConsolaSimple {
    
    // ← Variables compartidas por todos los hilos
    static int totalMensajes = 0;
    static long tiempoInicio;
    static long tiempoFin;
    
    static class Usuario extends Thread {
        // ... código existente ...
    }
}
```

2. Modifica el `run()` para incrementar el contador:

```java
@Override
public void run() {
    try {
        for (String mensaje : mensajes) {
            System.out.println("[" + nombre + "] " + mensaje);
            
            // ← Incrementa contador de forma sincronizada
            synchronized(ChatFase1_ConsolaSimple.class) {
                totalMensajes++;
            }
            
            int pausa = 1000 + (int)(Math.random() * 1000);
            Thread.sleep(pausa);
        }
    } catch (InterruptedException e) {
        System.err.println("[" + nombre + "] fue interrumpido");
    }
}
```

3. En el `main`, captura tiempo inicial y final:

```java
public static void main(String[] args) {
    // ... código de setup ...
    
    tiempoInicio = System.currentTimeMillis();  // ← Marca inicio
    
    ana.start();
    luis.start();
    maria.start();
    
    try {
        ana.join();
        luis.join();
        maria.join();
        
        tiempoFin = System.currentTimeMillis();  // ← Marca fin
        
        // Calcula duración
        long duracion = (tiempoFin - tiempoInicio) / 1000;
        
        // Muestra estadísticas
        System.out.println("\n╔═══════════════════════════════════════╗");
        System.out.println("║       📊 ESTADÍSTICAS DEL CHAT       ║");
        System.out.println("╠═══════════════════════════════════════╣");
        System.out.println("║  Total de mensajes: " + totalMensajes + "                ║");
        System.out.println("║  Duración: " + duracion + " segundos              ║");
        System.out.println("║  Usuarios activos: 3                  ║");
        System.out.println("╚═══════════════════════════════════════╝");
        
    } catch (InterruptedException e) {
        System.err.println("Error esperando usuarios");
    }
}
```

### ✅ Resultado esperado:

```
... mensajes del chat ...

╔═══════════════════════════════════════╗
║       📊 ESTADÍSTICAS DEL CHAT       ║
╠═══════════════════════════════════════╣
║  Total de mensajes: 15                ║
║  Duración: 23 segundos                ║
║  Usuarios activos: 3                  ║
╚═══════════════════════════════════════╝
```

---

## 🎯 Ejercicio BONUS: Modo Debug ⭐⭐⭐⭐

**Dificultad:** Experto  
**Tiempo estimado:** 30 minutos  
**Objetivo:** Crear un sistema de logs detallado

### 📋 Instrucciones:

Añade un flag de debug y logs detallados:

```java
public class ChatFase1_ConsolaSimple {
    
    static final boolean DEBUG = true;  // ← Activa/desactiva debug
    
    // Método auxiliar para logs
    private static void log(String mensaje) {
        if (DEBUG) {
            String timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
            System.out.println("[DEBUG " + timestamp + "] " + mensaje);
        }
    }
    
    static class Usuario extends Thread {
        // ... atributos ...
        
        @Override
        public void run() {
            log("Hilo de " + nombre + " iniciado (ID: " + Thread.currentThread().getId() + ")");
            
            try {
                for (String mensaje : mensajes) {
                    log(nombre + " va a enviar mensaje");
                    System.out.println("[" + nombre + "] " + mensaje);
                    log(nombre + " mensaje enviado, esperando...");
                    
                    int pausa = 1000 + (int)(Math.random() * 1000);
                    Thread.sleep(pausa);
                    log(nombre + " despertó del sleep");
                }
                
                log("Hilo de " + nombre + " finalizando");
                System.out.println("[" + nombre + "] ha terminado de escribir");
                
            } catch (InterruptedException e) {
                log("Hilo de " + nombre + " interrumpido!");
                System.err.println("[" + nombre + "] fue interrumpido");
            }
        }
    }
}
```

### ✅ Resultado esperado:

```
[DEBUG 14:32:15.123] Hilo de Ana iniciado (ID: 12)
[DEBUG 14:32:15.124] Hilo de Luis iniciado (ID: 13)
[DEBUG 14:32:15.125] Ana va a enviar mensaje
[Ana] Hola, ¿cómo están todos?
[DEBUG 14:32:15.126] Ana mensaje enviado, esperando...
...
```

---

## 📊 Checklist de Progreso

Marca lo que has completado:

### Ejercicios Básicos
- [ ] Ejercicio 1: Cuarto usuario
- [ ] Ejercicio 2: Pausas aleatorias

### Ejercicios Intermedios
- [ ] Ejercicio 3: Contador de mensajes
- [ ] Ejercicio 4: Timestamp

### Ejercicios Avanzados
- [ ] Ejercicio 5: Estadísticas
- [ ] Ejercicio BONUS: Modo debug

---

## 🏆 Desafío Final de Fase 1

**Combina TODOS los ejercicios** en una sola versión mejorada que incluya:
- ✅ Cuatro usuarios (Ana, Luis, María, Pedro)
- ✅ Pausas personalizadas por usuario
- ✅ Contador de mensajes
- ✅ Timestamp en cada mensaje
- ✅ Estadísticas finales
- ✅ Modo debug activable

Si logras completar esto, **¡estás listo para la Fase 2!** 🚀

---

## 💡 Soluciones

Las soluciones completas están disponibles en:
- `soluciones/Ejercicio1_Solucion.java`
- `soluciones/Ejercicio2_Solucion.java`
- ... (etc)

**Pero intenta resolverlos por tu cuenta primero** 😊

---

## 🆘 ¿Necesitas ayuda?

Si te atascas:
1. Revisa los comentarios del código base
2. Consulta el README_Fase1.md
3. Compara con el código original
4. Pregunta a tu profesor

---

*¡Mucha suerte con los ejercicios!* 💪
