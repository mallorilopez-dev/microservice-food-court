package co.com.pragma.domain.api;

import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;

public interface IListDishesServicePort {
    PaginationResponse<DishModel> listDishes(Long restaurantId, Long categoryId, PaginationRequest request);
}
