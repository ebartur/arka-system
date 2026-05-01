package pe.com.arka.catalog.usecase.product;

import lombok.RequiredArgsConstructor;
import pe.com.arka.catalog.model.events.ProductRegisteredEvent;
import pe.com.arka.catalog.model.product.Product;
import pe.com.arka.catalog.model.product.exceptions.InvalidProductException;
import pe.com.arka.catalog.model.product.exceptions.ProductAlreadyExistsException;
import pe.com.arka.catalog.model.product.gateways.ProductRegistrationGateway;
import pe.com.arka.catalog.model.product.gateways.ProductRepository;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;
import java.util.function.Function;

@RequiredArgsConstructor
public class RegisterProductUseCase {

    private final ProductRepository productRepository;
    private final ProductRegistrationGateway productRegistrationGateway;

    public Mono<Product> register(String sku, String name, String description, java.math.BigDecimal price, Integer initialStock) {
        return Mono.just(new Draft(sku, name, description, price, initialStock))
                .transform(validateDraft())
                .flatMap(d -> productRepository.existsBySku(d.sku())
                        .flatMap(exists -> exists ? Mono.error(new ProductAlreadyExistsException(d.sku())) : Mono.just(d)))
                .map(d -> Product.createNew(
                        UUID.randomUUID().toString(),
                        d.sku(), d.name(), d.description(), d.price(), d.initialStock(), Instant.now()))
                .flatMap(product -> productRegistrationGateway.saveProductAndQueueEvent(
                        product,
                        new ProductRegisteredEvent(
                                product.getId(),
                                product.getSku(),
                                product.getName(),
                                product.getPrice(),
                                product.getStock()
                        )
                ));
    }

    private Function<Mono<Draft>, Mono<Draft>> validateDraft() {
        return mono -> mono.flatMap(d -> {
            if (d.sku() == null || d.sku().isBlank()) return Mono.error(new InvalidProductException("sku es requerido"));
            if (d.name() == null || d.name().isBlank()) return Mono.error(new InvalidProductException("name es requerido"));
            if (d.price() == null) return Mono.error(new InvalidProductException("price es requerido"));
            if (d.price().signum() < 0) return Mono.error(new InvalidProductException("price no puede ser negativo"));
            if (d.initialStock() == null) return Mono.error(new InvalidProductException("stock es requerido"));
            if (d.initialStock() < 0) return Mono.error(new InvalidProductException("stock no puede ser negativo"));
            return Mono.just(d);
        });
    }

    private record Draft(String sku, String name, String description, java.math.BigDecimal price, Integer initialStock) {}
}
