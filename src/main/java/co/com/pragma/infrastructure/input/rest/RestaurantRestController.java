package co.com.pragma.infrastructure.input.rest;

import co.com.pragma.application.dto.request.RestaurantRequestDto;
import co.com.pragma.application.dto.response.RestaurantListResponseDto;
import co.com.pragma.application.dto.response.RestaurantResponseDto;
import co.com.pragma.application.handler.IRestaurantHandler;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import io.swagger.v3.oas.annotations.Operation;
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
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class RestaurantRestController {

    private final IRestaurantHandler restaurantHandler;

    @Operation(summary = "Agregar un nuevo restaurante")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Restaurante creado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RestaurantResponseDto.class))
            ),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida (error de validación)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),

            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (ej. nit ya existe)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            )
    })
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping("/restaurant")
    public ResponseEntity<RestaurantResponseDto> saveRestaurant(@Valid @RequestBody RestaurantRequestDto restaurantRequestDto) {
        RestaurantResponseDto response = restaurantHandler.saveRestaurant(restaurantRequestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{ownerId}/{restaurantId}")
    @PreAuthorize("isAuthenticated()")
    boolean existsByOwnerIdAndRestaurantId(@PathVariable("ownerId")  Long ownerId, @PathVariable("restaurantId") Long restaurantId) {
        return restaurantHandler.existsByOwnerIdAndRestaurantId(ownerId, restaurantId);
    }


    @Operation(summary = "Listar restaurantes paginados para Clientes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Restaurantes listados exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = PaginationResponse.class))
            ),

            @ApiResponse(responseCode = "401", description = "No autenticado (token no válido o no proporcionado)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),

            @ApiResponse(responseCode = "403", description = "Acceso denegado (el usuario no tiene el rol 'CLIENTE')",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            )
    })
    @GetMapping("/listRestaurants")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<PaginationResponse<RestaurantListResponseDto>> listRestaurants(Pageable pageable) {

        PaginationRequest paginationRequest = new PaginationRequest();
        paginationRequest.setPageNumber(pageable.getPageNumber());
        paginationRequest.setPageSize(pageable.getPageSize());

        PaginationResponse<RestaurantListResponseDto> response = restaurantHandler.listRestaurants(paginationRequest);

        return ResponseEntity.ok(response);
    }
}
