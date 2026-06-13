package com.programacion3.tp10.model.entities;


import java.util.HashSet;
import java.util.Set;

import com.programacion3.tp10.dto.usuario.UsuarioDto;
import com.programacion3.tp10.model.enums.Rol;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor

public class Usuario extends Base {
    private String nombre;
    private String apellido;

    @Column(nullable = false, unique = true)
    private String email;
    private String celular;
    private String contrasenia;
    @Enumerated(EnumType.STRING)
    private Rol rol;

    @Builder.Default
    @OneToMany(mappedBy = "usuario",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch =FetchType.LAZY)
    private Set<Pedido> pedidos = new HashSet<>();

    public void agregarPedidos(Pedido pedido) {
        pedidos.add(pedido);
        pedido.setUsuario(this);
    }
    @Override public String toString() {
        return "Usuario{" + "id=" + getId()
                + ", nombre='" + nombre + '\''
                + ", apellido='" + apellido + '\''
                + ", email='" + email + '\''
                + ", rol=" + rol
                + ", cantidadPedidos=" + pedidos.size() + '}';
    }
}