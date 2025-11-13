package co.com.pragma.infrastructure.out.jpa.adapter;

import co.com.pragma.domain.spi.ICategoryPersistencePort;
import co.com.pragma.infrastructure.out.jpa.entity.CategoryEntity;
import co.com.pragma.infrastructure.out.jpa.repository.ICategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoryJpaAdapter implements ICategoryPersistencePort {

    private final ICategoryRepository categoryRepository;

    @Override
    public Long getCategoryIdByName(String name) {
        return categoryRepository.findByNameIgnoreCase(name)
                .map(CategoryEntity::getId)
                .orElse(null);
    }

    @Override
    public Long getCategoryIdById(Long id) {
        return categoryRepository.findById(id)
                .map(CategoryEntity::getId)
                .orElse(null);
    }
}
