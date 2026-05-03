package com.ut7.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/******************************************************************************************
 *                        📚 UT7: INTRODUCCIÓN A SPRING BOOT Y THYMELEAF
 * ──────────────────────────────────────────────────────────────────────────────
 * INTRODUCCIÓN:
 * -------------
 * En este proyecto aprenderás a trabajar con un entorno profesional real usando
 * Spring Boot + Thymeleaf para construir aplicaciones web dinámicas con Java.
 *
 * OBJETIVO:
 * ---------
 * ✅ Ejecutar una aplicación Spring Boot desde Visual Studio Code
 * ✅ Crear controladores y rutas con @GetMapping
 * ✅ Mostrar datos en el navegador usando Thymeleaf
 *
 * AUTOR: Joaquín Rodríguez Llanes
 * FECHA: 08/04/2025
 ******************************************************************************************/

@SpringBootApplication
public class AppApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppApplication.class, args); // 🚀 Lanza el servidor web
    }
}
