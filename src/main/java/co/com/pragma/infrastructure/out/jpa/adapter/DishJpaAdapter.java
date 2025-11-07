package co.com.pragma.infrastructure.out.jpa.adapter;

import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.infrastructure.out.jpa.entity.DishEntity;
import co.com.pragma.infrastructure.out.jpa.mapper.IDishEntityMapper;
import co.com.pragma.infrastructure.out.jpa.repository.IDishRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DishJpaAdapter implements IDishPersistencePort {

    private final IDishRepository dishRepository;
    private final IDishEntityMapper dishEntityMapper;

    @Override
    public DishModel saveDish(DishModel dishModel) {
        DishEntity entity = dishRepository.save(dishEntityMapper.toEntity(dishModel));
        return dishEntityMapper.toModel(entity);
    }

    @Override
    public DishModel getDishById(Long id) {
        return dishRepository.findById(id)
                .map(dishEntityMapper::toModel)
                .orElse(null);
    }
}

