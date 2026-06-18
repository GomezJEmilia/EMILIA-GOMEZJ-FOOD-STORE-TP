package com.programacion3.tp10.repository;


import com.programacion3.tp10.model.entities.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaRepository
        extends JpaRepository<Categoria, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndEliminadoFalse(String nombre);

    List<Categoria> findByEliminadoFalse();

    Optional<Categoria> findByIdAndEliminadoFalse(Long id);

    Optional<Categoria> findByNombreIgnoreCaseAndEliminadoTrue(String nombre);
}
