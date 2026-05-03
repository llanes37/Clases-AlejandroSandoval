package com.ut7.app;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class SimpleServer {

    private static final List<String> alumnos = Collections.synchronizedList(new ArrayList<>());

    public static void main(String[] args) throws Exception {
        int port = 8080;
        // Permitir indicar puerto como primer argumento o mediante la variable de entorno PORT
        if (args != null && args.length > 0) {
            try { port = Integer.parseInt(args[0]); } catch (Exception ignored) {}
        } else {
            String env = System.getenv("PORT");
            if (env != null && !env.isEmpty()) {
                try { port = Integer.parseInt(env); } catch (Exception ignored) {}
            }
        }
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", SimpleServer::handleIndex);
        server.createContext("/alumnos", SimpleServer::handleAlumnos);
        server.createContext("/nuevo-alumno", SimpleServer::handleNuevoAlumno);
        server.createContext("/guardar-alumno", SimpleServer::handleGuardarAlumno);
        server.createContext("/eliminar-alumno", SimpleServer::handleEliminarAlumno);
        server.createContext("/teoria", SimpleServer::handleTeoria);
        server.createContext("/formulario", SimpleServer::handleFormulario);
        server.createContext("/procesar", SimpleServer::handleProcesar);
        server.createContext("/opciones", SimpleServer::handleOpciones);
        server.createContext("/procesar-opciones", SimpleServer::handleProcesarOpciones);
        server.createContext("/usuarios", SimpleServer::handleUsuarios);

        server.setExecutor(null);
        System.out.println("Server started at http://localhost:" + port + "/");
        server.start();
    }

    private static void handleIndex(HttpExchange ex) throws IOException {
        String tpl = readResource("templates/index.html");
        tpl = tpl.replace("%%mensaje%%", "¡Bienvenido a Spring Boot con Thymeleaf (modo simple)! ");
        sendHtml(ex, tpl);
    }

    private static void handleAlumnos(HttpExchange ex) throws IOException {
        String tpl = readResource("templates/alumnos.html");
        StringBuilder items = new StringBuilder();
        synchronized (alumnos) {
            for (String a : alumnos) {
                items.append("<li>").append(escapeHtml(a)).append("</li>");
            }
        }
        tpl = tpl.replace("%%alumnos_items%%", items.toString());
        sendHtml(ex, tpl);
    }

    private static void handleNuevoAlumno(HttpExchange ex) throws IOException {
        String tpl = readResource("templates/nuevo_alumno.html");
        sendHtml(ex, tpl);
    }

    private static void handleGuardarAlumno(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendRedirect(ex, "/alumnos");
            return;
        }
        Map<String, String> form = parseForm(ex);
        String nombre = form.getOrDefault("nombre", "").trim();
        if (!nombre.isEmpty()) {
            alumnos.add(nombre);
        }
        sendRedirect(ex, "/alumnos");
    }

    private static void handleEliminarAlumno(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendRedirect(ex, "/alumnos");
            return;
        }
        Map<String, String> form = parseForm(ex);
        String nombre = form.getOrDefault("nombre", "").trim();
        if (!nombre.isEmpty()) {
            alumnos.remove(nombre);
        }
        sendRedirect(ex, "/alumnos");
    }

    private static void handleTeoria(HttpExchange ex) throws IOException {
        String tpl = readResource("templates/teoria.html");
        tpl = tpl.replace("%%titulo%%", "UT7 - Teoría sobre MVC, Controladores y Thymeleaf");
        tpl = tpl.replace("%%descripcion%%", "Esta vista sirve para explicar los conceptos clave sobre controladores, rutas, atributos y plantillas en Spring Boot usando Thymeleaf.");
        sendHtml(ex, tpl);
    }

    private static void handleFormulario(HttpExchange ex) throws IOException {
        String tpl = readResource("templates/formulario.html");
        sendHtml(ex, tpl);
    }

    private static void handleProcesar(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendRedirect(ex, "/formulario");
            return;
        }
        Map<String, String> form = parseForm(ex);
        String nombre = form.getOrDefault("nombre", "");
        int edad = 0;
        try { edad = Integer.parseInt(form.getOrDefault("edad", "0")); } catch (Exception ignored) {}
        String mensaje = (edad < 18) ? "Eres menor de edad." : "Eres mayor de edad.";
        String tpl = readResource("templates/resultado.html");
        tpl = tpl.replace("%%nombre%%", escapeHtml(nombre));
        tpl = tpl.replace("%%edad%%", String.valueOf(edad));
        tpl = tpl.replace("%%mensaje%%", mensaje);
        sendHtml(ex, tpl);
    }

    private static void handleOpciones(HttpExchange ex) throws IOException {
        String tpl = readResource("templates/opciones.html");
        sendHtml(ex, tpl);
    }

    private static void handleProcesarOpciones(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendRedirect(ex, "/opciones");
            return;
        }
        Map<String, String> form = parseForm(ex);
        String lenguaje = form.getOrDefault("lenguaje", "");
        String tpl = readResource("templates/opciones_resultado.html");
        tpl = tpl.replace("%%lenguaje%%", escapeHtml(lenguaje));
        tpl = tpl.replace("%%mensaje%%", "Has elegido el lenguaje: " + escapeHtml(lenguaje));
        sendHtml(ex, tpl);
    }

    private static void handleUsuarios(HttpExchange ex) throws IOException {
        String tpl = readResource("templates/usuarios.html");
        String[] usuarios = {"Ana", "Luis", "Carlos", "Lucía"};
        StringBuilder sb = new StringBuilder();
        for (String u : usuarios) sb.append("<li>").append(escapeHtml(u)).append("</li>");
        tpl = tpl.replace("%%usuarios_items%%", sb.toString());
        sendHtml(ex, tpl);
    }

    private static void sendHtml(HttpExchange ex, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        Headers h = ex.getResponseHeaders();
        h.set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendRedirect(HttpExchange ex, String location) throws IOException {
        Headers h = ex.getResponseHeaders();
        h.set("Location", location);
        ex.sendResponseHeaders(302, -1);
        ex.close();
    }

    private static Map<String, String> parseForm(HttpExchange ex) throws IOException {
        InputStream in = ex.getRequestBody();
        String body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            if (pair.isEmpty()) continue;
            String[] kv = pair.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(k, v);
        }
        return map;
    }

    private static String readResource(String path) throws IOException {
        try (InputStream is = SimpleServer.class.getClassLoader().getResourceAsStream(path)) {
            if (is == null) return "";
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
