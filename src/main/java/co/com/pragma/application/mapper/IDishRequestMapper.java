package co.com.pragma.application.mapper;

import co.com.pragma.application.dto.request.DishRequestDto;
import co.com.pragma.application.dto.request.DishUpdateRequestDto;
import co.com.pragma.application.dto.request.UpdateStatusDishRequestDto;
import co.com.pragma.domain.model.DishModel;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IDishRequestMapper {
    DishModel toModel(DishRequestDto dishRequestDto);
    DishModel toModel(DishUpdateRequestDto dishUpdateRequestDto);
    DishModel toModel(UpdateStatusDishRequestDto updateStatusDishRequestDto);
}

