package com.programacion3.tp10.model.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "detalles_pedido")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor

public class DetallePedido extends Base {
    @Column(nullable = false)
    private int cantidad;

    @ManyToOne
    @JoinColumn(name = "producto_id")
    private Producto producto;

    @ManyToOne
    @JoinColumn(name = "pedido_id")
    @ToString.Exclude
    private Pedido pedido;


    public Double subtotal() {
        if (producto == null) return 0.0;
        return producto.getPrecio() * cantidad;
    }

    @Override
    public String toString() {

        return "DetallePedido{" +
                "producto=" +
                (producto != null ? producto.getNombre() : "null") +
                ", cantidad=" + cantidad +
                ", subtotal=" + subtotal() +
                '}';
    }
}