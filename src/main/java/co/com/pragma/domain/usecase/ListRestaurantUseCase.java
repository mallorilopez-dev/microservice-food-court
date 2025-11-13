package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IListRestaurantServicePort;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;

public class ListRestaurantUseCase implements IListRestaurantServicePort {

    private final IRestaurantPersistencePort iRestaurantPersistencePort;

    public ListRestaurantUseCase(IRestaurantPersistencePort iRestaurantPersistencePort) {
        this.iRestaurantPersistencePort = iRestaurantPersistencePort;
    }

    @Override
    public PaginationResponse<RestaurantModel> listRestaurants(PaginationRequest request) {
        return iRestaurantPersistencePort.listAllRestaurants(request);
    }
}
