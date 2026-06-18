package com.programacion3.tp10.service;

import com.programacion3.tp10.dto.producto.ProductoCreate;
import com.programacion3.tp10.dto.producto.ProductoDto;
import com.programacion3.tp10.dto.producto.ProductoEdit;
import com.programacion3.tp10.model.entities.Categoria;
import com.programacion3.tp10.model.entities.Producto;
import com.programacion3.tp10.repository.CategoriaRepository;
import com.programacion3.tp10.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    private boolean resolverDisponible(Integer stock, Boolean disponible) {

        if (stock != null && stock <= 0) {

            return false;
        }

        return disponible != null ? disponible : stock != null && stock > 0;
    }

    public ProductoDto crear(ProductoCreate dto) {

        if (productoRepository
                .existsByNombreIgnoreCaseAndEliminadoFalse(dto.nombre())) {

            throw new IllegalArgumentException(
                    "Ya existe un producto activo con ese nombre"
            );
        }

        Categoria categoria =
                categoriaRepository
                        .findByIdAndEliminadoFalse(dto.categoriaId())
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Categoría no encontrada"
                                ));

        Producto productoEliminado =
                productoRepository
                        .findByNombreIgnoreCaseAndEliminadoTrue(dto.nombre())
                        .orElse(null);

        if (productoEliminado != null) {

            productoEliminado.setNombre(dto.nombre());
            productoEliminado.setPrecio(dto.precio());
            productoEliminado.setDescripcion(dto.descripcion());
            productoEliminado.setStock(dto.stock());
            productoEliminado.setImagen(dto.imagen());
            productoEliminado.setCategoria(categoria);
            productoEliminado.setDisponible(
                    resolverDisponible(dto.stock(), dto.disponible())
            );
            productoEliminado.setEliminado(false);

            productoEliminado =
                    productoRepository.save(productoEliminado);

            return ProductoDto.toDto(productoEliminado);
        }

        Producto producto = dto.toEntity(categoria);

        producto.setDisponible(
                resolverDisponible(dto.stock(), dto.disponible())
        );

        producto = productoRepository.save(producto);

        return ProductoDto.toDto(producto);
    }

    public ProductoDto buscarPorId(Long id) {

        Producto producto =
                productoRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Producto no encontrado"
                                ));

        return ProductoDto.toDto(producto);
    }

    public List<ProductoDto> listar() {

        return productoRepository
                .findByEliminadoFalse()
                .stream()
                .map(ProductoDto::toDto)
                .toList();
    }

    public ProductoDto actualizar(
            Long id,
            ProductoEdit dto) {

        Producto producto =
                productoRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Producto no encontrado"
                                ));

        if (dto.nombre() != null
                && !dto.nombre().equalsIgnoreCase(producto.getNombre())
                && productoRepository.existsByNombreIgnoreCase(dto.nombre())) {

            throw new IllegalArgumentException(
                    "Ya existe un producto con ese nombre"
            );
        }

        Categoria categoria = producto.getCategoria();

        if (dto.categoriaId() != null) {

            categoria =
                    categoriaRepository
                            .findByIdAndEliminadoFalse(dto.categoriaId())
                            .orElseThrow(() ->
                                    new EntityNotFoundException(
                                            "Categoría no encontrada"
                                    ));
        }

        dto.applyTo(producto, categoria);

        if (producto.getStock() <= 0) {

            producto.setDisponible(false);
        }

        producto = productoRepository.save(producto);

        return ProductoDto.toDto(producto);
    }

    public void eliminar(Long id) {

        Producto producto =
                productoRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Producto no encontrado"
                                ));

        producto.setEliminado(true);

        productoRepository.save(producto);
    }

    public List<ProductoDto> buscarPorCategoria(Long categoriaId) {

        return productoRepository
                .findByCategoriaIdAndEliminadoFalse(categoriaId)
                .stream()
                .map(ProductoDto::toDto)
                .toList();
    }
}
