package co.com.pragma.application.handler.impl;

import co.com.pragma.application.dto.request.RestaurantRequestDto;
import co.com.pragma.application.dto.response.RestaurantResponseDto;
import co.com.pragma.application.handler.IRestaurantHandler;
import co.com.pragma.application.mapper.IRestaurantRequestMapper;
import co.com.pragma.application.mapper.IRestaurantResponseMapper;
import co.com.pragma.domain.api.IOwnerRestaurantServicePort;
import co.com.pragma.domain.api.IRestaurantServicePort;
import co.com.pragma.domain.model.RestaurantModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional
public class RestaurantHandler implements IRestaurantHandler {

    private final IRestaurantServicePort restaurantServicePort;
    private final IRestaurantRequestMapper restaurantRequestMapper;
    private final IRestaurantResponseMapper restaurantResponseMapper;
    private final IOwnerRestaurantServicePort iOwnerRestaurantServicePort;

    @Override
    public RestaurantResponseDto saveRestaurant(RestaurantRequestDto restaurantRequestDto) {
        RestaurantModel restaurantModel = restaurantRequestMapper.toModel(restaurantRequestDto);
        RestaurantModel savedModel = restaurantServicePort.saveRestaurant(restaurantModel);

        return restaurantResponseMapper.toResponse(savedModel);
    }

    @Override
    public boolean existsByOwnerIdAndRestaurantId(Long ownerId, Long restaurantId) {
        return iOwnerRestaurantServicePort.existsByOwnerIdAndRestaurantId(ownerId, restaurantId);
    }

}
