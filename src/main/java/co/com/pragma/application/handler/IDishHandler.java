package co.com.pragma.application.handler;

import co.com.pragma.application.dto.request.DishRequestDto;
import co.com.pragma.application.dto.response.DishResponseDto;

public interface IDishHandler {
    DishResponseDto saveDish(DishRequestDto dishRequestDto);
}

