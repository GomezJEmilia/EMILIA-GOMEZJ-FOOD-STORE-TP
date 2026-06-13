package com.programacion3.tp10.service;

import com.programacion3.tp10.dto.pedido.PedidoCreate;
import com.programacion3.tp10.dto.pedido.PedidoDto;
import com.programacion3.tp10.dto.pedido.PedidoEdit;
import com.programacion3.tp10.model.entities.Pedido;
import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.repository.PedidoRepository;
import com.programacion3.tp10.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;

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