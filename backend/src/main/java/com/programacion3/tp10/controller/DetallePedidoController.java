package com.programacion3.tp10.controller;

import com.programacion3.tp10.dto.detallePedido.DetallePedidoCreate;
import com.programacion3.tp10.dto.detallePedido.DetallePedidoDto;
import com.programacion3.tp10.service.DetallePedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/detalles")
@RequiredArgsConstructor
@Tag(
        name = "Detalles de Pedido",
        description = "Operaciones relacionadas con los detalles de un pedido"
)
public class DetallePedidoController {

    private final DetallePedidoService detallePedidoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear detalle",
            description = "Agrega un producto a un pedido"
    )
    public DetallePedidoDto crear(
            @RequestBody
            @Valid
            DetallePedidoCreate dto) {

        return detallePedidoService.crear(dto);
    }

    @GetMapping
    @Operation(
            summary = "Listar detalles",
            description = "Obtiene todos los detalles registrados"
    )
    public List<DetallePedidoDto> listar() {

        return detallePedidoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar detalle por ID",
            description = "Obtiene un detalle de pedido")
    public DetallePedidoDto buscarPorId(
            @PathVariable Long id) {

        return detallePedidoService.buscarPorId(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Eliminar detalle",
            description = "Elimina un detalle de pedido"
    )
    public void eliminar(
            @PathVariable Long id) {

        detallePedidoService.eliminar(id);
    }
}
