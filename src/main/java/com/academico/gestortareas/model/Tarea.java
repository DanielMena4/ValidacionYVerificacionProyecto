package com.academico.gestortareas.model;

import com.academico.gestortareas.model.enums.EstadoTarea;
import com.academico.gestortareas.model.enums.Prioridad;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.openxava.annotations.DefaultValueCalculator;
import org.openxava.calculators.CurrentLocalDateCalculator;

import org.openxava.annotations.Depends;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.openxava.annotations.Hidden;

import org.openxava.annotations.View;
import org.openxava.annotations.Tab;
import org.openxava.annotations.DescriptionsList;
import org.openxava.annotations.CollectionView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.ValidationException;
import jakarta.validation.constraints.AssertTrue;

import org.openxava.annotations.Hidden;
import org.openxava.annotations.ReadOnly;

@Entity
@Table(name = "tarea")
@Getter
@Setter
@NoArgsConstructor
@View(members =
        "titulo;" +
                "descripcion;" +
                "fechaCreacion, fechaEntrega;" +
                "prioridad, estado, situacion;" +
                "asignatura, categoria;" +
                "historial"
)
@Tab(
        properties =
                "titulo, fechaCreacion, fechaEntrega, prioridad, estado, situacion, asignatura.nombre, asignatura.periodo.nombre, categoria.nombre",
        defaultOrder = "${fechaEntrega} asc"
)
public class Tarea {

    @Hidden
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tarea")
    private Long idTarea;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String titulo;

    @NotBlank
    @Size(max = 1000)
    @Column(length = 1000, nullable = false)
    private String descripcion;


    @NotNull
    @DefaultValueCalculator(CurrentLocalDateCalculator.class)
    @ReadOnly
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDate fechaCreacion;

    @NotNull
    @Column(name = "fecha_entrega", nullable = false)
    private LocalDate fechaEntrega;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Prioridad prioridad = Prioridad.MEDIA;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoTarea estado = EstadoTarea.PENDIENTE;

    @DescriptionsList
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_asignatura", nullable = false)
    private Asignatura asignatura;

    @DescriptionsList
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private CategoriaTarea categoria;

    @OneToMany(
            mappedBy = "tarea",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("fechaCambio DESC")
    @ReadOnly
    @CollectionView("EnHistorial")
    private List<HistorialTarea> historial = new ArrayList<>();



    public void cambiarEstado(EstadoTarea nuevoEstado, String observacion) {

        if (nuevoEstado == null) {
            throw new ValidationException(
                    "El estado de la tarea es obligatorio"
            );
        }

        if (this.estado == null) {
            this.estado = nuevoEstado;
            return;
        }

        if (nuevoEstado == this.estado) {
            return;
        }

        HistorialTarea registro = new HistorialTarea();

        registro.registrarCambio(
                this.estado,
                nuevoEstado,
                observacion,
                this
        );

        this.historial.add(registro);

        this.estado = nuevoEstado;
    }

    public void setEstado(EstadoTarea nuevoEstado) {

        cambiarEstado(
                nuevoEstado,
                "Cambio de estado realizado desde el formulario"
        );
    }

    public void cambiarPrioridad(Prioridad nuevaPrioridad) {

        if (nuevaPrioridad == null) {
            throw new IllegalArgumentException(
                    "La prioridad no puede estar vacía"
            );
        }

        this.prioridad = nuevaPrioridad;
    }

    public boolean estaAtrasada() {
        return fechaEntrega != null
                && fechaEntrega.isBefore(LocalDate.now())
                && estado != EstadoTarea.COMPLETADA;
    }

    @AssertTrue(message = "La fecha de entrega no puede ser anterior a la fecha de creación")
    @Hidden
    public boolean isFechaEntregaValida() {

        return fechaCreacion == null || fechaEntrega == null
                || !fechaEntrega.isBefore(fechaCreacion);
    }

    @PrePersist
    private void asignarFechaCreacion() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDate.now();
        }
    }

    @Depends("fechaEntrega, estado")
    public String getSituacion() {

        if (estaAtrasada()) {
            return "ATRASADA";
        }

        return estado != null ? estado.name() : "";
    }
}