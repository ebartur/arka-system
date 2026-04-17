package pe.com.arka.reports.api.dto;

public record ApiErrorResponse(
        String code,
        String message
) {
}
