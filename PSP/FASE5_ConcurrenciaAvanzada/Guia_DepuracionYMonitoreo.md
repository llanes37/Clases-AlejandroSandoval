# 🛠️ Guía de Depuración y Monitoreo (Fase 5)

> Aprende a diagnosticar hilos, bloqueos y rendimiento de tu servidor.

---

## 1) Herramientas

- VisualVM (incluido con varios JDKs): perfiles de CPU/memoria, hilos, GC
- Java Mission Control (JMC): grabaciones de vuelo (JFR)
- jstack: volcados de hilos desde terminal
- jcmd: utilidades avanzadas (GC, JFR, thread.print)

---

## 2) Inspección de hilos

1) Ejecuta `ChatFase5_Multiusuario`
2) Abre VisualVM → Local → selecciona el proceso
3) Pestaña Threads: observa estados (RUNNABLE, WAITING, TIMED_WAITING)
4) Fuerza carga conectando varios clientes y enviando mensajes

---

## 3) Obtener un thread dump (jstack)

```powershell
# Obtén el PID del proceso Java (por ejemplo con el Administrador de tareas)
jstack <PID> > dump_threads.txt
```

Analiza:
- Hilos bloqueados en `synchronized`/locks
- Deadlocks detectados

---

## 4) Detección de deadlocks

- Crea intencionadamente un deadlock (ejercicio de clase) y observa cómo lo reporta VisualVM/jstack.
- Estrategias para evitarlos: orden consistente de adquisición de locks, timeouts, usar estructuras concurrentes de alto nivel.

---

## 5) Monitoreo de rendimiento

- Usa VisualVM: Sampler/Profiler para CPU
- Mide tiempo por operación (timestamp en servidor)
- Observa GC y pausas; evita crear objetos innecesarios en bucles críticos

---

## 6) Buenas prácticas

- Evita bloqueos largos en el hilo de I/O (log pesado, E/S de disco)
- Usa pools adecuados y dimensiona según el equipo
- Restringe tamaño de colas/buffers para backpressure
- Añade logs con niveles y correlación de sesión/usuario

---

Con estas técnicas, podrás explicar y demostrar cómo escalar y estabilizar servicios en producción. 💡
