package com.programacion3.tp10.controller;

import com.programacion3.tp10.dto.categoria.CategoriaCreate;
import com.programacion3.tp10.dto.categoria.CategoriaEdit;
import com.programacion3.tp10.model.entities.Categoria;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CategoriaControllerIntegrationTest extends IntegrationTestSupport {

    @Test
    void crearCategoriaValidaRetorna201() throws Exception {
        CategoriaCreate request =
                new CategoriaCreate("Pizzas", "Pizzas artesanales");

        mockMvc.perform(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value("Pizzas"))
                .andExpect(jsonPath("$.descripcion").value("Pizzas artesanales"));
    }

    @Test
    void crearCategoriaInvalidaRetorna400() throws Exception {
        CategoriaCreate request =
                new CategoriaCreate("", "Sin nombre");

        mockMvc.perform(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void listarCategoriasRetornaSoloActivas() throws Exception {
        categoriaRepository.save(
                Categoria.builder()
                        .nombre("Activa")
                        .descripcion("Visible")
                        .eliminado(false)
                        .build());
        categoriaRepository.save(
                Categoria.builder()
                        .nombre("Eliminada")
                        .descripcion("Oculta")
                        .eliminado(true)
                        .build());

        mockMvc.perform(get("/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Activa"));
    }

    @Test
    void buscarCategoriaInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/categorias/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void buscarCategoriaExistenteRetorna200() throws Exception {
        Categoria categoria =
                categoriaRepository.save(
                        Categoria.builder()
                                .nombre("Bebidas")
                                .descripcion("Frias")
                                .eliminado(false)
                                .build());

        mockMvc.perform(get("/categorias/{id}", categoria.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Bebidas"));
    }

    @Test
    void actualizarCategoriaRetorna200() throws Exception {
        Categoria categoria =
                categoriaRepository.save(
                        Categoria.builder()
                                .nombre("Bebidas")
                                .descripcion("Vieja")
                                .eliminado(false)
                                .build());
        CategoriaEdit request =
                new CategoriaEdit("Bebidas frias", "Nueva");

        mockMvc.perform(put("/categorias/{id}", categoria.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Bebidas frias"))
                .andExpect(jsonPath("$.descripcion").value("Nueva"));
    }

    @Test
    void eliminarCategoriaRetorna204YNoApareceEnListado() throws Exception {
        Categoria categoria =
                categoriaRepository.save(
                        Categoria.builder()
                                .nombre("Postres")
                                .descripcion("Dulces")
                                .eliminado(false)
                                .build());

        mockMvc.perform(delete("/categorias/{id}", categoria.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
