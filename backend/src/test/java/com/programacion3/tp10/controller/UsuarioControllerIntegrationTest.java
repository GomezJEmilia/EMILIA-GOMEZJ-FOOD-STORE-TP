package com.programacion3.tp10.controller;

import com.programacion3.tp10.dto.usuario.UsuarioCreate;
import com.programacion3.tp10.dto.usuario.UsuarioEdit;
import com.programacion3.tp10.dto.usuario.UsuarioLogin;
import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.model.enums.Rol;
import com.programacion3.tp10.service.PasswordHashService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UsuarioControllerIntegrationTest extends IntegrationTestSupport {

    @Autowired
    private PasswordHashService passwordHashService;

    @Test
    void registrarUsuarioRetorna201FuerzaRolUsuarioYNoExponePassword()
            throws Exception {

        UsuarioCreate request =
                new UsuarioCreate(
                        "Ana",
                        "Gomez",
                        "ana@test.com",
                        "123456",
                        "Secreta123",
                        Rol.ADMIN);

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("ana@test.com"))
                .andExpect(jsonPath("$.rol").value("USUARIO"))
                .andExpect(jsonPath("$.contrasenia").doesNotExist());

        Usuario guardado =
                usuarioRepository
                        .findByEmailIgnoreCaseAndEliminadoFalse("ana@test.com")
                        .orElseThrow();

        assertThat(guardado.getContrasenia()).isNotEqualTo("Secreta123");
        assertThat(passwordHashService.matches(
                "Secreta123",
                guardado.getContrasenia()))
                .isTrue();
    }

    @Test
    void registrarUsuarioInvalidoRetorna400() throws Exception {
        UsuarioCreate request =
                new UsuarioCreate(
                        "",
                        "Gomez",
                        "email-invalido",
                        "123456",
                        "123",
                        Rol.USUARIO);

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void loginCorrectoRetorna200() throws Exception {
        Usuario usuario = guardarUsuario("cliente@test.com", "Cliente123");
        UsuarioLogin request =
                new UsuarioLogin(usuario.getEmail(), "Cliente123");

        mockMvc.perform(post("/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("cliente@test.com"))
                .andExpect(jsonPath("$.rol").value("USUARIO"));
    }

    @Test
    void loginIncorrectoRetorna400() throws Exception {
        guardarUsuario("cliente@test.com", "Cliente123");
        UsuarioLogin request =
                new UsuarioLogin("cliente@test.com", "Mal123");

        mockMvc.perform(post("/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void actualizarUsuarioRetorna200() throws Exception {
        Usuario usuario = guardarUsuario("cliente@test.com", "Cliente123");
        UsuarioEdit request =
                new UsuarioEdit("Cliente Editado", "FoodStore", "555");

        mockMvc.perform(put("/usuarios/{id}", usuario.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Cliente Editado"))
                .andExpect(jsonPath("$.celular").value("555"));
    }

    @Test
    void buscarUsuarioPorIdRetorna200() throws Exception {
        Usuario usuario = guardarUsuario("cliente@test.com", "Cliente123");

        mockMvc.perform(get("/usuarios/{id}", usuario.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("cliente@test.com"));
    }

    @Test
    void buscarUsuarioPorEmailRetorna200() throws Exception {
        guardarUsuario("cliente@test.com", "Cliente123");

        mockMvc.perform(get("/usuarios/email/{email}", "cliente@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("cliente@test.com"));
    }

    @Test
    void eliminarUsuarioRetorna204YNoApareceEnListado() throws Exception {
        Usuario usuario = guardarUsuario("cliente@test.com", "Cliente123");

        mockMvc.perform(delete("/usuarios/{id}", usuario.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    private Usuario guardarUsuario(String email, String password) {
        return usuarioRepository.save(
                Usuario.builder()
                        .nombre("Cliente")
                        .apellido("FoodStore")
                        .email(email)
                        .celular("1111111111")
                        .contrasenia(passwordHashService.encode(password))
                        .rol(Rol.USUARIO)
                        .eliminado(false)
                        .build());
    }
}
