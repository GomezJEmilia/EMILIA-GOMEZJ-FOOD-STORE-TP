package com.programacion3.tp10.service;

import com.programacion3.tp10.dto.pedido.PedidoCheckoutCreate;
import com.programacion3.tp10.dto.pedido.PedidoCheckoutItemCreate;
import com.programacion3.tp10.model.entities.Categoria;
import com.programacion3.tp10.model.entities.Producto;
import com.programacion3.tp10.model.entities.Pedido;
import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.model.enums.Estado;
import com.programacion3.tp10.model.enums.FormaPago;
import com.programacion3.tp10.model.enums.Rol;
import com.programacion3.tp10.repository.ProductoRepository;
import com.programacion3.tp10.repository.PedidoRepository;
import com.programacion3.tp10.repository.UsuarioRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void checkoutExitosoCreaPedidoConDetallesTotalYDescuentaStock() {
        Usuario usuario = usuario();
        Producto hamburguesa =
                producto(10L, "Hamburguesa", 1000.0, 5, true);
        Producto bebida =
                producto(11L, "Bebida", 500.0, 3, true);
        PedidoCheckoutCreate dto =
                new PedidoCheckoutCreate(
                        usuario.getId(),
                        FormaPago.EFECTIVO,
                        List.of(
                                new PedidoCheckoutItemCreate(
                                        hamburguesa.getId(),
                                        2),
                                new PedidoCheckoutItemCreate(
                                        bebida.getId(),
                                        1)));

        when(usuarioRepository.findByIdAndEliminadoFalse(usuario.getId()))
                .thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdAndEliminadoFalse(hamburguesa.getId()))
                .thenReturn(Optional.of(hamburguesa));
        when(productoRepository.findByIdAndEliminadoFalse(bebida.getId()))
                .thenReturn(Optional.of(bebida));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(invocation -> {
                    Pedido pedido = invocation.getArgument(0);
                    pedido.setId(1L);
                    return pedido;
                });

        var resultado = pedidoService.checkout(dto);

        assertThat(resultado.estado()).isEqualTo(Estado.PENDIENTE);
        assertThat(resultado.formaPago()).isEqualTo(FormaPago.EFECTIVO);
        assertThat(resultado.total()).isEqualTo(2500.0);
        assertThat(resultado.detallesDto()).hasSize(2);
        assertThat(hamburguesa.getStock()).isEqualTo(3);
        assertThat(bebida.getStock()).isEqualTo(2);
        verify(pedidoRepository).save(any(Pedido.class));
    }

    @Test
    void checkoutConProductoRepetidoAgrupaCantidadEnUnDetalle() {
        Usuario usuario = usuario();
        Producto producto =
                producto(10L, "Hamburguesa", 1000.0, 5, true);
        PedidoCheckoutCreate dto =
                new PedidoCheckoutCreate(
                        usuario.getId(),
                        FormaPago.EFECTIVO,
                        List.of(
                                new PedidoCheckoutItemCreate(producto.getId(), 1),
                                new PedidoCheckoutItemCreate(producto.getId(), 2)));

        when(usuarioRepository.findByIdAndEliminadoFalse(usuario.getId()))
                .thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdAndEliminadoFalse(producto.getId()))
                .thenReturn(Optional.of(producto));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var resultado = pedidoService.checkout(dto);

        assertThat(resultado.detallesDto()).hasSize(1);
        assertThat(resultado.detallesDto().iterator().next().cantidad())
                .isEqualTo(3);
        assertThat(resultado.total()).isEqualTo(3000.0);
        assertThat(producto.getStock()).isEqualTo(2);
    }

    @Test
    void checkoutConCarritoVacioLanzaErrorSinGuardarPedido() {
        PedidoCheckoutCreate dto =
                new PedidoCheckoutCreate(
                        1L,
                        FormaPago.EFECTIVO,
                        List.of());

        assertThatThrownBy(() -> pedidoService.checkout(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("carrito");
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void checkoutConProductoNoDisponibleLanzaError() {
        Usuario usuario = usuario();
        Producto producto =
                producto(10L, "Hamburguesa", 1000.0, 5, false);
        PedidoCheckoutCreate dto =
                new PedidoCheckoutCreate(
                        usuario.getId(),
                        FormaPago.EFECTIVO,
                        List.of(new PedidoCheckoutItemCreate(producto.getId(), 1)));

        when(usuarioRepository.findByIdAndEliminadoFalse(usuario.getId()))
                .thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdAndEliminadoFalse(producto.getId()))
                .thenReturn(Optional.of(producto));

        assertThatThrownBy(() -> pedidoService.checkout(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no est");
        assertThat(producto.getStock()).isEqualTo(5);
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void checkoutConStockInsuficienteLanzaError() {
        Usuario usuario = usuario();
        Producto producto =
                producto(10L, "Hamburguesa", 1000.0, 1, true);
        PedidoCheckoutCreate dto =
                new PedidoCheckoutCreate(
                        usuario.getId(),
                        FormaPago.EFECTIVO,
                        List.of(new PedidoCheckoutItemCreate(producto.getId(), 2)));

        when(usuarioRepository.findByIdAndEliminadoFalse(usuario.getId()))
                .thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdAndEliminadoFalse(producto.getId()))
                .thenReturn(Optional.of(producto));

        assertThatThrownBy(() -> pedidoService.checkout(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Stock insuficiente");
        assertThat(producto.getStock()).isEqualTo(1);
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void checkoutDejaProductoNoDisponibleCuandoStockQuedaCero() {
        Usuario usuario = usuario();
        Producto producto =
                producto(10L, "Hamburguesa", 1000.0, 2, true);
        PedidoCheckoutCreate dto =
                new PedidoCheckoutCreate(
                        usuario.getId(),
                        FormaPago.EFECTIVO,
                        List.of(new PedidoCheckoutItemCreate(producto.getId(), 2)));

        when(usuarioRepository.findByIdAndEliminadoFalse(usuario.getId()))
                .thenReturn(Optional.of(usuario));
        when(productoRepository.findByIdAndEliminadoFalse(producto.getId()))
                .thenReturn(Optional.of(producto));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        pedidoService.checkout(dto);

        assertThat(producto.getStock()).isZero();
        assertThat(producto.getDisponible()).isFalse();
    }

    @Test
    void pedidoPermiteCalcularCantidadTotalYEliminarDetalle() {
        Pedido pedido = Pedido.builder().build();
        Producto producto =
                producto(10L, "Hamburguesa", 1000.0, 5, true);

        pedido.addDetallePedido(2, producto);

        assertThat(pedido.cantidadTotalItems()).isEqualTo(2);

        pedido.deleteDetallePedidoByProducto(producto);

        assertThat(pedido.getDetalles()).isEmpty();
    }

    private Usuario usuario() {
        return Usuario.builder()
                .id(1L)
                .nombre("Cliente")
                .email("cliente@test.com")
                .rol(Rol.USUARIO)
                .eliminado(false)
                .build();
    }

    private Producto producto(
            Long id,
            String nombre,
            Double precio,
            int stock,
            Boolean disponible) {

        return Producto.builder()
                .id(id)
                .nombre(nombre)
                .precio(precio)
                .descripcion(nombre)
                .stock(stock)
                .disponible(disponible)
                .categoria(
                        Categoria.builder()
                                .id(1L)
                                .nombre("Categoria")
                                .build())
                .eliminado(false)
                .build();
    }
}
