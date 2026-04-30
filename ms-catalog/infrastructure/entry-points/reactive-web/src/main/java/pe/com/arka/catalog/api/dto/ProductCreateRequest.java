package pe.com.arka.catalog.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Schema(description = "Solicitud para crear producto en catalog")
public record ProductCreateRequest(
        @Schema(example = "SKU-SMOKE-01")
        @NotBlank @Size(max = 64) String sku,
        @Schema(example = "ProductoName01")
        @NotBlank @Size(max = 150) String name,
        @Schema(example = "Producto creado por gateway para el smoke final")
        @Size(max = 500) String description,
        @Schema(example = "950.00")
        @NotNull @DecimalMin(value = "0.00", inclusive = true) BigDecimal price,
        @Schema(example = "25")
        @NotNull @Min(0) Integer stock
) {}
