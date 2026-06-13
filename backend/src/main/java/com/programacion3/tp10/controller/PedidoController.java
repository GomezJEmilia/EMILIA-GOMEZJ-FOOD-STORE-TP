package com.programacion3.tp10.controller;

import com.programacion3.tp10.dto.pedido.PedidoCreate;
import com.programacion3.tp10.dto.pedido.PedidoDto;
import com.programacion3.tp10.dto.pedido.PedidoEdit;
import com.programacion3.tp10.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
@Tag(
        name = "Pedidos",
        description = "Operaciones relacionadas con pedidos"
)
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    @Operation(
            summary = "Crear pedido",
            description = "Genera un nuevo pedido para un usuario"
    )
    public PedidoDto crear(
            @RequestBody
            @Valid
            PedidoCreate dto) {

        return pedidoService.crear(dto);
    }

    @GetMapping
    @Operation(
            summary = "Listar pedidos",
            description = "Obtiene todos los pedidos activos"
    )
    public List<PedidoDto> listar() {

        return pedidoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar pedido por ID",
            description = "Obtiene un pedido activo"
    )
    public PedidoDto buscarPorId(
            @PathVariable Long id) {

        return pedidoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar pedido",
            description = "Modifica estado y forma de pago"
    )
    public PedidoDto actualizar(
            @PathVariable Long id,
            @RequestBody PedidoEdit dto) {

        return pedidoService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar pedido",
            description = "Realiza una baja lógica del pedido"
    )
    public void eliminar(
            @PathVariable Long id) {

        pedidoService.eliminar(id);
    }
}