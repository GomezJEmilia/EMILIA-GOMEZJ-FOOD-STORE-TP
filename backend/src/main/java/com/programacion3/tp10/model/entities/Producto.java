package com.programacion3.tp10.model.entities;



import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "productos")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor

public class Producto extends Base {
    @Column(nullable = false, unique = true)
    private String nombre;

    private Double precio;
    private String descripcion;
    private int stock;
    private String imagen;
    private Boolean disponible;

    @ManyToOne (fetch = FetchType.EAGER)
    @JoinColumn(
            name = "categoria_id")
    private Categoria categoria;


    @Override
    public String toString() {

        return "Producto{" +
                "id=" + getId() +
                ", nombre='" + nombre + '\'' +
                ", precio=" + precio +
                ", categoria=" +
                (categoria != null ? categoria.getNombre() : "sin categoria") +
                '}';
    }
}

