# FASE 3 — FileMensajeDAO (NDJSON)

Objetivos:
- Persistir mensajes en ficheros NDJSON (un JSON por línea) por sala.
- Controlar concurrencia de escritura por sala con un lock simple.
- Leer los últimos N mensajes leyendo el archivo completo (suficiente para 2º DAM).

Actividades:
1) Revisa las interfaces en `dao/interfaces/` (idénticas a fases previas).
2) Implementa `dao/impl/FileMensajeDAO.java` con `append` y lectura simple.
3) Ejecuta `demo/Fase3_Demo.java`, observa que persiste tras reinicio.

Cómo compilar (PowerShell):
```powershell
# Estando en FASE3_FileDAO/src
javac .\dao\interfaces\Mensaje.java .\dao\interfaces\MensajeDAO.java .\dao\impl\FileMensajeDAO.java .\demo\Fase3_Demo.java
java demo.Fase3_Demo
```

Notas:
- Directorio de datos: `src/data/` (puedes cambiarlo en el demo).
- Se usan `StandardOpenOption.CREATE, APPEND` y UTF‑8.
