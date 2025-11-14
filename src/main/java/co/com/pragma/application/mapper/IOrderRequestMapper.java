package co.com.pragma.application.mapper;

import co.com.pragma.application.dto.request.OrderRequestDto;
import co.com.pragma.application.dto.response.OrderResponseDto;
import co.com.pragma.domain.model.OrderModel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IOrderRequestMapper {

    OrderModel toModel(OrderRequestDto orderRequestDto);
}
