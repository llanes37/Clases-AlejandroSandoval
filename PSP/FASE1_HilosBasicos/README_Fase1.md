# 🎮 FASE 1: Fundamentos con Hilos

> **Objetivo:** Crear un simulador de chat en consola usando hilos básicos

---

## 🎯 ¿Qué vamos a construir?

Un programa que simule 3 usuarios enviando mensajes en una consola compartida. Cada usuario será un hilo independiente que escribe mensajes con pausas aleatorias.

### Ejemplo de salida:
```
=== CHAT SIMULADO - FASE 1 ===
[Ana] Hola, ¿cómo están?
[Luis] ¡Muy bien! ¿Y tú?
[María] Buenos días a todos
[Ana] Excelente, gracias
[Luis] ¿Alguien vio el partido?
[María] Sí, estuvo increíble
...
```

---

## 📚 Conceptos que aprenderás

### 1. **Thread (Hilo)**
- Un hilo es una unidad de ejecución independiente
- Permite ejecutar múltiples tareas "al mismo tiempo"
- Se crea extendiendo `Thread` o implementando `Runnable`

### 2. **Runnable (Interfaz)**
- Interfaz funcional que define qué hace un hilo
- Método principal: `run()`
- Más flexible que extender `Thread`

### 3. **sleep() - Pausa de ejecución**
- `Thread.sleep(milisegundos)` pausa el hilo actual
- Se usa para simular tiempo de espera
- Lanza `InterruptedException` (debe capturarse)

### 4. **start() vs run()**
- `start()`: Lanza el hilo en paralelo ✅
- `run()`: Ejecuta en el mismo hilo (secuencial) ❌

---

## 🔧 Estructura del código

```java
public class ChatFase1_ConsolaSimple {
    
    // 1. Clase Usuario que representa un hilo
    static class Usuario extends Thread {
        // Cada usuario tiene nombre y mensajes
    }
    
    // 2. Main: crea usuarios y los arranca
    public static void main(String[] args) {
        // Crear 3 usuarios
        // Lanzarlos con start()
        // Esperar con join()
    }
}
```

---

## 📝 Pasos para completar la Fase 1

### ✅ Paso 1: Entender el código base
1. Abre `ChatFase1_ConsolaSimple.java`
2. Lee todos los comentarios
3. Identifica las 3 partes: Usuario, Main, Mensajes

### ✅ Paso 2: Ejecutar el programa
```bash
javac ChatFase1_ConsolaSimple.java
java ChatFase1_ConsolaSimple
```

### ✅ Paso 3: Observar la salida
- ¿Los mensajes aparecen en orden aleatorio? ✅
- ¿Hay pausas entre mensajes? ✅
- ¿Los 3 usuarios escriben simultáneamente? ✅

### ✅ Paso 4: Experimentar
Modifica estos valores y observa qué pasa:
- Cambia los nombres de usuario
- Ajusta el tiempo de sleep (más rápido/lento)
- Añade más mensajes a cada usuario

---

## 🧪 Ejercicios Prácticos

### Ejercicio 1: Añadir un cuarto usuario ⭐
**Objetivo:** Crear un nuevo usuario llamado "Pedro"

**Pistas:**
- Crea un array de mensajes para Pedro
- Instancia `new Usuario("Pedro", mensajesPedro)`
- No olvides hacer `start()` y `join()`

**Solución esperada:**
```
[Ana] Mensaje...
[Luis] Mensaje...
[María] Mensaje...
[Pedro] Hola, soy nuevo aquí    // ← Nuevo usuario
```

---

### Ejercicio 2: Tiempo de espera aleatorio ⭐⭐
**Objetivo:** Que cada mensaje tenga un tiempo de espera aleatorio entre 500ms y 2000ms

**Pistas:**
```java
int tiempoAleatorio = 500 + (int)(Math.random() * 1500);
Thread.sleep(tiempoAleatorio);
```

**Resultado:** Los mensajes aparecerán con ritmos más variados

---

### Ejercicio 3: Contador de mensajes ⭐⭐
**Objetivo:** Mostrar el número de mensaje que envía cada usuario

**Formato esperado:**
```
[Ana #1] Hola, ¿cómo están?
[Luis #1] ¡Muy bien! ¿Y tú?
[Ana #2] Excelente, gracias
[Luis #2] ¿Alguien vio el partido?
```

**Pista:** Usa un contador dentro del bucle `for`

---

### Ejercicio 4: Timestamp de mensajes ⭐⭐⭐
**Objetivo:** Añadir hora exacta a cada mensaje

**Formato esperado:**
```
[14:32:15] [Ana] Hola, ¿cómo están?
[14:32:16] [Luis] ¡Muy bien! ¿Y tú?
```

**Pistas:**
```java
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
String hora = LocalTime.now().format(formatter);
```

---

### Ejercicio 5: Modo silencioso ⭐⭐⭐
**Objetivo:** Crear un flag que permita desactivar mensajes de un usuario

**Código sugerido:**
```java
static class Usuario extends Thread {
    private boolean silenciado = false;
    
    public void silenciar() {
        silenciado = true;
    }
    
    public void run() {
        if (!silenciado) {
            // Mostrar mensajes
        }
    }
}
```

---

## 🧠 Preguntas de Reflexión

1. **¿Qué pasaría si usamos `run()` en lugar de `start()`?**
   - Los mensajes aparecerían secuencialmente (uno tras otro)

2. **¿Por qué usamos `join()` al final?**
   - Para esperar a que todos los hilos terminen antes de cerrar el programa

3. **¿Qué significa "concurrencia"?**
   - Múltiples tareas ejecutándose "al mismo tiempo" (no necesariamente en paralelo)

4. **¿Cuántos hilos tiene el programa?**
   - 4 hilos: 1 principal (main) + 3 usuarios

---

## 📊 Criterios de Éxito

Completa esta checklist antes de pasar a la Fase 2:

- [ ] El programa compila sin errores
- [ ] Se muestran mensajes de 3 usuarios simulados
- [ ] Los mensajes aparecen en orden no secuencial
- [ ] Hay pausas entre mensajes (1-2 segundos)
- [ ] Completaste al menos 2 ejercicios prácticos
- [ ] Entiendes la diferencia entre `start()` y `run()`
- [ ] Entiendes por qué se usa `Thread.sleep()`

---

## 🚀 Siguiente Paso

Una vez domines esta fase, **pasa a la Fase 2** donde convertiremos este chat en un sistema cliente-servidor real usando sockets TCP.

📁 **Siguiente archivo:** `../FASE2_Sockets/README_Fase2.md`

---

## 💡 Recursos Adicionales

- [Oracle Docs - Thread](https://docs.oracle.com/javase/8/docs/api/java/lang/Thread.html)
- [Oracle Docs - Runnable](https://docs.oracle.com/javase/8/docs/api/java/lang/Runnable.html)
- [Multithreading en Java - Tutorial](https://docs.oracle.com/javase/tutorial/essential/concurrency/)

---

*¿Tienes dudas? Revisa los comentarios en el código o consulta con tu profesor* 😊
