package co.com.pragma.infrastructure.out.feign.mapper;

import co.com.pragma.domain.model.TraceabilitySummaryModel;
import co.com.pragma.infrastructure.out.feign.dto.TraceabilityRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;


@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ITraceabilityMapper {

    TraceabilityRequestDto toDto(TraceabilitySummaryModel model);
    TraceabilitySummaryModel toModel(TraceabilityRequestDto traceabilityRequestDto);
}

