package co.com.pragma.domain.api;

import co.com.pragma.domain.model.OrderModel;

public interface IAssignOrderServicePort {
    OrderModel assignOrder(Long orderId, Long employeeId);
}
