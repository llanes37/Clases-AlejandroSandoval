# FASE 2 — MemoryMensajeDAO (in-memory)

Objetivos:
- Implementar una primera persistencia en memoria con límite por sala.
- Practicar concurrencia básica con `ConcurrentHashMap` y sincronización fina.

Actividades:
1) Revisa `dao/interfaces/Mensaje.java` y `MensajeDAO.java` (idénticos a Fase 1).
2) Implementa `dao/impl/MemoryMensajeDAO.java` (cola por sala con tamaño máximo).
3) Ejecuta `demo/Fase2_Demo.java` y valida el límite de mensajes.

Cómo compilar (PowerShell):
```powershell
# Estando en FASE2_MemoryDAO/src
javac .\dao\interfaces\Mensaje.java .\dao\interfaces\MensajeDAO.java .\dao\impl\MemoryMensajeDAO.java .\demo\Fase2_Demo.java
java demo.Fase2_Demo
```

Notas:
- Usamos `Deque` por sala. Cuando se supera el máximo, se expulsan los más antiguos.
- Sincronizamos por deque para minimizar bloqueos cruzados.
