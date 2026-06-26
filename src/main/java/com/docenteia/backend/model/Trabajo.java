package com.docenteia.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
@Entity
@Table(name = "trabajos")
@Getter
@Setter
@NoArgsConstructor
public class Trabajo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String alumno;

    @Column(nullable = false)
    private String documento;

    private String fechaEntrega;

    @Enumerated(EnumType.STRING)
    private TipoArchivo tipoArchivo;

    @Enumerated(EnumType.STRING)
    private EstadoTrabajo estado;

    private Double notaSugerida;   // puede ser null si no se ha evaluado

    private Integer confianzaIA;   // 0-100, puede ser null
    @Column(columnDefinition = "TEXT")
    private String imagenBase64; // foto del ensayo (si es manuscrito/escaneo)

    private String imagenMimeType; // ej: "image/jpeg"
    private String driveFileId; // id del archivo en Google Drive (si vino de ahí)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id")
    private Curso curso;

    @OneToOne(mappedBy = "trabajo", cascade = CascadeType.ALL, orphanRemoval = true)
    private Evaluacion evaluacion;
}