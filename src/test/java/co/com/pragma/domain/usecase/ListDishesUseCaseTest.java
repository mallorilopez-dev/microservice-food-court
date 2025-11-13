package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import co.com.pragma.domain.spi.ICategoryPersistencePort;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListDishesUseCaseTest {

    @Mock
    private IDishPersistencePort dishPersistencePort;
    @Mock
    private IRestaurantPersistencePort iRestaurantPersistencePort;
    @Mock
    private ICategoryPersistencePort iCategoryPersistencePort;

    private ListDishesUseCase listDishesUseCase;

    @BeforeEach
    void setUp() {
        listDishesUseCase = new ListDishesUseCase(
                dishPersistencePort,
                iRestaurantPersistencePort,
                iCategoryPersistencePort
        );
    }

    private PaginationResponse<DishModel> createDummyPaginationResponse() {
        PaginationResponse<DishModel> response = new PaginationResponse<>();
        response.setContent(List.of(new DishModel(), new DishModel()));
        response.setTotalElements(2L);
        response.setNumber(0);
        response.setSize(10);
        return response;
    }

    @Test
    void shouldListDishesByRestaurantOnlyWhenCategoryIsNull() {
        Long restaurantId = 1L;
        Long categoryId = null;
        PaginationRequest request = new PaginationRequest(0, 10);

        RestaurantModel restaurant = new RestaurantModel();
        PaginationResponse<DishModel> expectedResponse = createDummyPaginationResponse();

        when(iRestaurantPersistencePort.getRestaurantById(restaurantId)).thenReturn(restaurant);
        when(dishPersistencePort.listDishesByRestaurant(restaurantId, request)).thenReturn(expectedResponse);

        PaginationResponse<DishModel> actualResponse = listDishesUseCase.listDishes(restaurantId, categoryId, request);

        assertNotNull(actualResponse);
        assertEquals(2L, actualResponse.getTotalElements());

        verify(iRestaurantPersistencePort, times(1)).getRestaurantById(restaurantId);
        verify(dishPersistencePort, times(1)).listDishesByRestaurant(restaurantId, request);
        verify(iCategoryPersistencePort, never()).getCategoryIdById(any());
        verify(dishPersistencePort, never()).listDishesByRestaurantAndCategory(anyLong(), anyLong(), any());
    }

    @Test
    void shouldListDishesByRestaurantAndCategoryWhenCategoryIsNotNull() {
        Long restaurantId = 1L;
        Long categoryId = 5L;
        PaginationRequest request = new PaginationRequest(0, 10);

        RestaurantModel restaurant = new RestaurantModel();
        PaginationResponse<DishModel> expectedResponse = createDummyPaginationResponse();

        when(iRestaurantPersistencePort.getRestaurantById(restaurantId)).thenReturn(restaurant);
        when(iCategoryPersistencePort.getCategoryIdById(categoryId)).thenReturn(categoryId);
        when(dishPersistencePort.listDishesByRestaurantAndCategory(restaurantId, categoryId, request)).thenReturn(expectedResponse);

        PaginationResponse<DishModel> actualResponse = listDishesUseCase.listDishes(restaurantId, categoryId, request);

        assertNotNull(actualResponse);
        assertEquals(2L, actualResponse.getTotalElements());

        verify(iRestaurantPersistencePort, times(1)).getRestaurantById(restaurantId);
        verify(iCategoryPersistencePort, times(1)).getCategoryIdById(categoryId);
        verify(dishPersistencePort, times(1)).listDishesByRestaurantAndCategory(restaurantId, categoryId, request);
        verify(dishPersistencePort, never()).listDishesByRestaurant(anyLong(), any());
    }

    @Test
    void shouldThrowExceptionWhenRestaurantDoesNotExist() {
        Long restaurantId = 99L;
        Long categoryId = null;
        PaginationRequest request = new PaginationRequest(0, 10);

        when(iRestaurantPersistencePort.getRestaurantById(restaurantId)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            listDishesUseCase.listDishes(restaurantId, categoryId, request);
        });
        assertEquals("El restaurante asociado no existe", ex.getMessage());

        verify(iRestaurantPersistencePort, times(1)).getRestaurantById(restaurantId);
        verify(dishPersistencePort, never()).listDishesByRestaurant(anyLong(), any());
    }

    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExist() {
        Long restaurantId = 1L;
        Long categoryId = 99L;
        PaginationRequest request = new PaginationRequest(0, 10);

        RestaurantModel restaurant = new RestaurantModel();

        when(iRestaurantPersistencePort.getRestaurantById(restaurantId)).thenReturn(restaurant);
        when(iCategoryPersistencePort.getCategoryIdById(categoryId)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            listDishesUseCase.listDishes(restaurantId, categoryId, request);
        });
        assertEquals("La categoria indicada no existe", ex.getMessage());

        verify(iRestaurantPersistencePort, times(1)).getRestaurantById(restaurantId);
        verify(iCategoryPersistencePort, times(1)).getCategoryIdById(categoryId);
        verify(dishPersistencePort, never()).listDishesByRestaurantAndCategory(anyLong(), anyLong(), any());
    }
}
