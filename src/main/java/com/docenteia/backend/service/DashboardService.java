package com.docenteia.backend.service;

import com.docenteia.backend.dto.DashboardDTO;
import com.docenteia.backend.model.Curso;
import com.docenteia.backend.model.EstadoTrabajo;
import com.docenteia.backend.model.Trabajo;
import com.docenteia.backend.repository.CursoRepository;
import com.docenteia.backend.repository.TrabajoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardService {

    private final TrabajoRepository trabajoRepo;
    private final CursoRepository cursoRepo;

    // Minutos de corrección manual que ahorra la IA por cada trabajo procesado
    private static final int MINUTOS_AHORRADOS_POR_TRABAJO = 12;

    public DashboardService(TrabajoRepository trabajoRepo, CursoRepository cursoRepo) {
        this.trabajoRepo = trabajoRepo;
        this.cursoRepo = cursoRepo;
    }

    @Transactional(readOnly = true)
    public DashboardDTO obtenerDashboard() {
        List<Trabajo> trabajos = trabajoRepo.findAll();
        DashboardDTO dto = new DashboardDTO();

        // --- Métricas ---
        long pendientes = trabajos.stream()
                .filter(t -> t.getEstado() == EstadoTrabajo.PENDIENTE
                        || t.getEstado() == EstadoTrabajo.PROCESANDO)
                .count();

        long procesados = trabajos.stream()
                .filter(t -> t.getEstado() == EstadoTrabajo.COMPLETADO
                        || t.getEstado() == EstadoTrabajo.REQUIERE_REVISION)
                .count();

        List<Trabajo> conNota = trabajos.stream()
                .filter(t -> t.getNotaSugerida() != null)
                .toList();

        double promedio = conNota.isEmpty() ? 0 :
                conNota.stream().mapToDouble(Trabajo::getNotaSugerida).average().orElse(0);
        promedio = Math.round(promedio * 10) / 10.0;

        dto.pendientes = pendientes;
        dto.procesados = procesados;
        dto.alumnosEvaluados = conNota.size();
        dto.promedioGeneral = promedio;
        dto.horasAhorradas = Math.round((procesados * MINUTOS_AHORRADOS_POR_TRABAJO) / 60.0);

        // --- Distribución de notas ---
        int r1 = 0, r2 = 0, r3 = 0, r4 = 0;
        for (Trabajo t : conNota) {
            double n = t.getNotaSugerida();
            if (n <= 10) r1++;
            else if (n <= 13) r2++;
            else if (n <= 16) r3++;
            else r4++;
        }
        dto.distribucionNotas = List.of(
                new DashboardDTO.RangoNota("0-10", r1),
                new DashboardDTO.RangoNota("11-13", r2),
                new DashboardDTO.RangoNota("14-16", r3),
                new DashboardDTO.RangoNota("17-20", r4)
        );

        // --- Estado de evaluaciones ---
        List<DashboardDTO.ConteoEstado> estados = new ArrayList<>();
        agregarEstado(estados, trabajos, EstadoTrabajo.PENDIENTE, "Pendiente");
        agregarEstado(estados, trabajos, EstadoTrabajo.PROCESANDO, "Procesando");
        agregarEstado(estados, trabajos, EstadoTrabajo.COMPLETADO, "Completado");
        agregarEstado(estados, trabajos, EstadoTrabajo.REQUIERE_REVISION, "Requiere revisión");
        dto.estadoEvaluaciones = estados;

        // --- Rendimiento por curso ---
// --- Rendimiento por curso (sin consultas extra: agrupamos los trabajos ya cargados) ---
        List<DashboardDTO.RendimientoCurso> rendimiento = new ArrayList<>();
        for (Curso c : cursoRepo.findAll()) {
            // Filtramos los trabajos de este curso usando la lista ya cargada
            List<Trabajo> conNotaCurso = trabajos.stream()
                    .filter(t -> t.getCurso() != null && t.getCurso().getId().equals(c.getId()))
                    .filter(t -> t.getNotaSugerida() != null)
                    .toList();

            double prom = 0;
            if (!conNotaCurso.isEmpty()) {
                prom = conNotaCurso.stream()
                        .mapToDouble(Trabajo::getNotaSugerida).average().orElse(0);
                prom = Math.round(prom * 10) / 10.0;
            }
            rendimiento.add(new DashboardDTO.RendimientoCurso(c.getNombre(), prom));
        }
        dto.rendimientoPorCurso = rendimiento;

        return dto;
    }

    private void agregarEstado(List<DashboardDTO.ConteoEstado> lista,
                               List<Trabajo> trabajos,
                               EstadoTrabajo estado, String label) {
        long count = trabajos.stream().filter(t -> t.getEstado() == estado).count();
        if (count > 0) {
            lista.add(new DashboardDTO.ConteoEstado(label, count));
        }
    }
}