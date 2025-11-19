package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.model.UserSummaryModel;
import co.com.pragma.domain.spi.IMessagingClientPort;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderReadyUseCaseTest {

    @Mock
    private IOrderPersistencePort orderPersistencePort;
    @Mock
    private IUserClientPort userClientPort;
    @Mock
    private IMessagingClientPort messagingClientPort;
    @Mock
    private TraceabilityRecorder traceabilityRecorder;

    private OrderReadyUseCase orderReadyUseCase;

    @BeforeEach
    void setUp() {
        orderReadyUseCase = new OrderReadyUseCase(
                orderPersistencePort,
                userClientPort,
                messagingClientPort,
                traceabilityRecorder
        );
    }

    @Test
    void shouldSetOrderReadyAndSendSmsSuccessfully() {
        Long orderId = 1L;
        Long customerId = 10L;
        Long chefId = 5L;
        String clientPhone = "+573001234567";
        final String PREVIOUS_STATUS = OrderStatus.EN_PREPARACION.toString();

        OrderModel order = new OrderModel();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setStatus(OrderStatus.EN_PREPARACION);
        order.setRestaurantId(5L);
        order.setChefId(chefId);

        UserSummaryModel user = new UserSummaryModel();
        user.setId(customerId);
        user.setPhone(clientPhone);

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(order);
        when(userClientPort.getUserById(customerId)).thenReturn(user);
        when(orderPersistencePort.saveOrder(any(OrderModel.class))).thenAnswer(i -> i.getArgument(0));

        OrderModel result = orderReadyUseCase.setOrderReady(orderId);


        assertNotNull(result);
        assertEquals(OrderStatus.LISTO, result.getStatus());
        assertNotNull(result.getSecurityPin());
        assertEquals(6, result.getSecurityPin().length());
        verify(traceabilityRecorder, times(1)).recordTrace(
                result,
                PREVIOUS_STATUS,
                chefId
        );

        verify(orderPersistencePort).getOrderById(orderId);
        verify(userClientPort).getUserById(customerId);

        verify(orderPersistencePort).saveOrder(argThat(o ->
                o.getStatus().equals(OrderStatus.LISTO) && o.getSecurityPin() != null
        ));

        verify(messagingClientPort, times(1)).sendSms(eq(clientPhone), anyString());
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFound() {
        Long orderId = 99L;
        when(orderPersistencePort.getOrderById(orderId)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            orderReadyUseCase.setOrderReady(orderId);
        });

        assertEquals(DomainErrorMessages.ORDER_NOT_FOUND.format(orderId), ex.getMessage());

        verify(orderPersistencePort).getOrderById(orderId);
        verify(userClientPort, never()).getUserById(anyLong());
        verify(messagingClientPort, never()).sendSms(anyString(), anyString());
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }

    @Test
    void shouldThrowExceptionWhenOrderIsNotInPreparation() {
        Long orderId = 1L;
        OrderModel order = new OrderModel();
        order.setId(orderId);
        order.setStatus(OrderStatus.PENDIENTE);

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(order);

        DomainException ex = assertThrows(DomainException.class, () -> {
            orderReadyUseCase.setOrderReady(orderId);
        });

        assertEquals(DomainErrorMessages.ORDER_NOT_IN_PREPARATION.getMessage(), ex.getMessage());

        verify(orderPersistencePort).getOrderById(orderId);
        verify(userClientPort, never()).getUserById(anyLong());
        verify(messagingClientPort, never()).sendSms(anyString(), anyString());
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }

    @Test
    void shouldThrowExceptionWhenClientHasNoPhone() {
        Long orderId = 1L;
        Long customerId = 10L;

        OrderModel order = new OrderModel();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setStatus(OrderStatus.EN_PREPARACION);

        UserSummaryModel userNoPhone = new UserSummaryModel();
        userNoPhone.setId(customerId);
        userNoPhone.setPhone(null);

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(order);
        when(userClientPort.getUserById(customerId)).thenReturn(userNoPhone);

        DomainException ex = assertThrows(DomainException.class, () -> {
            orderReadyUseCase.setOrderReady(orderId);
        });

        assertEquals(DomainErrorMessages.CLIENT_HAS_NO_PHONE.getMessage(), ex.getMessage());

        verify(userClientPort).getUserById(customerId);
        verify(orderPersistencePort, never()).saveOrder(any());
        verify(messagingClientPort, never()).sendSms(anyString(), anyString());
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }
}
