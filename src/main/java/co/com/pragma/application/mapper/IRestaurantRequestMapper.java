package co.com.pragma.application.mapper;

import co.com.pragma.application.dto.request.RestaurantRequestDto;
import co.com.pragma.domain.model.RestaurantModel;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IRestaurantRequestMapper {
    RestaurantModel toModel(RestaurantRequestDto restaurantRequestDto);
}