package com.programacion3.tp10.dto.detallePedido;

import com.programacion3.tp10.dto.producto.ProductoDto;
import com.programacion3.tp10.model.entities.DetallePedido;

public record DetallePedidoDto(
        Long id,
        int cantidad,
        ProductoDto productoDto,
        Double subtotal
) {
    public static DetallePedidoDto toDto(DetallePedido detalle) {
        return new DetallePedidoDto(
                detalle.getId(),
                detalle.getCantidad(),
                detalle.getProducto() != null ? ProductoDto.toDto(detalle.getProducto()) : null,
                detalle.subtotal());
    }
}
