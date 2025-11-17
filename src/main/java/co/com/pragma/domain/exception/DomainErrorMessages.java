package co.com.pragma.domain.exception;

/**
 * Diccionario centralizado de mensajes de error del dominio.
 * Cada error tiene un código único (ej. DE001) y un mensaje.
 */
public enum DomainErrorMessages {

    // --- Pedidos
    CUSTOMER_HAS_ACTIVE_ORDER("DE001", "El cliente ya tiene un pedido en proceso."),
    RESTAURANT_NOT_FOUND("DE002", "El restaurante asociado no existe."),
    DISH_NOT_FOUND("DE003", "El plato con ID %s no existe."), // %s es un placeholder
    DISH_NOT_ACTIVE("DE004", "El plato '%s' no está disponible."),
    DISH_DOES_NOT_BELONG_TO_RESTAURANT("DE005", "El plato \"id:%s - %s\" no pertenece a este restaurante."),
    EMPLOYEE_NOT_ASSIGNED("DE021", "El empleado no está asignado a ningún restaurante."),
    INVALID_STATUS("DE022", "El estado '%s' no es válido."),
    STATUS_IS_REQUIRED("DE023", "El estado es necesario para filtrar la lista."),
    ORDER_NOT_FOUND("DE024", "El pedido con ID %s no existe."),
    EMPLOYEE_NOT_FROM_THIS_RESTAURANT("DE025", "El empleado no pertenece al restaurante de este pedido."),
    ORDER_NOT_IN_PENDING_STATE("DE026", "El pedido no puede ser asignado, ya que no está en estado PENDIENTE."),
    ORDER_NOT_IN_PREPARATION("DE027", "El pedido debe estar en estado 'EN_PREPARACION' para poder marcarlo como listo."),
    CLIENT_HAS_NO_PHONE("DE028", "El cliente no tiene un número de celular registrado para notificarle."),
    ORDER_NOT_READY_FOR_DELIVERY("DE029", "El pedido no está en estado LISTO y no puede ser entregado."),
    INVALID_SECURITY_PIN("DE030", "El PIN de seguridad proporcionado es incorrecto."),
    ORDER_NOT_IN_PENDING_TO_CANCEL("DE031", "El pedido no puede ser cancelado, ya que no está en estado PENDIENTE."),
    ORDER_NOT_OWNED_BY_CUSTOMER("DE032", "El pedido no pertenece al cliente autenticado.");


    private final String code;
    private final String message;

    DomainErrorMessages(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    /**
     * Devuelve el mensaje formateado, reemplazando los placeholders (%s)
     * con los argumentos proporcionados.
     *
     * @param args Los valores para reemplazar en el mensaje.
     * @return El mensaje de error formateado.
     */
    public String format(Object... args) {
        return String.format(this.message, args);
    }
}