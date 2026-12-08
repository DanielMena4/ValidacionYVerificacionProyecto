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

import org.openxava.annotations.View;
import org.openxava.annotations.Tab;
import org.openxava.annotations.DescriptionsList;

import jakarta.validation.ValidationException;

@Entity
@Table(name = "asignatura")
@Getter
@Setter
@NoArgsConstructor
@View(members =
        "nombre;" +
                "descripcion;" +
                "periodo"
)
@View(
        name = "EnPeriodo",
        members = "nombre; descripcion"
)
@Tab(
        properties = "nombre, descripcion, periodo.nombre",
        defaultOrder = "${nombre} asc"
)
public class Asignatura {

    @Hidden
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignatura")
    private Long idAsignatura;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank
    @Size(max = 500)
    @Column(length = 500, nullable = false)
    private String descripcion;

    @DescriptionsList
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_periodo", nullable = false)
    private PeriodoAcademico periodo;

    @OneToMany(mappedBy = "asignatura")
    private List<Tarea> tareas = new ArrayList<>();

    public boolean tieneTareas() {
        return tareas != null && !tareas.isEmpty();
    }

    public void actualizarDatos(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    @PreRemove
    private void validarEliminacion() {
        if (tareas != null && !tareas.isEmpty()) {
            throw new ValidationException(
                    "No se puede eliminar la asignatura porque tiene tareas relacionadas."
            );
        }
    }
}