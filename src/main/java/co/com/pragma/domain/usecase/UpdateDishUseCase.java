package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.ICreateDishServicePort;
import co.com.pragma.domain.api.IUpdateDishServicePort;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.ICategoryPersistencePort;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.domain.exception.NoDataFoundException;
import co.com.pragma.domain.validation.UpdateDishValidator;

public class UpdateDishUseCase implements IUpdateDishServicePort {

    private final IDishPersistencePort iDishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final UpdateDishValidator updateDishValidator;

    public UpdateDishUseCase(IDishPersistencePort iDishPersistencePort, IRestaurantPersistencePort restaurantPersistencePort, UpdateDishValidator updateDishValidator) {
        this.iDishPersistencePort = iDishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.updateDishValidator = updateDishValidator;
    }

    @Override
    public DishModel updateDish(Long id, DishModel dishModel, Long ownerId) {
        updateDishValidator.validate(dishModel);

        DishModel dishModify = iDishPersistencePort.getDishById(id);
        if (dishModify == null) {
            throw new NoDataFoundException("El plato que quiere modificar no existe");
        }

        RestaurantModel restaurant = restaurantPersistencePort.getRestaurantById(dishModify.getRestaurantId());
        if (restaurant == null) {
            throw new DomainException("El Id del restaurante que indica no existe");
        }

        if(!restaurant.getOwnerId().equals(ownerId)) {
            throw new DomainException("El usuario que quiere modificar el plato no es el propietario del restaurante");
        }

        dishModify.setPrice(dishModel.getPrice());
        dishModify.setDescription(dishModel.getDescription());

        return iDishPersistencePort.saveDish(dishModify);
    }
}
