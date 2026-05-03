package com.ut7.app;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    // ******************************************************************************************
    // 📘 UT7 - INTRODUCCIÓN A SPRING BOOT Y CONTROLADORES CON THYMELEAF
    // Este controlador incluye todas las funcionalidades necesarias para trabajar con vistas,
    // formularios y paso de datos entre el backend y el frontend en un mismo archivo.
    // AUTOR: Joaquín Rodríguez Llanes
    // FECHA: 23/04/2025
    // ******************************************************************************************

    // ? Ruta principal para mostrar la bienvenida en index.html
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("mensaje", "¡Bienvenido a Spring Boot con Thymeleaf!");
        return "index"; // Plantilla index.html
    }

    // ? Teoría general: vista explicativa (plantilla: teoria.html)
    @GetMapping("/teoria")
    public String mostrarTeoria(Model model) {
        model.addAttribute("titulo", "UT7 - Teoría sobre MVC, Controladores y Thymeleaf");
        model.addAttribute("descripcion", "Esta vista sirve para explicar los conceptos clave sobre controladores, rutas, atributos y plantillas en Spring Boot usando Thymeleaf.");
        return "teoria";
    }

    // ? Vista con formulario simple GET (formulario.html)
    @GetMapping("/formulario")
    public String mostrarFormulario() {
        return "formulario"; // Plantilla HTML con el formulario (nombre + edad)
    }

    // ? Procesar formulario POST y mostrar datos recibidos (resultado.html)
    @PostMapping("/procesar")
    public String procesarFormulario(@RequestParam String nombre, @RequestParam int edad, Model model) {
        // ! Aquí estamos simulando el procesamiento de datos enviados desde un formulario
        model.addAttribute("nombre", nombre);
        model.addAttribute("edad", edad);

        // * TAREA: comprobar si la edad es mayor o menor de edad y mostrar mensaje personalizado
        String mensaje;
        if (edad < 18) {
            mensaje = "Eres menor de edad.";
        } else {
            mensaje = "Eres mayor de edad.";
        }
        model.addAttribute("mensaje", mensaje);

        return "resultado"; // Muestra los datos procesados
    }

    // ? Formulario adicional con selección (select, radio) (opciones.html)
    @GetMapping("/opciones")
    public String mostrarOpciones() {
        return "opciones"; // Plantilla HTML con opciones de lenguaje u otras selecciones
    }

    // ? Procesar formulario de selección (opciones_resultado.html)
    @PostMapping("/procesar-opciones")
    public String procesarOpciones(@RequestParam String lenguaje, Model model) {
        model.addAttribute("lenguaje", lenguaje);
        model.addAttribute("mensaje", "Has elegido el lenguaje: " + lenguaje);
        return "opciones_resultado"; // Muestra el resultado de las opciones elegidas
    }

    // ? BONUS: mostrar datos desde el backend directamente (usuarios.html)
    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        // Creamos una lista simulada
        String[] usuarios = { "Ana", "Luis", "Carlos", "Lucía" };
        model.addAttribute("usuarios", usuarios);
        return "usuarios"; // Muestra la lista con Thymeleaf
    }

}
