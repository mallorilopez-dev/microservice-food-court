package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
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
class AssignOrderUseCaseTest {

    @Mock
    private IOrderPersistencePort orderPersistencePort;
    @Mock
    private IUserClientPort employeeClientPort;
    @Mock
    private TraceabilityRecorder traceabilityRecorder;

    private AssignOrderUseCase assignOrderUseCase;

    @BeforeEach
    void setUp() {
        assignOrderUseCase = new AssignOrderUseCase(orderPersistencePort, employeeClientPort, traceabilityRecorder);
    }

    private OrderModel createTestOrder(Long orderId, Long restaurantId, OrderStatus status) {
        OrderModel order = new OrderModel();
        order.setId(orderId);
        order.setRestaurantId(restaurantId);
        order.setStatus(status);
        order.setCustomerId(10L);
        return order;
    }

    @Test
    void shouldAssignOrderSuccessfully() {
        Long orderId = 1L;
        Long employeeId = 5L;
        Long restaurantId = 10L;
        OrderModel pendingOrder = createTestOrder(orderId, restaurantId, OrderStatus.PENDIENTE);

        final String PREVIOUS_STATUS = OrderStatus.PENDIENTE.toString();

        when(employeeClientPort.getUserRestaurantId(employeeId)).thenReturn(restaurantId);
        when(orderPersistencePort.getOrderById(orderId)).thenReturn(pendingOrder);
        when(orderPersistencePort.saveOrder(any(OrderModel.class))).thenAnswer(i -> i.getArgument(0));

        OrderModel assignedOrder = assignOrderUseCase.assignOrder(orderId, employeeId);

        assertNotNull(assignedOrder);
        assertEquals(employeeId, assignedOrder.getChefId());
        assertEquals(OrderStatus.EN_PREPARACION, assignedOrder.getStatus());

        verify(orderPersistencePort, times(1)).saveOrder(pendingOrder);
        verify(traceabilityRecorder, times(1)).recordTrace(assignedOrder, PREVIOUS_STATUS, employeeId);
        verify(employeeClientPort, times(1)).getUserRestaurantId(employeeId);
        verify(orderPersistencePort, times(1)).getOrderById(orderId);
    }

    @Test
    void shouldThrowExceptionWhenEmployeeIsNotAssigned() {
        Long orderId = 1L;
        Long employeeId = 5L;

        when(employeeClientPort.getUserRestaurantId(employeeId)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            assignOrderUseCase.assignOrder(orderId, employeeId);
        });
        assertEquals(DomainErrorMessages.EMPLOYEE_NOT_ASSIGNED.getMessage(), ex.getMessage());

        verify(employeeClientPort, times(1)).getUserRestaurantId(employeeId);
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFound() {
        Long orderId = 1L;
        Long employeeId = 5L;
        Long restaurantId = 10L;

        when(employeeClientPort.getUserRestaurantId(employeeId)).thenReturn(restaurantId);
        when(orderPersistencePort.getOrderById(orderId)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            assignOrderUseCase.assignOrder(orderId, employeeId);
        });
        assertEquals(DomainErrorMessages.ORDER_NOT_FOUND.format(orderId), ex.getMessage());

        verify(orderPersistencePort, times(1)).getOrderById(orderId);
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }

    @Test
    void shouldThrowExceptionWhenEmployeeDoesNotBelongToRestaurant() {
        Long orderId = 1L;
        Long employeeId = 5L;
        Long employeeRestaurantId = 10L;
        Long orderRestaurantId = 20L;
        OrderModel order = createTestOrder(orderId, orderRestaurantId, OrderStatus.PENDIENTE);

        when(employeeClientPort.getUserRestaurantId(employeeId)).thenReturn(employeeRestaurantId);
        when(orderPersistencePort.getOrderById(orderId)).thenReturn(order);

        DomainException ex = assertThrows(DomainException.class, () -> {
            assignOrderUseCase.assignOrder(orderId, employeeId);
        });
        assertEquals(DomainErrorMessages.EMPLOYEE_NOT_FROM_THIS_RESTAURANT.getMessage(), ex.getMessage());

        verify(orderPersistencePort, times(1)).getOrderById(orderId);
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }

    @Test
    void shouldThrowExceptionWhenOrderIsNotInPendingState() {
        Long orderId = 1L;
        Long employeeId = 5L;
        Long restaurantId = 10L;
        OrderModel order = createTestOrder(orderId, restaurantId, OrderStatus.EN_PREPARACION);

        when(employeeClientPort.getUserRestaurantId(employeeId)).thenReturn(restaurantId);
        when(orderPersistencePort.getOrderById(orderId)).thenReturn(order);

        DomainException ex = assertThrows(DomainException.class, () -> {
            assignOrderUseCase.assignOrder(orderId, employeeId);
        });
        assertEquals(DomainErrorMessages.ORDER_NOT_IN_PENDING_STATE.getMessage(), ex.getMessage());

        verify(orderPersistencePort, times(1)).getOrderById(orderId);
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }
}