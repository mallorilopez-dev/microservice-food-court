package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IRestaurantServicePort;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.domain.validation.RestaurantValidator;


public class CreateRestaurantUseCase implements IRestaurantServicePort {
    private static final String ROLE_PROPIETARIO = "PROPIETARIO";

    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final IUserClientPort iUserClientPort;
    private final RestaurantValidator restaurantValidator;

    public CreateRestaurantUseCase(IRestaurantPersistencePort restaurantPersistencePort, IUserClientPort iUserClientPort, RestaurantValidator restaurantValidator) {
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.iUserClientPort = iUserClientPort;
        this.restaurantValidator = restaurantValidator;
    }

    @Override
    public RestaurantModel saveRestaurant(RestaurantModel restaurantModel) {

        restaurantValidator.validate(restaurantModel);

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
