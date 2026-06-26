package com.docenteia.backend.dto;

public class TrabajoDTO {
    public Long id;
    public String alumno;
    public String documento;
    public String fechaEntrega;
    public String tipoArchivo;
    public String cursoNombre;
    public Long cursoId;
    public String estado;
    public Double notaSugerida;
    public Integer confianzaIA;

    public TrabajoDTO(Long id, String alumno, String documento, String fechaEntrega,
                      String tipoArchivo, String cursoNombre, Long cursoId,
                      String estado, Double notaSugerida, Integer confianzaIA) {
        this.id = id;
        this.alumno = alumno;
        this.documento = documento;
        this.fechaEntrega = fechaEntrega;
        this.tipoArchivo = tipoArchivo;
        this.cursoNombre = cursoNombre;
        this.cursoId = cursoId;
        this.estado = estado;
        this.notaSugerida = notaSugerida;
        this.confianzaIA = confianzaIA;
    }
}