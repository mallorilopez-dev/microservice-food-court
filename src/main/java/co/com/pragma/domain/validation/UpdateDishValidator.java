package co.com.pragma.domain.validation;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.DishModel;

public class UpdateDishValidator {

    public void validate(DishModel dishModel) {

        if (dishModel.getDescription() == null || dishModel.getDescription().trim().isEmpty()) {
            throw new DomainException("La descripción es obligatoria");
        }

        if (dishModel.getPrice() == null || dishModel.getPrice() <= 0) {
            throw new DomainException("El precio es obligatorio");
        }
    }
}
