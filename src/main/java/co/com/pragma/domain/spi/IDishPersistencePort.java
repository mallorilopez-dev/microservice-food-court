package co.com.pragma.domain.spi;

import co.com.pragma.domain.model.DishModel;

public interface IDishPersistencePort {
    DishModel saveDish(DishModel dishModel);
    DishModel getDishById(Long id);
}

