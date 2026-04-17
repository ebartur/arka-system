package pe.com.arka.reports.model.report;

import java.math.BigDecimal;
import java.time.Instant;

public record SalesOrderProjection(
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
}
