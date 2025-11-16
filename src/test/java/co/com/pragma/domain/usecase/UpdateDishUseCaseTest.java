package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.exception.NoDataFoundException;
import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.domain.validation.UpdateDishValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UpdateDishUseCaseTest {

    @Mock
    private IDishPersistencePort dishPersistencePort;
    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock
    private UpdateDishValidator updateDishValidator;

    private UpdateDishUseCase updateDishUseCase;

    @BeforeEach
    public void setUp() {
        updateDishUseCase = new UpdateDishUseCase(
                dishPersistencePort,
                restaurantPersistencePort,
                updateDishValidator
        );
    }

    @Test
    void shouldUpdateDishCorrectly() {

        DishModel updateData = new DishModel();
        updateData.setPrice(15000);
        updateData.setDescription("Descripcion nueva");

        DishModel existingDish = new DishModel();
        existingDish.setId(1L);
        existingDish.setPrice(10000);
        existingDish.setDescription("Descripción antigua");
        existingDish.setRestaurantId(3L);

        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setId(3L);
        restaurant.setOwnerId(2L);

        long dishIdToUpdate = 1L;
        long authenticatedOwnerId = 2L;

        doNothing().when(updateDishValidator).validate(any(DishModel.class));
        when(dishPersistencePort.getDishById(dishIdToUpdate)).thenReturn(existingDish);
        when(restaurantPersistencePort.getRestaurantById(3L)).thenReturn(restaurant);
        when(dishPersistencePort.saveDish(any(DishModel.class))).thenAnswer(i -> i.getArgument(0));

        DishModel saved = updateDishUseCase.updateDish(dishIdToUpdate, updateData, authenticatedOwnerId);

        assertNotNull(saved);
        assertEquals(15000, saved.getPrice());
        assertEquals("Descripcion nueva", saved.getDescription());

        verify(updateDishValidator).validate(updateData);
        verify(dishPersistencePort).getDishById(dishIdToUpdate);
        verify(restaurantPersistencePort).getRestaurantById(3L);
        verify(dishPersistencePort).saveDish(existingDish);
    }

    @Test
    void shouldThrowExceptionIfValidatorFails() {
        DishModel invalidUpdateData = new DishModel();
        invalidUpdateData.setPrice(0);
        long dishIdToUpdate = 1L;
        long ownerId = 1L;

        doThrow(new DomainException("El precio es obligatorio"))
                .when(updateDishValidator)
                .validate(invalidUpdateData);

        DomainException ex = assertThrows(DomainException.class, () -> {
            updateDishUseCase.updateDish(dishIdToUpdate, invalidUpdateData, ownerId);
        });

        assertEquals("El precio es obligatorio", ex.getMessage());
        verify(updateDishValidator, times(1)).validate(invalidUpdateData);
        verify(dishPersistencePort, never()).getDishById(anyLong());
    }

    @Test
    void shouldThrowExceptionIfDishToUpdateNotFound() {
        DishModel updateData = new DishModel();
        updateData.setPrice(15000);
        long nonExistentDishId = 99L;
        long ownerId = 1L;

        doNothing().when(updateDishValidator).validate(any(DishModel.class));
        when(dishPersistencePort.getDishById(nonExistentDishId)).thenReturn(null);

        NoDataFoundException ex = assertThrows(NoDataFoundException.class, () -> {
            updateDishUseCase.updateDish(nonExistentDishId, updateData, ownerId);
        });

        assertEquals("El plato que quiere modificar no existe", ex.getMessage());
        verify(updateDishValidator, times(1)).validate(updateData);
        verify(dishPersistencePort, times(1)).getDishById(nonExistentDishId);
        verify(restaurantPersistencePort, never()).getRestaurantById(anyLong());
    }

    @Test
    void shouldThrowExceptionIfAssociatedRestaurantNotFound() {
        DishModel updateData = new DishModel();
        updateData.setPrice(15000);

        DishModel existingDish = new DishModel();
        existingDish.setRestaurantId(99L);

        long dishIdToUpdate = 1L;
        long ownerId = 1L;

        doNothing().when(updateDishValidator).validate(any(DishModel.class));
        when(dishPersistencePort.getDishById(dishIdToUpdate)).thenReturn(existingDish);
        when(restaurantPersistencePort.getRestaurantById(99L)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            updateDishUseCase.updateDish(dishIdToUpdate, updateData, ownerId);
        });

        assertEquals("El Id del restaurante indicado no existe", ex.getMessage());
        verify(restaurantPersistencePort, times(1)).getRestaurantById(99L);
        verify(dishPersistencePort, never()).saveDish(any(DishModel.class));
    }

    @Test
    void shouldThrowExceptionIfUserIsNotOwner() {
        DishModel updateData = new DishModel();
        updateData.setPrice(15000);

        DishModel existingDish = new DishModel();
        existingDish.setRestaurantId(3L);

        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setId(3L);
        restaurant.setOwnerId(2L);

        long dishIdToUpdate = 1L;
        long authenticatedOwnerId = 99L;

        doNothing().when(updateDishValidator).validate(any(DishModel.class));
        when(dishPersistencePort.getDishById(dishIdToUpdate)).thenReturn(existingDish);
        when(restaurantPersistencePort.getRestaurantById(3L)).thenReturn(restaurant);

        DomainException ex = assertThrows(DomainException.class, () -> {
            updateDishUseCase.updateDish(dishIdToUpdate, updateData, authenticatedOwnerId);
        });

        assertEquals("El usuario que desea modificar el plato no es el propietario del restaurante", ex.getMessage());

        verify(dishPersistencePort, times(1)).getDishById(dishIdToUpdate);
        verify(restaurantPersistencePort, times(1)).getRestaurantById(3L);
        verify(dishPersistencePort, never()).saveDish(any(DishModel.class));
    }
}