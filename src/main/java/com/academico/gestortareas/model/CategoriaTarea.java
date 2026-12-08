package com.academico.gestortareas.model;

import jakarta.persistence.*;
import jakarta.validation.ValidationException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;
import org.openxava.annotations.Hidden;


import org.openxava.annotations.View;
import org.openxava.annotations.Tab;

@Entity
@Table(name = "categoria_tarea")
@Getter
@Setter
@NoArgsConstructor
@View(members =
        "nombre;" +
                "descripcion"
)
@Tab(
        properties = "nombre, descripcion",
        defaultOrder = "${nombre} asc"
)
public class CategoriaTarea {

    @Hidden
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Long idCategoria;

    @NotBlank
    @Size(max = 80)
    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    @Size(max = 300)
    @Column(length = 300)
    private String descripcion;

    @OneToMany(mappedBy = "categoria")
    private List<Tarea> tareas = new ArrayList<>();

    public void actualizarDatos(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public void validarNombre() {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la categoría es obligatorio"
            );
        }
    }

    @PrePersist
    @PreUpdate
    private void validarAntesDeGuardar() {
        validarNombre();
    }

    @PreRemove
    private void validarEliminacion() {
        if (tareas != null && !tareas.isEmpty()) {
            throw new ValidationException(
                    "No se puede eliminar la categoría porque tiene tareas relacionadas."
            );
        }
    }
}