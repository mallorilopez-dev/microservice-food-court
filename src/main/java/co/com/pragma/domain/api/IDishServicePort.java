package co.com.pragma.domain.api;

import co.com.pragma.domain.model.DishModel;

public interface IDishServicePort {
    DishModel saveDish(DishModel dishModel);
}

