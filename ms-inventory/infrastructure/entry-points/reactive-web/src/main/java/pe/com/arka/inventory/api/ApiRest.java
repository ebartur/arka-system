package pe.com.arka.inventory.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.com.arka.inventory.api.dto.ApiErrorResponse;
import pe.com.arka.inventory.api.dto.ProductResponse;
import pe.com.arka.inventory.api.dto.StockAdjustmentResponse;
import pe.com.arka.inventory.api.dto.UpdateProductStockRequest;
import pe.com.arka.inventory.model.inventory.exceptions.InvalidStockAdjustmentException;
import pe.com.arka.inventory.usecase.inventory.AdjustProductStockUseCase;
import pe.com.arka.inventory.usecase.inventory.GetProductByIdUseCase;
import reactor.core.publisher.Mono;

@RestController
@Tag(name = "Inventory", description = "Consulta y ajustes de stock de productos")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping(value = "/api/v1/inventory/products", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
@RequiredArgsConstructor
public class ApiRest {

    private final AdjustProductStockUseCase adjustProductStockUseCase;
    private final GetProductByIdUseCase getProductByIdUseCase;

    @Operation(
            summary = "Consultar producto en inventario",
            description = "Obtiene el stock actual y metadatos operativos de un producto sincronizado desde catalog."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado",
                    content = @Content(schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno controlado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping(path = "/{id}")
    public Mono<ProductResponse> getProductById(
            @Parameter(description = "Identificador del producto", example = "1537b693-d274-4385-b6c1-7c6cb16c9aaf")
            @PathVariable("id") String productId
    ) {
        return getProductByIdUseCase.execute(productId)
                .map(ProductResponse::fromDomain);
    }

    @Operation(
            summary = "Ajustar stock de producto",
            description = "Incrementa o disminuye stock y registra el movimiento para trazabilidad operativa."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock ajustado correctamente",
                    content = @Content(schema = @Schema(implementation = StockAdjustmentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud invalida",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno controlado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping(path = "/{id}/stock", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
    public Mono<StockAdjustmentResponse> adjustStock(
            @Parameter(description = "Identificador del producto", example = "1537b693-d274-4385-b6c1-7c6cb16c9aaf")
            @PathVariable("id") String productId,
            @RequestBody Mono<UpdateProductStockRequest> request
    ) {
        return request
                .switchIfEmpty(Mono.error(new InvalidStockAdjustmentException("El cuerpo de la solicitud es obligatorio")))
                .map(body -> body.toCommand(productId))
                .flatMap(adjustProductStockUseCase::execute)
                .map(StockAdjustmentResponse::fromDomain);
    }
}
