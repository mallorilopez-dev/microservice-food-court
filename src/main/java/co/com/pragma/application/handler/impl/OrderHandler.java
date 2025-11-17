package co.com.pragma.application.handler.impl;

import co.com.pragma.application.dto.request.OrderRequestDto;
import co.com.pragma.application.dto.response.OrderResponseDto;
import co.com.pragma.application.handler.IOrderHandler;
import co.com.pragma.application.mapper.IOrderRequestMapper;
import co.com.pragma.application.mapper.IOrderResponseMapper;
import co.com.pragma.domain.api.*;
import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderHandler implements IOrderHandler {

    private final ICreateOrderServicePort createOrderServicePort;
    private final IOrderRequestMapper orderRequestMapper;
    private final IOrderResponseMapper orderResponseMapper;
    private final IListOrdersServicePort listOrdersServicePort;
    private final IAssignOrderServicePort assignOrderServicePort;
    private final IOrderReadyServicePort orderReadyServicePort;
    private final IOrderDeliverServicePort orderDeliverServicePort;
    private final IOrderCancelServicePort orderCancelServicePort;

    @Override
    public OrderResponseDto createOrder(OrderRequestDto orderRequestDto) {
        OrderModel orderModel = orderRequestMapper.toModel(orderRequestDto);
        Long customerIdFromToken = getUserIdFromToken();
        orderModel.setCustomerId(customerIdFromToken);

        OrderModel savedOrder = createOrderServicePort.saveOrder(orderModel);

        return orderResponseMapper.toResponse(savedOrder);
    }

    @Override
    public PaginationResponse<OrderResponseDto> listOrdersByStatus(String status, PaginationRequest request) {
        Long employeeIdFromToken = getUserIdFromToken();
        PaginationResponse<OrderModel> modelPage = listOrdersServicePort.listOrdersByStatus(
                status,
                request,
                employeeIdFromToken
        );

        return modelPage.map(orderResponseMapper::toResponse);
    }

    @Override
    public OrderResponseDto assignOrder(Long orderId) {
        Long employeeIdFromToken = getUserIdFromToken();
        OrderModel updatedOrder = assignOrderServicePort.assignOrder(orderId, employeeIdFromToken);

        return orderResponseMapper.toResponse(updatedOrder);
    }

    @Override
    public OrderResponseDto setOrderReady(Long orderId) {
        OrderModel updatedOrder = orderReadyServicePort.setOrderReady(orderId);
        return orderResponseMapper.toResponse(updatedOrder);
    }

    @Override
    public OrderResponseDto deliverOrder(Long orderId, String pinSeguridad) {
        OrderModel deliveredOrder = orderDeliverServicePort.deliverOrder(orderId, pinSeguridad);
        return orderResponseMapper.toResponse(deliveredOrder);
    }

    @Override
    public OrderResponseDto cancelOrder(Long orderId) {
        Long customerIdFromToken = getUserIdFromToken();
        OrderModel deliveredOrder = orderCancelServicePort.cancelOrder(orderId, customerIdFromToken);
        return orderResponseMapper.toResponse(deliveredOrder);
    }

    private Long getUserIdFromToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException("Usuario no autenticado");
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof Long)) {
            throw new IllegalStateException("El 'principal' de autenticación no es de tipo Long.");
        }

        return (Long) principal;
    }
}
