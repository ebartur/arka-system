package pe.com.arka.orders.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.orders.model.order.CreateOrderItemCommand;

import java.math.BigDecimal;

@Schema(description = "Item solicitado en una orden")
public record CreateOrderItemRequest(
        @Schema(example = "1537b693-d274-4385-b6c1-7c6cb16c9aaf")
        String productId,
        @Schema(example = "SKU-SMOKE-01")
        String sku,
        @Schema(example = "ProductoName01")
        String productName,
        @Schema(example = "1")
        int quantity,
        @Schema(example = "950.00")
        BigDecimal unitPrice
) {
    public CreateOrderItemCommand toCommand() {
        return new CreateOrderItemCommand(productId, sku, productName, quantity, unitPrice);
    }
}
