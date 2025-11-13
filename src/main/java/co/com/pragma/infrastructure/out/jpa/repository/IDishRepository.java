package co.com.pragma.infrastructure.out.jpa.repository;

import co.com.pragma.infrastructure.out.jpa.entity.DishEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IDishRepository extends JpaRepository<DishEntity, Long> {
    Page<DishEntity> findByRestaurantIdAndActive(Long restaurantId, Boolean active, Pageable pageable);
    Page<DishEntity> findByRestaurantIdAndCategoryIdAndActive(Long restaurantId, Long categoryId, Boolean active, Pageable pageable);

}

