package co.com.pragma.infrastructure.out.jpa.adapter;

import co.com.pragma.domain.spi.ICategoryPersistencePort;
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
                .map(category -> category.getId())
                .orElse(null);
    }
}
