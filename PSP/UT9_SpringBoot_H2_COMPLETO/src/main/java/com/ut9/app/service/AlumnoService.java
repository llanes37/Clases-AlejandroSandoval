package com.ut9.app.service;

import com.ut9.app.model.Alumno;
import com.ut9.app.repository.AlumnoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Capa de servicio: contiene la lógica de negocio para gestionar alumnos.
 * Ventajas didácticas: separa controlador (web) del acceso a datos (repositorio),
 * facilitando pruebas y mantenimiento.
 */
@Service
public class AlumnoService {
    private final AlumnoRepository repo;

    public AlumnoService(AlumnoRepository repo) {
        this.repo = repo;
    }

    public List<Alumno> listar() { return repo.findAll(); }

    public Alumno guardar(Alumno a) { return repo.save(a); }

    public Alumno buscarPorId(Long id) {
        return repo.findById(id).orElse(null);
    }

    public void eliminar(Long id) { repo.deleteById(id); }
}
