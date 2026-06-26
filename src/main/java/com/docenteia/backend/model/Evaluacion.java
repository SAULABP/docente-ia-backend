package com.docenteia.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "evaluaciones")
@Getter
@Setter
@NoArgsConstructor
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String textoExtraido;

    @Column(columnDefinition = "TEXT")
    private String retroalimentacion;

    // Listas simples guardadas en tablas auxiliares
    @ElementCollection
    @CollectionTable(name = "eval_fortalezas", joinColumns = @JoinColumn(name = "evaluacion_id"))
    @Column(name = "fortaleza", columnDefinition = "TEXT")
    private List<String> fortalezas;

    @ElementCollection
    @CollectionTable(name = "eval_mejoras", joinColumns = @JoinColumn(name = "evaluacion_id"))
    @Column(name = "mejora", columnDefinition = "TEXT")
    private List<String> mejoras;

    @OneToMany(mappedBy = "evaluacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Criterio> criterios;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trabajo_id")
    private Trabajo trabajo;
}