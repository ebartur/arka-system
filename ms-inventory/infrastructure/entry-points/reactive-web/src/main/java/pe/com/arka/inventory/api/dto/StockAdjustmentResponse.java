package pe.com.arka.inventory.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.inventory.model.inventory.StockAdjustmentResult;
import pe.com.arka.inventory.model.inventory.StockMovementType;

import java.time.Instant;

@Schema(description = "Resultado de un ajuste de stock")
public record StockAdjustmentResponse(
        @Schema(example = "1537b693-d274-4385-b6c1-7c6cb16c9aaf")
        String productId,
        @Schema(example = "SKU-SMOKE-01")
        String sku,
        @Schema(example = "ProductoName01")
        String productName,
        @Schema(example = "25")
        int previousStock,
        @Schema(example = "24")
        int currentStock,
        @Schema(example = "10")
        int minimumThreshold,
        @Schema(example = "false")
        boolean lowStock,
        @Schema(example = "false")
        boolean lowStockAlertTriggered,
        @Schema(example = "-1")
        int delta,
        @Schema(example = "ORDER_RESERVED")
        String reason,
        @Schema(example = "INTEGRAL-OK-1776980408")
        String reference,
        @Schema(example = "DECREASE")
        StockMovementType movementType,
        @Schema(example = "2026-04-23T21:40:09.425551Z")
        Instant occurredAt
) {
    public static StockAdjustmentResponse fromDomain(StockAdjustmentResult result) {
        return new StockAdjustmentResponse(
                result.productId(),
                result.sku(),
                result.productName(),
                result.previousStock(),
                result.currentStock(),
                result.minimumThreshold(),
                result.lowStock(),
                result.lowStockAlertTriggered(),
                result.delta(),
                result.reason(),
                result.reference(),
                result.movementType(),
                result.occurredAt()
        );
    }
}
