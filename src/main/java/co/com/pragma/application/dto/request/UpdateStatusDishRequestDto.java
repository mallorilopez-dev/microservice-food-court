package co.com.pragma.application.dto.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

@Getter
@Setter
public class UpdateStatusDishRequestDto {

    @NotNull(message = "El estado del plato es obligatorio")
    private Boolean active;
}
