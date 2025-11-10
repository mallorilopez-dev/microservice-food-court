package co.com.pragma.domain.api;

import co.com.pragma.domain.model.DishModel;

public interface IUpdateDishServicePort {
    DishModel updateDish(Long id, DishModel dishModel, Long ownerId);
}
