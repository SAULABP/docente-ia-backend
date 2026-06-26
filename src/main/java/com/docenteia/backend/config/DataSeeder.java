package com.docenteia.backend.config;

import com.docenteia.backend.model.*;
import com.docenteia.backend.repository.CursoRepository;
import com.docenteia.backend.repository.TrabajoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CursoRepository cursoRepo;
    private final TrabajoRepository trabajoRepo;

    public DataSeeder(CursoRepository cursoRepo, TrabajoRepository trabajoRepo) {
        this.cursoRepo = cursoRepo;
        this.trabajoRepo = trabajoRepo;
    }

    @Override
    public void run(String... args) {
        // Si ya hay datos, no hace nada (evita duplicar en cada arranque)
        if (cursoRepo.count() > 0) {
            System.out.println(">> Datos ya existentes, seeder omitido.");
            return;
        }

        System.out.println(">> Sembrando datos demo...");

        // 1) Cursos
        Curso com = nuevoCurso("Comunicación", "com");
        Curso lit = nuevoCurso("Literatura", "lit");
        Curso his = nuevoCurso("Historia", "his");
        Curso red = nuevoCurso("Redacción Académica", "red");
        List<Curso> cursos = cursoRepo.saveAll(List.of(com, lit, his, red));

        // 2) Trabajos
        String[] nombres = {
                "Valentina Quispe", "Mateo Huamán", "Camila Mamani", "Sebastián Flores",
                "Luciana Vargas", "Diego Condori", "Fernanda Rojas", "Adriano Ccahuana",
                "Mía Sánchez", "Joaquín Apaza", "Antonella Chávez", "Thiago Ramos",
                "Isabella Ticona", "Benjamín Castro", "Emilia Cusi", "Gael Paredes",
                "Renata Quenta", "Santiago Yupanqui", "Alondra Ñahui", "Maximiliano Soto",
                "Doménica Choque", "Liam Pumacahua", "Zoe Calderón", "Bruno Atau",
                "Ariana Cáceres", "Dylan Mendoza", "Catalina Llanos", "Iker Salas",
                "Romina Huanca", "Alessandro Pérez", "Julieta Choquehuanca", "Facundo Reyes",
                "Sofía Bautista", "Lucas Mamani", "Martina Achata", "Nicolás Vilca",
                "Victoria Espinoza", "Emiliano Tito", "Abril Quispe", "Tomás Gutiérrez",
                "Rafaela Coaquira", "Agustín Ramírez", "Florencia Mamani", "Vicente Aroni",
                "Constanza Huillca", "Samuel Inca", "Amanda Surco", "Matías Cahuana",
                "Olivia Pacori", "Daniel Quispe",
        };

        String[] titulos = {
                "Ensayo sobre la identidad andina",
                "Análisis de 'Los ríos profundos'",
                "La Independencia del Perú",
                "Reseña crítica de Arguedas",
                "El rol de la mujer en la sociedad",
                "Comentario de texto argumentativo",
                "La migración interna en el Perú",
                "Ensayo sobre el cambio climático",
                "Análisis del poema 'Masa'",
                "La Guerra del Pacífico",
        };

        TipoArchivo[] tipos = TipoArchivo.values(); // 6 tipos
        EstadoTrabajo[] estadosCiclo = {
                EstadoTrabajo.COMPLETADO, EstadoTrabajo.COMPLETADO,
                EstadoTrabajo.COMPLETADO, EstadoTrabajo.COMPLETADO,
                EstadoTrabajo.REQUIERE_REVISION, EstadoTrabajo.PENDIENTE,
                EstadoTrabajo.PROCESANDO,
        };

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        List<Trabajo> trabajos = new ArrayList<>();

        for (int i = 0; i < nombres.length; i++) {
            Trabajo t = new Trabajo();
            t.setAlumno(nombres[i]);
            t.setDocumento(titulos[i % titulos.length]);
            t.setFechaEntrega(LocalDate.now().minusDays(i % 10).format(fmt));
            t.setTipoArchivo(tipos[i % tipos.length]);
            t.setCurso(cursos.get(i % cursos.size()));

            EstadoTrabajo estado = estadosCiclo[i % estadosCiclo.length];
            t.setEstado(estado);

            boolean tieneNota = estado == EstadoTrabajo.COMPLETADO
                    || estado == EstadoTrabajo.REQUIERE_REVISION;
            if (tieneNota) {
                double nota = Math.round((11 + Math.random() * 9) * 10) / 10.0;
                t.setNotaSugerida(nota);
                t.setConfianzaIA((int) Math.round(78 + Math.random() * 21));
            }

            trabajos.add(t);
        }

        trabajoRepo.saveAll(trabajos);
        System.out.println(">> Seeder completado: " + cursos.size()
                + " cursos y " + trabajos.size() + " trabajos.");
    }

    private Curso nuevoCurso(String nombre, String codigo) {
        Curso c = new Curso();
        c.setNombre(nombre);
        c.setCodigo(codigo);
        return c;
    }
}