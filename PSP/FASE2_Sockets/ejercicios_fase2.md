# 🎯 EJERCICIOS FASE 2: Sockets TCP
## Programación de Servicios y Procesos - 2º DAM

---

## 📋 ÍNDICE DE EJERCICIOS

| Ejercicio | Dificultad | Concepto Principal | Tiempo Estimado |
|-----------|------------|-------------------|-----------------|
| 1. Mensaje en Mayúsculas | ⭐ | Transformación básica | 10 min |
| 2. Timestamp en Mensajes | ⭐⭐ | Formateo de fechas | 15 min |
| 3. Contador de Mensajes | ⭐⭐ | Variables de estado | 20 min |
| 4. Broadcast Mejorado | ⭐⭐⭐ | Sincronización | 25 min |
| 5. Sistema de Salas | ⭐⭐⭐⭐ | Estructuras complejas | 35 min |
| 6. Mensajes Privados | ⭐⭐⭐⭐ | Comunicación directa | 30 min |
| **BONUS: Chat Persistente** | ⭐⭐⭐⭐⭐ | Ficheros | 40 min |

---

## 📝 INSTRUCCIONES GENERALES

### ✅ Antes de Empezar

1. ✔️ Has compilado y ejecutado `ChatFase2_Servidor.java` con éxito
2. ✔️ Has probado conectar múltiples clientes
3. ✔️ Entiendes cómo funciona el broadcast de mensajes
4. ✔️ Has leído el código con comentarios

### 🎯 Objetivo de los Ejercicios

Cada ejercicio añade **UNA nueva funcionalidad** al chat.
- Empieza por el Ejercicio 1 (más fácil)
- Avanza secuencialmente
- No pases al siguiente hasta dominar el actual
- Los ejercicios se construyen uno sobre otro

### 📂 Archivos a Modificar

- **Ejercicios 1-3:** Solo `ChatFase2_Servidor.java`
- **Ejercicios 4-6:** Servidor y Cliente
- **Bonus:** Servidor + nueva clase de persistencia

---

## 🔰 EJERCICIO 1: Mensajes en Mayúsculas
**Dificultad:** ⭐ | **Tiempo:** 10 minutos | **Archivo:** `ChatFase2_Servidor.java`

### 🎯 Objetivo
Modificar el servidor para que convierta todos los mensajes a MAYÚSCULAS antes de hacer broadcast.

### 📋 Requisitos

```
Usuario envía: "Hola a todos"
Servidor difunde: "HOLA A TODOS"
```

### 💡 Pistas

1. Busca donde se hace el broadcast del mensaje
2. Usa el método `toUpperCase()` de String
3. Solo convierte mensajes normales, NO comandos

### ✅ Resultado Esperado

```
Terminal Cliente 1:
> hola amigos
✅ Mensaje enviado

Terminal Cliente 2:
[Usuario1]: HOLA AMIGOS
```

### 🧪 Prueba de Validación

```java
// Cliente 1 envía
"esto es una prueba"

// Todos los clientes reciben
"[Usuario1]: ESTO ES UNA PRUEBA"
```

### 🎓 Conceptos Aprendidos
- Transformación de datos antes de transmitir
- Separación entre comandos y mensajes normales
- Uso de métodos String

---

## 🔰 EJERCICIO 2: Timestamp en Mensajes
**Dificultad:** ⭐⭐ | **Tiempo:** 15 minutos | **Archivo:** `ChatFase2_Servidor.java`

### 🎯 Objetivo
Añadir marca de tiempo (timestamp) a cada mensaje en formato `[HH:MM:SS]`.

### 📋 Requisitos

```
Formato final: [14:32:15] [Usuario1]: Hola
```

### 💡 Pistas

```java
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Obtener hora actual
LocalTime ahora = LocalTime.now();

// Formatear
DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm:ss");
String horaFormateada = ahora.format(formato);
```

### ✅ Resultado Esperado

```
[14:32:15] [Ana]: Buenas tardes
[14:32:18] [Luis]: Hola Ana
[14:32:25] [Maria]: Que tal?
```

### 🧪 Prueba de Validación

1. Envía 3 mensajes con 5 segundos de diferencia
2. Verifica que el timestamp cambia
3. Comprueba que el formato sea `HH:mm:ss`

### 🎓 Conceptos Aprendidos
- Uso de `java.time.LocalTime`
- Formateo de fechas/horas
- Concatenación de strings formateados

---

## 🔰 EJERCICIO 3: Contador de Mensajes por Sesión
**Dificultad:** ⭐⭐ | **Tiempo:** 20 minutos | **Archivo:** `ChatFase2_Servidor.java`

### 🎯 Objetivo
Cada cliente mantiene un contador de mensajes enviados. Al desconectarse, mostrar estadísticas.

### 📋 Requisitos

```
Cliente envía 5 mensajes durante su sesión.
Al desconectarse, el servidor muestra:

❌ Usuario1 desconectado
📊 Estadísticas de sesión:
   - Mensajes enviados: 5
   - Tiempo conectado: 3 minutos
```

### 💡 Pistas

```java
// En ManejadorCliente, añade variables de instancia
private int contadorMensajes = 0;
private long tiempoInicio;

// En run(), al inicio
tiempoInicio = System.currentTimeMillis();

// Al recibir mensaje normal
contadorMensajes++;

// Al desconectar
long tiempoTotal = System.currentTimeMillis() - tiempoInicio;
long minutos = tiempoTotal / 60000;
```

### ✅ Resultado Esperado

```
Cliente envía:
> Hola
> Como estan?
> Adios
> /salir

Servidor muestra:
❌ Usuario1 desconectado
📊 Estadísticas:
   - Mensajes enviados: 3
   - Tiempo conectado: 2 minutos
```

### 🧪 Prueba de Validación

1. Conecta un cliente
2. Envía exactamente 10 mensajes
3. Espera 1 minuto
4. Desconecta con `/salir`
5. Verifica que muestre: 10 mensajes, 1 minuto

### 🎓 Conceptos Aprendidos
- Variables de instancia en hilos
- Medición de tiempo con `System.currentTimeMillis()`
- Cálculos de duración
- Estadísticas por sesión

---

## 🔰 EJERCICIO 4: Broadcast con Confirmación
**Dificultad:** ⭐⭐⭐ | **Tiempo:** 25 minutos | **Archivos:** Servidor

### 🎯 Objetivo
Al hacer broadcast, contar cuántos clientes recibieron el mensaje y notificar al remitente.

### 📋 Requisitos

```
Cliente 1 envía: "Hola"

Cliente 1 recibe confirmación:
✅ Mensaje enviado a 3 clientes
```

### 💡 Pistas

```java
// Modificar método broadcast para que retorne int
public static int broadcast(String mensaje, ManejadorCliente remitente) {
    int contador = 0;
    synchronized (clientesConectados) {
        for (ManejadorCliente cliente : new ArrayList<>(clientesConectados)) {
            if (cliente != remitente && cliente.isConectado()) {
                cliente.enviarMensaje(mensaje);
                contador++;
            }
        }
    }
    return contador;
}

// Usar el resultado
int enviados = broadcast(mensajeFormateado, this);
salida.println("✅ Mensaje enviado a " + enviados + " cliente(s)");
```

### ✅ Resultado Esperado

```
Servidor con 4 clientes conectados.
Cliente 1 envía mensaje.

Cliente 1 recibe:
✅ Mensaje enviado a 3 cliente(s)

Clientes 2, 3, 4 reciben:
[Usuario1]: Hola
```

### 🧪 Prueba de Validación

1. Conecta 5 clientes
2. Desde Cliente 1, envía "Test"
3. Verifica que Cliente 1 reciba: "✅ Mensaje enviado a 4 cliente(s)"
4. Desconecta 2 clientes
5. Envía otro mensaje
6. Verifica: "✅ Mensaje enviado a 2 cliente(s)"

### 🎓 Conceptos Aprendidos
- Métodos que retornan valores
- Feedback inmediato al usuario
- Conteo de operaciones en bucles

---

## 🔰 EJERCICIO 5: Sistema de Salas de Chat
**Dificultad:** ⭐⭐⭐⭐ | **Tiempo:** 35 minutos | **Archivos:** Servidor

### 🎯 Objetivo
Implementar salas de chat. Los usuarios solo ven mensajes de su sala actual.

### 📋 Requisitos

```
Comandos nuevos:
/salas           - Lista salas disponibles
/sala <nombre>   - Entrar a una sala
/salir_sala      - Volver a sala general
```

### 💡 Pistas

```java
// Añadir en ManejadorCliente
private String salaActual = "General"; // Sala por defecto

// Modificar broadcast
public static void broadcast(String mensaje, ManejadorCliente remitente, String sala) {
    synchronized (clientesConectados) {
        for (ManejadorCliente cliente : new ArrayList<>(clientesConectados)) {
            if (cliente != remitente && 
                cliente.isConectado() && 
                cliente.getSalaActual().equals(sala)) {
                cliente.enviarMensaje(mensaje);
            }
        }
    }
}

// Comando /sala
case "/sala":
    if (partes.length > 1) {
        String nuevaSala = partes[1].trim();
        salaActual = nuevaSala;
        salida.println("✅ Te has unido a la sala: " + nuevaSala);
        broadcast("📢 " + nombreUsuario + " entró a la sala", this, salaActual);
    }
    break;
```

### ✅ Resultado Esperado

```
Cliente 1:
> /sala Java
✅ Te has unido a la sala: Java
> Alguien sabe sobre Sockets?

Cliente 2 (en sala General):
[No recibe el mensaje]

Cliente 3:
> /sala Java
📢 Usuario3 entró a la sala
> [Usuario1]: Alguien sabe sobre Sockets?
```

### 🧪 Prueba de Validación

1. Conecta 4 clientes
2. Cliente 1 y 2 → `/sala Java`
3. Cliente 3 y 4 → `/sala Python`
4. Cliente 1 envía mensaje
5. Verifica que SOLO Cliente 2 lo recibe
6. Cliente 3 envía mensaje
7. Verifica que SOLO Cliente 4 lo recibe

### 🎓 Conceptos Aprendidos
- Filtrado condicional en broadcast
- Variables de estado por usuario
- Grupos/canales en aplicaciones
- Comandos con parámetros

---

## 🔰 EJERCICIO 6: Mensajes Privados
**Dificultad:** ⭐⭐⭐⭐ | **Tiempo:** 30 minutos | **Archivos:** Servidor

### 🎯 Objetivo
Enviar mensajes privados a un usuario específico.

### 📋 Requisitos

```
Comando nuevo:
/privado <usuario> <mensaje>

Ejemplo:
/privado Ana Hola Ana, como estas?

Ana recibe:
📩 [PRIVADO] Usuario1: Hola Ana, como estas?
```

### 💡 Pistas

```java
// Nuevo método
public static boolean enviarPrivado(String destinatario, String mensaje, 
                                    ManejadorCliente remitente) {
    synchronized (clientesConectados) {
        for (ManejadorCliente cliente : clientesConectados) {
            if (cliente.getNombreUsuario().equalsIgnoreCase(destinatario) && 
                cliente.isConectado()) {
                String mensajeFormateado = "📩 [PRIVADO] " + 
                    remitente.getNombreUsuario() + ": " + mensaje;
                cliente.enviarMensaje(mensajeFormateado);
                return true;
            }
        }
    }
    return false; // Usuario no encontrado
}

// Comando /privado
case "/privado":
    if (partes.length > 1) {
        String[] args = partes[1].split(" ", 2);
        if (args.length == 2) {
            String destinatario = args[0];
            String mensajePrivado = args[1];
            
            if (enviarPrivado(destinatario, mensajePrivado, this)) {
                salida.println("✅ Mensaje privado enviado a " + destinatario);
            } else {
                salida.println("❌ Usuario '" + destinatario + "' no encontrado");
            }
        } else {
            salida.println("❌ Uso: /privado <usuario> <mensaje>");
        }
    }
    break;
```

### ✅ Resultado Esperado

```
Cliente 1 (Ana):
> /privado Luis Hola Luis!
✅ Mensaje privado enviado a Luis

Cliente 2 (Luis):
📩 [PRIVADO] Ana: Hola Luis!

Cliente 3 (María):
[No recibe nada]
```

### 🧪 Prueba de Validación

1. Conecta 3 clientes: Ana, Luis, María
2. Ana envía: `/privado Luis Test privado`
3. Verifica que SOLO Luis recibe el mensaje
4. Luis responde: `/privado Ana Hola Ana!`
5. Verifica que SOLO Ana recibe
6. Prueba enviar a usuario inexistente:
   ```
   > /privado Pedro Hola
   ❌ Usuario 'Pedro' no encontrado
   ```

### 🎓 Conceptos Aprendidos
- Búsqueda en colecciones
- Mensajes unicast vs broadcast
- Validación de entrada de usuario
- Parsing de comandos complejos

---

## 🏆 EJERCICIO BONUS: Chat Persistente
**Dificultad:** ⭐⭐⭐⭐⭐ | **Tiempo:** 40 minutos | **Archivos:** Servidor + nuevo

### 🎯 Objetivo
Guardar todos los mensajes en un archivo `historial.txt` y permitir ver los últimos 10 mensajes al conectarse.

### 📋 Requisitos

```
1. Cada mensaje se guarda con formato:
   [2024-10-23 14:32:15] [Usuario1]: Mensaje

2. Al conectarse, el cliente recibe:
   📖 Últimos 10 mensajes:
   [2024-10-23 14:30:00] [Ana]: Hola
   [2024-10-23 14:31:05] [Luis]: Que tal
   ...

3. Comando nuevo:
   /historial <n> → Muestra últimos n mensajes
```

### 💡 Pistas

```java
import java.nio.file.*;
import java.io.IOException;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Clase helper para persistencia
class HistorialChat {
    
    private static final String ARCHIVO = "historial.txt";
    private static final DateTimeFormatter FORMATO = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // Guardar mensaje
    public static synchronized void guardarMensaje(String usuario, String mensaje) {
        try {
            String timestamp = LocalDateTime.now().format(FORMATO);
            String linea = "[" + timestamp + "] [" + usuario + "]: " + mensaje + "\n";
            
            Files.write(
                Paths.get(ARCHIVO), 
                linea.getBytes(), 
                StandardOpenOption.CREATE, 
                StandardOpenOption.APPEND
            );
            
        } catch (IOException e) {
            System.err.println("Error guardando mensaje: " + e.getMessage());
        }
    }
    
    // Leer últimos N mensajes
    public static List<String> leerUltimosMensajes(int cantidad) {
        try {
            List<String> todasLineas = Files.readAllLines(Paths.get(ARCHIVO));
            int inicio = Math.max(0, todasLineas.size() - cantidad);
            return todasLineas.subList(inicio, todasLineas.size());
            
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }
}

// En ManejadorCliente, al enviar mensaje
if (!mensajeCliente.startsWith("/")) {
    HistorialChat.guardarMensaje(nombreUsuario, mensajeCliente);
    // ... resto del código
}

// Al conectar nuevo cliente
salida.println("📖 Últimos 10 mensajes:");
for (String linea : HistorialChat.leerUltimosMensajes(10)) {
    salida.println(linea);
}
salida.println();

// Comando /historial
case "/historial":
    int cantidad = 10;
    if (partes.length > 1) {
        try {
            cantidad = Integer.parseInt(partes[1]);
        } catch (NumberFormatException e) {
            salida.println("❌ Número inválido");
            break;
        }
    }
    
    salida.println("📖 Últimos " + cantidad + " mensajes:");
    for (String linea : HistorialChat.leerUltimosMensajes(cantidad)) {
        salida.println(linea);
    }
    break;
```

### ✅ Resultado Esperado

```
Cliente 1 conecta:
📖 Últimos 10 mensajes:
[2024-10-23 13:00:00] [Ana]: Hola a todos
[2024-10-23 13:01:15] [Luis]: Buenas
...
[2024-10-23 13:09:45] [María]: Hasta luego

✅ Bienvenido al chat, Usuario1

Cliente 1:
> /historial 20
📖 Últimos 20 mensajes:
[2024-10-23 12:45:00] [Pedro]: Mensaje antiguo
...
```

### 🧪 Prueba de Validación

1. Inicia el servidor (debe crear `historial.txt` si no existe)
2. Conecta Cliente 1 y envía 5 mensajes
3. Desconecta Cliente 1
4. Verifica que `historial.txt` contenga las 5 líneas
5. Conecta Cliente 2
6. Verifica que Cliente 2 recibe los últimos 10 mensajes automáticamente
7. Cliente 2 ejecuta `/historial 3`
8. Verifica que recibe solo los últimos 3 mensajes

### 🎓 Conceptos Aprendidos
- Persistencia con Files API
- Lectura/escritura de archivos
- StandardOpenOption.APPEND
- Formateo de fechas completas
- Manejo de archivos no existentes
- Operaciones sincronizadas en archivos

---

## 📊 RÚBRICA DE EVALUACIÓN

### ✅ Criterios de Completitud

| Ejercicio | Compilación | Funcional | Código Limpio | Documentado |
|-----------|------------|-----------|---------------|-------------|
| 1. Mayúsculas | ✔️ | ✔️ | ✔️ | ✔️ |
| 2. Timestamp | ✔️ | ✔️ | ✔️ | ✔️ |
| 3. Contador | ✔️ | ✔️ | ✔️ | ✔️ |
| 4. Confirmación | ✔️ | ✔️ | ✔️ | ✔️ |
| 5. Salas | ✔️ | ✔️ | ✔️ | ✔️ |
| 6. Privados | ✔️ | ✔️ | ✔️ | ✔️ |
| Bonus: Historial | ✔️ | ✔️ | ✔️ | ✔️ |

### 🎯 Puntuación

- **Ejercicios 1-3:** 10 puntos cada uno (básico)
- **Ejercicios 4-6:** 15 puntos cada uno (avanzado)
- **Bonus:** 25 puntos (experto)
- **TOTAL:** 100 puntos + 25 bonus = **125 puntos**

### 📈 Niveles de Dominio

| Puntos | Nivel | Descripción |
|--------|-------|-------------|
| 0-30 | 🌱 Iniciante | Domina conceptos básicos |
| 31-60 | 🔧 Intermedio | Resuelve problemas complejos |
| 61-85 | 🚀 Avanzado | Arquitectura sólida |
| 86-100 | 💎 Experto | Código profesional |
| 101-125 | 🏆 Maestro | Persistencia + extras |

---

## 🔗 SIGUIENTES PASOS

### ✅ Has Completado los Ejercicios

1. ✔️ **Revisión de código:** Asegúrate de que todo compila sin warnings
2. ✔️ **Pruebas exhaustivas:** Verifica edge cases (qué pasa con salas vacías, usuarios duplicados, etc.)
3. ✔️ **Documentación:** Añade comentarios explicando tu lógica
4. ✔️ **Commits Git:** Guarda cada ejercicio como commit separado

### 🚀 Listo para Fase 3

Si has completado al menos los ejercicios 1-5, estás listo para:

**📂 FASE 3: API REST con HttpServer**
- Convertir el chat TCP en API REST
- Endpoints HTTP GET/POST
- JSON para intercambio de datos
- Testing con Thunder Client/Postman

---

## 💡 CONSEJOS FINALES

### ✨ Buenas Prácticas

```java
// ❌ EVITAR
String msg = entrada.readLine();
broadcast(msg, this);

// ✅ HACER
String mensajeCliente = entrada.readLine();
if (mensajeCliente != null && !mensajeCliente.trim().isEmpty()) {
    String mensajeFormateado = formatearMensaje(nombreUsuario, mensajeCliente);
    broadcast(mensajeFormateado, this);
}
```

### 🐛 Debugging

```java
// Añadir logging para depuración
System.out.println("[DEBUG] Usuario: " + nombreUsuario + 
                   ", Sala: " + salaActual + 
                   ", Mensaje: " + mensaje);
```

### 🧪 Testing Sistemático

1. **Happy Path:** Todo funciona correctamente
2. **Edge Cases:** Entradas vacías, nombres duplicados
3. **Stress Test:** 10+ clientes simultáneos
4. **Error Handling:** Desconexiones abruptas

---

## 🎓 ¡FELICIDADES!

Has completado la práctica de Sockets TCP de la Fase 2.

**Habilidades Desbloqueadas:**
- ✅ Arquitectura Cliente-Servidor
- ✅ Programación con Sockets
- ✅ Multithreading avanzado
- ✅ Protocolo de comandos
- ✅ Persistencia de datos

**🚀 Siguiente Desafío:**
📂 **FASE 3:** Convertir este chat en una **API REST** con **HttpServer**

---

**Última actualización:** Octubre 2024  
**Curso:** PSP - 2º DAM  
**Proyecto:** Evolutivo - Fase 2
