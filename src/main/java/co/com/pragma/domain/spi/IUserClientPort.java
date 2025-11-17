package co.com.pragma.domain.spi;

import co.com.pragma.domain.model.OrderModel;
import co.com.pragma.domain.model.UserSummaryModel;
import co.com.pragma.infrastructure.out.feign.dto.UserResponseDto;

public interface IUserClientPort {

    //Obtiene informacion de un usuario desde el microservicio de usuarios.

    String getUserRoleById(Long userId);
    Long getUserRestaurantId(Long userId);
    UserSummaryModel getUserById(Long userId);
}
