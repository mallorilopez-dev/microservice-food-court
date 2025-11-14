package co.com.pragma.infrastructure.out.jpa.adapter;

import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.spi.IOrderPersistencePort;
import co.com.pragma.infrastructure.out.jpa.entity.OrderEntity;
import co.com.pragma.infrastructure.out.jpa.mapper.IOrderEntityMapper;
import co.com.pragma.infrastructure.out.jpa.repository.IOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class OrderJpaAdapter implements IOrderPersistencePort {

    private final IOrderRepository orderRepository;
    private final IOrderEntityMapper orderEntityMapper;

    @Override
    public OrderModel saveOrder(OrderModel orderModel) {

        OrderEntity orderEntity = orderEntityMapper.toEntity(orderModel);

        // 2. --- ¡PASO CRÍTICO DE JPA! ---
        // Arreglar la relación bidireccional antes de guardar.
        // El mapper no asignó la referencia 'order' en los 'items'.
        // Debemos hacerlo manualmente para que JPA guarde el 'id_pedido' (Foreign Key).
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
}
