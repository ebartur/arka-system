package pe.com.arka.reports.model.report.exceptions;

public class InvalidReportException extends DomainException {

    public InvalidReportException(String message) {
        super("INVALID_REPORT", ErrorCategory.VALIDATION, message);
    }
}
