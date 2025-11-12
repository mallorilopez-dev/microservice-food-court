package co.com.pragma.application.handler;

import co.com.pragma.application.dto.request.RestaurantRequestDto;
import co.com.pragma.application.dto.response.RestaurantResponseDto;

public interface IRestaurantHandler {
    RestaurantResponseDto saveRestaurant(RestaurantRequestDto restaurantRequestDto);
    boolean existsByOwnerIdAndRestaurantId (Long ownerId, Long restaurantId);
}
