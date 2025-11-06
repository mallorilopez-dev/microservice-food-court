package co.com.pragma.application.dto.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.*;

@Getter
@Setter
public class DishRequestDto {

    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 1, message = "El precio debe ser un entero positivo mayor que 0")
    private Integer price;

    @NotBlank(message = "La descripción es obligatoria")
    private String description;

    @NotBlank(message = "La URL de la imagen es obligatoria")
    private String urlImage;

    @NotBlank(message = "La categoría es obligatoria")
    private String category;

    @NotNull(message = "El id del restaurante es obligatorio")
    private Long restaurantId;
}
