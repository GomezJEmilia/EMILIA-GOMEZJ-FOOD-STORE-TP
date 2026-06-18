package com.programacion3.tp10.service;

import com.programacion3.tp10.dto.detallePedido.DetallePedidoCreate;
import com.programacion3.tp10.dto.detallePedido.DetallePedidoDto;
import com.programacion3.tp10.model.entities.Pedido;
import com.programacion3.tp10.model.entities.Producto;
import com.programacion3.tp10.repository.DetallePedidoRepository;
import com.programacion3.tp10.repository.PedidoRepository;
import com.programacion3.tp10.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DetallePedidoService {

    private final DetallePedidoRepository detallePedidoRepository;
    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    public DetallePedidoDto crear(
            DetallePedidoCreate dto) {

        Pedido pedido =
                pedidoRepository
                        .findByIdAndEliminadoFalse(dto.pedidoId())
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Pedido no encontrado"
                                ));

        Producto producto =
                productoRepository
                        .findByIdAndEliminadoFalse(dto.productoId())
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Producto no encontrado"
                                ));

        pedido.addDetallePedido(
                dto.cantidad(),
                producto
        );

        pedido.calcularTotal();

        pedidoRepository.save(pedido);

        return pedido.getDetalles()
                .stream()
                .filter(d ->
                        d.getProducto()
                                .getId()
                                .equals(producto.getId()))
                .map(DetallePedidoDto::toDto)
                .findFirst()
                .orElseThrow();
    }

    public DetallePedidoDto buscarPorId(Long id) {

        return detallePedidoRepository
                .findByIdAndEliminadoFalse(id)
                .map(DetallePedidoDto::toDto)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Detalle no encontrado"
                        ));
    }

    public List<DetallePedidoDto> listar() {

        return detallePedidoRepository
                .findByEliminadoFalse()
                .stream()
                .map(DetallePedidoDto::toDto)
                .toList();
    }

    public void eliminar(Long id) {

        var detalle =
                detallePedidoRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Detalle no encontrado"
                                ));

        detalle.setEliminado(true);

        detallePedidoRepository.save(detalle);
    }
}
