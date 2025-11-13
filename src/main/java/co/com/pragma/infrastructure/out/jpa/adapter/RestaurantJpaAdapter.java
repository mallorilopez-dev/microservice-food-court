package co.com.pragma.infrastructure.out.jpa.adapter;

import co.com.pragma.domain.model.RestaurantModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import co.com.pragma.domain.spi.IRestaurantPersistencePort;
import co.com.pragma.infrastructure.out.jpa.entity.RestaurantEntity;
import co.com.pragma.infrastructure.out.jpa.mapper.IRestaurantEntityMapper;
import co.com.pragma.infrastructure.out.jpa.repository.IRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class RestaurantJpaAdapter implements IRestaurantPersistencePort {

    private final IRestaurantRepository restaurantRepository;
    private final IRestaurantEntityMapper restaurantEntityMapper;

    @Override
    public RestaurantModel saveRestaurant(RestaurantModel restaurantModel) {
        RestaurantEntity restaurantEntity = restaurantRepository.save(restaurantEntityMapper.toEntity(restaurantModel));
        return restaurantEntityMapper.toModel(restaurantEntity);
    }

    @Override
    public Boolean existsByNit(String nit) {
        return restaurantRepository.existsByNit(nit);
    }

    @Override
    public RestaurantModel getRestaurantById(Long id) {
        return restaurantEntityMapper.toModel(restaurantRepository.findById(id).orElse(null));
    }

    @Override
    public Boolean existsByOwnerIdAndRestaurantId(Long ownerId, Long restaurantId) {
        return restaurantRepository.existsByIdAndOwnerId(restaurantId, ownerId);
    }

    @Override
    public PaginationResponse<RestaurantModel> listAllRestaurants(PaginationRequest request) {

        Pageable pageable = PageRequest.of(
                request.getPageNumber(),
                request.getPageSize(),
                Sort.by("name").ascending()
        );

        Page<RestaurantEntity> entityPage = restaurantRepository.findAll(pageable);

        // Mapea la lista de contenido
        List<RestaurantModel> modelList = entityPage.getContent().stream()
                .map(restaurantEntityMapper::toModel)
                .collect(Collectors.toList());

        // paginador personalizado
        PaginationResponse<RestaurantModel> response = new PaginationResponse<>();
        response.setContent(modelList);
        response.setTotalPages(entityPage.getTotalPages());
        response.setTotalElements(entityPage.getTotalElements());
        response.setSize(entityPage.getSize());
        response.setNumber(entityPage.getNumber());

        return response;
    }
}
