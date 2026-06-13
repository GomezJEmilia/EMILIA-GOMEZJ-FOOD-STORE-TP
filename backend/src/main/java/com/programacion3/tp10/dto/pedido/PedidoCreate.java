package com.programacion3.tp10.dto.pedido;

import com.programacion3.tp10.model.entities.Pedido;
import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.model.enums.Estado;
import com.programacion3.tp10.model.enums.FormaPago;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record PedidoCreate(

        @NotNull(message = "El estado es obligatorio")
        Estado estado,

        @NotNull(message = "La forma de pago es obligatoria")
        FormaPago formaPago,

        @NotNull(message = "Debe indicar un usuario")
        Long usuarioId

) {

    public Pedido toEntity(Usuario usuario) {

        return Pedido.builder()
                .fecha(LocalDate.now())
                .estado(estado)
                .formaPago(formaPago)
                .usuario(usuario)
                .total(0.0)
                .build();
    }
}
