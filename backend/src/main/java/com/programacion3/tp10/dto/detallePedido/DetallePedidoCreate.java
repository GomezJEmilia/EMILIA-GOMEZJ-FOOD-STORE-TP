package com.programacion3.tp10.dto.detallePedido;

import com.programacion3.tp10.model.entities.DetallePedido;
import com.programacion3.tp10.model.entities.Pedido;
import com.programacion3.tp10.model.entities.Producto;
import jakarta.validation.constraints.Positive;

public record DetallePedidoCreate(
        @Positive(message = "La cantidad debe ser mayor a cero")
        int cantidad,
        Long pedidoId,
        Long productoId
) {
    public DetallePedido toEntity(Producto producto, Pedido pedido) {
        return DetallePedido.builder()
                .cantidad(cantidad)
                .pedido(pedido)
                .producto(producto)
                .build();
    }
}
