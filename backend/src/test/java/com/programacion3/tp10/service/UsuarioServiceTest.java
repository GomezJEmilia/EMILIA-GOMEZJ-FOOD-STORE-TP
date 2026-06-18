package com.programacion3.tp10.service;

import com.programacion3.tp10.dto.usuario.UsuarioCreate;
import com.programacion3.tp10.dto.usuario.UsuarioLogin;
import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.model.enums.Rol;
import com.programacion3.tp10.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Spy
    private PasswordHashService passwordHashService;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void crearUsuarioHasheaPasswordYFuerzaRolUsuario() {
        UsuarioCreate dto =
                new UsuarioCreate(
                        "Ana",
                        "Gomez",
                        "ana@test.com",
                        "123",
                        "Secreta123",
                        Rol.ADMIN);

        when(usuarioRepository.existsByEmailIgnoreCaseAndEliminadoFalse("ana@test.com"))
                .thenReturn(false);
        when(usuarioRepository.findByEmailIgnoreCaseAndEliminadoTrue("ana@test.com"))
                .thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> {
                    Usuario usuario = invocation.getArgument(0);
                    usuario.setId(1L);
                    return usuario;
                });

        var resultado = usuarioService.crear(dto);

        assertThat(resultado.rol()).isEqualTo(Rol.USUARIO);
        assertThat(resultado.email()).isEqualTo("ana@test.com");

        ArgumentCaptor<Usuario> captor =
                ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());

        Usuario guardado = captor.getValue();
        assertThat(guardado.getContrasenia()).isNotEqualTo("Secreta123");
        assertThat(passwordHashService.matches("Secreta123", guardado.getContrasenia()))
                .isTrue();
        assertThat(guardado.getRol()).isEqualTo(Rol.USUARIO);
    }

    @Test
    void crearUsuarioDuplicadoActivoLanzaError() {
        UsuarioCreate dto =
                new UsuarioCreate(
                        "Ana",
                        "Gomez",
                        "ana@test.com",
                        "123",
                        "Secreta123",
                        Rol.USUARIO);

        when(usuarioRepository.existsByEmailIgnoreCaseAndEliminadoFalse("ana@test.com"))
                .thenReturn(true);

        assertThatThrownBy(() -> usuarioService.crear(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Ya existe");
    }

    @Test
    void crearUsuarioEliminadoReactivaYActualizaHash() {
        Usuario eliminado =
                Usuario.builder()
                        .id(3L)
                        .nombre("Viejo")
                        .apellido("Usuario")
                        .email("cliente@test.com")
                        .celular("000")
                        .contrasenia("plana")
                        .rol(Rol.ADMIN)
                        .eliminado(true)
                        .build();
        UsuarioCreate dto =
                new UsuarioCreate(
                        "Cliente",
                        "Nuevo",
                        "cliente@test.com",
                        "456",
                        "Cliente123",
                        Rol.ADMIN);

        when(usuarioRepository.existsByEmailIgnoreCaseAndEliminadoFalse("cliente@test.com"))
                .thenReturn(false);
        when(usuarioRepository.findByEmailIgnoreCaseAndEliminadoTrue("cliente@test.com"))
                .thenReturn(Optional.of(eliminado));
        when(usuarioRepository.save(eliminado))
                .thenReturn(eliminado);

        var resultado = usuarioService.crear(dto);

        assertThat(resultado.id()).isEqualTo(3L);
        assertThat(resultado.rol()).isEqualTo(Rol.USUARIO);
        assertThat(eliminado.isEliminado()).isFalse();
        assertThat(eliminado.getContrasenia()).isNotEqualTo("Cliente123");
        assertThat(passwordHashService.matches("Cliente123", eliminado.getContrasenia()))
                .isTrue();
    }

    @Test
    void loginConPasswordBCryptCorrectoRetornaUsuario() {
        String hash = passwordHashService.encode("Cliente123");
        Usuario usuario =
                Usuario.builder()
                        .id(1L)
                        .nombre("Cliente")
                        .apellido("FoodStore")
                        .email("cliente@test.com")
                        .contrasenia(hash)
                        .rol(Rol.USUARIO)
                        .eliminado(false)
                        .build();
        UsuarioLogin dto =
                new UsuarioLogin("cliente@test.com", "Cliente123");

        when(usuarioRepository.findByEmailIgnoreCaseAndEliminadoFalse("cliente@test.com"))
                .thenReturn(Optional.of(usuario));

        var resultado = usuarioService.login(dto);

        assertThat(resultado.email()).isEqualTo("cliente@test.com");
        assertThat(resultado.rol()).isEqualTo(Rol.USUARIO);
    }

    @Test
    void loginConPasswordIncorrectoLanzaError() {
        String hash = passwordHashService.encode("Cliente123");
        Usuario usuario =
                Usuario.builder()
                        .id(1L)
                        .email("cliente@test.com")
                        .contrasenia(hash)
                        .rol(Rol.USUARIO)
                        .eliminado(false)
                        .build();
        UsuarioLogin dto =
                new UsuarioLogin("cliente@test.com", "Mal123");

        when(usuarioRepository.findByEmailIgnoreCaseAndEliminadoFalse("cliente@test.com"))
                .thenReturn(Optional.of(usuario));

        assertThatThrownBy(() -> usuarioService.login(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("incorrectos");
    }

    @Test
    void loginConPasswordPlanaLegacyMigraAHash() {
        Usuario usuario =
                Usuario.builder()
                        .id(1L)
                        .nombre("Legacy")
                        .apellido("User")
                        .email("legacy@test.com")
                        .contrasenia("Legacy123")
                        .rol(Rol.USUARIO)
                        .eliminado(false)
                        .build();
        UsuarioLogin dto =
                new UsuarioLogin("legacy@test.com", "Legacy123");

        when(usuarioRepository.findByEmailIgnoreCaseAndEliminadoFalse("legacy@test.com"))
                .thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        var resultado = usuarioService.login(dto);

        assertThat(resultado.email()).isEqualTo("legacy@test.com");
        assertThat(usuario.getContrasenia()).isNotEqualTo("Legacy123");
        assertThat(passwordHashService.matches("Legacy123", usuario.getContrasenia()))
                .isTrue();
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void passwordHashServiceRetornaFalseConValoresInvalidos() {
        assertThat(passwordHashService.matches(null, "hash")).isFalse();
        assertThat(passwordHashService.matches("abc", "no-es-bcrypt")).isFalse();
    }
}
