package co.com.pragma.infrastructure.input.rest;

import co.com.pragma.application.dto.request.OrderDeliverRequestDto;
import co.com.pragma.application.dto.request.OrderRequestDto;
import co.com.pragma.application.dto.response.OrderResponseDto;
import co.com.pragma.application.handler.IOrderHandler;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/")
@RequiredArgsConstructor
public class OrderRestController {

    private final IOrderHandler orderHandler;

    @Operation(summary = "Crea un nuevo pedido para un cliente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Pedido creado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = OrderResponseDto.class))
            ),

            @ApiResponse(responseCode = "400", description = "Solicitud mal formada o inválida (ej. campos nulos, cantidad < 1)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),

            @ApiResponse(responseCode = "401", description = "No autenticado (token no válido o no proporcionado)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),

            @ApiResponse(responseCode = "403", description = "Acceso denegado (el usuario no tiene el rol 'CLIENTE')",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),

            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (ej. el cliente ya tiene un pedido activo, el restaurante no existe, el plato no pertenece al restaurante)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            )
    })
    @PostMapping("/order")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<OrderResponseDto> createOrder(@Valid @RequestBody OrderRequestDto orderRequestDto) {

        OrderResponseDto orderResponse = orderHandler.createOrder(orderRequestDto);
        return new ResponseEntity<>(orderResponse, HttpStatus.CREATED);
    }


    @Operation(summary = "Listar pedidos filtrados por estado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pedidos listados exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PaginationResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Parámetro 'status' faltante o inválido",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "401", description = "No autenticado (token no válido o no proporcionado)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "403", description = "Acceso denegado (el usuario no tiene el rol 'EMPLEADO')",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (ej. El empleado no está asignado a un restaurante)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            )
    })
    @GetMapping("/orders/list")
    @PreAuthorize("hasRole('EMPLEADO')")
    public ResponseEntity<PaginationResponse<OrderResponseDto>> listOrdersByStatus(
            @RequestParam(name = "status") String status,
            Pageable pageable) {

        PaginationRequest paginationRequest = new PaginationRequest();
        paginationRequest.setPageNumber(pageable.getPageNumber());
        paginationRequest.setPageSize(pageable.getPageSize());

        PaginationResponse<OrderResponseDto> response = orderHandler.listOrdersByStatus(
                status,
                paginationRequest
        );

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Asignarse a un pedido y cambiar estado a 'en preparación'")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pedido asignado y actualizado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = OrderResponseDto.class))
            ),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado (no es EMPLEADO)"),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (ej. el pedido no está PENDIENTE)")
    })
@PatchMapping("order/{orderId}/assign")
@PreAuthorize("hasRole('EMPLEADO')")
public ResponseEntity<OrderResponseDto> assignOrderToEmployee(
        @Parameter(description = "ID del pedido a asignar")
        @PathVariable Long orderId) {

    OrderResponseDto response = orderHandler.assignOrder(orderId);

    return ResponseEntity.ok(response);
}

    @Operation(summary = "Marcar pedido como listo y notificar al cliente",
            description = "Actualiza el estado del pedido a 'LISTO', genera un PIN de seguridad único y envía un SMS al número registrado del cliente con dicho PIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pedido marcado como listo y notificación enviada",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = OrderResponseDto.class))
            ),
            @ApiResponse(responseCode = "401", description = "No autenticado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "403", description = "Acceso denegado (no es EMPLEADO)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (Ej: El pedido no estaba 'EN_PREPARACION' o el cliente no tiene celular registrado)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            )
    })
    @PatchMapping("order/{orderId}/ready")
    @PreAuthorize("hasRole('EMPLEADO')")
    public ResponseEntity<OrderResponseDto> setOrderReady(@PathVariable Long orderId) {
        OrderResponseDto response = orderHandler.setOrderReady(orderId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Marcar pedido como entregado",
            description = "Actualiza el estado del pedido a 'ENTREGADO', validando PIN de seguridad.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pedido marcado como entregado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = OrderResponseDto.class))
            ),
            @ApiResponse(responseCode = "401", description = "No autenticado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "403", description = "Acceso denegado (no es EMPLEADO)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (Ej: El pedido no estaba 'LISTO' para marcarlo como entregado.)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            )
    })
    @PatchMapping("order/{orderId}/deliver")
    @PreAuthorize("hasRole('EMPLEADO')")
    public ResponseEntity<OrderResponseDto> setOrderDeliver(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderDeliverRequestDto orderDeliverRequestDto) {
        OrderResponseDto response = orderHandler.deliverOrder(orderId, orderDeliverRequestDto.getPinSeguridad());
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Marcar pedido como cancelado, siempre y cuando el pedido este en estado pendiente.",
            description = "Actualiza el estado del pedido a 'CANCELADO'.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Pedido marcado como cancelado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = OrderResponseDto.class))
            ),
            @ApiResponse(responseCode = "401", description = "No autenticado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "403", description = "Acceso denegado (no es CLIENTE)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "404", description = "Pedido no encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (Ej: El pedido no esta es estado 'PENDIENTE' para marcarlo como cancelado.)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            )
    })
    @PatchMapping("order/{orderId}/cancel")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<OrderResponseDto> setOrderCancel(@PathVariable Long orderId) {
        OrderResponseDto response = orderHandler.cancelOrder(orderId);
        return ResponseEntity.ok(response);
    }

}
