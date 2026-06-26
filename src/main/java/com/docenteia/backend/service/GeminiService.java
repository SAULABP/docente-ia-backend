package com.docenteia.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.model}")
    private String model;

    private final RestClient restClient = RestClient.create();
    private final ObjectMapper mapper = new ObjectMapper();

    private static final String BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";

    /**
     * Envía un prompt de texto a Gemini y devuelve la respuesta como texto plano.
     */
    public String generarTexto(String prompt) {
        String url = BASE_URL + model + ":generateContent";

        Map<String, Object> body = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", prompt)
                        })
                }
        );

        int intentos = 3;
        for (int i = 1; i <= intentos; i++) {
            try {
                String respuesta = restClient.post()
                        .uri(url)
                        .header("x-goog-api-key", apiKey)
                        .header("Content-Type", "application/json")
                        .body(body)
                        .retrieve()
                        .body(String.class);

                return extraerTexto(respuesta);
            } catch (org.springframework.web.client.HttpServerErrorException e) {
                // 503/500: el servidor de Gemini está saturado, reintentamos
                System.out.println(">> Gemini saturado (intento " + i + "/" + intentos + "), reintentando…");
                if (i == intentos) {
                    throw new RuntimeException(
                            "Gemini no disponible tras " + intentos + " intentos. Intenta más tarde.", e);
                }
                try {
                    Thread.sleep(2000L * i); // espera creciente: 2s, 4s, 6s
                } catch (InterruptedException ignored) {}
            } catch (Exception e) {
                throw new RuntimeException("Error al llamar a Gemini: " + e.getMessage(), e);
            }
        }
        throw new RuntimeException("Gemini no disponible");
    }
    /**
     * Evalúa un ensayo y devuelve la respuesta JSON cruda de Gemini.
     * El prompt obliga a Gemini a responder SOLO con JSON estructurado.
     */
    public String evaluarEnsayo(String textoEnsayo, String curso) {
        String prompt = construirPromptEvaluacion(textoEnsayo, curso);
        return generarTexto(prompt);
    }

    private String construirPromptEvaluacion(String texto, String curso) {
        return """
            Eres un docente peruano experto en %s que evalúa ensayos de estudiantes de secundaria.
            Evalúa el siguiente ensayo y responde ÚNICAMENTE con un objeto JSON válido,
            sin texto adicional, sin ```json, sin explicaciones fuera del JSON.

            Usa la escala de calificación peruana de 0 a 20 (donde 11 es aprobatorio).

            El JSON debe tener EXACTAMENTE esta estructura:
            {
              "notaSugerida": <número entre 0 y 20 con un decimal>,
              "criterios": [
                {"nombre": "Ortografía", "nota": <0-20>},
                {"nombre": "Coherencia", "nota": <0-20>},
                {"nombre": "Argumentación", "nota": <0-20>},
                {"nombre": "Redacción", "nota": <0-20>},
                {"nombre": "Creatividad", "nota": <0-20>}
              ],
              "fortalezas": [<2 a 4 fortalezas concretas como strings>],
              "mejoras": [<2 a 3 aspectos por mejorar como strings>],
              "retroalimentacion": "<un párrafo de retroalimentación personalizada y constructiva en español, dirigida al estudiante>"
            }

            La notaSugerida debe ser coherente con el promedio de los criterios.
            Sé justo, constructivo y específico. Escribe en español peruano.

            ENSAYO A EVALUAR:
            %s
            """.formatted(curso, texto);
    }

    /**
     * Extrae el texto generado de la respuesta JSON de Gemini.
     * La estructura es: candidates[0].content.parts[0].text
     */
    private String extraerTexto(String jsonRespuesta) {
        try {
            JsonNode root = mapper.readTree(jsonRespuesta);
            return root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText();
        } catch (Exception e) {
            throw new RuntimeException("No se pudo parsear la respuesta de Gemini", e);
        }
    }
    /**
     * Limpia la respuesta de Gemini quitando los marcadores ```json y ``` si existen.
     */
    public String limpiarJson(String respuesta) {
        if (respuesta == null) return "{}";
        String limpio = respuesta.trim();
        // Quita ```json del inicio
        if (limpio.startsWith("```json")) {
            limpio = limpio.substring(7);
        } else if (limpio.startsWith("```")) {
            limpio = limpio.substring(3);
        }
        // Quita ``` del final
        if (limpio.endsWith("```")) {
            limpio = limpio.substring(0, limpio.length() - 3);
        }
        return limpio.trim();
    }
    /**
     * Evalúa un ensayo a partir de una IMAGEN (foto/escaneo, incluso manuscrito).
     * Gemini transcribe el texto Y lo evalúa en una sola llamada.
     * @param imagenBase64 la imagen codificada en base64
     * @param mimeType ej: "image/jpeg", "image/png"
     * @param curso el curso para contextualizar la evaluación
     */
    public String evaluarEnsayoDesdeImagen(String imagenBase64, String mimeType, String curso) {
        String url = BASE_URL + model + ":generateContent";
        String prompt = construirPromptVision(curso);

        // El "parts" lleva DOS elementos: el texto del prompt y la imagen
        Map<String, Object> body = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", prompt),
                                Map.of("inline_data", Map.of(
                                        "mime_type", mimeType,
                                        "data", imagenBase64
                                ))
                        })
                }
        );

        int intentos = 3;
        for (int i = 1; i <= intentos; i++) {
            try {
                String respuesta = restClient.post()
                        .uri(url)
                        .header("x-goog-api-key", apiKey)
                        .header("Content-Type", "application/json")
                        .body(body)
                        .retrieve()
                        .body(String.class);
                return extraerTexto(respuesta);
            } catch (org.springframework.web.client.HttpServerErrorException e) {
                System.out.println(">> Gemini saturado (visión, intento " + i + "/" + intentos + ")…");
                if (i == intentos) {
                    throw new RuntimeException("Gemini no disponible tras " + intentos + " intentos.", e);
                }
                try { Thread.sleep(2000L * i); } catch (InterruptedException ignored) {}
            } catch (Exception e) {
                throw new RuntimeException("Error al llamar a Gemini (visión): " + e.getMessage(), e);
            }
        }
        throw new RuntimeException("Gemini no disponible");
    }

    private String construirPromptVision(String curso) {
        return """
            Eres un docente peruano experto en %s que evalúa ensayos de estudiantes de secundaria.
            La imagen contiene un ensayo (puede estar escrito a mano o impreso).

            Primero, transcribe FIELMENTE el texto que ves en la imagen.
            Luego, evalúa ese ensayo.

            Responde ÚNICAMENTE con un objeto JSON válido, sin texto adicional, sin ```json.
            Usa la escala de calificación peruana de 0 a 20 (11 es aprobatorio).

            El JSON debe tener EXACTAMENTE esta estructura:
            {
              "textoExtraido": "<la transcripción fiel del texto de la imagen>",
              "notaSugerida": <número entre 0 y 20 con un decimal>,
              "criterios": [
                {"nombre": "Ortografía", "nota": <0-20>},
                {"nombre": "Coherencia", "nota": <0-20>},
                {"nombre": "Argumentación", "nota": <0-20>},
                {"nombre": "Redacción", "nota": <0-20>},
                {"nombre": "Creatividad", "nota": <0-20>}
              ],
              "fortalezas": [<2 a 4 fortalezas concretas>],
              "mejoras": [<2 a 3 aspectos por mejorar>],
              "retroalimentacion": "<un párrafo de retroalimentación personalizada y constructiva en español peruano, dirigida al estudiante>"
            }

            Si la imagen no contiene texto legible, pon textoExtraido en "" y notaSugerida en 0.
            """.formatted(curso);
    }

}