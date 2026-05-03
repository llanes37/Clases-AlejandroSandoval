# 🧪 Ejercicios Fase 5: Concurrencia Avanzada

> Reta tu servidor TCP para lograr robustez y características pro.

---

## Índice

| # | Ejercicio | Dificultad | Concepto | Tiempo |
|---|-----------|------------|----------|--------|
| 1 | Confirmación de entrega | ⭐⭐ | Conteo de difusiones | 15 min |
| 2 | Persistencia por sala | ⭐⭐⭐ | IO/NIO | 30 min |
| 3 | Reconexión por nombre | ⭐⭐⭐ | Estado | 25 min |
| 4 | Rate limiting | ⭐⭐⭐ | Robustez | 20 min |
| 5 | Moderación de sala | ⭐⭐⭐⭐ | Roles | 35 min |
| B | BONUS: Historial al entrar | ⭐⭐⭐⭐ | Integración | 40 min |

---

## 1) Confirmación de entrega ⭐⭐

- Tras difundir, informa al remitente cuántos clientes recibieron su mensaje.
- Pista: cuenta a cuántos `PrintWriter` enviaste.

---

## 2) Persistencia por sala ⭐⭐⭐

- Guarda cada mensaje en `salas/<sala>.log` con formato `[HH:mm:ss] [usuario] texto`.
- Crea carpeta `salas/` si no existe.
- Añade comando `/historial <n>` que muestra los últimos n mensajes de la sala.

---

## 3) Reconexión por nombre ⭐⭐⭐

- Si un usuario se reconecta con el mismo nombre, reasigna su sesión (si no está activo) o rechaza si ya está conectado.

---

## 4) Rate limiting ⭐⭐⭐

- No permitir más de 3 mensajes por segundo por usuario.
- Devuelve aviso si se excede.

---

## 5) Moderación de sala ⭐⭐⭐⭐

- Crea rol `mod` por sala. Comandos:
  - `/mod add <usuario>` → otorga rol
  - `/mod kick <usuario>` → expulsa de la sala
- Solo `mod` puede ejecutar esos comandos.

---

## BONUS) Historial al entrar ⭐⭐⭐⭐

- Al entrar a una sala, envía automáticamente los últimos 10 mensajes de esa sala.

---

## Validación rápida

1) Conecta 3 clientes, crea sala `Java` y `Python`.
2) Envía mensajes y ve que solo recibe la sala correspondiente.
3) Prueba `/privado`, `/usuarios`, desconexión, reconexión.

---

¡Con esto ya rozas nivel pro en concurrencia! 🚀
