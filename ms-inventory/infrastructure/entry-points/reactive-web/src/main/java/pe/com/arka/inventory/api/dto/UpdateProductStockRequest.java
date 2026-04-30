package pe.com.arka.inventory.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.inventory.model.inventory.StockAdjustmentCommand;
import pe.com.arka.inventory.model.inventory.exceptions.InvalidStockAdjustmentException;

@Schema(description = "Solicitud para ajustar stock de un producto")
public record UpdateProductStockRequest(
        @Schema(description = "Cambio de stock. Positivo incrementa y negativo descuenta.", example = "-1")
        Integer delta,
        @Schema(description = "Motivo funcional del ajuste", example = "ORDER_RESERVED")
        String reason,
        @Schema(description = "Referencia de negocio asociada al ajuste", example = "INTEGRAL-OK-1776980408")
        String reference
) {
    public StockAdjustmentCommand toCommand(String productId) {
        if (delta == null) {
            throw new InvalidStockAdjustmentException("El delta es obligatorio");
        }
        return new StockAdjustmentCommand(productId, delta, reason, reference);
    }
}
