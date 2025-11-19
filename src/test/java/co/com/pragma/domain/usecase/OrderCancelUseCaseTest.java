package co.com.pragma.domain.usecase;

import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.model.UserSummaryModel;
import co.com.pragma.domain.spi.IMessagingClientPort;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.domain.util.DomainConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderCancelUseCaseTest {

    @Mock
    private IOrderPersistencePort orderPersistencePort;
    @Mock
    private IUserClientPort userClientPort;
    @Mock
    private IMessagingClientPort messagingClientPort;
    @Mock
    private TraceabilityRecorder traceabilityRecorder;

    private OrderCancelUseCase orderCancelUseCase;

    @BeforeEach
    void setUp() {
        orderCancelUseCase = new OrderCancelUseCase(
                orderPersistencePort,
                userClientPort,
                messagingClientPort,
                traceabilityRecorder
        );
    }

    @Test
    void shouldCancelOrderSuccessfully() {
        Long orderId = 1L;
        Long customerId = 10L;
        String phone = "+573001234567";
        final String PREVIOUS_STATUS = OrderStatus.PENDIENTE.toString();

        OrderModel existingOrder = new OrderModel();
        existingOrder.setId(orderId);
        existingOrder.setCustomerId(customerId);
        existingOrder.setStatus(OrderStatus.PENDIENTE);

        UserSummaryModel user = new UserSummaryModel();
        user.setId(customerId);
        user.setPhone(phone);

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(existingOrder);
        when(userClientPort.getUserById(customerId)).thenReturn(user);
        when(orderPersistencePort.saveOrder(any(OrderModel.class))).thenAnswer(i -> i.getArgument(0));

        OrderModel cancelledOrder = orderCancelUseCase.cancelOrder(orderId, customerId);

        assertNotNull(cancelledOrder);
        assertEquals(OrderStatus.CANCELADO, cancelledOrder.getStatus());

        verify(orderPersistencePort).getOrderById(orderId);
        verify(userClientPort).getUserById(customerId);
        verify(orderPersistencePort).saveOrder(existingOrder);
        verify(traceabilityRecorder, times(1)).recordTrace(
                cancelledOrder,
                PREVIOUS_STATUS,
                cancelledOrder.getChefId()
        );
        verify(messagingClientPort, never()).sendSms(anyString(), anyString());
    }

    @Test
    void shouldThrowExceptionWhenOrderNotFound() {
        Long orderId = 99L;
        Long customerId = 10L;

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(null);

        DomainException ex = assertThrows(DomainException.class, () -> {
            orderCancelUseCase.cancelOrder(orderId, customerId);
        });
        assertEquals(DomainErrorMessages.ORDER_NOT_FOUND.format(orderId), ex.getMessage());

        verify(orderPersistencePort).getOrderById(orderId);
        verify(userClientPort, never()).getUserById(anyLong());
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }

    @Test
    void shouldThrowExceptionWhenUserIsNotOwner() {
        Long orderId = 1L;
        Long realOwnerId = 10L;
        Long impostorId = 99L;

        OrderModel existingOrder = new OrderModel();
        existingOrder.setId(orderId);
        existingOrder.setCustomerId(realOwnerId);

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(existingOrder);

        DomainException ex = assertThrows(DomainException.class, () -> {
            orderCancelUseCase.cancelOrder(orderId, impostorId);
        });
        assertEquals(DomainErrorMessages.ORDER_NOT_OWNED_BY_CUSTOMER.getMessage(), ex.getMessage());

        verify(userClientPort, never()).getUserById(anyLong());
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());

    }

    @Test
    void shouldThrowExceptionWhenClientHasNoPhone() {
        Long orderId = 1L;
        Long customerId = 10L;

        OrderModel existingOrder = new OrderModel();
        existingOrder.setId(orderId);
        existingOrder.setCustomerId(customerId);
        existingOrder.setStatus(OrderStatus.PENDIENTE);

        UserSummaryModel userWithoutPhone = new UserSummaryModel();
        userWithoutPhone.setId(customerId);
        userWithoutPhone.setPhone("");

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(existingOrder);
        when(userClientPort.getUserById(customerId)).thenReturn(userWithoutPhone);

        DomainException ex = assertThrows(DomainException.class, () -> {
            orderCancelUseCase.cancelOrder(orderId, customerId);
        });

        assertEquals(DomainErrorMessages.CLIENT_HAS_NO_PHONE.getMessage(), ex.getMessage());

        verify(orderPersistencePort).getOrderById(orderId);
        verify(userClientPort).getUserById(customerId);
        verify(messagingClientPort, never()).sendSms(anyString(), anyString());
        verify(orderPersistencePort, never()).saveOrder(any());
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }

    @Test
    void shouldSendSmsAndThrowExceptionWhenOrderIsNotPending() {
        Long orderId = 1L;
        Long customerId = 10L;
        String phone = "+573001234567";

        OrderModel orderInPrep = new OrderModel();
        orderInPrep.setId(orderId);
        orderInPrep.setCustomerId(customerId);
        orderInPrep.setStatus(OrderStatus.EN_PREPARACION);

        UserSummaryModel user = new UserSummaryModel();
        user.setPhone(phone);

        when(orderPersistencePort.getOrderById(orderId)).thenReturn(orderInPrep);
        when(userClientPort.getUserById(customerId)).thenReturn(user);

        DomainException ex = assertThrows(DomainException.class, () -> {
            orderCancelUseCase.cancelOrder(orderId, customerId);
        });

        assertEquals(DomainErrorMessages.ORDER_NOT_IN_PENDING_TO_CANCEL.getMessage(), ex.getMessage());

        String expectedMessage = DomainConstants.ORDER_NOT_CANCEL_SMS_TEMPLATE.getMessage();
        verify(messagingClientPort, times(1)).sendSms(phone, expectedMessage);

        verify(orderPersistencePort, never()).saveOrder(any());
        verify(traceabilityRecorder, never()).recordTrace(any(), anyString(), anyLong());
    }
}