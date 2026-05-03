# PROYECTO — Mini Chat DAO

Objetivo: construir un mini-chat de consola usando `MensajeDAO`, conmutando entre memoria y fichero sin tocar la lógica.

Requisitos:
- `MainProyectoDAO` acepta `--backend=memory|file` y `--sala=<nombre>`.
- Operaciones: enviar mensaje y listar últimos N.

Cómo compilar (PowerShell):
```powershell
# Estando en PROYECTO_DAO/src
javac .\dao\interfaces\Mensaje.java .\dao\interfaces\MensajeDAO.java .\dao\impl\MemoryMensajeDAO.java .\dao\impl\FileMensajeDAO.java .\app\MainProyectoDAO.java
# Ejecutar con memoria
java app.MainProyectoDAO --backend=memory --sala=general
# Ejecutar con fichero
java app.MainProyectoDAO --backend=file --sala=general
```
