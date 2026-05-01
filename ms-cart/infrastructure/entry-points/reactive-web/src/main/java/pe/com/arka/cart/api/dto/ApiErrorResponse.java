package pe.com.arka.cart.api.dto;

public record ApiErrorResponse(
        String code,
        String message
) {
}
