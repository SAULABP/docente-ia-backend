package com.docenteia.backend.controller;

import com.docenteia.backend.dto.TrabajoDTO;
import com.docenteia.backend.dto.EvaluacionDTO;
import com.docenteia.backend.service.TrabajoService;
import com.docenteia.backend.service.EvaluacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trabajos")
public class TrabajoController {

    private final TrabajoService trabajoService;
    private final EvaluacionService evaluacionService;
    private final com.docenteia.backend.repository.TrabajoRepository trabajoRepo;

    public TrabajoController(TrabajoService trabajoService,
                             EvaluacionService evaluacionService,
                             com.docenteia.backend.repository.TrabajoRepository trabajoRepo) {
        this.trabajoService = trabajoService;
        this.evaluacionService = evaluacionService;
        this.trabajoRepo = trabajoRepo;
    }
    @GetMapping
    public List<TrabajoDTO> listar() {
        return trabajoService.listarTrabajos();
    }

    // Obtiene (o genera si no existe) la evaluación detallada de un trabajo
    @GetMapping("/{id}/evaluacion")
    public EvaluacionDTO obtenerEvaluacion(@PathVariable Long id) {
        return evaluacionService.obtenerOGenerar(id);
    }

    // Guarda las ediciones del docente sobre la evaluación
    @PutMapping("/{id}/evaluacion")
    public EvaluacionDTO actualizarEvaluacion(@PathVariable Long id,
                                              @RequestBody EvaluacionDTO dto) {
        return evaluacionService.actualizar(id, dto);
    }
    // Sube una foto y la asocia a un trabajo (para evaluar manuscritos)
    @PostMapping("/{id}/imagen")
    public ResponseEntity<?> subirImagen(@PathVariable Long id,
                                         @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        try {
            var trabajo = trabajoRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Trabajo no encontrado"));

            String base64 = java.util.Base64.getEncoder().encodeToString(file.getBytes());
            trabajo.setImagenBase64(base64);
            trabajo.setImagenMimeType(file.getContentType());

            // Borrar la evaluación anterior para que se regenere con la imagen
            trabajo.setEvaluacion(null);
            trabajo.setNotaSugerida(null);

            trabajoRepo.save(trabajo);

            return ResponseEntity.ok(java.util.Map.of("mensaje", "Imagen subida correctamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}