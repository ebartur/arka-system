package pe.com.arka.catalog.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.com.arka.catalog.api.dto.ProductCreateRequest;
import pe.com.arka.catalog.api.dto.ProductResponse;
import pe.com.arka.catalog.usecase.product.RegisterProductUseCase;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1/catalog", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ApiRest {

    private final RegisterProductUseCase registerProductUseCase;

    @PostMapping(path = "/products", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<ProductResponse>> createProduct(@Valid @RequestBody ProductCreateRequest req) {
        return registerProductUseCase.register(req.sku(), req.name(), req.description(), req.price(), req.stock())
                .map(ProductResponse::from)
                .map(body -> ResponseEntity.status(HttpStatus.CREATED).body(body));
    }

    @GetMapping("/ping")
    public Mono<String> ping() {
        return Mono.just("ms-catalog OK");
    }
}
