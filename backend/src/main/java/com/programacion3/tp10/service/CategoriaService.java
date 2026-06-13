package com.programacion3.tp10.service;

import com.programacion3.tp10.dto.categoria.CategoriaCreate;
import com.programacion3.tp10.dto.categoria.CategoriaDto;
import com.programacion3.tp10.dto.categoria.CategoriaEdit;
import com.programacion3.tp10.model.entities.Categoria;
import com.programacion3.tp10.repository.CategoriaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaDto crear(CategoriaCreate dto) {

        if (categoriaRepository.existsByNombreIgnoreCase(dto.nombre())) {

            throw new IllegalArgumentException(
                    "Ya existe una categoría con ese nombre"
            );
        }

        Categoria categoria = dto.toEntity();

        categoria = categoriaRepository.save(categoria);

        return CategoriaDto.toDto(categoria);
    }

    public CategoriaDto buscarPorId(Long id) {

        Categoria categoria =
                categoriaRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Categoría no encontrada"
                                ));

        return CategoriaDto.toDto(categoria);
    }

    public List<CategoriaDto> listar() {

        return categoriaRepository
                .findByEliminadoFalse()
                .stream()
                .map(CategoriaDto::toDto)
                .toList();
    }

    public CategoriaDto actualizar(
            Long id,
            CategoriaEdit dto) {

        Categoria categoria =
                categoriaRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Categoría no encontrada"
                                ));

        if (dto.nombre() != null
                && !dto.nombre().equalsIgnoreCase(categoria.getNombre())
                && categoriaRepository.existsByNombreIgnoreCase(dto.nombre())) {

            throw new IllegalArgumentException(
                    "Ya existe una categoría con ese nombre"
            );
        }

        dto.applyTo(categoria);

        categoria = categoriaRepository.save(categoria);

        return CategoriaDto.toDto(categoria);
    }

    public void eliminar(Long id) {

        Categoria categoria =
                categoriaRepository
                        .findByIdAndEliminadoFalse(id)
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "Categoría no encontrada"
                                ));

        categoria.setEliminado(true);

        categoriaRepository.save(categoria);
    }
}