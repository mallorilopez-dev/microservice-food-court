package co.com.pragma.domain.api;

import co.com.pragma.domain.model.DishModel;

public interface IUpdateStatusDishServicePort {
    DishModel updateStatusDish(Long id, Boolean newActiveStatus, Long ownerId);
}
