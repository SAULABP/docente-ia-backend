package com.docenteia.backend.service;

import com.docenteia.backend.dto.EvaluacionDTO;
import com.docenteia.backend.model.*;
import com.docenteia.backend.repository.EvaluacionRepository;
import com.docenteia.backend.repository.TrabajoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class EvaluacionService {

    private final TrabajoRepository trabajoRepo;
    private final EvaluacionRepository evaluacionRepo;
    private final GeminiService geminiService;
    private final com.fasterxml.jackson.databind.ObjectMapper mapper =
            new com.fasterxml.jackson.databind.ObjectMapper();

    public EvaluacionService(TrabajoRepository trabajoRepo,
                             EvaluacionRepository evaluacionRepo,
                             GeminiService geminiService) {
        this.trabajoRepo = trabajoRepo;
        this.evaluacionRepo = evaluacionRepo;
        this.geminiService = geminiService;
    }

    // Obtiene la evaluación del trabajo; si no existe, la genera y la guarda
    @Transactional
    public EvaluacionDTO obtenerOGenerar(Long trabajoId) {
        Trabajo trabajo = trabajoRepo.findById(trabajoId)
                .orElseThrow(() -> new RuntimeException("Trabajo no encontrado: " + trabajoId));

        Evaluacion eval = trabajo.getEvaluacion();
        if (eval == null) {
            eval = generarEvaluacion(trabajo); // <-- aquí irá la IA en el futuro
            eval.setTrabajo(trabajo);
            eval = evaluacionRepo.save(eval);
            trabajo.setEvaluacion(eval);
        }

        return aDTO(trabajo, eval);
    }

    // ----- GENERACIÓN (por ahora datos de ejemplo; luego: llamada a Claude) -----
// ----- GENERACIÓN con IA real (Gemini) -----
    private Evaluacion generarEvaluacion(Trabajo trabajo) {
        String curso = trabajo.getCurso() != null ? trabajo.getCurso().getNombre() : "Comunicación";
        Evaluacion eval = new Evaluacion();

        try {
            String json;

            if (trabajo.getImagenBase64() != null && !trabajo.getImagenBase64().isBlank()) {
                // El trabajo tiene una foto → usamos visión (transcribe + evalúa)
                String respuestaCruda = geminiService.evaluarEnsayoDesdeImagen(
                        trabajo.getImagenBase64(),
                        trabajo.getImagenMimeType() != null ? trabajo.getImagenMimeType() : "image/jpeg",
                        curso);
                json = geminiService.limpiarJson(respuestaCruda);

                // En visión, el texto extraído viene en el JSON
                com.fasterxml.jackson.databind.JsonNode rootImg = mapper.readTree(json);
                eval.setTextoExtraido(rootImg.path("textoExtraido").asText(""));
            } else {
                // Sin foto → usamos el texto de ejemplo (temporal hasta tener Drive)
                String textoEnsayo = textoEjemplo(trabajo);
                eval.setTextoExtraido(textoEnsayo);
                String respuestaCruda = geminiService.evaluarEnsayo(textoEnsayo, curso);
                json = geminiService.limpiarJson(respuestaCruda);
            }

            com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(json);

            // Nota sugerida
            double nota = root.path("notaSugerida").asDouble(14.0);
            trabajo.setNotaSugerida(Math.round(nota * 10) / 10.0);

            // Retroalimentación
            eval.setRetroalimentacion(root.path("retroalimentacion").asText(""));

            // Fortalezas
            List<String> fortalezas = new ArrayList<>();
            root.path("fortalezas").forEach(n -> fortalezas.add(n.asText()));
            eval.setFortalezas(fortalezas);

            // Mejoras
            List<String> mejoras = new ArrayList<>();
            root.path("mejoras").forEach(n -> mejoras.add(n.asText()));
            eval.setMejoras(mejoras);

            // Criterios
            List<Criterio> criterios = new ArrayList<>();
            root.path("criterios").forEach(c -> {
                Criterio cr = new Criterio();
                cr.setNombre(c.path("nombre").asText());
                cr.setNota(c.path("nota").asDouble());
                cr.setEvaluacion(eval);
                criterios.add(cr);
            });
            eval.setCriterios(criterios);

        } catch (Exception e) {
            // Si Gemini falla, dejamos una evaluación mínima para no romper el flujo
            System.out.println(">> Error al evaluar con Gemini: " + e.getMessage());
            eval.setRetroalimentacion("No se pudo generar la evaluación automática. Intenta nuevamente.");
            eval.setFortalezas(new ArrayList<>());
            eval.setMejoras(new ArrayList<>());
            eval.setCriterios(new ArrayList<>());
        }

        return eval;
    }
    private String textoEjemplo(Trabajo t) {
        return "La identidad andina representa uno de los pilares fundamentales de nuestra " +
                "cultura nacional. A lo largo de la historia, las comunidades del Ande han " +
                "mantenido vivas sus tradiciones, su lengua y su cosmovisión.\n\n" +
                "Por un lado, el idioma quechua sigue siendo hablado por millones de peruanos, " +
                "lo cual demuestra su vigencia. Por otro lado, las festividades tradicionales " +
                "evidencian una continuidad cultural que merece ser valorada en las aulas.\n\n" +
                "(Texto extraído del documento: " + t.getDocumento() + ")";
    }

    private Criterio nuevoCriterio(String nombre, double nota, Evaluacion eval) {
        Criterio c = new Criterio();
        c.setNombre(nombre);
        c.setNota(Math.round(nota * 10) / 10.0);
        c.setEvaluacion(eval);
        return c;
    }

    private double acotar(double n) {
        return Math.max(8, Math.min(20, n));
    }

    // ----- GUARDAR ediciones del docente -----
    @Transactional
    public EvaluacionDTO actualizar(Long trabajoId, EvaluacionDTO dto) {
        Trabajo trabajo = trabajoRepo.findById(trabajoId)
                .orElseThrow(() -> new RuntimeException("Trabajo no encontrado: " + trabajoId));

        Evaluacion eval = trabajo.getEvaluacion();
        if (eval == null) {
            eval = new Evaluacion();
            eval.setTrabajo(trabajo);
            trabajo.setEvaluacion(eval);
        }

        eval.setRetroalimentacion(dto.retroalimentacion);
        eval.setFortalezas(dto.fortalezas);
        eval.setMejoras(dto.mejoras);

        // Reemplazar criterios
        if (eval.getCriterios() != null) {
            eval.getCriterios().clear();
        } else {
            eval.setCriterios(new ArrayList<>());
        }
        if (dto.criterios != null) {
            for (EvaluacionDTO.CriterioDTO cd : dto.criterios) {
                eval.getCriterios().add(nuevoCriterio(cd.nombre, cd.nota, eval));
            }
        }

        // La nota editada se guarda en el trabajo
        if (dto.notaSugerida != null) {
            trabajo.setNotaSugerida(dto.notaSugerida);
        }

        evaluacionRepo.save(eval);
        trabajoRepo.save(trabajo);
        return aDTO(trabajo, eval);
    }

    // ----- Mapeo a DTO -----
    private EvaluacionDTO aDTO(Trabajo t, Evaluacion e) {
        // Forzar la carga de las colecciones lazy mientras la sesión está abierta
        if (e.getFortalezas() != null) e.getFortalezas().size();
        if (e.getMejoras() != null) e.getMejoras().size();
        if (e.getCriterios() != null) e.getCriterios().size();

        EvaluacionDTO dto = new EvaluacionDTO();
        dto.id = e.getId();
        dto.trabajoId = t.getId();
        dto.alumno = t.getAlumno();
        dto.documento = t.getDocumento();
        dto.cursoNombre = t.getCurso() != null ? t.getCurso().getNombre() : null;
        dto.tipoArchivo = t.getTipoArchivo() != null ? t.getTipoArchivo().name() : null;
        dto.fechaEntrega = t.getFechaEntrega();
        dto.notaSugerida = t.getNotaSugerida();
        dto.textoExtraido = e.getTextoExtraido();
        dto.retroalimentacion = e.getRetroalimentacion();
        dto.fortalezas = e.getFortalezas();
        dto.mejoras = e.getMejoras();

        List<EvaluacionDTO.CriterioDTO> crits = new ArrayList<>();
        if (e.getCriterios() != null) {
            for (Criterio c : e.getCriterios()) {
                crits.add(new EvaluacionDTO.CriterioDTO(c.getNombre(), c.getNota()));
            }
        }
        dto.criterios = crits;
        return dto;
    }
}