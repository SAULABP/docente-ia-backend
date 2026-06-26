package com.docenteia.backend.dto;

import java.util.List;

public class DashboardDTO {

    // Métricas (tarjetas)
    public long pendientes;
    public long procesados;
    public long alumnosEvaluados;
    public double promedioGeneral;
    public long horasAhorradas;

    // Gráfico: distribución de notas
    public List<RangoNota> distribucionNotas;

    // Gráfico: estado de evaluaciones
    public List<ConteoEstado> estadoEvaluaciones;

    // Gráfico: rendimiento por curso
    public List<RendimientoCurso> rendimientoPorCurso;

    // --- Clases internas para cada parte de los gráficos ---

    public static class RangoNota {
        public String rango;
        public int cantidad;
        public RangoNota(String rango, int cantidad) {
            this.rango = rango;
            this.cantidad = cantidad;
        }
    }

    public static class ConteoEstado {
        public String name;
        public long value;
        public ConteoEstado(String name, long value) {
            this.name = name;
            this.value = value;
        }
    }

    public static class RendimientoCurso {
        public String curso;
        public double promedio;
        public RendimientoCurso(String curso, double promedio) {
            this.curso = curso;
            this.promedio = promedio;
        }
    }
}