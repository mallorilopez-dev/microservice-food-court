package co.com.pragma.application.handler.impl;

import co.com.pragma.application.dto.request.DishRequestDto;
import co.com.pragma.application.dto.response.DishResponseDto;
import co.com.pragma.application.handler.IDishHandler;
import co.com.pragma.application.mapper.IDishRequestMapper;
import co.com.pragma.application.mapper.IDishResponseMapper;
import co.com.pragma.domain.api.IDishServicePort;
import co.com.pragma.domain.model.DishModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DishHandler implements IDishHandler {

    private final IDishServicePort dishServicePort;
    private final IDishRequestMapper dishRequestMapper;
    private final IDishResponseMapper dishResponseMapper;

    @Override
    public DishResponseDto saveDish(DishRequestDto dishRequestDto) {
        DishModel model = dishRequestMapper.toModel(dishRequestDto);
        DishModel saved = dishServicePort.saveDish(model);
        return dishResponseMapper.toResponse(saved);
    }
}

