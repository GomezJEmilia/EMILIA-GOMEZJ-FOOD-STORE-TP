package com.programacion3.tp10.service;

import com.programacion3.tp10.dto.producto.ProductoCreate;
import com.programacion3.tp10.dto.producto.ProductoEdit;
import com.programacion3.tp10.model.entities.Categoria;
import com.programacion3.tp10.model.entities.Producto;
import com.programacion3.tp10.repository.CategoriaRepository;
import com.programacion3.tp10.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void crearProductoConStockPositivoYDisponibleFalseRespetaNoDisponible() {
        Categoria categoria = categoria();
        ProductoCreate dto =
                new ProductoCreate(
                        "Hamburguesa",
                        5000.0,
                        "Completa",
                        10,
                        "hamburguesa.jpg",
                        false,
                        categoria.getId());

        when(productoRepository.existsByNombreIgnoreCaseAndEliminadoFalse("Hamburguesa"))
                .thenReturn(false);
        when(categoriaRepository.findByIdAndEliminadoFalse(categoria.getId()))
                .thenReturn(Optional.of(categoria));
        when(productoRepository.findByNombreIgnoreCaseAndEliminadoTrue("Hamburguesa"))
                .thenReturn(Optional.empty());
        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(invocation -> {
                    Producto producto = invocation.getArgument(0);
                    producto.setId(1L);
                    return producto;
                });

        var resultado = productoService.crear(dto);

        assertThat(resultado.disponible()).isFalse();
        assertThat(resultado.stock()).isEqualTo(10);
    }

    @Test
    void crearProductoConStockCeroFuerzaNoDisponible() {
        Categoria categoria = categoria();
        ProductoCreate dto =
                new ProductoCreate(
                        "Agua",
                        900.0,
                        "Sin gas",
                        0,
                        "agua.jpg",
                        true,
                        categoria.getId());

        when(productoRepository.existsByNombreIgnoreCaseAndEliminadoFalse("Agua"))
                .thenReturn(false);
        when(categoriaRepository.findByIdAndEliminadoFalse(categoria.getId()))
                .thenReturn(Optional.of(categoria));
        when(productoRepository.findByNombreIgnoreCaseAndEliminadoTrue("Agua"))
                .thenReturn(Optional.empty());
        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var resultado = productoService.crear(dto);

        assertThat(resultado.disponible()).isFalse();
        assertThat(resultado.stock()).isZero();
    }

    @Test
    void crearProductoConCategoriaInexistenteLanzaNotFound() {
        ProductoCreate dto =
                new ProductoCreate(
                        "Pizza",
                        4500.0,
                        "Muzzarella",
                        5,
                        "pizza.jpg",
                        true,
                        99L);

        when(productoRepository.existsByNombreIgnoreCaseAndEliminadoFalse("Pizza"))
                .thenReturn(false);
        when(categoriaRepository.findByIdAndEliminadoFalse(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.crear(dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("no encontrada");
    }

    @Test
    void crearProductoEliminadoReactivaRegistroExistente() {
        Categoria categoria = categoria();
        Producto eliminado =
                Producto.builder()
                        .id(5L)
                        .nombre("Pizza")
                        .precio(1000.0)
                        .stock(0)
                        .disponible(false)
                        .eliminado(true)
                        .categoria(categoria)
                        .build();
        ProductoCreate dto =
                new ProductoCreate(
                        "Pizza",
                        4800.0,
                        "Nueva",
                        8,
                        "pizza.jpg",
                        true,
                        categoria.getId());

        when(productoRepository.existsByNombreIgnoreCaseAndEliminadoFalse("Pizza"))
                .thenReturn(false);
        when(categoriaRepository.findByIdAndEliminadoFalse(categoria.getId()))
                .thenReturn(Optional.of(categoria));
        when(productoRepository.findByNombreIgnoreCaseAndEliminadoTrue("Pizza"))
                .thenReturn(Optional.of(eliminado));
        when(productoRepository.save(eliminado))
                .thenReturn(eliminado);

        var resultado = productoService.crear(dto);

        assertThat(resultado.id()).isEqualTo(5L);
        assertThat(resultado.precio()).isEqualTo(4800.0);
        assertThat(resultado.disponible()).isTrue();
        assertThat(eliminado.isEliminado()).isFalse();
    }

    @Test
    void actualizarProductoConStockCeroFuerzaNoDisponible() {
        Categoria categoria = categoria();
        Producto producto =
                Producto.builder()
                        .id(1L)
                        .nombre("Jugo")
                        .precio(1800.0)
                        .stock(5)
                        .disponible(true)
                        .categoria(categoria)
                        .eliminado(false)
                        .build();
        ProductoEdit dto =
                new ProductoEdit(
                        null,
                        null,
                        null,
                        0,
                        null,
                        true,
                        null);

        when(productoRepository.findByIdAndEliminadoFalse(1L))
                .thenReturn(Optional.of(producto));
        when(productoRepository.save(producto))
                .thenReturn(producto);

        var resultado = productoService.actualizar(1L, dto);

        assertThat(resultado.stock()).isZero();
        assertThat(resultado.disponible()).isFalse();
    }

    @Test
    void eliminarMarcaProductoComoEliminado() {
        Producto producto =
                Producto.builder()
                        .id(1L)
                        .nombre("Helado")
                        .eliminado(false)
                        .build();

        when(productoRepository.findByIdAndEliminadoFalse(1L))
                .thenReturn(Optional.of(producto));

        productoService.eliminar(1L);

        assertThat(producto.isEliminado()).isTrue();
        verify(productoRepository).save(producto);
    }

    private Categoria categoria() {
        return Categoria.builder()
                .id(10L)
                .nombre("Comidas")
                .eliminado(false)
                .build();
    }
}
