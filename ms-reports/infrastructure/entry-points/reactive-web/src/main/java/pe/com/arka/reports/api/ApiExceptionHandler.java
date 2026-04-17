package pe.com.arka.reports.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.com.arka.reports.api.dto.ApiErrorResponse;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidReportException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleInvalidReport(InvalidReportException exception) {
        return new ApiErrorResponse("INVALID_REPORT", exception.getMessage());
    }
}
