package com.programacion3.tp10.repository;

import com.programacion3.tp10.model.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCaseAndEliminadoFalse(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndEliminadoFalse(String email);

    Optional<Usuario> findByEmailIgnoreCaseAndEliminadoTrue(String email);

    List<Usuario> findByEliminadoFalse();

    Optional<Usuario> findByIdAndEliminadoFalse(Long id);
}
