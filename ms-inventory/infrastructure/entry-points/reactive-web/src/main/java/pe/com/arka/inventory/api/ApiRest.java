package pe.com.arka.inventory.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.com.arka.inventory.api.dto.ProductResponse;
import pe.com.arka.inventory.api.dto.StockAdjustmentResponse;
import pe.com.arka.inventory.api.dto.UpdateProductStockRequest;
import pe.com.arka.inventory.model.inventory.exceptions.InvalidStockAdjustmentException;
import pe.com.arka.inventory.usecase.inventory.AdjustProductStockUseCase;
import pe.com.arka.inventory.usecase.inventory.GetProductByIdUseCase;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1/inventory/products", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
@RequiredArgsConstructor
public class ApiRest {

    private final AdjustProductStockUseCase adjustProductStockUseCase;
    private final GetProductByIdUseCase getProductByIdUseCase;

    @GetMapping(path = "/{id}")
    public Mono<ProductResponse> getProductById(@PathVariable("id") String productId) {
        return getProductByIdUseCase.execute(productId)
                .map(ProductResponse::fromDomain);
    }

    @PatchMapping(path = "/{id}/stock", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
    public Mono<StockAdjustmentResponse> adjustStock(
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
