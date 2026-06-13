package com.programacion3.tp10.dto.usuario;

import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.model.enums.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioCreate(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        String apellido,

        @Email
        @NotBlank (message = "El email es obligatorio")
        String email,

        @NotBlank (message = "El celular es obligatorio")
        String celular,

        @NotBlank (message = "La contraseña es obligatorio")
        @Size(min = 6,  message = "Debe tener mínimo 6 caracteres")
        String contrasenia,

        @NotNull
        Rol rol
) {
    public Usuario toEntity() {
        return Usuario.builder().nombre(nombre)
                .apellido(apellido)
                .email(email).celular(celular)
                .contrasenia(contrasenia)
                .rol(rol).build();
    }
}
