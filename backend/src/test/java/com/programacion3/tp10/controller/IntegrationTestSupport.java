package com.programacion3.tp10.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.programacion3.tp10.repository.CategoriaRepository;
import com.programacion3.tp10.repository.DetallePedidoRepository;
import com.programacion3.tp10.repository.PedidoRepository;
import com.programacion3.tp10.repository.ProductoRepository;
import com.programacion3.tp10.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class IntegrationTestSupport {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected CategoriaRepository categoriaRepository;

    @Autowired
    protected ProductoRepository productoRepository;

    @Autowired
    protected UsuarioRepository usuarioRepository;

    @Autowired
    protected PedidoRepository pedidoRepository;

    @Autowired
    protected DetallePedidoRepository detallePedidoRepository;

    @BeforeEach
    void limpiarBase() {
        detallePedidoRepository.deleteAll();
        pedidoRepository.deleteAll();
        productoRepository.deleteAll();
        categoriaRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    protected String json(Object value) throws JsonProcessingException {
        return objectMapper.writeValueAsString(value);
    }
}
