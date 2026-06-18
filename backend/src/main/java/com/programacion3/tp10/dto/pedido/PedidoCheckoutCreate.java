package com.programacion3.tp10.dto.pedido;

import com.programacion3.tp10.model.enums.FormaPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoCheckoutCreate(
        @NotNull(message = "Debe indicar un usuario")
        Long usuarioId,

        @NotNull(message = "La forma de pago es obligatoria")
        FormaPago formaPago,

        @Valid
        @NotEmpty(message = "El carrito no puede estar vacio")
        List<PedidoCheckoutItemCreate> items
) {
}
