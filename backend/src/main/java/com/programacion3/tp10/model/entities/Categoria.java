package com.programacion3.tp10.model.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;


@Entity
@Table(name = "categorias")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor

public class Categoria extends Base {
    @Column(nullable = false, unique = true)
    private String nombre;

    private String descripcion;

    @Builder.Default
    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private Set<Producto> productos = new HashSet<>();

    @Override
    public String toString() {
        return "Categoria{"
                + "id=" + getId()
                + ", nombre='" + nombre + '\''
                + ", descripcion='" + descripcion + '\''
                + ", cantidadProductos=" + productos.size() + '}';
    }
}