package co.com.pragma.infrastructure.input.rest;

import co.com.pragma.application.dto.request.OrderRequestDto;
import co.com.pragma.application.dto.response.OrderResponseDto;
import co.com.pragma.application.handler.IOrderHandler;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
