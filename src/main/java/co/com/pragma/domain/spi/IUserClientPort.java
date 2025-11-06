package co.com.pragma.domain.spi;

public interface IUserClientPort {

    //Obtiene el rol de un usuario desde el microservicio de usuarios.

    String getUserRoleById(Long userId);
}
