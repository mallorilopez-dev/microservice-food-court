package co.com.pragma.application.handler;

import co.com.pragma.application.dto.request.DishRequestDto;
import co.com.pragma.application.dto.request.DishUpdateRequestDto;
import co.com.pragma.application.dto.request.UpdateStatusDishRequestDto;
import co.com.pragma.application.dto.response.DishListResponseDto;
import co.com.pragma.application.dto.response.DishResponseDto;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;

public interface IDishHandler {
    DishResponseDto saveDish(DishRequestDto dishRequestDto);
    DishResponseDto updateDish(Long id, DishUpdateRequestDto dishUpdateRequestDto);
    DishResponseDto updateStatusDish(Long id, Boolean newActiveStatus);
    PaginationResponse<DishListResponseDto> listDishes(Long restaurantId, Long categoryId, PaginationRequest request);

}

