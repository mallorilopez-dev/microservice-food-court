package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.ICreateDishServicePort;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.ICategoryPersistencePort;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.domain.validation.CreateDishValidator;

public class CreateDishUseCase implements ICreateDishServicePort {

    private final IDishPersistencePort dishPersistencePort;
    private final IRestaurantPersistencePort restaurantPersistencePort;
    private final ICategoryPersistencePort categoryPersistencePort;
    private final CreateDishValidator createDishValidator;

    public CreateDishUseCase(IDishPersistencePort dishPersistencePort, IRestaurantPersistencePort restaurantPersistencePort, ICategoryPersistencePort categoryPersistencePort, CreateDishValidator createDishValidator) {
        this.dishPersistencePort = dishPersistencePort;
        this.restaurantPersistencePort = restaurantPersistencePort;
        this.categoryPersistencePort = categoryPersistencePort;
        this.createDishValidator = createDishValidator;
    }

    @Override
    public DishModel saveDish(DishModel dishModel, Long ownerId) {
        createDishValidator.validate(dishModel);

        RestaurantModel restaurant = restaurantPersistencePort.getRestaurantById(dishModel.getRestaurantId());
        if (restaurant == null) {
            throw new DomainException("El restaurante asociado no existe");
        }

        if (dishModel.getCategory() != null) {
            Long catId = categoryPersistencePort.getCategoryIdByName(dishModel.getCategory());
            if (catId == null) {
                throw new DomainException("La categoría no existe");
            }
            dishModel.setCategoryId(catId);
        }

        if(!restaurant.getOwnerId().equals(ownerId)) {
            throw new DomainException("El usuario que desea crear el plato no es el propietario del restaurante");
        }

        if (dishModel.getActive() == null) {
            dishModel.setActive(Boolean.TRUE);
        }

        return dishPersistencePort.saveDish(dishModel);
    }
}
