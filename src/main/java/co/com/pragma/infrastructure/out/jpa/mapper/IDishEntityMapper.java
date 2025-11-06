package co.com.pragma.infrastructure.out.jpa.mapper;

import co.com.pragma.domain.model.DishModel;
import co.com.pragma.infrastructure.out.jpa.entity.DishEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IDishEntityMapper {

    DishEntity toEntity(DishModel dishModel);
    DishModel toModel(DishEntity dishEntity);
}
