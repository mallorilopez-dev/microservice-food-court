package co.com.pragma.application.dto.response;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class OrderResponseDto {
    private Long id;
    private Long customerId;
    private Long restaurantId;
    private Long chefId;
    private LocalDateTime date;
    private String status;
    private List<OrderItemResponseDto> items;
}
