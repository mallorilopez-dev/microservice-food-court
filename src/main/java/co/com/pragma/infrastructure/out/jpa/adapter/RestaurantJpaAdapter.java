package co.com.pragma.infrastructure.out.jpa.adapter;

import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.infrastructure.out.jpa.entity.RestaurantEntity;
import co.com.pragma.infrastructure.out.jpa.mapper.IRestaurantEntityMapper;
import co.com.pragma.infrastructure.out.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RestaurantJpaAdapter implements IRestaurantPersistencePort {

    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEntityMapper restaurantEntityMapper;

    @Override
    public RestaurantModel saveRestaurant(RestaurantModel restaurantModel) {
        RestaurantEntity restaurantEntity = restaurantRepository.save(restaurantEntityMapper.toEntity(restaurantModel));
        return restaurantEntityMapper.toModel(restaurantEntity);
    }

    @Override
    public Boolean existsByNit(String nit) {
        return restaurantRepository.existsByNit(nit);
    }

    @Override
    public RestaurantModel getRestaurantById(Long id) {
        return restaurantEntityMapper.toModel(restaurantRepository.findById(id).orElse(null));
    }

    @Override
    public Boolean existsByOwnerIdAndRestaurantId(Long ownerId, Long restaurantId) {
        return restaurantRepository.existsByIdAndOwnerId(restaurantId, ownerId);
    }
}
