package com.programacion3.tp10.repository;


import com.programacion3.tp10.model.entities.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DetallePedidoRepository
        extends JpaRepository<DetallePedido, Long> {
    List<DetallePedido> findByEliminadoFalse();

    Optional<DetallePedido> findByIdAndEliminadoFalse(Long id);
}
