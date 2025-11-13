package co.com.pragma.application.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DishListResponseDto {
    private String name;
    private String description;
    private Long price;
    private String urlImage;
}
