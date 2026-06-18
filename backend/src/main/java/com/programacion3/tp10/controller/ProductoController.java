package com.programacion3.tp10.controller;

import com.programacion3.tp10.dto.producto.ProductoCreate;
import com.programacion3.tp10.dto.producto.ProductoDto;
import com.programacion3.tp10.dto.producto.ProductoEdit;
import com.programacion3.tp10.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productos")
@RequiredArgsConstructor
@Tag(
        name = "Productos",
        description = "Operaciones relacionadas con productos"
)
public class ProductoController {

    private final ProductoService productoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear producto",
            description = "Crea un nuevo producto asociado a una categoría"
    )
    public ProductoDto crear(
            @RequestBody @Valid ProductoCreate dto) {

        return productoService.crear(dto);
    }

    @GetMapping
    @Operation(
            summary = "Listar productos",
            description = "Obtiene todos los productos activos"
    )
    public List<ProductoDto> listar() {

        return productoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar producto por ID",
            description = "Obtiene un producto activo por su identificador"
    )
    public ProductoDto buscarPorId(
            @PathVariable Long id) {

        return productoService.buscarPorId(id);
    }

    @GetMapping("/categoria/{categoriaId}")
    @Operation(
            summary = "Buscar productos por categoría",
            description = "Obtiene todos los productos activos pertenecientes a una categoría"
    )
    public List<ProductoDto> buscarPorCategoria(
            @PathVariable Long categoriaId) {

        return productoService.buscarPorCategoria(categoriaId);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar producto",
            description = "Actualiza los datos de un producto"
    )
    public ProductoDto actualizar(
            @PathVariable Long id,
            @RequestBody ProductoEdit dto) {

        return productoService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Eliminar producto",
            description = "Realiza una baja lógica del producto"
    )
    public void eliminar(
            @PathVariable Long id) {

        productoService.eliminar(id);
    }
}
