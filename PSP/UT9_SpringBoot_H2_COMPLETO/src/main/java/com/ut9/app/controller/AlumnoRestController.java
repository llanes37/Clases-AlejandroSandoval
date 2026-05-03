package com.ut9.app.controller;

import com.ut9.app.model.Alumno;
import com.ut9.app.service.AlumnoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST simple para gestionar alumnos.
 * Muestra CRUD, validación y códigos HTTP adecuados.
 */
@RestController
@RequestMapping("/api/alumnos")
public class AlumnoRestController {

    private final AlumnoService service;

    public AlumnoRestController(AlumnoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Alumno> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ResponseEntity<Alumno> obtener(@PathVariable Long id) {
        Alumno a = service.buscarPorId(id);
        return a == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(a);
    }

    @PostMapping
    public ResponseEntity<Alumno> crear(@Valid @RequestBody Alumno alumno) {
        Alumno creado = service.guardar(alumno);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Alumno> actualizar(@PathVariable Long id, @Valid @RequestBody Alumno cambios) {
        Alumno existente = service.buscarPorId(id);
        if (existente == null) return ResponseEntity.notFound().build();
        existente.setNombre(cambios.getNombre());
        existente.setEdad(cambios.getEdad());
        existente.setEmail(cambios.getEmail());
        return ResponseEntity.ok(service.guardar(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Alumno existente = service.buscarPorId(id);
        if (existente == null) return ResponseEntity.notFound().build();
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
