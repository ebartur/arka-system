package pe.com.arka.reports.model.report.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderCreatedReportEvent(
        String orderId,
        String customerId,
        String customerEmail,
        String reference,
        BigDecimal totalAmount,
        List<Object> items,
        Instant occurredAt
) {
}
