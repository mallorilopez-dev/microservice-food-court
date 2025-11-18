package co.com.pragma.infrastructure.out.feign.adapter;

import co.com.pragma.domain.model.UserSummaryModel;
import co.com.pragma.domain.spi.IUserClientPort;
import co.com.pragma.infrastructure.out.feign.client.IUserFeignClient;
import co.com.pragma.infrastructure.out.feign.dto.UserResponseDto;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static co.com.pragma.infrastructure.out.feign.util.FeignLogConstants.*;

@Slf4j
@RequiredArgsConstructor
public class UserClientAdapter implements IUserClientPort {

    private final IUserFeignClient userFeignClient;

    @Override
    public String getUserRoleById(Long userId) {
        try {
            UserResponseDto response = userFeignClient.getUserById(userId);
            log.info(ROLE_OBTAINED, userId, response.getRole());
            return response.getRole();

        } catch (FeignException.NotFound e) {
            log.warn(USER_NOT_FOUND, userId, e);
            return null;
        } catch (Exception e) {
            log.error(USER_COMMUNICATION_ERROR, userId, e);
            return null;
        }
    }

    @Override
    public Long getUserRestaurantId(Long userId) {
        try {
            UserResponseDto response = userFeignClient.getUserById(userId);
            log.info(RESTAURANT_ID_OBTAINED, userId, response.getRestaurantId());
            return response.getRestaurantId();

        } catch (FeignException.NotFound e) {
            log.warn(USER_NOT_FOUND, userId, e);
            return null;
        } catch (Exception e) {
            log.error(USER_COMMUNICATION_ERROR, userId, e);
            return null;
        }
    }

    @Override
    public UserSummaryModel getUserById(Long userId) {
        try {
            UserResponseDto response = userFeignClient.getUserById(userId);
            UserSummaryModel model = new UserSummaryModel();
            model.setId(response.getId());
            model.setPhone(response.getPhone());
            model.setRole(response.getRole());
            model.setRestaurantId(response.getRestaurantId());
            model.setEmail(response.getEmail());

            log.info(USER_OBTAINED, userId, model);

            return model;

        } catch (FeignException.NotFound e) {
            log.warn(USER_NOT_FOUND, userId, e);
            return null;
        } catch (Exception e) {
            log.error(USER_COMMUNICATION_ERROR, userId, e);
            return null;
        }
    }
}
