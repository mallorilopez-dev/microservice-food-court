package co.com.pragma.infrastructure.out.jpa.repository;

import co.com.pragma.infrastructure.out.jpa.entity.DishEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IDishRepository extends JpaRepository<DishEntity, Long> {
}

