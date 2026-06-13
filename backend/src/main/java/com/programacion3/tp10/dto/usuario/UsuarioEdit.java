package com.programacion3.tp10.dto.usuario;

import com.programacion3.tp10.model.entities.Usuario;

public record UsuarioEdit(
        String nombre,
        String apellido,
        String celular) {

    public void applyTo(Usuario usuario) {
        if (nombre != null) {
            usuario.setNombre(nombre);
        }
        if (apellido != null) {
            usuario.setApellido(apellido);
        }
        if (celular != null) {
            usuario.setCelular(celular);
        }
    }
}
