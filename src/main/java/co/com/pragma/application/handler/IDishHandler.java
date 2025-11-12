package co.com.pragma.application.handler;

import co.com.pragma.application.dto.request.DishRequestDto;
import co.com.pragma.application.dto.request.DishUpdateRequestDto;
import co.com.pragma.application.dto.request.UpdateStatusDishRequestDto;
import co.com.pragma.application.dto.response.DishResponseDto;

public interface IDishHandler {
    DishResponseDto saveDish(DishRequestDto dishRequestDto);
    DishResponseDto updateDish(Long id, DishUpdateRequestDto dishUpdateRequestDto);
    DishResponseDto updateStatusDish(Long id, Boolean newActiveStatus);

}

