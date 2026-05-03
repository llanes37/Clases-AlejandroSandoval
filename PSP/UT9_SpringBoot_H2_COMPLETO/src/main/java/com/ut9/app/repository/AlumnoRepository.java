package com.ut9.app.repository;

import com.ut9.app.model.Alumno;
import org.springframework.data.jpa.repository.JpaRepository;

// Repositorio que hereda métodos CRUD de JpaRepository
public interface AlumnoRepository extends JpaRepository<Alumno, Long> {
}
