package pe.com.arka.reports.api.dto;

import pe.com.arka.reports.model.report.SalesOrderProjection;
import pe.com.arka.reports.model.report.SalesOrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record SalesOrderResponse(
        String orderId,
        String customerId,
        String customerEmail,
        String reference,
        BigDecimal totalAmount,
        SalesOrderStatus status,
        String statusReason,
        Instant createdAt,
        Instant updatedAt
) {

    public static SalesOrderResponse fromDomain(SalesOrderProjection projection) {
        return new SalesOrderResponse(
                projection.orderId(),
                projection.customerId(),
                projection.customerEmail(),
                projection.reference(),
                projection.totalAmount(),
                projection.status(),
                projection.statusReason(),
                projection.createdAt(),
                projection.updatedAt()
        );
    }
}
