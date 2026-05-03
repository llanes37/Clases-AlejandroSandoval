# 🔐 Guía rápida: TLS/SSL con SSLSocket/SSLServerSocket

> Objetivo: asegurar el chat TCP con cifrado TLS usando un certificado autofirmado. Ideal como extensión de Fase 2.

---

## 1) Crear certificado autofirmado (JKS)

Desde PowerShell (JDK instalado):

```powershell
# Crea almacén JKS con clave y certificado
keytool -genkeypair -alias chat -keyalg RSA -keysize 2048 -validity 365 -keystore chat.jks -storepass changeit -keypass changeit -dname "CN=localhost, OU=PSP, O=Centro, L=Ciudad, S=Provincia, C=ES"

# Opcional: exportar certificado público
keytool -export -alias chat -keystore chat.jks -storepass changeit -file chat.cer
```

Coloca `chat.jks` junto al `.java` del servidor.

---

## 2) Servidor TLS básico

Pseudocódigo:

```java
System.setProperty("javax.net.ssl.keyStore", "chat.jks");
System.setProperty("javax.net.ssl.keyStorePassword", "changeit");
SSLServerSocketFactory ssf = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
SSLServerSocket server = (SSLServerSocket) ssf.createServerSocket(5443);
Socket s = server.accept();
// Leer/escribir como en TCP normal (streams)
```

---

## 3) Cliente TLS básico (confianza insegura para demo)

Para pruebas locales con autofirmado:

```java
System.setProperty("javax.net.ssl.trustStore", "chat.jks");
System.setProperty("javax.net.ssl.trustStorePassword", "changeit");
SSLSocketFactory sf = (SSLSocketFactory) SSLSocketFactory.getDefault();
SSLSocket sock = (SSLSocket) sf.createSocket("localhost", 5443);
// Usar BufferedReader/PrintWriter
```

En producción se usaría un truststore distinto y certificados válidos.

---

## 4) Buenas prácticas

- Usar puertos estándar TLS (443/8443/5443) según contexto.
- Forzar protocolos modernos (TLSv1.2+).
- Validar identidad del servidor (no usar mismo keystore como truststore en real).
- Rotar certificados antes de caducar.

---

## 5) Retos propuestos

- Añadir TLS a `ChatFase2_Servidor` y `ChatFase2_Cliente`.
- Forzar lista de ciphers y protocolo TLS.
- Habilitar mTLS (cliente presenta certificado) y permitir solo clientes autorizados.
```
System.setProperty("javax.net.ssl.keyStore", ...);
System.setProperty("javax.net.ssl.trustStore", ...);
server.setNeedClientAuth(true);
```

---

Con esto, tu chat TCP pasa a ser seguro sobre la red. 💪
