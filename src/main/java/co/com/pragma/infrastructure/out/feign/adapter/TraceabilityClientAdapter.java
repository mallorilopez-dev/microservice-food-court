package co.com.pragma.infrastructure.out.feign.adapter;

import co.com.pragma.domain.model.TraceabilitySummaryModel;
import co.com.pragma.domain.spi.ITraceabilityClientPort;
import co.com.pragma.infrastructure.out.feign.client.ITraceabilityFeignClient;
import co.com.pragma.infrastructure.out.feign.dto.TraceabilityRequestDto;
import co.com.pragma.infrastructure.out.feign.mapper.ITraceabilityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static co.com.pragma.infrastructure.out.feign.util.FeignLogConstants.*;

@Slf4j
@RequiredArgsConstructor
public class TraceabilityClientAdapter implements ITraceabilityClientPort {

    private final ITraceabilityFeignClient iTraceabilityFeignClient;
    private final ITraceabilityMapper iTraceabilityMapper;


    @Override
    public void saveTrace(TraceabilitySummaryModel trace) {
        try {
            TraceabilityRequestDto dto = iTraceabilityMapper.toDto(trace);

            iTraceabilityFeignClient.saveTrace(dto);

        } catch (Exception e) {

            log.error(TRACEABILITY_ERROR, e.getMessage());
        }
    }
}
