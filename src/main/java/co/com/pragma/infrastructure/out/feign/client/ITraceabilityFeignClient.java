package co.com.pragma.infrastructure.out.feign.client;

import co.com.pragma.infrastructure.out.feign.dto.TraceabilityRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "microservice-traceability", url = "http://localhost:8084/api/v1/traceability")
public interface ITraceabilityFeignClient {

    @PostMapping
    void saveTrace(@RequestBody TraceabilityRequestDto dto);
}
