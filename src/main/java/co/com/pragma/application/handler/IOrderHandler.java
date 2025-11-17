package co.com.pragma.application.handler;

import co.com.pragma.application.dto.request.OrderRequestDto;
import co.com.pragma.application.dto.response.OrderResponseDto;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;

public interface IOrderHandler {
    OrderResponseDto createOrder(OrderRequestDto orderRequestDto);
    PaginationResponse<OrderResponseDto> listOrdersByStatus( String status, PaginationRequest request);
    OrderResponseDto assignOrder(Long orderId);
    OrderResponseDto setOrderReady(Long orderId);
    OrderResponseDto deliverOrder(Long orderId, String pinSeguridad);
    OrderResponseDto cancelOrder(Long orderId);
}
