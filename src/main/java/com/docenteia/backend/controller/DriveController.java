package com.docenteia.backend.controller;

import com.docenteia.backend.model.Usuario;
import com.docenteia.backend.repository.UsuarioRepository;
import com.docenteia.backend.service.DriveService;
import com.google.api.client.auth.oauth2.TokenResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import com.google.api.services.drive.model.File;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/drive")
public class DriveController {

    private final DriveService driveService;
    private final UsuarioRepository usuarioRepo;
    private final com.docenteia.backend.service.GeminiService geminiService;
    private final com.docenteia.backend.repository.TrabajoRepository trabajoRepo;
    private final com.docenteia.backend.repository.CursoRepository cursoRepo;
    @org.springframework.beans.factory.annotation.Value("${app.frontend.url}")
    private String frontendUrl;

    public DriveController(DriveService driveService, UsuarioRepository usuarioRepo,
                           com.docenteia.backend.service.GeminiService geminiService,
                           com.docenteia.backend.repository.TrabajoRepository trabajoRepo,
                           com.docenteia.backend.repository.CursoRepository cursoRepo) {
        this.driveService = driveService;
        this.usuarioRepo = usuarioRepo;
        this.geminiService = geminiService;
        this.trabajoRepo = trabajoRepo;
        this.cursoRepo = cursoRepo;
    }

    // 1) El usuario logueado pide conectar su Drive → devolvemos la URL de Google
    @GetMapping("/conectar")
    public ResponseEntity<?> conectar(Authentication auth) {
        try {
            String email = auth.getName(); // el email del usuario autenticado (del JWT)
            String url = driveService.generarUrlAutorizacion(email);
            return ResponseEntity.ok(Map.of("url", url));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 2) Google redirige aquí tras la autorización (esta ruta es pública)
    @GetMapping("/callback")
    public RedirectView callback(@RequestParam("code") String code,
                                 @RequestParam("state") String state) {
        try {
            TokenResponse tokens = driveService.intercambiarCodigo(code);

            // 'state' es el email que enviamos antes
            Usuario usuario = usuarioRepo.findByEmail(state)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            usuario.setGoogleAccessToken(tokens.getAccessToken());
            if (tokens.getRefreshToken() != null) {
                usuario.setGoogleRefreshToken(tokens.getRefreshToken());
            }
            usuarioRepo.save(usuario);

            // Redirige de vuelta al frontend (a la pantalla de Drive)
            return new RedirectView(frontendUrl + "/drive?conectado=true");
        } catch (Exception e) {
            return new RedirectView(frontendUrl + "/drive?error=true");
        }
    }

    // Devuelve el estado de conexión del usuario
    @GetMapping("/estado")
    public ResponseEntity<?> estado(Authentication auth) {
        Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
        boolean conectado = usuario.getGoogleAccessToken() != null;
        return ResponseEntity.ok(Map.of(
                "conectado", conectado,
                "carpetaNombre", usuario.getDriveFolderNombre() != null ? usuario.getDriveFolderNombre() : "",
                "carpetaId", usuario.getDriveFolderId() != null ? usuario.getDriveFolderId() : ""
        ));
    }

    // Lista las carpetas del Drive del usuario
    @GetMapping("/carpetas")
    public ResponseEntity<?> carpetas(Authentication auth) {
        try {
            Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
            if (usuario.getGoogleAccessToken() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Drive no conectado"));
            }
            var carpetas = conTokenValido(usuario, token ->
                    driveService.listarCarpetas(token));
            var lista = carpetas.stream()
                    .map(f -> Map.of("id", f.getId(), "nombre", f.getName()))
                    .toList();
            return ResponseEntity.ok(lista);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Lista los archivos de la carpeta seleccionada
    @GetMapping("/archivos")
    public ResponseEntity<?> archivos(Authentication auth) {
        try {
            Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
            if (usuario.getGoogleAccessToken() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Drive no conectado"));
            }
            var archivos = conTokenValido(usuario, token ->
                    driveService.listarArchivos(token, usuario.getDriveFolderId()));
            var lista = archivos.stream()
                    .map(f -> Map.of(
                            "id", f.getId(),
                            "nombre", f.getName(),
                            "tipo", f.getMimeType()))
                    .toList();
            return ResponseEntity.ok(Map.of("cantidad", lista.size(), "archivos", lista));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Descarga un archivo del Drive y lo evalúa con Gemini (prueba del círculo completo)
    @GetMapping("/evaluar/{fileId}")
    public ResponseEntity<?> evaluarArchivoDrive(@PathVariable String fileId,
                                                 Authentication auth) {
        try {
            Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
            if (usuario.getGoogleAccessToken() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Drive no conectado"));
            }

            // 1) Metadatos para saber el tipo
            var meta = driveService.obtenerMetadatos(usuario.getGoogleAccessToken(), fileId);
            String mimeType = meta.getMimeType();

            // 2) Solo manejamos imágenes en esta prueba
            if (mimeType == null || !mimeType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Por ahora solo se evalúan imágenes. Tipo recibido: " + mimeType));
            }

            // 3) Descargar y convertir a base64
            byte[] bytes = driveService.descargarArchivo(usuario.getGoogleAccessToken(), fileId);
            String base64 = java.util.Base64.getEncoder().encodeToString(bytes);

            // 4) Evaluar con Gemini visión
            String respuestaCruda = geminiService.evaluarEnsayoDesdeImagen(base64, mimeType, "Comunicación");
            String json = geminiService.limpiarJson(respuestaCruda);

            return ResponseEntity.ok(Map.of(
                    "archivo", meta.getName(),
                    "evaluacion", json));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Lista las carpetas disponibles (ya teníamos listarCarpetas en el service)
    // -> reutilizamos el endpoint /carpetas que ya creaste antes

    // Guarda la carpeta que el docente elige como "carpeta de trabajos"
    @PostMapping("/carpeta")
    public ResponseEntity<?> seleccionarCarpeta(@RequestBody Map<String, String> body,
                                                Authentication auth) {
        try {
            Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
            usuario.setDriveFolderId(body.get("id"));
            usuario.setDriveFolderNombre(body.get("nombre"));
            usuarioRepo.save(usuario);
            return ResponseEntity.ok(Map.of("mensaje", "Carpeta seleccionada: " + body.get("nombre")));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Asegura que el usuario tenga un access token válido.
     * Si la operación falla por token expirado, lo renueva con el refresh token,
     * lo guarda, y reintenta.
     */
    private <T> T conTokenValido(Usuario usuario, DriveOperacion<T> operacion) throws Exception {
        try {
            return operacion.ejecutar(usuario.getGoogleAccessToken());
        } catch (com.google.api.client.googleapis.json.GoogleJsonResponseException e) {
            // 401 = token expirado → renovamos y reintentamos
            if (e.getStatusCode() == 401 && usuario.getGoogleRefreshToken() != null) {
                String nuevoToken = driveService.renovarAccessToken(usuario.getGoogleRefreshToken());
                usuario.setGoogleAccessToken(nuevoToken);
                usuarioRepo.save(usuario);
                return operacion.ejecutar(nuevoToken);
            }
            throw e;
        }
    }

    // Interfaz funcional para las operaciones de Drive
    @FunctionalInterface
    private interface DriveOperacion<T> {
        T ejecutar(String accessToken) throws Exception;
    }

    // Importa los archivos de la carpeta de Drive como Trabajos pendientes
    @PostMapping("/importar")
    public ResponseEntity<?> importar(@RequestBody Map<String, String> body, Authentication auth) {
        try {
            Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
            if (usuario.getGoogleAccessToken() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Drive no conectado"));
            }

            // Curso al que se asignarán los trabajos importados
            String cursoId = body.get("cursoId");
            var curso = cursoRepo.findByCodigo(cursoId)
                    .orElse(cursoRepo.findAll().stream().findFirst().orElseThrow());

            // Lista los archivos de la carpeta seleccionada
            var archivos = conTokenValido(usuario, token ->
                    driveService.listarArchivos(token, usuario.getDriveFolderId()));

            int importados = 0;
            for (var f : archivos) {
                // Evita duplicados: si ya existe un trabajo con ese driveFileId, lo saltamos
                boolean yaExiste = trabajoRepo.findAll().stream()
                        .anyMatch(t -> f.getId().equals(t.getDriveFileId()));
                if (yaExiste) continue;

                // Solo importamos imágenes y PDFs (lo que Gemini puede leer)
                String tipo = f.getMimeType();
                if (tipo == null) continue;

                com.docenteia.backend.model.Trabajo t = new com.docenteia.backend.model.Trabajo();
                t.setAlumno(quitarExtension(f.getName())); // nombre del archivo como "alumno/título" provisional
                t.setDocumento(f.getName());
                t.setFechaEntrega(java.time.LocalDate.now()
                        .format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy")));
                t.setTipoArchivo(tipoArchivoDesde(tipo));
                t.setEstado(com.docenteia.backend.model.EstadoTrabajo.PENDIENTE);
                t.setCurso(curso);
                t.setDriveFileId(f.getId());
                trabajoRepo.save(t);
                importados++;
            }

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Importación completada",
                    "importados", importados));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private String quitarExtension(String nombre) {
        int punto = nombre.lastIndexOf('.');
        return punto > 0 ? nombre.substring(0, punto) : nombre;
    }

    private com.docenteia.backend.model.TipoArchivo tipoArchivoDesde(String mime) {
        if (mime.contains("pdf")) return com.docenteia.backend.model.TipoArchivo.PDF;
        if (mime.contains("png")) return com.docenteia.backend.model.TipoArchivo.PNG;
        if (mime.contains("image")) return com.docenteia.backend.model.TipoArchivo.JPG;
        return com.docenteia.backend.model.TipoArchivo.ESCANEADO;
    }

    // Descarga el archivo de Drive de un trabajo y lo deja listo para evaluar
    @PostMapping("/preparar/{trabajoId}")
    public ResponseEntity<?> prepararParaEvaluar(@PathVariable Long trabajoId, Authentication auth) {
        try {
            Usuario usuario = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
            var trabajo = trabajoRepo.findById(trabajoId).orElseThrow();

            if (trabajo.getDriveFileId() == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Este trabajo no viene de Drive"));
            }

            String fileId = trabajo.getDriveFileId();
            var meta = conTokenValido(usuario, token ->
                    driveService.obtenerMetadatos(token, fileId));
            String mimeType = meta.getMimeType();

            // Solo imágenes por ahora (Gemini visión)
            if (mimeType == null || !mimeType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Por ahora solo se evalúan imágenes. Tipo: " + mimeType));
            }

            byte[] bytes = conTokenValido(usuario, token ->
                    driveService.descargarArchivo(token, fileId));
            String base64 = java.util.Base64.getEncoder().encodeToString(bytes);

            trabajo.setImagenBase64(base64);
            trabajo.setImagenMimeType(mimeType);
            trabajo.setEvaluacion(null); // forzar regeneración
            trabajo.setNotaSugerida(null);
            trabajoRepo.save(trabajo);

            return ResponseEntity.ok(Map.of("mensaje", "Trabajo listo para evaluar"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}