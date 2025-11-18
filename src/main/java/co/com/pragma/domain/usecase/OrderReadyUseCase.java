package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IOrderReadyServicePort;
import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.model.UserSummaryModel;
import co.com.pragma.domain.spi.IMessagingClientPort;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.domain.util.DomainConstants;


public class OrderReadyUseCase implements IOrderReadyServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IUserClientPort userClientPort;
    private final IMessagingClientPort messagingClientPort;
    private final TraceabilityRecorder traceabilityRecorder;

    public OrderReadyUseCase(IOrderPersistencePort orderPersistencePort, IUserClientPort userClientPort, IMessagingClientPort messagingClientPort, TraceabilityRecorder traceabilityRecorder) {
        this.orderPersistencePort = orderPersistencePort;
        this.userClientPort = userClientPort;
        this.messagingClientPort = messagingClientPort;
        this.traceabilityRecorder = traceabilityRecorder;
    }

    @Override
    public OrderModel setOrderReady(Long orderId) {

        OrderModel order = orderPersistencePort.getOrderById(orderId);
        if (order == null) {
            throw new DomainException(DomainErrorMessages.ORDER_NOT_FOUND.format(orderId));
        }

        if (!OrderStatus.EN_PREPARACION.equals(order.getStatus())) {
            throw new DomainException(DomainErrorMessages.ORDER_NOT_IN_PREPARATION);
        }

        UserSummaryModel user = userClientPort.getUserById(order.getCustomerId());

        if (user == null || user.getPhone() == null || user.getPhone().isEmpty()) {
            throw new DomainException(DomainErrorMessages.CLIENT_HAS_NO_PHONE);
        }

        String pin = generateSecurityPin();
        order.setSecurityPin(pin);

        String previousStatus = order.getStatus().toString();
        order.setStatus(OrderStatus.LISTO);

        OrderModel savedOrder = orderPersistencePort.saveOrder(order);

        String message = DomainConstants.ORDER_READY_SMS_TEMPLATE.format(pin);
        messagingClientPort.sendSms(user.getPhone(), message);

        traceabilityRecorder.recordTrace(savedOrder, previousStatus, order.getChefId());

        return savedOrder;
    }

    private String generateSecurityPin() {
        return java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
