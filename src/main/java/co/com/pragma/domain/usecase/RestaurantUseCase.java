package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IRestaurantServicePort;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;


public class RestaurantUseCase implements IRestaurantServicePort {
    private static final String ROLE_PROPIETARIO = "PROPIETARIO";

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IUserClientPort iUserClientPort;

    public RestaurantUseCase(IRestaurantPersistencePort restaurantPersistencePort, IUserClientPort iUserClientPort) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.iUserClientPort = iUserClientPort;
    }

    @Override
    public RestaurantModel saveRestaurant(RestaurantModel restaurantModel) {

        if (restaurantPersistencePort.existsByNit(restaurantModel.getNit())) {
            throw new DomainException("Restaurante ya existe");
        }
        String role = iUserClientPort.getUserRoleById(restaurantModel.getOwnerId());
        if (role == null) {
            throw new DomainException("El usuario no existe");
        }

        if (!ROLE_PROPIETARIO.equalsIgnoreCase(role)) {
            throw new DomainException("El usuario no es propietario");
        }

        return restaurantPersistencePort.saveRestaurant(restaurantModel);
    }

}
