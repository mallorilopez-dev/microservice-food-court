package co.com.pragma.infrastructure.out.jpa.mapper;

import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.OrderItemModel;
import co.com.pragma.infrastructure.out.jpa.entity.OrderEntity;
import co.com.pragma.infrastructure.out.jpa.entity.OrderItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IOrderEntityMapper {

    OrderEntity toEntity(OrderModel orderModel);

    OrderModel toModel(OrderEntity orderEntity);

    @Mapping(target = "order", ignore = true)
    OrderItemEntity toEntity(OrderItemModel orderItemModel);

    OrderItemModel toModel(OrderItemEntity orderItemEntity);
}
