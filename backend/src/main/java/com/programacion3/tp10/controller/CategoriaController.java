package com.programacion3.tp10.controller;
import com.programacion3.tp10.dto.categoria.CategoriaCreate;
import com.programacion3.tp10.dto.categoria.CategoriaDto;
import com.programacion3.tp10.dto.categoria.CategoriaEdit;
import com.programacion3.tp10.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
@RequiredArgsConstructor

@Tag(
        name = "Categorías",
        description = "Operaciones relacionadas con la gestión de categorías"
)
public class CategoriaController {

    private final CategoriaService categoriaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear categoría",
            description = "Crea una nueva categoría en el sistema"
    )
    public CategoriaDto crear(
            @RequestBody
            @Valid
            CategoriaCreate dto) {

        return categoriaService.crear(dto);
    }

    @GetMapping
    @Operation(
            summary = "Actualizar categoría",
            description = "Modifica los datos de una categoría existente"
    )
    public List<CategoriaDto> listar() {

        return categoriaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar categoría por ID",
            description = "Obtiene una categoría activa a partir de su ID"
    )
    public CategoriaDto buscarPorId(
            @PathVariable Long id) {

        return categoriaService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar categoría",
            description = "Modifica los datos de una categoría existente"
    )
    public CategoriaDto actualizar(
            @PathVariable Long id,
            @RequestBody CategoriaEdit dto) {

        return categoriaService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Eliminar categoría",
            description = "Realiza una baja lógica de la categoría"
    )
    public void eliminar(
            @PathVariable Long id) {

        categoriaService.eliminar(id);
    }
}
