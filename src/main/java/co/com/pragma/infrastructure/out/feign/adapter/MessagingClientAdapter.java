package co.com.pragma.infrastructure.out.feign.adapter;

import co.com.pragma.domain.spi.IMessagingClientPort;
import co.com.pragma.infrastructure.out.feign.client.IMessagingFeignClient;
import co.com.pragma.infrastructure.out.feign.dto.SmsRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static co.com.pragma.infrastructure.out.feign.util.FeignLogConstants.*;

@Slf4j
@RequiredArgsConstructor
public class MessagingClientAdapter implements IMessagingClientPort {

    private final IMessagingFeignClient messagingFeignClient;

    @Override
    public void sendSms(String phoneNumber, String message) {
        try {
            log.info(SMS_SENDING, phoneNumber);
            SmsRequestDto dto = new SmsRequestDto(phoneNumber, message);
            messagingFeignClient.sendSms(dto);
        } catch (Exception e) {
            log.error(SMS_ERROR, phoneNumber, e.getMessage());
        }
    }
}
