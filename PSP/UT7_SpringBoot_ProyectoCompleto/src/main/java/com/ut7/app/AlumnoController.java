package com.ut7.app; // 📦 Paquete donde estará el controlador

import org.springframework.stereotype.Controller; // 📚 Indica que esta clase es un controlador
import org.springframework.ui.Model; // 📚 Permite pasar datos al HTML
import org.springframework.web.bind.annotation.GetMapping; // 📚 Para métodos GET
import org.springframework.web.bind.annotation.PostMapping; // 📚 Para métodos POST
import org.springframework.web.bind.annotation.RequestParam; // 📚 Para recoger parámetros del formulario
import java.util.ArrayList; // 📚 Lista dinámica
import java.util.List;

@Controller // 🎯 Marca esta clase como un controlador de Spring
public class AlumnoController {

    private List<String> alumnos = new ArrayList<>(); // 📝 Lista en memoria para almacenar los alumnos

    @GetMapping("/alumnos") // 🔎 Mostrar listado de alumnos
    public String listarAlumnos(Model model) {
        model.addAttribute("alumnos", alumnos); // 🎁 Pasamos la lista al HTML
        return "alumnos"; // 🔗 Carga la plantilla alumnos.html
    }

    @GetMapping("/nuevo-alumno") // 🔎 Mostrar formulario para añadir alumno
    public String nuevoAlumno() {
        return "nuevo_alumno"; // 🔗 Carga nuevo_alumno.html
    }

    @PostMapping("/guardar-alumno") // 📩 Procesa el formulario
    public String guardarAlumno(@RequestParam String nombre) {
        alumnos.add(nombre); // ➕ Añade el nuevo alumno a la lista
        return "redirect:/alumnos"; // 🔄 Redirige al listado
    }
    @PostMapping("/eliminar-alumno") // 📩 Procesa el formulario de eliminar
    public String eliminarAlumno(@RequestParam String nombre) {
        alumnos.remove(nombre); // 🗑️ Elimina el alumno si existe
        return "redirect:/alumnos"; // 🔄 Redirige al listado
    }
}