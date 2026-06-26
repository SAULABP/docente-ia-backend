package com.docenteia.backend.service;

import com.docenteia.backend.dto.CursoDTO;
import com.docenteia.backend.model.Curso;
import com.docenteia.backend.model.EstadoTrabajo;
import com.docenteia.backend.model.Trabajo;
import com.docenteia.backend.repository.CursoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepo;

    public CursoService(CursoRepository cursoRepo) {
        this.cursoRepo = cursoRepo;
    }

    @Transactional(readOnly = true)
    public List<CursoDTO> listarCursos() {
        return cursoRepo.findAll().stream().map(this::aDTO).toList();
    }

    private CursoDTO aDTO(Curso c) {
        List<Trabajo> trabajos = c.getTrabajos();
        int cantidadTrabajos = trabajos == null ? 0 : trabajos.size();

        // Promedio solo de los que tienen nota
        double promedio = 0;
        long conNota = 0;
        boolean todosEvaluados = true;

        if (trabajos != null) {
            double suma = 0;
            for (Trabajo t : trabajos) {
                if (t.getNotaSugerida() != null) {
                    suma += t.getNotaSugerida();
                    conNota++;
                }
                if (t.getEstado() == EstadoTrabajo.PENDIENTE
                        || t.getEstado() == EstadoTrabajo.PROCESANDO) {
                    todosEvaluados = false;
                }
            }
            if (conNota > 0) {
                promedio = Math.round((suma / conNota) * 10) / 10.0;
            }
        }

        return new CursoDTO(
                c.getId(), c.getNombre(), c.getCodigo(),
                cantidadTrabajos,   // usamos cantidad de trabajos como proxy de alumnos
                cantidadTrabajos,
                promedio,
                todosEvaluados && cantidadTrabajos > 0
        );
    }
}