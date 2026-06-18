package com.programacion3.tp10.service;

import com.programacion3.tp10.dto.pedido.PedidoCheckoutCreate;
import com.programacion3.tp10.dto.pedido.PedidoCheckoutItemCreate;
import com.programacion3.tp10.dto.pedido.PedidoCreate;
import com.programacion3.tp10.dto.pedido.PedidoDto;
import com.programacion3.tp10.dto.pedido.PedidoEdit;
import com.programacion3.tp10.model.entities.Producto;
import com.programacion3.tp10.model.entities.Pedido;
import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.model.enums.Estado;
import com.programacion3.tp10.repository.ProductoRepository;
import com.programacion3.tp10.repository.PedidoRepository;
import com.programacion3.tp10.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    public PedidoDto crear(PedidoCreate dto) {

        Usuario usuario =
                usuarioRepository
                        .findByIdAndEliminadoFalse(dto.usuarioId())
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Usuario no encontrado"
                                ));

        Pedido pedido = dto.toEntity(usuario);

        pedido.calcularTotal();

        pedido = pedidoRepository.save(pedido);

        return PedidoDto.toDto(pedido);
    }

    @Transactional
    public PedidoDto checkout(PedidoCheckoutCreate dto) {

        if (dto.items() == null || dto.items().isEmpty()) {

            throw new IllegalArgumentException(
                    "El carrito no puede estar vacio"
            );
        }

        Usuario usuario =
                usuarioRepository
                        .findByIdAndEliminadoFalse(dto.usuarioId())
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Usuario no encontrado"
                                ));

        Pedido pedido =
                Pedido.builder()
                        .fecha(java.time.LocalDate.now())
                        .estado(Estado.PENDIENTE)
                        .formaPago(dto.formaPago())
                        .usuario(usuario)
                        .total(0.0)
                        .build();

        for (PedidoCheckoutItemCreate item : dto.items()) {

            if (item.cantidad() <= 0) {

                throw new IllegalArgumentException(
                        "La cantidad debe ser mayor a cero"
                );
            }

            Producto producto =
                    productoRepository
                            .findByIdAndEliminadoFalse(item.productoId())
                            .orElseThrow(() ->
                                    new EntityNotFoundException(
                                            "Producto no encontrado"
                                    ));

            if (!Boolean.TRUE.equals(producto.getDisponible())) {

                throw new IllegalArgumentException(
                        "El producto '"
                                + producto.getNombre()
                                + "' no está disponible para la venta"
                );
            }

            if (producto.getStock() < item.cantidad()) {

                throw new IllegalArgumentException(
                        "Stock insuficiente para el producto: "
                                + producto.getNombre()
                );
            }

            pedido.addDetallePedido(
                    item.cantidad(),
                    producto
            );

            producto.setStock(
                    producto.getStock() - item.cantidad()
            );

            producto.setDisponible(
                    producto.getStock() > 0
            );
        }

        pedido.calcularTotal();

        pedido = pedidoRepository.save(pedido);

        return PedidoDto.toDto(pedido);
    }

    public PedidoDto buscarPorId(Long id) {

        Pedido pedido =
                pedidoRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Pedido no encontrado"
                                ));

        return PedidoDto.toDto(pedido);
    }

    public List<PedidoDto> listar() {

        return pedidoRepository
                .findByEliminadoFalse()
                .stream()
                .map(PedidoDto::toDto)
                .toList();
    }

    public List<PedidoDto> listarPorUsuario(Long usuarioId) {

        usuarioRepository
                .findByIdAndEliminadoFalse(usuarioId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Usuario no encontrado"
                        ));

        return pedidoRepository
                .findByUsuarioIdAndEliminadoFalseOrderByIdDesc(usuarioId)
                .stream()
                .map(PedidoDto::toDto)
                .toList();
    }

    public PedidoDto actualizar(
            Long id,
            PedidoEdit dto) {

        Pedido pedido =
                pedidoRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Pedido no encontrado"
                                ));

        dto.applyTo(pedido);

        pedido.calcularTotal();

        pedido = pedidoRepository.save(pedido);

        return PedidoDto.toDto(pedido);
    }

    public void eliminar(Long id) {

        Pedido pedido =
                pedidoRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Pedido no encontrado"
                                ));

        pedido.setEliminado(true);

        pedidoRepository.save(pedido);
    }
}
