package co.com.pragma.application.dto.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.*;

@Getter
@Setter
public class RestaurantRequestDto {

    @NotBlank(message = "El nombre es obligatorio")
    @Pattern(regexp = ".*\\D.*", message = "El nombre del restaurante no puede contener solo números")
    private String name;

    @NotBlank(message = "El nit es obligatorio")
    @Pattern(regexp = "^[0-9]+$", message = "El nit debe contener solo números")
    private String nit;

    @NotBlank(message = "La direccion es obligatoria")
    private String address;

    @NotBlank(message = "El telefono es obligatorio")
    @Size(max = 13, message = "El telefono no puede tener más de 13 caracteres")
    @Pattern(regexp = "^\\+?[0-9]+$", message = "Formato de telefono inválido. Solo números y un '+' opcional al inicio")
    private String phone;

    @NotBlank(message = "La Url del logo es obligatoria")
    private String urlLogo;

    @NotNull(message = "El Id del propietario es obligatorio")
    private Long ownerId;
}