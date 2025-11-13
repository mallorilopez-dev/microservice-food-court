package co.com.pragma.domain.spi;

import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;

public interface IDishPersistencePort {
    DishModel saveDish(DishModel dishModel);
    DishModel getDishById(Long id);
    PaginationResponse<DishModel> listDishesByRestaurant(Long restaurantId, PaginationRequest request);
    PaginationResponse<DishModel> listDishesByRestaurantAndCategory(Long restaurantId, Long categoryId, PaginationRequest request);

}

