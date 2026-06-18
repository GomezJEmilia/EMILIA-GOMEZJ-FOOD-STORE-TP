package com.programacion3.tp10.service;

import com.programacion3.tp10.dto.usuario.UsuarioCreate;
import com.programacion3.tp10.dto.usuario.UsuarioDto;
import com.programacion3.tp10.dto.usuario.UsuarioEdit;
import com.programacion3.tp10.dto.usuario.UsuarioLogin;
import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.model.enums.Rol;
import com.programacion3.tp10.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordHashService passwordHashService;

    public UsuarioDto crear(UsuarioCreate dto) {

        if (usuarioRepository
                .existsByEmailIgnoreCaseAndEliminadoFalse(dto.email())) {

            throw new IllegalArgumentException(
                    "Ya existe un usuario activo con ese email"
            );
        }

        Usuario usuarioEliminado =
                usuarioRepository
                        .findByEmailIgnoreCaseAndEliminadoTrue(dto.email())
                        .orElse(null);

        if (usuarioEliminado != null) {

            usuarioEliminado.setNombre(dto.nombre());
            usuarioEliminado.setApellido(dto.apellido());
            usuarioEliminado.setEmail(dto.email());
            usuarioEliminado.setCelular(dto.celular());
            usuarioEliminado.setContrasenia(
                    passwordHashService.encode(dto.contrasenia())
            );
            usuarioEliminado.setRol(Rol.USUARIO);
            usuarioEliminado.setEliminado(false);

            usuarioEliminado =
                    usuarioRepository.save(usuarioEliminado);

            return UsuarioDto.toDto(usuarioEliminado);
        }

        Usuario usuario = dto.toEntity();
        usuario.setContrasenia(
                passwordHashService.encode(dto.contrasenia())
        );
        usuario.setRol(Rol.USUARIO);

        usuario = usuarioRepository.save(usuario);

        return UsuarioDto.toDto(usuario);
    }

    public UsuarioDto login(UsuarioLogin dto) {

        Usuario usuario =
                usuarioRepository
                        .findByEmailIgnoreCaseAndEliminadoFalse(dto.email())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Email o contrasena incorrectos"
                                ));

        if (!contraseniaValida(usuario, dto.contrasenia())) {

            throw new IllegalArgumentException(
                    "Email o contrasena incorrectos"
            );
        }

        return UsuarioDto.toDto(usuario);
    }

    private boolean contraseniaValida(
            Usuario usuario,
            String contraseniaIngresada) {

        if (passwordHashService.matches(
                contraseniaIngresada,
                usuario.getContrasenia())) {

            return true;
        }

        if (usuario.getContrasenia() != null
                && usuario.getContrasenia().equals(contraseniaIngresada)) {

            usuario.setContrasenia(
                    passwordHashService.encode(contraseniaIngresada)
            );
            usuarioRepository.save(usuario);

            return true;
        }

        return false;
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
