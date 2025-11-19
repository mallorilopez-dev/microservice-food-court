package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderDeliverUseCaseTest {

    @Mock
    private IOrderPersistencePort orderPersistencePort;
    @Mock
    private TraceabilityRecorder traceabilityRecorder;

    private OrderDeliverUseCase orderDeliverUseCase;

    @BeforeEach
    void setUp() {
        orderDeliverUseCase = new OrderDeliverUseCase(orderPersistencePort, traceabilityRecorder);
    }

    @Test
    void shouldDeliverOrderSuccessfully() {
        Long orderId = 1L;
        String correctPin = "123456";
        Long chefId = 5L;

        OrderModel orderReady = new OrderModel();
        orderReady.setId(orderId);
        orderReady.setStatus(OrderStatus.LISTO);
        orderReady.setSecurityPin(correctPin);
        orderReady.setChefId(chefId);

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(orderReady);
        when(orderPersistencePort.saveOrder(any(OrderModel.class))).thenAnswer(i -> i.getArgument(0));

        OrderModel deliveredOrder = orderDeliverUseCase.deliverOrder(orderId, correctPin);

        assertNotNull(deliveredOrder);
        assertEquals(OrderStatus.ENTREGADO, deliveredOrder.getStatus());

        verify(orderPersistencePort).getOrderById(orderId);
        verify(orderPersistencePort).saveOrder(argThat(order ->
                order.getStatus().equals(OrderStatus.ENTREGADO)
        ));
        verify(traceabilityRecorder, times(1)).recordTrace(
                deliveredOrder,
                OrderStatus.LISTO.toString(),
                chefId
        );
        verify(orderPersistencePort).getOrderById(orderId);
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFound() {
        Long orderId = 99L;
        String pin = "123456";

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            orderDeliverUseCase.deliverOrder(orderId, pin);
        });

        assertEquals(DomainErrorMessages.ORDER_NOT_FOUND.format(orderId), ex.getMessage());

        verify(orderPersistencePort).getOrderById(orderId);
        verify(orderPersistencePort, never()).saveOrder(any());
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }

    @Test
    void shouldThrowExceptionWhenOrderIsNotReady() {
        Long orderId = 1L;
        String pin = "123456";

        OrderModel orderNotReady = new OrderModel();
        orderNotReady.setId(orderId);
        orderNotReady.setStatus(OrderStatus.EN_PREPARACION);
        orderNotReady.setSecurityPin(pin);

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(orderNotReady);

        DomainException ex = assertThrows(DomainException.class, () -> {
            orderDeliverUseCase.deliverOrder(orderId, pin);
        });

        assertEquals(DomainErrorMessages.ORDER_NOT_READY_FOR_DELIVERY.getMessage(), ex.getMessage());

        verify(orderPersistencePort).getOrderById(orderId);
        verify(orderPersistencePort, never()).saveOrder(any());
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }

    @Test
    void shouldThrowExceptionWhenPinIsInvalid() {
        Long orderId = 1L;
        String correctPin = "123456";
        String wrongPin = "000000";

        OrderModel orderReady = new OrderModel();
        orderReady.setId(orderId);
        orderReady.setStatus(OrderStatus.LISTO);
        orderReady.setSecurityPin(correctPin);

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(orderReady);

        DomainException ex = assertThrows(DomainException.class, () -> {
            orderDeliverUseCase.deliverOrder(orderId, wrongPin);
        });

        assertEquals(DomainErrorMessages.INVALID_SECURITY_PIN.getMessage(), ex.getMessage());

        verify(orderPersistencePort).getOrderById(orderId);
        verify(orderPersistencePort, never()).saveOrder(any());
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }
}
