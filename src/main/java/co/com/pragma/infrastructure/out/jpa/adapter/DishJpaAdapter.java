package co.com.pragma.infrastructure.out.jpa.adapter;

import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import co.com.pragma.domain.spi.IDishPersistencePort;
import co.com.pragma.infrastructure.out.jpa.entity.DishEntity;
import co.com.pragma.infrastructure.out.jpa.mapper.IDishEntityMapper;
import co.com.pragma.infrastructure.out.jpa.repository.IDishRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.stream.Collectors;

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

    @Override
    public PaginationResponse<DishModel> listDishesByRestaurant(Long restaurantId, PaginationRequest request) {

        Pageable pageable = PageRequest.of(
                request.getPageNumber(),
                request.getPageSize(),
                Sort.by("name").ascending()
        );

        // 2. Llamar al repositorio (solo por restaurante)
        Page<DishEntity> entityPage = dishRepository.findByRestaurantIdAndActive(restaurantId, true, pageable);

        // 3. Traducir la respuesta a nuestro POJO
        return translatePageToPaginationResponse(entityPage);
    }

    @Override
    public PaginationResponse<DishModel> listDishesByRestaurantAndCategory(Long restaurantId, Long categoryId, PaginationRequest request) {

        // 1. Crear el Pageable de Spring (ordenado por nombre)
        Pageable pageable = PageRequest.of(
                request.getPageNumber(),
                request.getPageSize(),
                Sort.by("name").ascending()
        );

        // 2. Llamar al repositorio (con filtro de categoría)
        Page<DishEntity> entityPage = dishRepository.findByRestaurantIdAndCategoryIdAndActive(
                restaurantId,
                categoryId,
                true,
                pageable
        );

        // 3. Traducir la respuesta
        return translatePageToPaginationResponse(entityPage);
    }

    /**
     * Método helper privado para no repetir código.
     * Traduce un Page<Entity> de Spring a un PaginationResponse<Model> de Dominio.
     */
    private PaginationResponse<DishModel> translatePageToPaginationResponse(Page<DishEntity> entityPage) {
        List<DishModel> modelList = entityPage.getContent().stream()
                .map(dishEntityMapper::toModel)
                .collect(Collectors.toList());

        PaginationResponse<DishModel> response = new PaginationResponse<>();
        response.setContent(modelList);
        response.setTotalPages(entityPage.getTotalPages());
        response.setTotalElements(entityPage.getTotalElements());
        response.setSize(entityPage.getSize());
        response.setNumber(entityPage.getNumber());

        return response;
    }
}

