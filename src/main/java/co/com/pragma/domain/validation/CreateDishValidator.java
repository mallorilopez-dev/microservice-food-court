package co.com.pragma.domain.validation;


import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.DishModel;

public class CreateDishValidator {

    public void validate(DishModel dishModel) {

        if (dishModel == null) {
            throw new DomainException("Se requieren datos del plato.");
        }

        if (dishModel.getRestaurantId() == null) {
            throw new DomainException("El plato debe estar asociado a un restaurante");
        }

        if (dishModel.getName() == null || dishModel.getName().trim().isEmpty()) {
            throw new DomainException("El nombre del plato es obligatorio");
        }

        if (dishModel.getDescription() == null || dishModel.getDescription().trim().isEmpty()) {
            throw new DomainException("La descripción es obligatoria");
        }

        if (dishModel.getUrlImage() == null || dishModel.getUrlImage().trim().isEmpty()) {
            throw new DomainException("La URL de la imagen es obligatoria");
        }

        if (dishModel.getPrice() == null || dishModel.getPrice() <= 0) {
            throw new DomainException("El precio debe ser un entero positivo mayor que 0");
        }
    }
}
