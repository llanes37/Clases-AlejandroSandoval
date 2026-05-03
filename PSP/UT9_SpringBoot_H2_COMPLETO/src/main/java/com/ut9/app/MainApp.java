package com.ut9.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

// Clase principal que arranca la aplicación Spring Boot
@SpringBootApplication
@EnableScheduling // Permite @Scheduled
@EnableAsync       // Permite @Async
public class MainApp {
    public static void main(String[] args) {
        SpringApplication.run(MainApp.class, args);
    }
}
