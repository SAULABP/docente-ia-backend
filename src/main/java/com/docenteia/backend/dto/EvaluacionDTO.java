package com.docenteia.backend.dto;

import java.util.List;

public class EvaluacionDTO {
    public Long id;
    public Long trabajoId;
    public String alumno;
    public String documento;
    public String cursoNombre;
    public String tipoArchivo;
    public String fechaEntrega;
    public Double notaSugerida;

    public String textoExtraido;
    public String retroalimentacion;
    public List<CriterioDTO> criterios;
    public List<String> fortalezas;
    public List<String> mejoras;

    public static class CriterioDTO {
        public String nombre;
        public Double nota;
        public CriterioDTO() {}
        public CriterioDTO(String nombre, Double nota) {
            this.nombre = nombre;
            this.nota = nota;
        }
    }
}