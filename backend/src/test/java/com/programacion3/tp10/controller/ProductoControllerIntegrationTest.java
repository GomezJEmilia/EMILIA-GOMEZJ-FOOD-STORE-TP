package com.programacion3.tp10.controller;

import com.programacion3.tp10.dto.producto.ProductoCreate;
import com.programacion3.tp10.dto.producto.ProductoEdit;
import com.programacion3.tp10.model.entities.Categoria;
import com.programacion3.tp10.model.entities.Producto;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductoControllerIntegrationTest extends IntegrationTestSupport {

    @Test
    void crearProductoValidoRetorna201YRespetaDisponibleFalse() throws Exception {
        Categoria categoria = guardarCategoria("Hamburguesas");
        ProductoCreate request =
                new ProductoCreate(
                        "Hamburguesa Clasica",
                        5000.0,
                        "Completa",
                        10,
                        "hamburguesa.jpg",
                        false,
                        categoria.getId());

        mockMvc.perform(post("/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value("Hamburguesa Clasica"))
                .andExpect(jsonPath("$.stock").value(10))
                .andExpect(jsonPath("$.disponible").value(false));
    }

    @Test
    void crearProductoInvalidoRetorna400() throws Exception {
        Categoria categoria = guardarCategoria("Pizzas");
        ProductoCreate request =
                new ProductoCreate(
                        "",
                        -1.0,
                        "Invalido",
                        -5,
                        "pizza.jpg",
                        true,
                        categoria.getId());

        mockMvc.perform(post("/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void crearProductoConCategoriaInexistenteRetorna404() throws Exception {
        ProductoCreate request =
                new ProductoCreate(
                        "Pizza",
                        4500.0,
                        "Muzzarella",
                        5,
                        "pizza.jpg",
                        true,
                        999L);

        mockMvc.perform(post("/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void actualizarProductoConStockCeroRetornaNoDisponible() throws Exception {
        Categoria categoria = guardarCategoria("Bebidas");
        Producto producto =
                guardarProducto(
                        "Jugo",
                        1800.0,
                        5,
                        true,
                        categoria);
        ProductoEdit request =
                new ProductoEdit(
                        null,
                        null,
                        null,
                        0,
                        null,
                        true,
                        null);

        mockMvc.perform(put("/productos/{id}", producto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(0))
                .andExpect(jsonPath("$.disponible").value(false));
    }

    @Test
    void buscarProductosPorCategoriaRetornaSoloCategoriaSolicitada() throws Exception {
        Categoria bebidas = guardarCategoria("Bebidas");
        Categoria postres = guardarCategoria("Postres");
        guardarProducto("Jugo", 1800.0, 5, true, bebidas);
        guardarProducto("Helado", 3000.0, 4, true, postres);

        mockMvc.perform(get("/productos/categoria/{categoriaId}", bebidas.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Jugo"));
    }

    @Test
    void buscarProductoPorIdRetorna200() throws Exception {
        Categoria categoria = guardarCategoria("Bebidas");
        Producto producto =
                guardarProducto("Jugo", 1800.0, 5, true, categoria);

        mockMvc.perform(get("/productos/{id}", producto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Jugo"));
    }

    @Test
    void eliminarProductoRetorna204YNoApareceEnListado() throws Exception {
        Categoria categoria = guardarCategoria("Postres");
        Producto producto =
                guardarProducto("Helado", 3000.0, 4, true, categoria);

        mockMvc.perform(delete("/productos/{id}", producto.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/productos"))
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
}
