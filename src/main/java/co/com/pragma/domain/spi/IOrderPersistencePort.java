package co.com.pragma.domain.spi;

import co.com.pragma.domain.model.OrderModel;

public interface IOrderPersistencePort {
    OrderModel saveOrder(OrderModel orderModel);
    boolean existsActiveOrderForCustomer(Long customerId);
}
