package com.programacion3.tp10.service;

import com.programacion3.tp10.dto.usuario.UsuarioCreate;
import com.programacion3.tp10.dto.usuario.UsuarioDto;
import com.programacion3.tp10.dto.usuario.UsuarioEdit;
import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDto crear(UsuarioCreate dto) {

        if (usuarioRepository.existsByEmailIgnoreCase(dto.email())) {

            throw new IllegalArgumentException(
                    "Ya existe un usuario con ese email"
            );
        }

        Usuario usuario = dto.toEntity();

        usuario = usuarioRepository.save(usuario);

        return UsuarioDto.toDto(usuario);
    }

    public UsuarioDto buscarPorId(Long id) {

        Usuario usuario =
                usuarioRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Usuario no encontrado"
                                ));

        return UsuarioDto.toDto(usuario);
    }

    public UsuarioDto buscarPorEmail(String email) {

        Usuario usuario =
                usuarioRepository
                        .findByEmailIgnoreCaseAndEliminadoFalse(email)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Usuario no encontrado"
                                ));

        return UsuarioDto.toDto(usuario);
    }

    public List<UsuarioDto> listar() {

        return usuarioRepository
                .findByEliminadoFalse()
                .stream()
                .map(UsuarioDto::toDto)
                .toList();
    }

    public UsuarioDto actualizar(
            Long id,
            UsuarioEdit dto) {

        Usuario usuario =
                usuarioRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Usuario no encontrado"
                                ));

        dto.applyTo(usuario);

        usuario = usuarioRepository.save(usuario);

        return UsuarioDto.toDto(usuario);
    }

    public void eliminar(Long id) {

        Usuario usuario =
                usuarioRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Usuario no encontrado"
                                ));

        usuario.setEliminado(true);

        usuarioRepository.save(usuario);
    }
}
