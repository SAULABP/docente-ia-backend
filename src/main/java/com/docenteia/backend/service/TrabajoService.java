package com.docenteia.backend.service;

import com.docenteia.backend.dto.TrabajoDTO;
import com.docenteia.backend.model.Trabajo;
import com.docenteia.backend.repository.TrabajoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TrabajoService {

    private final TrabajoRepository trabajoRepo;

    public TrabajoService(TrabajoRepository trabajoRepo) {
        this.trabajoRepo = trabajoRepo;
    }
    
    @Transactional(readOnly = true)
    public List<TrabajoDTO> listarTrabajos() {
        return trabajoRepo.findAllConCursoYEvaluacion().stream().map(this::aDTO).toList();
    }
    private TrabajoDTO aDTO(Trabajo t) {
        return new TrabajoDTO(
                t.getId(),
                t.getAlumno(),
                t.getDocumento(),
                t.getFechaEntrega(),
                t.getTipoArchivo() != null ? t.getTipoArchivo().name() : null,
                t.getCurso() != null ? t.getCurso().getNombre() : null,
                t.getCurso() != null ? t.getCurso().getId() : null,
                t.getEstado() != null ? t.getEstado().name() : null,
                t.getNotaSugerida(),
                t.getConfianzaIA()
        );
    }
}