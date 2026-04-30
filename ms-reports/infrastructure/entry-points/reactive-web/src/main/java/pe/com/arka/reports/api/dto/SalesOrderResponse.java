package pe.com.arka.reports.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.reports.model.report.SalesOrderProjection;
import pe.com.arka.reports.model.report.SalesOrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Orden proyectada para reporting")
public record SalesOrderResponse(
        @Schema(example = "42e8e88d-0fee-4a2b-85ac-65ff7b009dbb")
        String orderId,
        @Schema(example = "cust-int-2")
        String customerId,
        @Schema(example = "tester@arka.com")
        String customerEmail,
        @Schema(example = "INTEGRAL-OK-1776980408")
        String reference,
        @Schema(example = "950.00")
        BigDecimal totalAmount,
        @Schema(example = "CONFIRMED")
        SalesOrderStatus status,
        @Schema(example = "INSUFFICIENT_STOCK")
        String statusReason,
        @Schema(example = "2026-04-23T16:40:08.672389Z")
        Instant createdAt,
        @Schema(example = "2026-04-23T16:40:09.672389Z")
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
