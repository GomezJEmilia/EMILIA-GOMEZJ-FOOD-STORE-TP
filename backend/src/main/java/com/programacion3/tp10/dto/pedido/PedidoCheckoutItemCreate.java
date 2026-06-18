package com.programacion3.tp10.dto.pedido;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoCheckoutItemCreate(
        @NotNull(message = "Debe indicar un producto")
        Long productoId,

        @Positive(message = "La cantidad debe ser mayor a cero")
        int cantidad
) {
}
