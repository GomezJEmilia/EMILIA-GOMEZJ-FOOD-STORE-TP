package com.programacion3.tp10.dto.pedido;

import com.programacion3.tp10.dto.detallePedido.DetallePedidoDto;
import com.programacion3.tp10.dto.usuario.UsuarioDto;
import com.programacion3.tp10.model.entities.Pedido;
import com.programacion3.tp10.model.enums.Estado;
import com.programacion3.tp10.model.enums.FormaPago;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

public record PedidoDto(
        Long id,
        LocalDate fecha,
        Double total,
        Estado estado,
        FormaPago formaPago,
        UsuarioDto usuarioDto,
        Set<DetallePedidoDto> detallesDto
) {
    public static PedidoDto toDto(Pedido pedido) {
        return new PedidoDto(
                pedido.getId(),
                pedido.getFecha(),
                pedido.getTotal(),
                pedido.getEstado(),
                pedido.getFormaPago(),
                UsuarioDto.toDto(pedido.getUsuario()),
                pedido.getDetalles().stream()
                        .map(DetallePedidoDto::toDto)
                        .collect(Collectors.toSet()));
    }
}