package co.com.pragma.domain.spi;

public interface IUserClientPort {

    //Obtiene informacion de un usuario desde el microservicio de usuarios.

    String getUserRoleById(Long userId);
    Long getUserRestaurantId(Long userId);
}
