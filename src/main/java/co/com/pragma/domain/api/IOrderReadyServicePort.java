package co.com.pragma.domain.api;

import co.com.pragma.domain.model.OrderModel;

public interface IOrderReadyServicePort {
    OrderModel setOrderReady(Long orderId);
}
