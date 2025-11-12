package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.exception.NoDataFoundException;
import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateStatusDishUseCaseTest {


    @Mock
    private IDishPersistencePort iDishPersistencePort;
    @Mock
    private IRestaurantPersistencePort iRestaurantPersistencePort;

    private UpdateStatusDishUseCase updateStatusDishUseCase;

    @BeforeEach
    void setUp() {
        updateStatusDishUseCase = new UpdateStatusDishUseCase(
                iDishPersistencePort,
                iRestaurantPersistencePort
        );
    }

    @Test
    void shouldUpdateDishStatusCorrectly() {
        Long dishId = 1L;
        Boolean newStatus = false;
        Long ownerId = 10L;

        DishModel existingDish = new DishModel();
        existingDish.setId(dishId);
        existingDish.setRestaurantId(5L);
        existingDish.setActive(true);

        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setId(5L);
        restaurant.setOwnerId(ownerId);

        when(iDishPersistencePort.getDishById(dishId)).thenReturn(existingDish);
        when(iRestaurantPersistencePort.getRestaurantById(5L)).thenReturn(restaurant);
        when(iDishPersistencePort.saveDish(any(DishModel.class))).thenAnswer(i -> i.getArgument(0));

        DishModel updatedDish = updateStatusDishUseCase.updateStatusDish(dishId, newStatus, ownerId);

        assertNotNull(updatedDish);
        assertEquals(false, updatedDish.getActive());
        assertEquals(dishId, updatedDish.getId());

        verify(iDishPersistencePort, times(1)).getDishById(dishId);
        verify(iRestaurantPersistencePort, times(1)).getRestaurantById(5L);
        verify(iDishPersistencePort, times(1)).saveDish(existingDish);
    }

    @Test
    void shouldThrowExceptionIfStatusIsNull() {
        Long dishId = 1L;
        Boolean newStatus = null;
        Long ownerId = 10L;

        DomainException ex = assertThrows(DomainException.class, () -> {
            updateStatusDishUseCase.updateStatusDish(dishId, newStatus, ownerId);
        });

        assertEquals("El estado 'active' es obligatorio (true o false).", ex.getMessage());

        verify(iDishPersistencePort, never()).getDishById(anyLong());
        verify(iRestaurantPersistencePort, never()).getRestaurantById(anyLong());
    }

    @Test
    void shouldThrowExceptionIfDishNotFound() {
        Long nonExistentDishId = 99L;
        Boolean newStatus = true;
        Long ownerId = 10L;

        when(iDishPersistencePort.getDishById(nonExistentDishId)).thenReturn(null);

        NoDataFoundException ex = assertThrows(NoDataFoundException.class, () -> {
            updateStatusDishUseCase.updateStatusDish(nonExistentDishId, newStatus, ownerId);
        });

        assertEquals("El plato que desea modificar no existe", ex.getMessage());

        verify(iDishPersistencePort, times(1)).getDishById(nonExistentDishId);
        verify(iRestaurantPersistencePort, never()).getRestaurantById(anyLong());
    }

    @Test
    void shouldThrowExceptionIfRestaurantNotFound() {
        Long dishId = 1L;
        Boolean newStatus = true;
        Long ownerId = 10L;
        Long nonExistentRestaurantId = 99L;

        DishModel existingDish = new DishModel();
        existingDish.setId(dishId);
        existingDish.setRestaurantId(nonExistentRestaurantId);

        when(iDishPersistencePort.getDishById(dishId)).thenReturn(existingDish);
        when(iRestaurantPersistencePort.getRestaurantById(nonExistentRestaurantId)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            updateStatusDishUseCase.updateStatusDish(dishId, newStatus, ownerId);
        });

        assertEquals("El Id del restaurante indicado no existe", ex.getMessage());

        verify(iDishPersistencePort, times(1)).getDishById(dishId);
        verify(iRestaurantPersistencePort, times(1)).getRestaurantById(nonExistentRestaurantId);
        verify(iDishPersistencePort, never()).saveDish(any(DishModel.class));
    }

    @Test
    void shouldThrowExceptionIfNotOwner() {
        Long dishId = 1L;
        Boolean newStatus = true;
        Long realOwnerId = 10L;
        Long impostorOwnerId = 99L;

        DishModel existingDish = new DishModel();
        existingDish.setId(dishId);
        existingDish.setRestaurantId(5L);

        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setId(5L);
        restaurant.setOwnerId(realOwnerId);

        when(iDishPersistencePort.getDishById(dishId)).thenReturn(existingDish);
        when(iRestaurantPersistencePort.getRestaurantById(5L)).thenReturn(restaurant);

        DomainException ex = assertThrows(DomainException.class, () -> {
            updateStatusDishUseCase.updateStatusDish(dishId, newStatus, impostorOwnerId);
        });

        assertEquals("El usuario que desea modificar el plato no es el propietario del restaurante", ex.getMessage());

        verify(iDishPersistencePort, times(1)).getDishById(dishId);
        verify(iRestaurantPersistencePort, times(1)).getRestaurantById(5L);
        verify(iDishPersistencePort, never()).saveDish(any(DishModel.class));
    }
}
