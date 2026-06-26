package com.docenteia.backend.repository;
import com.docenteia.backend.model.Trabajo;
import com.docenteia.backend.model.EstadoTrabajo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TrabajoRepository extends JpaRepository<Trabajo, Long> {
    List<Trabajo> findByCursoId(Long cursoId);
    List<Trabajo> findByEstado(EstadoTrabajo estado);
    long countByEstado(EstadoTrabajo estado);
    @Query("SELECT DISTINCT t FROM Trabajo t " +
            "LEFT JOIN FETCH t.curso " +
            "LEFT JOIN FETCH t.evaluacion")
    List<Trabajo> findAllConCursoYEvaluacion();
}