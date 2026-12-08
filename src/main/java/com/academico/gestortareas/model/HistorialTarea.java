package com.academico.gestortareas.model;

import com.academico.gestortareas.model.enums.EstadoTarea;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;

import org.openxava.annotations.Hidden;
import org.openxava.annotations.ReadOnly;

import java.time.LocalDateTime;

import org.openxava.annotations.View;
import org.openxava.annotations.Tab;

@Entity
@Table(name = "historial_tarea")
@Getter
@NoArgsConstructor
@View(
        name = "EnHistorial",
        members =
                "fechaCambio;" +
                        "estadoAnterior, estadoNuevo;" +
                        "observacion"
)
@Tab(
        properties = "fechaCambio, tarea.titulo, estadoAnterior, estadoNuevo, observacion",
        defaultOrder = "${fechaCambio} desc"
)
public class HistorialTarea {

    @Id
    @Hidden
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Long idHistorial;

    @NotNull
    @ReadOnly
    @Column(name = "fecha_cambio", nullable = false)
    private LocalDateTime fechaCambio;

    @NotNull
    @ReadOnly
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", nullable = false, length = 20)
    private EstadoTarea estadoAnterior;

    @NotNull
    @ReadOnly
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private EstadoTarea estadoNuevo;

    @Size(max = 500)
    @ReadOnly
    @Column(length = 500)
    private String observacion;

    @NotNull
    @ReadOnly
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tarea", nullable = false)
    private Tarea tarea;

    public void registrarCambio(
            EstadoTarea estadoAnterior,
            EstadoTarea estadoNuevo,
            String observacion,
            Tarea tarea) {

        this.fechaCambio = LocalDateTime.now();
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.observacion = observacion;
        this.tarea = tarea;
    }

    public String obtenerDescripcionCambio() {

        String descripcion = "Estado cambiado de "
                + estadoAnterior + " a " + estadoNuevo;

        if (observacion != null && !observacion.isBlank()) {
            descripcion += ". Observación: " + observacion;
        }

        return descripcion;
    }
}