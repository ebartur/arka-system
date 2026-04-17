package pe.com.arka.catalog.model.product.gateways;

import pe.com.arka.catalog.model.product.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductRepository {
    Mono<Product> save(Product product);
    Mono<Product> findBySku(String sku);
    Mono<Boolean> existsBySku(String sku);
    Flux<Product> findAll();
}
