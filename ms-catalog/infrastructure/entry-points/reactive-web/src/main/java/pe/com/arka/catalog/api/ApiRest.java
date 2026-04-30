package pe.com.arka.catalog.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.com.arka.catalog.api.dto.ApiErrorResponse;
import pe.com.arka.catalog.api.dto.ProductCreateRequest;
import pe.com.arka.catalog.api.dto.ProductResponse;
import pe.com.arka.catalog.usecase.product.RegisterProductUseCase;
import reactor.core.publisher.Mono;

@RestController
@Tag(name = "Catalog", description = "Alta de productos y publicacion del maestro catalogo")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping(value = "/api/v1/catalog", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ApiRest {

    private final RegisterProductUseCase registerProductUseCase;

    @Operation(summary = "Crear producto", description = "Registra un producto y encola el evento catalog.product-registered.v1 via outbox.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado",
                    content = @Content(schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud invalida",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Producto duplicado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno controlado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(path = "/products", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<ProductResponse>> createProduct(@Valid @RequestBody ProductCreateRequest req) {
        return registerProductUseCase.register(req.sku(), req.name(), req.description(), req.price(), req.stock())
                .map(ProductResponse::from)
                .map(body -> ResponseEntity.status(HttpStatus.CREATED).body(body));
    }

    @Operation(summary = "Health funcional de catalog", description = "Endpoint simple para validar conectividad del microservicio.")
    @ApiResponse(responseCode = "200", description = "Catalog disponible")
    @GetMapping("/ping")
    public Mono<String> ping() {
        return Mono.just("ms-catalog OK");
    }
}
