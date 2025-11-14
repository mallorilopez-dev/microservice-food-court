package co.com.pragma.domain.api;

import co.com.pragma.domain.model.OrderModel;

public interface ICreateOrderServicePort {
    OrderModel saveOrder(OrderModel orderModel);
}
