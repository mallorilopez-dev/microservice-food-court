package co.com.pragma.domain.spi;

import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;

public interface IOrderPersistencePort {
    OrderModel saveOrder(OrderModel orderModel);
    boolean existsActiveOrderForCustomer(Long customerId);
    PaginationResponse<OrderModel> listOrdersByRestaurantAndStatus(Long restaurantId, OrderStatus status, PaginationRequest request);
    OrderModel getOrderById(Long orderId);
}
