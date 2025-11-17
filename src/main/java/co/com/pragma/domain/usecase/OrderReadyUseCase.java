package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IOrderReadyServicePort;
import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.spi.IMessagingClientPort;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.domain.util.DomainConstants;
import co.com.pragma.infrastructure.out.feign.dto.UserResponseDto;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OrderReadyUseCase implements IOrderReadyServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IUserClientPort userClientPort;
    private final IMessagingClientPort messagingClientPort;

    @Override
    public OrderModel setOrderReady(Long orderId) {

        OrderModel order = orderPersistencePort.getOrderById(orderId);
        if (order == null) {
            throw new DomainException(DomainErrorMessages.ORDER_NOT_FOUND.format(orderId));
        }

        if (!OrderStatus.EN_PREPARACION.equals(order.getStatus())) {
            throw new DomainException(DomainErrorMessages.ORDER_NOT_IN_PREPARATION);
        }

        UserResponseDto user = userClientPort.getUserById(order.getCustomerId());

        if (user == null || user.getPhone() == null || user.getPhone().isEmpty()) {
            throw new DomainException(DomainErrorMessages.CLIENT_HAS_NO_PHONE);
        }

        String pin = generateSecurityPin();
        order.setSecurityPin(pin);

        order.setStatus(OrderStatus.LISTO);

        OrderModel savedOrder = orderPersistencePort.saveOrder(order);

        String message = DomainConstants.ORDER_READY_SMS_TEMPLATE.format(pin);

        messagingClientPort.sendSms(user.getPhone(), message);

        return savedOrder;
    }

    private String generateSecurityPin() {
        return java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
