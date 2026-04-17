package pe.com.arka.cart.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import pe.com.arka.cart.model.cart.CartStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface CartMongoRepository extends ReactiveMongoRepository<CartDocument, String> {

    Mono<CartDocument> findByCustomerIdAndStatus(String customerId, CartStatus status);

    Flux<CartDocument> findAllByStatusAndUpdatedAtBefore(CartStatus status, Instant updatedAt);

    Mono<CartDocument> findByIdAndStatus(String id, CartStatus status);
}
