package co.com.pragma.domain.validation;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.RestaurantModel;
import java.util.regex.Pattern;

public class RestaurantValidator {

    private static final Pattern NAME_PATTERN = Pattern.compile(".*\\D.*");
    private static final Pattern NIT_PATTERN = Pattern.compile("^[0-9]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]+$");

    public void validate(RestaurantModel restaurantModel) {

        if (restaurantModel == null) {
            throw new DomainException("Se requieren datos del restaurante.");
        }

        if (restaurantModel.getName() == null || restaurantModel.getName().trim().isEmpty()) {
            throw new DomainException("El nombre es obligatorio");
        }
        if (!NAME_PATTERN.matcher(restaurantModel.getName()).matches()) {
            throw new DomainException("El nombre del restaurante no puede contener solo números");
        }

        if (restaurantModel.getNit() == null || restaurantModel.getNit().trim().isEmpty()) {
            throw new DomainException("El nit es obligatorio");
        }
        if (!NIT_PATTERN.matcher(restaurantModel.getNit()).matches()) {
            throw new DomainException("El nit debe contener solo números");
        }

        if (restaurantModel.getAddress() == null || restaurantModel.getAddress().trim().isEmpty()) {
            throw new DomainException("La direccion es obligatoria");
        }

        if (restaurantModel.getPhone() == null || restaurantModel.getPhone().trim().isEmpty()) {
            throw new DomainException("El telefono es obligatorio");
        }
        if (restaurantModel.getPhone().length() > 13) {
            throw new DomainException("El telefono no puede tener más de 13 caracteres");
        }
        if (!PHONE_PATTERN.matcher(restaurantModel.getPhone()).matches()) {
            throw new DomainException("Formato de telefono inválido. Solo números y un '+' opcional al inicio");
        }

        if (restaurantModel.getUrlLogo() == null || restaurantModel.getUrlLogo().trim().isEmpty()) {
            throw new DomainException("La Url del logo es obligatoria");
        }

        if (restaurantModel.getOwnerId() == null) {
            throw new DomainException("El Id del propietario es obligatorio");
        }
    }
}
