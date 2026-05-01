package pe.com.arka.reports.model.report.events;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderStatusChangedReportEvent(
        String orderId,
        String customerId,
        String customerEmail,
        String reference,
        BigDecimal totalAmount,
        String status,
        String reason,
        Instant occurredAt
) {
}
