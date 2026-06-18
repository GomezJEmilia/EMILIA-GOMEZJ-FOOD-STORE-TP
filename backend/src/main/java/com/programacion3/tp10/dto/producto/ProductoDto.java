package com.programacion3.tp10.dto.producto;

import com.programacion3.tp10.dto.categoria.CategoriaDto;
import com.programacion3.tp10.model.entities.Producto;

public record ProductoDto(
        Long id,
        String nombre,
        Double precio,
        String descripcion,
        int stock,
        String imagen,
        Boolean disponible,
        CategoriaDto categoriaDto) {

    public static ProductoDto toDto(Producto producto) {
        return new ProductoDto(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                producto.getDescripcion(),
                producto.getStock(),
                producto.getImagen(),
                producto.getDisponible(),
                producto.getCategoria() != null
                        ? CategoriaDto.toDto(producto.getCategoria())
                        : null);
    }

}
