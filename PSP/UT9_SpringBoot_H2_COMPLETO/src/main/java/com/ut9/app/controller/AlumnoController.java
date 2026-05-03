package com.ut9.app.controller;

import com.ut9.app.model.Alumno;
import com.ut9.app.service.AlumnoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/alumnos")
public class AlumnoController {

    private final AlumnoService alumnoService;

    public AlumnoController(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
    }

    // Mostrar lista
    @GetMapping
    public String listar(Model model) {
        List<Alumno> alumnos = alumnoService.listar();
        model.addAttribute("alumnos", alumnos);
        return "listar_alumnos";
    }

    // Formulario nuevo
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("alumno", new Alumno());
        return "nuevo_alumno";
    }

    // Guardar alumno con validación
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Alumno alumno, BindingResult br) {
        if (br.hasErrors()) {
            return "nuevo_alumno"; // Vuelve al formulario mostrando errores
        }
        alumnoService.guardar(alumno);
        return "redirect:/alumnos";
    }

    // Editar alumno
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Alumno alumno = alumnoService.buscarPorId(id);
        if (alumno != null) {
            model.addAttribute("alumno", alumno);
            return "nuevo_alumno";
        }
        return "redirect:/alumnos";
    }

    // Eliminar alumno
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        alumnoService.eliminar(id);
        return "redirect:/alumnos";
    }
}