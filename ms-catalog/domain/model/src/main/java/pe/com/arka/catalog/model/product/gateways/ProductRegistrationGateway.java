package pe.com.arka.catalog.model.product.gateways;

import pe.com.arka.catalog.model.events.ProductRegisteredEvent;
import pe.com.arka.catalog.model.product.Product;
import reactor.core.publisher.Mono;

public interface ProductRegistrationGateway {
    Mono<Product> saveProductAndQueueEvent(Product product, ProductRegisteredEvent event);
}
