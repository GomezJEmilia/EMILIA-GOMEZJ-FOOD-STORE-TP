package com.programacion3.tp10.controller;

import com.programacion3.tp10.dto.pedido.PedidoCheckoutCreate;
import com.programacion3.tp10.dto.pedido.PedidoCheckoutItemCreate;
import com.programacion3.tp10.dto.pedido.PedidoCreate;
import com.programacion3.tp10.dto.pedido.PedidoEdit;
import com.programacion3.tp10.model.entities.Categoria;
import com.programacion3.tp10.model.entities.Pedido;
import com.programacion3.tp10.model.entities.Producto;
import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.model.enums.Estado;
import com.programacion3.tp10.model.enums.FormaPago;
import com.programacion3.tp10.model.enums.Rol;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PedidoControllerIntegrationTest extends IntegrationTestSupport {

    @Test
    void checkoutExitosoRetorna201CalculaTotalDetallesYDescuentaStock()
            throws Exception {

        Usuario usuario = guardarUsuario("cliente@test.com");
        Categoria categoria = guardarCategoria("Comidas");
        Producto hamburguesa =
                guardarProducto("Hamburguesa", 1000.0, 5, true, categoria);
        Producto bebida =
                guardarProducto("Bebida", 500.0, 3, true, categoria);
        PedidoCheckoutCreate request =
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

        mockMvc.perform(post("/pedidos/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.formaPago").value("EFECTIVO"))
                .andExpect(jsonPath("$.total").value(2500.0))
                .andExpect(jsonPath("$.detallesDto", hasSize(2)));

        Producto hamburguesaActualizada =
                productoRepository.findById(hamburguesa.getId()).orElseThrow();
        Producto bebidaActualizada =
                productoRepository.findById(bebida.getId()).orElseThrow();

        org.assertj.core.api.Assertions.assertThat(hamburguesaActualizada.getStock())
                .isEqualTo(3);
        org.assertj.core.api.Assertions.assertThat(bebidaActualizada.getStock())
                .isEqualTo(2);
    }

    @Test
    void checkoutConCarritoVacioRetorna400() throws Exception {
        Usuario usuario = guardarUsuario("cliente@test.com");
        PedidoCheckoutCreate request =
                new PedidoCheckoutCreate(
                        usuario.getId(),
                        FormaPago.EFECTIVO,
                        List.of());

        mockMvc.perform(post("/pedidos/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void checkoutConProductoNoDisponibleRetorna400YNoDescuentaStock()
            throws Exception {

        Usuario usuario = guardarUsuario("cliente@test.com");
        Categoria categoria = guardarCategoria("Comidas");
        Producto producto =
                guardarProducto("Hamburguesa", 1000.0, 5, false, categoria);
        PedidoCheckoutCreate request =
                new PedidoCheckoutCreate(
                        usuario.getId(),
                        FormaPago.EFECTIVO,
                        List.of(new PedidoCheckoutItemCreate(producto.getId(), 1)));

        mockMvc.perform(post("/pedidos/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value(containsString("Hamburguesa")));

        Producto actualizado =
                productoRepository.findById(producto.getId()).orElseThrow();

        org.assertj.core.api.Assertions.assertThat(actualizado.getStock())
                .isEqualTo(5);
    }

    @Test
    void checkoutConStockInsuficienteRetorna400YRevierteDescuentoParcial()
            throws Exception {

        Usuario usuario = guardarUsuario("cliente@test.com");
        Categoria categoria = guardarCategoria("Comidas");
        Producto primero =
                guardarProducto("Hamburguesa", 1000.0, 10, true, categoria);
        Producto segundo =
                guardarProducto("Bebida", 500.0, 1, true, categoria);
        PedidoCheckoutCreate request =
                new PedidoCheckoutCreate(
                        usuario.getId(),
                        FormaPago.EFECTIVO,
                        List.of(
                                new PedidoCheckoutItemCreate(primero.getId(), 2),
                                new PedidoCheckoutItemCreate(segundo.getId(), 2)));

        mockMvc.perform(post("/pedidos/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Stock insuficiente para el producto: Bebida"));

        Producto primeroActualizado =
                productoRepository.findById(primero.getId()).orElseThrow();
        Producto segundoActualizado =
                productoRepository.findById(segundo.getId()).orElseThrow();

        org.assertj.core.api.Assertions.assertThat(primeroActualizado.getStock())
                .isEqualTo(10);
        org.assertj.core.api.Assertions.assertThat(segundoActualizado.getStock())
                .isEqualTo(1);
    }

    @Test
    void listarPedidosPorUsuarioRetornaSoloPedidosDelUsuario() throws Exception {
        Usuario usuario = guardarUsuario("cliente@test.com");
        Usuario otroUsuario = guardarUsuario("otro@test.com");
        pedidoRepository.save(pedido(usuario, Estado.PENDIENTE));
        pedidoRepository.save(pedido(otroUsuario, Estado.CONFIRMADO));

        mockMvc.perform(get("/pedidos/usuario/{usuarioId}", usuario.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].usuarioDto.email")
                        .value("cliente@test.com"));
    }

    @Test
    void crearPedidoSimpleRetorna201() throws Exception {
        Usuario usuario = guardarUsuario("cliente@test.com");
        PedidoCreate request =
                new PedidoCreate(
                        Estado.PENDIENTE,
                        FormaPago.EFECTIVO,
                        usuario.getId());

        mockMvc.perform(post("/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.total").value(0.0));
    }

    @Test
    void buscarPedidoPorIdRetorna200() throws Exception {
        Usuario usuario = guardarUsuario("cliente@test.com");
        Pedido pedido = pedidoRepository.save(pedido(usuario, Estado.PENDIENTE));

        mockMvc.perform(get("/pedidos/{id}", pedido.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
    }

    @Test
    void actualizarEstadoPedidoRetorna200() throws Exception {
        Usuario usuario = guardarUsuario("cliente@test.com");
        Pedido pedido = pedidoRepository.save(pedido(usuario, Estado.PENDIENTE));
        PedidoEdit request =
                new PedidoEdit(Estado.CONFIRMADO, FormaPago.TARJETA);

        mockMvc.perform(put("/pedidos/{id}", pedido.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONFIRMADO"))
                .andExpect(jsonPath("$.formaPago").value("TARJETA"));
    }

    @Test
    void eliminarPedidoRetorna204YNoApareceEnListado() throws Exception {
        Usuario usuario = guardarUsuario("cliente@test.com");
        Pedido pedido = pedidoRepository.save(pedido(usuario, Estado.PENDIENTE));

        mockMvc.perform(delete("/pedidos/{id}", pedido.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    private Categoria guardarCategoria(String nombre) {
        return categoriaRepository.save(
                Categoria.builder()
                        .nombre(nombre)
                        .descripcion(nombre)
                        .eliminado(false)
                        .build());
    }

    private Usuario guardarUsuario(String email) {
        return usuarioRepository.save(
                Usuario.builder()
                        .nombre("Cliente")
                        .apellido("FoodStore")
                        .email(email)
                        .celular("1111111111")
                        .contrasenia("hash")
                        .rol(Rol.USUARIO)
                        .eliminado(false)
                        .build());
    }

    private Producto guardarProducto(
            String nombre,
            Double precio,
            int stock,
            Boolean disponible,
            Categoria categoria) {

        return productoRepository.save(
                Producto.builder()
                        .nombre(nombre)
                        .precio(precio)
                        .descripcion(nombre)
                        .stock(stock)
                        .imagen(nombre + ".jpg")
                        .disponible(disponible)
                        .categoria(categoria)
                        .eliminado(false)
                        .build());
    }

    private Pedido pedido(Usuario usuario, Estado estado) {
        return Pedido.builder()
                .fecha(LocalDate.now())
                .estado(estado)
                .formaPago(FormaPago.EFECTIVO)
                .usuario(usuario)
                .total(0.0)
                .eliminado(false)
                .build();
    }
}
