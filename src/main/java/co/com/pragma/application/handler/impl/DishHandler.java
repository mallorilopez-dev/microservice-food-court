package co.com.pragma.application.handler.impl;

import co.com.pragma.application.dto.request.DishRequestDto;
import co.com.pragma.application.dto.request.DishUpdateRequestDto;
import co.com.pragma.application.dto.response.DishResponseDto;
import co.com.pragma.application.handler.IDishHandler;
import co.com.pragma.application.mapper.IDishRequestMapper;
import co.com.pragma.application.mapper.IDishResponseMapper;
import co.com.pragma.domain.api.ICreateDishServicePort;
import co.com.pragma.domain.api.IUpdateDishServicePort;
import co.com.pragma.domain.model.DishModel;
import lombok.RequiredArgsConstructor;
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

    @Override
    public DishResponseDto saveDish(DishRequestDto dishRequestDto) {
        DishModel model = dishRequestMapper.toModel(dishRequestDto);
        DishModel saved = iCreateDishServicePort.saveDish(model);
        return dishResponseMapper.toResponse(saved);
    }

    @Override
    public DishResponseDto updateDish(Long id, DishUpdateRequestDto dishUpdateRequestDto) {
        DishModel model = dishRequestMapper.toModel(dishUpdateRequestDto);
        DishModel updated = iUpdateDishServicePort.updateDish(id, model);
        return dishResponseMapper.toResponse(updated);
    }
}

