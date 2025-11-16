package co.com.pragma.infrastructure.out.jpa.repository;

import co.com.pragma.domain.model.OrderStatus;
import co.com.pragma.infrastructure.out.jpa.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IOrderRepository extends JpaRepository<OrderEntity, Long> {

    /**
     * Verifica si un cliente tiene pedidos en estado
     * PENDIENTE, EN_PREPARACION o LISTO.
     */
    @Query("SELECT CASE WHEN COUNT(o) > 0 THEN TRUE ELSE FALSE END " +
            "FROM OrderEntity o " +
            "WHERE o.customerId = :customerId AND o.status IN ('PENDIENTE', 'EN_PREPARACION', 'LISTO')")
    boolean existsActiveOrderForCustomer(@Param("customerId") Long customerId);

    Page<OrderEntity> findByRestaurantIdAndStatus(
            Long restaurantId,
            OrderStatus status,
            Pageable pageable
    );
}
