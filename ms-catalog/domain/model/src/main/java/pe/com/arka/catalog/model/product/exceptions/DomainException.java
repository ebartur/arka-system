package pe.com.arka.catalog.model.product.exceptions;

public abstract class DomainException extends RuntimeException {

    private final String code;
    private final ErrorCategory category;

    protected DomainException(String code, ErrorCategory category, String message) {
        super(message);
        this.code = code;
        this.category = category;
    }

    public String getCode() {
        return code;
    }

    public ErrorCategory getCategory() {
        return category;
    }
}
