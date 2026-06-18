package com.programacion3.tp10.controller;

import com.programacion3.tp10.dto.usuario.UsuarioCreate;
import com.programacion3.tp10.dto.usuario.UsuarioDto;
import com.programacion3.tp10.dto.usuario.UsuarioEdit;
import com.programacion3.tp10.dto.usuario.UsuarioLogin;
import com.programacion3.tp10.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
@Tag(
        name = "Usuarios",
        description = "Operaciones relacionadas con usuarios"
)
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear usuario",
            description = "Registra un nuevo usuario"
    )
    public UsuarioDto crear(
            @RequestBody @Valid UsuarioCreate dto) {

        return usuarioService.crear(dto);
    }

    @PostMapping("/login")
    @Operation(
            summary = "Iniciar sesion",
            description = "Valida credenciales de un usuario activo"
    )
    public UsuarioDto login(
            @RequestBody @Valid UsuarioLogin dto) {

        return usuarioService.login(dto);
    }

    @GetMapping
    @Operation(
            summary = "Listar usuarios",
            description = "Obtiene todos los usuarios activos"
    )
    public List<UsuarioDto> listar() {

        return usuarioService.listar();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar usuario por ID",
            description = "Obtiene un usuario activo por su ID"
    )
    public UsuarioDto buscarPorId(
            @PathVariable Long id) {

        return usuarioService.buscarPorId(id);
    }

    @GetMapping("/email/{email}")
    @Operation(
            summary = "Buscar usuario por email",
            description = "Obtiene un usuario a partir de su correo electrónico"
    )
    public UsuarioDto buscarPorEmail(
            @PathVariable String email) {

        return usuarioService.buscarPorEmail(email);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar usuario",
            description = "Modifica los datos de un usuario"
    )
    public UsuarioDto actualizar(
            @PathVariable Long id,
            @RequestBody UsuarioEdit dto) {

        return usuarioService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Eliminar usuario",
            description = "Realiza una baja lógica del usuario"
    )
    public void eliminar(
            @PathVariable Long id) {

        usuarioService.eliminar(id);
    }
}
