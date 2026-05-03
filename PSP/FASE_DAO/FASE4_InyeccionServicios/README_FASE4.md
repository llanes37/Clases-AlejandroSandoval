# FASE 4 — Inyección de Servicios (DI sin frameworks)

Objetivos:
- Inyectar `MensajeDAO` en una clase de servicio (`ChatService`) para desacoplar la lógica de negocio.
- Conmutar entre `Memory` y `File` sin cambiar el servicio.

Actividades:
1) Revisa `app/ChatService.java` cómo recibe el DAO por constructor.
2) Ejecuta `demo/Fase4_Demo.java` con y sin parámetro `file`.

Cómo compilar (PowerShell):
```powershell
# Estando en FASE4_InyeccionServicios/src
# Compilar interfaces + impl + servicio + demo
javac .\dao\interfaces\Mensaje.java .\dao\interfaces\MensajeDAO.java .\dao\impl\MemoryMensajeDAO.java .\app\ChatService.java .\demo\Fase4_Demo.java
java demo.Fase4_Demo           # usa Memory por defecto
# Para usar FileDAO añade su clase al compilado y pásale el flag en ejecución
javac .\dao\impl\FileMensajeDAO.java
java demo.Fase4_Demo file
```
