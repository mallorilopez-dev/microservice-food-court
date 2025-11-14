package co.com.pragma.domain.exception;

public class DomainException extends RuntimeException {

    private final String code;

    public DomainException(DomainErrorMessages error, Object... args) {
        super(error.format(args));
        this.code = error.getCode();
    }


    public DomainException(String message) {
        super(message);
        this.code = "GENERIC_DOMAIN_ERROR";
    }

    public String getCode() {
        return code;
    }
}
