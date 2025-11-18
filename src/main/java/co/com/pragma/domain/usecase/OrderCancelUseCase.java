package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IOrderCancelServicePort;
import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.model.UserSummaryModel;
import co.com.pragma.domain.spi.IMessagingClientPort;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.domain.util.DomainConstants;

public class OrderCancelUseCase implements IOrderCancelServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IUserClientPort userClientPort;
    private final IMessagingClientPort messagingClientPort;
    private final TraceabilityRecorder traceabilityRecorder;

    public OrderCancelUseCase(IOrderPersistencePort orderPersistencePort, IUserClientPort userClientPort, IMessagingClientPort messagingClientPort, TraceabilityRecorder traceabilityRecorder) {
        this.orderPersistencePort = orderPersistencePort;
        this.userClientPort = userClientPort;
        this.messagingClientPort = messagingClientPort;
        this.traceabilityRecorder = traceabilityRecorder;
    }

    @Override
    public OrderModel cancelOrder(Long orderId, Long customerIdFromToken) {

        OrderModel order = orderPersistencePort.getOrderById(orderId);
        if (order == null) {
            throw new DomainException(DomainErrorMessages.ORDER_NOT_FOUND.format(orderId));
        }

        if(!order.getCustomerId().equals(customerIdFromToken)) {
            throw new DomainException(DomainErrorMessages.ORDER_NOT_OWNED_BY_CUSTOMER);
        }

        UserSummaryModel user = userClientPort.getUserById(order.getCustomerId());

        if (user == null || user.getPhone() == null || user.getPhone().isEmpty()) {
            throw new DomainException(DomainErrorMessages.CLIENT_HAS_NO_PHONE);
        }

        if (!OrderStatus.PENDIENTE.equals(order.getStatus())) {
            String message = DomainConstants.ORDER_NOT_CANCEL_SMS_TEMPLATE.getMessage();
            messagingClientPort.sendSms(user.getPhone(), message);
            throw new DomainException(DomainErrorMessages.ORDER_NOT_IN_PENDING_TO_CANCEL);
        }

        String previousStatus = order.getStatus().toString();
        order.setStatus(OrderStatus.CANCELADO);

        OrderModel savedOrder = orderPersistencePort.saveOrder(order);

        traceabilityRecorder.recordTrace(savedOrder, previousStatus, order.getChefId());

        return savedOrder;
    }
}
