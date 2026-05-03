# 🌊 Ejercicios UDP — Fase 2 (Opcional pero recomendado)

> Practica sockets UDP: sin conexión, mensajes no garantizados, más rápidos y ligeros.

---

## 1) Eco básico

- Arranca `ChatFase2_UDP_Servidor` en puerto 5001.
- Envía mensajes con `ChatFase2_UDP_Cliente`.
- Cambia host a otra máquina en la LAN y prueba.

## 2) Mayúsculas y contador

- Modifica el servidor para responder `ECHO[n]: <MAYÚSCULAS>` donde `n` es un contador por IP:puerto.

## 3) Timestamp en eco

- Añade a la respuesta: `[HH:mm:ss] ECHO: mensaje`.

## 4) Fragmentación y límites

- ¿Qué ocurre si envías > 1500 bytes? Prueba con un string grande.
- Observa que UDP puede fragmentar (o perder).

## 5) Modo broadcast (avanzado)

- Envía a la dirección broadcast de tu red (ej: 192.168.1.255).
- Requiere habilitar `setBroadcast(true)` en el socket del cliente.

---

## Tips

- UDP no garantiza entrega: implementa reintentos si hace falta.
- No hay `accept()`: el servidor usa un único `DatagramSocket` y `receive()`.
