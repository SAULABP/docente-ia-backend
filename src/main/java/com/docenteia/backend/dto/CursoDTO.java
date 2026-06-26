package com.docenteia.backend.dto;

public class CursoDTO {
    public Long id;
    public String nombre;
    public String codigo;
    public int cantidadAlumnos;
    public int cantidadTrabajos;
    public double promedio;
    public boolean evaluado;

    public CursoDTO(Long id, String nombre, String codigo, int cantidadAlumnos,
                    int cantidadTrabajos, double promedio, boolean evaluado) {
        this.id = id;
        this.nombre = nombre;
        this.codigo = codigo;
        this.cantidadAlumnos = cantidadAlumnos;
        this.cantidadTrabajos = cantidadTrabajos;
        this.promedio = promedio;
        this.evaluado = evaluado;
    }
}