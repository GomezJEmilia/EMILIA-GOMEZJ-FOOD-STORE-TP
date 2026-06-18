package com.programacion3.tp10.repository;

import com.programacion3.tp10.model.entities.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository
        extends JpaRepository<Pedido, Long> {
    List<Pedido> findByEliminadoFalse();

    Optional<Pedido> findByIdAndEliminadoFalse(Long id);

    List<Pedido> findByUsuarioIdAndEliminadoFalseOrderByIdDesc(Long usuarioId);
}
