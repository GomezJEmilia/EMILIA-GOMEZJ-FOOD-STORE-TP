package com.programacion3.tp10.controller;

import com.programacion3.tp10.dto.pedido.PedidoCheckoutCreate;
import com.programacion3.tp10.dto.pedido.PedidoCreate;
import com.programacion3.tp10.dto.pedido.PedidoDto;
import com.programacion3.tp10.dto.pedido.PedidoEdit;
import com.programacion3.tp10.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
    @ResponseStatus(HttpStatus.CREATED)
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

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear checkout",
            description = "Genera un pedido completo con sus detalles"
    )
    public PedidoDto checkout(
            @RequestBody
            @Valid
            PedidoCheckoutCreate dto) {

        return pedidoService.checkout(dto);
    }

    @GetMapping
    @Operation(
            summary = "Listar pedidos",
            description = "Obtiene todos los pedidos activos"
    )
    public List<PedidoDto> listar() {

        return pedidoService.listar();
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            summary = "Listar pedidos por usuario",
            description = "Obtiene todos los pedidos activos asociados a un usuario"
    )
    public List<PedidoDto> listarPorUsuario(
            @PathVariable Long usuarioId) {

        return pedidoService.listarPorUsuario(usuarioId);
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
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Eliminar pedido",
            description = "Realiza una baja lógica del pedido"
    )
    public void eliminar(
            @PathVariable Long id) {

        pedidoService.eliminar(id);
    }
}
