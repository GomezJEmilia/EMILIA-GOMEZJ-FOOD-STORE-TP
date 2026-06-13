package com.programacion3.tp10.dto.pedido;

import com.programacion3.tp10.model.entities.Pedido;
import com.programacion3.tp10.model.enums.Estado;
import com.programacion3.tp10.model.enums.FormaPago;

public record PedidoEdit(
        Estado estado,
        FormaPago formaPago
) {
    public void applyTo(Pedido pedido) {
        if (estado != null) {
            pedido.setEstado(estado);
        }
        if (formaPago != null) {
            pedido.setFormaPago(formaPago);
        }

        pedido.calcularTotal();
    }
}
