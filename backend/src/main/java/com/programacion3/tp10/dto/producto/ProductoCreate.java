package com.programacion3.tp10.dto.producto;

import com.programacion3.tp10.model.entities.Categoria;
import com.programacion3.tp10.model.entities.Producto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductoCreate(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "Máximo 50 caracteres")
        String nombre,

        @Positive(message = "El precio debe ser mayor a cero")
        Double precio,

        @Size(max = 255, message = "Máximo 255 caracteres")
        String descripcion,

        @PositiveOrZero(message = "El stock no puede ser negativo")
        Integer stock,

        String imagen,

        Boolean disponible,

        Long categoriaId) {

    public Producto toEntity(Categoria categoria) {
        return Producto.builder()
                .nombre(nombre)
                .precio(precio)
                .descripcion(descripcion)
                .stock(stock)
                .imagen(imagen)
                .categoria(categoria)
                .build();
    }
}
