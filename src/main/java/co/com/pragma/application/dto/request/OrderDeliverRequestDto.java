package co.com.pragma.application.dto.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class OrderDeliverRequestDto {

    @NotBlank(message = "El pin de seguridad es obligatorio")
    private String pinSeguridad;
}
