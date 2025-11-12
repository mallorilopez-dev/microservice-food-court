package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IUpdateStatusDishServicePort;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.exception.NoDataFoundException;
import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;

public class UpdateStatusDishUseCase implements IUpdateStatusDishServicePort {
    private final IDishPersistencePort iDishPersistencePort;
    private final IRestaurantPersistencePort iRestaurantPersistencePort;

    public UpdateStatusDishUseCase(IDishPersistencePort iDishPersistencePort, IRestaurantPersistencePort iRestaurantPersistencePort) {
        this.iDishPersistencePort = iDishPersistencePort;
        this.iRestaurantPersistencePort = iRestaurantPersistencePort;
    }

    @Override
    public DishModel updateStatusDish(Long id, Boolean newActiveStatus, Long ownerId) {

        if (newActiveStatus == null) {
            throw new DomainException("El estado 'active' es obligatorio (true o false).");
        }
        DishModel dishModify = iDishPersistencePort.getDishById(id);
        if (dishModify == null) {
            throw new NoDataFoundException("El plato que desea modificar no existe");
        }

        RestaurantModel restaurant = iRestaurantPersistencePort.getRestaurantById(dishModify.getRestaurantId());
        if (restaurant == null) {
            throw new DomainException("El Id del restaurante indicado no existe");
        }

        if(!restaurant.getOwnerId().equals(ownerId)) {
            throw new DomainException("El usuario que desea modificar el plato no es el propietario del restaurante");
        }

        dishModify.setActive(newActiveStatus);

        return iDishPersistencePort.saveDish(dishModify);
    }
}
