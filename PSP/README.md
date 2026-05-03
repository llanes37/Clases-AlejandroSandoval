# 🚀 INICIO RÁPIDO - Proyecto Evolutivo PSP

> **¡Bienvenido al mejor curso de PSP!** Aquí está todo lo que necesitas para empezar.

---

## 📁 Navegación Rápida

### 🎯 Empezar desde cero
👉 Lee primero: [`00_PROYECTO_EVOLUTIVO_GUIA.md`](./00_PROYECTO_EVOLUTIVO_GUIA.md)

### 🗺️ Ver el mapa completo del proyecto
👉 Consulta: [`MAPA_VISUAL_PROYECTO.md`](./MAPA_VISUAL_PROYECTO.md)

---

## 📚 Fases del Proyecto

### ⭐ FASE 1: Hilos Básicos (2-3 horas)
```
📂 FASE1_HilosBasicos/
   ├── 📖 README_Fase1.md (empieza aquí)
   ├── 💻 ChatFase1_ConsolaSimple.java (código)
   └── 📝 ejercicios_fase1.md (práctica)
```
**¿Qué aprenderás?** Thread, Runnable, start(), sleep(), join()

👉 [Ir a Fase 1](./FASE1_HilosBasicos/README_Fase1.md)

---

### ⭐⭐ FASE 2: Sockets TCP (3-4 horas)
```
📂 FASE2_Sockets/
   ├── 📖 README_Fase2.md (empieza aquí)
   ├── 💻 ChatFase2_Servidor.java
   ├── 💻 ChatFase2_Cliente.java
   └── 📝 ejercicios_fase2.md
```
**¿Qué aprenderás?** Socket, ServerSocket, BufferedReader, PrintWriter

👉 [Ir a Fase 2](./FASE2_Sockets/README_Fase2.md)

---

### ⭐⭐ FASE 3: API REST (4-5 horas)
```
📂 FASE3_ApiRest/
   ├── 📖 README_Fase3.md (empieza aquí)
   ├── 💻 ChatFase3_ApiRest.java
   └── 📝 ejercicios_fase3.md
```
**¿Qué aprenderás?** HttpServer, endpoints REST, JSON manual

👉 [Ir a Fase 3](./FASE3_ApiRest/README_Fase3.md)

---

### ⭐⭐⭐ FASE 4: Persistencia (3-4 horas)
```
📂 FASE4_Persistencia/
   ├── 📖 README_Fase4.md (empieza aquí)
   ├── 💻 ChatFase4_ConHistorial.java
   └── 📝 ejercicios_fase4.md
```
**¿Qué aprenderás?** Files, leer/escribir JSON, persistencia de datos

👉 [Ir a Fase 4](./FASE4_Persistencia/README_Fase4.md)

---

### ⭐⭐⭐ FASE 5: Concurrencia Avanzada (5-6 horas)
```
📂 FASE5_ConcurrenciaAvanzada/
   ├── 📖 README_Fase5.md (empieza aquí)
   ├── 💻 ChatFase5_Multiusuario.java
   └── 📝 ejercicios_fase5.md
```
**¿Qué aprenderás?** ExecutorService, Callable, Future, pools de hilos

👉 [Ir a Fase 5](./FASE5_ConcurrenciaAvanzada/README_Fase5.md)

---

### 🏆 PROYECTO FINAL (8-10 horas)
```
📂 PROYECTO_FINAL/
   ├── 📖 InstruccionesProyectoFinal.md
   ├── 💻 ChatCompleto.java
   └── 📋 RubricaEvaluacion.md
```
**¿Qué harás?** Integrar todas las fases en un sistema profesional

👉 [Ir a Proyecto Final](./PROYECTO_FINAL/InstruccionesProyectoFinal.md)

---

## ⚡ Comandos Rápidos

### Compilar y ejecutar (Java puro)
```bash
# Compilar
javac NombreArchivo.java

# Ejecutar
java NombreArchivo
```

### Limpiar archivos .class
```bash
# Windows PowerShell
Remove-Item *.class

# Linux/Mac
rm *.class
```

### Probar servidor con telnet
```bash
telnet localhost 5000
```

### Probar API con curl
```bash
# GET
curl http://localhost:8080/mensajes

# POST
curl -X POST http://localhost:8080/mensajes -H "Content-Type: application/json" -d '{"usuario":"Ana","texto":"Hola"}'
```

---

## 🎯 Tu Progreso

Marca lo que has completado:

- [ ] ✅ Leí la guía principal
- [ ] ✅ Vi el mapa visual
- [ ] ⭐ Completé Fase 1
- [ ] ⭐⭐ Completé Fase 2
- [ ] ⭐⭐ Completé Fase 3
- [ ] ⭐⭐⭐ Completé Fase 4
- [ ] ⭐⭐⭐ Completé Fase 5
- [ ] 🏆 Completé Proyecto Final

---

## 🆘 ¿Necesitas Ayuda?

### Tengo un error de compilación
1. Verifica que Java esté instalado: `java -version`
2. Revisa que el nombre del archivo coincida con la clase
3. Busca errores de sintaxis (`;` faltantes, `{}` mal cerrados)

### El servidor no arranca
1. Verifica que el puerto no esté en uso
2. Prueba con otro puerto (ej: 5001, 8081)
3. Ejecuta como administrador si es puerto < 1024

### El cliente no se conecta
1. Asegúrate de que el servidor esté ejecutándose
2. Verifica la IP y puerto correctos
3. Comprueba el firewall

### No entiendo un concepto
1. Lee los comentarios del código detenidamente
2. Consulta el README de la fase
3. Revisa el mapa visual
4. Pregunta a tu profesor

---

## 📖 Documentación Adicional

### Teoría consolidada (archivos antiguos)
Si necesitas consultar los archivos teóricos originales:
- `UT0_ResumenTeoria.md` - Resumen general
- `UT1_HiloSimpleTeoria.md` - Teoría de hilos
- `UT2_ServiciosRed_Teoria.md` - Teoría de sockets
- Etc.

**Pero te recomendamos usar el proyecto evolutivo** que es más didáctico.

---

## 🎓 Metodología de Estudio

### Para aprobar (5-6)
- Completa Fases 1, 2 y 3
- Entiende conceptos básicos
- Ejecuta y modifica código

### Para notable (7-8)
- Completa hasta Fase 4
- Realiza ejercicios prácticos
- Crea variaciones del código

### Para sobresaliente (9-10)
- Completa todas las fases
- Proyecto final impecable
- Añade características extra

---

## 🚀 Consejos para el Éxito

1. **No saltes fases** - Cada una construye sobre la anterior
2. **Escribe código a mano** - No solo copies y pegues
3. **Experimenta** - Cambia valores, rompe cosas, aprende
4. **Comenta tu código** - Te ayudará a recordar después
5. **Prueba constantemente** - Ejecuta después de cada cambio
6. **Pide ayuda cuando te atasques** - No pierdas horas atascado
7. **Disfruta el proceso** - ¡Estás aprendiendo skills valiosas!

---

## 📊 Estadísticas del Proyecto

| Métrica | Valor |
|---------|-------|
| Total de líneas de código | ~3,000 |
| Archivos Java | 6 principales |
| Archivos Markdown | 15+ |
| Ejercicios prácticos | 30+ |
| Conceptos aprendidos | 50+ |
| Tiempo total estimado | 25-35 horas |

---

## 🎮 ¡Empieza Tu Aventura!

```
┌─────────────────────────────────────────┐
│                                         │
│     🎮 PROYECTO EVOLUTIVO PSP 🎮       │
│                                         │
│   De cero a héroe en programación      │
│   concurrente y servicios de red       │
│                                         │
│   👉 Empieza con: README_Fase1.md     │
│                                         │
└─────────────────────────────────────────┘
```

**¿Listo para empezar?**

👉 Ve a: [`FASE1_HilosBasicos/README_Fase1.md`](./FASE1_HilosBasicos/README_Fase1.md)

---

## 🌟 Características del Proyecto Final

Al terminar habrás construido:

✅ Sistema de chat multiusuario  
✅ Comunicación TCP y HTTP  
✅ API REST funcional  
✅ Persistencia de datos  
✅ Gestión avanzada de concurrencia  
✅ Salas de chat  
✅ Comandos especiales  
✅ Sistema de notificaciones  

**¡Un proyecto digno de tu portfolio!** 💼

---

## 📞 Contacto

- **Profesor:** Joaquín
- **Curso:** PSP - 2º DAM
- **Año:** 2025

---

*¡Mucha suerte y a programar!* 💪🚀

---

**Última actualización:** Octubre 2025  
**Versión:** 1.0
