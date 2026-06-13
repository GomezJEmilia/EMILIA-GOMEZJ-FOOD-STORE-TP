package com.programacion3.tp10.dto.producto;

import com.programacion3.tp10.model.entities.Categoria;
import com.programacion3.tp10.model.entities.Producto;

public record ProductoEdit(
        String nombre,
        Double precio,
        String descripcion,
        Integer stock,
        String imagen,
        Boolean disponible,
        Long categoriaId
) {
    public void applyTo(Producto producto, Categoria categoria) {
        if (nombre != null) {
            producto.setNombre(nombre);
        }
        if (precio != null) {
            producto.setPrecio(precio);
        }
        if (descripcion != null) {
            producto.setDescripcion(descripcion);
        }
        if (stock != null) {
            producto.setStock(stock);
        }
        if (imagen != null) {
            producto.setImagen(imagen);
        }
        if (disponible != null) {
            producto.setDisponible(disponible);
        }
        if (categoria != null) {
            producto.setCategoria(categoria);
        }
    }
}
