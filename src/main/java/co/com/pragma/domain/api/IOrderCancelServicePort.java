package co.com.pragma.domain.api;

import co.com.pragma.domain.model.OrderModel;

public interface IOrderCancelServicePort {
    OrderModel cancelOrder(Long orderId, Long customerIdFromToken);
}
