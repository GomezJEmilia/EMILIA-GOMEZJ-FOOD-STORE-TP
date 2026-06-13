package com.programacion3.tp10.dto.usuario;

import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.model.enums.Rol;

public record UsuarioDto(
        Long id,
        String nombre,
        String apellido,
        String email,
        String celular,
        Rol rol) {
    public static UsuarioDto toDto(Usuario usuario) {
        return new UsuarioDto(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.getCelular(),
                usuario.getRol());
    }
}
