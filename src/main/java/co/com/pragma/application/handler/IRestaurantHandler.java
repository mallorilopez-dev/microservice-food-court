package co.com.pragma.application.handler;

import co.com.pragma.application.dto.request.RestaurantRequestDto;
import co.com.pragma.application.dto.response.RestaurantListResponseDto;
import co.com.pragma.application.dto.response.RestaurantResponseDto;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;

public interface IRestaurantHandler {
    RestaurantResponseDto saveRestaurant(RestaurantRequestDto restaurantRequestDto);
    boolean existsByOwnerIdAndRestaurantId (Long ownerId, Long restaurantId);
    PaginationResponse<RestaurantListResponseDto> listRestaurants(PaginationRequest request);
}
