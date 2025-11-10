package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.domain.spi.ICategoryPersistencePort;
import co.com.pragma.domain.validation.CreateDishValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateDishUseCaseTest {

    @Mock
    private IDishPersistencePort dishPersistencePort;
    @Mock
    private IRestaurantPersistencePort restaurantPersistencePort;
    @Mock
    private ICategoryPersistencePort categoryPersistencePort;

    @Mock
    private CreateDishValidator createDishValidator;

    private CreateDishUseCase dishUseCase;

    @BeforeEach
    public void setUp() {
        dishUseCase = new CreateDishUseCase(
                dishPersistencePort,
                restaurantPersistencePort,
                categoryPersistencePort,
                createDishValidator
        );
    }

    private DishModel createValidDishModel() {
        DishModel dish = new DishModel();
        dish.setName("Plato de Prueba Válido");
        dish.setPrice(10000);
        dish.setDescription("Una descripción válida");
        dish.setUrlImage("http://img.com/valido.png");
        dish.setCategory("Categoría Válida");
        dish.setRestaurantId(1L);
        return dish;
    }

    @Test
    void shouldSaveDishCorrectly() {
        DishModel dish = createValidDishModel();
        Long ownerId = 2L;

        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setId(1L);
        restaurant.setOwnerId(2L);

        doNothing().when(createDishValidator).validate(any(DishModel.class));
        when(restaurantPersistencePort.getRestaurantById(1L)).thenReturn(restaurant);
        when(categoryPersistencePort.getCategoryIdByName("Categoría Válida")).thenReturn(3L);
        when(dishPersistencePort.saveDish(any(DishModel.class))).thenAnswer(i -> i.getArgument(0));

        DishModel saved = dishUseCase.saveDish(dish, ownerId);

        assertNotNull(saved);
        assertEquals(3L, saved.getCategoryId());
        assertEquals(true, saved.getActive());

        verify(createDishValidator).validate(dish);
        verify(restaurantPersistencePort).getRestaurantById(1L);
        verify(categoryPersistencePort).getCategoryIdByName("Categoría Válida");
        verify(dishPersistencePort).saveDish(dish);
    }

    @Test
    void shouldThrowExceptionIfValidatorFails() {
        DishModel dish = new DishModel();
        Long ownerId = 1L;

        doThrow(new DomainException("El precio del plato debe ser mayor a cero"))
                .when(createDishValidator)
                .validate(any(DishModel.class));

        DomainException ex = assertThrows(DomainException.class, () -> {
            dishUseCase.saveDish(dish, ownerId);
        });

        assertEquals("El precio del plato debe ser mayor a cero", ex.getMessage());
        verify(createDishValidator).validate(dish);
        verify(restaurantPersistencePort, never()).getRestaurantById(anyLong());
    }

    @Test
    void shouldThrowIfRestaurantNotExist() {
        DishModel dish = createValidDishModel();
        dish.setRestaurantId(99L);
        Long ownerId = 1L;

        doNothing().when(createDishValidator).validate(any(DishModel.class));
        when(restaurantPersistencePort.getRestaurantById(99L)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            dishUseCase.saveDish(dish, ownerId);
        });

        assertEquals("El restaurante asociado no existe", ex.getMessage());
        verify(createDishValidator).validate(dish);
        verify(restaurantPersistencePort).getRestaurantById(99L);
        verify(categoryPersistencePort, never()).getCategoryIdByName(anyString());
    }

    @Test
    void shouldThrowIfCategoryNotExist() {
        DishModel dish = createValidDishModel();
        dish.setCategory("CATEGORIA_INVENTADA");
        Long ownerId = 2L;

        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setId(1L);
        restaurant.setOwnerId(2L); // Owner SÍ coincide

        doNothing().when(createDishValidator).validate(any(DishModel.class));
        when(restaurantPersistencePort.getRestaurantById(1L)).thenReturn(restaurant);
        when(categoryPersistencePort.getCategoryIdByName("CATEGORIA_INVENTADA")).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            dishUseCase.saveDish(dish, ownerId);
        });

        assertEquals("La categoría no existe", ex.getMessage());
        verify(createDishValidator).validate(dish);
        verify(restaurantPersistencePort).getRestaurantById(1L);
        verify(categoryPersistencePort).getCategoryIdByName("CATEGORIA_INVENTADA");
        verify(dishPersistencePort, never()).saveDish(any(DishModel.class));
    }

    @Test
    void shouldThrowIfAuthenticatedUserIsNotRestaurantOwner() {
        DishModel dish = createValidDishModel();

        Long authenticatedOwnerId = 99L;

        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setId(1L);
        restaurant.setOwnerId(2L);

        doNothing().when(createDishValidator).validate(any(DishModel.class));
        when(restaurantPersistencePort.getRestaurantById(1L)).thenReturn(restaurant);
        when(categoryPersistencePort.getCategoryIdByName(anyString())).thenReturn(3L);

        DomainException ex = assertThrows(DomainException.class, () -> {
            dishUseCase.saveDish(dish, authenticatedOwnerId);
        });

        assertEquals("El usuario que desea crear el plato no es el propietario del restaurante", ex.getMessage());

        verify(createDishValidator).validate(dish);
        verify(restaurantPersistencePort).getRestaurantById(1L);
        verify(categoryPersistencePort).getCategoryIdByName(anyString());
        verify(dishPersistencePort, never()).saveDish(any(DishModel.class));
    }
}