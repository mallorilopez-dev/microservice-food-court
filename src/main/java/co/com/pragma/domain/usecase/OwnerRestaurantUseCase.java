package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IOwnerRestaurantServicePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;

public class OwnerRestaurantUseCase implements IOwnerRestaurantServicePort {

    private final IRestaurantPersistencePort iRestaurantPersistencePort;

    public OwnerRestaurantUseCase(IRestaurantPersistencePort iRestaurantPersistencePort) {
        this.iRestaurantPersistencePort = iRestaurantPersistencePort;
    }

    @Override
    public boolean existsByOwnerIdAndRestaurantId(Long ownerId, Long restaurantId) {
        return iRestaurantPersistencePort.existsByOwnerIdAndRestaurantId(ownerId, restaurantId);
    }
}
