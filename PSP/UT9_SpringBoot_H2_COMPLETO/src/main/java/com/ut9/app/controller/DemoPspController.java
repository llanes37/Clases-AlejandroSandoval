package com.ut9.app.controller;

import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Controlador REST con ejemplos didácticos de PSP (concurrencia, IO, HTTP).
 */
@RestController
@RequestMapping("/api/demo")
public class DemoPspController {

    // 1) Concurrencia con CompletableFuture
    @GetMapping(value = "/sumaAsync", produces = MediaType.APPLICATION_JSON_VALUE)
    public CompletableFuture<Map<String, Integer>> sumaAsync(@RequestParam int a, @RequestParam int b) {
        return CompletableFuture.supplyAsync(() -> Map.of("resultado", a + b));
    }

    // 2) Método @Async que simula tarea lenta
    @Async
    @GetMapping(value = "/lento", produces = MediaType.TEXT_PLAIN_VALUE)
    public CompletableFuture<String> tareaLenta(@RequestParam(defaultValue = "1000") long ms) {
        return CompletableFuture.supplyAsync(() -> {
            try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
            return "OK tras " + ms + " ms";
        });
    }

    // 3) IO con NIO.2: escribir y leer archivo temporal
    @PostMapping(value = "/archivo", consumes = MediaType.TEXT_PLAIN_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public String escribirYLeer(@RequestBody String contenido) throws IOException {
        Path tmp = Files.createTempFile("psp_demo_", ".txt");
        Files.writeString(tmp, contenido, StandardCharsets.UTF_8);
        String leido = Files.readString(tmp, StandardCharsets.UTF_8);
        Files.deleteIfExists(tmp);
        return leido;
    }

    // 4) Cliente HTTP moderno (Java 11+)
    @GetMapping(value = "/httpbin", produces = MediaType.TEXT_PLAIN_VALUE)
    public String httpClientDemo() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        HttpRequest req = HttpRequest.newBuilder(URI.create("https://httpbin.org/get")).GET().build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        return res.body();
    }

    // 5) Tarea programada (log simple cada minuto)
    @Scheduled(fixedRate = 60000)
    public void tareaProgramada() {
        // Aquí se podría persistir algo o emitir métricas; mantenemos output simple
        System.out.println("[PSP] Tarea programada ejecutada");
    }
}
