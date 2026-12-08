package com.academico.gestortareas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;
import org.openxava.annotations.Hidden;
import jakarta.validation.constraints.AssertTrue;

import org.openxava.annotations.View;
import org.openxava.annotations.Tab;
import org.openxava.annotations.ReadOnly;
import org.openxava.annotations.CollectionView;


import java.time.LocalDate;

@Entity
@Table(name = "periodo_academico")
@Getter
@Setter
@NoArgsConstructor
@View(members =
        "nombre;" +
                "fechaInicio, fechaFin;" +
                "activo;" +
                "asignaturas"
)
@Tab(
        properties = "nombre, fechaInicio, fechaFin, activo",
        defaultOrder = "${fechaInicio} desc"
)
public class PeriodoAcademico {

    @Hidden
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_periodo")
    private Long idPeriodo;

    @NotBlank
    @Size(max = 80)
    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    @NotNull
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @NotNull
    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(nullable = false)
    private boolean activo = false;

    @ReadOnly
    @CollectionView("EnPeriodo")
    @OneToMany(mappedBy = "periodo")
    private List<Asignatura> asignaturas = new ArrayList<>();

    public void activar() {
        this.activo = true;
    }

    public void desactivar() {
        this.activo = false;
    }

    @AssertTrue(message = "La fecha de fin no puede ser anterior a la fecha de inicio")
    @Hidden
    private boolean isRangoFechasValido() {
        return fechaInicio == null || fechaFin == null
                || !fechaFin.isBefore(fechaInicio);
    }
}