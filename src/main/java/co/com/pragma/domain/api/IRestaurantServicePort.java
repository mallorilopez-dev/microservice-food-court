package co.com.pragma.domain.api;

import co.com.pragma.domain.model.RestaurantModel;

public interface IRestaurantServicePort {
    RestaurantModel saveRestaurant(RestaurantModel restaurantModel);
}
