# 📘 UT1 - HILOS EN JAVA (Resumen completo para el examen final)

Esta unidad introduce la programación concurrente en Java mediante el uso de hilos.
Es fundamental para comprender cómo ejecutar tareas simultáneamente.

---

## ✅ CONCEPTOS TEÓRICOS FUNDAMENTALES

- **Hilo (Thread)**: unidad mínima de ejecución dentro de un proceso.
- **Proceso**: aplicación en ejecución. Puede contener múltiples hilos.
- **Multitarea**: capacidad de realizar varias tareas al mismo tiempo.
- **Concurrencia**: ejecución intercalada de varios hilos.
- **Paralelismo**: ejecución simultánea de varios hilos (núcleos múltiples).

### 🧠 MÉTODOS CLAVE DE LA CLASE `Thread`:

- `run()`: contiene el código que ejecutará el hilo.
- `start()`: inicia la ejecución del hilo (llama automáticamente a `run()`).
- `sleep(ms)`: pausa el hilo actual durante _ms_ milisegundos.
- `join()`: obliga al hilo actual a esperar a que otro termine.
- `interrupt()`: interrumpe un hilo.
- `isAlive()`: devuelve `true` si el hilo está en ejecución.
- `setPriority()`: cambia la prioridad de ejecución (1 a 10).

⚠️ **IMPORTANTE**:
- Nunca llamar directamente a `run()` → no inicia un hilo nuevo, lo ejecuta como un método normal.
- Siempre usar `start()` para lanzar un hilo concurrente.

---

## ✅ FORMAS DE CREAR UN HILO EN JAVA

1. Extendiendo la clase `Thread`
2. Implementando la interfaz `Runnable`
3. Usando lambdas y clases anónimas

---

## 🧩 EJEMPLO BÁSICO DE HILO EXTENDIENDO `Thread`

```java
public class MiHilo extends Thread {
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println("Paso " + i);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                System.out.println("Hilo interrumpido");
            }
        }
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {
        MiHilo h = new MiHilo();
        h.start();
        h.join();
        System.out.println("Fin del programa");
    }
}
```

---

## ✅ PREGUNTAS TÍPICAS DE EXAMEN (TEORÍA)

1. ¿Qué es un hilo en Java?
2. ¿Diferencias entre `run()` y `start()`?
3. ¿Para qué sirve `join()`?
4. ¿Qué pasa si se llama directamente a `run()`?
5. ¿Qué hace el método `sleep()`?
6. ¿Qué son `InterruptedException` e `interrupt()`?
7. ¿Cómo se crea un hilo usando `Runnable`?
8. ¿Qué función tiene `setPriority()`?
9. ¿Qué devuelve `isAlive()`?

---

## ✅ PREGUNTAS DE DESARROLLO POSIBLES EN EXAMEN

### 🧪 ENUNCIADO 1

> Crea una clase que herede de Thread y muestre 3 veces un mensaje.

```java
public class SaludoHilo extends Thread {
    public void run() {
        for (int i = 0; i < 3; i++) {
            System.out.println("Hola desde el hilo");
        }
    }
}

public class Main {
    public static void main(String[] args) {
        new SaludoHilo().start();
    }
}
```

---

### 🧪 ENUNCIADO 2

> Crea un hilo que muestre los números del 1 al 5 con 0.5 segundos de espera entre cada uno.

```java
class Contador extends Thread {
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println(i);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                System.out.println("Interrumpido");
            }
        }
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Contador c = new Contador();
        c.start();
        c.join();
        System.out.println("Contador terminado");
    }
}
```

---

## ✅ CONSEJO FINAL

- Memoriza las funciones clave de los hilos (`start`, `run`, `sleep`, `join`)
- Haz al menos 3 ejercicios básicos de implementación
- Aprende a identificar errores comunes como usar `run()` en lugar de `start()`

---

🎓 ¡Este resumen es ideal para repasar justo antes del examen!
