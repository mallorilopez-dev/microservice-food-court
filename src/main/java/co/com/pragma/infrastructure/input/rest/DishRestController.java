package co.com.pragma.infrastructure.input.rest;

import co.com.pragma.application.dto.request.DishRequestDto;
import co.com.pragma.application.dto.response.DishResponseDto;
import co.com.pragma.application.handler.IDishHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    @PostMapping("/dish")
    public ResponseEntity<DishResponseDto> saveDish(@Valid @RequestBody DishRequestDto dishRequestDto) {
        DishResponseDto response = dishHandler.saveDish(dishRequestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
