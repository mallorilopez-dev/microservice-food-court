package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IAssignOrderServicePort;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;



public class AssignOrderUseCase implements IAssignOrderServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IUserClientPort employeeClientPort;
    private final TraceabilityRecorder traceabilityRecorder;

    public AssignOrderUseCase(IOrderPersistencePort orderPersistencePort, IUserClientPort employeeClientPort, TraceabilityRecorder traceabilityRecorder) {
        this.orderPersistencePort = orderPersistencePort;
        this.employeeClientPort = employeeClientPort;
        this.traceabilityRecorder = traceabilityRecorder;
    }

    @Override
    public OrderModel assignOrder(Long orderId, Long employeeId) {

        Long employeeRestaurantId = employeeClientPort.getUserRestaurantId(employeeId);
        if (employeeRestaurantId == null) {
            throw new DomainException(DomainErrorMessages.EMPLOYEE_NOT_ASSIGNED);
        }

        OrderModel order = orderPersistencePort.getOrderById(orderId);
        if (order == null) {
            throw new DomainException(DomainErrorMessages.ORDER_NOT_FOUND.format(orderId));
        }

        if (!order.getRestaurantId().equals(employeeRestaurantId)) {
            throw new DomainException(DomainErrorMessages.EMPLOYEE_NOT_FROM_THIS_RESTAURANT);
        }

        if (!order.getStatus().equals(OrderStatus.PENDIENTE)) {
            throw new DomainException(DomainErrorMessages.ORDER_NOT_IN_PENDING_STATE);
        }

        String previousStatus = order.getStatus().toString();

        order.setChefId(employeeId);
        order.setStatus(OrderStatus.EN_PREPARACION);

        OrderModel savedOrder = orderPersistencePort.saveOrder(order);

        traceabilityRecorder.recordTrace(savedOrder, previousStatus, employeeId);

        return savedOrder;
    }
}
