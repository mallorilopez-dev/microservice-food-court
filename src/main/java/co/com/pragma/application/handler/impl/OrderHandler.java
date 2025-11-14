package co.com.pragma.application.handler.impl;

import co.com.pragma.application.dto.request.OrderRequestDto;
import co.com.pragma.application.dto.response.OrderResponseDto;
import co.com.pragma.application.handler.IOrderHandler;
import co.com.pragma.application.mapper.IOrderRequestMapper;
import co.com.pragma.application.mapper.IOrderResponseMapper;
import co.com.pragma.domain.api.ICreateOrderServicePort;
import co.com.pragma.domain.model.OrderModel;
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

    @Override
    public OrderResponseDto createOrder(OrderRequestDto orderRequestDto) {
        OrderModel orderModel = orderRequestMapper.toModel(orderRequestDto);
        Long customerIdFromToken = getUserIdFromToken();
        orderModel.setCustomerId(customerIdFromToken);

        OrderModel savedOrder = createOrderServicePort.saveOrder(orderModel);

        return orderResponseMapper.toResponse(savedOrder);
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
