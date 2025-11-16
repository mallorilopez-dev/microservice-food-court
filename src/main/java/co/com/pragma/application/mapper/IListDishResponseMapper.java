package co.com.pragma.application.mapper;

import co.com.pragma.application.dto.response.DishListResponseDto;
import co.com.pragma.domain.model.DishModel;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IListDishResponseMapper {
    DishListResponseDto toResponse(DishModel dishModel);
}

