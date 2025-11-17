package co.com.pragma.domain.api;

import co.com.pragma.domain.model.OrderModel;

public interface IOrderDeliverServicePort {
    OrderModel deliverOrder(Long orderId, String pinSeguridad);
}
