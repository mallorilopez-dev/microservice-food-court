package co.com.pragma.domain.util;

public enum DomainConstants {

    ORDER_READY_SMS_TEMPLATE("Hola! Tu pedido está LISTO. Reclámalo con el PIN: %s"),
    ORDER_NOT_CANCEL_SMS_TEMPLATE("Lo sentimos, tu pedido ya está en preparación y no puede cancelarse.");

    private final String message;

    DomainConstants(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public String format(Object... args) {
        return String.format(this.message, args);
    }
}
