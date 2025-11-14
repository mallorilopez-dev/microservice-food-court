package co.com.pragma.application.dto.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Getter
@Setter

public class OrderRequestDto {
    @NotNull
    private Long restaurantId;

    @NotEmpty
    private List<OrderItemRequestDto> items;
}
