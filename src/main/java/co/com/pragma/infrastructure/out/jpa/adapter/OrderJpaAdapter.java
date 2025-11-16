package co.com.pragma.infrastructure.out.jpa.adapter;

import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.infrastructure.out.jpa.entity.OrderEntity;
import co.com.pragma.infrastructure.out.jpa.mapper.IOrderEntityMapper;
import co.com.pragma.infrastructure.out.jpa.repository.IOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class OrderJpaAdapter implements IOrderPersistencePort {

    private final IOrderRepository orderRepository;
    private final IOrderEntityMapper orderEntityMapper;

    @Override
    public OrderModel saveOrder(OrderModel orderModel) {

        OrderEntity orderEntity = orderEntityMapper.toEntity(orderModel);

        if (orderEntity.getItems() != null) {
            orderEntity.getItems().forEach(item -> item.setOrder(orderEntity));
        }

        OrderEntity savedEntity = orderRepository.save(orderEntity);
        return orderEntityMapper.toModel(savedEntity);
    }

    @Override
    public boolean existsActiveOrderForCustomer(Long customerId) {
        return orderRepository.existsActiveOrderForCustomer(customerId);
    }

    @Override
    public PaginationResponse<OrderModel> listOrdersByRestaurantAndStatus(
            Long restaurantId, OrderStatus status, PaginationRequest request) {

        Pageable pageable = PageRequest.of(
                request.getPageNumber(),
                request.getPageSize(),
                Sort.by("date").ascending()
        );

        Page<OrderEntity> entityPage = orderRepository.findByRestaurantIdAndStatus(
                restaurantId,
                status,
                pageable
        );

        return translatePageToPaginationResponse(entityPage);
    }

    @Override
    public OrderModel getOrderById(Long orderId) {
        OrderEntity entity = orderRepository.findById(orderId).orElse(null);

        if (entity == null) {
            return null;
        }

        return orderEntityMapper.toModel(entity);
    }

    /**
     * Método helper privado para traducir Page<Entity> a PaginationResponse<Model>
     */
    private PaginationResponse<OrderModel> translatePageToPaginationResponse(Page<OrderEntity> entityPage) {
        List<OrderModel> modelList = entityPage.getContent().stream()
                .map(orderEntityMapper::toModel)
                .collect(Collectors.toList());

        PaginationResponse<OrderModel> response = new PaginationResponse<>();
        response.setContent(modelList);
        response.setTotalPages(entityPage.getTotalPages());
        response.setTotalElements(entityPage.getTotalElements());
        response.setSize(entityPage.getSize());
        response.setNumber(entityPage.getNumber());

        return response;
    }
}
