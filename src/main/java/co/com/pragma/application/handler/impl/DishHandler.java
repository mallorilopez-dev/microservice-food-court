package co.com.pragma.application.handler.impl;

import co.com.pragma.application.dto.request.DishRequestDto;
import co.com.pragma.application.dto.request.DishUpdateRequestDto;
import co.com.pragma.application.dto.request.UpdateStatusDishRequestDto;
import co.com.pragma.application.dto.response.DishListResponseDto;
import co.com.pragma.application.dto.response.DishResponseDto;
import co.com.pragma.application.handler.IDishHandler;
import co.com.pragma.application.mapper.IDishRequestMapper;
import co.com.pragma.application.mapper.IDishResponseMapper;
import co.com.pragma.application.mapper.IListDishResponseMapper;
import co.com.pragma.domain.api.ICreateDishServicePort;
import co.com.pragma.domain.api.IListDishesServicePort;
import co.com.pragma.domain.api.IUpdateDishServicePort;
import co.com.pragma.domain.api.IUpdateStatusDishServicePort;
import co.com.pragma.domain.model.DishModel;
import co.com.pragma.domain.model.pagination.PaginationRequest;
import co.com.pragma.domain.model.pagination.PaginationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DishHandler implements IDishHandler {

    private final ICreateDishServicePort iCreateDishServicePort;
    private final IUpdateDishServicePort iUpdateDishServicePort;
    private final IDishRequestMapper dishRequestMapper;
    private final IDishResponseMapper dishResponseMapper;
    private final IUpdateStatusDishServicePort iUpdateStatusDishServicePort;
    private final IListDishesServicePort iListDishesServicePort;
    private final IListDishResponseMapper ilistDishResponseMapper;

    @Override
    public DishResponseDto saveDish(DishRequestDto dishRequestDto) {
        DishModel model = dishRequestMapper.toModel(dishRequestDto);
        Long ownerIdFromToken = getUserIdFromToken();
        DishModel saved = iCreateDishServicePort.saveDish(model, ownerIdFromToken);
        return dishResponseMapper.toResponse(saved);
    }

    @Override
    public DishResponseDto updateDish(Long id, DishUpdateRequestDto dishUpdateRequestDto) {
        DishModel model = dishRequestMapper.toModel(dishUpdateRequestDto);
        Long ownerIdFromToken = getUserIdFromToken();
        DishModel updated = iUpdateDishServicePort.updateDish(id, model, ownerIdFromToken);
        return dishResponseMapper.toResponse(updated);
    }

    @Override
    public DishResponseDto updateStatusDish(Long id, Boolean newActiveStatus) {
        Long ownerIdFromToken = getUserIdFromToken();
        DishModel updated = iUpdateStatusDishServicePort.updateStatusDish(id, newActiveStatus, ownerIdFromToken);
        return dishResponseMapper.toResponse(updated);
    }

    @Override
    public PaginationResponse<DishListResponseDto> listDishes(Long restaurantId, Long categoryId, PaginationRequest request) {
        PaginationResponse<DishModel> modelPage = iListDishesServicePort.listDishes(
                restaurantId,
                categoryId,
                request
        );

        //Mapea la página de Modelos a DishListResponseDto
        return modelPage.map(ilistDishResponseMapper::toResponse);
    }


    private Long getUserIdFromToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException("Usuario no autenticado");
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof Long)) {
            throw new IllegalStateException("El 'principal' de autenticación no es de tipo Long.");
        }

        return (Long) principal;
    }
}

