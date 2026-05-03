# FASE 1 — Diseño de Interfaces DAO

Objetivos:
- Entender el problema de acoplamiento y la solución con interfaces DAO.
- Definir el modelo `Mensaje` y la interfaz `MensajeDAO`.
- Escribir un pequeño programa que use la interfaz (sin implementación real aún).

Actividades:
1) Lee y comenta el contrato en `dao/interfaces/MensajeDAO.java`.
2) Revisa el modelo `dao/interfaces/Mensaje.java` y su JSON simple.
3) Ejecuta `demo/Fase1_Demo.java` y observa cómo se programa contra la interfaz.

Cómo compilar (PowerShell, Windows):
```powershell
# Estando en FASE1_DisenoInterfaces/src
javac .\dao\interfaces\Mensaje.java .\dao\interfaces\MensajeDAO.java .\demo\Fase1_Demo.java
java demo.Fase1_Demo
```

Notas:
- No hay implementación real del DAO en esta fase; se usa una "stub" temporal para compilar.
- JSON se maneja manualmente para evitar dependencias externas.
