package co.com.pragma.infrastructure.out.jpa.repository;

import co.com.pragma.infrastructure.out.jpa.entity.RestaurantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRestaurantRepository extends JpaRepository<RestaurantEntity, Long> {
    boolean existsByNit(String nit);
    boolean existsByIdAndOwnerId(Long restaurantId, Long ownerId);
}
