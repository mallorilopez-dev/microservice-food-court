package co.com.pragma.domain.spi;

import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;

public interface IRestaurantPersistencePort {
    RestaurantModel saveRestaurant(RestaurantModel restaurantModel);
    Boolean existsByNit(String nit);
    RestaurantModel getRestaurantById(Long id);
    Boolean existsByOwnerIdAndRestaurantId(Long ownerId, Long restaurantId);
    PaginationResponse<RestaurantModel> listAllRestaurants(PaginationRequest request);
}