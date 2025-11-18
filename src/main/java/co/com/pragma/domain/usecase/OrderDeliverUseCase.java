package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IOrderDeliverServicePort;
import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.spi.IOrderPersistencePort;

public class OrderDeliverUseCase implements IOrderDeliverServicePort {
    private final IOrderPersistencePort orderPersistencePort;
    private final TraceabilityRecorder traceabilityRecorder;

    public OrderDeliverUseCase(IOrderPersistencePort orderPersistencePort, TraceabilityRecorder traceabilityRecorder) {
        this.orderPersistencePort = orderPersistencePort;
        this.traceabilityRecorder = traceabilityRecorder;
    }

    @Override
    public OrderModel deliverOrder(Long orderId, String pinSeguridad) {

        OrderModel order = orderPersistencePort.getOrderById(orderId);
        if (order == null) {
            throw new DomainException(DomainErrorMessages.ORDER_NOT_FOUND.format(orderId));
        }

        if (!OrderStatus.LISTO.equals(order.getStatus())) {
            throw new DomainException(DomainErrorMessages.ORDER_NOT_READY_FOR_DELIVERY);
        }

        if (!order.getSecurityPin().equals(pinSeguridad)) {
            throw new DomainException(DomainErrorMessages.INVALID_SECURITY_PIN);
        }

        String previousStatus = order.getStatus().toString();
        order.setStatus(OrderStatus.ENTREGADO);

        OrderModel savedOrder = orderPersistencePort.saveOrder(order);

        traceabilityRecorder.recordTrace(savedOrder, previousStatus, order.getChefId());

        return savedOrder;
    }
}
