package co.com.pragma.infrastructure.out.feign.client;

import co.com.pragma.infrastructure.out.feign.dto.SmsRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "microservice-messaging", url = "http://localhost:8083/api/v1/sms")
public interface IMessagingFeignClient {

    @PostMapping("/send")
    void sendSms(@RequestBody SmsRequestDto dto);
}
