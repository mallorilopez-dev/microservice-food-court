package co.com.pragma.domain.api;

import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;

public interface IListRestaurantServicePort {
    PaginationResponse<RestaurantModel> listRestaurants(PaginationRequest request);
}
