package com.programacion3.tp10.model.entities;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.programacion3.tp10.model.enums.Estado;
import com.programacion3.tp10.model.enums.FormaPago;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "pedidos")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor

public class Pedido extends Base implements Calculable {
    private LocalDate fecha;
    double total;
    @Enumerated(EnumType.STRING)
    private Estado estado;
    @Enumerated(EnumType.STRING)
    private FormaPago formaPago;
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Builder.Default
    @OneToMany(mappedBy = "pedido",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    @ToString.Exclude
    private List<DetallePedido> detalles = new ArrayList<>();


    public void addDetallePedido(int cantidad, Producto producto) {
        DetallePedido existente = findDetallePedidoByProducto(producto);

        if (existente != null) {
            existente.setCantidad(existente.getCantidad() + cantidad);
        } else {
            detalles.add(
                    DetallePedido.builder()
                            .cantidad(cantidad)
                            .producto(producto)
                            .pedido(this)
                            .build()
            );
        }
    }

    public DetallePedido findDetallePedidoByProducto(Producto producto) {
        for (DetallePedido d : detalles) {
            if (d.getProducto().equals(producto)) {
                return d;
            }
        }
        return null;
    }

    public void deleteDetallePedidoByProducto(Producto producto) {
        detalles.removeIf(d -> d.getProducto().equals(producto));
    }

    public int cantidadTotalItems() {
        return detalles.stream()
                .mapToInt(DetallePedido::getCantidad)
                .sum();
    }

    @Override
    public void calcularTotal() {
        this.total = detalles.stream()
                .mapToDouble(DetallePedido::subtotal)
                .sum();
    }

    @Override
    public String toString() {
        return "Pedido{" + "id=" + getId()
                + ", fecha=" + fecha
                + ", total=" + total
                + ", estado=" + estado
                + ", formaPago=" + formaPago
                + ", usuario=" + (usuario != null ? usuario.getNombre() : "null")
                + ", cantidadDetalles=" + detalles.size()
                + ", detalles=" + detalles + '}';
    }
}
