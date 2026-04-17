package pe.com.arka.payment.api.dto;

public record ApiErrorResponse(
        String code,
        String message
) {
}
