package co.com.pragma.infrastructure.out.feign.util;

public final class FeignLogConstants {

    private FeignLogConstants() {
        throw new IllegalStateException("Utility class");
    }


    public static final String ROLE_OBTAINED = "Rol obtenido para userId {}: {}";
    public static final String RESTAURANT_ID_OBTAINED = "RestaruantId obtenido para userId {}: {}";
    public static final String USER_OBTAINED = "Usuario obtenido para userId {}: {}";

    public static final String USER_NOT_FOUND = "Usuario no encontrado en microservice-users con ID: {}";
    public static final String USER_COMMUNICATION_ERROR = "Error al comunicarse con microservice-users al consultar userId: {}";

    public static final String SMS_SENDING = "Enviando solicitud de SMS al número: {}";
    public static final String SMS_ERROR = "Error al enviar SMS al número {}: {}";

    public static final String TRACEABILITY_ERROR = "Error al enviar datos al microservicio de trazabilidad: {}";
}
