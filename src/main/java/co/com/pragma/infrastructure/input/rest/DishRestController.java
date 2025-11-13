package co.com.pragma.infrastructure.input.rest;

import co.com.pragma.application.dto.request.DishRequestDto;
import co.com.pragma.application.dto.request.DishUpdateRequestDto;
import co.com.pragma.application.dto.request.UpdateStatusDishRequestDto;
import co.com.pragma.application.dto.response.DishListResponseDto;
import co.com.pragma.application.dto.response.DishResponseDto;
import co.com.pragma.application.handler.IDishHandler;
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
public class DishRestController {

    private final IDishHandler dishHandler;

    @Operation(summary = "Agregar un nuevo plato")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Plato creado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DishResponseDto.class))
            ),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida (error de validación)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            ),

            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (ej. categoria no existe)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))
            )
    })
    @PreAuthorize("hasRole('PROPIETARIO')")
    @PostMapping("/dish")
    public ResponseEntity<DishResponseDto> saveDish(@Valid @RequestBody DishRequestDto dishRequestDto) {
        DishResponseDto response = dishHandler.saveDish(dishRequestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Actualizar precio y descripción de un plato")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plato actualizado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DishResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida (precio 0, descripción vacía)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado (no es el propietario)",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "404", description = "Plato no encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class)))
    })
    @PreAuthorize("hasRole('PROPIETARIO')")
    @PutMapping("/dish/{id}")
    public ResponseEntity<DishResponseDto> updateDish(
            @PathVariable Long id,
            @Valid @RequestBody DishUpdateRequestDto dishUpdateRequestDto) {

        DishResponseDto response = dishHandler.updateDish(id, dishUpdateRequestDto);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @Operation(summary = "Activar o desactivar un plato")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estado del plato actualizado"),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida ('active' es nulo)"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado (no es el propietario)"),
            @ApiResponse(responseCode = "404", description = "Plato no encontrado")
    })
    @PreAuthorize("hasRole('PROPIETARIO')")
    @PatchMapping("/dish/{id}/status")
    public ResponseEntity<DishResponseDto> updateDishStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusDishRequestDto requestDto) {

        DishResponseDto updatedDish = dishHandler.updateStatusDish(id, requestDto.getActive());

        return ResponseEntity.ok(updatedDish);
    }

    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<PaginationResponse<DishListResponseDto>> listDishes(
            @PathVariable Long restaurantId,
            @RequestParam(required = false) Long categoryId,
            Pageable pageable) {

        PaginationRequest paginationRequest = new PaginationRequest();
        paginationRequest.setPageNumber(pageable.getPageNumber());
        paginationRequest.setPageSize(pageable.getPageSize());

        // 2. Llamar al handler con todos los datos
        PaginationResponse<DishListResponseDto> response = dishHandler.listDishes(
                restaurantId,
                categoryId,
                paginationRequest
        );

        return ResponseEntity.ok(response);
    }
}
