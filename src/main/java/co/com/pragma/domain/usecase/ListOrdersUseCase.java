package co.com.pragma.domain.usecase;

import co.com.pragma.domain.api.IListOrdersServicePort;
import co.com.pragma.domain.exception.DomainErrorMessages;
import co.com.pragma.domain.exception.DomainException;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.domain.spi.IUserClientPort;

public class ListOrdersUseCase implements IListOrdersServicePort {

    private final IOrderPersistencePort orderPersistencePort;
    private final IUserClientPort employeeClientPort;

    public ListOrdersUseCase(IOrderPersistencePort orderPersistencePort, IUserClientPort employeeClientPort) {
        this.orderPersistencePort = orderPersistencePort;
        this.employeeClientPort = employeeClientPort;
    }

    @Override
    public PaginationResponse<OrderModel> listOrdersByStatus(String status, PaginationRequest request, Long employeeId) {

        if (status == null) {
            throw new DomainException(DomainErrorMessages.STATUS_IS_REQUIRED);
        }

        Long restaurantId = employeeClientPort.getUserRestaurantId(employeeId);

        if (restaurantId == null) {
            throw new DomainException(DomainErrorMessages.EMPLOYEE_NOT_ASSIGNED);
        }

        OrderStatus statusEnum;
        try {
            statusEnum = OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DomainException(DomainErrorMessages.INVALID_STATUS.format(status));
        }

        return orderPersistencePort.listOrdersByRestaurantAndStatus(restaurantId, statusEnum, request);
    }
}
