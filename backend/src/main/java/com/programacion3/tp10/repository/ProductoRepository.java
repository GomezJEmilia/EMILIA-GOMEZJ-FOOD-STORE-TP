package com.programacion3.tp10.repository;

import com.programacion3.tp10.model.entities.Categoria;
import com.programacion3.tp10.model.entities.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository
        extends JpaRepository<Producto, Long> {
    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndEliminadoFalse(String nombre);

    Optional<Producto> findByNombreIgnoreCaseAndEliminadoTrue(String nombre);

    List<Producto> findByEliminadoFalse();

    Optional<Producto> findByIdAndEliminadoFalse(Long id);

    List<Producto> findByCategoriaIdAndEliminadoFalse(Long categoriaId);

}
