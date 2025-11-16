package co.com.pragma.infrastructure.out.feign.adapter;

import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.infrastructure.out.feign.client.IUserFeignClient;
import co.com.pragma.infrastructure.out.feign.dto.UserResponseDto;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class UserClientAdapter implements IUserClientPort {

    private final IUserFeignClient userFeignClient;

    @Override
    public String getUserRoleById(Long userId) {
        try {
            UserResponseDto response = userFeignClient.getUserById(userId);
            log.info("Rol obtenido para userId {}: {}", userId, response.getRole());
            return response.getRole();

        } catch (FeignException.NotFound e) {
            log.warn("Usuario no encontrado en microservice-users con ID: {}", userId, e);
            return null;
        } catch (Exception e) {
            log.error("Error al comunicarse con microservice-users al consultar userId: {}", userId, e);
            return null;
        }
    }

    @Override
    public Long getUserRestaurantId(Long userId) {
        try {
            UserResponseDto response = userFeignClient.getUserById(userId);
            log.info("RestaruantId obtenido para userId {}: {}", userId, response.getRestaurantId());
            return response.getRestaurantId();

        } catch (FeignException.NotFound e) {
            log.warn("Usuario no encontrado en microservice-users con ID: {}", userId, e);
            return null;
        } catch (Exception e) {
            log.error("Error al comunicarse con microservice-users al consultar userId: {}", userId, e);
            return null;
        }
    }
}
