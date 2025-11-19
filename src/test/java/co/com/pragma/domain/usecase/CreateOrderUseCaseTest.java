package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.OrderItemModel;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.domain.spi.IOrderPersistencePort;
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
class CreateOrderUseCaseTest {

    @Mock
    private IOrderPersistencePort iOrderPersistencePort;
    @Mock
    private IRestaurantPersistencePort iRestaurantPersistencePort;
    @Mock
    private IDishPersistencePort iDishPersistencePort;
    @Mock
    private TraceabilityRecorder traceabilityRecorder;


    private CreateOrderUseCase createOrderUseCase;

    @BeforeEach
    void setUp() {
        createOrderUseCase = new CreateOrderUseCase(
                iOrderPersistencePort,
                iRestaurantPersistencePort,
                iDishPersistencePort,
                traceabilityRecorder
        );
    }

    private OrderModel createTestOrder() {
        OrderItemModel item = new OrderItemModel();
        item.setDishId(100L);
        item.setQuantity(2);

        OrderModel order = new OrderModel();
        order.setCustomerId(1L);
        order.setRestaurantId(10L);
        order.setItems(List.of(item));
        return order;
    }

    private RestaurantModel createTestRestaurant() {
        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setId(10L);
        return restaurant;
    }

    private DishModel createTestDish(Long dishId, Long restaurantId, boolean active, String name) {
        DishModel dish = new DishModel();
        dish.setId(dishId);
        dish.setRestaurantId(restaurantId);
        dish.setActive(active);
        dish.setName(name);
        return dish;
    }

    @Test
    void shouldSaveOrderSuccessfully() {
        OrderModel orderToSave = createTestOrder();
        RestaurantModel restaurant = createTestRestaurant();
        DishModel dish = createTestDish(100L, 10L, true, "Plato de Prueba");

        when(iOrderPersistencePort.existsActiveOrderForCustomer(1L)).thenReturn(false);
        when(iRestaurantPersistencePort.getRestaurantById(10L)).thenReturn(restaurant);
        when(iDishPersistencePort.getDishById(100L)).thenReturn(dish);
        when(iOrderPersistencePort.saveOrder(any(OrderModel.class))).thenAnswer(i -> i.getArgument(0));

        OrderModel savedOrder = createOrderUseCase.saveOrder(orderToSave);

        assertNotNull(savedOrder);
        assertEquals(OrderStatus.PENDIENTE, savedOrder.getStatus());
        assertNotNull(savedOrder.getDate());

        verify(iOrderPersistencePort, times(1)).saveOrder(orderToSave);
        verify(traceabilityRecorder, times(1)).recordTrace(savedOrder, null, null);

        verify(iOrderPersistencePort, times(1)).existsActiveOrderForCustomer(1L);
        verify(iRestaurantPersistencePort, times(1)).getRestaurantById(10L);
        verify(iDishPersistencePort, times(1)).getDishById(100L);
    }


    @Test
    void shouldThrowExceptionIfCustomerHasActiveOrder() {
        OrderModel orderToSave = createTestOrder();
        when(iOrderPersistencePort.existsActiveOrderForCustomer(1L)).thenReturn(true);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createOrderUseCase.saveOrder(orderToSave);
        });

        assertEquals(DomainErrorMessages.CUSTOMER_HAS_ACTIVE_ORDER.getMessage(), ex.getMessage());

        verify(iOrderPersistencePort, times(1)).existsActiveOrderForCustomer(1L);
        verify(traceabilityRecorder, never()).recordTrace(any(), any(), any());
    }

    @Test
    void shouldThrowExceptionIfRestaurantDoesNotExist() {
        OrderModel orderToSave = createTestOrder();
        orderToSave.setRestaurantId(99L);

        when(iOrderPersistencePort.existsActiveOrderForCustomer(1L)).thenReturn(false);
        when(iRestaurantPersistencePort.getRestaurantById(99L)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createOrderUseCase.saveOrder(orderToSave);
        });

        assertEquals(DomainErrorMessages.RESTAURANT_NOT_FOUND.getMessage(), ex.getMessage());

        verify(iRestaurantPersistencePort, times(1)).getRestaurantById(99L);
        verify(traceabilityRecorder, never()).recordTrace(any(), any(), any());
    }

    @Test
    void shouldThrowExceptionIfDishDoesNotExist() {
        OrderModel orderToSave = createTestOrder();
        RestaurantModel restaurant = createTestRestaurant();

        when(iOrderPersistencePort.existsActiveOrderForCustomer(1L)).thenReturn(false);
        when(iRestaurantPersistencePort.getRestaurantById(10L)).thenReturn(restaurant);
        when(iDishPersistencePort.getDishById(100L)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createOrderUseCase.saveOrder(orderToSave);
        });

        assertEquals(DomainErrorMessages.DISH_NOT_FOUND.format(100L), ex.getMessage());

        verify(iDishPersistencePort, times(1)).getDishById(100L);
        verify(traceabilityRecorder, never()).recordTrace(any(), any(), any());
    }

    @Test
    void shouldThrowExceptionIfDishIsNotActive() {
        OrderModel orderToSave = createTestOrder();
        RestaurantModel restaurant = createTestRestaurant();
        DishModel inactiveDish = createTestDish(100L, 10L, false, "Plato Inactivo");

        when(iOrderPersistencePort.existsActiveOrderForCustomer(1L)).thenReturn(false);
        when(iRestaurantPersistencePort.getRestaurantById(10L)).thenReturn(restaurant);
        when(iDishPersistencePort.getDishById(100L)).thenReturn(inactiveDish);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createOrderUseCase.saveOrder(orderToSave);
        });

        assertEquals(DomainErrorMessages.DISH_NOT_ACTIVE.format("Plato Inactivo"), ex.getMessage());

        verify(iDishPersistencePort, times(1)).getDishById(100L);
        verify(traceabilityRecorder, never()).recordTrace(any(), any(), any());
    }


    @Test
    void shouldThrowExceptionIfDishBelongsToAnotherRestaurant() {
        OrderModel orderToSave = createTestOrder();
        RestaurantModel restaurant = createTestRestaurant();
        DishModel wrongDish = createTestDish(100L, 99L, true, "Plato de Otro");

        when(iOrderPersistencePort.existsActiveOrderForCustomer(1L)).thenReturn(false);
        when(iRestaurantPersistencePort.getRestaurantById(10L)).thenReturn(restaurant);
        when(iDishPersistencePort.getDishById(100L)).thenReturn(wrongDish);

        DomainException ex = assertThrows(DomainException.class, () -> {
            createOrderUseCase.saveOrder(orderToSave);
        });

        assertEquals(DomainErrorMessages.DISH_DOES_NOT_BELONG_TO_RESTAURANT.format(100L, "Plato de Otro"), ex.getMessage());

        verify(iDishPersistencePort, times(1)).getDishById(100L);
        verify(traceabilityRecorder, never()).recordTrace(any(), any(), any());
    }
}