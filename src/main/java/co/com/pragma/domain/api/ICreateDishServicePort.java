package co.com.pragma.domain.api;

import co.com.pragma.domain.model.DishModel;

public interface ICreateDishServicePort {
    DishModel saveDish(DishModel dishModel, Long ownerIdFromToken);

}

