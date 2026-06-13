package com.programacion3.tp10.dto.categoria;
import com.programacion3.tp10.model.entities.Categoria;

public record CategoriaEdit(
        String nombre,
        String descripcion
) {
    public void applyTo(Categoria categoria) {
        if (nombre != null) {
            categoria.setNombre(nombre);
        }
        if (descripcion != null) {
            categoria.setDescripcion(descripcion);
        }
    }
}
