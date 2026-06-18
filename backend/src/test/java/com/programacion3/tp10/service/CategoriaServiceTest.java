package com.programacion3.tp10.service;

import com.programacion3.tp10.dto.categoria.CategoriaCreate;
import com.programacion3.tp10.dto.categoria.CategoriaEdit;
import com.programacion3.tp10.model.entities.Categoria;
import com.programacion3.tp10.repository.CategoriaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void crearCategoriaValidaGuardaNuevaCategoria() {
        CategoriaCreate dto =
                new CategoriaCreate("Pizzas", "Pizzas artesanales");

        when(categoriaRepository.existsByNombreIgnoreCaseAndEliminadoFalse("Pizzas"))
                .thenReturn(false);
        when(categoriaRepository.findByNombreIgnoreCaseAndEliminadoTrue("Pizzas"))
                .thenReturn(Optional.empty());
        when(categoriaRepository.save(any(Categoria.class)))
                .thenAnswer(invocation -> {
                    Categoria categoria = invocation.getArgument(0);
                    categoria.setId(1L);
                    return categoria;
                });

        var resultado = categoriaService.crear(dto);

        assertThat(resultado.id()).isEqualTo(1L);
        assertThat(resultado.nombre()).isEqualTo("Pizzas");
        assertThat(resultado.descripcion()).isEqualTo("Pizzas artesanales");
    }

    @Test
    void crearCategoriaDuplicadaActivaLanzaError() {
        CategoriaCreate dto =
                new CategoriaCreate("Pizzas", "Pizzas artesanales");

        when(categoriaRepository.existsByNombreIgnoreCaseAndEliminadoFalse("Pizzas"))
                .thenReturn(true);

        assertThatThrownBy(() -> categoriaService.crear(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Ya existe");
    }

    @Test
    void crearCategoriaConNombreEliminadoReactivaRegistroExistente() {
        Categoria eliminada =
                Categoria.builder()
                        .id(3L)
                        .nombre("Pizzas")
                        .descripcion("Vieja")
                        .eliminado(true)
                        .build();

        CategoriaCreate dto =
                new CategoriaCreate("Pizzas", "Nueva descripcion");

        when(categoriaRepository.existsByNombreIgnoreCaseAndEliminadoFalse("Pizzas"))
                .thenReturn(false);
        when(categoriaRepository.findByNombreIgnoreCaseAndEliminadoTrue("Pizzas"))
                .thenReturn(Optional.of(eliminada));
        when(categoriaRepository.save(eliminada))
                .thenReturn(eliminada);

        var resultado = categoriaService.crear(dto);

        assertThat(resultado.id()).isEqualTo(3L);
        assertThat(resultado.descripcion()).isEqualTo("Nueva descripcion");
        assertThat(eliminada.isEliminado()).isFalse();
        verify(categoriaRepository).save(eliminada);
    }

    @Test
    void listarDevuelveSoloCategoriasActivasSegunRepositorio() {
        Categoria categoria =
                Categoria.builder()
                        .id(1L)
                        .nombre("Bebidas")
                        .descripcion("Frias")
                        .eliminado(false)
                        .build();

        when(categoriaRepository.findByEliminadoFalse())
                .thenReturn(List.of(categoria));

        var resultado = categoriaService.listar();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).nombre()).isEqualTo("Bebidas");
    }

    @Test
    void buscarPorIdInexistenteLanzaNotFound() {
        when(categoriaRepository.findByIdAndEliminadoFalse(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoriaService.buscarPorId(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("no encontrada");
    }

    @Test
    void actualizarCategoriaModificaCampos() {
        Categoria categoria =
                Categoria.builder()
                        .id(1L)
                        .nombre("Bebidas")
                        .descripcion("Vieja")
                        .eliminado(false)
                        .build();
        CategoriaEdit dto =
                new CategoriaEdit("Bebidas frias", "Nueva");

        when(categoriaRepository.findByIdAndEliminadoFalse(1L))
                .thenReturn(Optional.of(categoria));
        when(categoriaRepository.existsByNombreIgnoreCase("Bebidas frias"))
                .thenReturn(false);
        when(categoriaRepository.save(categoria))
                .thenReturn(categoria);

        var resultado = categoriaService.actualizar(1L, dto);

        assertThat(resultado.nombre()).isEqualTo("Bebidas frias");
        assertThat(resultado.descripcion()).isEqualTo("Nueva");
    }

    @Test
    void eliminarMarcaCategoriaComoEliminada() {
        Categoria categoria =
                Categoria.builder()
                        .id(1L)
                        .nombre("Bebidas")
                        .eliminado(false)
                        .build();

        when(categoriaRepository.findByIdAndEliminadoFalse(1L))
                .thenReturn(Optional.of(categoria));

        categoriaService.eliminar(1L);

        assertThat(categoria.isEliminado()).isTrue();
        verify(categoriaRepository).save(categoria);
    }
}
