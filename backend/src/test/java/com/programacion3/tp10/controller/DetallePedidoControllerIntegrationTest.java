package com.programacion3.tp10.controller;

import com.programacion3.tp10.dto.detallePedido.DetallePedidoCreate;
import com.programacion3.tp10.model.entities.Categoria;
import com.programacion3.tp10.model.entities.DetallePedido;
import com.programacion3.tp10.model.entities.Pedido;
import com.programacion3.tp10.model.entities.Producto;
import com.programacion3.tp10.model.entities.Usuario;
import com.programacion3.tp10.model.enums.Estado;
import com.programacion3.tp10.model.enums.FormaPago;
import com.programacion3.tp10.model.enums.Rol;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DetallePedidoControllerIntegrationTest extends IntegrationTestSupport {

    @Test
    void crearDetalleRetorna201YActualizaTotalDelPedido() throws Exception {
        Pedido pedido = guardarPedido();
        Producto producto = guardarProducto("Pizza", 2000.0);
        DetallePedidoCreate request =
                new DetallePedidoCreate(
                        2,
                        pedido.getId(),
                        producto.getId());

        mockMvc.perform(post("/detalles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cantidad").value(2))
                .andExpect(jsonPath("$.subtotal").value(4000.0));

        Pedido actualizado =
                pedidoRepository.findById(pedido.getId()).orElseThrow();

        org.assertj.core.api.Assertions.assertThat(actualizado.getTotal())
                .isEqualTo(4000.0);
    }

    @Test
    void listarDetallesRetornaSoloActivosYEliminarRetorna204() throws Exception {
        Pedido pedido = guardarPedido();
        Producto producto = guardarProducto("Pizza", 2000.0);
        pedido.addDetallePedido(1, producto);
        pedido.calcularTotal();
        pedidoRepository.save(pedido);
        DetallePedido detalle =
                detallePedidoRepository.findAll().get(0);

        mockMvc.perform(get("/detalles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(delete("/detalles/{id}", detalle.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/detalles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void buscarDetallePorIdRetorna200() throws Exception {
        Pedido pedido = guardarPedido();
        Producto producto = guardarProducto("Pizza", 2000.0);
        pedido.addDetallePedido(1, producto);
        pedido.calcularTotal();
        pedidoRepository.save(pedido);
        DetallePedido detalle =
                detallePedidoRepository.findAll().get(0);

        mockMvc.perform(get("/detalles/{id}", detalle.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidad").value(1));
    }

    private Pedido guardarPedido() {
        Usuario usuario =
                usuarioRepository.save(
                        Usuario.builder()
                                .nombre("Cliente")
                                .apellido("FoodStore")
                                .email("cliente@test.com")
                                .celular("1111111111")
                                .contrasenia("hash")
                                .rol(Rol.USUARIO)
                                .eliminado(false)
                                .build());

        return pedidoRepository.save(
                Pedido.builder()
                        .fecha(LocalDate.now())
                        .estado(Estado.PENDIENTE)
                        .formaPago(FormaPago.EFECTIVO)
                        .usuario(usuario)
                        .total(0.0)
                        .eliminado(false)
                        .build());
    }

    private Producto guardarProducto(
            String nombre,
            Double precio) {

        Categoria categoria =
                categoriaRepository.save(
                        Categoria.builder()
                                .nombre("Comidas")
                                .descripcion("Comidas")
                                .eliminado(false)
                                .build());

        return productoRepository.save(
                Producto.builder()
                        .nombre(nombre)
                        .precio(precio)
                        .descripcion(nombre)
                        .stock(10)
                        .imagen(nombre + ".jpg")
                        .disponible(true)
                        .categoria(categoria)
                        .eliminado(false)
                        .build());
    }
}
